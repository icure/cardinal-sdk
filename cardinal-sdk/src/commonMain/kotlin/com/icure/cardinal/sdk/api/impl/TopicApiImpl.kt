package com.icure.cardinal.sdk.api.impl

import com.icure.cardinal.sdk.api.TopicApi
import com.icure.cardinal.sdk.api.TopicBasicApi
import com.icure.cardinal.sdk.api.TopicBasicFlavouredApi
import com.icure.cardinal.sdk.api.TopicBasicFlavouredInGroupApi
import com.icure.cardinal.sdk.api.TopicBasicFlavourlessApi
import com.icure.cardinal.sdk.api.TopicBasicFlavourlessInGroupApi
import com.icure.cardinal.sdk.api.TopicBasicInGroupApi
import com.icure.cardinal.sdk.api.TopicFlavouredApi
import com.icure.cardinal.sdk.api.TopicFlavouredInGroupApi
import com.icure.cardinal.sdk.api.TopicInGroupApi
import com.icure.cardinal.sdk.api.raw.RawTopicApi
import com.icure.cardinal.sdk.api.raw.successBodyOrNull404
import com.icure.cardinal.sdk.api.raw.successBodyOrThrowRevisionConflict
import com.icure.cardinal.sdk.crypto.entities.DelegateOptions
import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.cardinal.sdk.crypto.entities.EntityAccessInformation
import com.icure.cardinal.sdk.crypto.entities.OwningEntityDetails
import com.icure.cardinal.sdk.crypto.entities.SecretIdUseOption
import com.icure.cardinal.sdk.crypto.entities.TopicDelegateOptions
import com.icure.cardinal.sdk.crypto.entities.TopicShareOptions
import com.icure.cardinal.sdk.exceptions.NotFoundException
import com.icure.cardinal.sdk.filters.BaseFilterOptions
import com.icure.cardinal.sdk.filters.BaseSortableFilterOptions
import com.icure.cardinal.sdk.filters.BasicCustomFilterOption
import com.icure.cardinal.sdk.filters.CustomFilterOption
import com.icure.cardinal.sdk.filters.FilterOptions
import com.icure.cardinal.sdk.filters.SortableFilterOptions
import com.icure.cardinal.sdk.filters.mapCustomFilterOptions
import com.icure.cardinal.sdk.filters.mapTopicFilterOptions
import com.icure.cardinal.sdk.model.DecryptedTopic
import com.icure.cardinal.sdk.model.EncryptedTopic
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.model.GroupScoped
import com.icure.cardinal.sdk.model.PaginatedList
import com.icure.cardinal.sdk.model.Topic
import com.icure.cardinal.sdk.model.ListOfIds
import com.icure.cardinal.sdk.model.ListOfIdsAndRev
import com.icure.cardinal.sdk.model.Patient
import com.icure.cardinal.sdk.model.StoredDocumentIdentifier
import com.icure.cardinal.sdk.model.TopicRole
import com.icure.cardinal.sdk.model.User
import com.icure.cardinal.sdk.model.dao.IdWithValue
import com.icure.cardinal.sdk.model.embed.AccessLevel
import com.icure.cardinal.sdk.model.embed.DelegationTag
import com.icure.cardinal.sdk.model.extensions.autoDelegationsFor
import com.icure.cardinal.sdk.model.extensions.dataOwnerId
import com.icure.cardinal.sdk.model.extensions.toDefaultDelegateOptions
import com.icure.cardinal.sdk.model.filter.CustomFilter
import com.icure.cardinal.sdk.model.requests.topic.AddParticipant
import com.icure.cardinal.sdk.model.requests.topic.RemoveParticipant
import com.icure.cardinal.sdk.model.specializations.HexString
import com.icure.cardinal.sdk.model.toStoredDocumentIdentifier
import com.icure.cardinal.sdk.options.ApiConfiguration
import com.icure.cardinal.sdk.options.BasicApiConfiguration
import com.icure.cardinal.sdk.serialization.SubscriptionSerializer
import com.icure.cardinal.sdk.serialization.TopicAbstractFilterSerializer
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
): FlavouredApi<EncryptedTopic, EncryptedTopic> = FlavouredApi.encrypted(
	config = config,
)

@InternalIcureApi
private fun decryptedApiFlavour(
	config: ApiConfiguration
): FlavouredApi<EncryptedTopic, DecryptedTopic> = FlavouredApi.decrypted(
	config = config,
	type = EntityWithEncryptionMetadataTypeName.Builtin.Topic,
	encryptors = config.encryptors.topic,
	getRootModelVersion = EncryptedTopic::customisedModelVersion,
)

@InternalIcureApi
private fun tryAndRecoverApiFlavour(
	config: ApiConfiguration
): FlavouredApi<EncryptedTopic, Topic> = FlavouredApi.tryAndRecover(
	config = config,
	type = EntityWithEncryptionMetadataTypeName.Builtin.Topic,
	encryptors = config.encryptors.topic,
	getRootModelVersion = EncryptedTopic::customisedModelVersion,
)

