package com.icure.cardinal.sdk.api.impl

import com.icure.cardinal.sdk.api.HealthElementApi
import com.icure.cardinal.sdk.api.HealthElementBasicApi
import com.icure.cardinal.sdk.api.HealthElementBasicFlavouredApi
import com.icure.cardinal.sdk.api.HealthElementBasicFlavouredInGroupApi
import com.icure.cardinal.sdk.api.HealthElementBasicFlavourlessApi
import com.icure.cardinal.sdk.api.HealthElementBasicFlavourlessInGroupApi
import com.icure.cardinal.sdk.api.HealthElementBasicInGroupApi
import com.icure.cardinal.sdk.api.HealthElementFlavouredApi
import com.icure.cardinal.sdk.api.HealthElementFlavouredInGroupApi
import com.icure.cardinal.sdk.api.HealthElementInGroupApi
import com.icure.cardinal.sdk.api.impl.keyAsLocalDataOwnerReferences
import com.icure.cardinal.sdk.api.raw.RawHealthElementApi
import com.icure.cardinal.sdk.api.raw.successBodyOrNull404
import com.icure.cardinal.sdk.api.raw.successBodyOrThrowRevisionConflict
import com.icure.cardinal.sdk.crypto.entities.BulkShareByIdsResult
import com.icure.cardinal.sdk.crypto.entities.DelegateOptions
import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.cardinal.sdk.crypto.entities.EntityAccessInformation
import com.icure.cardinal.sdk.crypto.entities.HealthElementDelegateOptions
import com.icure.cardinal.sdk.crypto.entities.HealthElementShareOptions
import com.icure.cardinal.sdk.crypto.entities.asIcureStub
import com.icure.cardinal.sdk.crypto.entities.toBulkShareByIdsResult
import com.icure.cardinal.sdk.crypto.entities.OwningEntityDetails
import com.icure.cardinal.sdk.crypto.entities.SecretIdUseOption
import com.icure.cardinal.sdk.exceptions.NotFoundException
import com.icure.cardinal.sdk.filters.BaseFilterOptions
import com.icure.cardinal.sdk.filters.BaseSortableFilterOptions
import com.icure.cardinal.sdk.filters.BasicCustomFilterOption
import com.icure.cardinal.sdk.filters.CustomFilterOption
import com.icure.cardinal.sdk.filters.FilterOptions
import com.icure.cardinal.sdk.filters.SortableFilterOptions
import com.icure.cardinal.sdk.filters.mapCustomFilterOptions
import com.icure.cardinal.sdk.filters.mapHealthElementFilterOptions
import com.icure.cardinal.sdk.model.DecryptedHealthElement
import com.icure.cardinal.sdk.model.EncryptedHealthElement
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.model.GroupScoped
import com.icure.cardinal.sdk.model.HealthElement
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
import com.icure.cardinal.sdk.model.specializations.HexString
import com.icure.cardinal.sdk.model.toStoredDocumentIdentifier
import com.icure.cardinal.sdk.options.ApiConfiguration
import com.icure.cardinal.sdk.options.BasicApiConfiguration
import com.icure.cardinal.sdk.serialization.HealthElementAbstractFilterSerializer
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

@InternalIcureApi
private fun encryptedApiFlavour(
	config: BasicApiConfiguration
): FlavouredApi<EncryptedHealthElement, EncryptedHealthElement> = FlavouredApi.encrypted(
	config = config,
)

@InternalIcureApi
private fun decryptedApiFlavour(
	config: ApiConfiguration
): FlavouredApi<EncryptedHealthElement, DecryptedHealthElement> = FlavouredApi.decrypted(
	config = config,
	type = EntityWithEncryptionMetadataTypeName.Builtin.HealthElement,
	encryptors = config.encryptors.healthElement,
	getRootModelVersion = EncryptedHealthElement::customisedModelVersion,
)

@InternalIcureApi
private fun tryAndRecoverApiFlavour(
	config: ApiConfiguration
): FlavouredApi<EncryptedHealthElement, HealthElement> = FlavouredApi.tryAndRecover(
	config = config,
	type = EntityWithEncryptionMetadataTypeName.Builtin.HealthElement,
	encryptors = config.encryptors.healthElement,
	getRootModelVersion = EncryptedHealthElement::customisedModelVersion,
)

@OptIn(InternalIcureApi::class)
private suspend fun RawHealthElementApi.doMatchHealthElementsBy(
	config: BasicApiConfiguration,
	groupId: String?,
	filter: FilterOptions<HealthElement>
): List<String> =
	if (groupId == null) {
		matchHealthElementsBy(
			filter = mapHealthElementFilterOptions(
				filter,
				config,
				requestGroup = null
			)
		)
	} else {
		matchHealthElementsInGroupBy(
			filter = mapHealthElementFilterOptions(
				filter,
				config,
				requestGroup = groupId
			),
			groupId = groupId
		)
	}.successBody()

@OptIn(InternalIcureApi::class)
private suspend fun RawHealthElementApi.doMatchHealthElementsBySorted(
	config: BasicApiConfiguration,
	groupId: String?,
	filter: SortableFilterOptions<HealthElement>
): List<String> = doMatchHealthElementsBy(config = config, groupId = groupId, filter = filter)

