package com.icure.cardinal.sdk.api.impl

import com.icure.cardinal.sdk.api.MessageApi
import com.icure.cardinal.sdk.api.MessageBasicApi
import com.icure.cardinal.sdk.api.MessageBasicFlavouredApi
import com.icure.cardinal.sdk.api.MessageBasicFlavouredInGroupApi
import com.icure.cardinal.sdk.api.MessageBasicFlavourlessApi
import com.icure.cardinal.sdk.api.MessageBasicFlavourlessInGroupApi
import com.icure.cardinal.sdk.api.MessageBasicInGroupApi
import com.icure.cardinal.sdk.api.MessageFlavouredApi
import com.icure.cardinal.sdk.api.MessageFlavouredInGroupApi
import com.icure.cardinal.sdk.api.MessageInGroupApi
import com.icure.cardinal.sdk.api.raw.RawMessageApi
import com.icure.cardinal.sdk.api.raw.successBodyOrNull404
import com.icure.cardinal.sdk.api.raw.successBodyOrThrowRevisionConflict
import com.icure.cardinal.sdk.crypto.entities.DelegateOptions
import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.cardinal.sdk.crypto.entities.EntityAccessInformation
import com.icure.cardinal.sdk.crypto.entities.MessageDelegateOptions
import com.icure.cardinal.sdk.crypto.entities.MessageShareOptions
import com.icure.cardinal.sdk.crypto.entities.OwningEntityDetails
import com.icure.cardinal.sdk.crypto.entities.SecretIdUseOption
import com.icure.cardinal.sdk.exceptions.NotFoundException
import com.icure.cardinal.sdk.filters.BaseFilterOptions
import com.icure.cardinal.sdk.filters.BaseSortableFilterOptions
import com.icure.cardinal.sdk.filters.FilterOptions
import com.icure.cardinal.sdk.filters.SortableFilterOptions
import com.icure.cardinal.sdk.filters.mapMessageFilterOptions
import com.icure.cardinal.sdk.model.DecryptedMessage
import com.icure.cardinal.sdk.model.EncryptedMessage
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.model.GroupScoped
import com.icure.cardinal.sdk.model.IdWithRev
import com.icure.cardinal.sdk.model.ListOfIds
import com.icure.cardinal.sdk.model.ListOfIdsAndRev
import com.icure.cardinal.sdk.model.Message
import com.icure.cardinal.sdk.model.MessagesReadStatusUpdate
import com.icure.cardinal.sdk.model.Patient
import com.icure.cardinal.sdk.model.StoredDocumentIdentifier
import com.icure.cardinal.sdk.model.User
import com.icure.cardinal.sdk.model.embed.AccessLevel
import com.icure.cardinal.sdk.model.embed.DelegationTag
import com.icure.cardinal.sdk.model.extensions.autoDelegationsFor
import com.icure.cardinal.sdk.model.extensions.dataOwnerId
import com.icure.cardinal.sdk.model.extensions.toDefaultDelegateOptions
import com.icure.cardinal.sdk.model.notification.BulkRequestWithNotifications
import com.icure.cardinal.sdk.model.notification.BulkShareWithNotifications
import com.icure.cardinal.sdk.model.notification.EntityWithNotifications
import com.icure.cardinal.sdk.model.requests.BulkShareOrUpdateMetadataParams
import com.icure.cardinal.sdk.model.requests.EntityBulkShareResult
import com.icure.cardinal.sdk.model.specializations.HexString
import com.icure.cardinal.sdk.model.toStoredDocumentIdentifier
import com.icure.cardinal.sdk.options.ApiConfiguration
import com.icure.cardinal.sdk.options.BasicApiConfiguration
import com.icure.cardinal.sdk.options.EntitiesEncryptedFieldsManifests
import com.icure.cardinal.sdk.options.JsonPatcher
import com.icure.cardinal.sdk.serialization.MessageAbstractFilterSerializer
import com.icure.cardinal.sdk.serialization.SubscriptionSerializer
import com.icure.cardinal.sdk.subscription.AnonymousDataOwnerNotificationMode
import com.icure.cardinal.sdk.subscription.EntitySubscription
import com.icure.cardinal.sdk.subscription.EntitySubscriptionConfiguration
import com.icure.cardinal.sdk.subscription.SubscriptionEventType
import com.icure.cardinal.sdk.subscription.WebSocketSubscription
import com.icure.cardinal.sdk.utils.Serialization
import com.icure.cardinal.sdk.utils.currentEpochMs
import com.icure.cardinal.sdk.utils.ensureNonNull
import com.icure.cardinal.sdk.utils.generation.JsMapAsObjectArray
import com.icure.cardinal.sdk.utils.pagination.IdsPageIterator
import com.icure.cardinal.sdk.utils.pagination.PaginatedListIterator
import com.icure.utils.InternalIcureApi

@InternalIcureApi
private fun encryptedApiFlavour(
	config: BasicApiConfiguration
): FlavouredApi<EncryptedMessage, EncryptedMessage> = FlavouredApi.encrypted(
	config = config,
	encryptedSerializer = EncryptedMessage.serializer(),
	type = EntityWithEncryptionMetadataTypeName.Message,
	manifest = EntitiesEncryptedFieldsManifests::message
)

@InternalIcureApi
private fun decryptedApiFlavour(
	config: ApiConfiguration
): FlavouredApi<EncryptedMessage, DecryptedMessage> = FlavouredApi.decrypted(
	config = config,
	encryptedSerializer = EncryptedMessage.serializer(),
	decryptedSerializer = DecryptedMessage.serializer(),
	type = EntityWithEncryptionMetadataTypeName.Message,
	manifest = EntitiesEncryptedFieldsManifests::message,
	patchJson = JsonPatcher::patchMessage
)

@InternalIcureApi
private fun tryAndRecoverApiFlavour(
	config: ApiConfiguration
): FlavouredApi<EncryptedMessage, Message> = FlavouredApi.tryAndRecover(
	config = config,
	encryptedSerializer = EncryptedMessage.serializer(),
	decryptedSerializer = DecryptedMessage.serializer(),
	type = EntityWithEncryptionMetadataTypeName.Message,
	manifest = EntitiesEncryptedFieldsManifests::message,
	patchJson = JsonPatcher::patchMessage
)

