package com.icure.cardinal.sdk.api.impl

import com.icure.cardinal.sdk.api.CalendarItemApi
import com.icure.cardinal.sdk.api.CalendarItemBasicApi
import com.icure.cardinal.sdk.api.CalendarItemBasicFlavouredApi
import com.icure.cardinal.sdk.api.CalendarItemBasicFlavouredInGroupApi
import com.icure.cardinal.sdk.api.CalendarItemBasicFlavourlessApi
import com.icure.cardinal.sdk.api.CalendarItemBasicFlavourlessInGroupApi
import com.icure.cardinal.sdk.api.CalendarItemBasicInGroupApi
import com.icure.cardinal.sdk.api.CalendarItemFlavouredApi
import com.icure.cardinal.sdk.api.CalendarItemFlavouredInGroupApi
import com.icure.cardinal.sdk.api.CalendarItemInGroupApi
import com.icure.cardinal.sdk.api.DataOwnerApi
import com.icure.cardinal.sdk.api.raw.RawCalendarItemApi
import com.icure.cardinal.sdk.api.raw.RawPatientApi
import com.icure.cardinal.sdk.api.raw.successBodyOrNull404
import com.icure.cardinal.sdk.api.raw.successBodyOrThrowRevisionConflict
import com.icure.cardinal.sdk.crypto.entities.BulkShareByIdsResult
import com.icure.cardinal.sdk.crypto.entities.CalendarItemDelegateOptions
import com.icure.cardinal.sdk.crypto.entities.CalendarItemShareOptions
import com.icure.cardinal.sdk.crypto.entities.DelegateOptions
import com.icure.cardinal.sdk.crypto.entities.DelegateShareOptions
import com.icure.cardinal.sdk.crypto.entities.EntityAccessInformation
import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.cardinal.sdk.crypto.entities.FailedRequestDetails
import com.icure.cardinal.sdk.crypto.entities.OwningEntityDetails
import com.icure.cardinal.sdk.crypto.entities.SecretIdUseOption
import com.icure.cardinal.sdk.crypto.entities.SecurityMetadataType
import com.icure.cardinal.sdk.crypto.entities.asIcureStub
import com.icure.cardinal.sdk.crypto.entities.toBulkShareByIdsResult
import com.icure.cardinal.sdk.exceptions.MissingAvailabilityException
import com.icure.cardinal.sdk.exceptions.NotFoundException
import com.icure.cardinal.sdk.exceptions.RevisionConflictException
import com.icure.cardinal.sdk.filters.BaseFilterOptions
import com.icure.cardinal.sdk.filters.BaseSortableFilterOptions
import com.icure.cardinal.sdk.filters.BasicCustomFilterOption
import com.icure.cardinal.sdk.filters.CustomFilterOption
import com.icure.cardinal.sdk.filters.FilterOptions
import com.icure.cardinal.sdk.filters.SortableFilterOptions
import com.icure.cardinal.sdk.filters.mapCalendarItemFilterOptions
import com.icure.cardinal.sdk.filters.mapCustomFilterOptions
import com.icure.cardinal.sdk.model.CalendarItem
import com.icure.cardinal.sdk.model.CalendarItemOccupancy
import com.icure.cardinal.sdk.model.DecryptedCalendarItem
import com.icure.cardinal.sdk.model.EncryptedCalendarItem
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.model.GroupScoped
import com.icure.cardinal.sdk.model.ListOfIds
import com.icure.cardinal.sdk.model.ListOfIdsAndRev
import com.icure.cardinal.sdk.model.PaginatedList
import com.icure.cardinal.sdk.model.Patient
import com.icure.cardinal.sdk.model.StoredDocumentIdentifier
import com.icure.cardinal.sdk.model.User
import com.icure.cardinal.sdk.model.dao.IdWithValue
import com.icure.cardinal.sdk.model.embed.AccessLevel
import com.icure.cardinal.sdk.model.embed.DelegationTag
import com.icure.cardinal.sdk.model.extensions.autoDelegationsFor
import com.icure.cardinal.sdk.model.extensions.dataOwnerId
import com.icure.cardinal.sdk.model.extensions.toDefaultDelegateOptions
import com.icure.cardinal.sdk.model.filter.CustomFilter
import com.icure.cardinal.sdk.model.requests.RequestedPermission
import com.icure.cardinal.sdk.model.specializations.HexString
import com.icure.cardinal.sdk.model.toStoredDocumentIdentifier
import com.icure.cardinal.sdk.options.ApiConfiguration
import com.icure.cardinal.sdk.options.BasicApiConfiguration
import com.icure.cardinal.sdk.serialization.CalendarItemAbstractFilterSerializer
import com.icure.cardinal.sdk.serialization.SubscriptionSerializer
import com.icure.cardinal.sdk.subscription.EntitySubscription
import com.icure.cardinal.sdk.subscription.EntitySubscriptionConfiguration
import com.icure.cardinal.sdk.subscription.SubscriptionEventType
import com.icure.cardinal.sdk.subscription.WebSocketSubscription
import com.icure.cardinal.sdk.utils.Serialization
import com.icure.cardinal.sdk.utils.currentEpochMs
import com.icure.cardinal.sdk.utils.ensureNonNull
import com.icure.cardinal.sdk.utils.generation.JsMapAsObjectArray
import com.icure.cardinal.sdk.utils.pagination.CollectingSortingCustomViewPageIterator
import com.icure.cardinal.sdk.utils.pagination.CustomViewPageIterator
import com.icure.cardinal.sdk.utils.pagination.IdsPageIterator
import com.icure.cardinal.sdk.utils.pagination.PaginatedListIterator
import com.icure.utils.InternalIcureApi
import kotlinx.coroutines.currentCoroutineContext

@InternalIcureApi
private fun encryptedApiFlavour(
	config: BasicApiConfiguration
): FlavouredApi<EncryptedCalendarItem, EncryptedCalendarItem> = FlavouredApi.encrypted(
	config = config,
)

@InternalIcureApi
private fun decryptedApiFlavour(
	config: ApiConfiguration
): FlavouredApi<EncryptedCalendarItem, DecryptedCalendarItem> = FlavouredApi.decrypted(
	config = config,
	type = EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem,
	encryptors = config.encryptors.calendarItem,
	getRootModelVersion = EncryptedCalendarItem::customisedModelVersion,
)

@InternalIcureApi
private fun tryAndRecoverApiFlavour(
	config: ApiConfiguration
): FlavouredApi<EncryptedCalendarItem, CalendarItem> = FlavouredApi.tryAndRecover(
	config = config,
	type = EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem,
	encryptors = config.encryptors.calendarItem,
	getRootModelVersion = EncryptedCalendarItem::customisedModelVersion,
)

@OptIn(InternalIcureApi::class)
private suspend fun RawCalendarItemApi.doMatchCalendarItemsByCustomFilter(
	groupId: String?,
	filter: CustomFilterOption,
	config: BasicApiConfiguration,
): PaginatedListIterator<String> {
	val (mappedFilter, manifest) = mapCustomFilterOptions(
		filterOption = filter,
		viewManifests = requireNotNull(config.customViewsOptions?.calendarItemManifest) {
			"SDK was not configured for custom views"
		},
		config = config,
		requestGroup = groupId,
		encryptedEntityType = EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem,
	)
	val filterLambda: suspend (filter: CustomFilter) -> PaginatedList<IdWithValue> = if (groupId == null) {
		{
			matchCalendarItemByCustomFilter(it).successBody()
		}
	} else {
		{
			matchCalendarItemsByCustomFilterInGroup(groupId = groupId, it).successBody()
		}
	}
	return if (manifest.keyFieldsComparatorOrder.isEmpty()) {
		CustomViewPageIterator(
			initialFilter = mappedFilter,
			manifest = manifest,
			doFilter = filterLambda,
		)
	} else {
		CollectingSortingCustomViewPageIterator(
			initialFilter = mappedFilter,
			manifest = manifest,
			doFilter = filterLambda,
		)
	}
}

