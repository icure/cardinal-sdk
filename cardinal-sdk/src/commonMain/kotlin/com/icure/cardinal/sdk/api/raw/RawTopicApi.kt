package com.icure.cardinal.sdk.api.raw

import com.icure.cardinal.sdk.model.EncryptedTopic
import com.icure.cardinal.sdk.model.IdWithRev
import com.icure.cardinal.sdk.model.ListOfIds
import com.icure.cardinal.sdk.model.ListOfIdsAndRev
import com.icure.cardinal.sdk.model.PaginatedList
import com.icure.cardinal.sdk.model.Topic
import com.icure.cardinal.sdk.model.conflicts.ConflictResolutionRequest
import com.icure.cardinal.sdk.model.conflicts.ConflictResolutionResult
import com.icure.cardinal.sdk.model.conflicts.ConflictResolutionStrategy
import com.icure.cardinal.sdk.model.conflicts.MergeResult
import com.icure.cardinal.sdk.model.couchdb.DocIdentifier
import com.icure.cardinal.sdk.model.dao.IdWithValue
import com.icure.cardinal.sdk.model.filter.AbstractFilter
import com.icure.cardinal.sdk.model.filter.CustomFilter
import com.icure.cardinal.sdk.model.filter.chain.FilterChain
import com.icure.cardinal.sdk.model.notification.BulkShareWithNotifications
import com.icure.cardinal.sdk.model.notification.EntityWithNotifications
import com.icure.cardinal.sdk.model.notification.RequestWithNotifications
import com.icure.cardinal.sdk.model.requests.BulkShareOrUpdateMetadataParams
import com.icure.cardinal.sdk.model.requests.EntityBulkShareResult
import com.icure.cardinal.sdk.model.requests.topic.AddParticipant
import com.icure.cardinal.sdk.model.requests.topic.RemoveParticipant
import com.icure.utils.InternalIcureApi
import kotlin.Int
import kotlin.String
import kotlin.collections.List

// WARNING: This class is auto-generated. If you change it manually, your changes will be lost.
// If you want to change the way this class is generated, see [this repo](https://github.com/icure/sdk-codegen).
@InternalIcureApi
public interface RawTopicApi {
	// region cloud endpoints

	suspend fun createTopicWithNotifications(topic: EntityWithNotifications<EncryptedTopic>): HttpResponse<EncryptedTopic>

	suspend fun modifyTopicWithNotifications(topic: EntityWithNotifications<EncryptedTopic>): HttpResponse<EncryptedTopic>

	public suspend fun createTopicsWithNotifications(topics: List<EntityWithNotifications<EncryptedTopic>>): HttpResponse<List<EncryptedTopic>>

	public suspend fun modifyTopicsWithNotifications(topics: List<EntityWithNotifications<EncryptedTopic>>): HttpResponse<List<EncryptedTopic>>

	suspend fun getTopic(topicId: String): HttpResponse<EncryptedTopic>

	suspend fun getTopics(topicIds: ListOfIds): HttpResponse<List<EncryptedTopic>>

	suspend fun getTopicInGroup(
		groupId: String,
		topicId: String,
	): HttpResponse<EncryptedTopic>

	suspend fun getTopicsInGroup(
		groupId: String,
		topicIds: ListOfIds,
	): HttpResponse<List<EncryptedTopic>>

	suspend fun createTopic(ft: EncryptedTopic): HttpResponse<EncryptedTopic>

	suspend fun createTopics(topicDtos: List<EncryptedTopic>): HttpResponse<List<EncryptedTopic>>

	suspend fun createTopicInGroup(
		groupId: String,
		topicDto: EncryptedTopic,
	): HttpResponse<EncryptedTopic>

	suspend fun createTopicInGroupWithNotifications(
		groupId: String,
		topic: EntityWithNotifications<EncryptedTopic>,
	): HttpResponse<EncryptedTopic>

	suspend fun createTopicsInGroup(
		groupId: String,
		topicDtos: List<EncryptedTopic>,
	): HttpResponse<List<EncryptedTopic>>

	suspend fun createTopicsInGroupWithNotifications(
		groupId: String,
		topics: List<EntityWithNotifications<EncryptedTopic>>,
	): HttpResponse<List<EncryptedTopic>>

	suspend fun modifyTopic(topicDto: EncryptedTopic): HttpResponse<EncryptedTopic>

	suspend fun modifyTopics(topicDtos: List<EncryptedTopic>): HttpResponse<List<EncryptedTopic>>

	suspend fun modifyTopicInGroup(
		groupId: String,
		topicDto: EncryptedTopic,
	): HttpResponse<EncryptedTopic>

	suspend fun modifyTopicInGroupWithNotifications(
		groupId: String,
		topic: EntityWithNotifications<EncryptedTopic>,
	): HttpResponse<EncryptedTopic>

	suspend fun modifyTopicsInGroup(
		groupId: String,
		topicDtos: List<EncryptedTopic>,
	): HttpResponse<List<EncryptedTopic>>

	suspend fun modifyTopicsInGroupWithNotifications(
		groupId: String,
		topics: List<EntityWithNotifications<EncryptedTopic>>,
	): HttpResponse<List<EncryptedTopic>>

	suspend fun deleteTopics(topicIds: ListOfIds): HttpResponse<List<DocIdentifier>>