@OptIn(InternalIcureApi::class)
private suspend fun RawTopicApi.doMatchTopicsBy(
	config: BasicApiConfiguration,
	groupId: String?,
	filter: FilterOptions<Topic>
): List<String> =
	if (groupId == null) {
		matchTopicsBy(
			filter = mapTopicFilterOptions(
				filter,
				config,
				requestGroup = null
			)
		)
	} else {
		matchTopicsBy(
			groupId = groupId,
			filter = mapTopicFilterOptions(
				filter,
				config,
				requestGroup = groupId
			)
		)
	}.successBody()

@OptIn(InternalIcureApi::class)
private suspend fun RawTopicApi.doMatchTopicsBySorted(
	config: BasicApiConfiguration,
	groupId: String?,
	filter: SortableFilterOptions<Topic>
): List<String> = doMatchTopicsBy(config = config, groupId = groupId, filter = filter)

@OptIn(InternalIcureApi::class)
private suspend fun RawTopicApi.doMatchTopicsByCustomFilter(
	groupId: String?,
	filter: CustomFilterOption,
	config: BasicApiConfiguration,
): PaginatedListIterator<String> {
	val (mappedFilter, manifest) = mapCustomFilterOptions(
		filterOption = filter,
		viewManifests = requireNotNull(config.customViewsOptions?.topicManifest) {
			"SDK was not configured for custom views"
		},
		config = config,
		requestGroup = groupId,
		encryptedEntityType = EntityWithEncryptionMetadataTypeName.Builtin.Topic,
	)
	val filterLambda: suspend (filter: CustomFilter) -> PaginatedList<IdWithValue> = if (groupId == null) {
		{
			matchTopicsByCustomFilter(it).successBody()
		}
	} else {
		{
			matchTopicsByCustomFilterInGroup(groupId = groupId, it).successBody()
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
private abstract class AbstractTopicBasicFlavouredApi<E : Topic>(
	protected val rawApi: RawTopicApi,
	protected open val config: BasicApiConfiguration,
	protected val flavour: FlavouredApi<EncryptedTopic, E>
) : FlavouredApi<EncryptedTopic, E> by flavour {

	protected suspend fun doCreateTopic(groupId: String?, entity: E): E {
		requireIsValidForCreation(entity)
		val encrypted = validateAndMaybeEncrypt(groupId, entity)
		return if (groupId == null) {
			rawApi.createTopic(ft = encrypted)
		} else {
			rawApi.createTopicInGroup(groupId = groupId, topicDto = encrypted)
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doCreateTopics(groupId: String?, entities: List<E>): List<E> = skipRequestOnEmptyList(entities) { topics ->
		val encrypted = validateAndMaybeEncrypt(groupId, topics)
		return if (groupId == null) {
			rawApi.createTopics(topicDtos = encrypted)
		} else {
			rawApi.createTopicsInGroup(groupId = groupId, topicDtos = encrypted)
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doUndeleteTopic(groupId: String?, entityId: String, rev: String): E =
		if (groupId == null) {
			rawApi.undeleteTopic(topicId = entityId, rev = rev)
		} else {
			rawApi.undeleteTopicInGroup(groupId = groupId, topicId = entityId, rev = rev)
		}.successBodyOrThrowRevisionConflict().let { maybeDecrypt(groupId, it) }

	protected suspend fun doUndeleteTopics(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<E> = skipRequestOnEmptyList(entityIds) { ids ->
		if (groupId == null) {
			rawApi.undeleteTopics(topicIds = ListOfIdsAndRev(ids))
		} else {
			rawApi.undeleteTopicsInGroup(groupId = groupId, topicIds = ListOfIdsAndRev(ids))
		}.successBody().let { maybeDecrypt(groupId, it) }
	}

	protected suspend fun doModifyTopic(groupId: String?, entity: E): E {
		requireIsValidForModification(entity)
		val encrypted = validateAndMaybeEncrypt(groupId, entity)
		return if (groupId == null) {
			rawApi.modifyTopic(topicDto = encrypted)
		} else {
			rawApi.modifyTopicInGroup(groupId = groupId, topicDto = encrypted)
		}.successBodyOrThrowRevisionConflict().let { maybeDecrypt(groupId, it) }
	}

	protected suspend fun doModifyTopics(groupId: String?, entities: List<E>): List<E> = skipRequestOnEmptyList(entities) { topics ->
		val encrypted = validateAndMaybeEncrypt(groupId, topics)
		return if (groupId == null) {
			rawApi.modifyTopics(topicDtos = encrypted)
		} else {
			rawApi.modifyTopicsInGroup(groupId = groupId, topicDtos = encrypted)
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doGetTopic(groupId: String?, entityId: String): E? =
		if (groupId == null) {
			rawApi.getTopic(topicId = entityId)
		} else {
			rawApi.getTopicInGroup(groupId = groupId, topicId = entityId)
		}.successBodyOrNull404()?.let { maybeDecrypt(groupId, it) }

	suspend fun doGetTopics(groupId: String?, entityIds: List<String>): List<E> = skipRequestOnEmptyList(entityIds) { ids ->
		if (groupId == null) {
			rawApi.getTopics(topicIds = ListOfIds(ids))
		} else {
			rawApi.getTopicsInGroup(groupId = groupId, topicIds = ListOfIds(ids))
		}.successBody().let { maybeDecrypt(groupId, it) }
	}

}

@InternalIcureApi
private class TopicBasicFlavouredApiImpl<E : Topic>(
	rawApi: RawTopicApi,
	config: BasicApiConfiguration,
	flavour: FlavouredApi<EncryptedTopic, E>
) : TopicBasicFlavouredApi<E>, AbstractTopicBasicFlavouredApi<E>(rawApi, config, flavour) {

	override suspend fun createTopic(entity: E): E = doCreateTopic(groupId = null, entity = entity)

	override suspend fun createTopics(entities: List<E>): List<E> {
		requireIsValidForCreation(entities)
		return doCreateTopics(groupId = null, entities = entities)
	}

	override suspend fun undeleteTopicById(id: String, rev: String): E = doUndeleteTopic(groupId = null, entityId = id, rev = rev)

	override suspend fun undeleteTopicsByIds(entityIds: List<StoredDocumentIdentifier>): List<E> =
		doUndeleteTopics(groupId = null, entityIds = entityIds)

	override suspend fun modifyTopic(entity: E): E = doModifyTopic(groupId = null, entity = entity)

	override suspend fun modifyTopics(entities: List<E>): List<E> {
		requireIsValidForModification(entities)
		return doModifyTopics(groupId = null, entities = entities)
	}

	override suspend fun getTopic(entityId: String): E? = doGetTopic(groupId = null, entityId = entityId)

	override suspend fun getTopics(entityIds: List<String>): List<E> = doGetTopics(groupId = null, entityIds = entityIds)

	override suspend fun addParticipant(entityId: String, dataOwnerId: String, topicRole: TopicRole): E =
		rawApi.addParticipant(topicId = entityId, request = AddParticipant(dataOwnerId, topicRole))
			.successBody().let { maybeDecrypt(entitiesGroupId = null, entity = it) }

	override suspend fun removeParticipant(entityId: String, dataOwnerId: String): E =
		rawApi.removeParticipant(topicId = entityId, request = RemoveParticipant(dataOwnerId))
			.successBody().let { maybeDecrypt(entitiesGroupId = null, entity = it) }
}

@InternalIcureApi
private class TopicBasicFlavouredInGroupApiImpl<E : Topic>(
	rawApi: RawTopicApi,
	config: BasicApiConfiguration,
	flavour: FlavouredApi<EncryptedTopic, E>
) : TopicBasicFlavouredInGroupApi<E>, AbstractTopicBasicFlavouredApi<E>(rawApi, config, flavour) {

	override suspend fun createTopic(entity: GroupScoped<E>): GroupScoped<E> = groupScopedWith(entity) { groupId, it ->
		doCreateTopic(groupId = groupId, entity = it)
	}

	override suspend fun createTopics(entities: List<GroupScoped<E>>): List<GroupScoped<E>> {
		requireIsValidForCreationInGroup(entities)
		return entities.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doCreateTopics(groupId = groupId, entities = chunk)
		}
	}

	override suspend fun undeleteTopicById(entityId: GroupScoped<StoredDocumentIdentifier>): GroupScoped<E> =
		groupScopedWith(entityId) { groupId, it ->
			doUndeleteTopic(groupId = groupId, entityId = it.id, rev = it.rev)
		}

	override suspend fun undeleteTopicsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<E>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doUndeleteTopics(groupId = groupId, entityIds = chunk)
		}

	override suspend fun modifyTopic(entity: GroupScoped<E>): GroupScoped<E> = groupScopedWith(entity) { groupId, it ->
		doModifyTopic(groupId = groupId, entity = it)
	}

	override suspend fun modifyTopics(entities: List<GroupScoped<E>>): List<GroupScoped<E>> {
		requireIsValidForModificationInGroup(entities)
		return entities.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doModifyTopics(groupId = groupId, entities = chunk)
		}
	}

	override suspend fun getTopic(groupId: String, entityId: String): GroupScoped<E>? = groupScopedIn(groupId) {
		doGetTopic(groupId = groupId, entityId = entityId)
	}

	override suspend fun getTopics(groupId: String, entityIds: List<String>): List<GroupScoped<E>> =
		doGetTopics(groupId = groupId, entityIds = entityIds).map { GroupScoped(it, groupId) }
}

@InternalIcureApi
private abstract class AbstractTopicFlavouredApi<E : Topic>(
	rawApi: RawTopicApi,
	override val config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedTopic, E>
) : AbstractTopicBasicFlavouredApi<E>(rawApi, config, flavour) {

	protected suspend fun doShareWithMany(
		entityGroupId: String?,
		topic: E,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "shareOptions") Map<EntityReferenceInGroup, TopicShareOptions>
	): E  = config.crypto.entity.simpleShareOrUpdateEncryptedEntityMetadata(
		entityGroupId = entityGroupId,
		entity = topic,
		entityType = EntityWithEncryptionMetadataTypeName.Builtin.Topic,
		delegates,
		autoRetry = true,
		getUpdatedEntity = { doGetTopic(entityGroupId, it) ?: throw NotFoundException("Topic $it not found") },
		doRequestBulkShareOrUpdate = {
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
private class TopicFlavouredApiImpl<E : Topic>(
	rawApi: RawTopicApi,
	config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedTopic, E>
) : AbstractTopicFlavouredApi<E>(rawApi, config, flavour),
	TopicBasicFlavouredApi<E> by TopicBasicFlavouredApiImpl(rawApi, config, flavour),
	TopicFlavouredApi<E> {

	override suspend fun shareWith(
		delegateId: String,
		topic: E,
		options: TopicShareOptions?,
	): E =
		shareWithMany(topic, mapOf(delegateId to (options ?: TopicShareOptions())))

	override suspend fun shareWithMany(topic: E, delegates: Map<String, TopicShareOptions>): E =
		doShareWithMany(
			null,
			topic,
			delegates.keyAsLocalDataOwnerReferences(),
		)

	override suspend fun filterTopicsBy(filter: FilterOptions<Topic>): PaginatedListIterator<E> =
		IdsPageIterator(
			rawApi.doMatchTopicsBy(config = config, groupId = null, filter = filter),
			this::getTopics
		)

	override suspend fun filterTopicsBySorted(filter: SortableFilterOptions<Topic>): PaginatedListIterator<E> =
		filterTopicsBy(filter)
}

@InternalIcureApi
private class TopicFlavouredInGroupApiImpl<E : Topic>(
	rawApi: RawTopicApi,
	config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedTopic, E>
) : AbstractTopicFlavouredApi<E>(rawApi, config, flavour),
	TopicBasicFlavouredInGroupApi<E> by TopicBasicFlavouredInGroupApiImpl(rawApi, config, flavour),
	TopicFlavouredInGroupApi<E> {

	override suspend fun shareWith(
		delegate: EntityReferenceInGroup,
		topic: GroupScoped<E>,
		options: TopicShareOptions?
	): GroupScoped<E> = shareWithMany(topic, mapOf(delegate to (options ?: TopicShareOptions())))

	override suspend fun shareWithMany(
		topic: GroupScoped<E>,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "shareOptions") Map<EntityReferenceInGroup, TopicShareOptions>
	): GroupScoped<E> = groupScopedWith(topic) { groupId, entity ->
		doShareWithMany(groupId, entity, delegates)
	}

	override suspend fun filterTopicsBy(groupId: String, filter: FilterOptions<Topic>): PaginatedListIterator<GroupScoped<E>> =
		IdsPageIterator(
			rawApi.doMatchTopicsBy(config = config, groupId = groupId, filter = filter),
		) { ids ->
			doGetTopics(groupId, ids).map { topic ->
				GroupScoped(topic, groupId)
			}
		}

	override suspend fun filterTopicsBySorted(groupId: String, filter: SortableFilterOptions<Topic>): PaginatedListIterator<GroupScoped<E>> =
		filterTopicsBy(groupId, filter)
}

@InternalIcureApi
private abstract class AbstractTopicBasicFlavourless(
	protected val rawApi: RawTopicApi,
	protected val config: BasicApiConfiguration
) {

	protected suspend fun doDeleteTopic(groupId: String?, entityId: String, rev: String): StoredDocumentIdentifier =
		if (groupId == null) {
			rawApi.deleteTopic(topicId = entityId, rev = rev)
		} else {
			rawApi.deleteTopicInGroup(groupId = groupId, topicId = entityId, rev = rev)
		}.successBodyOrThrowRevisionConflict().toStoredDocumentIdentifier()

	protected suspend fun doDeleteTopics(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		skipRequestOnEmptyList(entityIds) { ids ->
			if (groupId == null) {
				rawApi.deleteTopicsWithRev(topicIds = ListOfIdsAndRev(ids))
			} else {
				rawApi.deleteTopicsInGroup(groupId = groupId, topicIds = ListOfIdsAndRev(ids))
			}.successBody().toStoredDocumentIdentifier()
		}

	protected suspend fun doPurgeTopic(groupId: String?, entityId: String, rev: String) {
		if (groupId == null) {
			rawApi.purgeTopic(topicId = entityId, rev = rev)
		} else {
			rawApi.purgeTopicInGroup(groupId = groupId, topicId = entityId, rev = rev)
		}.successBodyOrThrowRevisionConflict()
	}

	protected suspend fun doPurgeTopics(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		skipRequestOnEmptyList(entityIds) { ids ->
			if (groupId == null) {
				rawApi.purgeTopics(topicIds = ListOfIdsAndRev(ids))
			} else {
				rawApi.purgeTopicsInGroup(groupId = groupId, topicIds = ListOfIdsAndRev(ids))
			}.successBody().toStoredDocumentIdentifier()
		}

	protected suspend fun doGetDataOwnersWithAccessTo(groupId: String?, topic: Topic): EntityAccessInformation =
		config.crypto.entityAccessInformationProvider.getDataOwnersWithAccessTo(
			groupId,
			topic,
			EntityWithEncryptionMetadataTypeName.Builtin.Topic,
		)
}

@InternalIcureApi
private class TopicBasicFlavourlessApiImpl(
	rawApi: RawTopicApi,
	config: BasicApiConfiguration
) : AbstractTopicBasicFlavourless(rawApi, config), TopicBasicFlavourlessApi {

	override suspend fun deleteTopicById(entityId: String, rev: String): StoredDocumentIdentifier =
		doDeleteTopic(groupId = null, entityId, rev)

	override suspend fun deleteTopicsByIds(entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		doDeleteTopics(groupId = null, entityIds)

	override suspend fun purgeTopicById(id: String, rev: String) {
		doPurgeTopic(groupId = null, entityId = id, rev = rev)
	}

	override suspend fun purgeTopicsByIds(entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		doPurgeTopics(groupId = null, entityIds = entityIds)

	override suspend fun getDataOwnersWithAccessTo(topic: Topic): EntityAccessInformation =
		doGetDataOwnersWithAccessTo(groupId = null, topic = topic)
}

@InternalIcureApi
private class TopicBasicFlavourlessInGroupApiImpl(
	rawApi: RawTopicApi,
	config: BasicApiConfiguration
) : AbstractTopicBasicFlavourless(rawApi, config), TopicBasicFlavourlessInGroupApi {
	override suspend fun deleteTopicById(entityId: GroupScoped<StoredDocumentIdentifier>): GroupScoped<StoredDocumentIdentifier> =
		groupScopedWith(entityId) { groupId, it ->
			doDeleteTopic(groupId, it.id, it.rev)
		}

	override suspend fun deleteTopicsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<StoredDocumentIdentifier>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, entities ->
			doDeleteTopics(groupId, entities)
		}

	override suspend fun purgeTopicById(entityId: GroupScoped<StoredDocumentIdentifier>) {
		doPurgeTopic(groupId = entityId.groupId, entityId = entityId.entity.id, rev = entityId.entity.rev)
	}

	override suspend fun purgeTopicsByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<StoredDocumentIdentifier>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, batch ->
			doPurgeTopics(groupId, batch)
		}

	override suspend fun getDataOwnersWithAccessTo(topic: GroupScoped<Topic>): EntityAccessInformation =
		doGetDataOwnersWithAccessTo(groupId = topic.groupId, topic = topic.entity)
}

@InternalIcureApi
internal fun initTopicApi(
	rawApi: RawTopicApi,
	config: ApiConfiguration
): TopicApi {
	val decryptedFlavour = decryptedApiFlavour(config)
	val encryptedFlavour = encryptedApiFlavour(config)
	val tryAndRecoverFlavour = tryAndRecoverApiFlavour(config)
	return TopicApiImpl(
		rawApi,
		config,
		encryptedFlavour,
		decryptedFlavour,
		tryAndRecoverFlavour
	)
}

@InternalIcureApi
private class TopicApiImpl(
	private val rawApi: RawTopicApi,
	private val config: ApiConfiguration,
	private val encryptedFlavour: FlavouredApi<EncryptedTopic, EncryptedTopic>,
	private val decryptedFlavour: FlavouredApi<EncryptedTopic, DecryptedTopic>,
	private val tryAndRecoverFlavour: FlavouredApi<EncryptedTopic, Topic>,
) : TopicApi,
	TopicFlavouredApi<DecryptedTopic> by TopicFlavouredApiImpl(rawApi, config, decryptedFlavour),
	TopicBasicFlavourlessApi by TopicBasicFlavourlessApiImpl(rawApi, config) {
	override val encrypted: TopicFlavouredApi<EncryptedTopic> = TopicFlavouredApiImpl(rawApi, config, encryptedFlavour)
	override val tryAndRecover: TopicFlavouredApi<Topic> = TopicFlavouredApiImpl(rawApi, config, tryAndRecoverFlavour)
	override val inGroup: TopicInGroupApi = object : TopicInGroupApi,
		TopicFlavouredInGroupApi<DecryptedTopic> by TopicFlavouredInGroupApiImpl(rawApi, config, decryptedFlavour),
		TopicBasicFlavourlessInGroupApi by TopicBasicFlavourlessInGroupApiImpl(rawApi, config) {

		override val encrypted: TopicFlavouredInGroupApi<EncryptedTopic> = TopicFlavouredInGroupApiImpl(rawApi, config, encryptedFlavour)
		override val tryAndRecover: TopicFlavouredInGroupApi<Topic> = TopicFlavouredInGroupApiImpl(rawApi, config, tryAndRecoverFlavour)

		override suspend fun withEncryptionMetadata(
			groupId: String,
			base: DecryptedTopic?,
			patient: GroupScoped<Patient>?,
			user: User?,
			delegates: Map<String, AccessLevel>,
			secretId: SecretIdUseOption,
			alternateRootDelegateId: String?
		): GroupScoped<DecryptedTopic> =
			GroupScoped(
				doWithEncryptionMetadata(
					groupId = groupId,
					base = base,
					patient = patient?.entity,
					patientGroupId = patient?.groupId,
					user = user,
					delegates = delegates.keyAsLocalDataOwnerReferences(),
					secretId = secretId,
					alternateRootDelegateId = alternateRootDelegateId
				),
				groupId
			)

		override suspend fun withEncryptionMetadataAndDelegates(
			groupId: String,
			base: DecryptedTopic?,
			patient: GroupScoped<Patient>?,
			delegates: @JsMapAsObjectArray(
				keyEntryName = "delegate",
				valueEntryName = "delegateOptions"
			) Map<EntityReferenceInGroup, TopicDelegateOptions>,
			user: User?,
			secretId: SecretIdUseOption,
			alternateRootDelegateId: String?
		): GroupScoped<DecryptedTopic> =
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

		override suspend fun getEncryptionKeysOf(topic: GroupScoped<Topic>): Set<HexString> =
			doGetEncryptionKeysOf(groupId = topic.groupId, entity = topic.entity)

		override suspend fun getSecretIdsOf(topic: GroupScoped<Topic>): Map<String, Set<EntityReferenceInGroup>> =
			doGetSecretIdsOf(topic.groupId, topic.entity)

		override suspend fun hasWriteAccess(topic: GroupScoped<Topic>): Boolean  =
			doHasWriteAccess(groupId = topic.groupId, entity = topic.entity)

		override suspend fun decryptPatientIdOf(topic: GroupScoped<Topic>): Set<EntityReferenceInGroup> =
			doDecryptPatientIdOf(groupId = topic.groupId, topic = topic.entity)

		override suspend fun createDelegationDeAnonymizationMetadata(
			entity: GroupScoped<Topic>,
			delegates: Set<EntityReferenceInGroup>,
		) {
			doCreateDelegationDeAnonymizationMetadata(groupId = entity.groupId, entity = entity.entity, delegates = delegates)
		}

		override suspend fun decrypt(topics: List<GroupScoped<EncryptedTopic>>): List<GroupScoped<DecryptedTopic>> =
			topics.mapExactlyChunkedByGroup { groupId, entities ->
				decryptedFlavour.maybeDecrypt(groupId, entities)
			}

		override suspend fun tryDecrypt(topics: List<GroupScoped<EncryptedTopic>>): List<GroupScoped<Topic>> =
			topics.mapExactlyChunkedByGroup { groupId, entities ->
				tryAndRecoverFlavour.maybeDecrypt(groupId, entities)
			}

		override suspend fun matchTopicsBy(groupId: String, filter: FilterOptions<Topic>): List<String> =
			rawApi.doMatchTopicsBy(config = config, groupId = groupId, filter = filter)

		override suspend fun matchTopicsBySorted(groupId: String, filter: SortableFilterOptions<Topic>): List<String> =
			rawApi.doMatchTopicsBySorted(config = config, groupId = groupId, filter = filter)

		override suspend fun matchTopicsByCustomFilter(groupId: String, filter: CustomFilterOption): PaginatedListIterator<String> =
			rawApi.doMatchTopicsByCustomFilter(
				groupId = groupId,
				filter = filter,
				config = config,
			)
	}

	override suspend fun withEncryptionMetadata(
		base: DecryptedTopic?,
		patient: Patient?,
		user: User?,
		delegates: Map<String, AccessLevel>,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedTopic =
		doWithEncryptionMetadata(
			groupId = null,
			base = base,
			patient = patient,
			patientGroupId = null,
			user = user,
			delegates = delegates.keyAsLocalDataOwnerReferences(),
			secretId = secretId,
			alternateRootDelegateId = alternateRootDelegateId
		)

	override suspend fun withEncryptionMetadataAndDelegates(
		base: DecryptedTopic?,
		patient: Patient?,
		delegates: Map<String, TopicDelegateOptions>,
		user: User?,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedTopic =
		doWithEncryptionMetadataAndDelegates(
			groupId = null,
			base = base,
			patient = patient,
			patientGroupId = null,
			user = user,
			delegates = delegates.keyAsLocalDataOwnerReferences(),
			secretId = secretId,
			alternateRootDelegateId = alternateRootDelegateId
		)

	private suspend fun doWithEncryptionMetadata(
		groupId: String?,
		base: DecryptedTopic?,
		patient: Patient?,
		patientGroupId: String?,
		user: User?,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "accessLevel") Map<EntityReferenceInGroup, AccessLevel>,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedTopic =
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
		base: DecryptedTopic?,
		patient: Patient?,
		patientGroupId: String?,
		user: User?,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "delegateOptions") Map<EntityReferenceInGroup, DelegateOptions>,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedTopic =
		config.crypto.entity.entityWithInitializedEncryptedMetadata(
			groupId,
			(base ?: DecryptedTopic(config.crypto.primitives.strongRandom.randomUUID())).copy(
				created = base?.created ?: currentEpochMs(),
				modified = base?.modified ?: currentEpochMs(),
				responsible = base?.responsible ?: user?.takeIf { config.autofillAuthor }?.dataOwnerId,
				author = base?.author ?: user?.id?.takeIf { config.autofillAuthor },
			),
			EntityWithEncryptionMetadataTypeName.Builtin.Topic,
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
			autoDelegations = delegates +
				user?.autoDelegationsFor(DelegationTag.MedicalInformation).orEmpty().keyAsLocalDataOwnerReferences(),
			alternateRootDataOwnerReference = alternateRootDelegateId?.let { EntityReferenceInGroup(it, groupId) },
		).updatedEntity

	override suspend fun getEncryptionKeysOf(topic: Topic): Set<HexString> =
		doGetEncryptionKeysOf(groupId = null, entity = topic)

	private suspend fun doGetEncryptionKeysOf(groupId: String?, entity: Topic): Set<HexString> =
		config.crypto.entity.encryptionKeysOf(groupId, entity, EntityWithEncryptionMetadataTypeName.Builtin.Topic, null)

	override suspend fun getSecretIdsOf(topic: Topic): Map<String, Set<EntityReferenceInGroup>> =
		doGetSecretIdsOf(null, topic)

	private suspend fun doGetSecretIdsOf(groupId: String?, topic: Topic): Map<String, Set<EntityReferenceInGroup>> =
		ensureNonNull(
			config.crypto.entity.secretIdsWithDataOwnersInfo(groupId, listOf(topic), EntityWithEncryptionMetadataTypeName.Builtin.Topic).values.singleOrNull()
		) {
			"Method secretIdsWithDataOwnersInfo should have returned single item for single topic"
		}

	override suspend fun hasWriteAccess(topic: Topic): Boolean =
		doHasWriteAccess(groupId = null, entity = topic)

	private suspend fun doHasWriteAccess(groupId: String?, entity: Topic): Boolean =
		config.crypto.entity.hasWriteAccess(groupId, entity, EntityWithEncryptionMetadataTypeName.Builtin.Topic)

	override suspend fun decryptPatientIdOf(topic: Topic): Set<EntityReferenceInGroup> =
		doDecryptPatientIdOf(groupId = null, topic = topic)

	private suspend fun doDecryptPatientIdOf(groupId: String?, topic: Topic): Set<EntityReferenceInGroup> =
		config.crypto.entity.owningEntityIdsOf(
			entityGroupId = groupId,
			entity = topic,
			entityType = EntityWithEncryptionMetadataTypeName.Builtin.Topic,
			dataOwnerId = null
		).mapTo(mutableSetOf()) { config.crypto.entity.parseReference(groupId, it) }


	override suspend fun createDelegationDeAnonymizationMetadata(entity: Topic, delegates: Set<String>) {
		doCreateDelegationDeAnonymizationMetadata(groupId = null, entity = entity, delegates = delegates.asLocalDataOwnerReferences())
	}

	private suspend fun doCreateDelegationDeAnonymizationMetadata(groupId: String?, entity: Topic, delegates: Set<EntityReferenceInGroup>) {
		config.crypto.delegationsDeAnonymization.createOrUpdateDeAnonymizationInfo(
			groupId,
			entity,
			EntityWithEncryptionMetadataTypeName.Builtin.Topic,
			delegates
		)
	}

	override suspend fun decrypt(topic: EncryptedTopic): DecryptedTopic =
		decryptedFlavour.maybeDecrypt(null, topic)

	override suspend fun tryDecrypt(topic: EncryptedTopic): Topic =
		tryAndRecoverFlavour.maybeDecrypt(null, topic)

	override suspend fun matchTopicsBy(filter: FilterOptions<Topic>): List<String> =
		rawApi.doMatchTopicsBy(config = config, groupId = null, filter = filter)

	override suspend fun matchTopicsBySorted(filter: SortableFilterOptions<Topic>): List<String> =
		rawApi.doMatchTopicsBySorted(config = config, groupId = null, filter = filter)

	override suspend fun subscribeToEvents(
		events: Set<SubscriptionEventType>,
		filter: FilterOptions<Topic>,
		subscriptionConfig: EntitySubscriptionConfiguration?
	): EntitySubscription<EncryptedTopic> {
		return WebSocketSubscription.initialize(
			client = config.rawApiConfig.httpClient,
			hostname = config.apiUrl,
			path = "/ws/v2/notification/subscribe",
			clientJson = config.rawApiConfig.json,
			entitySerializer = EncryptedTopic.serializer(),
			events = events,
			filter = mapTopicFilterOptions(
				filter,
				config,
				requestGroup = null
			),
			qualifiedName = Topic.KRAKEN_QUALIFIED_NAME,
			subscriptionRequestSerializer = {
				Serialization.json.encodeToString(SubscriptionSerializer(TopicAbstractFilterSerializer), it)
			},
			webSocketAuthProvider = config.requireWebSocketAuthProvider(),
			config = subscriptionConfig
		)
	}

	override suspend fun matchTopicsByCustomFilter(filter: CustomFilterOption): PaginatedListIterator<String> =
		rawApi.doMatchTopicsByCustomFilter(
			groupId = null,
			filter = filter,
			config = config,
		)
}

@InternalIcureApi
internal fun initTopicBasicApi(
	rawApi: RawTopicApi,
	config: BasicApiConfiguration
): TopicBasicApi = TopicBasicApiImpl(
	rawApi,
	config,
	encryptedApiFlavour(config)
)

@InternalIcureApi
private class TopicBasicApiImpl(
	private val rawApi: RawTopicApi,
	private val config: BasicApiConfiguration,
	private val encryptedFlavour: FlavouredApi<EncryptedTopic, EncryptedTopic>,
) : TopicBasicApi,
	TopicBasicFlavouredApi<EncryptedTopic> by TopicBasicFlavouredApiImpl(rawApi, config, encryptedFlavour),
	TopicBasicFlavourlessApi by TopicBasicFlavourlessApiImpl(rawApi, config) {
	override val inGroup: TopicBasicInGroupApi = object : TopicBasicInGroupApi,
		TopicBasicFlavouredInGroupApi<EncryptedTopic> by TopicBasicFlavouredInGroupApiImpl(rawApi, config, encryptedFlavour),
		TopicBasicFlavourlessInGroupApi by TopicBasicFlavourlessInGroupApiImpl(rawApi, config) {

		override suspend fun matchTopicsBy(groupId: String, filter: BaseFilterOptions<Topic>): List<String> =
			rawApi.doMatchTopicsBy(config = config, groupId = groupId, filter = filter)

		override suspend fun matchTopicsBySorted(groupId: String, filter: BaseSortableFilterOptions<Topic>): List<String> =
			rawApi.doMatchTopicsBySorted(config = config, groupId = groupId, filter = filter)

		override suspend fun filterTopicsBy(groupId: String, filter: BaseFilterOptions<Topic>): PaginatedListIterator<GroupScoped<EncryptedTopic>> =
			IdsPageIterator(
				matchTopicsBy(groupId, filter)
			) { ids -> getTopics(groupId, ids) }

		override suspend fun filterTopicsBySorted(groupId: String, filter: BaseSortableFilterOptions<Topic>): PaginatedListIterator<GroupScoped<EncryptedTopic>> =
			filterTopicsBy(groupId, filter)

		override suspend fun matchTopicsByCustomFilter(groupId: String, filter: BasicCustomFilterOption): PaginatedListIterator<String> =
			rawApi.doMatchTopicsByCustomFilter(
				groupId = groupId,
				filter = filter,
				config = config,
			)
	}

	override suspend fun matchTopicsBy(filter: BaseFilterOptions<Topic>): List<String> =
		rawApi.doMatchTopicsBy(config = config, groupId = null, filter = filter)

	override suspend fun matchTopicsBySorted(filter: BaseSortableFilterOptions<Topic>): List<String> =
		rawApi.doMatchTopicsBySorted(config = config, groupId = null, filter = filter)

	override suspend fun filterTopicsBy(filter: BaseFilterOptions<Topic>): PaginatedListIterator<EncryptedTopic> =
		IdsPageIterator(
			matchTopicsBy(filter),
			this::getTopics
		)

	override suspend fun filterTopicsBySorted(filter: BaseSortableFilterOptions<Topic>): PaginatedListIterator<EncryptedTopic> =
		filterTopicsBy(filter)

	override suspend fun subscribeToEvents(
		events: Set<SubscriptionEventType>,
		filter: BaseFilterOptions<Topic>,
		subscriptionConfig: EntitySubscriptionConfiguration?
	): EntitySubscription<EncryptedTopic> {
		return WebSocketSubscription.initialize(
			client = config.rawApiConfig.httpClient,
			hostname = config.apiUrl,
			path = "/ws/v2/notification/subscribe",
			clientJson = config.rawApiConfig.json,
			entitySerializer = EncryptedTopic.serializer(),
			events = events,
			filter = mapTopicFilterOptions(filter, config, null),
			qualifiedName = Topic.KRAKEN_QUALIFIED_NAME,
			subscriptionRequestSerializer = {
				Serialization.json.encodeToString(SubscriptionSerializer(TopicAbstractFilterSerializer), it)
			},
			webSocketAuthProvider = config.requireWebSocketAuthProvider(),
			config = subscriptionConfig
		)
	}

	override suspend fun matchTopicsByCustomFilter(filter: BasicCustomFilterOption): PaginatedListIterator<String> =
		rawApi.doMatchTopicsByCustomFilter(
			groupId = null,
			filter = filter,
			config = config,
		)
}
