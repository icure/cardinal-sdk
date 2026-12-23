package com.icure.cardinal.sdk.api.raw.`impl`

import com.icure.cardinal.sdk.api.raw.BaseRawApi
import com.icure.cardinal.sdk.api.raw.HttpResponse
import com.icure.cardinal.sdk.api.raw.RawApiConfig
import com.icure.cardinal.sdk.api.raw.RawMessageApi
import com.icure.cardinal.sdk.api.raw.wrap
import com.icure.cardinal.sdk.auth.services.AuthProvider
import com.icure.cardinal.sdk.crypto.AccessControlKeysHeadersProvider
import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.cardinal.sdk.model.EncryptedMessage
import com.icure.cardinal.sdk.model.IcureStub
import com.icure.cardinal.sdk.model.IdWithRev
import com.icure.cardinal.sdk.model.ListOfIds
import com.icure.cardinal.sdk.model.ListOfIdsAndRev
import com.icure.cardinal.sdk.model.Message
import com.icure.cardinal.sdk.model.MessagesReadStatusUpdate
import com.icure.cardinal.sdk.model.PaginatedList
import com.icure.cardinal.sdk.model.conflicts.ConflictResolutionRequest
import com.icure.cardinal.sdk.model.conflicts.ConflictResolutionResult
import com.icure.cardinal.sdk.model.conflicts.ConflictResolutionStrategy
import com.icure.cardinal.sdk.model.conflicts.MergeResult
import com.icure.cardinal.sdk.model.couchdb.DocIdentifier
import com.icure.cardinal.sdk.model.dao.IdWithValue
import com.icure.cardinal.sdk.model.filter.AbstractFilter
import com.icure.cardinal.sdk.model.filter.CustomFilter
import com.icure.cardinal.sdk.model.filter.chain.FilterChain
import com.icure.cardinal.sdk.model.notification.BulkRequestWithNotifications
import com.icure.cardinal.sdk.model.notification.BulkShareWithNotifications
import com.icure.cardinal.sdk.model.notification.EntityWithNotifications
import com.icure.cardinal.sdk.model.requests.BulkShareOrUpdateMetadataParams
import com.icure.cardinal.sdk.model.requests.EntityBulkShareResult
import com.icure.cardinal.sdk.serialization.FilterChainSerializer
import com.icure.cardinal.sdk.serialization.MessageAbstractFilterSerializer
import com.icure.utils.InternalIcureApi
import io.ktor.client.request.accept
import io.ktor.client.request.parameter
import io.ktor.client.request.setBody
import io.ktor.http.ContentType.Application
import io.ktor.http.appendPathSegments
import io.ktor.http.contentType
import io.ktor.http.takeFrom
import io.ktor.util.date.GMTDate
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.Nothing
import kotlin.String
import kotlin.collections.List