	suspend fun deleteTopicsWithRev(topicIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>>

	suspend fun deleteTopic(
		topicId: String,
		rev: String? = null,
	): HttpResponse<DocIdentifier>

	suspend fun deleteTopicWithNotifications(topic: EntityWithNotifications<IdWithRev>): HttpResponse<DocIdentifier>

	suspend fun deleteTopicsWithNotifications(topics: List<EntityWithNotifications<IdWithRev>>): HttpResponse<List<DocIdentifier>>

	suspend fun deleteTopicInGroup(
		groupId: String,
		topicId: String,
		rev: String,
	): HttpResponse<DocIdentifier>

	suspend fun deleteTopicsInGroup(
		groupId: String,
		topicIds: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>>

	suspend fun deleteTopicInGroupWithNotifications(
		groupId: String,
		topic: EntityWithNotifications<IdWithRev>,
	): HttpResponse<DocIdentifier>

	suspend fun deleteTopicsInGroupWithNotifications(
		groupId: String,
		topics: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<DocIdentifier>>

	suspend fun undeleteTopic(
		topicId: String,
		rev: String,
	): HttpResponse<EncryptedTopic>

	suspend fun undeleteTopics(topicIds: ListOfIdsAndRev): HttpResponse<List<EncryptedTopic>>

	suspend fun undeleteTopicWithNotifications(topic: EntityWithNotifications<IdWithRev>): HttpResponse<EncryptedTopic>

	public suspend fun undeleteTopicsWithNotifications(topics: List<EntityWithNotifications<IdWithRev>>): HttpResponse<List<EncryptedTopic>>

	suspend fun undeleteTopicInGroup(
		groupId: String,
		topicId: String,
		rev: String,
	): HttpResponse<EncryptedTopic>

	suspend fun undeleteTopicsInGroup(
		groupId: String,
		topicIds: ListOfIdsAndRev,
	): HttpResponse<List<EncryptedTopic>>

	suspend fun undeleteTopicInGroupWithNotifications(
		groupId: String,
		topic: EntityWithNotifications<IdWithRev>,
	): HttpResponse<EncryptedTopic>

	suspend fun undeleteTopicsInGroupWithNotifications(
		groupId: String,
		topics: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<EncryptedTopic>>

	suspend fun purgeTopic(
		topicId: String,
		rev: String,
	): HttpResponse<DocIdentifier>

	suspend fun purgeTopics(topicIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>>

	suspend fun purgeTopicInGroup(
		groupId: String,
		topicId: String,
		rev: String,
	): HttpResponse<DocIdentifier>

	suspend fun purgeTopicsInGroup(
		groupId: String,
		topicIds: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>>

	suspend fun bulkShare(request: BulkShareOrUpdateMetadataParams): HttpResponse<List<EntityBulkShareResult<EncryptedTopic>>>

	suspend fun bulkShare(
		request: BulkShareOrUpdateMetadataParams,
		groupId: String,
	): HttpResponse<List<EntityBulkShareResult<EncryptedTopic>>>

	suspend fun bulkShareWithNotifications(bulkShare: BulkShareWithNotifications): HttpResponse<List<EntityBulkShareResult<EncryptedTopic>>>

	suspend fun bulkShareInGroupWithNotifications(
		groupId: String,
		bulkShare: BulkShareWithNotifications,
	): HttpResponse<List<EntityBulkShareResult<EncryptedTopic>>>

	suspend fun filterTopicsBy(
		startDocumentId: String? = null,
		limit: Int? = null,
		filterChain: FilterChain<Topic>,
	): HttpResponse<PaginatedList<EncryptedTopic>>

	suspend fun matchTopicsBy(filter: AbstractFilter<Topic>): HttpResponse<List<String>>

	suspend fun matchTopicsBy(
		groupId: String,
		filter: AbstractFilter<Topic>,
	): HttpResponse<List<String>>

	suspend fun addParticipant(
		topicId: String,
		request: AddParticipant,
	): HttpResponse<EncryptedTopic>

	suspend fun removeParticipant(
		topicId: String,
		request: RemoveParticipant,
	): HttpResponse<EncryptedTopic>

	suspend fun addParticipantWithNotifications(
		topicId: String,
		request: RequestWithNotifications<AddParticipant>,
	): HttpResponse<EncryptedTopic>

	suspend fun removeParticipantWithNotifications(
		topicId: String,
		request: RequestWithNotifications<RemoveParticipant>,
	): HttpResponse<EncryptedTopic>

	suspend fun getConflictingEntitiesIds(): HttpResponse<List<String>>

	suspend fun getConflictsForEntity(entityId: String): HttpResponse<List<EncryptedTopic>>

	suspend fun declareConflictWinner(
		request: ConflictResolutionRequest<EncryptedTopic>,
	): HttpResponse<ConflictResolutionResult<EncryptedTopic>>

	suspend fun autoSolveConflicts(
		entityIds: List<String>,
		strategy: ConflictResolutionStrategy?,
	): HttpResponse<List<MergeResult>>

	suspend fun getConflictingEntitiesIdsInGroup(groupId: String): HttpResponse<List<String>>

	suspend fun getConflictsForEntityInGroup(
		groupId: String,
		entityId: String,
	): HttpResponse<List<EncryptedTopic>>

	suspend fun declareConflictWinnerInGroup(
		groupId: String,
		request: ConflictResolutionRequest<EncryptedTopic>,
	): HttpResponse<ConflictResolutionResult<EncryptedTopic>>

	suspend fun autoSolveConflictsInGroup(
		groupId: String,
		entityIds: List<String>,
		strategy: ConflictResolutionStrategy?,
	): HttpResponse<List<MergeResult>>

	suspend fun matchTopicsByCustomFilter(filter: CustomFilter): HttpResponse<PaginatedList<IdWithValue>>

	suspend fun matchTopicsByCustomFilterInGroup(
		groupId: String,
		filter: CustomFilter,
	): HttpResponse<PaginatedList<IdWithValue>>
	// endregion
}