@OptIn(InternalIcureApi::class)
private suspend fun RawMessageApi.doMatchMessagesBy(
	config: BasicApiConfiguration,
	groupId: String?,
	filter: FilterOptions<Message>
): List<String> =
	if (groupId == null) {
		matchMessagesBy(
			filter = mapMessageFilterOptions(
				filter,
				config,
				requestGroup = null
			)
		)
	} else {
		matchMessagesBy(
			groupId = groupId,
			filter = mapMessageFilterOptions(
				filter,
				config,
				requestGroup = groupId
			)
		)
	}.successBody()

@OptIn(InternalIcureApi::class)
private suspend fun RawMessageApi.doMatchMessagesBySorted(
	config: BasicApiConfiguration,
	groupId: String?,
	filter: SortableFilterOptions<Message>
): List<String> = doMatchMessagesBy(config = config, groupId = groupId, filter = filter)

@InternalIcureApi
private abstract class AbstractMessageBasicFlavouredApi<E : Message>(
	protected val rawApi: RawMessageApi,
	protected open val config: BasicApiConfiguration,
	protected val flavour: FlavouredApi<EncryptedMessage, E>
) : FlavouredApi<EncryptedMessage, E> by flavour {

	protected suspend fun doCreateMessage(groupId: String?, entity: E, notificationMode: AnonymousDataOwnerNotificationMode?): E {
		requireIsValidForCreation(entity)
		val encrypted = validateAndMaybeEncrypt(groupId, entity)
		val notify = config.anonymousDataOwnersToNotify(groupId, encrypted, EntityWithEncryptionMetadataTypeName.Message, notificationMode)
		return if (notify == null) {
			if (groupId == null) {
				rawApi.createMessage(messageDto = encrypted)
			} else {
				rawApi.createMessageInGroup(groupId = groupId, messageDto = encrypted)
			}
		} else {
			val body = EntityWithNotifications(encrypted, notify)
			if (groupId == null) {
				rawApi.createMessageWithNotifications(message = body)
			} else {
				rawApi.createMessageInGroupWithNotifications(groupId = groupId, message = body)
			}
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doCreateMessages(
		groupId: String?,
		entities: List<E>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): List<E> = skipRequestOnEmptyList(entities) { messages ->
		val encrypted = validateAndMaybeEncrypt(groupId, messages)
		val notify = config.anonymousDataOwnersToNotify(groupId, encrypted, EntityWithEncryptionMetadataTypeName.Message, notificationMode)
		return if (notify.isEmpty()) {
			if (groupId == null) {
				rawApi.createMessages(messageDtos = encrypted)
			} else {
				rawApi.createMessagesInGroup(groupId = groupId, messageDtos = encrypted)
			}
		} else {
			val body = encrypted.withNotifications(notify)
			if (groupId == null) {
				rawApi.createMessagesWithNotifications(messages = body)
			} else {
				rawApi.createMessagesInGroupWithNotifications(groupId = groupId, messages = body)
			}
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doCreateMessageInTopic(entity: E, notificationMode: AnonymousDataOwnerNotificationMode?): E {
		requireIsValidForCreation(entity)
		val encrypted = validateAndMaybeEncrypt(null, entity)
		val notify = config.anonymousDataOwnersToNotify(null, encrypted, EntityWithEncryptionMetadataTypeName.Message, notificationMode)
		return if (notify == null) {
			rawApi.createMessageInTopic(messageDto = encrypted)
		} else {
			rawApi.createMessageInTopicWithNotifications(message = EntityWithNotifications(encrypted, notify))
		}.successBody().let {
			maybeDecrypt(null, it)
		}
	}

	private suspend fun anonymousDataOwnersToNotifyByIds(
		groupId: String?,
		entityIds: List<String>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): Map<String, Set<String>> =
		config.anonymousDataOwnersToNotifyByIds(groupId, entityIds, EntityWithEncryptionMetadataTypeName.Message, notificationMode) { ids ->
			if (groupId == null) {
				rawApi.getMessages(messageIds = ListOfIds(ids))
			} else {
				rawApi.getMessagesInGroup(groupId = groupId, messageIds = ListOfIds(ids))
			}.successBody()
		}

	protected suspend fun doUndeleteMessage(
		groupId: String?,
		entityId: String,
		rev: String,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): E {
		val notify = anonymousDataOwnersToNotifyByIds(groupId, listOf(entityId), notificationMode)[entityId]
		return if (notify == null) {
			if (groupId == null) {
				rawApi.undeleteMessage(messageId = entityId, rev = rev)
			} else {
				rawApi.undeleteMessageInGroup(groupId = groupId, messageId = entityId, rev = rev)
			}
		} else {
			val body = EntityWithNotifications(IdWithRev(id = entityId, rev = rev), notify)
			if (groupId == null) {
				rawApi.undeleteMessageWithNotifications(message = body)
			} else {
				rawApi.undeleteMessageInGroupWithNotifications(groupId = groupId, message = body)
			}
		}.successBodyOrThrowRevisionConflict().let { maybeDecrypt(groupId, it) }
	}

	protected suspend fun doUndeleteMessages(
		groupId: String?,
		entityIds: List<StoredDocumentIdentifier>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): List<E> = skipRequestOnEmptyList(entityIds) { ids ->
		val notify = anonymousDataOwnersToNotifyByIds(groupId, ids.map { it.id }, notificationMode)
		if (notify.isEmpty()) {
			if (groupId == null) {
				rawApi.undeleteMessages(messageIds = ListOfIdsAndRev(ids))
			} else {
				rawApi.undeleteMessagesInGroup(groupId = groupId, messageIds = ListOfIdsAndRev(ids))
			}
		} else {
			val body = ids.idsWithNotifications(notify)
			if (groupId == null) {
				rawApi.undeleteMessagesWithNotifications(messages = body)
			} else {
				rawApi.undeleteMessagesInGroupWithNotifications(groupId = groupId, messages = body)
			}
		}.successBody().let { maybeDecrypt(groupId, it) }
	}

	protected suspend fun doModifyMessage(groupId: String?, entity: E, notificationMode: AnonymousDataOwnerNotificationMode?): E {
		requireIsValidForModification(entity)
		val encrypted = validateAndMaybeEncrypt(groupId, entity)
		val notify = config.anonymousDataOwnersToNotify(groupId, encrypted, EntityWithEncryptionMetadataTypeName.Message, notificationMode)
		return if (notify == null) {
			if (groupId == null) {
				rawApi.modifyMessage(messageDto = encrypted)
			} else {
				rawApi.modifyMessageInGroup(groupId = groupId, messageDto = encrypted)
			}
		} else {
			val body = EntityWithNotifications(encrypted, notify)
			if (groupId == null) {
				rawApi.modifyMessageWithNotifications(message = body)
			} else {
				rawApi.modifyMessageInGroupWithNotifications(groupId = groupId, message = body)
			}
		}.successBodyOrThrowRevisionConflict().let { maybeDecrypt(groupId, it) }
	}

	protected suspend fun doModifyMessages(
		groupId: String?,
		entities: List<E>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): List<E> = skipRequestOnEmptyList(entities) { messages ->
		val encrypted = validateAndMaybeEncrypt(groupId, messages)
		val notify = config.anonymousDataOwnersToNotify(groupId, encrypted, EntityWithEncryptionMetadataTypeName.Message, notificationMode)
		return if (notify.isEmpty()) {
			if (groupId == null) {
				rawApi.modifyMessages(messageDtos = encrypted)
			} else {
				rawApi.modifyMessagesInGroup(groupId = groupId, messageDtos = encrypted)
			}
		} else {
			val body = encrypted.withNotifications(notify)
			if (groupId == null) {
				rawApi.modifyMessagesWithNotifications(messages = body)
			} else {
				rawApi.modifyMessagesInGroupWithNotifications(groupId = groupId, messages = body)
			}
		}.successBody().let {
			maybeDecrypt(groupId, it)
		}
	}

	protected suspend fun doSetMessagesReadStatus(
		entityIds: List<String>,
		time: Long?,
		readStatus: Boolean,
		userId: String?,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): List<E> {
		val update = MessagesReadStatusUpdate(entityIds, time, readStatus, userId)
		val notify = anonymousDataOwnersToNotifyByIds(null, entityIds, notificationMode)
		return if (notify.isEmpty()) {
			rawApi.setMessagesReadStatus(`data` = update)
		} else {
			rawApi.setMessagesReadStatusWithNotifications(request = BulkRequestWithNotifications(request = update, notify = notify))
		}.successBody().let { maybeDecrypt(null, it) }
	}

	protected suspend fun doGetMessage(groupId: String?, entityId: String): E? =
		if (groupId == null) {
			rawApi.getMessage(messageId = entityId)
		} else {
			rawApi.getMessageInGroup(groupId = groupId, messageId = entityId)
		}.successBodyOrNull404()?.let { maybeDecrypt(groupId, it) }

	suspend fun doGetMessages(groupId: String?, entityIds: List<String>) = skipRequestOnEmptyList(entityIds) { ids ->
		if (groupId == null) {
			rawApi.getMessages(messageIds = ListOfIds(ids))
		} else {
			rawApi.getMessagesInGroup(groupId = groupId, messageIds = ListOfIds(ids))
		}.successBody().let { maybeDecrypt(groupId, it) }
	}
}

@InternalIcureApi
private class MessageBasicFlavouredApiImpl<E : Message>(
	rawApi: RawMessageApi,
	config: BasicApiConfiguration,
	flavour: FlavouredApi<EncryptedMessage, E>
) : MessageBasicFlavouredApi<E>, AbstractMessageBasicFlavouredApi<E>(rawApi, config, flavour) {

	override suspend fun createMessage(entity: E, notificationMode: AnonymousDataOwnerNotificationMode?): E =
		doCreateMessage(groupId = null, entity = entity, notificationMode = notificationMode)

	override suspend fun createMessages(entities: List<E>, notificationMode: AnonymousDataOwnerNotificationMode?): List<E> {
		requireIsValidForCreation(entities)
		return doCreateMessages(groupId = null, entities = entities, notificationMode = notificationMode)
	}

	override suspend fun createMessageInTopic(entity: E, notificationMode: AnonymousDataOwnerNotificationMode?): E =
		doCreateMessageInTopic(entity = entity, notificationMode = notificationMode)

	override suspend fun undeleteMessageById(id: String, rev: String, notificationMode: AnonymousDataOwnerNotificationMode?): E =
		doUndeleteMessage(groupId = null, entityId = id, rev = rev, notificationMode = notificationMode)

	override suspend fun undeleteMessagesByIds(
		entityIds: List<StoredDocumentIdentifier>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): List<E> =
		doUndeleteMessages(groupId = null, entityIds = entityIds, notificationMode = notificationMode)

	override suspend fun modifyMessage(entity: E, notificationMode: AnonymousDataOwnerNotificationMode?): E =
		doModifyMessage(groupId = null, entity = entity, notificationMode = notificationMode)

	override suspend fun modifyMessages(entities: List<E>, notificationMode: AnonymousDataOwnerNotificationMode?): List<E> {
		requireIsValidForModification(entities)
		return doModifyMessages(groupId = null, entities = entities, notificationMode = notificationMode)
	}

	override suspend fun getMessage(entityId: String): E? = doGetMessage(groupId = null, entityId = entityId)

	override suspend fun getMessages(entityIds: List<String>): List<E> = doGetMessages(groupId = null, entityIds)

	override suspend fun setMessagesReadStatus(
		entityIds: List<String>,
		time: Long?,
		readStatus: Boolean,
		userId: String?,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): List<E> = doSetMessagesReadStatus(
		entityIds = entityIds,
		time = time,
		readStatus = readStatus,
		userId = userId,
		notificationMode = notificationMode,
	)
}

@InternalIcureApi
private class MessageBasicFlavouredInGroupApiImpl<E : Message>(
	rawApi: RawMessageApi,
	config: BasicApiConfiguration,
	flavour: FlavouredApi<EncryptedMessage, E>
) : MessageBasicFlavouredInGroupApi<E>, AbstractMessageBasicFlavouredApi<E>(rawApi, config, flavour) {

	override suspend fun createMessage(
		entity: GroupScoped<E>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): GroupScoped<E> = groupScopedWith(entity) { groupId, it ->
		doCreateMessage(groupId = groupId, entity = it, notificationMode = notificationMode)
	}

	override suspend fun createMessages(
		entities: List<GroupScoped<E>>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): List<GroupScoped<E>> {
		requireIsValidForCreationInGroup(entities)
		return entities.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doCreateMessages(groupId = groupId, entities = chunk, notificationMode = notificationMode)
		}
	}

	override suspend fun undeleteMessageById(
		entityId: GroupScoped<StoredDocumentIdentifier>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): GroupScoped<E> =
		groupScopedWith(entityId) { groupId, it ->
			doUndeleteMessage(groupId = groupId, entityId = it.id, rev = it.rev, notificationMode = notificationMode)
		}

	override suspend fun undeleteMessagesByIds(
		entityIds: List<GroupScoped<StoredDocumentIdentifier>>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): List<GroupScoped<E>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doUndeleteMessages(groupId = groupId, entityIds = chunk, notificationMode = notificationMode)
		}

	override suspend fun modifyMessage(
		entity: GroupScoped<E>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): GroupScoped<E> = groupScopedWith(entity) { groupId, it ->
		doModifyMessage(groupId = groupId, entity = it, notificationMode = notificationMode)
	}

	override suspend fun modifyMessages(
		entities: List<GroupScoped<E>>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): List<GroupScoped<E>> {
		requireIsValidForModificationInGroup(entities)
		return entities.mapUniqueIdentifiablesChunkedByGroup { groupId, chunk ->
			doModifyMessages(groupId = groupId, entities = chunk, notificationMode = notificationMode)
		}
	}

	override suspend fun getMessage(groupId: String, entityId: String): GroupScoped<E>? = groupScopedIn(groupId) {
		doGetMessage(groupId = groupId, entityId = entityId)
	}

	override suspend fun getMessages(groupId: String, entityIds: List<String>): List<GroupScoped<E>> = groupScopedListIn(groupId) {
		doGetMessages(groupId = groupId, entityIds = entityIds)
	}

}

@InternalIcureApi
private abstract class AbstractMessageFlavouredApi<E : Message>(
	rawApi: RawMessageApi,
	override val config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedMessage, E>
) : AbstractMessageBasicFlavouredApi<E>(rawApi, config, flavour) {

	protected suspend fun doShareWithMany(
		entityGroupId: String?,
		message: E,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "shareOptions") Map<EntityReferenceInGroup, MessageShareOptions>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): E {
		val notifications = ShareNotifications(
			config = config,
			entityGroupId = entityGroupId,
			entityType = EntityWithEncryptionMetadataTypeName.Message,
			mode = notificationMode,
			entities = listOf(message),
			newDelegates = mapOf(message.id to delegates.keys),
		)
		return config.crypto.entity.simpleShareOrUpdateEncryptedEntityMetadata(
			entityGroupId = entityGroupId,
			entity = message,
			entityType = EntityWithEncryptionMetadataTypeName.Message,
			delegates = delegates,
			autoRetry = true,
			getUpdatedEntity = {
				notifications.updated(doGetMessage(entityGroupId, it) ?: throw NotFoundException("Message $it not found"))
			},
			doRequestBulkShareOrUpdate = { request ->
				maybeDecrypt(entityGroupId, doBulkShare(entityGroupId, request, notifications.dataOwnersToNotify(request)))
			}
		).updatedEntityOrThrow()
	}

	private suspend fun doBulkShare(
		groupId: String?,
		request: BulkShareOrUpdateMetadataParams,
		notify: Map<String, Set<String>>,
	): List<EntityBulkShareResult<EncryptedMessage>> =
		if (notify.isEmpty()) {
			if (groupId == null) {
				rawApi.bulkShare(request = request)
			} else {
				rawApi.bulkShare(request = request, groupId = groupId)
			}
		} else {
			val body = BulkShareWithNotifications(request = request, notify = notify)
			if (groupId == null) {
				rawApi.bulkShareWithNotifications(bulkShare = body)
			} else {
				rawApi.bulkShareInGroupWithNotifications(groupId = groupId, bulkShare = body)
			}
		}.successBody()

}

@InternalIcureApi
private class MessageFlavouredApiImpl<E : Message>(
	rawApi: RawMessageApi,
	config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedMessage, E>
) : AbstractMessageFlavouredApi<E>(rawApi, config, flavour),
	MessageBasicFlavouredApi<E> by MessageBasicFlavouredApiImpl(rawApi, config, flavour),
	MessageFlavouredApi<E> {

	override suspend fun shareWith(
		delegateId: String,
		message: E,
		options: MessageShareOptions?,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): E =
		shareWithMany(message, mapOf(delegateId to (options ?: MessageShareOptions())), notificationMode)

	override suspend fun shareWithMany(
		message: E,
		delegates: Map<String, MessageShareOptions>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): E =
		doShareWithMany(null, message, delegates.keyAsLocalDataOwnerReferences(), notificationMode)

	override suspend fun filterMessagesBy(filter: FilterOptions<Message>): PaginatedListIterator<E> =
		IdsPageIterator(
			rawApi.doMatchMessagesBy(config = config, groupId = null, filter = filter),
			this::getMessages
		)

	override suspend fun filterMessagesBySorted(filter: SortableFilterOptions<Message>): PaginatedListIterator<E> =
		filterMessagesBy(filter)

}

@InternalIcureApi
private class MessageFlavouredInGroupApiImpl<E : Message>(
	rawApi: RawMessageApi,
	config: ApiConfiguration,
	flavour: FlavouredApi<EncryptedMessage, E>
) : AbstractMessageFlavouredApi<E>(rawApi, config, flavour),
	MessageBasicFlavouredInGroupApi<E> by MessageBasicFlavouredInGroupApiImpl(rawApi, config, flavour),
	MessageFlavouredInGroupApi<E> {

	override suspend fun shareWith(
		delegate: EntityReferenceInGroup,
		message: GroupScoped<E>,
		options: MessageShareOptions?,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): GroupScoped<E> =
		shareWithMany(message, mapOf(delegate to (options ?: MessageShareOptions())), notificationMode)

	override suspend fun shareWithMany(
		message: GroupScoped<E>,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "shareOptions") Map<EntityReferenceInGroup, MessageShareOptions>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): GroupScoped<E> =
		GroupScoped(
			doShareWithMany(
				message.groupId,
				message.entity,
				delegates,
				notificationMode,
			),
			message.groupId
		)

	override suspend fun filterMessagesBy(groupId: String, filter: FilterOptions<Message>): PaginatedListIterator<GroupScoped<E>> =
		IdsPageIterator(
			rawApi.doMatchMessagesBy(config = config, groupId = groupId, filter = filter)
		) { ids ->
			doGetMessages(groupId, ids).map { message ->
				GroupScoped(message, groupId)
			}
		}

	override suspend fun filterMessagesBySorted(groupId: String, filter: SortableFilterOptions<Message>): PaginatedListIterator<GroupScoped<E>> =
		filterMessagesBy(groupId, filter)
}

