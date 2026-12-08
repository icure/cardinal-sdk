package com.icure.cardinal.sdk.api.impl

import com.icure.cardinal.sdk.api.DocumentBasicFlavouredInGroupApi
import com.icure.cardinal.sdk.api.DocumentBasicFlavourlessInGroupApi
import com.icure.cardinal.sdk.api.DocumentBasicInGroupApi
import com.icure.cardinal.sdk.api.DocumentBasicApi
import com.icure.cardinal.sdk.api.DocumentFlavouredInGroupApi
import com.icure.cardinal.sdk.api.DocumentInGroupApi
import com.icure.cardinal.sdk.api.DocumentApi
import com.icure.cardinal.sdk.api.DocumentBasicFlavouredApi
import com.icure.cardinal.sdk.api.DocumentBasicFlavourlessApi
import com.icure.cardinal.sdk.api.DocumentFlavouredApi
import com.icure.cardinal.sdk.api.raw.RawDocumentApi
import com.icure.cardinal.sdk.api.raw.successBodyOrNull404
import com.icure.cardinal.sdk.api.raw.successBodyOrThrowRevisionConflict
import com.icure.cardinal.sdk.crypto.entities.DelegateOptions
import com.icure.cardinal.sdk.crypto.entities.DocumentDelegateOptions
import com.icure.cardinal.sdk.crypto.entities.DocumentShareOptions
import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.cardinal.sdk.crypto.entities.EntityAccessInformation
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
import com.icure.cardinal.sdk.filters.mapDocumentFilterOptions
import com.icure.cardinal.sdk.model.Document
import com.icure.cardinal.sdk.model.DecryptedDocument
import com.icure.cardinal.sdk.model.EncryptedDocument
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.model.GroupScoped
import com.icure.cardinal.sdk.model.ListOfIds
import com.icure.cardinal.sdk.model.ListOfIdsAndRev
import com.icure.cardinal.sdk.model.Message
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
import com.icure.cardinal.sdk.utils.UnavailableEncryptionKeyException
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
): FlavouredApi<EncryptedDocument, EncryptedDocument> = FlavouredApi.encrypted(
	config = config,
)

@InternalIcureApi
private fun decryptedApiFlavour(
	config: ApiConfiguration
): FlavouredApi<EncryptedDocument, DecryptedDocument> = FlavouredApi.decrypted(
	config = config,
	type = EntityWithEncryptionMetadataTypeName.Builtin.Document,
	encryptors = config.encryptors.document,
	getRootModelVersion = EncryptedDocument::customisedModelVersion,
)

@InternalIcureApi
private fun tryAndRecoverApiFlavour(
	config: ApiConfiguration
): FlavouredApi<EncryptedDocument, Document> = FlavouredApi.tryAndRecover(
	config = config,
	type = EntityWithEncryptionMetadataTypeName.Builtin.Document,
	encryptors = config.encryptors.document,
	getRootModelVersion = EncryptedDocument::customisedModelVersion,
)

