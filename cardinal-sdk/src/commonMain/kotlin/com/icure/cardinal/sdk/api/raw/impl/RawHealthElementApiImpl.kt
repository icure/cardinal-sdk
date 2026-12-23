package com.icure.cardinal.sdk.api.raw.`impl`

import com.icure.cardinal.sdk.api.raw.BaseRawApi
import com.icure.cardinal.sdk.api.raw.HttpResponse
import com.icure.cardinal.sdk.api.raw.RawApiConfig
import com.icure.cardinal.sdk.api.raw.RawHealthElementApi
import com.icure.cardinal.sdk.api.raw.wrap
import com.icure.cardinal.sdk.auth.services.AuthProvider
import com.icure.cardinal.sdk.crypto.AccessControlKeysHeadersProvider
import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.cardinal.sdk.model.EncryptedHealthElement
import com.icure.cardinal.sdk.model.HealthElement
import com.icure.cardinal.sdk.model.IcureStub
import com.icure.cardinal.sdk.model.IdWithRev
import com.icure.cardinal.sdk.model.ListOfIds
import com.icure.cardinal.sdk.model.ListOfIdsAndRev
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
import com.icure.cardinal.sdk.model.notification.BulkShareWithNotifications
import com.icure.cardinal.sdk.model.notification.EntityWithNotifications
import com.icure.cardinal.sdk.model.requests.BulkShareOrUpdateMetadataParams
import com.icure.cardinal.sdk.model.requests.EntityBulkShareResult
import com.icure.cardinal.sdk.serialization.FilterChainSerializer
import com.icure.cardinal.sdk.serialization.HealthElementAbstractFilterSerializer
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
class RawHealthElementApiImpl(
	internal val apiUrl: String,
	private val authProvider: AuthProvider,
	private val accessControlKeysHeadersProvider: AccessControlKeysHeadersProvider?,
	rawApiConfig: RawApiConfig,
) : BaseRawApi(rawApiConfig),
	RawHealthElementApi {
	override suspend fun getAccessControlKeysHeaderValues(groupId: String?): List<String>? =
		accessControlKeysHeadersProvider?.getAccessControlKeysHeadersFor(groupId, EntityWithEncryptionMetadataTypeName.Builtin.HealthElement)

	// region common endpoints

	override suspend fun createHealthElement(c: EncryptedHealthElement): HttpResponse<EncryptedHealthElement> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(c)
		}.wrap()

	override suspend fun createHealthElementWithNotifications(
		healthElement: EntityWithNotifications<EncryptedHealthElement>,
	): HttpResponse<EncryptedHealthElement> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElement)
		}.wrap()

	override suspend fun getHealthElement(healthElementId: String): HttpResponse<EncryptedHealthElement> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", healthElementId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun getHealthElements(healthElementIds: ListOfIds): HttpResponse<List<EncryptedHealthElement>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "byIds")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementIds)
		}.wrapList()

	override suspend fun listHealthElementIdsByDataOwnerPatientOpeningDate(
		dataOwnerId: String,
		startDate: Long?,
		endDate: Long?,
		descending: Boolean?,
		secretPatientKeys: ListOfIds,
	): HttpResponse<List<String>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "byDataOwnerPatientOpeningDate")
				parameter("dataOwnerId", dataOwnerId)
				parameter("startDate", startDate)
				parameter("endDate", endDate)
				parameter("descending", descending)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(secretPatientKeys)
		}.wrap()

	override suspend fun listHealthElementsDelegationsStubById(healthElementIds: ListOfIds): HttpResponse<List<IcureStub>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "delegations")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementIds)
		}.wrap()

	override suspend fun deleteHealthElements(healthElementIds: ListOfIds): HttpResponse<List<DocIdentifier>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "delete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementIds)
		}.wrap()

	override suspend fun deleteHealthElementsWithNotifications(
		healthElements: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<DocIdentifier>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "delete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElements)
		}.wrap()

	override suspend fun deleteHealthElementsWithRev(healthElementIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "delete", "batch", "withrev")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementIds)
		}.wrap()

	override suspend fun deleteHealthElement(
		healthElementId: String,
		rev: String?,
	): HttpResponse<DocIdentifier> =
		delete(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", healthElementId)
				parameter("rev", rev)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun deleteHealthElementWithNotifications(
		healthElement: EntityWithNotifications<IdWithRev>,
	): HttpResponse<DocIdentifier> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "delete")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElement)
		}.wrap()

	override suspend fun undeleteHealthElement(
		healthElementId: String,
		rev: String,
	): HttpResponse<EncryptedHealthElement> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "undelete", healthElementId)
				parameter("rev", rev)
			}
			contentType(Application.Json)
			accept(Application.Json)
		}.wrap()

	override suspend fun undeleteHealthElementWithNotifications(
		healthElement: EntityWithNotifications<IdWithRev>,
	): HttpResponse<EncryptedHealthElement> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "undelete")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElement)
		}.wrap()

	override suspend fun undeleteHealthElements(healthElementIds: ListOfIdsAndRev): HttpResponse<List<EncryptedHealthElement>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "undelete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementIds)
		}.wrap()

	override suspend fun undeleteHealthElementsWithNotifications(
		healthElements: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<EncryptedHealthElement>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "undelete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElements)
		}.wrap()

	override suspend fun purgeHealthElement(
		healthElementId: String,
		rev: String,
	): HttpResponse<DocIdentifier> =
		delete(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "purge", healthElementId)
				parameter("rev", rev)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun purgeHealthElements(healthElementIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "purge", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementIds)
		}.wrap()

	override suspend fun modifyHealthElement(healthElementDto: EncryptedHealthElement): HttpResponse<EncryptedHealthElement> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementDto)
		}.wrap()

	override suspend fun modifyHealthElementWithNotifications(
		healthElement: EntityWithNotifications<EncryptedHealthElement>,
	): HttpResponse<EncryptedHealthElement> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElement)
		}.wrap()

	override suspend fun modifyHealthElements(healthElementDtos: List<EncryptedHealthElement>): HttpResponse<List<EncryptedHealthElement>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementDtos)
		}.wrap()

	override suspend fun modifyHealthElementsWithNotifications(
		healthElements: List<EntityWithNotifications<EncryptedHealthElement>>,
	): HttpResponse<List<EncryptedHealthElement>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElements)
		}.wrap()

	override suspend fun createHealthElements(healthElementDtos: List<EncryptedHealthElement>): HttpResponse<List<EncryptedHealthElement>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementDtos)
		}.wrap()

	override suspend fun createHealthElementsWithNotifications(
		healthElements: List<EntityWithNotifications<EncryptedHealthElement>>,
	): HttpResponse<List<EncryptedHealthElement>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElements)
		}.wrap()

	override suspend fun filterHealthElementsBy(
		startDocumentId: String?,
		limit: Int?,
		filterChain: FilterChain<HealthElement>,
	): HttpResponse<PaginatedList<EncryptedHealthElement>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "filter")
				parameter("startDocumentId", startDocumentId)
				parameter("limit", limit)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBodyWithSerializer(FilterChainSerializer(HealthElementAbstractFilterSerializer), filterChain)
		}.wrapPaginatedList()

	override suspend fun bulkShare(
		request: BulkShareOrUpdateMetadataParams,
	): HttpResponse<List<EntityBulkShareResult<EncryptedHealthElement>>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "bulkSharedMetadataUpdate")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun bulkShareWithNotifications(
		bulkShare: BulkShareWithNotifications,
	): HttpResponse<List<EntityBulkShareResult<EncryptedHealthElement>>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "bulkSharedMetadataUpdate")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(bulkShare)
		}.wrap()

	override suspend fun matchHealthElementsBy(filter: AbstractFilter<HealthElement>): HttpResponse<List<String>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "match")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBodyWithSerializer(HealthElementAbstractFilterSerializer, filter)
		}.wrap()

	override suspend fun bulkShareMinimal(request: BulkShareOrUpdateMetadataParams): HttpResponse<List<EntityBulkShareResult<Nothing>>> =
		put(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "bulkSharedMetadataUpdateMinimal")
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
				appendPathSegments("rest", "v2", "helement", "withNotifications", "bulkSharedMetadataUpdateMinimal")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(bulkShare)
		}.wrap()

	override suspend fun getConflictingEntitiesIds(): HttpResponse<List<String>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "conflicts")
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun getConflictsForEntity(entityId: String): HttpResponse<List<EncryptedHealthElement>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "conflicts", "of")
				parameter("entityId", entityId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrapList()

	override suspend fun declareConflictWinner(
		request: ConflictResolutionRequest<EncryptedHealthElement>,
	): HttpResponse<ConflictResolutionResult<EncryptedHealthElement>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "conflicts", "winner")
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
				appendPathSegments("rest", "v2", "helement", "conflicts", "solve")
				parameter("strategy", strategy?.dtoSerialName)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(entityIds)
		}.wrap()

	override suspend fun matchHealthElementsByCustomFilter(filter: CustomFilter): HttpResponse<PaginatedList<IdWithValue>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "matchByCustom")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(filter)
		}.wrap()

	// endregion

	// region cloud endpoints

	override suspend fun createHealthElementInGroup(
		groupId: String,
		healthElementDto: EncryptedHealthElement,
	): HttpResponse<EncryptedHealthElement> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementDto)
		}.wrap()

	override suspend fun createHealthElementsInGroup(
		groupId: String,
		healthElementDtos: List<EncryptedHealthElement>,
	): HttpResponse<List<EncryptedHealthElement>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementDtos)
		}.wrap()

	override suspend fun createHealthElementInGroupWithNotifications(
		groupId: String,
		healthElement: EntityWithNotifications<EncryptedHealthElement>,
	): HttpResponse<EncryptedHealthElement> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "inGroup", groupId)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElement)
		}.wrap()

	override suspend fun createHealthElementsInGroupWithNotifications(
		groupId: String,
		healthElements: List<EntityWithNotifications<EncryptedHealthElement>>,
	): HttpResponse<List<EncryptedHealthElement>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "inGroup", groupId, "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElements)
		}.wrap()

	override suspend fun modifyHealthElementInGroup(
		groupId: String,
		healthElementDto: EncryptedHealthElement,
	): HttpResponse<EncryptedHealthElement> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementDto)
		}.wrap()

	override suspend fun modifyHealthElementsInGroup(
		groupId: String,
		healthElementDtos: List<EncryptedHealthElement>,
	): HttpResponse<List<EncryptedHealthElement>> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementDtos)
		}.wrap()

	override suspend fun modifyHealthElementInGroupWithNotifications(
		groupId: String,
		healthElement: EntityWithNotifications<EncryptedHealthElement>,
	): HttpResponse<EncryptedHealthElement> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "inGroup", groupId)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElement)
		}.wrap()

	override suspend fun modifyHealthElementsInGroupWithNotifications(
		groupId: String,
		healthElements: List<EntityWithNotifications<EncryptedHealthElement>>,
	): HttpResponse<List<EncryptedHealthElement>> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "inGroup", groupId, "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElements)
		}.wrap()

	override suspend fun getHealthElementInGroup(
		groupId: String,
		healthElementId: String,
	): HttpResponse<EncryptedHealthElement> =
		get(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, healthElementId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun getHealthElementsInGroup(
		groupId: String,
		healthElementIds: ListOfIds,
	): HttpResponse<List<EncryptedHealthElement>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "byIds")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementIds)
		}.wrapList()

	override suspend fun deleteHealthElementInGroup(
		groupId: String,
		healthElementId: String,
		rev: String,
	): HttpResponse<DocIdentifier> =
		delete(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, healthElementId)
				parameter("rev", rev)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun deleteHealthElementsInGroup(
		groupId: String,
		healthElementIds: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "delete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementIds)
		}.wrap()

	override suspend fun deleteHealthElementInGroupWithNotifications(
		groupId: String,
		healthElement: EntityWithNotifications<IdWithRev>,
	): HttpResponse<DocIdentifier> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "inGroup", groupId, "delete")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElement)
		}.wrap()

	override suspend fun deleteHealthElementsInGroupWithNotifications(
		groupId: String,
		healthElements: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<DocIdentifier>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "inGroup", groupId, "delete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElements)
		}.wrap()

	override suspend fun undeleteHealthElementInGroup(
		groupId: String,
		healthElementId: String,
		rev: String,
	): HttpResponse<EncryptedHealthElement> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "undelete", healthElementId)
				parameter("rev", rev)
			}
			contentType(Application.Json)
			accept(Application.Json)
		}.wrap()

	override suspend fun undeleteHealthElementsInGroup(
		groupId: String,
		healthElementIds: ListOfIdsAndRev,
	): HttpResponse<List<EncryptedHealthElement>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "undelete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementIds)
		}.wrap()

	override suspend fun undeleteHealthElementInGroupWithNotifications(
		groupId: String,
		healthElement: EntityWithNotifications<IdWithRev>,
	): HttpResponse<EncryptedHealthElement> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "inGroup", groupId, "undelete")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElement)
		}.wrap()

	override suspend fun undeleteHealthElementsInGroupWithNotifications(
		groupId: String,
		healthElements: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<EncryptedHealthElement>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "inGroup", groupId, "undelete", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElements)
		}.wrap()

	override suspend fun purgeHealthElementInGroup(
		groupId: String,
		healthElementId: String,
		rev: String,
	): HttpResponse<DocIdentifier> =
		delete(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "purge", healthElementId)
				parameter("rev", rev)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun purgeHealthElementsInGroup(
		groupId: String,
		healthElementIds: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "purge", "batch")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(healthElementIds)
		}.wrap()

	override suspend fun bulkShare(
		request: BulkShareOrUpdateMetadataParams,
		groupId: String,
	): HttpResponse<List<EntityBulkShareResult<EncryptedHealthElement>>> =
		put(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "bulkSharedMetadataUpdate")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(request)
		}.wrap()

	override suspend fun bulkShareInGroupWithNotifications(
		groupId: String,
		bulkShare: BulkShareWithNotifications,
	): HttpResponse<List<EntityBulkShareResult<EncryptedHealthElement>>> =
		put(
			authProvider,
			groupId,
		) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "withNotifications", "inGroup", groupId, "bulkSharedMetadataUpdate")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(bulkShare)
		}.wrap()

	override suspend fun matchHealthElementsInGroupBy(
		filter: AbstractFilter<HealthElement>,
		groupId: String,
	): HttpResponse<List<String>> =
		post(authProvider, groupId) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "match")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBodyWithSerializer(HealthElementAbstractFilterSerializer, filter)
		}.wrap()

	override suspend fun getConflictingEntitiesIdsInGroup(groupId: String): HttpResponse<List<String>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "conflicts")
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrap()

	override suspend fun getConflictsForEntityInGroup(
		groupId: String,
		entityId: String,
	): HttpResponse<List<EncryptedHealthElement>> =
		get(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "conflicts", "of")
				parameter("entityId", entityId)
				parameter("ts", GMTDate().timestamp)
			}
			accept(Application.Json)
		}.wrapList()

	override suspend fun declareConflictWinnerInGroup(
		groupId: String,
		request: ConflictResolutionRequest<EncryptedHealthElement>,
	): HttpResponse<ConflictResolutionResult<EncryptedHealthElement>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "conflicts", "winner")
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
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "conflicts", "solve")
				parameter("strategy", strategy?.dtoSerialName)
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(entityIds)
		}.wrap()

	override suspend fun matchHealthElementsByCustomFilterInGroup(
		groupId: String,
		filter: CustomFilter,
	): HttpResponse<PaginatedList<IdWithValue>> =
		post(authProvider) {
			url {
				takeFrom(apiUrl)
				appendPathSegments("rest", "v2", "helement", "inGroup", groupId, "matchByCustom")
			}
			contentType(Application.Json)
			accept(Application.Json)
			setBody(filter)
		}.wrap()

	// endregion
}