// WARNING: This class is auto-generated. If you change it manually, your changes will be lost.
// If you want to change the way this class is generated, see [this repo](https://github.com/icure/sdk-codegen).
@InternalIcureApi
class RawMessageApiImpl(
	internal val apiUrl: String,
	private val authProvider: AuthProvider,
	private val accessControlKeysHeadersProvider: AccessControlKeysHeadersProvider?,
	rawApiConfig: RawApiConfig,
) : BaseRawApi(rawApiConfig),
	RawMessageApi {
	override suspend fun getAccessControlKeysHeaderValues(groupId: String?): List<String>? =
		accessControlKeysHeadersProvider?.getAccessControlKeysHeadersFor(groupId, EntityWithEncryptionMetadataTypeName.Builtin.Message)

	// region common endpoints

	override suspend fun createMessage(messageDto: EncryptedMessage): HttpResponse<EncryptedMessage> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageDto)
		}.wrap()

	override suspend fun createMessageWithNotifications(message: EntityWithNotifications<EncryptedMessage>): HttpResponse<EncryptedMessage> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(message)
		}.wrap()

	override suspend fun createMessages(messageDtos: List<EncryptedMessage>): HttpResponse<List<EncryptedMessage>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageDtos)
		}.wrap()

	override suspend fun createMessagesWithNotifications(
		messages: List<EntityWithNotifications<EncryptedMessage>>,
	): HttpResponse<List<EncryptedMessage>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messages)
		}.wrap()

	override suspend fun deleteMessages(messageIds: ListOfIds): HttpResponse<List<DocIdentifier>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "delete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageIds)
		}.wrap()

	override suspend fun deleteMessagesWithNotifications(
		messages: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<DocIdentifier>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "delete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messages)
		}.wrap()

	override suspend fun deleteMessagesWithRev(messageIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "delete", "batch", "withrev")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageIds)
		}.wrap()

	override suspend fun deleteMessage(
		messageId: String,
		rev: String?,
	): HttpResponse<DocIdentifier> =
		delete(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", messageId)
				parameter("rev", rev)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun deleteMessageWithNotifications(message: EntityWithNotifications<IdWithRev>): HttpResponse<DocIdentifier> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "delete")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(message)
		}.wrap()

	override suspend fun undeleteMessage(
		messageId: String,
		rev: String,
	): HttpResponse<EncryptedMessage> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "undelete", messageId)
				parameter("rev", rev)
			}
			contentType(Application.Json)
			accept(Application.Json)
		}.wrap()

	override suspend fun undeleteMessageWithNotifications(message: EntityWithNotifications<IdWithRev>): HttpResponse<EncryptedMessage> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "undelete")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(message)
		}.wrap()

	override suspend fun undeleteMessages(messageIds: ListOfIdsAndRev): HttpResponse<List<EncryptedMessage>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "undelete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageIds)
		}.wrap()

	override suspend fun undeleteMessagesWithNotifications(
		messages: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<EncryptedMessage>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "undelete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messages)
		}.wrap()

	override suspend fun purgeMessage(
		messageId: String,
		rev: String,
	): HttpResponse<DocIdentifier> =
		delete(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "purge", messageId)
				parameter("rev", rev)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun purgeMessages(messageIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "purge", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageIds)
		}.wrap()

	override suspend fun getMessage(messageId: String): HttpResponse<EncryptedMessage> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", messageId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun getMessages(messageIds: ListOfIds): HttpResponse<List<EncryptedMessage>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "byIds")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageIds)
		}.wrapList()

	override suspend fun findMessagesDelegationsStubsByIds(messageIds: ListOfIds): HttpResponse<List<IcureStub>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "delegations")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageIds)
		}.wrap()

	override suspend fun listMessagesByTransportGuids(
		hcpId: String,
		transportGuids: ListOfIds,
	): HttpResponse<List<EncryptedMessage>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "byTransportGuid", "list")
				parameter("hcpId", hcpId)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(transportGuids)
		}.wrapList()

	override suspend fun listMessageIdsByDataOwnerPatientSentDate(
		dataOwnerId: String,
		startDate: Long?,
		endDate: Long?,
		descending: Boolean?,
		secretPatientKeys: ListOfIds,
	): HttpResponse<List<String>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "byDataOwnerPatientSentDate")
				parameter("dataOwnerId", dataOwnerId)
				parameter("startDate", startDate)
				parameter("endDate", endDate)
				parameter("descending", descending)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(secretPatientKeys)
		}.wrap()

	override suspend fun findMessages(
		startKey: String?,
		startDocumentId: String?,
		limit: Int?,
	): HttpResponse<PaginatedList<EncryptedMessage>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message")
				parameter("startKey", startKey)
				parameter("startDocumentId", startDocumentId)
				parameter("limit", limit)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrapPaginatedList()

	override suspend fun getChildrenMessages(messageId: String): HttpResponse<List<EncryptedMessage>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", messageId, "children")
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrapList()

	override suspend fun getMessagesChildren(parentIds: ListOfIds): HttpResponse<List<EncryptedMessage>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "children", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(parentIds)
		}.wrapList()

	override suspend fun listMessagesByInvoices(ids: ListOfIds): HttpResponse<List<EncryptedMessage>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "byInvoice")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(ids)
		}.wrapList()

	override suspend fun findMessagesByTransportGuid(
		transportGuid: String?,
		received: Boolean?,
		startKey: String?,
		startDocumentId: String?,
		limit: Int?,
		hcpId: String?,
	): HttpResponse<PaginatedList<EncryptedMessage>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "byTransportGuid")
				parameter("transportGuid", transportGuid)
				parameter("received", received)
				parameter("startKey", startKey)
				parameter("startDocumentId", startDocumentId)
				parameter("limit", limit)
				parameter("hcpId", hcpId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrapPaginatedList()

	override suspend fun findMessagesByTransportGuidSentDate(
		transportGuid: String,
		from: Long,
		to: Long,
		startKey: String?,
		startDocumentId: String?,
		limit: Int?,
		hcpId: String?,
	): HttpResponse<PaginatedList<EncryptedMessage>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "byTransportGuidSentDate")
				parameter("transportGuid", transportGuid)
				parameter("from", from)
				parameter("to", to)
				parameter("startKey", startKey)
				parameter("startDocumentId", startDocumentId)
				parameter("limit", limit)
				parameter("hcpId", hcpId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrapPaginatedList()

	override suspend fun findMessagesByToAddress(
		toAddress: String,
		startKey: String?,
		startDocumentId: String?,
		limit: Int?,
		reverse: Boolean?,
		hcpId: String?,
	): HttpResponse<PaginatedList<EncryptedMessage>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "byToAddress")
				parameter("toAddress", toAddress)
				parameter("startKey", startKey)
				parameter("startDocumentId", startDocumentId)
				parameter("limit", limit)
				parameter("reverse", reverse)
				parameter("hcpId", hcpId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrapPaginatedList()

	override suspend fun findMessagesByFromAddress(
		fromAddress: String,
		startKey: String?,
		startDocumentId: String?,
		limit: Int?,
		hcpId: String?,
	): HttpResponse<PaginatedList<EncryptedMessage>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "byFromAddress")
				parameter("fromAddress", fromAddress)
				parameter("startKey", startKey)
				parameter("startDocumentId", startDocumentId)
				parameter("limit", limit)
				parameter("hcpId", hcpId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrapPaginatedList()

	override suspend fun modifyMessage(messageDto: EncryptedMessage): HttpResponse<EncryptedMessage> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageDto)
		}.wrap()

	override suspend fun modifyMessageWithNotifications(message: EntityWithNotifications<EncryptedMessage>): HttpResponse<EncryptedMessage> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(message)
		}.wrap()

	override suspend fun modifyMessages(messageDtos: List<EncryptedMessage>): HttpResponse<List<EncryptedMessage>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageDtos)
		}.wrap()

	override suspend fun modifyMessagesWithNotifications(
		messages: List<EntityWithNotifications<EncryptedMessage>>,
	): HttpResponse<List<EncryptedMessage>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messages)
		}.wrap()

	override suspend fun setMessagesStatusBits(
		status: Int,
		messageIds: ListOfIds,
	): HttpResponse<List<EncryptedMessage>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "status", "$status")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageIds)
		}.wrap()

	override suspend fun setMessagesReadStatus(`data`: MessagesReadStatusUpdate): HttpResponse<List<EncryptedMessage>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "readstatus")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(data)
		}.wrap()

	override suspend fun setMessagesStatusBitsWithNotifications(
		status: Int,
		request: BulkRequestWithNotifications<ListOfIds>,
	): HttpResponse<List<EncryptedMessage>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "status", "$status")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun setMessagesReadStatusWithNotifications(
		request: BulkRequestWithNotifications<MessagesReadStatusUpdate>,
	): HttpResponse<List<EncryptedMessage>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "readstatus")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun bulkShare(request: BulkShareOrUpdateMetadataParams): HttpResponse<List<EntityBulkShareResult<EncryptedMessage>>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "bulkSharedMetadataUpdate")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun bulkShareWithNotifications(
		bulkShare: BulkShareWithNotifications,
	): HttpResponse<List<EntityBulkShareResult<EncryptedMessage>>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "bulkSharedMetadataUpdate")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(bulkShare)
		}.wrap()

	override suspend fun bulkShareMinimal(request: BulkShareOrUpdateMetadataParams): HttpResponse<List<EntityBulkShareResult<Nothing>>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "bulkSharedMetadataUpdateMinimal")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun bulkShareMinimalWithNotifications(
		bulkShare: BulkShareWithNotifications,
	): HttpResponse<List<EntityBulkShareResult<Nothing>>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "bulkSharedMetadataUpdateMinimal")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(bulkShare)
		}.wrap()

	override suspend fun filterMessagesBy(
		startDocumentId: String?,
		limit: Int?,
		filterChain: FilterChain<Message>,
	): HttpResponse<PaginatedList<EncryptedMessage>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "filter")
				parameter("startDocumentId", startDocumentId)
				parameter("limit", limit)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBodyWithSerializer(FilterChainSerializer(MessageAbstractFilterSerializer), filterChain)
		}.wrapPaginatedList()

	override suspend fun matchMessagesBy(filter: AbstractFilter<Message>): HttpResponse<List<String>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "match")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBodyWithSerializer(MessageAbstractFilterSerializer, filter)
		}.wrap()

	override suspend fun getConflictingEntitiesIds(): HttpResponse<List<String>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "conflicts")
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun getConflictsForEntity(entityId: String): HttpResponse<List<EncryptedMessage>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "conflicts", "of")
				parameter("entityId", entityId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrapList()

	override suspend fun declareConflictWinner(
		request: ConflictResolutionRequest<EncryptedMessage>,
	): HttpResponse<ConflictResolutionResult<EncryptedMessage>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "conflicts", "winner")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun autoSolveConflicts(
		entityIds: List<String>,
		strategy: ConflictResolutionStrategy?,
	): HttpResponse<List<MergeResult>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "conflicts", "solve")
				parameter("strategy", strategy?.dtoSerialName)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(entityIds)
		}.wrap()

	override suspend fun matchMessagesByCustomFilter(filter: CustomFilter): HttpResponse<PaginatedList<IdWithValue>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "matchByCustom")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(filter)
		}.wrap()

	// endregion

	// region cloud endpoints

	override suspend fun getMessageInGroup(
		groupId: String,
		messageId: String,
	): HttpResponse<EncryptedMessage> =
		get(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, messageId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun getMessagesInGroup(
		groupId: String,
		messageIds: ListOfIds,
	): HttpResponse<List<EncryptedMessage>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "byIds")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageIds)
		}.wrapList()

	override suspend fun createMessageInTopic(messageDto: EncryptedMessage): HttpResponse<EncryptedMessage> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "topic")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageDto)
		}.wrap()

	override suspend fun createMessageInTopicWithNotifications(
		message: EntityWithNotifications<EncryptedMessage>,
	): HttpResponse<EncryptedMessage> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "topic")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(message)
		}.wrap()

	override suspend fun createMessageInGroup(
		groupId: String,
		messageDto: EncryptedMessage,
	): HttpResponse<EncryptedMessage> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageDto)
		}.wrap()

	override suspend fun createMessageInGroupWithNotifications(
		groupId: String,
		message: EntityWithNotifications<EncryptedMessage>,
	): HttpResponse<EncryptedMessage> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "inGroup", groupId)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(message)
		}.wrap()

	override suspend fun createMessagesInGroup(
		groupId: String,
		messageDtos: List<EncryptedMessage>,
	): HttpResponse<List<EncryptedMessage>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageDtos)
		}.wrap()

	override suspend fun createMessagesInGroupWithNotifications(
		groupId: String,
		messages: List<EntityWithNotifications<EncryptedMessage>>,
	): HttpResponse<List<EncryptedMessage>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "inGroup", groupId, "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messages)
		}.wrap()

	override suspend fun modifyMessageInGroup(
		groupId: String,
		messageDto: EncryptedMessage,
	): HttpResponse<EncryptedMessage> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageDto)
		}.wrap()

	override suspend fun modifyMessageInGroupWithNotifications(
		groupId: String,
		message: EntityWithNotifications<EncryptedMessage>,
	): HttpResponse<EncryptedMessage> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "inGroup", groupId)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(message)
		}.wrap()

	override suspend fun modifyMessagesInGroup(
		groupId: String,
		messageDtos: List<EncryptedMessage>,
	): HttpResponse<List<EncryptedMessage>> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageDtos)
		}.wrap()

	override suspend fun modifyMessagesInGroupWithNotifications(
		groupId: String,
		messages: List<EntityWithNotifications<EncryptedMessage>>,
	): HttpResponse<List<EncryptedMessage>> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "inGroup", groupId, "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messages)
		}.wrap()

	override suspend fun deleteMessagesInGroup(
		groupId: String,
		messageIds: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "delete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageIds)
		}.wrap()

	override suspend fun deleteMessagesInGroupWithNotifications(
		groupId: String,
		messages: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<DocIdentifier>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "inGroup", groupId, "delete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messages)
		}.wrap()

	override suspend fun deleteMessageInGroup(
		groupId: String,
		messageId: String,
		rev: String,
	): HttpResponse<DocIdentifier> =
		delete(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, messageId)
				parameter("rev", rev)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun deleteMessageInGroupWithNotifications(
		groupId: String,
		message: EntityWithNotifications<IdWithRev>,
	): HttpResponse<DocIdentifier> =
		post(
			authProvider,
			groupId,
		) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "inGroup", groupId, "delete")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(message)
		}.wrap()

	override suspend fun undeleteMessageInGroup(
		groupId: String,
		messageId: String,
		rev: String,
	): HttpResponse<EncryptedMessage> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "undelete", messageId)
				parameter("rev", rev)
			}
			contentType(Application.Json)
			accept(Application.Json)
		}.wrap()

	override suspend fun undeleteMessageInGroupWithNotifications(
		groupId: String,
		message: EntityWithNotifications<IdWithRev>,
	): HttpResponse<EncryptedMessage> =
		post(
			authProvider,
			groupId,
		) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "inGroup", groupId, "undelete")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(message)
		}.wrap()

	override suspend fun undeleteMessagesInGroupWithNotifications(
		groupId: String,
		messages: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<EncryptedMessage>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "inGroup", groupId, "undelete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messages)
		}.wrap()

	override suspend fun undeleteMessagesInGroup(
		groupId: String,
		messageIds: ListOfIdsAndRev,
	): HttpResponse<List<EncryptedMessage>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "undelete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageIds)
		}.wrap()

	override suspend fun purgeMessageInGroup(
		groupId: String,
		messageId: String,
		rev: String,
	): HttpResponse<DocIdentifier> =
		delete(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "purge", messageId)
				parameter("rev", rev)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun purgeMessagesInGroup(
		groupId: String,
		messageIds: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "purge", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(messageIds)
		}.wrap()

	override suspend fun matchMessagesBy(
		groupId: String,
		filter: AbstractFilter<Message>,
	): HttpResponse<List<String>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "match")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBodyWithSerializer(MessageAbstractFilterSerializer, filter)
		}.wrap()

	override suspend fun bulkShare(
		request: BulkShareOrUpdateMetadataParams,
		groupId: String,
	): HttpResponse<List<EntityBulkShareResult<EncryptedMessage>>> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "bulkSharedMetadataUpdate")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun bulkShareInGroupWithNotifications(
		groupId: String,
		bulkShare: BulkShareWithNotifications,
	): HttpResponse<List<EntityBulkShareResult<EncryptedMessage>>> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "withNotifications", "inGroup", groupId, "bulkSharedMetadataUpdate")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(bulkShare)
		}.wrap()

	override suspend fun getConflictingEntitiesIdsInGroup(groupId: String): HttpResponse<List<String>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "conflicts")
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun getConflictsForEntityInGroup(
		groupId: String,
		entityId: String,
	): HttpResponse<List<EncryptedMessage>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "conflicts", "of")
				parameter("entityId", entityId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrapList()

	override suspend fun declareConflictWinnerInGroup(
		groupId: String,
		request: ConflictResolutionRequest<EncryptedMessage>,
	): HttpResponse<ConflictResolutionResult<EncryptedMessage>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "conflicts", "winner")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun autoSolveConflictsInGroup(
		groupId: String,
		entityIds: List<String>,
		strategy: ConflictResolutionStrategy?,
	): HttpResponse<List<MergeResult>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "conflicts", "solve")
				parameter("strategy", strategy?.dtoSerialName)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(entityIds)
		}.wrap()

	override suspend fun matchMessagesByCustomFilterInGroup(
		groupId: String,
		filter: CustomFilter,
	): HttpResponse<PaginatedList<IdWithValue>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "message", "inGroup", groupId, "matchByCustom")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(filter)
		}.wrap()

	// endregion
}