@InternalIcureApi
private abstract class AbstractMessageBasicFlavourless(
	protected val rawApi: RawMessageApi,
	protected val config: BasicApiConfiguration
) {

	private suspend fun anonymousDataOwnersToNotifyByIds(
		groupId: String?,
		entityIds: List<String>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): Map<String, Set<String>> =
		config.anonymousDataOwnersToNotifyByIds(groupId, entityIds, EntityWithEncryptionMetadataTypeName.Message, notificationMode) { ids ->
			if (groupId == null) {
				rawApi.getMessages(messageIds = ListOfIds(ids))
			} else {
				rawApi.getMessagesInGroup(groupId = groupId, messageIds = ListOfIds(ids))
			}.successBody()
		}

	protected suspend fun doDeleteMessage(
		groupId: String?,
		entityId: String,
		rev: String,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): StoredDocumentIdentifier {
		val notify = anonymousDataOwnersToNotifyByIds(groupId, listOf(entityId), notificationMode)[entityId]
		return if (notify == null) {
			if (groupId == null) {
				rawApi.deleteMessage(messageId = entityId, rev = rev)
			} else {
				rawApi.deleteMessageInGroup(groupId = groupId, messageId = entityId, rev = rev)
			}
		} else {
			val body = EntityWithNotifications(IdWithRev(id = entityId, rev = rev), notify)
			if (groupId == null) {
				rawApi.deleteMessageWithNotifications(message = body)
			} else {
				rawApi.deleteMessageInGroupWithNotifications(groupId = groupId, message = body)
			}
		}.successBodyOrThrowRevisionConflict().toStoredDocumentIdentifier()
	}

	protected suspend fun doDeleteMessages(
		groupId: String?,
		entityIds: List<StoredDocumentIdentifier>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): List<StoredDocumentIdentifier> =
		skipRequestOnEmptyList(entityIds) { ids ->
			val notify = anonymousDataOwnersToNotifyByIds(groupId, ids.map { it.id }, notificationMode)
			if (notify.isEmpty()) {
				if (groupId == null) {
					rawApi.deleteMessagesWithRev(messageIds = ListOfIdsAndRev(ids))
				} else {
					rawApi.deleteMessagesInGroup(groupId = groupId, messageIds = ListOfIdsAndRev(ids))
				}
			} else {
				val body = ids.idsWithNotifications(notify)
				if (groupId == null) {
					rawApi.deleteMessagesWithNotifications(messages = body)
				} else {
					rawApi.deleteMessagesInGroupWithNotifications(groupId = groupId, messages = body)
				}
			}.successBody().toStoredDocumentIdentifier()
		}

	protected suspend fun doPurgeMessage(groupId: String?, entityId: String, rev: String) {
		if (groupId == null) {
			rawApi.purgeMessage(messageId = entityId, rev = rev)
		} else {
			rawApi.purgeMessageInGroup(groupId = groupId, messageId = entityId, rev = rev)
		}.successBodyOrThrowRevisionConflict()
	}

	protected suspend fun doPurgeMessages(groupId: String?, entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		skipRequestOnEmptyList(entityIds) { ids ->
			if (groupId == null) {
				rawApi.purgeMessages(messageIds = ListOfIdsAndRev(ids))
			} else {
				rawApi.purgeMessagesInGroup(groupId = groupId, messageIds = ListOfIdsAndRev(ids))
			}.successBody().toStoredDocumentIdentifier()
		}

	protected suspend fun doGetDataOwnersWithAccessTo(groupId: String?, message: Message): EntityAccessInformation =
		config.crypto.entityAccessInformationProvider.getDataOwnersWithAccessTo(
			groupId,
			message,
			EntityWithEncryptionMetadataTypeName.Message,
		)
}

@InternalIcureApi
private class MessageBasicFlavourlessApiImpl(
	rawApi: RawMessageApi,
	config: BasicApiConfiguration
) : AbstractMessageBasicFlavourless(rawApi, config), MessageBasicFlavourlessApi {

	override suspend fun deleteMessageById(
		entityId: String,
		rev: String,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): StoredDocumentIdentifier =
		doDeleteMessage(groupId = null, entityId, rev, notificationMode)

	override suspend fun deleteMessagesByIds(
		entityIds: List<StoredDocumentIdentifier>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): List<StoredDocumentIdentifier> =
		doDeleteMessages(groupId = null, entityIds, notificationMode)

	override suspend fun purgeMessageById(id: String, rev: String) {
		doPurgeMessage(groupId = null, entityId = id, rev = rev)
	}

	override suspend fun purgeMessagesByIds(entityIds: List<StoredDocumentIdentifier>): List<StoredDocumentIdentifier> =
		doPurgeMessages(groupId = null, entityIds = entityIds)

	override suspend fun getDataOwnersWithAccessTo(message: Message): EntityAccessInformation =
		doGetDataOwnersWithAccessTo(groupId = null, message = message)
}

@InternalIcureApi
private class MessageBasicFlavourlessInGroupApiImpl(
	rawApi: RawMessageApi,
	config: BasicApiConfiguration
) : AbstractMessageBasicFlavourless(rawApi, config), MessageBasicFlavourlessInGroupApi {
	override suspend fun deleteMessageById(
		entityId: GroupScoped<StoredDocumentIdentifier>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): GroupScoped<StoredDocumentIdentifier> =
		groupScopedWith(entityId) { groupId, it ->
			doDeleteMessage(groupId, it.id, it.rev, notificationMode)
		}

	override suspend fun deleteMessagesByIds(
		entityIds: List<GroupScoped<StoredDocumentIdentifier>>,
		notificationMode: AnonymousDataOwnerNotificationMode?,
	): List<GroupScoped<StoredDocumentIdentifier>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, entities ->
			doDeleteMessages(groupId, entities, notificationMode)
		}

	override suspend fun purgeMessageById(entityId: GroupScoped<StoredDocumentIdentifier>) {
		doPurgeMessage(groupId = entityId.groupId, entityId = entityId.entity.id, rev = entityId.entity.rev)
	}

	override suspend fun purgeMessagesByIds(entityIds: List<GroupScoped<StoredDocumentIdentifier>>): List<GroupScoped<StoredDocumentIdentifier>> =
		entityIds.mapUniqueIdentifiablesChunkedByGroup { groupId, batch ->
			doPurgeMessages(groupId, batch)
		}

	override suspend fun getDataOwnersWithAccessTo(message: GroupScoped<Message>): EntityAccessInformation =
		doGetDataOwnersWithAccessTo(groupId = message.groupId, message = message.entity)
}

