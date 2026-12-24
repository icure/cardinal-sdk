// auto-generated file
@file:JsQualifier("api")

package com.icure.cardinal.sdk.js.api

import com.icure.cardinal.sdk.js.crypto.entities.EntityAccessInformationJs
import com.icure.cardinal.sdk.js.filters.BaseFilterOptionsJs
import com.icure.cardinal.sdk.js.filters.BaseSortableFilterOptionsJs
import com.icure.cardinal.sdk.js.model.CalendarItemJs
import com.icure.cardinal.sdk.js.model.CalendarItemOccupancyJs
import com.icure.cardinal.sdk.js.model.EncryptedCalendarItemJs
import com.icure.cardinal.sdk.js.model.GroupScopedJs
import com.icure.cardinal.sdk.js.model.StoredDocumentIdentifierJs
import com.icure.cardinal.sdk.js.utils.pagination.PaginatedListIteratorJs
import kotlin.Array
import kotlin.Double
import kotlin.String
import kotlin.Unit
import kotlin.js.JsName
import kotlin.js.JsQualifier
import kotlin.js.Promise

@JsName("CalendarItemBasicInGroupApi")
public external interface CalendarItemBasicInGroupApiJs {
	public fun matchCalendarItemsBy(groupId: String, filter: BaseFilterOptionsJs<CalendarItemJs>):
			Promise<Array<String>>

	public fun matchCalendarItemsBySorted(groupId: String,
			filter: BaseSortableFilterOptionsJs<CalendarItemJs>): Promise<Array<String>>

	public fun filterCalendarItemsBy(groupId: String, filter: BaseFilterOptionsJs<CalendarItemJs>):
			Promise<PaginatedListIteratorJs<GroupScopedJs<EncryptedCalendarItemJs>>>

	public fun filterCalendarItemsBySorted(groupId: String,
			filter: BaseSortableFilterOptionsJs<CalendarItemJs>):
			Promise<PaginatedListIteratorJs<GroupScopedJs<EncryptedCalendarItemJs>>>

	public fun getCalendarItemsOccupancyByPeriodForSelf(
		groupId: String,
		startDate: Double,
		endDate: Double,
		extensionInDays: Double?,
	): Promise<Array<CalendarItemOccupancyJs>>

	public fun getCalendarItemsOccupancyByPeriodForHealthcareParty(
		groupId: String,
		startDate: Double,
		endDate: Double,
		hcPartyId: String,
		extensionInDays: Double?,
	): Promise<Array<CalendarItemOccupancyJs>>

	public fun getCalendarItemsOccupancyByPeriodAndAgendaId(
		groupId: String,
		startDate: Double,
		endDate: Double,
		agendaId: String,
		extensionInDays: Double?,
	): Promise<Array<CalendarItemOccupancyJs>>

	public fun deleteCalendarItemById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>,
			options: dynamic): Promise<GroupScopedJs<StoredDocumentIdentifierJs>>

	public fun deleteCalendarItemsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>,
			options: dynamic): Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>>

	public fun purgeCalendarItemById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>):
			Promise<Unit>

	public fun purgeCalendarItemsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>):
			Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>>

	public fun deleteCalendarItem(calendarItem: GroupScopedJs<CalendarItemJs>, options: dynamic):
			Promise<GroupScopedJs<StoredDocumentIdentifierJs>>

	public fun deleteCalendarItems(calendarItems: Array<GroupScopedJs<CalendarItemJs>>,
			options: dynamic): Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>>

	public fun purgeCalendarItem(calendarItem: GroupScopedJs<CalendarItemJs>): Promise<Unit>

	public fun purgeCalendarItems(calendarItems: Array<GroupScopedJs<CalendarItemJs>>):
			Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>>

	public fun getDataOwnersWithAccessTo(calendarItem: GroupScopedJs<CalendarItemJs>):
			Promise<EntityAccessInformationJs>

	public fun createCalendarItem(entity: GroupScopedJs<EncryptedCalendarItemJs>, options: dynamic):
			Promise<GroupScopedJs<EncryptedCalendarItemJs>>

	public fun createCalendarItems(entities: Array<GroupScopedJs<EncryptedCalendarItemJs>>,
			options: dynamic): Promise<Array<GroupScopedJs<EncryptedCalendarItemJs>>>

	public fun undeleteCalendarItemById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>,
			options: dynamic): Promise<GroupScopedJs<EncryptedCalendarItemJs>>

	public fun undeleteCalendarItemsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>,
			options: dynamic): Promise<Array<GroupScopedJs<EncryptedCalendarItemJs>>>

	public fun undeleteCalendarItem(calendarItem: GroupScopedJs<CalendarItemJs>, options: dynamic):
			Promise<GroupScopedJs<EncryptedCalendarItemJs>>

	public fun undeleteCalendarItems(calendarItems: Array<GroupScopedJs<EncryptedCalendarItemJs>>,
			options: dynamic): Promise<Array<GroupScopedJs<EncryptedCalendarItemJs>>>

	public fun modifyCalendarItem(entity: GroupScopedJs<EncryptedCalendarItemJs>, options: dynamic):
			Promise<GroupScopedJs<EncryptedCalendarItemJs>>

	public fun modifyCalendarItems(entities: Array<GroupScopedJs<EncryptedCalendarItemJs>>,
			options: dynamic): Promise<Array<GroupScopedJs<EncryptedCalendarItemJs>>>

	public fun getCalendarItem(groupId: String, entityId: String):
			Promise<GroupScopedJs<EncryptedCalendarItemJs>?>

	public fun getCalendarItems(groupId: String, entityIds: Array<String>):
			Promise<Array<GroupScopedJs<EncryptedCalendarItemJs>>>
}
