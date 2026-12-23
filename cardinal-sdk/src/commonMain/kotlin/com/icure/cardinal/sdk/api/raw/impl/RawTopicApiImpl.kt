package com.icure.cardinal.sdk.api.raw.`impl`

import com.icure.cardinal.sdk.api.raw.BaseRawApi
import com.icure.cardinal.sdk.api.raw.HttpResponse
import com.icure.cardinal.sdk.api.raw.RawApiConfig
import com.icure.cardinal.sdk.api.raw.RawTopicApi
import com.icure.cardinal.sdk.api.raw.wrap
import com.icure.cardinal.sdk.auth.services.AuthProvider
import com.icure.cardinal.sdk.crypto.AccessControlKeysHeadersProvider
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
import com.icure.cardinal.sdk.serialization.FilterChainSerializer
import com.icure.cardinal.sdk.serialization.TopicAbstractFilterSerializer
import com.icure.utils.InternalIcureApi
import io.ktor.client.request.accept
import io.ktor.client.request.parameter
import io.ktor.client.request.setBody
import io.ktor.http.ContentType.Application
import io.ktor.http.appendPathSegments
import io.ktor.http.contentType
import io.ktor.http.takeFrom
import io.ktor.util.date.GMTDate
import kotlin.Int
import kotlin.String
import kotlin.collections.List