@InternalIcureApi
internal fun initMessageApi(
	rawApi: RawMessageApi,
	config: ApiConfiguration
): MessageApi {
	val decryptedFlavour = decryptedApiFlavour(config)
	val encryptedFlavour = encryptedApiFlavour(config)
	val tryAndRecoverFlavour = tryAndRecoverApiFlavour(config)
	return MessageApiImpl(
		rawApi,
		config,
		encryptedFlavour,
		decryptedFlavour,
		tryAndRecoverFlavour
	)
}

@InternalIcureApi
private class MessageApiImpl(
	private val rawApi: RawMessageApi,
	private val config: ApiConfiguration,
	private val encryptedFlavour: FlavouredApi<EncryptedMessage, EncryptedMessage>,
	private val decryptedFlavour: FlavouredApi<EncryptedMessage, DecryptedMessage>,
	private val tryAndRecoverFlavour: FlavouredApi<EncryptedMessage, Message>,
) : MessageApi,
	MessageFlavouredApi<DecryptedMessage> by MessageFlavouredApiImpl(rawApi, config, decryptedFlavour),
	MessageBasicFlavourlessApi by MessageBasicFlavourlessApiImpl(rawApi, config) {

	override val encrypted: MessageFlavouredApi<EncryptedMessage> = MessageFlavouredApiImpl(rawApi, config, encryptedFlavour)
	override val tryAndRecover: MessageFlavouredApi<Message> = MessageFlavouredApiImpl(rawApi, config, tryAndRecoverFlavour)

	override val inGroup: MessageInGroupApi = object : MessageInGroupApi,
		MessageFlavouredInGroupApi<DecryptedMessage> by MessageFlavouredInGroupApiImpl(rawApi, config, decryptedFlavour),
		MessageBasicFlavourlessInGroupApi by MessageBasicFlavourlessInGroupApiImpl(rawApi, config) {
		override val encrypted: MessageFlavouredInGroupApi<EncryptedMessage> =
			MessageFlavouredInGroupApiImpl(rawApi, config, encryptedFlavour)
		override val tryAndRecover: MessageFlavouredInGroupApi<Message> =
			MessageFlavouredInGroupApiImpl(rawApi, config, tryAndRecoverFlavour)

		override suspend fun matchMessagesBy(groupId: String, filter: FilterOptions<Message>): List<String> =
			rawApi.doMatchMessagesBy(config = config, groupId = groupId, filter = filter)

		override suspend fun matchMessagesBySorted(groupId: String, filter: SortableFilterOptions<Message>): List<String> =
			rawApi.doMatchMessagesBySorted(config = config, groupId = groupId, filter = filter)

		override suspend fun decrypt(messages: List<GroupScoped<EncryptedMessage>>): List<GroupScoped<DecryptedMessage>> =
			messages.mapExactlyChunkedByGroup { groupId, entities ->
				decryptedFlavour.maybeDecrypt(groupId, entities)
			}

		override suspend fun tryDecrypt(messages: List<GroupScoped<EncryptedMessage>>): List<GroupScoped<Message>> =
			messages.mapExactlyChunkedByGroup { groupId, entities ->
				tryAndRecoverFlavour.maybeDecrypt(groupId, entities)
			}

		override suspend fun withEncryptionMetadata(
			entityGroupId: String,
			base: DecryptedMessage?,
			patient: GroupScoped<Patient>?,
			user: User?,
			delegates: @JsMapAsObjectArray(
				keyEntryName = "delegate",
				valueEntryName = "accessLevel"
			) Map<EntityReferenceInGroup, AccessLevel>,
			secretId: SecretIdUseOption,
			alternateRootDelegateReference: EntityReferenceInGroup?
		): GroupScoped<DecryptedMessage> =
			GroupScoped(
				doWithEncryptionMetadata(
					entityGroupId = entityGroupId,
					base = base,
					patient = patient?.let { it.entity to it.groupId },
					user = user,
					delegates = delegates,
					secretId = secretId,
					alternateRootDataOwnerReference = alternateRootDelegateReference
				),
				entityGroupId
			)

		override suspend fun withEncryptionMetadataAndDelegates(
			entityGroupId: String,
			base: DecryptedMessage?,
			patient: GroupScoped<Patient>?,
			delegates: @JsMapAsObjectArray(
				keyEntryName = "delegate",
				valueEntryName = "delegateOptions"
			) Map<EntityReferenceInGroup, MessageDelegateOptions>,
			user: User?,
			secretId: SecretIdUseOption,
			alternateRootDelegateReference: EntityReferenceInGroup?
		): GroupScoped<DecryptedMessage> =
			GroupScoped(
				doWithEncryptionMetadataAndDelegates(
					entityGroupId = entityGroupId,
					base = base,
					patient = patient?.let { it.entity to it.groupId },
					user = user,
					delegates = delegates,
					secretId = secretId,
					alternateRootDataOwnerReference = alternateRootDelegateReference
				),
				entityGroupId
			)

		override suspend fun getEncryptionKeysOf(message: GroupScoped<Message>): Set<HexString> =
			doGetEncryptionKeysOf(message.groupId, message.entity)

		override suspend fun hasWriteAccess(message: GroupScoped<Message>): Boolean =
			doHasWriteAccess(message.groupId, message.entity)

		override suspend fun decryptPatientIdOf(message: GroupScoped<Message>): Set<EntityReferenceInGroup> =
			doDecryptPatientIdOf(message.groupId, message.entity).mapNullGroupToBoundGroup(config)

		override suspend fun createDelegationDeAnonymizationMetadata(
			entity: GroupScoped<Message>,
			delegates: Set<EntityReferenceInGroup>
		) =
			doCreateDelegationDeAnonymizationMetadata(entity.groupId, entity.entity, delegates)
	}

	override suspend fun withEncryptionMetadata(
		base: DecryptedMessage?,
		patient: Patient?,
		user: User?,
		delegates: Map<String, AccessLevel>,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedMessage =
		doWithEncryptionMetadata(
			entityGroupId = null,
			base = base,
			patient = patient?.let { it to null },
			user = user,
			delegates = delegates.keyAsLocalDataOwnerReferences(),
			secretId = secretId,
			alternateRootDataOwnerReference = alternateRootDelegateId?.let { EntityReferenceInGroup(it, null) }
		)

	override suspend fun withEncryptionMetadataAndDelegates(
		base: DecryptedMessage?,
		patient: Patient?,
		delegates: Map<String, MessageDelegateOptions>,
		user: User?,
		secretId: SecretIdUseOption,
		alternateRootDelegateId: String?
	): DecryptedMessage =
		doWithEncryptionMetadataAndDelegates(
			entityGroupId = null,
			base = base,
			patient = patient?.let { it to null },
			user = user,
			delegates = delegates.keyAsLocalDataOwnerReferences(),
			secretId = secretId,
			alternateRootDataOwnerReference = alternateRootDelegateId?.let { EntityReferenceInGroup(it, null) }
		)

	private suspend fun doWithEncryptionMetadata(
		entityGroupId: String?,
		base: DecryptedMessage?,
		patient: Pair<Patient, String?>?,
		user: User?,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "accessLevel") Map<EntityReferenceInGroup, AccessLevel>,
		secretId: SecretIdUseOption,
		alternateRootDataOwnerReference: EntityReferenceInGroup?,
	): DecryptedMessage =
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
		base: DecryptedMessage?,
		patient: Pair<Patient, String?>?,
		user: User?,
		delegates: @JsMapAsObjectArray(keyEntryName = "delegate", valueEntryName = "delegateOptions") Map<EntityReferenceInGroup, DelegateOptions>,
		secretId: SecretIdUseOption,
		alternateRootDataOwnerReference: EntityReferenceInGroup?,
	): DecryptedMessage =
		config.crypto.entity.entityWithInitializedEncryptedMetadata(
			entityGroupId,
			(base ?: DecryptedMessage(config.crypto.primitives.strongRandom.randomUUID())).copy(
				created = base?.created ?: currentEpochMs(),
				modified = base?.modified ?: currentEpochMs(),
				responsible = base?.responsible ?: user?.takeIf { config.autofillAuthor }?.dataOwnerId,
				author = base?.author ?: user?.id?.takeIf { config.autofillAuthor },
			),
			EntityWithEncryptionMetadataTypeName.Message,
			owningEntityDetails = patient?.let { (patient, patientGroup) ->
				OwningEntityDetails(
					patientGroup,
					patient.id,
					config.crypto.entity.resolveSecretIdOption(
						patientGroup,
						patient,
						EntityWithEncryptionMetadataTypeName.Patient,
						secretId
					)
				)
			},
			initializeEncryptionKey = true,
			autoDelegations = delegates + user?.autoDelegationsFor(DelegationTag.MedicalInformation)
				.orEmpty().keyAsLocalDataOwnerReferences(),
			alternateRootDataOwnerReference = alternateRootDataOwnerReference,
		).updatedEntity

	override suspend fun getEncryptionKeysOf(message: Message): Set<HexString> =
		doGetEncryptionKeysOf(null, message)

	private suspend fun doGetEncryptionKeysOf(groupId: String?, message: Message): Set<HexString> =
		config.crypto.entity.encryptionKeysOf(
			groupId,
			message,
			EntityWithEncryptionMetadataTypeName.Message,
			null
		)

	override suspend fun hasWriteAccess(message: Message): Boolean =
		doHasWriteAccess(null, message)

	private suspend fun doHasWriteAccess(groupId: String?, message: Message): Boolean =
		config.crypto.entity.hasWriteAccess(groupId, message, EntityWithEncryptionMetadataTypeName.Message)

	override suspend fun decryptPatientIdOf(message: Message): Set<EntityReferenceInGroup> =
		doDecryptPatientIdOf(null, message)

	private suspend fun doDecryptPatientIdOf(groupId: String?, message: Message): Set<EntityReferenceInGroup> =
		config.crypto.entity.owningEntityIdsOf(
			groupId,
			message,
			EntityWithEncryptionMetadataTypeName.Message,
			null
		).mapTo(mutableSetOf()) { config.crypto.entity.parseReference(groupId, it) }

	override suspend fun createDelegationDeAnonymizationMetadata(entity: Message, delegates: Set<String>) =
		doCreateDelegationDeAnonymizationMetadata(groupId = null, entity, delegates.asLocalDataOwnerReferences())

	private suspend fun doCreateDelegationDeAnonymizationMetadata(groupId: String?, entity: Message, delegates: Set<EntityReferenceInGroup>) {
		config.crypto.delegationsDeAnonymization.createOrUpdateDeAnonymizationInfo(
			groupId,
			entity,
			EntityWithEncryptionMetadataTypeName.Message,
			delegates
		)
	}

	override suspend fun matchMessagesBy(filter: FilterOptions<Message>) =
		rawApi.doMatchMessagesBy(config = config, groupId = null, filter = filter)

	override suspend fun matchMessagesBySorted(filter: SortableFilterOptions<Message>): List<String> =
		rawApi.doMatchMessagesBySorted(config = config, groupId = null, filter = filter)

	override suspend fun subscribeToEvents(
		events: Set<SubscriptionEventType>,
		filter: FilterOptions<Message>,
		subscriptionConfig: EntitySubscriptionConfiguration?
	): EntitySubscription<EncryptedMessage> {
		return WebSocketSubscription.initialize(
			client = config.rawApiConfig.httpClient,
			hostname = config.apiUrl,
			path = "/ws/v2/notification/subscribe",
			clientJson = config.rawApiConfig.json,
			entitySerializer = EncryptedMessage.serializer(),
			events = events,
			filter = mapMessageFilterOptions(
				filter,
				config,
				requestGroup = null
			),
			qualifiedName = Message.KRAKEN_QUALIFIED_NAME,
			subscriptionRequestSerializer = {
				Serialization.json.encodeToString(SubscriptionSerializer(MessageAbstractFilterSerializer), it)
			},
			webSocketAuthProvider = config.requireWebSocketAuthProvider(),
			config = subscriptionConfig
		)
	}

	override suspend fun decrypt(message: EncryptedMessage): DecryptedMessage =
		decryptedFlavour.maybeDecrypt(null, listOf(message)).single()

	override suspend fun tryDecrypt(message: EncryptedMessage): Message =
		tryAndRecoverFlavour.maybeDecrypt(null, listOf(message)).single()

	override suspend fun encryptOrValidate(messages: List<Message>): List<EncryptedMessage> =
		tryAndRecoverFlavour.validateAndMaybeEncrypt(null, messages)

	override suspend fun getSecretIdsOf(message: Message): Map<String, Set<EntityReferenceInGroup>> =
		doGetSecretIdsOf(null, message)

	private suspend fun doGetSecretIdsOf(groupId: String?, message: Message): Map<String, Set<EntityReferenceInGroup>> =
		ensureNonNull(config.crypto.entity.secretIdsWithDataOwnersInfo(groupId, listOf(message), EntityWithEncryptionMetadataTypeName.Patient).values.singleOrNull()) {
			"Method secretIdsWithDataOwnersInfo should have returned single item for single message"
		}
}

