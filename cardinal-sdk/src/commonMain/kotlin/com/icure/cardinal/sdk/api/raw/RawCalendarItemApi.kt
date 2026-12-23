package com.icure.cardinal.sdk.api.raw

import com.icure.cardinal.sdk.model.CalendarItem
import com.icure.cardinal.sdk.model.CalendarItemOccupancy
import com.icure.cardinal.sdk.model.EncryptedCalendarItem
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
public interface RawCalendarItemApi {
	// region common endpoints

	suspend fun getCalendarItems(
		startDocumentId: String? = null,
		limit: Int? = null,
	): HttpResponse<PaginatedList<EncryptedCalendarItem>>

	suspend fun createCalendarItem(calendarItemDto: EncryptedCalendarItem): HttpResponse<EncryptedCalendarItem>

	public suspend fun createCalendarItemWithNotifications(
		calendarItem: EntityWithNotifications<EncryptedCalendarItem>,
	): HttpResponse<EncryptedCalendarItem>

	suspend fun createCalendarItems(calendarItemDtos: List<EncryptedCalendarItem>): HttpResponse<List<EncryptedCalendarItem>>

	public suspend fun createCalendarItemsWithNotifications(
		calendarItems: List<EntityWithNotifications<EncryptedCalendarItem>>,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun deleteCalendarItems(calendarItemIds: ListOfIds): HttpResponse<List<DocIdentifier>>

	public suspend fun deleteCalendarItemsWithNotifications(
		calendarItems: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<DocIdentifier>>

	suspend fun deleteCalendarItemsWithRev(calendarItemIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>>

	suspend fun deleteCalendarItem(
		calendarItemId: String,
		rev: String? = null,
	): HttpResponse<DocIdentifier>

	public suspend fun deleteCalendarItemWithNotifications(calendarItem: EntityWithNotifications<IdWithRev>): HttpResponse<DocIdentifier>

	suspend fun undeleteCalendarItem(
		calendarItemId: String,
		rev: String,
	): HttpResponse<EncryptedCalendarItem>

	public suspend fun undeleteCalendarItemWithNotifications(
		calendarItem: EntityWithNotifications<IdWithRev>,
	): HttpResponse<EncryptedCalendarItem>

	suspend fun undeleteCalendarItems(calendarItemIds: ListOfIdsAndRev): HttpResponse<List<EncryptedCalendarItem>>

	public suspend fun undeleteCalendarItemsWithNotifications(
		calendarItems: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun purgeCalendarItem(
		calendarItemId: String,
		rev: String,
	): HttpResponse<DocIdentifier>

	suspend fun purgeCalendarItems(calendarItemIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>>

	suspend fun getCalendarItem(calendarItemId: String): HttpResponse<EncryptedCalendarItem>

	suspend fun modifyCalendarItem(calendarItemDto: EncryptedCalendarItem): HttpResponse<EncryptedCalendarItem>

	public suspend fun modifyCalendarItemWithNotifications(
		calendarItem: EntityWithNotifications<EncryptedCalendarItem>,
	): HttpResponse<EncryptedCalendarItem>

	suspend fun modifyCalendarItems(calendarItemDtos: List<EncryptedCalendarItem>): HttpResponse<List<EncryptedCalendarItem>>

	public suspend fun modifyCalendarItemsWithNotifications(
		calendarItems: List<EntityWithNotifications<EncryptedCalendarItem>>,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun getCalendarItemsByPeriodAndHcPartyId(
		startDate: Long,
		endDate: Long,
		hcPartyId: String,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun getCalendarsByPeriodAndAgendaId(
		startDate: Long,
		endDate: Long,
		agendaId: String,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun getCalendarItemsOccupancyByPeriodAndHcPartyId(
		startDate: Long,
		endDate: Long,
		hcPartyId: String,
		extensionInDays: Int? = null,
	): HttpResponse<List<CalendarItemOccupancy>>

	suspend fun getCalendarItemsOccupancyByPeriodAndAgendaId(
		startDate: Long,
		endDate: Long,
		agendaId: String,
		extensionInDays: Int? = null,
	): HttpResponse<List<CalendarItemOccupancy>>

	suspend fun getCalendarItemsWithIds(calendarItemIds: ListOfIds): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun listCalendarItemsByHCPartyPatientForeignKeys(
		hcPartyId: String,
		secretFKeys: String,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun listCalendarItemsByHCPartyPatientForeignKeys(
		hcPartyId: String,
		secretPatientKeys: List<String>,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun findCalendarItemsByHCPartyPatientForeignKeys(
		hcPartyId: String,
		secretFKeys: String,
		startKey: String? = null,
		startDocumentId: String? = null,
		limit: Int,
	): HttpResponse<PaginatedList<EncryptedCalendarItem>>

	suspend fun findCalendarItemsByHCPartyPatientForeignKeys(
		hcPartyId: String,
		secretPatientKeys: List<String>,
		startKey: String? = null,
		startDocumentId: String? = null,
		limit: Int,
	): HttpResponse<PaginatedList<EncryptedCalendarItem>>

	suspend fun findCalendarItemIdsByDataOwnerPatientStartTime(
		dataOwnerId: String,
		startDate: Long? = null,
		endDate: Long? = null,
		descending: Boolean? = null,
		secretPatientKeys: ListOfIds,
	): HttpResponse<List<String>>

	suspend fun findCalendarItemsDelegationsStubsByHCPartyPatientForeignKeys(
		hcPartyId: String,
		secretPatientKeys: List<String>,
	): HttpResponse<List<IcureStub>>

	suspend fun findCalendarItemsDelegationsStubsByIds(calendarItemIds: ListOfIds): HttpResponse<List<IcureStub>>

	suspend fun findCalendarItemsByRecurrenceId(
		recurrenceId: String,
		startKey: String? = null,
		startDocumentId: String? = null,
		limit: Int? = null,
	): HttpResponse<PaginatedList<EncryptedCalendarItem>>

	suspend fun matchCalendarItemsBy(filter: AbstractFilter<CalendarItem>): HttpResponse<List<String>>

	suspend fun bulkShare(request: BulkShareOrUpdateMetadataParams): HttpResponse<List<EntityBulkShareResult<EncryptedCalendarItem>>>

	suspend fun bulkShareWithNotifications(
		bulkShare: BulkShareWithNotifications,
	): HttpResponse<List<EntityBulkShareResult<EncryptedCalendarItem>>>

	suspend fun bulkShareMinimal(request: BulkShareOrUpdateMetadataParams): HttpResponse<List<EntityBulkShareResult<Nothing>>>

	suspend fun bulkShareMinimalWithNotifications(bulkShare: BulkShareWithNotifications): HttpResponse<List<EntityBulkShareResult<Nothing>>>

	suspend fun getConflictingEntitiesIds(): HttpResponse<List<String>>

	suspend fun getConflictsForEntity(entityId: String): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun declareConflictWinner(
		request: ConflictResolutionRequest<EncryptedCalendarItem>,
	): HttpResponse<ConflictResolutionResult<EncryptedCalendarItem>>

	suspend fun autoSolveConflicts(
		entityIds: List<String>,
		strategy: ConflictResolutionStrategy?,
	): HttpResponse<List<MergeResult>>

	suspend fun matchCalendarItemByCustomFilter(filter: CustomFilter): HttpResponse<PaginatedList<IdWithValue>>
	// endregion

	// region cloud endpoints

	suspend fun createCalendarItemInGroup(
		groupId: String,
		calendarItemDto: EncryptedCalendarItem,
	): HttpResponse<EncryptedCalendarItem>

	suspend fun createCalendarItemInGroupWithNotifications(
		groupId: String,
		calendarItem: EntityWithNotifications<EncryptedCalendarItem>,
	): HttpResponse<EncryptedCalendarItem>

	suspend fun createCalendarItemsInGroup(
		groupId: String,
		calendarItemDtos: List<EncryptedCalendarItem>,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun createCalendarItemsInGroupWithNotifications(
		groupId: String,
		calendarItems: List<EntityWithNotifications<EncryptedCalendarItem>>,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun modifyCalendarItemInGroup(
		groupId: String,
		calendarItemDto: EncryptedCalendarItem,
	): HttpResponse<EncryptedCalendarItem>

	suspend fun modifyCalendarItemInGroupWithNotifications(
		groupId: String,
		calendarItem: EntityWithNotifications<EncryptedCalendarItem>,
	): HttpResponse<EncryptedCalendarItem>

	suspend fun modifyCalendarItemsInGroup(
		groupId: String,
		calendarItemDtos: List<EncryptedCalendarItem>,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun modifyCalendarItemsInGroupWithNotifications(
		groupId: String,
		calendarItems: List<EntityWithNotifications<EncryptedCalendarItem>>,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun getCalendarItemInGroup(
		groupId: String,
		calendarItemId: String,
	): HttpResponse<EncryptedCalendarItem>

	suspend fun getCalendarItemsInGroup(
		groupId: String,
		calendarItemIds: ListOfIds,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun getCalendarItemsOccupancyByPeriodAndHcPartyIdInGroup(
		groupId: String,
		startDate: Long,
		endDate: Long,
		hcPartyId: String,
		extensionInDays: Int? = null,
	): HttpResponse<List<CalendarItemOccupancy>>

	suspend fun getCalendarItemsOccupancyByPeriodAndAgendaIdInGroup(
		groupId: String,
		startDate: Long,
		endDate: Long,
		agendaId: String,
		extensionInDays: Int? = null,
	): HttpResponse<List<CalendarItemOccupancy>>

	suspend fun deleteCalendarItemsInGroup(
		groupId: String,
		calendarItemIdsAndRevs: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>>

	suspend fun deleteCalendarItemInGroup(
		groupId: String,
		calendarItemId: String,
		rev: String,
	): HttpResponse<DocIdentifier>

	suspend fun deleteCalendarItemInGroupWithNotifications(
		groupId: String,
		calendarItem: EntityWithNotifications<IdWithRev>,
	): HttpResponse<DocIdentifier>

	suspend fun deleteCalendarItemsInGroupWithNotifications(
		groupId: String,
		calendarItems: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<DocIdentifier>>

	suspend fun undeleteCalendarItemsInGroup(
		groupId: String,
		calendarItemIdsAndRevs: ListOfIdsAndRev,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun undeleteCalendarItemInGroup(
		groupId: String,
		calendarItemId: String,
		rev: String,
	): HttpResponse<EncryptedCalendarItem>

	suspend fun undeleteCalendarItemInGroupWithNotifications(
		groupId: String,
		calendarItem: EntityWithNotifications<IdWithRev>,
	): HttpResponse<EncryptedCalendarItem>

	suspend fun undeleteCalendarItemsInGroupWithNotifications(
		groupId: String,
		calendarItems: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun purgeCalendarItemsInGroup(
		groupId: String,
		calendarItemIdsAndRevs: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>>

	suspend fun purgeCalendarItemInGroup(
		groupId: String,
		calendarItemId: String,
		rev: String,
	): HttpResponse<DocIdentifier>

	suspend fun matchCalendarItemsInGroupBy(
		filter: AbstractFilter<CalendarItem>,
		groupId: String,
	): HttpResponse<List<String>>

	suspend fun bulkShare(
		request: BulkShareOrUpdateMetadataParams,
		groupId: String,
	): HttpResponse<List<EntityBulkShareResult<EncryptedCalendarItem>>>

	suspend fun bulkShareInGroupWithNotifications(
		groupId: String,
		bulkShare: BulkShareWithNotifications,
	): HttpResponse<List<EntityBulkShareResult<EncryptedCalendarItem>>>

	suspend fun safeBook(calendarItemDto: EncryptedCalendarItem): HttpResponse<EncryptedCalendarItem>

	suspend fun safeBookBulk(calendarItemDtos: List<EncryptedCalendarItem>): HttpResponse<List<EncryptedCalendarItem>>

	public suspend fun safeBookWithNotifications(
		calendarItem: EntityWithNotifications<EncryptedCalendarItem>,
	): HttpResponse<EncryptedCalendarItem>

	public suspend fun safeBookBulkWithNotifications(
		calendarItems: List<EntityWithNotifications<EncryptedCalendarItem>>,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun getConflictingEntitiesIdsInGroup(groupId: String): HttpResponse<List<String>>

	suspend fun getConflictsForEntityInGroup(
		groupId: String,
		entityId: String,
	): HttpResponse<List<EncryptedCalendarItem>>

	suspend fun declareConflictWinnerInGroup(
		groupId: String,
		request: ConflictResolutionRequest<EncryptedCalendarItem>,
	): HttpResponse<ConflictResolutionResult<EncryptedCalendarItem>>

	suspend fun autoSolveConflictsInGroup(
		groupId: String,
		entityIds: List<String>,
		strategy: ConflictResolutionStrategy?,
	): HttpResponse<List<MergeResult>>

	suspend fun matchCalendarItemsByCustomFilterInGroup(
		groupId: String,
		filter: CustomFilter,
	): HttpResponse<PaginatedList<IdWithValue>>
	// endregion
}
