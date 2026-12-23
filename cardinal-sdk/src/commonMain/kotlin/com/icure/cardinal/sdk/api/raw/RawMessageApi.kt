package com.icure.cardinal.sdk.api.raw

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
import com.icure.utils.InternalIcureApi
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.Nothing
import kotlin.String
import kotlin.collections.List

// WARNING: This class is auto-generated. If you change it manually, your changes will be lost.
// If you want to change the way this class is generated, see [this repo](https://github.com/icure/sdk-codegen).
@InternalIcureApi
public interface RawMessageApi {
	// region common endpoints

	suspend fun createMessage(messageDto: EncryptedMessage): HttpResponse<EncryptedMessage>

	public suspend fun createMessageWithNotifications(message: EntityWithNotifications<EncryptedMessage>): HttpResponse<EncryptedMessage>

	suspend fun createMessages(messageDtos: List<EncryptedMessage>): HttpResponse<List<EncryptedMessage>>

	public suspend fun createMessagesWithNotifications(
		messages: List<EntityWithNotifications<EncryptedMessage>>,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun deleteMessages(messageIds: ListOfIds): HttpResponse<List<DocIdentifier>>

	public suspend fun deleteMessagesWithNotifications(messages: List<EntityWithNotifications<IdWithRev>>): HttpResponse<List<DocIdentifier>>

	suspend fun deleteMessagesWithRev(messageIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>>

	suspend fun deleteMessage(
		messageId: String,
		rev: String? = null,
	): HttpResponse<DocIdentifier>

	suspend fun deleteMessageWithNotifications(message: EntityWithNotifications<IdWithRev>): HttpResponse<DocIdentifier>

	suspend fun undeleteMessage(
		messageId: String,
		rev: String,
	): HttpResponse<EncryptedMessage>

	suspend fun undeleteMessageWithNotifications(message: EntityWithNotifications<IdWithRev>): HttpResponse<EncryptedMessage>

	suspend fun undeleteMessages(messageIds: ListOfIdsAndRev): HttpResponse<List<EncryptedMessage>>

	public suspend fun undeleteMessagesWithNotifications(
		messages: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun purgeMessage(
		messageId: String,
		rev: String,
	): HttpResponse<DocIdentifier>

	suspend fun purgeMessages(messageIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>>

	suspend fun getMessage(messageId: String): HttpResponse<EncryptedMessage>

	suspend fun getMessages(messageIds: ListOfIds): HttpResponse<List<EncryptedMessage>>

	suspend fun findMessagesDelegationsStubsByIds(messageIds: ListOfIds): HttpResponse<List<IcureStub>>

	suspend fun listMessagesByTransportGuids(
		hcpId: String,
		transportGuids: ListOfIds,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun listMessageIdsByDataOwnerPatientSentDate(
		dataOwnerId: String,
		startDate: Long? = null,
		endDate: Long? = null,
		descending: Boolean? = null,
		secretPatientKeys: ListOfIds,
	): HttpResponse<List<String>>

	suspend fun findMessages(
		startKey: String? = null,
		startDocumentId: String? = null,
		limit: Int? = null,
	): HttpResponse<PaginatedList<EncryptedMessage>>

	suspend fun getChildrenMessages(messageId: String): HttpResponse<List<EncryptedMessage>>

	suspend fun getMessagesChildren(parentIds: ListOfIds): HttpResponse<List<EncryptedMessage>>

	suspend fun listMessagesByInvoices(ids: ListOfIds): HttpResponse<List<EncryptedMessage>>

	suspend fun findMessagesByTransportGuid(
		transportGuid: String? = null,
		received: Boolean? = null,
		startKey: String? = null,
		startDocumentId: String? = null,
		limit: Int? = null,
		hcpId: String? = null,
	): HttpResponse<PaginatedList<EncryptedMessage>>

	suspend fun findMessagesByTransportGuidSentDate(
		transportGuid: String,
		from: Long,
		to: Long,
		startKey: String? = null,
		startDocumentId: String? = null,
		limit: Int? = null,
		hcpId: String? = null,
	): HttpResponse<PaginatedList<EncryptedMessage>>

	suspend fun findMessagesByToAddress(
		toAddress: String,
		startKey: String? = null,
		startDocumentId: String? = null,
		limit: Int? = null,
		reverse: Boolean? = null,
		hcpId: String? = null,
	): HttpResponse<PaginatedList<EncryptedMessage>>

	suspend fun findMessagesByFromAddress(
		fromAddress: String,
		startKey: String? = null,
		startDocumentId: String? = null,
		limit: Int? = null,
		hcpId: String? = null,
	): HttpResponse<PaginatedList<EncryptedMessage>>

	suspend fun modifyMessage(messageDto: EncryptedMessage): HttpResponse<EncryptedMessage>

	public suspend fun modifyMessageWithNotifications(message: EntityWithNotifications<EncryptedMessage>): HttpResponse<EncryptedMessage>

	suspend fun modifyMessages(messageDtos: List<EncryptedMessage>): HttpResponse<List<EncryptedMessage>>

	public suspend fun modifyMessagesWithNotifications(
		messages: List<EntityWithNotifications<EncryptedMessage>>,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun setMessagesStatusBits(
		status: Int,
		messageIds: ListOfIds,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun setMessagesReadStatus(`data`: MessagesReadStatusUpdate): HttpResponse<List<EncryptedMessage>>

	suspend fun setMessagesStatusBitsWithNotifications(
		status: Int,
		request: BulkRequestWithNotifications<ListOfIds>,
	): HttpResponse<List<EncryptedMessage>>

	public suspend fun setMessagesReadStatusWithNotifications(
		request: BulkRequestWithNotifications<MessagesReadStatusUpdate>,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun bulkShare(request: BulkShareOrUpdateMetadataParams): HttpResponse<List<EntityBulkShareResult<EncryptedMessage>>>

	suspend fun bulkShareWithNotifications(bulkShare: BulkShareWithNotifications): HttpResponse<List<EntityBulkShareResult<EncryptedMessage>>>

	suspend fun bulkShareMinimal(request: BulkShareOrUpdateMetadataParams): HttpResponse<List<EntityBulkShareResult<Nothing>>>

	suspend fun bulkShareMinimalWithNotifications(bulkShare: BulkShareWithNotifications): HttpResponse<List<EntityBulkShareResult<Nothing>>>

	suspend fun filterMessagesBy(
		startDocumentId: String? = null,
		limit: Int? = null,
		filterChain: FilterChain<Message>,
	): HttpResponse<PaginatedList<EncryptedMessage>>

	suspend fun matchMessagesBy(filter: AbstractFilter<Message>): HttpResponse<List<String>>

	suspend fun getConflictingEntitiesIds(): HttpResponse<List<String>>

	suspend fun getConflictsForEntity(entityId: String): HttpResponse<List<EncryptedMessage>>

	suspend fun declareConflictWinner(
		request: ConflictResolutionRequest<EncryptedMessage>,
	): HttpResponse<ConflictResolutionResult<EncryptedMessage>>

	suspend fun autoSolveConflicts(
		entityIds: List<String>,
		strategy: ConflictResolutionStrategy?,
	): HttpResponse<List<MergeResult>>

	suspend fun matchMessagesByCustomFilter(filter: CustomFilter): HttpResponse<PaginatedList<IdWithValue>>
	// endregion

	// region cloud endpoints

	suspend fun getMessageInGroup(
		groupId: String,
		messageId: String,
	): HttpResponse<EncryptedMessage>

	suspend fun getMessagesInGroup(
		groupId: String,
		messageIds: ListOfIds,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun createMessageInTopic(messageDto: EncryptedMessage): HttpResponse<EncryptedMessage>

	public suspend fun createMessageInTopicWithNotifications(
		message: EntityWithNotifications<EncryptedMessage>,
	): HttpResponse<EncryptedMessage>

	suspend fun createMessageInGroup(
		groupId: String,
		messageDto: EncryptedMessage,
	): HttpResponse<EncryptedMessage>

	suspend fun createMessageInGroupWithNotifications(
		groupId: String,
		message: EntityWithNotifications<EncryptedMessage>,
	): HttpResponse<EncryptedMessage>

	suspend fun createMessagesInGroup(
		groupId: String,
		messageDtos: List<EncryptedMessage>,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun createMessagesInGroupWithNotifications(
		groupId: String,
		messages: List<EntityWithNotifications<EncryptedMessage>>,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun modifyMessageInGroup(
		groupId: String,
		messageDto: EncryptedMessage,
	): HttpResponse<EncryptedMessage>

	suspend fun modifyMessageInGroupWithNotifications(
		groupId: String,
		message: EntityWithNotifications<EncryptedMessage>,
	): HttpResponse<EncryptedMessage>

	suspend fun modifyMessagesInGroup(
		groupId: String,
		messageDtos: List<EncryptedMessage>,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun modifyMessagesInGroupWithNotifications(
		groupId: String,
		messages: List<EntityWithNotifications<EncryptedMessage>>,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun deleteMessagesInGroup(
		groupId: String,
		messageIds: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>>

	suspend fun deleteMessagesInGroupWithNotifications(
		groupId: String,
		messages: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<DocIdentifier>>

	suspend fun deleteMessageInGroup(
		groupId: String,
		messageId: String,
		rev: String,
	): HttpResponse<DocIdentifier>

	suspend fun deleteMessageInGroupWithNotifications(
		groupId: String,
		message: EntityWithNotifications<IdWithRev>,
	): HttpResponse<DocIdentifier>

	suspend fun undeleteMessageInGroup(
		groupId: String,
		messageId: String,
		rev: String,
	): HttpResponse<EncryptedMessage>

	suspend fun undeleteMessageInGroupWithNotifications(
		groupId: String,
		message: EntityWithNotifications<IdWithRev>,
	): HttpResponse<EncryptedMessage>

	suspend fun undeleteMessagesInGroupWithNotifications(
		groupId: String,
		messages: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun undeleteMessagesInGroup(
		groupId: String,
		messageIds: ListOfIdsAndRev,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun purgeMessageInGroup(
		groupId: String,
		messageId: String,
		rev: String,
	): HttpResponse<DocIdentifier>

	suspend fun purgeMessagesInGroup(
		groupId: String,
		messageIds: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>>

	suspend fun matchMessagesBy(
		groupId: String,
		filter: AbstractFilter<Message>,
	): HttpResponse<List<String>>

	suspend fun bulkShare(
		request: BulkShareOrUpdateMetadataParams,
		groupId: String,
	): HttpResponse<List<EntityBulkShareResult<EncryptedMessage>>>

	suspend fun bulkShareInGroupWithNotifications(
		groupId: String,
		bulkShare: BulkShareWithNotifications,
	): HttpResponse<List<EntityBulkShareResult<EncryptedMessage>>>

	suspend fun getConflictingEntitiesIdsInGroup(groupId: String): HttpResponse<List<String>>

	suspend fun getConflictsForEntityInGroup(
		groupId: String,
		entityId: String,
	): HttpResponse<List<EncryptedMessage>>

	suspend fun declareConflictWinnerInGroup(
		groupId: String,
		request: ConflictResolutionRequest<EncryptedMessage>,
	): HttpResponse<ConflictResolutionResult<EncryptedMessage>>

	suspend fun autoSolveConflictsInGroup(
		groupId: String,
		entityIds: List<String>,
		strategy: ConflictResolutionStrategy?,
	): HttpResponse<List<MergeResult>>

	suspend fun matchMessagesByCustomFilterInGroup(
		groupId: String,
		filter: CustomFilter,
	): HttpResponse<PaginatedList<IdWithValue>>
	// endregion
}