@InternalIcureApi
private abstract class AbstractCalendarItemBasicFlavouredApi<E : CalendarItem>(
	protected val rawApi: RawCalendarItemApi,
	protected open val config: BasicApiConfiguration,
	protected val flavour: FlavouredApi<EncryptedCalendarItem, E>
) : FlavouredApi<EncryptedCalendarItem, E> by flavour {

	protected suspend fun doCreateCalendarItem(groupId: String?, entity: E): E {
		requireIsValidForCreation(entity)
		val encrypted = validateAndMaybeEncrypt(groupId, entity)
		return if (groupId == null) {
			rawApi.createCalendarItem(calendarItemDto = encrypted)
		} else {
			rawApi.createCalendarItemInGroup(groupId = groupId, calendarItemDto = encrypted)
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doCreateCalendarItems(groupId: String?, entities: List<E>): List<E> = skipRequestOnEmptyList(entities) { calendarItems ->
		val encrypted = validateAndMaybeEncrypt(groupId, calendarItems)
		if (groupId == null) {
			rawApi.createCalendarItems(calendarItemDtos = encrypted)
		} else {
			rawApi.createCalendarItemsInGroup(groupId = groupId, calendarItemDtos = encrypted)
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doUndeleteCalendarItemById(groupId: String?, id: String, rev: String): E =
		if (groupId == null) {
			rawApi.undeleteCalendarItem(calendarItemId = id, rev = rev)
		} else {
			rawApi.undeleteCalendarItemInGroup(groupId = groupId, calendarItemId = id, rev = rev)
		}.successBodyOrThrowRevisionConflict().let { maybeDecrypt(groupId, it) }

	protected suspend fun doUndeleteCalendarItemsByIds(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<E> =
		skipRequestOnEmptyList(entityIds) { ids ->
			if (groupId == null) {
				rawApi.undeleteCalendarItems(calendarItemIds = ListOfIdsAndRev(ids))
			} else {
				rawApi.undeleteCalendarItemsInGroup(groupId = groupId, calendarItemIdsAndRevs = ListOfIdsAndRev(ids))
			}.successBody().let { maybeDecrypt(entitiesGroupId = groupId, entities = it) }
		}

	protected suspend fun doModifyCalendarItem(groupId: String?, entity: E): E {
		requireIsValidForModification(entity)
		val encrypted = validateAndMaybeEncrypt(groupId, entity)
		return if (groupId == null) {
			rawApi.modifyCalendarItem(calendarItemDto = encrypted)
		} else {
			rawApi.modifyCalendarItemInGroup(groupId = groupId, calendarItemDto = encrypted)
		}.successBodyOrThrowRevisionConflict().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doModifyCalendarItems(
		groupId: String?,
		entities: List<E>
	): List<E> = skipRequestOnEmptyList(entities) { calendarItems ->
		val encrypted = validateAndMaybeEncrypt(groupId, calendarItems)
		return if (groupId == null) {
			rawApi.modifyCalendarItems(calendarItemDtos = encrypted)
		} else {
			rawApi.modifyCalendarItemsInGroup(groupId = groupId, calendarItemDtos = encrypted)
		}.successBodyOrThrowRevisionConflict().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doGetCalendarItem(groupId: String?, entityId: String): E? =
		if (groupId == null) {
			rawApi.getCalendarItem(calendarItemId = entityId)
		} else {
			rawApi.getCalendarItemInGroup(groupId = groupId, calendarItemId = entityId)
		}.successBodyOrNull404()?.let {
			maybeDecrypt(groupId, it)
		}

	suspend fun doGetCalendarItems(groupId: String?, entityIds: List<String>): List<E> = skipRequestOnEmptyList(entityIds) { ids ->
		if (groupId == null) {
			rawApi.getCalendarItemsWithIds(calendarItemIds = ListOfIds(ids))
		} else {
			rawApi.getCalendarItemsInGroup(groupId = groupId, calendarItemIds = ListOfIds(ids))
		}.successBody().let { maybeDecrypt(groupId, it) }
	}
}

@InternalIcureApi
private class CalendarItemBasicFlavouredApiImpl<E : CalendarItem>(
	rawApi: RawCalendarItemApi,
	config: BasicApiConfiguration,
	flavour: FlavouredApi<EncryptedCalendarItem, E>
) : AbstractCalendarItemBasicFlavouredApi<E>(rawApi, config, flavour), CalendarItemBasicFlavouredApi<E> {

	override suspend fun createCalendarItem(entity: E): E =
		doCreateCalendarItem(groupId = null, entity)

	override suspend fun createCalendarItems(entities: List<E>): List<E> {
		requireIsValidForCreation(entities)
		return doCreateCalendarItems(groupId = null, entities)
	}

	override suspend fun bookCalendarItemCheckingAvailability(entity: E): E {
		requireIsValidForCreation(entity)
		val encrypted = validateAndMaybeEncrypt(null, entity)
		return maybeDecrypt(
			null,
			rawApi.safeBook(calendarItemDto = encrypted).successBody(MissingAvailabilityException)
		)
	}

	override suspend fun modifyCalendarItems(entities: List<E>): List<E> {
		requireIsValidForModification(entities)
		return doModifyCalendarItems(groupId = null, entities = entities)
	}

	override suspend fun undeleteCalendarItemById(id: String, rev: String): E =
		doUndeleteCalendarItemById(groupId = null, id = id, rev = rev)

	override suspend fun undeleteCalendarItemsByIds(entityIds: List<StoredDocumentIdentifier>): List<E> =
		doUndeleteCalendarItemsByIds(groupId = null, entityIds = entityIds)

	override suspend fun modifyCalendarItem(entity: E): E =
		doModifyCalendarItem(groupId = null, entity)

	override suspend fun getCalendarItem(entityId: String): E? =
		doGetCalendarItem(groupId = null, entityId)

	override suspend fun getCalendarItems(entityIds: List<String>): List<E> = doGetCalendarItems(groupId = null, entityIds)
}

@InternalIcureApi
private class CalendarItemBasicFlavouredInGroupApiImpl<E : CalendarItem>(
	rawApi: RawCalendarItemApi,
	config: BasicApiConfiguration,
	flavour: FlavouredApi<EncryptedCalendarItem, E>
) : AbstractCalendarItemBasicFlavouredApi<E>(rawApi, config, flavour), CalendarItemBasicFlavouredInGroupApi<E> {

	override suspend fun createCalendarItem(entity: GroupScoped<E>): GroupScoped<E> =
		GroupScoped(doCreateCalendarItem(entity.groupId, entity.entity), entity.groupId)

	override suspend fun createCalendarItems(entities: List<GroupScoped<E>>): List<GroupScoped<E>> {
		requireIsValidForCreationInGroup(entities)
		return entities.mapUniqueIdentifiablesChunkedByGroup { groupId, batch ->
			doCreateCalendarItems(groupId, batch)
		}
	}

	override suspend fun undeleteCalendarItemById(entityId: GroupScoped<StoredDocumentIdentifier>): GroupScoped<E> =
		GroupScoped(
			entity = doUndeleteCalendarItemById(groupId = entityId.groupId, id = entityId.entity.id, rev = entityId.entity.rev),
			groupId = entityId.groupId
		)

	override suspend fun undeleteCalendarItemsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<E>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, batch ->
			doUndeleteCalendarItemsByIds(groupId = groupId, entityIds = batch)
		}

	override suspend fun modifyCalendarItem(entity: GroupScoped<E>): GroupScoped<E> =
		GroupScoped(
			doModifyCalendarItem(entity.groupId, entity.entity),
			entity.groupId
		)

	override suspend fun modifyCalendarItems(entities: List<GroupScoped<E>>): List<GroupScoped<E>> {
		requireIsValidForModificationInGroup(entities)
		return entities.mapUniqueIdentifiablesChunkedByGroup { groupId, batch ->
			doModifyCalendarItems(groupId, batch)
		}
	}

	override suspend fun getCalendarItem(groupId: String, entityId: String): GroupScoped<E>? =
		doGetCalendarItem(groupId, entityId)?.let { GroupScoped(it, groupId) }

	override suspend fun getCalendarItems(groupId: String, entityIds: List<String>): List<GroupScoped<E>> =
		doGetCalendarItems(groupId, entityIds).map { GroupScoped(it, groupId) }
}

@InternalIcureApi
private abstract class AbstractCalendarItemFlavouredApi<E : CalendarItem>(
	rawApi: RawCalendarItemApi,
	override val config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedCalendarItem, E>,
	protected val dataOwnerApi: DataOwnerApi,
	protected val rawPatientApi: RawPatientApi,
) : AbstractCalendarItemBasicFlavouredApi<E>(rawApi, config, flavour) {

	protected suspend fun doShareWithMany(
		groupId: String?,
		calendarItem: E,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "shareOptions") Map<EntityReferenceInGroup, CalendarItemShareOptions>
	): E =
		config.crypto.entity.simpleShareOrUpdateEncryptedEntityMetadata(
			entityGroupId = groupId,
			entity = calendarItem,
			entityType = EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem,
			delegates = delegates,
			autoRetry = true,
			getUpdatedEntity = { doGetCalendarItem(groupId, it) ?: throw NotFoundException("CalendarItem $it not found") },
			doRequestBulkShareOrUpdate = {
				maybeDecrypt(
					groupId,
					if (groupId == null)
						rawApi.bulkShare(request = it).successBody()
					else
						rawApi.bulkShare(request = it, groupId = groupId).successBody()
				)
			}
		).updatedEntityOrThrow()

	/**
	 * Explores the merge graph reachable from [startPatient] (following [Patient.mergeToPatientId] and
	 * [Patient.mergedIds] in both directions, transitively) breadth-first, level by level, retrieving all
	 * patients of a level in a single bulk request, until a patient that [isTarget] is found or the graph is
	 * exhausted. Merged patients are always in the same group as [startPatient] ([patientGroupId]).
	 * [RawPatientApi.getPatients] already ignores ids that don't correspond to an entity, correspond to an entity
	 * that is not a patient, or correspond to an entity the current data owner can't read.
	 */
	private suspend fun isPatientConnectedByMerge(
		patientGroupId: String?,
		startPatient: Patient,
		isTarget: (patientId: String) -> Boolean,
	): Boolean {
		if (isTarget(startPatient.id)) return true
		val visited = mutableSetOf(startPatient.id)
		var frontier = (setOfNotNull(startPatient.mergeToPatientId) + startPatient.mergedIds) - visited
		while (frontier.isNotEmpty()) {
			if (frontier.any(isTarget)) return true
			visited += frontier
			val frontierIds = ListOfIds(frontier.toList())
			val frontierPatients = if (patientGroupId != null) {
				rawPatientApi.getPatientsInGroup(groupId = patientGroupId, patientIds = frontierIds).successBody()
			} else {
				rawPatientApi.getPatients(patientIds = frontierIds).successBody()
			}
			frontier = frontierPatients.flatMapTo(mutableSetOf()) {
				setOfNotNull(it.mergeToPatientId) + it.mergedIds
			} - visited
		}
		return false
	}

	protected suspend fun doLinkToPatient(
		calendarItemGroupId: String?,
		calendarItem: E,
		patientGroupId: String?,
		patient: Patient,
		shareLinkWithDelegates: Set<EntityReferenceInGroup>,
		secretIdUseOption: SecretIdUseOption,
	): E {
		require(calendarItem.secretForeignKeys.isEmpty()) { "Calendar item ${calendarItem.id} is already fully linked to a patient" }
		val boundGroup = config.getBoundGroup(currentCoroutineContext())
		// Owning entity ids are references to the patient relative to the group of the calendar item
		fun patientReferenceString(patientId: String) = EntityReferenceInGroup(entityId = patientId, groupId = patientGroupId)
			.asReferenceStringInGroup(inGroup = calendarItemGroupId, sdkGroupId = boundGroup)

		val decryptedOwningEntityIds = config.crypto.entity.owningEntityIdsOf(
			calendarItemGroupId,
			calendarItem,
			EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem,
			null
		)
		val calendarItemHasAnyOwningEntityId = config.crypto.securityMetadataDecryptor.hasAnyValueOfType(
			calendarItem,
			SecurityMetadataType.OwningEntityId
		)
		require(decryptedOwningEntityIds.isNotEmpty() || !calendarItemHasAnyOwningEntityId) {
			"Calendar item ${calendarItem.id} is partially linked to a patient, but the current data owner can't decrypt any of its owning entity ids"
		}
		val owningEntityIdsToShare = if (decryptedOwningEntityIds.isEmpty()) {
			// Fully unlinked calendar item: any patient can be used to establish the link.
			setOf(patientReferenceString(patient.id))
		} else {
			// Partially linked calendar item: the provided patient must match the existing link, directly or
			// through a chain of merges, and the already established owning entity ids are reused as-is.
			require(isPatientConnectedByMerge(patientGroupId, patient) { patientReferenceString(it) in decryptedOwningEntityIds }) {
				"Patient ${patient.id} does not match, directly or through a chain of merges, any of the owning entity ids of " +
					"calendar item ${calendarItem.id} that the current data owner can decrypt ($decryptedOwningEntityIds). Note that if the " +
					"calendar item has other owning entity ids that the current data owner can't decrypt this method can't verify if patient " +
					"${patient.id} matches one of those instead."
			}
			decryptedOwningEntityIds
		}

		val currentDataOwnerReference = dataOwnerApi.getCurrentDataOwnerReference()
		val delegates = (shareLinkWithDelegates + currentDataOwnerReference).mapTo(mutableSetOf()) { it.normalized(boundGroup) }
		val newSecretForeignKeys = config.crypto.entity.resolveSecretIdOption(
			patientGroupId,
			patient,
			EntityWithEncryptionMetadataTypeName.Builtin.Patient,
			secretIdUseOption,
		)
		require(decryptedOwningEntityIds.isEmpty() || newSecretForeignKeys.isNotEmpty()) {
			"Calendar item ${calendarItem.id} is already partially linked to a patient: completing the link requires a " +
				"secretIdUseOption that resolves to at least one secret id of patient ${patient.id}."
		}
		val shareResult = config.crypto.entity.bulkShareOrUpdateEncryptedEntityMetadata(
			calendarItemGroupId,
			listOf(
				Pair(
					calendarItem,
					delegates.associateWith {
						DelegateShareOptions(
							shareSecretIds = emptySet(),
							shareEncryptionKeys = emptySet(),
							shareOwningEntityIds = owningEntityIdsToShare,
							requestedPermissions = RequestedPermission.FullRead
						)
					}
				)
			),
			EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem,
			true,
			{ id -> doGetCalendarItem(calendarItemGroupId, id) ?: throw NotFoundException("CalendarItem $id not found") },
			{
				maybeDecrypt(
					calendarItemGroupId,
					if (calendarItemGroupId != null) {
						rawApi.bulkShare(request = it, groupId = calendarItemGroupId).successBody()
					} else {
						rawApi.bulkShare(request = it).successBody()
					}
				)
			}
		)
		val updatedCalendarItem = when {
			shareResult.updatedEntities.firstOrNull()?.id == calendarItem.id ->
				shareResult.updatedEntities.first()
			// Already fully shared with all the requested delegates (can happen when completing a partial
			// link): nothing to update crypto-wise, just get the up-to-date revision to modify.
			shareResult.unmodifiedEntitiesIds.contains(calendarItem.id) ->
				calendarItem
			else -> {
				val errorsForEntity = shareResult.updateErrors.filter { it.entityId == calendarItem.id }
				if (errorsForEntity.isEmpty() || errorsForEntity.none { it is FailedRequestDetails.RequestRejected && it.code == 409 }) {
					throw IllegalStateException("Unexpected error while linking calendar item ${calendarItem.id}")
				} else {
					throw RevisionConflictException()
				}
			}
		}
		val toModify = validateAndMaybeEncrypt(calendarItemGroupId, updatedCalendarItem).copy(secretForeignKeys = newSecretForeignKeys)
		return maybeDecrypt(
			calendarItemGroupId,
			if (calendarItemGroupId != null) {
				rawApi.modifyCalendarItemInGroup(groupId = calendarItemGroupId, calendarItemDto = toModify).successBody()
			} else {
				rawApi.modifyCalendarItem(calendarItemDto = toModify).successBody()
			}
		)
	}

	protected suspend inline fun <T : Any> doFilterCalendarItemsBy(
		groupId: String?,
		filter: FilterOptions<CalendarItem>,
		crossinline mapEntity: (E) -> T
	): PaginatedListIterator<T> =
		IdsPageIterator(
			rawApi.matchCalendarItemsBy(
				filter = mapCalendarItemFilterOptions(
					filter,
					config,
					groupId
				)
			).successBody(),
		) {
			doGetCalendarItems(groupId, it).map { calendarItem -> mapEntity(calendarItem) }
		}
}

@InternalIcureApi
private class CalendarItemFlavouredApiImpl<E : CalendarItem>(
	rawApi: RawCalendarItemApi,
	config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedCalendarItem, E>,
	dataOwnerApi: DataOwnerApi,
	rawPatientApi: RawPatientApi,
) : AbstractCalendarItemFlavouredApi<E>(rawApi, config, flavour, dataOwnerApi, rawPatientApi),
	CalendarItemBasicFlavouredApi<E> by CalendarItemBasicFlavouredApiImpl(rawApi, config, flavour),
	CalendarItemFlavouredApi<E> {

	override suspend fun shareWith(
		delegateId: String,
		calendarItem: E,
		options: CalendarItemShareOptions?,
	): E =
		shareWithMany(calendarItem, mapOf(delegateId to (options ?: CalendarItemShareOptions())))

	override suspend fun shareWithMany(calendarItem: E, delegates: Map<String, CalendarItemShareOptions>): E =
		doShareWithMany(groupId = null, calendarItem, delegates.keyAsLocalDataOwnerReferences())

	override suspend fun linkToPatient(
		calendarItem: E,
		patient: Patient,
		shareLinkWithDelegates: Set<String>,
		secretIdUseOption: SecretIdUseOption,
	): E = doLinkToPatient(
			calendarItemGroupId = null,
			calendarItem = calendarItem,
			patientGroupId = null,
			patient = patient,
			shareLinkWithDelegates = shareLinkWithDelegates.mapTo(mutableSetOf()) {
				EntityReferenceInGroup(entityId = it, groupId = null)
			},
			secretIdUseOption = secretIdUseOption,
		)

	override suspend fun filterCalendarItemsBySorted(filter: SortableFilterOptions<CalendarItem>): PaginatedListIterator<E> =
		filterCalendarItemsBy(filter)

	override suspend fun filterCalendarItemsBy(filter: FilterOptions<CalendarItem>): PaginatedListIterator<E> =
		doFilterCalendarItemsBy(
			groupId = null,
			filter = filter
		) { it }
}

@InternalIcureApi
private class CalendarItemFlavouredInGroupApiImpl<E : CalendarItem>(
	rawApi: RawCalendarItemApi,
	config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedCalendarItem, E>,
	dataOwnerApi: DataOwnerApi,
	rawPatientApi: RawPatientApi,
) : AbstractCalendarItemFlavouredApi<E>(rawApi, config, flavour, dataOwnerApi, rawPatientApi),
	CalendarItemBasicFlavouredInGroupApi<E> by CalendarItemBasicFlavouredInGroupApiImpl(rawApi, config, flavour),
	CalendarItemFlavouredInGroupApi<E> {

	override suspend fun shareWith(
		delegate: EntityReferenceInGroup,
		calendarItem: GroupScoped<E>,
		options: CalendarItemShareOptions?
	): GroupScoped<E> =
		shareWithMany(calendarItem, mapOf(delegate to (options ?: CalendarItemShareOptions())))

	override suspend fun shareWithMany(
		calendarItem: GroupScoped<E>,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "shareOptions") Map<EntityReferenceInGroup, CalendarItemShareOptions>
	): GroupScoped<E> =
		GroupScoped(doShareWithMany(calendarItem.groupId, calendarItem.entity, delegates), calendarItem.groupId)

	override suspend fun linkToPatient(
		calendarItem: GroupScoped<E>,
		patient: GroupScoped<Patient>,
		shareLinkWithDelegates: Set<EntityReferenceInGroup>,
		secretIdUseOption: SecretIdUseOption,
	): GroupScoped<E> = GroupScoped(
			entity = doLinkToPatient(
				calendarItemGroupId = calendarItem.groupId,
				calendarItem = calendarItem.entity,
				patientGroupId = patient.groupId,
				patient = patient.entity,
				shareLinkWithDelegates = shareLinkWithDelegates,
				secretIdUseOption = secretIdUseOption,
			),
			groupId = calendarItem.groupId,
		)

	override suspend fun filterCalendarItemsBySorted(
		groupId: String,
		filter: SortableFilterOptions<CalendarItem>
	): PaginatedListIterator<GroupScoped<E>> =
		filterCalendarItemsBy(groupId, filter)

	override suspend fun filterCalendarItemsBy(
		groupId: String,
		filter: FilterOptions<CalendarItem>
	): PaginatedListIterator<GroupScoped<E>> =
		doFilterCalendarItemsBy(
			groupId,
			filter
		) { GroupScoped(it, groupId) }
}

@InternalIcureApi
private abstract class AbstractCalendarItemBasicFlavourless(
	protected val rawApi: RawCalendarItemApi,
	protected val config: BasicApiConfiguration
) {

	protected suspend fun doDeleteCalendarItemById(groupId: String?, entityId: String, rev: String): StoredDocumentIdentifier =
		if (groupId == null) {
			rawApi.deleteCalendarItem(calendarItemId = entityId, rev = rev)
		} else {
			rawApi.deleteCalendarItemInGroup(groupId = groupId, calendarItemId = entityId, rev = rev)
		}.successBodyOrThrowRevisionConflict().toStoredDocumentIdentifier()

	protected suspend fun doDeleteCalendarItemsByIds(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		skipRequestOnEmptyList(entityIds) { ids ->
			if (groupId == null) {
				rawApi.deleteCalendarItemsWithRev(calendarItemIds = ListOfIdsAndRev(ids))
			} else {
				rawApi.deleteCalendarItemsInGroup(groupId = groupId, calendarItemIdsAndRevs = ListOfIdsAndRev(ids))
			}.successBody().toStoredDocumentIdentifier()
		}

	protected suspend fun doPurgeCalendarItemById(groupId: String?, entityId: String, rev: String) {
		if (groupId == null) {
			rawApi.purgeCalendarItem(calendarItemId = entityId, rev = rev)
		} else {
			rawApi.purgeCalendarItemInGroup(groupId = groupId, calendarItemId = entityId, rev = rev)
		}.successBodyOrThrowRevisionConflict()
	}

	protected suspend fun doPurgeCalendarItemsByIds(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		skipRequestOnEmptyList(entityIds) { ids ->
			if (groupId == null) {
				rawApi.purgeCalendarItems(calendarItemIds = ListOfIdsAndRev(ids))
			} else {
				rawApi.purgeCalendarItemsInGroup(groupId = groupId, calendarItemIdsAndRevs = ListOfIdsAndRev(ids))
			}.successBody().toStoredDocumentIdentifier()
		}

	protected suspend fun doGetDataOwnersWithAccessTo(groupId: String?, calendarItem: CalendarItem): EntityAccessInformation =
		config.crypto.entityAccessInformationProvider.getDataOwnersWithAccessTo(
			groupId,
			calendarItem,
			EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem,
		)
}

@InternalIcureApi
private class CalendarItemBasicFlavourlessApiImpl(
	rawApi: RawCalendarItemApi,
	config: BasicApiConfiguration
) : AbstractCalendarItemBasicFlavourless(rawApi, config), CalendarItemBasicFlavourlessApi {

	override suspend fun deleteCalendarItemById(entityId: String, rev: String): StoredDocumentIdentifier =
		doDeleteCalendarItemById(groupId = null, entityId, rev)

	override suspend fun deleteCalendarItemsByIds(entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		doDeleteCalendarItemsByIds(groupId = null, entityIds)

	override suspend fun purgeCalendarItemById(id: String, rev: String) {
		doPurgeCalendarItemById(groupId = null, entityId = id, rev = rev)
	}

	override suspend fun purgeCalendarItemsByIds(entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		doPurgeCalendarItemsByIds(groupId = null, entityIds = entityIds)

	override suspend fun getDataOwnersWithAccessTo(calendarItem: CalendarItem): EntityAccessInformation =
		doGetDataOwnersWithAccessTo(groupId = null, calendarItem = calendarItem)
}

@InternalIcureApi
private class CalendarItemBasicFlavourlessInGroupApiImpl(
	rawApi: RawCalendarItemApi,
	config: BasicApiConfiguration
) : AbstractCalendarItemBasicFlavourless(rawApi, config), CalendarItemBasicFlavourlessInGroupApi {
	override suspend fun deleteCalendarItemById(entityId: GroupScoped<StoredDocumentIdentifier>): GroupScoped<StoredDocumentIdentifier> =
		GroupScoped(doDeleteCalendarItemById(entityId.groupId, entityId.entity.id, entityId.entity.rev), entityId.groupId)

	override suspend fun deleteCalendarItemsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<StoredDocumentIdentifier>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, entities ->
			doDeleteCalendarItemsByIds(groupId, entities)
		}

	override suspend fun purgeCalendarItemById(entityId: GroupScoped<StoredDocumentIdentifier>) {
		doPurgeCalendarItemById(groupId = entityId.groupId, entityId = entityId.entity.id, rev = entityId.entity.rev)
	}

	override suspend fun purgeCalendarItemsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<StoredDocumentIdentifier>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, batch ->
			doPurgeCalendarItemsByIds(groupId, batch)
		}

	override suspend fun getDataOwnersWithAccessTo(calendarItem: GroupScoped<CalendarItem>): EntityAccessInformation =
		doGetDataOwnersWithAccessTo(groupId = calendarItem.groupId, calendarItem = calendarItem.entity)
}

@InternalIcureApi
internal fun initCalendarItemApi(
	rawApi: RawCalendarItemApi,
	dataOwnerApi: DataOwnerApi,
	rawPatientApi: RawPatientApi,
	config: ApiConfiguration
): CalendarItemApi {
	val decryptedFlavour = decryptedApiFlavour(config)
	val encryptedFlavour = encryptedApiFlavour(config)
	val tryAndRecoverFlavour = tryAndRecoverApiFlavour(config)
	return CalendarItemApiImpl(
		rawApi = rawApi,
		config = config,
		dataOwnerApi = dataOwnerApi,
		rawPatientApi = rawPatientApi,
		encryptedFlavour = encryptedFlavour,
		decryptedFlavour = decryptedFlavour,
		tryAndRecoverFlavour = tryAndRecoverFlavour
	)
}

@InternalIcureApi
private class CalendarItemApiImpl(
	private val rawApi: RawCalendarItemApi,
	private val config: ApiConfiguration,
	private val dataOwnerApi: DataOwnerApi,
	private val rawPatientApi: RawPatientApi,
	private val encryptedFlavour: FlavouredApi<EncryptedCalendarItem, EncryptedCalendarItem>,
	private val decryptedFlavour: FlavouredApi<EncryptedCalendarItem, DecryptedCalendarItem>,
	private val tryAndRecoverFlavour: FlavouredApi<EncryptedCalendarItem, CalendarItem>
) : CalendarItemApi,
	CalendarItemBasicFlavourlessApi by CalendarItemBasicFlavourlessApiImpl(rawApi, config),
	CalendarItemFlavouredApi<DecryptedCalendarItem> by CalendarItemFlavouredApiImpl(rawApi, config, decryptedFlavour, dataOwnerApi, rawPatientApi) {
	override val encrypted: CalendarItemFlavouredApi<EncryptedCalendarItem> =
		CalendarItemFlavouredApiImpl(rawApi, config, encryptedFlavour, dataOwnerApi, rawPatientApi)

	override val tryAndRecover: CalendarItemFlavouredApi<CalendarItem> =
		CalendarItemFlavouredApiImpl(rawApi, config, tryAndRecoverFlavour, dataOwnerApi, rawPatientApi)

	override val inGroup: CalendarItemInGroupApi = object : CalendarItemInGroupApi,
		CalendarItemBasicFlavourlessInGroupApi by CalendarItemBasicFlavourlessInGroupApiImpl(rawApi, config),
		CalendarItemFlavouredInGroupApi<DecryptedCalendarItem> by CalendarItemFlavouredInGroupApiImpl(rawApi, config, decryptedFlavour, dataOwnerApi, rawPatientApi) {
		override val encrypted: CalendarItemFlavouredInGroupApi<EncryptedCalendarItem> =
			CalendarItemFlavouredInGroupApiImpl(rawApi, config, encryptedFlavour, dataOwnerApi, rawPatientApi)
		override val tryAndRecover: CalendarItemFlavouredInGroupApi<CalendarItem> =
			CalendarItemFlavouredInGroupApiImpl(rawApi, config, tryAndRecoverFlavour, dataOwnerApi, rawPatientApi)

		override suspend fun decrypt(calendarItems: List<GroupScoped<EncryptedCalendarItem>>): List<GroupScoped<DecryptedCalendarItem>> =
			calendarItems.mapExactlyChunkedByGroup { groupId, entities ->
				decryptedFlavour.maybeDecrypt(groupId, entities)
			}

		override suspend fun tryDecrypt(calendarItems: List<GroupScoped<EncryptedCalendarItem>>): List<GroupScoped<CalendarItem>> =
			calendarItems.mapExactlyChunkedByGroup { groupId, entities ->
				tryAndRecoverFlavour.maybeDecrypt(groupId, entities)
			}

		override suspend fun encryptOrValidate(calendarItems: List<GroupScoped<CalendarItem>>): List<GroupScoped<EncryptedCalendarItem>> =
			calendarItems.mapExactlyChunkedByGroup { groupId, entities ->
				tryAndRecoverFlavour.validateAndMaybeEncrypt(groupId, entities)
			}

		override suspend fun withEncryptionMetadata(
			entityGroupId: String,
			base: DecryptedCalendarItem?,
			patient: GroupScoped<Patient>?,
			user: User?,
			delegates: @JsMapAsObjectArray(
				keyEntryName = "delegate",
				valueEntryName = "accessLevel",
			) Map<EntityReferenceInGroup, AccessLevel>,
			secretId: SecretIdUseOption,
			alternateRootDelegateReference: EntityReferenceInGroup?,
		): GroupScoped<DecryptedCalendarItem> =
			GroupScoped(
				doWithEncryptionMetadata(
					entityGroupId = entityGroupId,
					base = base,
					patientInGroup = patient?.let { Pair(it.entity, it.groupId) },
					user = user,
					delegates = delegates,
					secretId = secretId,
					alternateRootDataOwnerReference = alternateRootDelegateReference,
				),
				entityGroupId,
			)

		override suspend fun withEncryptionMetadataAndDelegates(
			entityGroupId: String,
			base: DecryptedCalendarItem?,
			patient: GroupScoped<Patient>?,
			delegates: @JsMapAsObjectArray(
				keyEntryName = "delegate",
				valueEntryName = "delegateOptions",
			) Map<EntityReferenceInGroup, CalendarItemDelegateOptions>,
			user: User?,
			secretId: SecretIdUseOption,
			alternateRootDelegateReference: EntityReferenceInGroup?,
		): GroupScoped<DecryptedCalendarItem> =
			GroupScoped(
				doWithEncryptionMetadataAndDelegates(
					entityGroupId = entityGroupId,
					base = base,
					patientInGroup = patient?.let { Pair(it.entity, it.groupId) },
					user = user,
					delegates = delegates,
					secretId = secretId,
					alternateRootDataOwnerReference = alternateRootDelegateReference,
				),
				entityGroupId,
			)

		override suspend fun decryptPatientIdOf(calendarItem: GroupScoped<CalendarItem>): Set<EntityReferenceInGroup> =
			doDecryptPatientIdOf(calendarItem.groupId, calendarItem.entity).withExplicitBoundGroup(config)

		override suspend fun createDelegationDeAnonymizationMetadata(
			entity: GroupScoped<CalendarItem>,
			delegates: Set<EntityReferenceInGroup>,
		) =
			doCreateDelegationDeAnonymizationMetadata(entity.groupId, entity.entity, delegates)

		override suspend fun getEncryptionKeysOf(calendarItem: GroupScoped<CalendarItem>): Set<HexString> =
			doGetEncryptionKeysOf(calendarItem.groupId, calendarItem.entity)

		override suspend fun getSecretIdsOf(calendarItem: GroupScoped<CalendarItem>): Map<String, Set<EntityReferenceInGroup>> =
			doGetSecretIdsOf(calendarItem.groupId, calendarItem.entity)

		override suspend fun hasWriteAccess(calendarItem: GroupScoped<CalendarItem>): Boolean =
			doHasWriteAccess(calendarItem.groupId, calendarItem.entity)

		override suspend fun matchCalendarItemsBy(groupId: String, filter: FilterOptions<CalendarItem>): List<String> =
			doMatchCalendarItemsBy(groupId, filter)

		override suspend fun matchCalendarItemsBySorted(
			groupId: String,
			filter: SortableFilterOptions<CalendarItem>,
		): List<String> = doMatchCalendarItemsBySorted(groupId, filter)

		override suspend fun getCalendarItemsOccupancyByPeriodForHealthcareParty(
			groupId: String,
			startDate: Long,
			endDate: Long,
			hcPartyId: String,
			extensionInDays: Int?
		): List<CalendarItemOccupancy> = doGetCalendarItemsOccupancyByPeriodForHealthcareParty(
			groupId = groupId,
			startDate = startDate,
			endDate = endDate,
			hcPartyId = hcPartyId,
			extensionInDays = extensionInDays,
		)

		override suspend fun getCalendarItemsOccupancyByPeriodForSelf(
			groupId: String,
			startDate: Long,
			endDate: Long,
			extensionInDays: Int?
		): List<CalendarItemOccupancy> {
			val currentHcPartyReference = config.crypto.dataOwnerApi.getCurrentDataOwnerReference()
			return doGetCalendarItemsOccupancyByPeriodForHealthcareParty(
				groupId = groupId,
				startDate = startDate,
				endDate = endDate,
				hcPartyId = currentHcPartyReference.asReferenceStringInGroup(groupId, null),
				extensionInDays = extensionInDays,
			)
		}

		override suspend fun getCalendarItemsOccupancyByPeriodAndAgendaId(
			groupId: String,
			startDate: Long,
			endDate: Long,
			agendaId: String,
			extensionInDays: Int?
		): List<CalendarItemOccupancy> = doGetCalendarItemsOccupancyByPeriodAndAgendaId(
			groupId = groupId,
			startDate = startDate,
			endDate = endDate,
			agendaId = agendaId,
			extensionInDays = extensionInDays,
		)

		override suspend fun matchCalendarItemsByCustomFilter(groupId: String, filter: CustomFilterOption): PaginatedListIterator<String> =
			rawApi.doMatchCalendarItemsByCustomFilter(
				groupId = groupId,
				filter = filter,
				config = config,
			)
	}

	private val crypto get() = config.crypto

	override suspend fun withEncryptionMetadata(
		base: DecryptedCalendarItem?,
		patient: Patient?,
		user: User?,
		delegates: Map<String, AccessLevel>,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?,
	) =
		doWithEncryptionMetadata(
			entityGroupId = null,
			base = base,
			patientInGroup = patient?.let { Pair(it, null) },
			user = user,
			delegates = delegates.keyAsLocalDataOwnerReferences(),
			secretId = secretId,
			alternateRootDataOwnerReference = alternateRootDelegateId?.let { EntityReferenceInGroup(it, null) }
		)

	override suspend fun withEncryptionMetadataAndDelegates(
		base: DecryptedCalendarItem?,
		patient: Patient?,
		delegates: Map<String, CalendarItemDelegateOptions>,
		user: User?,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?,
	) =
		doWithEncryptionMetadataAndDelegates(
			entityGroupId = null,
			base = base,
			patientInGroup = patient?.let { Pair(it, null) },
			user = user,
			delegates = delegates.keyAsLocalDataOwnerReferences(),
			secretId = secretId,
			alternateRootDataOwnerReference = alternateRootDelegateId?.let { EntityReferenceInGroup(it, null) }
		)

	private suspend fun doWithEncryptionMetadata(
		entityGroupId: String?,
		base: DecryptedCalendarItem?,
		patientInGroup: Pair<Patient, String?>?,
		user: User?,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "accessLevel") Map<EntityReferenceInGroup, AccessLevel>,
		secretId: SecretIdUseOption,
		alternateRootDataOwnerReference: EntityReferenceInGroup?
	): DecryptedCalendarItem =
		doWithEncryptionMetadataAndDelegates(
			entityGroupId = entityGroupId,
			base = base,
			patientInGroup = patientInGroup,
			user = user,
			delegates = delegates.mapValues { it.value.toDefaultDelegateOptions() },
			secretId = secretId,
			alternateRootDataOwnerReference = alternateRootDataOwnerReference,
		)

	private suspend fun doWithEncryptionMetadataAndDelegates(
		entityGroupId: String?,
		base: DecryptedCalendarItem?,
		patientInGroup: Pair<Patient, String?>?,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "delegateOptions") Map<EntityReferenceInGroup, DelegateOptions>,
		user: User?,
		secretId: SecretIdUseOption,
		alternateRootDataOwnerReference: EntityReferenceInGroup?
	): DecryptedCalendarItem =
		crypto.entity.entityWithInitializedEncryptedMetadata(
			entityGroupId = entityGroupId,
			entity = (base ?: DecryptedCalendarItem(crypto.primitives.strongRandom.randomUUID())).copy(
				created = base?.created ?: currentEpochMs(),
				modified = base?.modified ?: currentEpochMs(),
				responsible = base?.responsible ?: user?.takeIf { config.autofillAuthor }?.dataOwnerId,
				author = base?.author ?: user?.id?.takeIf { config.autofillAuthor },
			),
			entityType = EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem,
			owningEntityDetails = patientInGroup?.let { (patient, patientGroup) ->
				OwningEntityDetails(
					patientGroup,
					patient.id,
					crypto.entity.resolveSecretIdOption(
						patientGroup,
						patient,
						EntityWithEncryptionMetadataTypeName.Builtin.Patient,
						secretId
					)
				)
			},
			initializeEncryptionKey = true,
			autoDelegations = delegates + user?.autoDelegationsFor(DelegationTag.MedicalInformation).orEmpty().keyAsLocalDataOwnerReferences(),
			alternateRootDataOwnerReference = alternateRootDataOwnerReference,
		).updatedEntity

	override suspend fun getEncryptionKeysOf(calendarItem: CalendarItem): Set<HexString> =
		doGetEncryptionKeysOf(null, calendarItem)

	private suspend fun doGetEncryptionKeysOf(groupId: String?, calendarItem: CalendarItem): Set<HexString> =
		crypto.entity.encryptionKeysOf(groupId, calendarItem, EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem, null)

	override suspend fun getSecretIdsOf(calendarItem: CalendarItem): Map<String, Set<EntityReferenceInGroup>> =
		doGetSecretIdsOf(null, calendarItem)

	private suspend fun doGetSecretIdsOf(groupId: String?, calendarItem: CalendarItem): Map<String, Set<EntityReferenceInGroup>> =
		ensureNonNull(
			crypto.entity.secretIdsWithDataOwnersInfo(groupId, listOf(calendarItem), EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem).values.singleOrNull()
		) {
			"Method secretIdsWithDataOwnersInfo should have returned single item for single calendar item"
		}

	override suspend fun hasWriteAccess(calendarItem: CalendarItem): Boolean =
		doHasWriteAccess(null, calendarItem)

	private suspend fun doHasWriteAccess(groupId: String?, calendarItem: CalendarItem): Boolean =
		crypto.entity.hasWriteAccess(groupId, calendarItem, EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem)

	override suspend fun decryptPatientIdOf(calendarItem: CalendarItem): Set<EntityReferenceInGroup> =
		doDecryptPatientIdOf(null, calendarItem)

	private suspend fun doDecryptPatientIdOf(groupId: String?, calendarItem: CalendarItem): Set<EntityReferenceInGroup> =
		crypto.entity.owningEntityIdsOf(
			groupId,
			calendarItem,
			EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem,
			null
		).mapTo(mutableSetOf()) {
			crypto.entity.parseReference(groupId, it)
		}

	override suspend fun createDelegationDeAnonymizationMetadata(entity: CalendarItem, delegates: Set<String>) =
		doCreateDelegationDeAnonymizationMetadata(null, entity, delegates.asLocalDataOwnerReferences())

	private suspend fun doCreateDelegationDeAnonymizationMetadata(
		entityGroupId: String?,
		entity: CalendarItem,
		delegates: Set<EntityReferenceInGroup>
	) {
		crypto.delegationsDeAnonymization.createOrUpdateDeAnonymizationInfo(entityGroupId, entity, EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem, delegates)
	}

	override suspend fun decrypt(calendarItems: List<EncryptedCalendarItem>): List<DecryptedCalendarItem> =
		decryptedFlavour.maybeDecrypt(null, calendarItems)

	override suspend fun tryDecrypt(calendarItems: List<EncryptedCalendarItem>): List<CalendarItem> =
		tryAndRecoverFlavour.maybeDecrypt(null, calendarItems)

	override suspend fun encryptOrValidate(calendarItems: List<CalendarItem>): List<EncryptedCalendarItem> =
		tryAndRecoverFlavour.validateAndMaybeEncrypt(null, calendarItems)

	override suspend fun matchCalendarItemsBy(filter: FilterOptions<CalendarItem>): List<String> =
		doMatchCalendarItemsBy(null, filter)

	private suspend fun doMatchCalendarItemsBy(groupId: String?, filter: FilterOptions<CalendarItem>): List<String> =
		if (groupId == null) {
			rawApi.matchCalendarItemsBy(
				filter = mapCalendarItemFilterOptions(
					filter,
					config,
					groupId
				)
			).successBody()
		} else {
			rawApi.matchCalendarItemsInGroupBy(
				filter = mapCalendarItemFilterOptions(
					filter,
					config,
					groupId
				),
				groupId = groupId,
			).successBody()
		}

	override suspend fun matchCalendarItemsBySorted(filter: SortableFilterOptions<CalendarItem>): List<String> =
		doMatchCalendarItemsBySorted(null, filter)

	private suspend fun doMatchCalendarItemsBySorted(
		groupId: String?,
		filter: SortableFilterOptions<CalendarItem>
	): List<String> =
		doMatchCalendarItemsBy(groupId, filter)

	override suspend fun shareCalendarItemsByIds(
		calendarItemIds: List<String>,
		delegates: Map<String, CalendarItemShareOptions>
	): BulkShareByIdsResult {
		val distinctIds = calendarItemIds.toSet()
		if (distinctIds.isEmpty() || delegates.isEmpty()) {
			return BulkShareByIdsResult(emptySet(), emptyMap(), emptyMap(), emptyList())
		}
		val normalizedDelegates = delegates.mapKeys { EntityReferenceInGroup(it.key) }
		val stubs = rawApi.findCalendarItemsDelegationsStubsByIds(calendarItemIds = ListOfIds(distinctIds.toList())).successBody()
		val result = config.crypto.entity.simpleBulkShareOrUpdateEncryptedEntityMetadataNoEntities(
			entities = stubs,
			entitiesType = EntityWithEncryptionMetadataTypeName.Builtin.CalendarItem,
			delegates = normalizedDelegates,
			autoRetry = true,
			getUpdatedEntity = { rawApi.getCalendarItem(calendarItemId = it).successBody().asIcureStub() },
			doRequestBulkShareOrUpdate = { params -> rawApi.bulkShareMinimal(request = params).successBody() }
		)
		return result.toBulkShareByIdsResult(distinctIds, stubs.mapTo(mutableSetOf()) { it.id }, normalizedDelegates.keys)
	}

	override suspend fun getCalendarItemsOccupancyByPeriodForHealthcareParty(
		startDate: Long,
		endDate: Long,
		hcPartyId: String,
		extensionInDays: Int?
	): List<CalendarItemOccupancy> = doGetCalendarItemsOccupancyByPeriodForHealthcareParty(
		groupId = null,
		startDate = startDate,
		endDate = endDate,
		hcPartyId = hcPartyId,
		extensionInDays = extensionInDays,
	)

	override suspend fun getCalendarItemsOccupancyByPeriodForSelf(
		startDate: Long,
		endDate: Long,
		extensionInDays: Int?
	): List<CalendarItemOccupancy> {
		val currentHcPartyId = config.crypto.dataOwnerApi.getCurrentDataOwnerId()
		return doGetCalendarItemsOccupancyByPeriodForHealthcareParty(
			groupId = null,
			startDate = startDate,
			endDate = endDate,
			hcPartyId = currentHcPartyId,
			extensionInDays = extensionInDays,
		)
	}

	private suspend fun doGetCalendarItemsOccupancyByPeriodForHealthcareParty(
		groupId: String?,
		startDate: Long,
		endDate: Long,
		hcPartyId: String,
		extensionInDays: Int? = null,
	): List<CalendarItemOccupancy> = if (groupId == null) {
		rawApi.getCalendarItemsOccupancyByPeriodAndHcPartyId(
			startDate = startDate,
			endDate = endDate,
			hcPartyId = hcPartyId,
			extensionInDays = extensionInDays
		).successBody()
	} else {
		rawApi.getCalendarItemsOccupancyByPeriodAndHcPartyIdInGroup(
			groupId = groupId,
			startDate = startDate,
			endDate = endDate,
			hcPartyId = hcPartyId,
			extensionInDays = extensionInDays
		).successBody()
	}

	override suspend fun getCalendarItemsOccupancyByPeriodAndAgendaId(
		startDate: Long,
		endDate: Long,
		agendaId: String,
		extensionInDays: Int?
	): List<CalendarItemOccupancy> = doGetCalendarItemsOccupancyByPeriodAndAgendaId(
		groupId = null,
		startDate = startDate,
		endDate = endDate,
		agendaId = agendaId,
		extensionInDays = extensionInDays,
	)

	private suspend fun doGetCalendarItemsOccupancyByPeriodAndAgendaId(
		groupId: String?,
		startDate: Long,
		endDate: Long,
		agendaId: String,
		extensionInDays: Int? = null,
	): List<CalendarItemOccupancy> = if (groupId == null) {
		rawApi.getCalendarItemsOccupancyByPeriodAndAgendaId(
			startDate = startDate,
			endDate = endDate,
			agendaId = agendaId,
			extensionInDays = extensionInDays
		).successBody()
	} else {
		rawApi.getCalendarItemsOccupancyByPeriodAndAgendaIdInGroup(
			groupId = groupId,
			startDate = startDate,
			endDate = endDate,
			agendaId = agendaId,
			extensionInDays = extensionInDays
		).successBody()
	}

	override suspend fun subscribeToEvents(
		events: Set<SubscriptionEventType>,
		filter: FilterOptions<CalendarItem>,
		subscriptionConfig: EntitySubscriptionConfiguration?
	): EntitySubscription<EncryptedCalendarItem> {
		return WebSocketSubscription.initialize(
			client = config.rawApiConfig.httpClient,
			hostname = config.apiUrl,
			path = "/ws/v2/notification/subscribe",
			clientJson = config.rawApiConfig.json,
			entitySerializer = EncryptedCalendarItem.serializer(),
			events = events,
			filter = mapCalendarItemFilterOptions(
				filter,
				config,
				null
			),
			qualifiedName = CalendarItem.KRAKEN_QUALIFIED_NAME,
			subscriptionRequestSerializer = {
				Serialization.json.encodeToString(SubscriptionSerializer(CalendarItemAbstractFilterSerializer), it)
			},
			webSocketAuthProvider = config.requireWebSocketAuthProvider(),
			config = subscriptionConfig
		)
	}

	override suspend fun matchCalendarItemsByCustomFilter(filter: CustomFilterOption): PaginatedListIterator<String> =
		rawApi.doMatchCalendarItemsByCustomFilter(
			groupId = null,
			filter = filter,
			config = config,
		)
}

@InternalIcureApi
internal fun initCalendarItemBasicApi(
	rawApi: RawCalendarItemApi,
	config: BasicApiConfiguration
): CalendarItemBasicApi = CalendarItemBasicApiImpl(
	rawApi,
	config,
	encryptedApiFlavour(config)
)

@InternalIcureApi
private class CalendarItemBasicApiImpl(
	private val rawApi: RawCalendarItemApi,
	private val config: BasicApiConfiguration,
	private val encryptedFlavour: FlavouredApi<EncryptedCalendarItem, EncryptedCalendarItem>,
) : CalendarItemBasicApi,
	CalendarItemBasicFlavouredApi<EncryptedCalendarItem> by CalendarItemBasicFlavouredApiImpl(rawApi, config, encryptedFlavour),
	CalendarItemBasicFlavourlessApi by CalendarItemBasicFlavourlessApiImpl(rawApi, config) {
	override val inGroup: CalendarItemBasicInGroupApi = object : CalendarItemBasicInGroupApi,
		CalendarItemBasicFlavourlessInGroupApi by CalendarItemBasicFlavourlessInGroupApiImpl(rawApi, config),
		CalendarItemBasicFlavouredInGroupApi<EncryptedCalendarItem> by CalendarItemBasicFlavouredInGroupApiImpl(rawApi, config, encryptedFlavour) {

		override suspend fun matchCalendarItemsBy(
			groupId: String,
			filter: BaseFilterOptions<CalendarItem>
		): List<String> =
			doMatchCalendarItemsBy(groupId, filter)

		override suspend fun matchCalendarItemsBySorted(
			groupId: String,
			filter: BaseSortableFilterOptions<CalendarItem>
		): List<String> =
			matchCalendarItemsBy(groupId, filter)

		override suspend fun filterCalendarItemsBy(
			groupId: String,
			filter: BaseFilterOptions<CalendarItem>
		): PaginatedListIterator<GroupScoped<EncryptedCalendarItem>> =
			IdsPageIterator(
				doMatchCalendarItemsBy(groupId, filter),
			) { getCalendarItems(groupId, it) }

		override suspend fun filterCalendarItemsBySorted(
			groupId: String,
			filter: BaseSortableFilterOptions<CalendarItem>
		): PaginatedListIterator<GroupScoped<EncryptedCalendarItem>> =
			filterCalendarItemsBy(groupId, filter)

		override suspend fun getCalendarItemsOccupancyByPeriodForHealthcareParty(
			groupId: String,
			startDate: Long,
			endDate: Long,
			hcPartyId: String,
			extensionInDays: Int?
		): List<CalendarItemOccupancy> = doGetCalendarItemsOccupancyByPeriodForHealthcareParty(
			groupId = groupId,
			startDate = startDate,
			endDate = endDate,
			hcPartyId = hcPartyId,
			extensionInDays = extensionInDays,
		)

		override suspend fun getCalendarItemsOccupancyByPeriodForSelf(
			groupId: String,
			startDate: Long,
			endDate: Long,
			extensionInDays: Int?
		): List<CalendarItemOccupancy> {
			val currentHcPartyReference = (config as? ApiConfiguration)?.crypto?.dataOwnerApi?.getCurrentDataOwnerReference()
				?: throw IllegalStateException("Cannot retrieve current data owner reference")
			return doGetCalendarItemsOccupancyByPeriodForHealthcareParty(
				groupId = groupId,
				startDate = startDate,
				endDate = endDate,
				hcPartyId = currentHcPartyReference.asReferenceStringInGroup(groupId, null),
				extensionInDays = extensionInDays,
			)
		}

		override suspend fun getCalendarItemsOccupancyByPeriodAndAgendaId(
			groupId: String,
			startDate: Long,
			endDate: Long,
			agendaId: String,
			extensionInDays: Int?
		): List<CalendarItemOccupancy> = doGetCalendarItemsOccupancyByPeriodAndAgendaId(
			groupId = groupId,
			startDate = startDate,
			endDate = endDate,
			agendaId = agendaId,
			extensionInDays = extensionInDays,
		)

		override suspend fun matchCalendarItemsByCustomFilter(groupId: String, filter: BasicCustomFilterOption): PaginatedListIterator<String> =
			rawApi.doMatchCalendarItemsByCustomFilter(
				groupId = groupId,
				filter = filter,
				config = config,
			)
	}

	override suspend fun matchCalendarItemsBy(filter: BaseFilterOptions<CalendarItem>): List<String> =
		doMatchCalendarItemsBy(null, filter)

	override suspend fun matchCalendarItemsBySorted(filter: BaseSortableFilterOptions<CalendarItem>): List<String> =
		matchCalendarItemsBy(filter)

	override suspend fun filterCalendarItemsBy(filter: BaseFilterOptions<CalendarItem>): PaginatedListIterator<EncryptedCalendarItem> =
		IdsPageIterator(
			doMatchCalendarItemsBy(groupId = null, filter),
		) { getCalendarItems(it) }


	override suspend fun filterCalendarItemsBySorted(filter: BaseSortableFilterOptions<CalendarItem>): PaginatedListIterator<EncryptedCalendarItem> =
		filterCalendarItemsBy(filter)

	private suspend fun doMatchCalendarItemsBy(groupId: String?, filter: BaseFilterOptions<CalendarItem>): List<String> =
		if (groupId == null) {
			rawApi.matchCalendarItemsBy(
				filter = mapCalendarItemFilterOptions(
					filter,
					config,
					groupId
				)
			).successBody()
		} else {
			rawApi.matchCalendarItemsInGroupBy(
				filter = mapCalendarItemFilterOptions(
					filter,
					config,
					groupId
				),
				groupId = groupId,
			).successBody()
		}

	override suspend fun getCalendarItemsOccupancyByPeriodForHealthcareParty(
		startDate: Long,
		endDate: Long,
		hcPartyId: String,
		extensionInDays: Int?
	): List<CalendarItemOccupancy> = doGetCalendarItemsOccupancyByPeriodForHealthcareParty(
		groupId = null,
		startDate = startDate,
		endDate = endDate,
		hcPartyId = hcPartyId,
		extensionInDays = extensionInDays,
	)

	override suspend fun getCalendarItemsOccupancyByPeriodForSelf(
		startDate: Long,
		endDate: Long,
		extensionInDays: Int?
	): List<CalendarItemOccupancy> {
		val currentHcPartyId = (config as? ApiConfiguration)?.crypto?.dataOwnerApi?.getCurrentDataOwnerId()
			?: throw IllegalStateException("Cannot retrieve current data owner id")
		return doGetCalendarItemsOccupancyByPeriodForHealthcareParty(
			groupId = null,
			startDate = startDate,
			endDate = endDate,
			hcPartyId = currentHcPartyId,
			extensionInDays = extensionInDays,
		)
	}

	private suspend fun doGetCalendarItemsOccupancyByPeriodForHealthcareParty(
		groupId: String?,
		startDate: Long,
		endDate: Long,
		hcPartyId: String,
		extensionInDays: Int? = null,
	): List<CalendarItemOccupancy> = if (groupId == null) {
		rawApi.getCalendarItemsOccupancyByPeriodAndHcPartyId(
			startDate = startDate,
			endDate = endDate,
			hcPartyId = hcPartyId,
			extensionInDays = extensionInDays
		).successBody()
	} else {
		rawApi.getCalendarItemsOccupancyByPeriodAndHcPartyIdInGroup(
			groupId = groupId,
			startDate = startDate,
			endDate = endDate,
			hcPartyId = hcPartyId,
			extensionInDays = extensionInDays
		).successBody()
	}

	override suspend fun getCalendarItemsOccupancyByPeriodAndAgendaId(
		startDate: Long,
		endDate: Long,
		agendaId: String,
		extensionInDays: Int?
	): List<CalendarItemOccupancy> = doGetCalendarItemsOccupancyByPeriodAndAgendaId(
		groupId = null,
		startDate = startDate,
		endDate = endDate,
		agendaId = agendaId,
		extensionInDays = extensionInDays,
	)

	private suspend fun doGetCalendarItemsOccupancyByPeriodAndAgendaId(
		groupId: String?,
		startDate: Long,
		endDate: Long,
		agendaId: String,
		extensionInDays: Int? = null,
	) = if (groupId == null) {
		rawApi.getCalendarItemsOccupancyByPeriodAndAgendaId(
			startDate = startDate,
			endDate = endDate,
			agendaId = agendaId,
			extensionInDays = extensionInDays
		).successBody()
	} else {
		rawApi.getCalendarItemsOccupancyByPeriodAndAgendaIdInGroup(
			groupId = groupId,
			startDate = startDate,
			endDate = endDate,
			agendaId = agendaId,
			extensionInDays = extensionInDays
		).successBody()
	}

	override suspend fun subscribeToEvents(
		events: Set<SubscriptionEventType>,
		filter: FilterOptions<CalendarItem>,
		subscriptionConfig: EntitySubscriptionConfiguration?
	): EntitySubscription<EncryptedCalendarItem> {
		return WebSocketSubscription.initialize(
			client = config.rawApiConfig.httpClient,
			hostname = config.apiUrl,
			path = "/ws/v2/notification/subscribe",
			clientJson = config.rawApiConfig.json,
			entitySerializer = EncryptedCalendarItem.serializer(),
			events = events,
			filter = mapCalendarItemFilterOptions(filter, config, null),
			qualifiedName = CalendarItem.KRAKEN_QUALIFIED_NAME,
			subscriptionRequestSerializer = {
				Serialization.json.encodeToString(SubscriptionSerializer(CalendarItemAbstractFilterSerializer), it)
			},
			webSocketAuthProvider = config.requireWebSocketAuthProvider(),
			config = subscriptionConfig
		)
	}

	override suspend fun matchCalendarItemsByCustomFilter(filter: BasicCustomFilterOption): PaginatedListIterator<String> =
		rawApi.doMatchCalendarItemsByCustomFilter(
			groupId = null,
			filter = filter,
			config = config,
		)
}
