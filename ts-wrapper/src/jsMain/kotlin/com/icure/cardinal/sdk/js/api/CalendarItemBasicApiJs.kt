// auto-generated file
@file:JsQualifier("api")

package com.icure.cardinal.sdk.js.api

import com.icure.cardinal.sdk.js.crypto.entities.EntityAccessInformationJs
import com.icure.cardinal.sdk.js.filters.BaseFilterOptionsJs
import com.icure.cardinal.sdk.js.filters.BaseSortableFilterOptionsJs
import com.icure.cardinal.sdk.js.filters.FilterOptionsJs
import com.icure.cardinal.sdk.js.model.CalendarItemJs
import com.icure.cardinal.sdk.js.model.CalendarItemOccupancyJs
import com.icure.cardinal.sdk.js.model.EncryptedCalendarItemJs
import com.icure.cardinal.sdk.js.model.StoredDocumentIdentifierJs
import com.icure.cardinal.sdk.js.subscription.EntitySubscriptionJs
import com.icure.cardinal.sdk.js.utils.pagination.PaginatedListIteratorJs
import kotlin.Array
import kotlin.Double
import kotlin.String
import kotlin.Unit
import kotlin.js.JsName
import kotlin.js.JsQualifier
import kotlin.js.Promise

@JsName("CalendarItemBasicApi")
public external interface CalendarItemBasicApiJs {
	public val inGroup: CalendarItemBasicInGroupApiJs

	public fun matchCalendarItemsBy(filter: BaseFilterOptionsJs<CalendarItemJs>):
			Promise<Array<String>>

	public fun matchCalendarItemsBySorted(filter: BaseSortableFilterOptionsJs<CalendarItemJs>):
			Promise<Array<String>>

	public fun filterCalendarItemsBy(filter: BaseFilterOptionsJs<CalendarItemJs>):
			Promise<PaginatedListIteratorJs<EncryptedCalendarItemJs>>

	public fun filterCalendarItemsBySorted(filter: BaseSortableFilterOptionsJs<CalendarItemJs>):
			Promise<PaginatedListIteratorJs<EncryptedCalendarItemJs>>

	public fun getCalendarItemsOccupancyByPeriodForSelf(
		startDate: Double,
		endDate: Double,
		extensionInDays: Double?,
	): Promise<Array<CalendarItemOccupancyJs>>

	public fun getCalendarItemsOccupancyByPeriodForHealthcareParty(
		startDate: Double,
		endDate: Double,
		hcPartyId: String,
		extensionInDays: Double?,
	): Promise<Array<CalendarItemOccupancyJs>>

	public fun getCalendarItemsOccupancyByPeriodAndAgendaId(
		startDate: Double,
		endDate: Double,
		agendaId: String,
		extensionInDays: Double?,
	): Promise<Array<CalendarItemOccupancyJs>>

	public fun deleteCalendarItemById(
		entityId: String,
		rev: String,
		options: dynamic,
	): Promise<StoredDocumentIdentifierJs>

	public fun deleteCalendarItemsByIds(entityIds: Array<StoredDocumentIdentifierJs>,
			options: dynamic): Promise<Array<StoredDocumentIdentifierJs>>

	public fun purgeCalendarItemById(id: String, rev: String): Promise<Unit>

	public fun purgeCalendarItemsByIds(entityIds: Array<StoredDocumentIdentifierJs>):
			Promise<Array<StoredDocumentIdentifierJs>>

	public fun deleteCalendarItem(calendarItem: CalendarItemJs, options: dynamic):
			Promise<StoredDocumentIdentifierJs>

	public fun deleteCalendarItems(calendarItems: Array<CalendarItemJs>, options: dynamic):
			Promise<Array<StoredDocumentIdentifierJs>>

	public fun purgeCalendarItem(calendarItem: CalendarItemJs): Promise<Unit>

	public fun purgeCalendarItems(calendarItems: Array<CalendarItemJs>):
			Promise<Array<StoredDocumentIdentifierJs>>

	public fun getDataOwnersWithAccessTo(calendarItem: CalendarItemJs):
			Promise<EntityAccessInformationJs>

	public fun createCalendarItem(entity: EncryptedCalendarItemJs, options: dynamic):
			Promise<EncryptedCalendarItemJs>

	public fun createCalendarItems(entities: Array<EncryptedCalendarItemJs>, options: dynamic):
			Promise<Array<EncryptedCalendarItemJs>>

	public fun bookCalendarItemCheckingAvailability(entity: EncryptedCalendarItemJs, options: dynamic):
			Promise<EncryptedCalendarItemJs>

	public fun undeleteCalendarItemById(
		id: String,
		rev: String,
		options: dynamic,
	): Promise<EncryptedCalendarItemJs>

	public fun undeleteCalendarItemsByIds(entityIds: Array<StoredDocumentIdentifierJs>,
			options: dynamic): Promise<Array<EncryptedCalendarItemJs>>

	public fun undeleteCalendarItem(calendarItem: CalendarItemJs, options: dynamic):
			Promise<EncryptedCalendarItemJs>

	public fun undeleteCalendarItems(calendarItems: Array<CalendarItemJs>, options: dynamic):
			Promise<Array<EncryptedCalendarItemJs>>

	public fun modifyCalendarItem(entity: EncryptedCalendarItemJs, options: dynamic):
			Promise<EncryptedCalendarItemJs>

	public fun modifyCalendarItems(entities: Array<EncryptedCalendarItemJs>, options: dynamic):
			Promise<Array<EncryptedCalendarItemJs>>

	public fun getCalendarItem(entityId: String): Promise<EncryptedCalendarItemJs?>

	public fun getCalendarItems(entityIds: Array<String>): Promise<Array<EncryptedCalendarItemJs>>

	public fun subscribeToEvents(
		events: Array<String>,
		filter: FilterOptionsJs<CalendarItemJs>,
		options: dynamic,
	): Promise<EntitySubscriptionJs<EncryptedCalendarItemJs>>
}