@OptIn(InternalIcureApi::class)
private suspend fun RawDocumentApi.doMatchDocumentsByCustomFilter(
	groupId: String?,
	filter: CustomFilterOption,
	config: BasicApiConfiguration,
): PaginatedListIterator<String> {
	val (mappedFilter, manifest) = mapCustomFilterOptions(
		filterOption = filter,
		viewManifests = requireNotNull(config.customViewsOptions?.documentManifest) {
			"SDK was not configured for custom views"
		},
		config = config,
		requestGroup = groupId,
		encryptedEntityType = EntityWithEncryptionMetadataTypeName.Builtin.Document,
	)
	val filterLambda: suspend (filter: CustomFilter) -> PaginatedList<IdWithValue> = if (groupId == null) {
		{
			matchDocumentsByCustomFilter(it).successBody()
		}
	} else {
		{
			matchDocumentsByCustomFilterInGroup(groupId = groupId, it).successBody()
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
private abstract class AbstractDocumentBasicFlavouredApi<E : Document>(
	protected val rawApi: RawDocumentApi,
	protected open val config: BasicApiConfiguration,
	protected val flavour: FlavouredApi<EncryptedDocument, E>
) : FlavouredApi<EncryptedDocument, E> by flavour {

	protected suspend fun doCreateDocument(groupId: String?, entity: E): E {
		requireIsValidForCreation(entity)
		val encrypted = validateAndMaybeEncrypt(groupId, entity)
		return if (groupId == null) {
			rawApi.createDocument(documentDto = encrypted)
		} else {
			rawApi.createDocumentInGroup(groupId = groupId, documentDto = encrypted)
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doCreateDocuments(groupId: String?, entities: List<E>): List<E> = skipRequestOnEmptyList(entities) { documents ->
		val encrypted = validateAndMaybeEncrypt(groupId, documents)
		if (groupId == null) {
			rawApi.createDocuments(documentDtos = encrypted)
		} else {
			rawApi.createDocumentsInGroup(groupId = groupId, documentDtos = encrypted)
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doUndeleteDocument(groupId: String?, entityId: String, rev: String): E =
		if (groupId == null) {
			rawApi.undeleteDocument(documentId = entityId, rev = rev)
		} else {
			rawApi.undeleteDocumentInGroup(groupId = groupId, documentId = entityId, rev = rev)
		}.successBodyOrThrowRevisionConflict().let { maybeDecrypt(groupId, it) }

	protected suspend fun doUndeleteDocuments(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<E> =
		skipRequestOnEmptyList(entityIds) { ids ->
			if (groupId == null) {
				rawApi.undeleteDocuments(documentIds = ListOfIdsAndRev(ids))
			} else {
				rawApi.undeleteDocumentsInGroup(groupId = groupId, documentIds = ListOfIdsAndRev(ids))
			}.successBody().let { maybeDecrypt(entitiesGroupId = groupId, entities = it) }
		}

	protected suspend fun doModifyDocument(groupId: String?, entity: E): E {
		requireIsValidForModification(entity)
		val encrypted = validateAndMaybeEncrypt(groupId, entity)
		return if (groupId == null) {
			rawApi.modifyDocument(documentDto = encrypted)
		} else {
			rawApi.modifyDocumentInGroup(groupId = groupId, documentDto = encrypted)
		}.successBodyOrThrowRevisionConflict().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doModifyDocuments(groupId: String?, entities: List<E>): List<E> = skipRequestOnEmptyList(entities) { documents ->
		val encrypted = validateAndMaybeEncrypt(groupId, documents)
		return if (groupId == null) {
			rawApi.modifyDocuments(documentDtos = encrypted)
		} else {
			rawApi.modifyDocumentsInGroup(groupId = groupId, documentDtos = encrypted)
		}.successBodyOrThrowRevisionConflict().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doGetDocument(groupId: String?, entityId: String): E? =
		if (groupId == null) {
			rawApi.getDocument(documentId = entityId)
		} else {
			rawApi.getDocumentInGroup(groupId = groupId, documentId = entityId)
		}.successBodyOrNull404()?.let {
			maybeDecrypt(groupId, it)
		}

	suspend fun doGetDocuments(groupId: String?, entityIds: List<String>): List<E> = skipRequestOnEmptyList(entityIds) { ids ->
		if (groupId == null) {
			rawApi.getDocuments(documentIds = ListOfIds(ids))
		} else {
			rawApi.getDocumentsInGroup(groupId = groupId, documentIds = ListOfIds(ids))
		}.successBody().let { maybeDecrypt(groupId, it) }
	}

}

@InternalIcureApi
private class DocumentBasicFlavouredApiImpl<E : Document>(
	rawApi: RawDocumentApi,
	config: BasicApiConfiguration,
	flavour: FlavouredApi<EncryptedDocument, E>
) : DocumentBasicFlavouredApi<E>, AbstractDocumentBasicFlavouredApi<E>(rawApi, config, flavour) {

	override suspend fun createDocument(entity: E): E = doCreateDocument(groupId = null, entity = entity)

	override suspend fun createDocuments(entities: List<E>): List<E> {
		requireIsValidForCreation(entities)
		return doCreateDocuments(groupId = null, entities = entities)
	}

	override suspend fun undeleteDocumentById(id: String, rev: String): E = doUndeleteDocument(groupId = null, entityId = id, rev = rev)

	override suspend fun undeleteDocumentsByIds(entityIds: List<StoredDocumentIdentifier>): List<E> =
		doUndeleteDocuments(groupId = null, entityIds = entityIds)

	override suspend fun modifyDocument(entity: E) = doModifyDocument(groupId = null, entity = entity)

	override suspend fun modifyDocuments(entities: List<E>): List<E> {
		requireIsValidForModification(entities)
		return doModifyDocuments(groupId = null, entities = entities)
	}

	override suspend fun getDocument(entityId: String) = doGetDocument(groupId = null, entityId = entityId)

	override suspend fun getDocuments(entityIds: List<String>) = doGetDocuments(groupId = null, entityIds = entityIds)
}

@InternalIcureApi
private class DocumentBasicFlavouredInGroupApiImpl<E : Document>(
	rawApi: RawDocumentApi,
	config: BasicApiConfiguration,
	flavour: FlavouredApi<EncryptedDocument, E>
) : DocumentBasicFlavouredInGroupApi<E>, AbstractDocumentBasicFlavouredApi<E>(rawApi, config, flavour) {

	override suspend fun createDocument(entity: GroupScoped<E>): GroupScoped<E> = groupScopedWith(entity) { groupId, it ->
		doCreateDocument(groupId = groupId, entity = it)
	}

	override suspend fun createDocuments(entities: List<GroupScoped<E>>): List<GroupScoped<E>> {
		requireIsValidForCreationInGroup(entities)
		return entities.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doCreateDocuments(groupId = groupId, entities = chunk)
		}
	}

	override suspend fun undeleteDocumentById(entityId: GroupScoped<StoredDocumentIdentifier>) = groupScopedWith(entityId) { groupId, it ->
		doUndeleteDocument(groupId = groupId, entityId = it.id, rev = it.rev)
	}

	override suspend fun undeleteDocumentsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<E>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doUndeleteDocuments(groupId = groupId, entityIds = chunk)
		}

	override suspend fun modifyDocument(entity: GroupScoped<E>): GroupScoped<E> = groupScopedWith(entity) { groupId, it ->
		doModifyDocument(groupId = groupId, entity = it)
	}

	override suspend fun modifyDocuments(entities: List<GroupScoped<E>>): List<GroupScoped<E>> {
		requireIsValidForModificationInGroup(entities)
		return entities.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doModifyDocuments(groupId = groupId, entities = chunk)
		}
	}

	override suspend fun getDocument(groupId: String, entityId: String): GroupScoped<E>? = groupScopedIn(groupId) {
		doGetDocument(groupId = groupId, entityId = entityId)
	}

	override suspend fun getDocuments(groupId: String, entityIds: List<String>): List<GroupScoped<E>> = groupScopedListIn(groupId) {
		doGetDocuments(groupId = groupId, entityIds = entityIds)
	}
}

@InternalIcureApi
private abstract class AbstractDocumentFlavouredApi<E : Document>(
	rawApi: RawDocumentApi,
	override val config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedDocument, E>
) : AbstractDocumentBasicFlavouredApi<E>(rawApi, config, flavour) {

	protected suspend fun doShareWithMany(
		groupId: String?,
		document: E,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "shareOptions") Map<EntityReferenceInGroup, DocumentShareOptions>
	): E =
		config.crypto.entity.simpleShareOrUpdateEncryptedEntityMetadata(
			entityGroupId = groupId,
			entity = document,
			entityType = EntityWithEncryptionMetadataTypeName.Builtin.Document,
			delegates = delegates,
			autoRetry = true,
			getUpdatedEntity = { doGetDocument(groupId, it) ?: throw NotFoundException("Document $it not found") },
			{
				maybeDecrypt(
					groupId,
					if (groupId == null)
						rawApi.bulkShare(request = it).successBody()
					else
						rawApi.bulkShare(request = it, groupId = groupId).successBody()
				)
			}
		).updatedEntityOrThrow()

	protected suspend inline fun <T : Any> doFilterDocumentsBy(
		groupId: String?,
		filter: FilterOptions<Document>,
		crossinline mapEntity: (E) -> T
	): PaginatedListIterator<T> =
		IdsPageIterator(
			rawApi.matchDocumentsBy(
				filter = mapDocumentFilterOptions(
					filter,
					config,
					groupId
				)
			).successBody(),
		) {
			doGetDocuments(groupId, it).map { document -> mapEntity(document) }
		}
}

@InternalIcureApi
private class DocumentFlavouredApiImpl<E : Document>(
	rawApi: RawDocumentApi,
	config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedDocument, E>
) : AbstractDocumentFlavouredApi<E>(rawApi, config, flavour),
	DocumentBasicFlavouredApi<E> by DocumentBasicFlavouredApiImpl(rawApi, config, flavour),
	DocumentFlavouredApi<E> {

	override suspend fun shareWith(
		delegateId: String,
		document: E,
		options: DocumentShareOptions?,
	): E =
		shareWithMany(document, mapOf(Pair(delegateId, options ?: DocumentShareOptions())))

	override suspend fun shareWithMany(document: E, delegates: Map<String, DocumentShareOptions>): E =
		doShareWithMany(groupId = null, document = document, delegates = delegates.keyAsLocalDataOwnerReferences())

	override suspend fun filterDocumentsBySorted(filter: SortableFilterOptions<Document>): PaginatedListIterator<E> =
		filterDocumentsBy(filter)

	override suspend fun filterDocumentsBy(filter: FilterOptions<Document>): PaginatedListIterator<E> =
		doFilterDocumentsBy(
			null,
			filter
		) { it }
}

@InternalIcureApi
private class DocumentFlavouredInGroupApiImpl<E : Document>(
	rawApi: RawDocumentApi,
	config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedDocument, E>
) : AbstractDocumentFlavouredApi<E>(rawApi, config, flavour),
	DocumentBasicFlavouredInGroupApi<E> by DocumentBasicFlavouredInGroupApiImpl(rawApi, config, flavour),
	DocumentFlavouredInGroupApi<E> {

	override suspend fun shareWith(
		delegate: EntityReferenceInGroup,
		document: GroupScoped<E>,
		options: DocumentShareOptions?
	): GroupScoped<E> = shareWithMany(document, mapOf(delegate to (options ?: DocumentShareOptions())))

	override suspend fun shareWithMany(
		document: GroupScoped<E>,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "shareOptions") Map<EntityReferenceInGroup, DocumentShareOptions>
	): GroupScoped<E> = groupScopedWith(document) { groupId, entity ->
		doShareWithMany(groupId = groupId, document = entity, delegates = delegates)
	}

	override suspend fun filterDocumentsBySorted(
		groupId: String,
		filter: SortableFilterOptions<Document>
	): PaginatedListIterator<GroupScoped<E>> =
		filterDocumentsBy(groupId, filter)

	override suspend fun filterDocumentsBy(
		groupId: String,
		filter: FilterOptions<Document>
	): PaginatedListIterator<GroupScoped<E>> =
		doFilterDocumentsBy(
			groupId,
			filter
		) { GroupScoped(it, groupId) }
}


@InternalIcureApi
private abstract class AbstractDocumentBasicFlavourless(
	protected val rawApi: RawDocumentApi,
	protected val config: BasicApiConfiguration
) {

	protected suspend fun doDeleteDocument(groupId: String?, entityId: String, rev: String): StoredDocumentIdentifier =
		if (groupId == null) {
			rawApi.deleteDocument(documentId = entityId, rev = rev)
		} else {
			rawApi.deleteDocumentInGroup(groupId = groupId, documentId = entityId, rev = rev)
		}.successBodyOrThrowRevisionConflict().toStoredDocumentIdentifier()

	protected suspend fun doDeleteDocuments(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		skipRequestOnEmptyList(entityIds) { ids ->
			if (groupId == null) {
				rawApi.deleteDocumentsWithRev(documentIds = ListOfIdsAndRev(ids))
			} else {
				rawApi.deleteDocumentsInGroup(groupId = groupId, documentIds = ListOfIdsAndRev(ids))
			}.successBody().toStoredDocumentIdentifier()
		}

	protected suspend fun doPurgeDocument(groupId: String?, entityId: String, rev: String) {
		if (groupId == null) {
			rawApi.purgeDocument(documentId = entityId, rev = rev)
		} else {
			rawApi.purgeDocumentInGroup(groupId = groupId, documentId = entityId, rev = rev)
		}.successBodyOrThrowRevisionConflict()
	}

	protected suspend fun doPurgeDocuments(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		skipRequestOnEmptyList(entityIds) { ids ->
			if (groupId == null) {
				rawApi.purgeDocuments(documentIds = ListOfIdsAndRev(ids))
			} else {
				rawApi.purgeDocumentsInGroup(groupId = groupId, documentIds = ListOfIdsAndRev(ids))
			}.successBody().toStoredDocumentIdentifier()
		}

	protected suspend fun doGetDataOwnersWithAccessTo(groupId: String?, document: Document): EntityAccessInformation =
		config.crypto.entityAccessInformationProvider.getDataOwnersWithAccessTo(
			groupId,
			document,
			EntityWithEncryptionMetadataTypeName.Builtin.Document,
		)
}

@InternalIcureApi
private class DocumentBasicFlavourlessApiImpl(
	rawApi: RawDocumentApi,
	config: BasicApiConfiguration
) : AbstractDocumentBasicFlavourless(rawApi, config), DocumentBasicFlavourlessApi {

	override suspend fun deleteDocumentById(entityId: String, rev: String): StoredDocumentIdentifier =
		doDeleteDocument(groupId = null, entityId = entityId, rev = rev)

	override suspend fun deleteDocumentsByIds(entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		doDeleteDocuments(groupId = null, entityIds = entityIds)

	override suspend fun purgeDocumentById(id: String, rev: String) {
		doPurgeDocument(groupId = null, entityId = id, rev = rev)
	}

	override suspend fun purgeDocumentsByIds(entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		doPurgeDocuments(groupId = null, entityIds = entityIds)

	override suspend fun getRawMainAttachment(documentId: String) =
		rawApi.getMainAttachment(documentId = documentId).successBody()

	override suspend fun getRawSecondaryAttachment(documentId: String, key: String) =
		rawApi.getSecondaryAttachment(documentId = documentId, key = key).successBody()

	override suspend fun setRawMainAttachment(
		documentId: String,
		rev: String,
		utis: List<String>?,
		attachment: ByteArray,
		encrypted: Boolean,
	) =
		rawApi.setDocumentAttachment(
			documentId = documentId,
			rev = rev,
			utis = utis,
			payload = attachment,
			lengthHeader = attachment.size.toLong(),
			encrypted = encrypted
		).successBody()

	override suspend fun setRawSecondaryAttachment(
		documentId: String,
		key: String,
		rev: String,
		utis: List<String>?,
		attachment: ByteArray,
		encrypted: Boolean,
	) =
		rawApi.setSecondaryAttachment(
			documentId = documentId,
			key = key,
			rev = rev,
			utis = utis,
			payload = attachment,
			lengthHeader = attachment.size.toLong(),
			encrypted = encrypted
		).successBody()

	override suspend fun deleteMainAttachment(entityId: String, rev: String) =
		rawApi.deleteAttachment(documentId = entityId, rev = rev).successBody()

	override suspend fun deleteSecondaryAttachment(documentId: String, key: String, rev: String) =
		rawApi.deleteSecondaryAttachment(documentId = documentId, key = key, rev = rev).successBody()

	override suspend fun getDataOwnersWithAccessTo(document: Document): EntityAccessInformation =
		doGetDataOwnersWithAccessTo(groupId = null, document = document)
}

@InternalIcureApi
private class DocumentBasicFlavourlessInGroupApiImpl(
	rawApi: RawDocumentApi,
	config: BasicApiConfiguration
) : AbstractDocumentBasicFlavourless(rawApi, config), DocumentBasicFlavourlessInGroupApi {
	override suspend fun deleteDocumentById(entityId: GroupScoped<StoredDocumentIdentifier>): GroupScoped<StoredDocumentIdentifier> =
		groupScopedWith(entityId) { groupId, it ->
			doDeleteDocument(groupId = groupId, entityId = it.id, rev = it.rev)
		}

	override suspend fun deleteDocumentsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<StoredDocumentIdentifier>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, entities ->
			doDeleteDocuments(groupId, entities)
		}

	override suspend fun purgeDocumentById(entityId: GroupScoped<StoredDocumentIdentifier>) {
		doPurgeDocument(groupId = entityId.groupId, entityId = entityId.entity.id, rev = entityId.entity.rev)
	}

	override suspend fun purgeDocumentsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<StoredDocumentIdentifier>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, batch ->
			doPurgeDocuments(groupId, batch)
		}

	override suspend fun getDataOwnersWithAccessTo(document: GroupScoped<Document>): EntityAccessInformation =
		doGetDataOwnersWithAccessTo(groupId = document.groupId, document = document.entity)
}

@InternalIcureApi
internal fun initDocumentApi(
	rawApi: RawDocumentApi,
	config: ApiConfiguration
): DocumentApi {
	val decryptedFlavour = decryptedApiFlavour(config)
	val encryptedFlavour = encryptedApiFlavour(config)
	val tryAndRecoverFlavour = tryAndRecoverApiFlavour(config)
	return DocumentApiImpl(
		rawApi,
		config,
		encryptedFlavour,
		decryptedFlavour,
		tryAndRecoverFlavour
	)
}

@InternalIcureApi
private class DocumentApiImpl(
	private val rawApi: RawDocumentApi,
	private val config: ApiConfiguration,
	private val encryptedFlavour: FlavouredApi<EncryptedDocument, EncryptedDocument>,
	private val decryptedFlavour: FlavouredApi<EncryptedDocument, DecryptedDocument>,
	private val tryAndRecoverFlavour: FlavouredApi<EncryptedDocument, Document>
) : DocumentApi,
	DocumentBasicFlavourlessApi by DocumentBasicFlavourlessApiImpl(rawApi, config),
	DocumentFlavouredApi<DecryptedDocument> by DocumentFlavouredApiImpl(rawApi, config, decryptedFlavour) {
	override val encrypted: DocumentFlavouredApi<EncryptedDocument> = DocumentFlavouredApiImpl(rawApi, config, encryptedFlavour)

	override val tryAndRecover: DocumentFlavouredApi<Document> = DocumentFlavouredApiImpl(rawApi, config, tryAndRecoverFlavour)

	private val crypto get() = config.crypto

	override val inGroup: DocumentInGroupApi = object : DocumentInGroupApi,
		DocumentBasicFlavourlessInGroupApi by DocumentBasicFlavourlessInGroupApiImpl(rawApi, config),
		DocumentFlavouredInGroupApi<DecryptedDocument> by DocumentFlavouredInGroupApiImpl(rawApi, config, decryptedFlavour) {
		override val encrypted: DocumentFlavouredInGroupApi<EncryptedDocument> =
			DocumentFlavouredInGroupApiImpl(rawApi, config, encryptedFlavour)
		override val tryAndRecover: DocumentFlavouredInGroupApi<Document> =
			DocumentFlavouredInGroupApiImpl(rawApi, config, tryAndRecoverFlavour)

		override suspend fun withEncryptionMetadataLinkedToMessage(
			entityGroupId: String,
			base: DecryptedDocument?,
			message: GroupScoped<Message>,
			user: User?,
			delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "accessLevel") Map<EntityReferenceInGroup, AccessLevel>,
			secretId: SecretIdUseOption,
			alternateRootDelegateReference: EntityReferenceInGroup?,
		): GroupScoped<DecryptedDocument> = GroupScoped(
			doWithEncryptionMetadata(
				entityGroupId,
				base,
				user,
				delegates,
				alternateRootDelegateReference,
				OwningEntityDetails(
					message.groupId,
					message.entity.id,
					crypto.entity.resolveSecretIdOption(message.groupId, message.entity, EntityWithEncryptionMetadataTypeName.Builtin.Message, secretId)
				)
			),
			entityGroupId,
		)

		override suspend fun withEncryptionMetadataAndDelegatesLinkedToMessage(
			entityGroupId: String,
			base: DecryptedDocument?,
			message: GroupScoped<Message>,
			delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "delegateOptions") Map<EntityReferenceInGroup, DocumentDelegateOptions>,
			user: User?,
			secretId: SecretIdUseOption,
			alternateRootDelegateReference: EntityReferenceInGroup?,
		): GroupScoped<DecryptedDocument> = GroupScoped(
			doWithEncryptionMetadataAndDelegates(
				entityGroupId,
				base,
				user,
				delegates,
				alternateRootDelegateReference,
				OwningEntityDetails(
					message.groupId,
					message.entity.id,
					crypto.entity.resolveSecretIdOption(message.groupId, message.entity, EntityWithEncryptionMetadataTypeName.Builtin.Message, secretId)
				)
			),
			entityGroupId,
		)

		override suspend fun withEncryptionMetadataLinkedToPatient(
			entityGroupId: String,
			base: DecryptedDocument?,
			patient: GroupScoped<Patient>,
			user: User?,
			delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "accessLevel") Map<EntityReferenceInGroup, AccessLevel>,
			secretId: SecretIdUseOption,
			alternateRootDelegateReference: EntityReferenceInGroup?,
		): GroupScoped<DecryptedDocument> = GroupScoped(
			doWithEncryptionMetadata(
				entityGroupId,
				base,
				user,
				delegates,
				alternateRootDelegateReference,
				OwningEntityDetails(
					patient.groupId,
					patient.entity.id,
					crypto.entity.resolveSecretIdOption(patient.groupId, patient.entity, EntityWithEncryptionMetadataTypeName.Builtin.Patient, secretId)
				)
			),
			entityGroupId,
		)

		override suspend fun withEncryptionMetadataAndDelegatesLinkedToPatient(
			entityGroupId: String,
			base: DecryptedDocument?,
			patient: GroupScoped<Patient>,
			delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "delegateOptions") Map<EntityReferenceInGroup, DocumentDelegateOptions>,
			user: User?,
			secretId: SecretIdUseOption,
			alternateRootDelegateReference: EntityReferenceInGroup?,
		): GroupScoped<DecryptedDocument> = GroupScoped(
			doWithEncryptionMetadataAndDelegates(
				entityGroupId,
				base,
				user,
				delegates,
				alternateRootDelegateReference,
				OwningEntityDetails(
					patient.groupId,
					patient.entity.id,
					crypto.entity.resolveSecretIdOption(patient.groupId, patient.entity, EntityWithEncryptionMetadataTypeName.Builtin.Patient, secretId)
				)
			),
			entityGroupId,
		)

		override suspend fun withEncryptionMetadataUnlinked(
			entityGroupId: String,
			base: DecryptedDocument?,
			user: User?,
			delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "accessLevel") Map<EntityReferenceInGroup, AccessLevel>,
			alternateRootDelegateReference: EntityReferenceInGroup?,
		): GroupScoped<DecryptedDocument> = GroupScoped(
			doWithEncryptionMetadata(
				entityGroupId,
				base,
				user,
				delegates,
				alternateRootDelegateReference,
				null
			),
			entityGroupId,
		)

		override suspend fun withEncryptionMetadataAndDelegatesUnlinked(
			entityGroupId: String,
			base: DecryptedDocument?,
			delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "delegateOptions") Map<EntityReferenceInGroup, DocumentDelegateOptions>,
			user: User?,
			alternateRootDelegateReference: EntityReferenceInGroup?,
		): GroupScoped<DecryptedDocument> = GroupScoped(
			doWithEncryptionMetadataAndDelegates(
				entityGroupId,
				base,
				user,
				delegates,
				alternateRootDelegateReference,
				null
			),
			entityGroupId,
		)

		override suspend fun decrypt(documents: List<GroupScoped<EncryptedDocument>>): List<GroupScoped<DecryptedDocument>> =
			documents.mapExactlyChunkedByGroup { groupId, entities ->
				decryptedFlavour.maybeDecrypt(groupId, entities)
			}

		override suspend fun tryDecrypt(documents: List<GroupScoped<EncryptedDocument>>): List<GroupScoped<Document>> =
			documents.mapExactlyChunkedByGroup { groupId, entities ->
				tryAndRecoverFlavour.maybeDecrypt(groupId, entities)
			}

		override suspend fun createDelegationDeAnonymizationMetadata(
			entity: GroupScoped<Document>,
			delegates: Set<EntityReferenceInGroup>
		) = doCreateDelegationDeAnonymizationMetadata(entity.groupId, entity.entity, delegates)

		override suspend fun encryptAndSetMainAttachment(
			document: GroupScoped<Document>,
			utis: List<String>?,
			attachment: ByteArray,
		): GroupScoped<EncryptedDocument> {
			val aesKey = crypto.entity.tryDecryptAndImportAnyEncryptionKey(document.groupId, listOf(document.entity), EntityWithEncryptionMetadataTypeName.Builtin.Document)[document.entity.id]?.key
				?: throw UnavailableEncryptionKeyException("Cannot extract encryption key from document")
			val payload = crypto.primitives.aes.encrypt(attachment, aesKey)
			return GroupScoped(
				rawApi.setDocumentAttachmentInGroup(
					groupId = document.groupId,
					documentId = document.entity.id,
					rev = document.entity.rev ?: throw IllegalArgumentException("Document must have a revision set before setting the attachment"),
					utis = utis,
					payload = payload,
					lengthHeader = attachment.size.toLong(),
					encrypted = true,
				).successBody(),
				document.groupId,
			)
		}

		override suspend fun getEncryptionKeysOf(document: GroupScoped<Document>): Set<HexString> =
			doGetEncryptionKeysOf(document.groupId, document.entity)

		override suspend fun getSecretIdsOf(document: GroupScoped<Document>): Map<String, Set<EntityReferenceInGroup>> =
			doGetSecretIdsOf(document.groupId, document.entity)

		override suspend fun hasWriteAccess(document: GroupScoped<Document>): Boolean =
			doHasWriteAccess(document.groupId, document.entity)

		override suspend fun decryptOwningEntityIdsOf(document: GroupScoped<Document>): Set<EntityReferenceInGroup> =
			doDecryptOwningEntityIdsOf(document.groupId, document.entity).withExplicitBoundGroup(config)

		override suspend fun matchDocumentsBy(groupId: String, filter: FilterOptions<Document>): List<String> =
			doMatchDocumentsBy(groupId, filter)

		override suspend fun matchDocumentsBySorted(
			groupId: String,
			filter: SortableFilterOptions<Document>
		): List<String> = doMatchDocumentsBySorted(groupId, filter)

		override suspend fun matchDocumentsByCustomFilter(groupId: String, filter: CustomFilterOption): PaginatedListIterator<String> =
			rawApi.doMatchDocumentsByCustomFilter(
				groupId = groupId,
				filter = filter,
				config = config,
			)
	}

	override suspend fun withEncryptionMetadataLinkedToPatient(
		base: DecryptedDocument?,
		patient: Patient,
		user: User?,
		delegates: Map<String, AccessLevel>,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedDocument =
		doWithEncryptionMetadata(
			null,
			base,
			user,
			delegates.keyAsLocalDataOwnerReferences(),
			alternateRootDelegateId?.let { EntityReferenceInGroup(it, null) },
			OwningEntityDetails(
				null,
				patient.id,
				crypto.entity.resolveSecretIdOption(null, patient, EntityWithEncryptionMetadataTypeName.Builtin.Patient, secretId)
			)
		)

	override suspend fun withEncryptionMetadataAndDelegatesLinkedToPatient(
		base: DecryptedDocument?,
		patient: Patient,
		delegates: Map<String, DocumentDelegateOptions>,
		user: User?,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedDocument =
		doWithEncryptionMetadataAndDelegates(
			null,
			base,
			user,
			delegates.keyAsLocalDataOwnerReferences(),
			alternateRootDelegateId?.let { EntityReferenceInGroup(it, null) },
			OwningEntityDetails(
				null,
				patient.id,
				crypto.entity.resolveSecretIdOption(null, patient, EntityWithEncryptionMetadataTypeName.Builtin.Patient, secretId)
			)
		)

	override suspend fun withEncryptionMetadataLinkedToMessage(
		base: DecryptedDocument?,
		message: Message,
		user: User?,
		delegates: Map<String, AccessLevel>,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedDocument =
		doWithEncryptionMetadata(
			null,
			base,
			user,
			delegates.keyAsLocalDataOwnerReferences(),
			alternateRootDelegateId?.let { EntityReferenceInGroup(it, null) },
			OwningEntityDetails(
				null,
				message.id,
				crypto.entity.resolveSecretIdOption(null, message, EntityWithEncryptionMetadataTypeName.Builtin.Message, secretId)
			)
		)

	override suspend fun withEncryptionMetadataAndDelegatesLinkedToMessage(
		base: DecryptedDocument?,
		message: Message,
		delegates: Map<String, DocumentDelegateOptions>,
		user: User?,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedDocument =
		doWithEncryptionMetadataAndDelegates(
			null,
			base,
			user,
			delegates.keyAsLocalDataOwnerReferences(),
			alternateRootDelegateId?.let { EntityReferenceInGroup(it, null) },
			OwningEntityDetails(
				null,
				message.id,
				crypto.entity.resolveSecretIdOption(null, message, EntityWithEncryptionMetadataTypeName.Builtin.Message, secretId)
			)
		)

	override suspend fun withEncryptionMetadataUnlinked(
		base: DecryptedDocument?,
		user: User?,
		delegates: Map<String, AccessLevel>,
		alternateRootDelegateId: String?
	): DecryptedDocument =
		doWithEncryptionMetadata(null, base, user, delegates.keyAsLocalDataOwnerReferences(), alternateRootDelegateId?.let { EntityReferenceInGroup(it, null) }, null)

	override suspend fun withEncryptionMetadataAndDelegatesUnlinked(
		base: DecryptedDocument?,
		delegates: Map<String, DocumentDelegateOptions>,
		user: User?,
		alternateRootDelegateId: String?
	): DecryptedDocument =
		doWithEncryptionMetadataAndDelegates(null, base, user, delegates.keyAsLocalDataOwnerReferences(), alternateRootDelegateId?.let { EntityReferenceInGroup(it, null) }, null)

	private suspend fun doWithEncryptionMetadata(
		entityGroupId: String?,
		base: DecryptedDocument?,
		user: User?,
		delegates: Map<EntityReferenceInGroup, AccessLevel>,
		alternateRootDataOwnerReference: EntityReferenceInGroup?,
		owningEntityDetails: OwningEntityDetails?,
	) =
		doWithEncryptionMetadataAndDelegates(
			entityGroupId = entityGroupId,
			base = base,
			user = user,
			delegates = delegates.mapValues { it.value.toDefaultDelegateOptions() },
			alternateRootDataOwnerReference = alternateRootDataOwnerReference,
			owningEntityDetails = owningEntityDetails,
		)

	private suspend fun doWithEncryptionMetadataAndDelegates(
		entityGroupId: String?,
		base: DecryptedDocument?,
		user: User?,
		delegates: Map<EntityReferenceInGroup, DelegateOptions>,
		alternateRootDataOwnerReference: EntityReferenceInGroup?,
		owningEntityDetails: OwningEntityDetails?,
	) =
		crypto.entity.entityWithInitializedEncryptedMetadata(
			entityGroupId = entityGroupId,
			entity = (base ?: DecryptedDocument(crypto.primitives.strongRandom.randomUUID())).copy(
				created = base?.created ?: currentEpochMs(),
				modified = base?.modified ?: currentEpochMs(),
				responsible = base?.responsible ?: user?.takeIf { config.autofillAuthor }?.dataOwnerId,
				author = base?.author ?: user?.id?.takeIf { config.autofillAuthor },
			),
			entityType = EntityWithEncryptionMetadataTypeName.Builtin.Document,
			owningEntityDetails = owningEntityDetails,
			initializeEncryptionKey = true,
			// The user's auto-delegations are in the user's group: a reference with a null group designates the group of the sdk,
			// also when the document is created in another group.
			autoDelegations = delegates + user?.autoDelegationsFor(DelegationTag.MedicalInformation).orEmpty().keyAsLocalDataOwnerReferences(),
			alternateRootDataOwnerReference = alternateRootDataOwnerReference,
		).updatedEntity


	override suspend fun getAndTryDecryptMainAttachment(
		document: Document,
		decryptedAttachmentValidator: (suspend (document: ByteArray) -> Boolean)?
	): ByteArray? = getRawMainAttachment(document.id).let {
			crypto.entity.tryDecryptAttachmentOf(null, document, EntityWithEncryptionMetadataTypeName.Builtin.Document, it, decryptedAttachmentValidator)
		}

	override suspend fun getAndDecryptMainAttachment(
		document: Document,
		decryptedAttachmentValidator: (suspend (document: ByteArray) -> Boolean)?
	) =
		rawApi.getMainAttachment(documentId = document.id).successBody().let {
			crypto.entity.decryptAttachmentOf(
				entityGroupId = null,
				entity = document,
				entityType = EntityWithEncryptionMetadataTypeName.Builtin.Document,
				content = it,
				validator = decryptedAttachmentValidator
			)
		}

	override suspend fun encryptAndSetMainAttachment(document: Document, utis: List<String>?, attachment: ByteArray): EncryptedDocument {
		val aesKey = crypto.entity.tryDecryptAndImportAnyEncryptionKey(null, listOf(document), EntityWithEncryptionMetadataTypeName.Builtin.Document)[document.id]?.key
			?: throw UnavailableEncryptionKeyException("Cannot extract encryption key from document")
		val payload = crypto.primitives.aes.encrypt(attachment, aesKey)
		return rawApi.setDocumentAttachment(
			documentId = document.id,
			rev = document.rev ?: throw IllegalArgumentException("Document must have a revision set before setting the attachment"),
			utis = utis,
			payload = payload,
			lengthHeader = attachment.size.toLong(),
			encrypted = true,
		).successBody()
	}

	override suspend fun getAndDecryptSecondaryAttachment(
		document: Document,
		key: String,
		decryptedAttachmentValidator: (suspend (document: ByteArray) -> Boolean)?
	) =
		rawApi.getSecondaryAttachment(documentId = document.id, key = key).successBody().let {
			crypto.entity.decryptAttachmentOf(
				entityGroupId = null,
				entity = document,
				entityType = EntityWithEncryptionMetadataTypeName.Builtin.Document,
				content = it,
				validator = decryptedAttachmentValidator
			)
		}

	override suspend fun encryptAndSetSecondaryAttachment(
		document: Document,
		key: String,
		utis: List<String>?,
		attachment: ByteArray,
	): EncryptedDocument {
		val aesKey = crypto.entity.tryDecryptAndImportAnyEncryptionKey(null, listOf(document), EntityWithEncryptionMetadataTypeName.Builtin.Document)[document.id]?.key
			?: throw UnavailableEncryptionKeyException("Cannot extract encryption key from document")
		val payload = crypto.primitives.aes.encrypt(attachment, aesKey)
		return rawApi.setSecondaryAttachment(
			documentId = document.id,
			key = key,
			rev = document.rev ?: throw IllegalArgumentException("Document must have a revision set before setting the attachment"),
			utis = utis,
			payload = payload,
			lengthHeader = attachment.size.toLong(),
			encrypted = true,
		).successBody()
	}

	override suspend fun getEncryptionKeysOf(document: Document): Set<HexString> = doGetEncryptionKeysOf(groupId = null, document = document)

	private suspend fun doGetEncryptionKeysOf(groupId: String?, document: Document): Set<HexString> =
		crypto.entity.encryptionKeysOf(groupId, document, EntityWithEncryptionMetadataTypeName.Builtin.Document, null)

	override suspend fun getSecretIdsOf(document: Document): Map<String, Set<EntityReferenceInGroup>> =
		doGetSecretIdsOf(null, document)

	private suspend fun doGetSecretIdsOf(groupId: String?, document: Document): Map<String, Set<EntityReferenceInGroup>> =
		ensureNonNull(
			crypto.entity.secretIdsWithDataOwnersInfo(groupId, listOf(document), EntityWithEncryptionMetadataTypeName.Builtin.Document).values.singleOrNull()
		) {
			"Method secretIdsWithDataOwnersInfo should have returned single item for single document"
		}

	override suspend fun hasWriteAccess(document: Document): Boolean = doHasWriteAccess(groupId = null, document = document)

	private suspend fun doHasWriteAccess(groupId: String?, document: Document): Boolean =
		crypto.entity.hasWriteAccess(groupId, document, EntityWithEncryptionMetadataTypeName.Builtin.Document)

	override suspend fun decryptOwningEntityIdsOf(document: Document): Set<EntityReferenceInGroup> =
		doDecryptOwningEntityIdsOf(groupId = null, document = document)

	private suspend fun doDecryptOwningEntityIdsOf(groupId: String?, document: Document): Set<EntityReferenceInGroup> =
		crypto.entity.owningEntityIdsOf(
			entityGroupId = groupId,
			entity = document,
			entityType = EntityWithEncryptionMetadataTypeName.Builtin.Document,
			dataOwnerId = null
		).mapTo(mutableSetOf()) {
			crypto.entity.parseReference(groupId, it)
		}

	override suspend fun createDelegationDeAnonymizationMetadata(entity: Document, delegates: Set<String>) {
		doCreateDelegationDeAnonymizationMetadata(entityGroupId = null, entity = entity, delegates = delegates.asLocalDataOwnerReferences())
	}

	private suspend fun doCreateDelegationDeAnonymizationMetadata(
		entityGroupId: String?,
		entity: Document,
		delegates: Set<EntityReferenceInGroup>
	) {
		crypto.delegationsDeAnonymization.createOrUpdateDeAnonymizationInfo(entityGroupId, entity, EntityWithEncryptionMetadataTypeName.Builtin.Document, delegates)
	}

	override suspend fun decrypt(document: EncryptedDocument): DecryptedDocument =
		decryptedFlavour.maybeDecrypt(listOf(document)).single()

	override suspend fun tryDecrypt(document: EncryptedDocument): Document =
		tryAndRecoverFlavour.maybeDecrypt(listOf(document)).single()

	override suspend fun tryDecryptAttachment(
		document: Document,
		encryptedAttachment: ByteArray,
		decryptedAttachmentValidator: (suspend (document: ByteArray) -> Boolean)?
	): ByteArray? =
		crypto.entity.tryDecryptAttachmentOf(null, document, EntityWithEncryptionMetadataTypeName.Builtin.Document, encryptedAttachment, decryptedAttachmentValidator)

	override suspend fun matchDocumentsBy(filter: FilterOptions<Document>): List<String> =
		doMatchDocumentsBy(groupId = null, filter = filter)

	override suspend fun matchDocumentsBySorted(filter: SortableFilterOptions<Document>): List<String> =
		doMatchDocumentsBySorted(groupId = null, filter = filter)

	private suspend fun doMatchDocumentsBy(groupId: String?, filter: FilterOptions<Document>): List<String> =
		if (groupId == null) {
			rawApi.matchDocumentsBy(
				filter = mapDocumentFilterOptions(
					filter,
					config,
					groupId
				)
			).successBody()
		} else {
			rawApi.matchDocumentsInGroupBy(
				groupId = groupId,
				filter = mapDocumentFilterOptions(
					filter,
					config,
					groupId
				)
			).successBody()
		}

	private suspend fun doMatchDocumentsBySorted(groupId: String?, filter: FilterOptions<Document>): List<String> =
		doMatchDocumentsBy(groupId, filter)

	override suspend fun matchDocumentsByCustomFilter(filter: CustomFilterOption): PaginatedListIterator<String> =
		rawApi.doMatchDocumentsByCustomFilter(
			groupId = null,
			filter = filter,
			config = config,
		)
}

@InternalIcureApi
internal fun initDocumentBasicApi(
	rawApi: RawDocumentApi,
	config: BasicApiConfiguration
): DocumentBasicApi = DocumentBasicApiImpl(
	rawApi,
	config,
	encryptedApiFlavour(config)
)

@InternalIcureApi
private class DocumentBasicApiImpl(
	private val rawApi: RawDocumentApi,
	private val config: BasicApiConfiguration,
	private val encryptedFlavour: FlavouredApi<EncryptedDocument, EncryptedDocument>
) : DocumentBasicApi,
	DocumentBasicFlavouredApi<EncryptedDocument> by DocumentBasicFlavouredApiImpl(rawApi, config, encryptedFlavour),
	DocumentBasicFlavourlessApi by DocumentBasicFlavourlessApiImpl(rawApi, config) {

	override val inGroup: DocumentBasicInGroupApi = object : DocumentBasicInGroupApi,
		DocumentBasicFlavourlessInGroupApi by DocumentBasicFlavourlessInGroupApiImpl(rawApi, config),
		DocumentBasicFlavouredInGroupApi<EncryptedDocument> by DocumentBasicFlavouredInGroupApiImpl(rawApi, config, encryptedFlavour) {

		override suspend fun matchDocumentsBy(
			groupId: String,
			filter: BaseFilterOptions<Document>
		): List<String> = doMatchDocumentsBy(groupId, filter)

		override suspend fun matchDocumentsBySorted(
			groupId: String,
			filter: BaseSortableFilterOptions<Document>
		): List<String> =
			matchDocumentsBy(groupId, filter)

		override suspend fun filterDocumentsBy(
			groupId: String,
			filter: BaseFilterOptions<Document>
		): PaginatedListIterator<GroupScoped<EncryptedDocument>> =
			IdsPageIterator(
				doMatchDocumentsBy(groupId = groupId, filter),
			) { getDocuments(groupId, it) }

		override suspend fun filterDocumentsBySorted(
			groupId: String,
			filter: BaseSortableFilterOptions<Document>
		): PaginatedListIterator<GroupScoped<EncryptedDocument>> =
			filterDocumentsBy(groupId, filter)

		override suspend fun matchDocumentsByCustomFilter(groupId: String, filter: BasicCustomFilterOption): PaginatedListIterator<String> =
			rawApi.doMatchDocumentsByCustomFilter(
				groupId = groupId,
				filter = filter,
				config = config,
			)
	}

	override suspend fun matchDocumentsBy(filter: BaseFilterOptions<Document>): List<String> =
		doMatchDocumentsBy(groupId = null, filter = filter)

	override suspend fun matchDocumentsBySorted(filter: BaseSortableFilterOptions<Document>): List<String> =
		matchDocumentsBy(filter)

	override suspend fun filterDocumentsBy(filter: BaseFilterOptions<Document>): PaginatedListIterator<EncryptedDocument> =
		IdsPageIterator(
			doMatchDocumentsBy(groupId = null, filter),
		) { getDocuments(it) }

	override suspend fun filterDocumentsBySorted(filter: BaseSortableFilterOptions<Document>): PaginatedListIterator<EncryptedDocument> =
		filterDocumentsBy(filter = filter)

	private suspend fun doMatchDocumentsBy(groupId: String?, filter: BaseFilterOptions<Document>): List<String> =
		if (groupId == null) {
			rawApi.matchDocumentsBy(
				filter = mapDocumentFilterOptions(
					filter,
					config,
					groupId
				)
			).successBody()
		} else {
			rawApi.matchDocumentsInGroupBy(
				groupId = groupId,
				filter = mapDocumentFilterOptions(
					filter,
					config,
					groupId
				)
			).successBody()
		}


	override suspend fun matchDocumentsByCustomFilter(filter: BasicCustomFilterOption): PaginatedListIterator<String> =
		rawApi.doMatchDocumentsByCustomFilter(
			groupId = null,
			filter = filter,
			config = config,
		)
}