@OptIn(InternalIcureApi::class)
private suspend fun RawHealthElementApi.doMatchHealthElementsByCustomFilter(
	groupId: String?,
	filter: CustomFilterOption,
	config: BasicApiConfiguration,
): PaginatedListIterator<String> {
	val (mappedFilter, manifest) = mapCustomFilterOptions(
		filterOption = filter,
		viewManifests = requireNotNull(config.customViewsOptions?.healthElementManifest) {
			"SDK was not configured for custom views"
		},
		config = config,
		requestGroup = groupId,
		encryptedEntityType = EntityWithEncryptionMetadataTypeName.Builtin.HealthElement,
	)
	val filterLambda: suspend (filter: CustomFilter) -> PaginatedList<IdWithValue> = if (groupId == null) {
		{
			matchHealthElementsByCustomFilter(it).successBody()
		}
	} else {
		{
			matchHealthElementsByCustomFilterInGroup(groupId = groupId, it).successBody()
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
private abstract class AbstractHealthElementBasicFlavouredApi<E : HealthElement>(
	protected val rawApi: RawHealthElementApi,
	protected open val config: BasicApiConfiguration,
	protected val flavour: FlavouredApi<EncryptedHealthElement, E>
) : FlavouredApi<EncryptedHealthElement, E> by flavour {

	protected suspend fun doCreateHealthElement(groupId: String?, entity: E): E {
		requireIsValidForCreation(entity)
		val encrypted = validateAndMaybeEncrypt(groupId, entity)
		return if (groupId == null) {
			rawApi.createHealthElement(c = encrypted)
		} else {
			rawApi.createHealthElementInGroup(groupId = groupId, healthElementDto = encrypted)
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doCreateHealthElements(groupId: String?, entities: List<E>): List<E> = skipRequestOnEmptyList(entities) { healthElements ->
		val encrypted = validateAndMaybeEncrypt(groupId, healthElements)
		return if (groupId == null) {
			rawApi.createHealthElements(healthElementDtos = encrypted)
		} else {
			rawApi.createHealthElementsInGroup(groupId = groupId, healthElementDtos = encrypted)
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doUndeleteHealthElement(groupId: String?, entityId: String, rev: String): E =
		if (groupId == null) {
			rawApi.undeleteHealthElement(healthElementId = entityId, rev = rev)
		} else {
			rawApi.undeleteHealthElementInGroup(groupId = groupId, healthElementId = entityId, rev = rev)
		}.successBodyOrThrowRevisionConflict().let { maybeDecrypt(groupId, it) }

	protected suspend fun doUndeleteHealthElements(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<E> = skipRequestOnEmptyList(entityIds) { ids ->
		if (groupId == null) {
			rawApi.undeleteHealthElements(healthElementIds = ListOfIdsAndRev(ids))
		} else {
			rawApi.undeleteHealthElementsInGroup(groupId = groupId, healthElementIds = ListOfIdsAndRev(ids))
		}.successBody().let { maybeDecrypt(groupId, it) }
	}

	protected suspend fun doModifyHealthElement(groupId: String?, entity: E): E {
		requireIsValidForModification(entity)
		val encrypted = validateAndMaybeEncrypt(groupId, entity)
		return if (groupId == null) {
			rawApi.modifyHealthElement(healthElementDto = encrypted)
		} else {
			rawApi.modifyHealthElementInGroup(groupId = groupId, healthElementDto = encrypted)
		}.successBodyOrThrowRevisionConflict().let { maybeDecrypt(groupId, it) }
	}

	protected suspend fun doModifyHealthElements(groupId: String?, entities: List<E>): List<E> = skipRequestOnEmptyList(entities) { healthElements ->
		val encrypted = validateAndMaybeEncrypt(groupId, healthElements)
		return if (groupId == null) {
			rawApi.modifyHealthElements(healthElementDtos = encrypted)
		} else {
			rawApi.modifyHealthElementsInGroup(groupId = groupId, healthElementDtos = encrypted)
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doGetHealthElement(groupId: String?, entityId: String): E? =
		if (groupId == null) {
			rawApi.getHealthElement(healthElementId = entityId)
		} else {
			rawApi.getHealthElementInGroup(groupId = groupId, healthElementId = entityId)
		}.successBodyOrNull404()?.let { maybeDecrypt(groupId, it) }

	suspend fun doGetHealthElements(groupId: String?, entityIds: List<String>) = skipRequestOnEmptyList(entityIds) { ids ->
		if (groupId == null) {
			rawApi.getHealthElements(healthElementIds = ListOfIds(ids))
		} else {
			rawApi.getHealthElementsInGroup(groupId = groupId, healthElementIds = ListOfIds(ids))
		}.successBody().let { maybeDecrypt(groupId, it) }
	}
}

@InternalIcureApi
private class HealthElementBasicFlavouredApiImpl<E: HealthElement>(
	rawApi: RawHealthElementApi,
	config: BasicApiConfiguration,
	flavour: FlavouredApi<EncryptedHealthElement, E>
) : HealthElementBasicFlavouredApi<E>, AbstractHealthElementBasicFlavouredApi<E>(rawApi, config, flavour) {

	override suspend fun createHealthElement(entity: E): E = doCreateHealthElement(groupId = null, entity = entity)

	override suspend fun createHealthElements(entities: List<E>): List<E> {
		requireIsValidForCreation(entities)
		return doCreateHealthElements(groupId = null, entities = entities)
	}

	override suspend fun undeleteHealthElementById(id: String, rev: String): E = doUndeleteHealthElement(groupId = null, entityId = id, rev = rev)

	override suspend fun undeleteHealthElementsByIds(entityIds: List<StoredDocumentIdentifier>): List<E> =
		doUndeleteHealthElements(groupId = null, entityIds = entityIds)

	override suspend fun modifyHealthElement(entity: E): E = doModifyHealthElement(groupId = null, entity = entity)

	override suspend fun modifyHealthElements(entities: List<E>): List<E> {
		requireIsValidForModification(entities)
		return doModifyHealthElements(groupId = null, entities = entities)
	}

	override suspend fun getHealthElement(entityId: String): E? = doGetHealthElement(groupId = null, entityId = entityId)

	override suspend fun getHealthElements(entityIds: List<String>): List<E> = doGetHealthElements(groupId = null, entityIds)
}

@InternalIcureApi
private class HealthElementBasicFlavouredInGroupApiImpl<E: HealthElement>(
	rawApi: RawHealthElementApi,
	config: BasicApiConfiguration,
	flavour: FlavouredApi<EncryptedHealthElement, E>
) : HealthElementBasicFlavouredInGroupApi<E>, AbstractHealthElementBasicFlavouredApi<E>(rawApi, config, flavour) {

	override suspend fun createHealthElement(entity: GroupScoped<E>): GroupScoped<E> = groupScopedWith(entity) { groupId, it ->
		doCreateHealthElement(groupId = groupId, entity = it)
	}

	override suspend fun createHealthElements(entities: List<GroupScoped<E>>): List<GroupScoped<E>> {
		requireIsValidForCreationInGroup(entities)
		return entities.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doCreateHealthElements(groupId = groupId, entities = chunk)
		}
	}

	override suspend fun undeleteHealthElementById(entityId: GroupScoped<StoredDocumentIdentifier>): GroupScoped<E> =
		groupScopedWith(entityId) { groupId, it ->
			doUndeleteHealthElement(groupId = groupId, entityId = it.id, rev = it.rev)
		}

	override suspend fun undeleteHealthElementsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<E>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doUndeleteHealthElements(groupId = groupId, entityIds = chunk)
		}

	override suspend fun modifyHealthElement(entity: GroupScoped<E>): GroupScoped<E> = groupScopedWith(entity) { groupId, it ->
		doModifyHealthElement(groupId = groupId, entity = it)
	}

	override suspend fun modifyHealthElements(entities: List<GroupScoped<E>>): List<GroupScoped<E>> {
		requireIsValidForModificationInGroup(entities)
		return entities.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doModifyHealthElements(groupId = groupId, entities = chunk)
		}
	}

	override suspend fun getHealthElement(groupId: String, entityId: String): GroupScoped<E>? = groupScopedIn(groupId) {
		doGetHealthElement(groupId = groupId, entityId = entityId)
	}

	override suspend fun getHealthElements(groupId: String, entityIds: List<String>): List<GroupScoped<E>> = groupScopedListIn(groupId) {
		doGetHealthElements(groupId = groupId, entityIds = entityIds)
	}
}

@InternalIcureApi
private abstract class AbstractHealthElementFlavouredApi<E : HealthElement>(
	rawApi: RawHealthElementApi,
	override val config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedHealthElement, E>
) : AbstractHealthElementBasicFlavouredApi<E>(rawApi, config, flavour) {

	protected suspend fun doShareWithMany(
		entityGroupId: String?,
		healthElement: E,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "shareOptions") Map<EntityReferenceInGroup, HealthElementShareOptions>
	): E =
		config.crypto.entity.simpleShareOrUpdateEncryptedEntityMetadata(
			entityGroupId,
			healthElement,
			EntityWithEncryptionMetadataTypeName.Builtin.HealthElement,
			delegates,
			true,
			{ doGetHealthElement(entityGroupId, it) ?: throw NotFoundException("HealthElement $it not found") },
			{
				maybeDecrypt(
					entityGroupId,
					if (entityGroupId == null)
						rawApi.bulkShare(request = it).successBody()
					else
						rawApi.bulkShare(request = it, groupId = entityGroupId).successBody()
				)
			}
		).updatedEntityOrThrow()
}

@InternalIcureApi
private class HealthElementFlavouredApiImpl<E : HealthElement>(
	rawApi: RawHealthElementApi,
	config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedHealthElement, E>
) : AbstractHealthElementFlavouredApi<E>(rawApi, config, flavour),
	HealthElementBasicFlavouredApi<E> by HealthElementBasicFlavouredApiImpl(rawApi, config, flavour),
	HealthElementFlavouredApi<E> {

	override suspend fun shareWith(
		delegateId: String,
		healthElement: E,
		options: HealthElementShareOptions?,
	): E =
		shareWithMany(healthElement, mapOf(delegateId to (options ?: HealthElementShareOptions())))

	override suspend fun shareWithMany(healthElement: E, delegates: Map<String, HealthElementShareOptions>): E =
		doShareWithMany(null, healthElement, delegates.keyAsLocalDataOwnerReferences())

	override suspend fun filterHealthElementsBy(filter: FilterOptions<HealthElement>): PaginatedListIterator<E> =
		IdsPageIterator(
			rawApi.doMatchHealthElementsBy(config = config, groupId = null, filter = filter),
			this::getHealthElements
		)

	override suspend fun filterHealthElementsBySorted(filter: SortableFilterOptions<HealthElement>): PaginatedListIterator<E> =
		filterHealthElementsBy(filter)
}

@InternalIcureApi
private class HealthElementFlavouredInGroupApiImpl<E : HealthElement>(
	rawApi: RawHealthElementApi,
	config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedHealthElement, E>
) : AbstractHealthElementFlavouredApi<E>(rawApi, config, flavour),
	HealthElementBasicFlavouredInGroupApi<E> by HealthElementBasicFlavouredInGroupApiImpl(rawApi, config, flavour),
	HealthElementFlavouredInGroupApi<E> {

	override suspend fun shareWith(
		delegate: EntityReferenceInGroup,
		healthElement: GroupScoped<E>,
		options: HealthElementShareOptions?
	): GroupScoped<E> =
		shareWithMany(healthElement, mapOf(delegate to (options ?: HealthElementShareOptions())))

	override suspend fun shareWithMany(
		healthElement: GroupScoped<E>,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "shareOptions") Map<EntityReferenceInGroup, HealthElementShareOptions>
	): GroupScoped<E> =
		GroupScoped(
			doShareWithMany(
				healthElement.groupId,
				healthElement.entity,
				delegates
			),
			healthElement.groupId
		)

	override suspend fun filterHealthElementsBy(groupId: String, filter: FilterOptions<HealthElement>): PaginatedListIterator<GroupScoped<E>> =
		IdsPageIterator(
			rawApi.doMatchHealthElementsBy(config = config, groupId = groupId, filter = filter)
		) { ids ->
			doGetHealthElements(groupId, ids).map { healthElement ->
				GroupScoped(healthElement, groupId)
			}
		}

	override suspend fun filterHealthElementsBySorted(groupId: String, filter: SortableFilterOptions<HealthElement>): PaginatedListIterator<GroupScoped<E>> =
		filterHealthElementsBy(groupId, filter)
}

@InternalIcureApi
private abstract class AbstractHealthElementBasicFlavourless(
	protected val rawApi: RawHealthElementApi,
	protected val config: BasicApiConfiguration
) {

	protected suspend fun doDeleteHealthElement(groupId: String?, entityId: String, rev: String): StoredDocumentIdentifier =
		if (groupId == null) {
			rawApi.deleteHealthElement(healthElementId = entityId, rev = rev)
		} else {
			rawApi.deleteHealthElementInGroup(groupId = groupId, healthElementId = entityId, rev = rev)
		}.successBodyOrThrowRevisionConflict().toStoredDocumentIdentifier()

	protected suspend fun doDeleteHealthElements(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		skipRequestOnEmptyList(entityIds) { ids ->
			if (groupId == null) {
				rawApi.deleteHealthElementsWithRev(healthElementIds = ListOfIdsAndRev(ids))
			} else {
				rawApi.deleteHealthElementsInGroup(groupId = groupId, healthElementIds = ListOfIdsAndRev(ids))
			}.successBody().toStoredDocumentIdentifier()
		}

	protected suspend fun doPurgeHealthElement(groupId: String?, entityId: String, rev: String) {
		if (groupId == null) {
			rawApi.purgeHealthElement(healthElementId = entityId, rev = rev)
		} else {
			rawApi.purgeHealthElementInGroup(groupId = groupId, healthElementId = entityId, rev = rev)
		}.successBodyOrThrowRevisionConflict()
	}

	protected suspend fun doPurgeHealthElements(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		skipRequestOnEmptyList(entityIds) { ids ->
			if (groupId == null) {
				rawApi.purgeHealthElements(healthElementIds = ListOfIdsAndRev(ids))
			} else {
				rawApi.purgeHealthElementsInGroup(groupId = groupId, healthElementIds = ListOfIdsAndRev(ids))
			}.successBody().toStoredDocumentIdentifier()
		}

	protected suspend fun doGetDataOwnersWithAccessTo(groupId: String?, healthElement: HealthElement): EntityAccessInformation =
		config.crypto.entityAccessInformationProvider.getDataOwnersWithAccessTo(
			groupId,
			healthElement,
			EntityWithEncryptionMetadataTypeName.Builtin.HealthElement,
		)
}

@InternalIcureApi
private class HealthElementBasicFlavourlessApiImpl(
	rawApi: RawHealthElementApi,
	config: BasicApiConfiguration
) : AbstractHealthElementBasicFlavourless(rawApi, config), HealthElementBasicFlavourlessApi {

	override suspend fun deleteHealthElementById(entityId: String, rev: String): StoredDocumentIdentifier =
		doDeleteHealthElement(groupId = null, entityId, rev)

	override suspend fun deleteHealthElementsByIds(entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		doDeleteHealthElements(groupId = null, entityIds)

	override suspend fun purgeHealthElementById(id: String, rev: String) {
		doPurgeHealthElement(groupId = null, entityId = id, rev = rev)
	}

	override suspend fun purgeHealthElementsByIds(entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		doPurgeHealthElements(groupId = null, entityIds = entityIds)

	override suspend fun getDataOwnersWithAccessTo(healthElement: HealthElement): EntityAccessInformation =
		doGetDataOwnersWithAccessTo(groupId = null, healthElement = healthElement)
}

@InternalIcureApi
private class HealthElementBasicFlavourlessInGroupApiImpl(
	rawApi: RawHealthElementApi,
	config: BasicApiConfiguration
) : AbstractHealthElementBasicFlavourless(rawApi, config), HealthElementBasicFlavourlessInGroupApi {
	override suspend fun deleteHealthElementById(entityId: GroupScoped<StoredDocumentIdentifier>): GroupScoped<StoredDocumentIdentifier> =
		groupScopedWith(entityId) { groupId, it ->
			doDeleteHealthElement(groupId, it.id, it.rev)
		}

	override suspend fun deleteHealthElementsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<StoredDocumentIdentifier>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, entities ->
			doDeleteHealthElements(groupId, entities)
		}

	override suspend fun purgeHealthElementById(entityId: GroupScoped<StoredDocumentIdentifier>) {
		doPurgeHealthElement(groupId = entityId.groupId, entityId = entityId.entity.id, rev = entityId.entity.rev)
	}

	override suspend fun purgeHealthElementsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<StoredDocumentIdentifier>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, batch ->
			doPurgeHealthElements(groupId, batch)
		}

	override suspend fun getDataOwnersWithAccessTo(healthElement: GroupScoped<HealthElement>): EntityAccessInformation =
		doGetDataOwnersWithAccessTo(groupId = healthElement.groupId, healthElement = healthElement.entity)
}

@InternalIcureApi
internal fun initHealthElementApi(
	rawApi: RawHealthElementApi,
	config: ApiConfiguration
): HealthElementApi {
	val decryptedFlavour = decryptedApiFlavour(config)
	val encryptedFlavour = encryptedApiFlavour(config)
	val tryAndRecoverFlavour = tryAndRecoverApiFlavour(config)
	return HealthElementApiImpl(
		rawApi,
		config,
		encryptedFlavour,
		decryptedFlavour,
		tryAndRecoverFlavour
	)
}

@InternalIcureApi
private class HealthElementApiImpl(
	private val rawApi: RawHealthElementApi,
	private val config: ApiConfiguration,
	private val encryptedFlavour: FlavouredApi<EncryptedHealthElement, EncryptedHealthElement>,
	private val decryptedFlavour: FlavouredApi<EncryptedHealthElement, DecryptedHealthElement>,
	private val tryAndRecoverFlavour: FlavouredApi<EncryptedHealthElement, HealthElement>,
) : HealthElementApi,
	HealthElementFlavouredApi<DecryptedHealthElement> by HealthElementFlavouredApiImpl(rawApi, config, decryptedFlavour),
	HealthElementBasicFlavourlessApi by HealthElementBasicFlavourlessApiImpl(rawApi, config) {

	override val encrypted: HealthElementFlavouredApi<EncryptedHealthElement> = HealthElementFlavouredApiImpl(rawApi, config, encryptedFlavour)
	override val tryAndRecover: HealthElementFlavouredApi<HealthElement> = HealthElementFlavouredApiImpl(rawApi, config, tryAndRecoverFlavour)

	override val inGroup: HealthElementInGroupApi = object : HealthElementInGroupApi,
		HealthElementFlavouredInGroupApi<DecryptedHealthElement> by HealthElementFlavouredInGroupApiImpl(rawApi, config, decryptedFlavour),
		HealthElementBasicFlavourlessInGroupApi by HealthElementBasicFlavourlessInGroupApiImpl(rawApi, config) {
		override val encrypted: HealthElementFlavouredInGroupApi<EncryptedHealthElement> =
			HealthElementFlavouredInGroupApiImpl(rawApi, config, encryptedFlavour)
		override val tryAndRecover: HealthElementFlavouredInGroupApi<HealthElement> =
			HealthElementFlavouredInGroupApiImpl(rawApi, config, tryAndRecoverFlavour)

		override suspend fun matchHealthElementsBy(groupId: String, filter: FilterOptions<HealthElement>): List<String> =
			rawApi.doMatchHealthElementsBy(config = config, groupId = groupId, filter = filter)

		override suspend fun matchHealthElementsBySorted(groupId: String, filter: SortableFilterOptions<HealthElement>): List<String> =
			rawApi.doMatchHealthElementsBySorted(config = config, groupId = groupId, filter = filter)

		override suspend fun decrypt(healthElements: List<GroupScoped<EncryptedHealthElement>>): List<GroupScoped<DecryptedHealthElement>> =
			healthElements.mapExactlyChunkedByGroup { groupId, entities ->
				decryptedFlavour.maybeDecrypt(groupId, entities)
			}

		override suspend fun tryDecrypt(healthElements: List<GroupScoped<EncryptedHealthElement>>): List<GroupScoped<HealthElement>> =
			healthElements.mapExactlyChunkedByGroup { groupId, entities ->
				tryAndRecoverFlavour.maybeDecrypt(groupId, entities)
			}

		override suspend fun encryptOrValidate(healthElements: List<GroupScoped<HealthElement>>): List<GroupScoped<EncryptedHealthElement>> =
			healthElements.mapExactlyChunkedByGroup { groupId, entities ->
				tryAndRecoverFlavour.validateAndMaybeEncrypt(groupId, entities)
			}

		override suspend fun withEncryptionMetadata(
			entityGroupId: String,
			base: DecryptedHealthElement?,
			patient: GroupScoped<Patient>,
			user: User?,
			delegates: @JsMapAsObjectArray(
				keyEntryName = "delegate",
				valueEntryName = "accessLevel"
			) Map<EntityReferenceInGroup, AccessLevel>,
			secretId: SecretIdUseOption,
			alternateRootDelegateReference: EntityReferenceInGroup?
		): GroupScoped<DecryptedHealthElement> =
			GroupScoped(
				doWithEncryptionMetadata(
					entityGroupId = entityGroupId,
					base = base,
					patient = patient.entity to patient.groupId,
					user = user,
					delegates = delegates,
					secretId = secretId,
					alternateRootDataOwnerReference = alternateRootDelegateReference
				),
				entityGroupId
			)

		override suspend fun withEncryptionMetadataAndDelegates(
			entityGroupId: String,
			base: DecryptedHealthElement?,
			patient: GroupScoped<Patient>,
			delegates: @JsMapAsObjectArray(
				keyEntryName = "delegate",
				valueEntryName = "delegateOptions"
			) Map<EntityReferenceInGroup, HealthElementDelegateOptions>,
			user: User?,
			secretId: SecretIdUseOption,
			alternateRootDelegateReference: EntityReferenceInGroup?
		): GroupScoped<DecryptedHealthElement> =
			GroupScoped(
				doWithEncryptionMetadataAndDelegates(
					entityGroupId = entityGroupId,
					base = base,
					patient = patient.entity to patient.groupId,
					user = user,
					delegates = delegates,
					secretId = secretId,
					alternateRootDataOwnerReference = alternateRootDelegateReference
				),
				entityGroupId
			)

		override suspend fun getEncryptionKeysOf(healthElement: GroupScoped<HealthElement>): Set<HexString> =
			doGetEncryptionKeysOf(healthElement.groupId, healthElement.entity)

		override suspend fun getSecretIdsOf(healthElement: GroupScoped<HealthElement>): Map<String, Set<EntityReferenceInGroup>> =
			doGetSecretIdsOf(healthElement.groupId, healthElement.entity)

		override suspend fun hasWriteAccess(healthElement: GroupScoped<HealthElement>): Boolean =
			doHasWriteAccess(healthElement.groupId, healthElement.entity)

		override suspend fun decryptPatientIdOf(healthElement: GroupScoped<HealthElement>): Set<EntityReferenceInGroup> =
			doDecryptPatientIdOf(healthElement.groupId, healthElement.entity).withExplicitBoundGroup(config)

		override suspend fun createDelegationDeAnonymizationMetadata(
			entity: GroupScoped<HealthElement>,
			delegates: Set<EntityReferenceInGroup>
		) =
			doCreateDelegationDeAnonymizationMetadata(entity.groupId, entity.entity, delegates)

		override suspend fun matchHealthElementsByCustomFilter(groupId: String, filter: CustomFilterOption): PaginatedListIterator<String> =
			rawApi.doMatchHealthElementsByCustomFilter(
				groupId = groupId,
				filter = filter,
				config = config,
			)
	}

	override suspend fun withEncryptionMetadata(
		base: DecryptedHealthElement?,
		patient: Patient,
		user: User?,
		delegates: Map<String, AccessLevel>,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedHealthElement =
		doWithEncryptionMetadata(
			entityGroupId = null,
			base = base,
			patient = patient to null,
			user = user,
			delegates = delegates.keyAsLocalDataOwnerReferences(),
			secretId = secretId,
			alternateRootDataOwnerReference = alternateRootDelegateId?.let { EntityReferenceInGroup(it, null) }
		)

	override suspend fun withEncryptionMetadataAndDelegates(
		base: DecryptedHealthElement?,
		patient: Patient,
		delegates: Map<String, HealthElementDelegateOptions>,
		user: User?,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedHealthElement =
		doWithEncryptionMetadataAndDelegates(
			entityGroupId = null,
			base = base,
			patient = patient to null,
			user = user,
			delegates = delegates.keyAsLocalDataOwnerReferences(),
			secretId = secretId,
			alternateRootDataOwnerReference = alternateRootDelegateId?.let { EntityReferenceInGroup(it, null) }
		)

	private suspend fun doWithEncryptionMetadata(
		entityGroupId: String?,
		base: DecryptedHealthElement?,
		patient: Pair<Patient, String?>,
		user: User?,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "accessLevel") Map<EntityReferenceInGroup, AccessLevel>,
		secretId: SecretIdUseOption,
		alternateRootDataOwnerReference: EntityReferenceInGroup?,
	): DecryptedHealthElement =
		doWithEncryptionMetadataAndDelegates(
			entityGroupId = entityGroupId,
			base = base,
			patient = patient,
			user = user,
			delegates = delegates.mapValues { it.value.toDefaultDelegateOptions() },
			secretId = secretId,
			alternateRootDataOwnerReference = alternateRootDataOwnerReference,
		)

	private suspend fun doWithEncryptionMetadataAndDelegates(
		entityGroupId: String?,
		base: DecryptedHealthElement?,
		patient: Pair<Patient, String?>,
		user: User?,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "delegateOptions") Map<EntityReferenceInGroup, DelegateOptions>,
		secretId: SecretIdUseOption,
		alternateRootDataOwnerReference: EntityReferenceInGroup?,
	): DecryptedHealthElement =
		config.crypto.entity.entityWithInitializedEncryptedMetadata(
			entityGroupId,
			(base ?: DecryptedHealthElement(config.crypto.primitives.strongRandom.randomUUID())).copy(
				created = base?.created ?: currentEpochMs(),
				modified = base?.modified ?: currentEpochMs(),
				responsible = base?.responsible ?: user?.takeIf { config.autofillAuthor }?.dataOwnerId,
				author = base?.author ?: user?.id?.takeIf { config.autofillAuthor },
			),
			EntityWithEncryptionMetadataTypeName.Builtin.HealthElement,
			owningEntityDetails = patient.let { (patient, patientGroup) ->
				OwningEntityDetails(
					patientGroup,
					patient.id,
					config.crypto.entity.resolveSecretIdOption(
						patientGroup,
						patient,
						EntityWithEncryptionMetadataTypeName.Builtin.Patient,
						secretId
					)
				)
			},
			initializeEncryptionKey = true,
			autoDelegations = delegates + user?.autoDelegationsFor(DelegationTag.MedicalInformation)
				.orEmpty().keyAsLocalDataOwnerReferences(),
			alternateRootDataOwnerReference = alternateRootDataOwnerReference,
		).updatedEntity

	override suspend fun getEncryptionKeysOf(healthElement: HealthElement): Set<HexString> =
		doGetEncryptionKeysOf(null, healthElement)

	private suspend fun doGetEncryptionKeysOf(groupId: String?, healthElement: HealthElement): Set<HexString> =
		config.crypto.entity.encryptionKeysOf(
			groupId,
			healthElement,
			EntityWithEncryptionMetadataTypeName.Builtin.HealthElement,
			null
		)

	override suspend fun getSecretIdsOf(healthElement: HealthElement): Map<String, Set<EntityReferenceInGroup>> =
		doGetSecretIdsOf(null, healthElement)

	private suspend fun doGetSecretIdsOf(groupId: String?, healthElement: HealthElement): Map<String, Set<EntityReferenceInGroup>> =
		ensureNonNull(
			config.crypto.entity.secretIdsWithDataOwnersInfo(groupId, listOf(healthElement), EntityWithEncryptionMetadataTypeName.Builtin.HealthElement).values.singleOrNull()
		) {
			"Method secretIdsWithDataOwnersInfo should have returned single item for single health element"
		}

	override suspend fun hasWriteAccess(healthElement: HealthElement): Boolean =
		doHasWriteAccess(null, healthElement)

	private suspend fun doHasWriteAccess(groupId: String?, healthElement: HealthElement): Boolean =
		config.crypto.entity.hasWriteAccess(groupId, healthElement, EntityWithEncryptionMetadataTypeName.Builtin.HealthElement)

	override suspend fun decryptPatientIdOf(healthElement: HealthElement): Set<EntityReferenceInGroup> =
		doDecryptPatientIdOf(null, healthElement)

	private suspend fun doDecryptPatientIdOf(groupId: String?, healthElement: HealthElement): Set<EntityReferenceInGroup> =
		config.crypto.entity.owningEntityIdsOf(
			groupId,
			healthElement,
			EntityWithEncryptionMetadataTypeName.Builtin.HealthElement,
			null
		).mapTo(mutableSetOf()) { config.crypto.entity.parseReference(groupId, it) }

	override suspend fun createDelegationDeAnonymizationMetadata(entity: HealthElement, delegates: Set<String>) =
		doCreateDelegationDeAnonymizationMetadata(groupId = null, entity, delegates.asLocalDataOwnerReferences())

	private suspend fun doCreateDelegationDeAnonymizationMetadata(groupId: String?, entity: HealthElement, delegates: Set<EntityReferenceInGroup>) {
		config.crypto.delegationsDeAnonymization.createOrUpdateDeAnonymizationInfo(
			groupId,
			entity,
			EntityWithEncryptionMetadataTypeName.Builtin.HealthElement,
			delegates
		)
	}

	override suspend fun matchHealthElementsBy(filter: FilterOptions<HealthElement>) =
		rawApi.doMatchHealthElementsBy(config = config, groupId = null, filter = filter)

	override suspend fun matchHealthElementsBySorted(filter: SortableFilterOptions<HealthElement>): List<String> =
		rawApi.doMatchHealthElementsBySorted(config = config, groupId = null, filter = filter)

	override suspend fun shareHealthElementsByIds(
		healthElementIds: List<String>,
		delegates: Map<String, HealthElementShareOptions>
	): BulkShareByIdsResult {
		val distinctIds = healthElementIds.toSet()
		if (distinctIds.isEmpty() || delegates.isEmpty()) {
			return BulkShareByIdsResult(emptySet(), emptyMap(), emptyMap(), emptyList())
		}
		val normalizedDelegates = delegates.mapKeys { EntityReferenceInGroup(it.key) }
		val stubs = rawApi.listHealthElementsDelegationsStubById(healthElementIds = ListOfIds(distinctIds.toList())).successBody()
		val result = config.crypto.entity.simpleBulkShareOrUpdateEncryptedEntityMetadataNoEntities(
			entities = stubs,
			entitiesType = EntityWithEncryptionMetadataTypeName.Builtin.HealthElement,
			delegates = normalizedDelegates,
			autoRetry = true,
			getUpdatedEntity = { rawApi.getHealthElement(healthElementId = it).successBody().asIcureStub() },
			doRequestBulkShareOrUpdate = { params -> rawApi.bulkShareMinimal(request = params).successBody() }
		)
		return result.toBulkShareByIdsResult(distinctIds, stubs.mapTo(mutableSetOf()) { it.id }, normalizedDelegates.keys)
	}

	override suspend fun subscribeToEvents(
		events: Set<SubscriptionEventType>,
		filter: FilterOptions<HealthElement>,
		subscriptionConfig: EntitySubscriptionConfiguration?
	): EntitySubscription<EncryptedHealthElement> {
		return WebSocketSubscription.initialize(
			client = config.rawApiConfig.httpClient,
			hostname = config.apiUrl,
			path = "/ws/v2/notification/subscribe",
			clientJson = config.rawApiConfig.json,
			entitySerializer = EncryptedHealthElement.serializer(),
			events = events,
			filter = mapHealthElementFilterOptions(
				filter,
				config,
				requestGroup = null
			),
			qualifiedName = HealthElement.KRAKEN_QUALIFIED_NAME,
			subscriptionRequestSerializer = {
				Serialization.json.encodeToString(SubscriptionSerializer(HealthElementAbstractFilterSerializer), it)
			},
			webSocketAuthProvider = config.requireWebSocketAuthProvider(),
			config = subscriptionConfig
		)
	}

	override suspend fun decrypt(healthElements: List<EncryptedHealthElement>): List<DecryptedHealthElement> =
		decryptedFlavour.maybeDecrypt(null, healthElements)

	override suspend fun tryDecrypt(healthElements: List<EncryptedHealthElement>): List<HealthElement> =
		tryAndRecoverFlavour.maybeDecrypt(null, healthElements)

	override suspend fun encryptOrValidate(healthElements: List<HealthElement>): List<EncryptedHealthElement> =
		tryAndRecoverFlavour.validateAndMaybeEncrypt(null, healthElements)

	override suspend fun matchHealthElementsByCustomFilter(filter: CustomFilterOption): PaginatedListIterator<String> =
		rawApi.doMatchHealthElementsByCustomFilter(
			groupId = null,
			filter = filter,
			config = config,
		)
}


@InternalIcureApi
internal fun initHealthElementBasicApi(
	rawApi: RawHealthElementApi,
	config: BasicApiConfiguration
): HealthElementBasicApi = HealthElementBasicApiImpl(
	rawApi,
	config,
	encryptedApiFlavour(config)
)

@InternalIcureApi
private class HealthElementBasicApiImpl(
	private val rawApi: RawHealthElementApi,
	private val config: BasicApiConfiguration,
	private val encryptedFlavour: FlavouredApi<EncryptedHealthElement, EncryptedHealthElement>,
) : HealthElementBasicApi,
	HealthElementBasicFlavouredApi<EncryptedHealthElement> by HealthElementBasicFlavouredApiImpl(rawApi, config, encryptedFlavour),
	HealthElementBasicFlavourlessApi by HealthElementBasicFlavourlessApiImpl(rawApi, config) {
	override val inGroup: HealthElementBasicInGroupApi = object : HealthElementBasicInGroupApi,
		HealthElementBasicFlavouredInGroupApi<EncryptedHealthElement> by HealthElementBasicFlavouredInGroupApiImpl(rawApi, config, encryptedFlavour),
		HealthElementBasicFlavourlessInGroupApi by HealthElementBasicFlavourlessInGroupApiImpl(rawApi, config) {

		override suspend fun matchHealthElementsBy(groupId: String, filter: BaseFilterOptions<HealthElement>): List<String> =
			rawApi.doMatchHealthElementsBy(config = config, groupId = groupId, filter = filter)

		override suspend fun matchHealthElementsBySorted(groupId: String, filter: BaseSortableFilterOptions<HealthElement>): List<String> =
			rawApi.doMatchHealthElementsBySorted(config = config, groupId = groupId, filter = filter)

		override suspend fun filterHealthElementsBy(groupId: String, filter: BaseFilterOptions<HealthElement>): PaginatedListIterator<GroupScoped<EncryptedHealthElement>> =
			IdsPageIterator(matchHealthElementsBy(groupId, filter)) { ids ->
				getHealthElements(groupId, ids)
			}

		override suspend fun filterHealthElementsBySorted(groupId: String, filter: BaseSortableFilterOptions<HealthElement>): PaginatedListIterator<GroupScoped<EncryptedHealthElement>> =
			filterHealthElementsBy(groupId, filter)

		override suspend fun matchHealthElementsByCustomFilter(groupId: String, filter: BasicCustomFilterOption): PaginatedListIterator<String> =
			rawApi.doMatchHealthElementsByCustomFilter(
				groupId = groupId,
				filter = filter,
				config = config,
			)
	}

	override suspend fun matchHealthElementsBy(filter: BaseFilterOptions<HealthElement>): List<String> =
		rawApi.doMatchHealthElementsBy(config = config, groupId = null, filter = filter)

	override suspend fun matchHealthElementsBySorted(filter: BaseSortableFilterOptions<HealthElement>): List<String> =
		rawApi.doMatchHealthElementsBy(config = config, groupId = null, filter = filter)

	override suspend fun filterHealthElementsBy(filter: BaseFilterOptions<HealthElement>): PaginatedListIterator<EncryptedHealthElement> =
		IdsPageIterator(matchHealthElementsBy(filter), this::getHealthElements)

	override suspend fun filterHealthElementsBySorted(filter: BaseSortableFilterOptions<HealthElement>): PaginatedListIterator<EncryptedHealthElement> =
		filterHealthElementsBy(filter)

	override suspend fun subscribeToEvents(
		events: Set<SubscriptionEventType>,
		filter: BaseFilterOptions<HealthElement>,
		subscriptionConfig: EntitySubscriptionConfiguration?
	): EntitySubscription<EncryptedHealthElement> {
		return WebSocketSubscription.initialize(
			client = config.rawApiConfig.httpClient,
			hostname = config.apiUrl,
			path = "/ws/v2/notification/subscribe",
			clientJson = config.rawApiConfig.json,
			entitySerializer = EncryptedHealthElement.serializer(),
			events = events,
			filter = mapHealthElementFilterOptions(filter, config, null),
			qualifiedName = HealthElement.KRAKEN_QUALIFIED_NAME,
			subscriptionRequestSerializer = {
				Serialization.json.encodeToString(SubscriptionSerializer(HealthElementAbstractFilterSerializer), it)
			},
			webSocketAuthProvider = config.requireWebSocketAuthProvider(),
			config = subscriptionConfig
		)
	}

	override suspend fun matchHealthElementsByCustomFilter(filter: BasicCustomFilterOption): PaginatedListIterator<String> =
		rawApi.doMatchHealthElementsByCustomFilter(
			groupId = null,
			filter = filter,
			config = config,
		)
}