@InternalIcureApi
internal fun initMessageBasicApi(
	rawApi: RawMessageApi,
	config: BasicApiConfiguration
): MessageBasicApi = MessageBasicApiImpl(
	rawApi,
	config,
	encryptedApiFlavour(config)
)

@InternalIcureApi
private class MessageBasicApiImpl(
	private val rawApi: RawMessageApi,
	private val config: BasicApiConfiguration,
	private val encryptedFlavour: FlavouredApi<EncryptedMessage, EncryptedMessage>,
) : MessageBasicApi,
	MessageBasicFlavouredApi<EncryptedMessage> by MessageBasicFlavouredApiImpl(rawApi, config, encryptedFlavour),
	MessageBasicFlavourlessApi by MessageBasicFlavourlessApiImpl(rawApi, config) {
	override val inGroup: MessageBasicInGroupApi = object : MessageBasicInGroupApi,
		MessageBasicFlavouredInGroupApi<EncryptedMessage> by MessageBasicFlavouredInGroupApiImpl(rawApi, config, encryptedFlavour),
		MessageBasicFlavourlessInGroupApi by MessageBasicFlavourlessInGroupApiImpl(rawApi, config) {

		override suspend fun matchMessagesBy(groupId: String, filter: BaseFilterOptions<Message>): List<String> =
			rawApi.doMatchMessagesBy(config = config, groupId = groupId, filter = filter)

		override suspend fun matchMessagesBySorted(groupId: String, filter: BaseSortableFilterOptions<Message>): List<String> =
			rawApi.doMatchMessagesBySorted(config = config, groupId = groupId, filter = filter)

		override suspend fun filterMessagesBy(groupId: String, filter: BaseFilterOptions<Message>): PaginatedListIterator<GroupScoped<EncryptedMessage>> =
			IdsPageIterator(matchMessagesBy(groupId, filter)) { ids ->
				getMessages(groupId, ids)
			}

		override suspend fun filterMessagesBySorted(groupId: String, filter: BaseSortableFilterOptions<Message>): PaginatedListIterator<GroupScoped<EncryptedMessage>> =
			filterMessagesBy(groupId, filter)
	}

	override suspend fun matchMessagesBy(filter: BaseFilterOptions<Message>): List<String> =
		rawApi.doMatchMessagesBy(config = config, groupId = null, filter = filter)

	override suspend fun matchMessagesBySorted(filter: BaseSortableFilterOptions<Message>): List<String> =
		rawApi.doMatchMessagesBy(config = config, groupId = null, filter = filter)

	override suspend fun filterMessagesBy(filter: BaseFilterOptions<Message>): PaginatedListIterator<EncryptedMessage> =
		IdsPageIterator(matchMessagesBy(filter), this::getMessages)

	override suspend fun filterMessagesBySorted(filter: BaseSortableFilterOptions<Message>): PaginatedListIterator<EncryptedMessage> =
		filterMessagesBy(filter)

	override suspend fun subscribeToEvents(
		events: Set<SubscriptionEventType>,
		filter: BaseFilterOptions<Message>,
		subscriptionConfig: EntitySubscriptionConfiguration?
	): EntitySubscription<EncryptedMessage> {
		return WebSocketSubscription.initialize(
			client = config.rawApiConfig.httpClient,
			hostname = config.apiUrl,
			path = "/ws/v2/notification/subscribe",
			clientJson = config.rawApiConfig.json,
			entitySerializer = EncryptedMessage.serializer(),
			events = events,
			filter = mapMessageFilterOptions(filter, config, null),
			qualifiedName = Message.KRAKEN_QUALIFIED_NAME,
			subscriptionRequestSerializer = {
				Serialization.json.encodeToString(SubscriptionSerializer(MessageAbstractFilterSerializer), it)
			},
			webSocketAuthProvider = config.requireWebSocketAuthProvider(),
			config = subscriptionConfig
		)
	}
}