// WARNING: This class is auto-generated. If you change it manually, your changes will be lost.
// If you want to change the way this class is generated, see [this repo](https://github.com/icure/sdk-codegen).
@InternalIcureApi
class RawTopicApiImpl(
	internal val apiUrl: String,
	private val authProvider: AuthProvider,
	private val accessControlKeysHeadersProvider: AccessControlKeysHeadersProvider?,
	rawApiConfig: RawApiConfig,
) : BaseRawApi(rawApiConfig),
	RawTopicApi {
	// region cloud endpoints

	override suspend fun createTopicWithNotifications(topic: EntityWithNotifications<EncryptedTopic>): HttpResponse<EncryptedTopic> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topic)
		}.wrap()

	override suspend fun modifyTopicWithNotifications(topic: EntityWithNotifications<EncryptedTopic>): HttpResponse<EncryptedTopic> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topic)
		}.wrap()

	override suspend fun createTopicsWithNotifications(
		topics: List<EntityWithNotifications<EncryptedTopic>>,
	): HttpResponse<List<EncryptedTopic>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topics)
		}.wrap()

	override suspend fun modifyTopicsWithNotifications(
		topics: List<EntityWithNotifications<EncryptedTopic>>,
	): HttpResponse<List<EncryptedTopic>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topics)
		}.wrap()

	override suspend fun getTopic(topicId: String): HttpResponse<EncryptedTopic> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", topicId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun getTopics(topicIds: ListOfIds): HttpResponse<List<EncryptedTopic>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "byIds")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicIds)
		}.wrapList()

	override suspend fun getTopicInGroup(
		groupId: String,
		topicId: String,
	): HttpResponse<EncryptedTopic> =
		get(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, topicId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun getTopicsInGroup(
		groupId: String,
		topicIds: ListOfIds,
	): HttpResponse<List<EncryptedTopic>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "byIds")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicIds)
		}.wrapList()

	override suspend fun createTopic(ft: EncryptedTopic): HttpResponse<EncryptedTopic> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(ft)
		}.wrap()

	override suspend fun createTopics(topicDtos: List<EncryptedTopic>): HttpResponse<List<EncryptedTopic>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicDtos)
		}.wrap()

	override suspend fun createTopicInGroup(
		groupId: String,
		topicDto: EncryptedTopic,
	): HttpResponse<EncryptedTopic> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicDto)
		}.wrap()

	override suspend fun createTopicInGroupWithNotifications(
		groupId: String,
		topic: EntityWithNotifications<EncryptedTopic>,
	): HttpResponse<EncryptedTopic> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "inGroup", groupId)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topic)
		}.wrap()

	override suspend fun createTopicsInGroup(
		groupId: String,
		topicDtos: List<EncryptedTopic>,
	): HttpResponse<List<EncryptedTopic>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicDtos)
		}.wrap()

	override suspend fun createTopicsInGroupWithNotifications(
		groupId: String,
		topics: List<EntityWithNotifications<EncryptedTopic>>,
	): HttpResponse<List<EncryptedTopic>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "inGroup", groupId, "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topics)
		}.wrap()

	override suspend fun modifyTopic(topicDto: EncryptedTopic): HttpResponse<EncryptedTopic> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicDto)
		}.wrap()

	override suspend fun modifyTopics(topicDtos: List<EncryptedTopic>): HttpResponse<List<EncryptedTopic>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicDtos)
		}.wrap()

	override suspend fun modifyTopicInGroup(
		groupId: String,
		topicDto: EncryptedTopic,
	): HttpResponse<EncryptedTopic> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicDto)
		}.wrap()

	override suspend fun modifyTopicInGroupWithNotifications(
		groupId: String,
		topic: EntityWithNotifications<EncryptedTopic>,
	): HttpResponse<EncryptedTopic> =
		put(
			authProvider,
			groupId,
		) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "inGroup", groupId)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topic)
		}.wrap()

	override suspend fun modifyTopicsInGroup(
		groupId: String,
		topicDtos: List<EncryptedTopic>,
	): HttpResponse<List<EncryptedTopic>> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicDtos)
		}.wrap()

	override suspend fun modifyTopicsInGroupWithNotifications(
		groupId: String,
		topics: List<EntityWithNotifications<EncryptedTopic>>,
	): HttpResponse<List<EncryptedTopic>> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "inGroup", groupId, "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topics)
		}.wrap()

	override suspend fun deleteTopics(topicIds: ListOfIds): HttpResponse<List<DocIdentifier>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "delete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicIds)
		}.wrap()

	override suspend fun deleteTopicsWithRev(topicIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "delete", "batch", "withrev")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicIds)
		}.wrap()

	override suspend fun deleteTopic(
		topicId: String,
		rev: String?,
	): HttpResponse<DocIdentifier> =
		delete(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", topicId)
				parameter("rev", rev)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun deleteTopicWithNotifications(topic: EntityWithNotifications<IdWithRev>): HttpResponse<DocIdentifier> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "delete")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topic)
		}.wrap()

	override suspend fun deleteTopicsWithNotifications(topics: List<EntityWithNotifications<IdWithRev>>): HttpResponse<List<DocIdentifier>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "delete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topics)
		}.wrap()

	override suspend fun deleteTopicInGroup(
		groupId: String,
		topicId: String,
		rev: String,
	): HttpResponse<DocIdentifier> =
		delete(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, topicId)
				parameter("rev", rev)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun deleteTopicsInGroup(
		groupId: String,
		topicIds: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "delete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicIds)
		}.wrap()

	override suspend fun deleteTopicInGroupWithNotifications(
		groupId: String,
		topic: EntityWithNotifications<IdWithRev>,
	): HttpResponse<DocIdentifier> =
		post(
			authProvider,
			groupId,
		) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "inGroup", groupId, "delete")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topic)
		}.wrap()

	override suspend fun deleteTopicsInGroupWithNotifications(
		groupId: String,
		topics: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<DocIdentifier>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "inGroup", groupId, "delete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topics)
		}.wrap()

	override suspend fun undeleteTopic(
		topicId: String,
		rev: String,
	): HttpResponse<EncryptedTopic> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "undelete", topicId)
				parameter("rev", rev)
			}
			contentType(Application.Json)
			accept(Application.Json)
		}.wrap()

	override suspend fun undeleteTopics(topicIds: ListOfIdsAndRev): HttpResponse<List<EncryptedTopic>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "undelete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicIds)
		}.wrap()

	override suspend fun undeleteTopicWithNotifications(topic: EntityWithNotifications<IdWithRev>): HttpResponse<EncryptedTopic> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "undelete")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topic)
		}.wrap()

	override suspend fun undeleteTopicsWithNotifications(
		topics: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<EncryptedTopic>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "undelete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topics)
		}.wrap()

	override suspend fun undeleteTopicInGroup(
		groupId: String,
		topicId: String,
		rev: String,
	): HttpResponse<EncryptedTopic> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "undelete", topicId)
				parameter("rev", rev)
			}
			contentType(Application.Json)
			accept(Application.Json)
		}.wrap()

	override suspend fun undeleteTopicsInGroup(
		groupId: String,
		topicIds: ListOfIdsAndRev,
	): HttpResponse<List<EncryptedTopic>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "undelete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicIds)
		}.wrap()

	override suspend fun undeleteTopicInGroupWithNotifications(
		groupId: String,
		topic: EntityWithNotifications<IdWithRev>,
	): HttpResponse<EncryptedTopic> =
		post(
			authProvider,
			groupId,
		) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "inGroup", groupId, "undelete")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topic)
		}.wrap()

	override suspend fun undeleteTopicsInGroupWithNotifications(
		groupId: String,
		topics: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<EncryptedTopic>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "inGroup", groupId, "undelete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topics)
		}.wrap()

	override suspend fun purgeTopic(
		topicId: String,
		rev: String,
	): HttpResponse<DocIdentifier> =
		delete(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "purge", topicId)
				parameter("rev", rev)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun purgeTopics(topicIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "purge", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicIds)
		}.wrap()

	override suspend fun purgeTopicInGroup(
		groupId: String,
		topicId: String,
		rev: String,
	): HttpResponse<DocIdentifier> =
		delete(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "purge", topicId)
				parameter("rev", rev)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun purgeTopicsInGroup(
		groupId: String,
		topicIds: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "purge", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(topicIds)
		}.wrap()

	override suspend fun bulkShare(request: BulkShareOrUpdateMetadataParams): HttpResponse<List<EntityBulkShareResult<EncryptedTopic>>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "bulkSharedMetadataUpdate")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun bulkShare(
		request: BulkShareOrUpdateMetadataParams,
		groupId: String,
	): HttpResponse<List<EntityBulkShareResult<EncryptedTopic>>> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "bulkSharedMetadataUpdate")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun bulkShareWithNotifications(
		bulkShare: BulkShareWithNotifications,
	): HttpResponse<List<EntityBulkShareResult<EncryptedTopic>>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "bulkSharedMetadataUpdate")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(bulkShare)
		}.wrap()

	override suspend fun bulkShareInGroupWithNotifications(
		groupId: String,
		bulkShare: BulkShareWithNotifications,
	): HttpResponse<List<EntityBulkShareResult<EncryptedTopic>>> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", "inGroup", groupId, "bulkSharedMetadataUpdate")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(bulkShare)
		}.wrap()

	override suspend fun filterTopicsBy(
		startDocumentId: String?,
		limit: Int?,
		filterChain: FilterChain<Topic>,
	): HttpResponse<PaginatedList<EncryptedTopic>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "filter")
				parameter("startDocumentId", startDocumentId)
				parameter("limit", limit)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBodyWithSerializer(FilterChainSerializer(TopicAbstractFilterSerializer), filterChain)
		}.wrapPaginatedList()

	override suspend fun matchTopicsBy(filter: AbstractFilter<Topic>): HttpResponse<List<String>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "match")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBodyWithSerializer(TopicAbstractFilterSerializer, filter)
		}.wrap()

	override suspend fun matchTopicsBy(
		groupId: String,
		filter: AbstractFilter<Topic>,
	): HttpResponse<List<String>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "match")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBodyWithSerializer(TopicAbstractFilterSerializer, filter)
		}.wrap()

	override suspend fun addParticipant(
		topicId: String,
		request: AddParticipant,
	): HttpResponse<EncryptedTopic> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", topicId, "addParticipant")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun removeParticipant(
		topicId: String,
		request: RemoveParticipant,
	): HttpResponse<EncryptedTopic> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", topicId, "removeParticipant")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun addParticipantWithNotifications(
		topicId: String,
		request: RequestWithNotifications<AddParticipant>,
	): HttpResponse<EncryptedTopic> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", topicId, "addParticipant")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun removeParticipantWithNotifications(
		topicId: String,
		request: RequestWithNotifications<RemoveParticipant>,
	): HttpResponse<EncryptedTopic> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "withNotifications", topicId, "removeParticipant")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun getConflictingEntitiesIds(): HttpResponse<List<String>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "conflicts")
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun getConflictsForEntity(entityId: String): HttpResponse<List<EncryptedTopic>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "conflicts", "of")
				parameter("entityId", entityId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrapList()

	override suspend fun declareConflictWinner(
		request: ConflictResolutionRequest<EncryptedTopic>,
	): HttpResponse<ConflictResolutionResult<EncryptedTopic>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "conflicts", "winner")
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
				appendPathSegments("rest", "v2", "topic", "conflicts", "solve")
				parameter("strategy", strategy?.dtoSerialName)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(entityIds)
		}.wrap()

	override suspend fun getConflictingEntitiesIdsInGroup(groupId: String): HttpResponse<List<String>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "conflicts")
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun getConflictsForEntityInGroup(
		groupId: String,
		entityId: String,
	): HttpResponse<List<EncryptedTopic>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "conflicts", "of")
				parameter("entityId", entityId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrapList()

	override suspend fun declareConflictWinnerInGroup(
		groupId: String,
		request: ConflictResolutionRequest<EncryptedTopic>,
	): HttpResponse<ConflictResolutionResult<EncryptedTopic>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "conflicts", "winner")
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
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "conflicts", "solve")
				parameter("strategy", strategy?.dtoSerialName)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(entityIds)
		}.wrap()

	override suspend fun matchTopicsByCustomFilter(filter: CustomFilter): HttpResponse<PaginatedList<IdWithValue>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "matchByCustom")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(filter)
		}.wrap()

	override suspend fun matchTopicsByCustomFilterInGroup(
		groupId: String,
		filter: CustomFilter,
	): HttpResponse<PaginatedList<IdWithValue>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "topic", "inGroup", groupId, "matchByCustom")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(filter)
		}.wrap()

	// endregion
}
