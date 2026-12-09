package com.icure.cardinal.sdk.api.impl

import com.icure.cardinal.sdk.api.ReceiptApi
import com.icure.cardinal.sdk.api.ReceiptBasicApi
import com.icure.cardinal.sdk.api.ReceiptBasicFlavouredApi
import com.icure.cardinal.sdk.api.ReceiptBasicFlavouredInGroupApi
import com.icure.cardinal.sdk.api.ReceiptBasicFlavourlessApi
import com.icure.cardinal.sdk.api.ReceiptBasicFlavourlessInGroupApi
import com.icure.cardinal.sdk.api.ReceiptBasicInGroupApi
import com.icure.cardinal.sdk.api.ReceiptFlavouredApi
import com.icure.cardinal.sdk.api.ReceiptFlavouredInGroupApi
import com.icure.cardinal.sdk.api.ReceiptInGroupApi
import com.icure.cardinal.sdk.api.raw.RawReceiptApi
import com.icure.cardinal.sdk.api.raw.successBodyOrNull404
import com.icure.cardinal.sdk.api.raw.successBodyOrThrowRevisionConflict
import com.icure.cardinal.sdk.crypto.encryptor.BuiltinRootEntityEncryptionManifest
import com.icure.cardinal.sdk.crypto.encryptor.DecryptorOptions
import com.icure.cardinal.sdk.crypto.encryptor.EncryptorOptions
import com.icure.cardinal.sdk.crypto.encryptor.EntityEncryptors
import com.icure.cardinal.sdk.crypto.encryptor.SharedEncryptorsOptions
import com.icure.cardinal.sdk.crypto.encryptor.impl.generated.GeneratedEntitiesEncryptorInitializer
import com.icure.cardinal.sdk.crypto.encryptor.initializeSingleEntityEncryptors
import com.icure.cardinal.sdk.crypto.entities.DelegateOptions
import com.icure.cardinal.sdk.crypto.entities.EntityAccessInformation
import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.cardinal.sdk.crypto.entities.OwningEntityDetails
import com.icure.cardinal.sdk.crypto.entities.ReceiptDelegateOptions
import com.icure.cardinal.sdk.crypto.entities.ReceiptShareOptions
import com.icure.cardinal.sdk.crypto.entities.SecretIdUseOption
import com.icure.cardinal.sdk.exceptions.NotFoundException
import com.icure.cardinal.sdk.filters.BasicCustomFilterOption
import com.icure.cardinal.sdk.filters.CustomFilterOption
import com.icure.cardinal.sdk.filters.mapCustomFilterOptions
import com.icure.cardinal.sdk.model.DecryptedReceipt
import com.icure.cardinal.sdk.model.EncryptedReceipt
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.model.GroupScoped
import com.icure.cardinal.sdk.model.ListOfIds
import com.icure.cardinal.sdk.model.ListOfIdsAndRev
import com.icure.cardinal.sdk.model.PaginatedList
import com.icure.cardinal.sdk.model.Patient
import com.icure.cardinal.sdk.model.Receipt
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
import com.icure.cardinal.sdk.options.DecryptedJsonStrictness
import com.icure.cardinal.sdk.utils.EntityEncryptionException
import com.icure.cardinal.sdk.utils.Serialization
import com.icure.cardinal.sdk.utils.UnavailableEncryptionKeyException
import com.icure.cardinal.sdk.utils.currentEpochMs
import com.icure.cardinal.sdk.utils.ensureNonNull
import com.icure.cardinal.sdk.utils.generation.JsMapAsObjectArray
import com.icure.cardinal.sdk.utils.pagination.CollectingSortingCustomViewPageIterator
import com.icure.cardinal.sdk.utils.pagination.CustomViewPageIterator
import com.icure.cardinal.sdk.utils.pagination.PaginatedListIterator
import com.icure.utils.InternalIcureApi

@InternalIcureApi
private fun encryptedApiFlavour(
	config: BasicApiConfiguration
): FlavouredApi<EncryptedReceipt, EncryptedReceipt> = FlavouredApi.encrypted(
	config = config,
)

@InternalIcureApi
private fun decryptedApiFlavour(
	config: ApiConfiguration,
	receiptEncryptors: EntityEncryptors<EncryptedReceipt, DecryptedReceipt>,
): FlavouredApi<EncryptedReceipt, DecryptedReceipt> = FlavouredApi.decrypted(
	config = config,
	type = EntityWithEncryptionMetadataTypeName.Builtin.Receipt,
	encryptors = receiptEncryptors,
	getRootModelVersion = { null },
)

@InternalIcureApi
private fun tryAndRecoverApiFlavour(
	config: ApiConfiguration,
	receiptEncryptors: EntityEncryptors<EncryptedReceipt, DecryptedReceipt>,
): FlavouredApi<EncryptedReceipt, Receipt> = FlavouredApi.tryAndRecover(
	config = config,
	type = EntityWithEncryptionMetadataTypeName.Builtin.Receipt,
	encryptors = receiptEncryptors,
	getRootModelVersion = { null },
)

