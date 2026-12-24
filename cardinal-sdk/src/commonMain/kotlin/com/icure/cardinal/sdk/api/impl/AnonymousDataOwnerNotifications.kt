package com.icure.cardinal.sdk.api.impl

import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.cardinal.sdk.crypto.entities.resolve
import com.icure.cardinal.sdk.exceptions.UnidentifiedAnonymousDataOwnersException
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.model.IdWithRev
import com.icure.cardinal.sdk.model.StoredDocumentIdentifier
import com.icure.cardinal.sdk.model.base.HasEncryptionMetadata
import com.icure.cardinal.sdk.model.base.Identifiable
import com.icure.cardinal.sdk.model.notification.EntityWithNotifications
import com.icure.cardinal.sdk.model.requests.BulkShareOrUpdateMetadataParams
import com.icure.cardinal.sdk.options.BasicApiConfiguration
import com.icure.cardinal.sdk.subscription.AnonymousDataOwnerNotificationMode
import com.icure.utils.InternalIcureApi
import kotlinx.coroutines.currentCoroutineContext

/*
 * The backend can't identify the data owners that access an entity only through anonymous delegations, so the writer of
 * an entity names them in the request, using the `withNotifications` endpoints. The endpoints without notifications are
 * still used when there is nobody to notify, so that applications that don't need notifications keep working with
 * backends that don't have the `withNotifications` endpoints.
 */

/**
 * Get the anonymous data owners to notify of a change to [entities], according to [mode] (or the default mode of
 * [entityType] in the configuration if [mode] is null).
 *
 * The data owners are given as references relative to [entityGroupId], which is how the backend identifies the
 * subscribers to notify.
 *
 * Explicit members of the delegations of the entity don't need to be notified, since the backend can identify them
 * itself. The current data owner is notified like any other anonymous member, so that its other sessions receive the
 * events of its own changes.
 *
 * @param newDelegates data owners that will gain access to an entity with the request (for example the delegates of a
 * share request). They are notified unless they are explicit members of the current delegations of the entity: they may
 * be anonymous, and naming an explicit data owner is harmless.
 * @return the references of the data owners to notify by entity id. Entities with no data owner to notify are not
 * included, so an empty map means the request can use the endpoint without notifications.
 * @throws UnidentifiedAnonymousDataOwnersException if [mode] is [AnonymousDataOwnerNotificationMode.Required] and
 * the current user can't identify some anonymous data owners with access to the entities.
 */
@InternalIcureApi
internal suspend fun BasicApiConfiguration.anonymousDataOwnersToNotify(
	entityGroupId: String?,
	entities: Collection<HasEncryptionMetadata>,
	entityType: EntityWithEncryptionMetadataTypeName,
	mode: AnonymousDataOwnerNotificationMode?,
	newDelegates: (entityId: String) -> Collection<EntityReferenceInGroup> = { emptyList() },
): Map<String, Set<String>> {
	val resolvedMode = mode ?: defaultAnonymousDataOwnerNotificationModes.forEntityType(entityType)
	if (resolvedMode == AnonymousDataOwnerNotificationMode.None || entities.isEmpty()) return emptyMap()
	val boundGroup = getBoundGroup(currentCoroutineContext())
	val resolvedEntityGroup = boundGroup.resolve(entityGroupId)
	val entitiesWithUnidentifiedDataOwners = mutableSetOf<String>()
	val accessInformationByEntityId = crypto.entityAccessInformationProvider.getDataOwnersWithAccessToMany(entityGroupId, entities, entityType)
	val toNotify = entities.mapNotNull { entity ->
		val accessInformation = accessInformationByEntityId.getValue(entity.id)
		if (accessInformation.hasUnknownAnonymousDataOwners) entitiesWithUnidentifiedDataOwners.add(entity.id)
		val explicitMembers = buildSet {
			entity.securityMetadata?.secureDelegations?.values?.forEach { delegation ->
				delegation.delegator?.let { add(EntityReferenceInGroup.parse(it, entityGroupId, boundGroup).normalized(boundGroup)) }
				delegation.delegate?.let { add(EntityReferenceInGroup.parse(it, entityGroupId, boundGroup).normalized(boundGroup)) }
			}
			// Legacy delegations don't support inter-group sharing: depending on the implementation of the access
			// information provider their members may be in the group of the entity or in the group of the sdk.
			entity.delegations.keys.forEach {
				add(EntityReferenceInGroup(it, null))
				add(EntityReferenceInGroup(it, resolvedEntityGroup).normalized(boundGroup))
			}
		}
		(accessInformation.permissionsByDataOwnerId.keys + newDelegates(entity.id)).mapNotNullTo(mutableSetOf()) {
			val normalized = it.normalized(boundGroup)
			if (normalized in explicitMembers) null
			else normalized.asReferenceStringInGroup(entityGroupId, boundGroup)
		}.takeIf { it.isNotEmpty() }?.let { entity.id to it }
	}.toMap()
	if (resolvedMode == AnonymousDataOwnerNotificationMode.Required && entitiesWithUnidentifiedDataOwners.isNotEmpty()) {
		throw UnidentifiedAnonymousDataOwnersException(entitiesWithUnidentifiedDataOwners)
	}
	return toNotify
}