@OptIn(InternalIcureApi::class)
private suspend fun RawReceiptApi.doMatchReceiptsByCustomFilter(
	groupId: String?,
	filter: CustomFilterOption,
	config: BasicApiConfiguration,
): PaginatedListIterator<String> {
	val (mappedFilter, manifest) = mapCustomFilterOptions(
		filterOption = filter,
		viewManifests = requireNotNull(config.customViewsOptions?.receiptManifest) {
			"SDK was not configured for custom views"
		},
		config = config,
		requestGroup = groupId,
		encryptedEntityType = EntityWithEncryptionMetadataTypeName.Builtin.Receipt,
	)
	val filterLambda: suspend (filter: CustomFilter) -> PaginatedList<IdWithValue> = if (groupId == null) {
		{
			matchReceiptsByCustomFilter(it).successBody()
		}
	} else {
		{
			matchReceiptsByCustomFilterInGroup(groupId = groupId, it).successBody()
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
private abstract class AbstractReceiptBasicFlavouredApi<E : Receipt>(
	protected val rawApi: RawReceiptApi,
	protected open val config: BasicApiConfiguration,
	protected val flavour: FlavouredApi<EncryptedReceipt, E>
) : FlavouredApi<EncryptedReceipt, E> by flavour {

	protected suspend fun doCreateReceipt(groupId: String?, entity: E): E {
		requireIsValidForCreation(entity)
		val encrypted = validateAndMaybeEncrypt(groupId, entity)
		return if (groupId == null) {
			rawApi.createReceipt(receiptDto = encrypted)
		} else {
			rawApi.createReceiptInGroup(groupId = groupId, receiptDto = encrypted)
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doCreateReceipts(groupId: String?, entities: List<E>): List<E> = skipRequestOnEmptyList(entities) { receipts ->
		val encrypted = validateAndMaybeEncrypt(groupId, receipts)
		return if (groupId == null) {
			rawApi.createReceipts(receiptDtos = encrypted)
		} else {
			rawApi.createReceiptsInGroup(groupId = groupId, receiptDtos = encrypted)
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doUndeleteReceipt(groupId: String?, entityId: String, rev: String): E =
		if (groupId == null) {
			rawApi.undeleteReceipt(receiptId = entityId, rev = rev)
		} else {
			rawApi.undeleteReceiptInGroup(groupId = groupId, receiptId = entityId, rev = rev)
		}.successBodyOrThrowRevisionConflict().let { maybeDecrypt(groupId, it) }

	protected suspend fun doUndeleteReceipts(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<E> = skipRequestOnEmptyList(entityIds) { ids ->
		if (groupId == null) {
			rawApi.undeleteReceipts(receiptIds = ListOfIdsAndRev(ids))
		} else {
			rawApi.undeleteReceiptsInGroup(groupId = groupId, receiptIds = ListOfIdsAndRev(ids))
		}.successBody().let { maybeDecrypt(groupId, it) }
	}

	protected suspend fun doModifyReceipt(groupId: String?, entity: E): E {
		requireIsValidForModification(entity)
		val encrypted = validateAndMaybeEncrypt(groupId, entity)
		return if (groupId == null) {
			rawApi.modifyReceipt(receiptDto = encrypted)
		} else {
			rawApi.modifyReceiptInGroup(groupId = groupId, receiptDto = encrypted)
		}.successBodyOrThrowRevisionConflict().let { maybeDecrypt(groupId, it) }
	}

	protected suspend fun doModifyReceipts(groupId: String?, entities: List<E>): List<E> = skipRequestOnEmptyList(entities) { receipts ->
		val encrypted = validateAndMaybeEncrypt(groupId, receipts)
		return if (groupId == null) {
			rawApi.modifyReceipts(receiptDtos = encrypted)
		} else {
			rawApi.modifyReceiptsInGroup(groupId = groupId, receiptDtos = encrypted)
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doGetReceipt(groupId: String?, entityId: String): E? =
		if (groupId == null) {
			rawApi.getReceipt(receiptId = entityId)
		} else {
			rawApi.getReceiptInGroup(groupId = groupId, receiptId = entityId)
		}.successBodyOrNull404()?.let { maybeDecrypt(groupId, it) }

	protected suspend fun doGetReceipts(groupId: String?, entityIds: List<String>): List<E> = skipRequestOnEmptyList(entityIds) { ids ->
		if (groupId == null) {
			rawApi.getReceipts(receiptIds = ListOfIds(ids))
		} else {
			rawApi.getReceiptsInGroup(groupId = groupId, receiptIds = ListOfIds(ids))
		}.successBody().let { maybeDecrypt(groupId, it) }
	}

	protected suspend fun doListReceiptsBetweenDates(groupId: String?, startDate: Long?, endDate: Long?, descending: Boolean): List<E> =
		if (groupId == null) {
			rawApi.listReceiptsBetweenDates(startDate = startDate, endDate = endDate, descending = descending)
		} else {
			rawApi.listReceiptsBetweenDatesInGroup(groupId = groupId, startDate = startDate, endDate = endDate, descending = descending)
		}.successBody().let { maybeDecrypt(groupId, it) }
}

@InternalIcureApi
private class ReceiptBasicFlavouredApiImpl<E : Receipt>(
	rawApi: RawReceiptApi,
	config: BasicApiConfiguration,
	flavour: FlavouredApi<EncryptedReceipt, E>
) : ReceiptBasicFlavouredApi<E>, AbstractReceiptBasicFlavouredApi<E>(rawApi, config, flavour) {

	override suspend fun createReceipt(entity: E): E = doCreateReceipt(groupId = null, entity = entity)

	override suspend fun createReceipts(entities: List<E>): List<E> {
		requireIsValidForCreation(entities)
		return doCreateReceipts(groupId = null, entities = entities)
	}

	override suspend fun undeleteReceiptById(id: String, rev: String): E = doUndeleteReceipt(groupId = null, entityId = id, rev = rev)

	override suspend fun undeleteReceiptsByIds(entityIds: List<StoredDocumentIdentifier>): List<E> =
		doUndeleteReceipts(groupId = null, entityIds = entityIds)

	override suspend fun modifyReceipt(entity: E): E = doModifyReceipt(groupId = null, entity = entity)

	override suspend fun modifyReceipts(entities: List<E>): List<E> {
		requireIsValidForModification(entities)
		return doModifyReceipts(groupId = null, entities = entities)
	}

	override suspend fun getReceipt(entityId: String): E? = doGetReceipt(groupId = null, entityId = entityId)

	override suspend fun getReceipts(entityIds: List<String>): List<E> = doGetReceipts(groupId = null, entityIds = entityIds)

	override suspend fun listByReference(reference: String): List<E> =
		rawApi.listByReference(ref = reference).successBody().let { maybeDecrypt(null, it) }

	override suspend fun listReceiptsBetweenDates(startDate: Long?, endDate: Long?, descending: Boolean): List<E> =
		doListReceiptsBetweenDates(groupId = null, startDate = startDate, endDate = endDate, descending = descending)
}

@InternalIcureApi
private class ReceiptBasicFlavouredInGroupApiImpl<E : Receipt>(
	rawApi: RawReceiptApi,
	config: BasicApiConfiguration,
	flavour: FlavouredApi<EncryptedReceipt, E>
) : ReceiptBasicFlavouredInGroupApi<E>, AbstractReceiptBasicFlavouredApi<E>(rawApi, config, flavour) {

	override suspend fun createReceipt(entity: GroupScoped<E>): GroupScoped<E> = groupScopedWith(entity) { groupId, it ->
		doCreateReceipt(groupId = groupId, entity = it)
	}

	override suspend fun createReceipts(entities: List<GroupScoped<E>>): List<GroupScoped<E>> {
		requireIsValidForCreationInGroup(entities)
		return entities.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doCreateReceipts(groupId = groupId, entities = chunk)
		}
	}

	override suspend fun undeleteReceiptById(entityId: GroupScoped<StoredDocumentIdentifier>): GroupScoped<E> =
		groupScopedWith(entityId) { groupId, it ->
			doUndeleteReceipt(groupId = groupId, entityId = it.id, rev = it.rev)
		}

	override suspend fun undeleteReceiptsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<E>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doUndeleteReceipts(groupId = groupId, entityIds = chunk)
		}

	override suspend fun modifyReceipt(entity: GroupScoped<E>): GroupScoped<E> = groupScopedWith(entity) { groupId, it ->
		doModifyReceipt(groupId = groupId, entity = it)
	}

	override suspend fun modifyReceipts(entities: List<GroupScoped<E>>): List<GroupScoped<E>> {
		requireIsValidForModificationInGroup(entities)
		return entities.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doModifyReceipts(groupId = groupId, entities = chunk)
		}
	}

	override suspend fun getReceipt(groupId: String, entityId: String): GroupScoped<E>? = groupScopedIn(groupId) {
		doGetReceipt(groupId = groupId, entityId = entityId)
	}

	override suspend fun getReceipts(groupId: String, entityIds: List<String>): List<GroupScoped<E>> =
		doGetReceipts(groupId = groupId, entityIds = entityIds).map { GroupScoped(it, groupId) }

	override suspend fun listReceiptsBetweenDates(groupId: String, startDate: Long?, endDate: Long?, descending: Boolean): List<GroupScoped<E>> =
		doListReceiptsBetweenDates(groupId = groupId, startDate = startDate, endDate = endDate, descending = descending)
			.map { GroupScoped(it, groupId) }
}

@InternalIcureApi
private abstract class AbstractReceiptFlavouredApi<E : Receipt>(
	rawApi: RawReceiptApi,
	override val config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedReceipt, E>,
) : AbstractReceiptBasicFlavouredApi<E>(rawApi, config, flavour) {

	protected suspend fun doShareWithMany(
		entityGroupId: String?,
		receipt: E,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "shareOptions") Map<EntityReferenceInGroup, ReceiptShareOptions>
	): E = config.crypto.entity.simpleShareOrUpdateEncryptedEntityMetadata(
			entityGroupId = entityGroupId,
			entity = receipt,
			entityType = EntityWithEncryptionMetadataTypeName.Builtin.Receipt,
			delegates = delegates,
			autoRetry = true,
			getUpdatedEntity = { doGetReceipt(entityGroupId, it) ?: throw NotFoundException("Receipt $it not found") },
			{
				maybeDecrypt(
					entitiesGroupId = entityGroupId,
					shareResults = if (entityGroupId == null)
						rawApi.bulkShare(request = it).successBody()
					else
						rawApi.bulkShare(request = it, groupId = entityGroupId).successBody()
				)
			}
		).updatedEntityOrThrow()
}

@InternalIcureApi
private class ReceiptFlavouredApiImpl<E : Receipt>(
	rawApi: RawReceiptApi,
	config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedReceipt, E>,
) : AbstractReceiptFlavouredApi<E>(rawApi, config, flavour),
	ReceiptBasicFlavouredApi<E> by ReceiptBasicFlavouredApiImpl(rawApi, config, flavour),
	ReceiptFlavouredApi<E> {

	override suspend fun shareWith(
		delegateId: String,
		receipt: E,
		options: ReceiptShareOptions?,
	): E =
		shareWithMany(receipt, mapOf(delegateId to (options ?: ReceiptShareOptions())))

	override suspend fun shareWithMany(receipt: E, delegates: Map<String, ReceiptShareOptions>): E =
		doShareWithMany(
			null,
			receipt,
			delegates.mapKeys { EntityReferenceInGroup(it.key, null) }
		)
}

@InternalIcureApi
private class ReceiptFlavouredInGroupApiImpl<E : Receipt>(
	rawApi: RawReceiptApi,
	config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedReceipt, E>,
) : AbstractReceiptFlavouredApi<E>(rawApi, config, flavour),
	ReceiptBasicFlavouredInGroupApi<E> by ReceiptBasicFlavouredInGroupApiImpl(rawApi, config, flavour),
	ReceiptFlavouredInGroupApi<E> {

	override suspend fun shareWith(
		delegate: EntityReferenceInGroup,
		receipt: GroupScoped<E>,
		options: ReceiptShareOptions?
	): GroupScoped<E> = shareWithMany(receipt, mapOf(delegate to (options ?: ReceiptShareOptions())))

	override suspend fun shareWithMany(
		receipt: GroupScoped<E>,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "shareOptions") Map<EntityReferenceInGroup, ReceiptShareOptions>
	): GroupScoped<E> = GroupScoped(
		groupId = receipt.groupId,
		entity = doShareWithMany(
			receipt.groupId,
			receipt.entity,
			delegates
		)
	)
}

@InternalIcureApi
private abstract class AbstractReceiptBasicFlavourless(
	protected val rawApi: RawReceiptApi,
	protected val config: BasicApiConfiguration
) {

	protected suspend fun doDeleteReceipt(groupId: String?, entityId: String, rev: String): StoredDocumentIdentifier =
		if (groupId == null) {
			rawApi.deleteReceipt(entityId, rev)
		} else {
			rawApi.deleteReceiptInGroup(groupId, entityId, rev)
		}.successBodyOrThrowRevisionConflict().toStoredDocumentIdentifier()

	protected suspend fun doDeleteReceipts(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		skipRequestOnEmptyList(entityIds) { ids ->
			if (groupId == null) {
				rawApi.deleteReceiptsWithRev(ListOfIdsAndRev(ids))
			} else {
				rawApi.deleteReceiptsInGroup(groupId, ListOfIdsAndRev(ids))
			}.successBody().toStoredDocumentIdentifier()
		}

	protected suspend fun doPurgeReceipt(groupId: String?, entityId: String, rev: String) {
		if (groupId == null) {
			rawApi.purgeReceipt(entityId, rev)
		} else {
			rawApi.purgeReceiptInGroup(groupId, entityId, rev)
		}.successBodyOrThrowRevisionConflict()
	}

	protected suspend fun doPurgeReceipts(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		skipRequestOnEmptyList(entityIds) { ids ->
			if (groupId == null) {
				rawApi.purgeReceipts(ListOfIdsAndRev(ids))
			} else {
				rawApi.purgeReceiptsInGroup(groupId, ListOfIdsAndRev(ids))
			}.successBody().toStoredDocumentIdentifier()
		}

	suspend fun getRawReceiptAttachment(receiptId: String, attachmentId: String): ByteArray =
		rawApi.getReceiptAttachment(receiptId = receiptId, attachmentId = attachmentId).successBody()

	suspend fun getRawReceiptAttachment(groupId: String, receiptId: String, attachmentId: String): ByteArray =
		rawApi.getReceiptAttachmentInGroup(groupId = groupId, receiptId = receiptId, attachmentId = attachmentId).successBody()

	suspend fun setRawReceiptAttachment(receiptId: String, rev: String, blobType: String, attachment: ByteArray): EncryptedReceipt =
		rawApi.setReceiptAttachment(receiptId = receiptId, blobType = blobType, rev = rev, payload = attachment).successBody()

	protected suspend fun doGetDataOwnersWithAccessTo(groupId: String?, receipt: Receipt): EntityAccessInformation =
		config.crypto.entityAccessInformationProvider.getDataOwnersWithAccessTo(
			groupId,
			receipt,
			EntityWithEncryptionMetadataTypeName.Builtin.Receipt,
		)
}

@InternalIcureApi
private class ReceiptBasicFlavourlessApiImpl(
	rawApi: RawReceiptApi,
	config: BasicApiConfiguration
) : AbstractReceiptBasicFlavourless(rawApi, config), ReceiptBasicFlavourlessApi {

	override suspend fun deleteReceiptById(entityId: String, rev: String): StoredDocumentIdentifier =
		doDeleteReceipt(groupId = null, entityId, rev)

	override suspend fun deleteReceiptsByIds(entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		doDeleteReceipts(groupId = null, entityIds)

	override suspend fun purgeReceiptById(id: String, rev: String) {
		doPurgeReceipt(groupId = null, entityId = id, rev = rev)
	}

	override suspend fun purgeReceiptsByIds(entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		doPurgeReceipts(groupId = null, entityIds = entityIds)

	override suspend fun getDataOwnersWithAccessTo(receipt: Receipt): EntityAccessInformation =
		doGetDataOwnersWithAccessTo(groupId = null, receipt = receipt)
}

@InternalIcureApi
private class ReceiptBasicFlavourlessInGroupApiImpl(
	rawApi: RawReceiptApi,
	config: BasicApiConfiguration
) : AbstractReceiptBasicFlavourless(rawApi, config), ReceiptBasicFlavourlessInGroupApi {
	override suspend fun deleteReceiptById(entityId: GroupScoped<StoredDocumentIdentifier>): GroupScoped<StoredDocumentIdentifier> =
		groupScopedWith(entityId) { groupId, it ->
			doDeleteReceipt(groupId, it.id, it.rev)
		}

	override suspend fun deleteReceiptsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<StoredDocumentIdentifier>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, entities ->
			doDeleteReceipts(groupId, entities)
		}

	override suspend fun purgeReceiptById(entityId: GroupScoped<StoredDocumentIdentifier>) {
		doPurgeReceipt(groupId = entityId.groupId, entityId = entityId.entity.id, rev = entityId.entity.rev)
	}

	override suspend fun purgeReceiptsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<StoredDocumentIdentifier>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, batch ->
			doPurgeReceipts(groupId, batch)
		}

	override suspend fun getDataOwnersWithAccessTo(receipt: GroupScoped<Receipt>): EntityAccessInformation =
		doGetDataOwnersWithAccessTo(groupId = receipt.groupId, receipt = receipt.entity)
}

@InternalIcureApi
private fun fixedReceiptEncryptors(
	config: ApiConfiguration,
): EntityEncryptors<EncryptedReceipt, DecryptedReceipt> =
	// Receipt is a legacy entity type: its encryption is not configurable, and like for maintenance tasks we always use
	// the same fixed configuration.
	GeneratedEntitiesEncryptorInitializer.initializeSingleEntityEncryptors<EncryptedReceipt, DecryptedReceipt>(
		BuiltinRootEntityEncryptionManifest(
			fieldsToEncrypt = setOf("references"),
			recursiveEncryption = emptyMap(),
		),
		emptyMap(),
		// The receipt encryptor does not depend on these options (no legacy content or renamed fields)
		EncryptorOptions(
			useLegacyServiceContentEncryption = false,
			serializeEncryptedSelfUsingLegacyNames = false
		),
		DecryptorOptions(
			unversionedEntitiesDecryptedJsonStrictness = DecryptedJsonStrictness.IgnoreBadValues
		),
		SharedEncryptorsOptions(
			json = Serialization.lenientJson,
			cryptoService = config.crypto.primitives,
		)
	)

@InternalIcureApi
internal fun initReceiptApi(
	rawApi: RawReceiptApi,
	config: ApiConfiguration
): ReceiptApi {
	val receiptEncryptors = fixedReceiptEncryptors(config)
	val decryptedFlavour = decryptedApiFlavour(config, receiptEncryptors)
	val encryptedFlavour = encryptedApiFlavour(config)
	val tryAndRecoverFlavour = tryAndRecoverApiFlavour(config, receiptEncryptors)
	return ReceiptApiImpl(
		rawApi,
		config,
		encryptedFlavour,
		decryptedFlavour,
		tryAndRecoverFlavour
	)
}

@InternalIcureApi
private class ReceiptApiImpl(
	private val rawApi: RawReceiptApi,
	private val config: ApiConfiguration,
	private val encryptedFlavour: FlavouredApi<EncryptedReceipt, EncryptedReceipt>,
	private val decryptedFlavour: FlavouredApi<EncryptedReceipt, DecryptedReceipt>,
	private val tryAndRecoverFlavour: FlavouredApi<EncryptedReceipt, Receipt>,
) : ReceiptApi,
	ReceiptFlavouredApi<DecryptedReceipt> by ReceiptFlavouredApiImpl(rawApi, config, decryptedFlavour),
	ReceiptBasicFlavourlessApi by ReceiptBasicFlavourlessApiImpl(rawApi, config) {
	override val encrypted: ReceiptFlavouredApi<EncryptedReceipt> = ReceiptFlavouredApiImpl(rawApi, config, encryptedFlavour)
	override val tryAndRecover: ReceiptFlavouredApi<Receipt> = ReceiptFlavouredApiImpl(rawApi, config, tryAndRecoverFlavour)
	override val inGroup: ReceiptInGroupApi = object : ReceiptInGroupApi,
		ReceiptFlavouredInGroupApi<DecryptedReceipt> by ReceiptFlavouredInGroupApiImpl(rawApi, config, decryptedFlavour),
		ReceiptBasicFlavourlessInGroupApi by ReceiptBasicFlavourlessInGroupApiImpl(rawApi, config) {

		override val encrypted: ReceiptFlavouredInGroupApi<EncryptedReceipt> =
			ReceiptFlavouredInGroupApiImpl(rawApi, config, encryptedFlavour)
		override val tryAndRecover: ReceiptFlavouredInGroupApi<Receipt> =
			ReceiptFlavouredInGroupApiImpl(rawApi, config, tryAndRecoverFlavour)

		override suspend fun withEncryptionMetadata(
			groupId: String,
			base: DecryptedReceipt?,
			patient: GroupScoped<Patient>?,
			user: User?,
			delegates: Map<String, AccessLevel>,
			secretId: SecretIdUseOption,
			alternateRootDelegateId: String?
		): GroupScoped<DecryptedReceipt> =
			GroupScoped(
				doWithEncryptionMetadata(
					groupId = groupId,
					base = base,
					patient = patient?.entity,
					patientGroupId = patient?.groupId,
					user = user,
					delegates = delegates,
					secretId = secretId,
					alternateRootDelegateId = alternateRootDelegateId
				),
				groupId
			)

		override suspend fun withEncryptionMetadataAndDelegates(
			groupId: String,
			base: DecryptedReceipt?,
			patient: GroupScoped<Patient>?,
			delegates: Map<String, ReceiptDelegateOptions>,
			user: User?,
			secretId: SecretIdUseOption,
			alternateRootDelegateId: String?
		): GroupScoped<DecryptedReceipt> =
			GroupScoped(
				doWithEncryptionMetadataAndDelegates(
					groupId = groupId,
					base = base,
					patient = patient?.entity,
					patientGroupId = patient?.groupId,
					user = user,
					delegates = delegates,
					secretId = secretId,
					alternateRootDelegateId = alternateRootDelegateId
				),
				groupId
			)

		override suspend fun getEncryptionKeysOf(receipt: GroupScoped<Receipt>): Set<HexString> =
			doGetEncryptionKeysOf(groupId = receipt.groupId, receipt = receipt.entity)

		override suspend fun getSecretIdsOf(receipt: GroupScoped<Receipt>): Map<String, Set<EntityReferenceInGroup>> =
			doGetSecretIdsOf(receipt.groupId, receipt.entity)

		override suspend fun hasWriteAccess(receipt: GroupScoped<Receipt>): Boolean =
			doHasWriteAccess(groupId = receipt.groupId, receipt = receipt.entity)

		override suspend fun decryptPatientIdOf(receipt: GroupScoped<Receipt>): Set<EntityReferenceInGroup> =
			doDecryptPatientIdOf(groupId = receipt.groupId, receipt = receipt.entity)

		override suspend fun createDelegationDeAnonymizationMetadata(
			entity: GroupScoped<Receipt>,
			delegates: Set<EntityReferenceInGroup>,
		) {
			doCreateDelegationDeAnonymizationMetadata(groupId = entity.groupId, entity = entity.entity, delegates = delegates)
		}

		override suspend fun decrypt(receipts: List<GroupScoped<EncryptedReceipt>>): List<GroupScoped<DecryptedReceipt>> =
			receipts.mapExactlyChunkedByGroup { groupId, entities ->
				decryptedFlavour.maybeDecrypt(groupId, entities)
			}

		override suspend fun tryDecrypt(receipts: List<GroupScoped<EncryptedReceipt>>): List<GroupScoped<Receipt>> =
			receipts.mapExactlyChunkedByGroup { groupId, entities ->
				tryAndRecoverFlavour.maybeDecrypt(groupId, entities)
			}


		override suspend fun matchReceiptsByCustomFilter(groupId: String, filter: CustomFilterOption): PaginatedListIterator<String> =
			rawApi.doMatchReceiptsByCustomFilter(
				groupId = groupId,
				filter = filter,
				config = config,
			)
	}

	override suspend fun withEncryptionMetadata(
		base: DecryptedReceipt?,
		patient: Patient?,
		user: User?,
		delegates: Map<String, AccessLevel>,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedReceipt =
		doWithEncryptionMetadata(
			groupId = null,
			base = base,
			patient = patient,
			patientGroupId = null,
			user = user,
			delegates = delegates,
			secretId = secretId,
			alternateRootDelegateId = alternateRootDelegateId
		)

	override suspend fun withEncryptionMetadataAndDelegates(
		base: DecryptedReceipt?,
		patient: Patient?,
		delegates: Map<String, ReceiptDelegateOptions>,
		user: User?,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedReceipt =
		doWithEncryptionMetadataAndDelegates(
			groupId = null,
			base = base,
			patient = patient,
			patientGroupId = null,
			user = user,
			delegates = delegates,
			secretId = secretId,
			alternateRootDelegateId = alternateRootDelegateId
		)

	private suspend fun doWithEncryptionMetadata(
		groupId: String?,
		base: DecryptedReceipt?,
		patient: Patient?,
		patientGroupId: String?,
		user: User?,
		delegates: Map<String, AccessLevel>,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedReceipt =
		doWithEncryptionMetadataAndDelegates(
			groupId = groupId,
			base = base,
			patient = patient,
			patientGroupId = patientGroupId,
			user = user,
			delegates = delegates.mapValues { it.value.toDefaultDelegateOptions() },
			secretId = secretId,
			alternateRootDelegateId = alternateRootDelegateId
		)

	private suspend fun doWithEncryptionMetadataAndDelegates(
		groupId: String?,
		base: DecryptedReceipt?,
		patient: Patient?,
		patientGroupId: String?,
		user: User?,
		delegates: Map<String, DelegateOptions>,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedReceipt =
		config.crypto.entity.entityWithInitializedEncryptedMetadata(
			groupId,
			(base ?: DecryptedReceipt(config.crypto.primitives.strongRandom.randomUUID())).copy(
				created = base?.created ?: currentEpochMs(),
				modified = base?.modified ?: currentEpochMs(),
				responsible = base?.responsible ?: user?.takeIf { config.autofillAuthor }?.dataOwnerId,
				author = base?.author ?: user?.id?.takeIf { config.autofillAuthor },
			),
			EntityWithEncryptionMetadataTypeName.Builtin.Receipt,
			patient?.let {
				OwningEntityDetails(
					patientGroupId,
					it.id,
					config.crypto.entity.resolveSecretIdOption(
						patientGroupId,
						it,
						EntityWithEncryptionMetadataTypeName.Builtin.Patient,
						secretId
					)
				)
			},
			initializeEncryptionKey = true,
			autoDelegations = (delegates + user?.autoDelegationsFor(DelegationTag.MedicalInformation)
				.orEmpty()).keyAsLocalDataOwnerReferences(),
			alternateRootDataOwnerReference = alternateRootDelegateId?.let { EntityReferenceInGroup(it, groupId) },
		).updatedEntity

	override suspend fun getAndDecryptReceiptAttachment(receipt: Receipt, attachmentId: String) =
		rawApi.getReceiptAttachment(receipt.id, attachmentId).successBody().let {
			val aesKey = config.crypto.entity.tryDecryptAndImportAnyEncryptionKey(
				null,
				listOf(receipt),
				EntityWithEncryptionMetadataTypeName.Builtin.Receipt
			)[receipt.id]?.key
				?: throw UnavailableEncryptionKeyException("Cannot extract decryption key from Receipt(\"${receipt.id}\")")
			config.crypto.primitives.aes.decrypt(it, aesKey)
		}

	override suspend fun getEncryptionKeysOf(receipt: Receipt): Set<HexString> = doGetEncryptionKeysOf(groupId = null, receipt = receipt)

	private suspend fun doGetEncryptionKeysOf(groupId: String?, receipt: Receipt): Set<HexString> =
		config.crypto.entity.encryptionKeysOf(groupId, receipt, EntityWithEncryptionMetadataTypeName.Builtin.Receipt, null)

	override suspend fun getSecretIdsOf(receipt: Receipt): Map<String, Set<EntityReferenceInGroup>> =
		doGetSecretIdsOf(null, receipt)

	private suspend fun doGetSecretIdsOf(groupId: String?, receipt: Receipt): Map<String, Set<EntityReferenceInGroup>> =
		ensureNonNull(
			config.crypto.entity.secretIdsWithDataOwnersInfo(groupId, listOf(receipt), EntityWithEncryptionMetadataTypeName.Builtin.Receipt).values.singleOrNull()
		) {
			"Method secretIdsWithDataOwnersInfo should have returned single item for single receipt"
		}

	override suspend fun hasWriteAccess(receipt: Receipt): Boolean = doHasWriteAccess(groupId = null, receipt = receipt)

	private suspend fun doHasWriteAccess(groupId: String?, receipt: Receipt): Boolean =
		config.crypto.entity.hasWriteAccess(groupId, receipt, EntityWithEncryptionMetadataTypeName.Builtin.Receipt)

	override suspend fun decryptPatientIdOf(receipt: Receipt): Set<EntityReferenceInGroup> =
		doDecryptPatientIdOf(groupId = null, receipt = receipt)

	private suspend fun doDecryptPatientIdOf(groupId: String?, receipt: Receipt): Set<EntityReferenceInGroup> =
		config.crypto.entity.owningEntityIdsOf(
			groupId,
			receipt,
			EntityWithEncryptionMetadataTypeName.Builtin.Receipt,
			null
		).mapTo(mutableSetOf()) { config.crypto.entity.parseReference(groupId, it) }

	override suspend fun createDelegationDeAnonymizationMetadata(entity: Receipt, delegates: Set<String>) {
		doCreateDelegationDeAnonymizationMetadata(groupId = null, entity, delegates.asLocalDataOwnerReferences())
	}

	private suspend fun doCreateDelegationDeAnonymizationMetadata(groupId: String?, entity: Receipt, delegates: Set<EntityReferenceInGroup>) {
		config.crypto.delegationsDeAnonymization.createOrUpdateDeAnonymizationInfo(
			groupId,
			entity,
			EntityWithEncryptionMetadataTypeName.Builtin.Receipt,
			delegates
		)
	}

	override suspend fun logReceipt(user: User, docId: String, refs: List<String>, blobType: String, blob: ByteArray): Receipt {
		val newReceipt = withEncryptionMetadata(
			base = DecryptedReceipt(
				id = config.crypto.primitives.strongRandom.randomUUID(),
				documentId = docId,
				references = refs
			),
			user = user,
			patient = null,
			alternateRootDelegateId = null
		).let { createReceipt(it) }
		checkNotNull(newReceipt.rev) {
			"Receipt creation failed"
		}
		return if(blob.isNotEmpty()) {
			setRawReceiptAttachment(newReceipt.id, newReceipt.rev, blobType, blob)
		} else {
			newReceipt
		}
	}

	override suspend fun encryptAndSetReceiptAttachment(receipt: Receipt, blobType: String, attachment: ByteArray): EncryptedReceipt {
		val aesKey = config.crypto.entity.tryDecryptAndImportAnyEncryptionKey(
			null,
			listOf(receipt),
			EntityWithEncryptionMetadataTypeName.Builtin.Receipt
		)[receipt.id]?.key
			?: throw UnavailableEncryptionKeyException("Cannot extract encryption key from receipt")
		val payload = config.crypto.primitives.aes.encrypt(attachment, aesKey)
		return rawApi.setReceiptAttachment(
			receiptId = receipt.id,
			rev = receipt.rev ?: throw IllegalArgumentException("Receipt must have a revision set before setting the attachment"),
			blobType = blobType,
			payload = payload,
		).successBody()
	}

	override suspend fun decrypt(receipt: EncryptedReceipt): DecryptedReceipt =
		decryptedFlavour.maybeDecrypt(null, receipt)

	override suspend fun tryDecrypt(receipt: EncryptedReceipt): Receipt =
		tryAndRecoverFlavour.maybeDecrypt(null, receipt)

	override suspend fun matchReceiptsByCustomFilter(filter: CustomFilterOption): PaginatedListIterator<String> =
		rawApi.doMatchReceiptsByCustomFilter(
			groupId = null,
			filter = filter,
			config = config,
		)
}

@InternalIcureApi
internal fun initReceiptBasicApi(
	rawApi: RawReceiptApi,
	config: BasicApiConfiguration
): ReceiptBasicApi = ReceiptBasicApiImpl(
	rawApi,
	config,
	encryptedApiFlavour(config)
)

@InternalIcureApi
private class ReceiptBasicApiImpl(
	private val rawApi: RawReceiptApi,
	private val config: BasicApiConfiguration,
	private val encryptedFlavour: FlavouredApi<EncryptedReceipt, EncryptedReceipt>,
) : ReceiptBasicApi,
	ReceiptBasicFlavouredApi<EncryptedReceipt> by ReceiptBasicFlavouredApiImpl(rawApi, config, encryptedFlavour),
	ReceiptBasicFlavourlessApi by ReceiptBasicFlavourlessApiImpl(rawApi, config) {
	override val inGroup: ReceiptBasicInGroupApi = object : ReceiptBasicInGroupApi,
		ReceiptBasicFlavouredInGroupApi<EncryptedReceipt> by ReceiptBasicFlavouredInGroupApiImpl(rawApi, config, encryptedFlavour),
		ReceiptBasicFlavourlessInGroupApi by ReceiptBasicFlavourlessInGroupApiImpl(rawApi, config) {
		override suspend fun matchReceiptsByCustomFilter(groupId: String, filter: BasicCustomFilterOption): PaginatedListIterator<String> =
			rawApi.doMatchReceiptsByCustomFilter(
				groupId = groupId,
				filter = filter,
				config = config,
			)
	}

	override suspend fun matchReceiptsByCustomFilter(filter: BasicCustomFilterOption): PaginatedListIterator<String> =
		rawApi.doMatchReceiptsByCustomFilter(
			groupId = null,
			filter = filter,
			config = config,
		)
}