/**
 * Get the anonymous data owners to notify of a single entity change. Refer to [anonymousDataOwnersToNotify].
 *
 * @return the references of the data owners to notify, or null if there is nobody to notify (the request can use the
 * endpoint without notifications).
 */
@InternalIcureApi
internal suspend fun BasicApiConfiguration.anonymousDataOwnersToNotify(
	entityGroupId: String?,
	entity: HasEncryptionMetadata,
	entityType: EntityWithEncryptionMetadataTypeName,
	mode: AnonymousDataOwnerNotificationMode?,
): Set<String>? =
	anonymousDataOwnersToNotify(entityGroupId, listOf(entity), entityType, mode)[entity.id]

/**
 * Whether the methods that need the entity to compute the data owners to notify (for example delete by id) should
 * retrieve the entity.
 */
@InternalIcureApi
internal fun BasicApiConfiguration.mayNotifyAnonymousDataOwners(
	entityType: EntityWithEncryptionMetadataTypeName,
	mode: AnonymousDataOwnerNotificationMode?,
): Boolean =
	(mode ?: defaultAnonymousDataOwnerNotificationModes.forEntityType(entityType)) != AnonymousDataOwnerNotificationMode.None

/**
 * Computes the data owners to notify for the requests of share methods.
 *
 * Share methods retry automatically with the latest version of the entities if the request fails because of a conflict:
 * wrap the function that retrieves the updated entities with [updated] so that the data owners to notify are computed
 * from the version of the entity that is actually shared.
 *
 * @param newDelegates the delegates of the share request, by entity id.
 */
@InternalIcureApi
internal class ShareNotifications<T : HasEncryptionMetadata>(
	private val config: BasicApiConfiguration,
	private val entityGroupId: String?,
	private val entityType: EntityWithEncryptionMetadataTypeName,
	private val mode: AnonymousDataOwnerNotificationMode?,
	entities: Collection<T>,
	private val newDelegates: Map<String, Collection<EntityReferenceInGroup>>,
) {
	private val latestEntities = entities.associateByTo(mutableMapOf()) { it.id }

	fun updated(entity: T): T {
		latestEntities[entity.id] = entity
		return entity
	}

	/**
	 * Get the data owners to notify for [request], by entity id. Empty if nobody needs to be notified.
	 */
	suspend fun dataOwnersToNotify(request: BulkShareOrUpdateMetadataParams): Map<String, Set<String>> =
		config.anonymousDataOwnersToNotify(
			entityGroupId = entityGroupId,
			entities = request.requestsByEntityId.keys.mapNotNull { latestEntities[it] },
			entityType = entityType,
			mode = mode,
			newDelegates = { newDelegates[it].orEmpty() },
		)
}

/**
 * Get the anonymous data owners to notify of a change to the entities with the provided ids, for methods that only take
 * the ids of the entities (for example delete and undelete). The entities are retrieved with [getEntities] only if the
 * [mode] may need to notify someone.
 */
@InternalIcureApi
internal suspend fun BasicApiConfiguration.anonymousDataOwnersToNotifyByIds(
	entityGroupId: String?,
	entityIds: Collection<String>,
	entityType: EntityWithEncryptionMetadataTypeName,
	mode: AnonymousDataOwnerNotificationMode?,
	getEntities: suspend (ids: List<String>) -> List<HasEncryptionMetadata>,
): Map<String, Set<String>> =
	if (entityIds.isEmpty() || !mayNotifyAnonymousDataOwners(entityType, mode)) {
		emptyMap()
	} else {
		anonymousDataOwnersToNotify(entityGroupId, getEntities(entityIds.distinct()), entityType, mode)
	}

/**
 * Pairs each entity with the data owners to notify of its change.
 */
@InternalIcureApi
internal fun <T : Identifiable<String>> List<T>.withNotifications(notify: Map<String, Set<String>>): List<EntityWithNotifications<T>> =
	map { EntityWithNotifications(it, notify[it.id].orEmpty()) }

/**
 * Pairs each id and revision with the data owners to notify of the change of the corresponding entity.
 */
@InternalIcureApi
internal fun List<StoredDocumentIdentifier>.idsWithNotifications(notify: Map<String, Set<String>>): List<EntityWithNotifications<IdWithRev>> =
	map { EntityWithNotifications(IdWithRev(id = it.id, rev = it.rev), notify[it.id].orEmpty()) }
