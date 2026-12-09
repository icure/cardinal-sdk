// auto-generated file
@file:JsQualifier("api")

package com.icure.cardinal.sdk.js.api

import com.icure.cardinal.sdk.js.crypto.entities.BulkShareByIdsResultJs
import com.icure.cardinal.sdk.js.crypto.entities.CalendarItemDelegateOptionsJs
import com.icure.cardinal.sdk.js.crypto.entities.CalendarItemShareOptionsJs
import com.icure.cardinal.sdk.js.crypto.entities.EntityAccessInformationJs
import com.icure.cardinal.sdk.js.crypto.entities.SecretIdUseOptionJs
import com.icure.cardinal.sdk.js.filters.CustomFilterOptionJs
import com.icure.cardinal.sdk.js.filters.FilterOptionsJs
import com.icure.cardinal.sdk.js.filters.SortableFilterOptionsJs
import com.icure.cardinal.sdk.js.model.CalendarItemJs
import com.icure.cardinal.sdk.js.model.CalendarItemOccupancyJs
import com.icure.cardinal.sdk.js.model.DecryptedCalendarItemJs
import com.icure.cardinal.sdk.js.model.EncryptedCalendarItemJs
import com.icure.cardinal.sdk.js.model.EntityReferenceInGroupJs
import com.icure.cardinal.sdk.js.model.PatientJs
import com.icure.cardinal.sdk.js.model.StoredDocumentIdentifierJs
import com.icure.cardinal.sdk.js.subscription.EntitySubscriptionJs
import com.icure.cardinal.sdk.js.utils.Record
import com.icure.cardinal.sdk.js.utils.pagination.PaginatedListIteratorJs
import kotlin.Array
import kotlin.Boolean
import kotlin.Double
import kotlin.String
import kotlin.Unit
import kotlin.js.JsName
import kotlin.js.JsQualifier
import kotlin.js.Promise

@JsName("CalendarItemApi")
public external interface CalendarItemApiJs {
	public val encrypted: CalendarItemFlavouredApiJs<EncryptedCalendarItemJs>

	public val tryAndRecover: CalendarItemFlavouredApiJs<CalendarItemJs>

	public val inGroup: CalendarItemInGroupApiJs

	public fun withEncryptionMetadata(
		base: DecryptedCalendarItemJs?,
		patient: PatientJs?,
		options: dynamic,
	): Promise<DecryptedCalendarItemJs>

	public fun withEncryptionMetadataAndDelegates(
		base: DecryptedCalendarItemJs?,
		patient: PatientJs?,
		delegates: Record<String, CalendarItemDelegateOptionsJs>,
		options: dynamic,
	): Promise<DecryptedCalendarItemJs>

	public fun getEncryptionKeysOf(calendarItem: CalendarItemJs): Promise<Array<String>>

	public fun getSecretIdsOf(calendarItem: CalendarItemJs): Promise<Record<String, Array<EntityReferenceInGroupJs>>>

	public fun hasWriteAccess(calendarItem: CalendarItemJs): Promise<Boolean>

	public fun decryptPatientIdOf(calendarItem: CalendarItemJs): Promise<Array<EntityReferenceInGroupJs>>

	public fun createDelegationDeAnonymizationMetadata(entity: CalendarItemJs, delegates: Array<String>): Promise<Unit>

	public fun decrypt(calendarItems: Array<EncryptedCalendarItemJs>): Promise<Array<DecryptedCalendarItemJs>>

	public fun tryDecrypt(calendarItems: Array<EncryptedCalendarItemJs>): Promise<Array<CalendarItemJs>>

	public fun encryptOrValidate(calendarItems: Array<CalendarItemJs>): Promise<Array<EncryptedCalendarItemJs>>

	public fun matchCalendarItemsBy(filter: FilterOptionsJs<CalendarItemJs>): Promise<Array<String>>

	public fun matchCalendarItemsBySorted(filter: SortableFilterOptionsJs<CalendarItemJs>): Promise<Array<String>>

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

	public fun shareCalendarItemsByIds(calendarItemIds: Array<String>, delegates: Record<String, CalendarItemShareOptionsJs>): Promise<BulkShareByIdsResultJs>

	public fun matchCalendarItemsByCustomFilter(filter: CustomFilterOptionJs): Promise<PaginatedListIteratorJs<String>>

	public fun deleteCalendarItemById(entityId: String, rev: String): Promise<StoredDocumentIdentifierJs>

	public fun deleteCalendarItemsByIds(entityIds: Array<StoredDocumentIdentifierJs>): Promise<Array<StoredDocumentIdentifierJs>>

	public fun purgeCalendarItemById(id: String, rev: String): Promise<Unit>

	public fun purgeCalendarItemsByIds(entityIds: Array<StoredDocumentIdentifierJs>): Promise<Array<StoredDocumentIdentifierJs>>

	public fun deleteCalendarItem(calendarItem: CalendarItemJs): Promise<StoredDocumentIdentifierJs>

	public fun deleteCalendarItems(calendarItems: Array<CalendarItemJs>): Promise<Array<StoredDocumentIdentifierJs>>

	public fun purgeCalendarItem(calendarItem: CalendarItemJs): Promise<Unit>

	public fun purgeCalendarItems(calendarItems: Array<CalendarItemJs>): Promise<Array<StoredDocumentIdentifierJs>>

	public fun getDataOwnersWithAccessTo(calendarItem: CalendarItemJs): Promise<EntityAccessInformationJs>

	public fun shareWith(
		delegateId: String,
		calendarItem: DecryptedCalendarItemJs,
		options: dynamic,
	): Promise<DecryptedCalendarItemJs>

	public fun shareWithMany(calendarItem: DecryptedCalendarItemJs, delegates: Record<String, CalendarItemShareOptionsJs>): Promise<DecryptedCalendarItemJs>

	public fun linkToPatient(
		calendarItem: DecryptedCalendarItemJs,
		patient: PatientJs,
		shareLinkWithDelegates: Array<String>,
		secretIdUseOption: SecretIdUseOptionJs,
	): Promise<DecryptedCalendarItemJs>

	public fun filterCalendarItemsBy(filter: FilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<DecryptedCalendarItemJs>>

	public fun filterCalendarItemsBySorted(filter: SortableFilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<DecryptedCalendarItemJs>>

	public fun createCalendarItem(entity: DecryptedCalendarItemJs): Promise<DecryptedCalendarItemJs>

	public fun createCalendarItems(entities: Array<DecryptedCalendarItemJs>): Promise<Array<DecryptedCalendarItemJs>>

	public fun bookCalendarItemCheckingAvailability(entity: DecryptedCalendarItemJs): Promise<DecryptedCalendarItemJs>

	public fun undeleteCalendarItemById(id: String, rev: String): Promise<DecryptedCalendarItemJs>

	public fun undeleteCalendarItemsByIds(entityIds: Array<StoredDocumentIdentifierJs>): Promise<Array<DecryptedCalendarItemJs>>

	public fun undeleteCalendarItem(calendarItem: CalendarItemJs): Promise<DecryptedCalendarItemJs>

	public fun undeleteCalendarItems(calendarItems: Array<CalendarItemJs>): Promise<Array<DecryptedCalendarItemJs>>

	public fun modifyCalendarItem(entity: DecryptedCalendarItemJs): Promise<DecryptedCalendarItemJs>

	public fun modifyCalendarItems(entities: Array<DecryptedCalendarItemJs>): Promise<Array<DecryptedCalendarItemJs>>

	public fun getCalendarItem(entityId: String): Promise<DecryptedCalendarItemJs?>

	public fun getCalendarItems(entityIds: Array<String>): Promise<Array<DecryptedCalendarItemJs>>

	public fun subscribeToEvents(
		events: Array<String>,
		filter: FilterOptionsJs<CalendarItemJs>,
		options: dynamic,
	): Promise<EntitySubscriptionJs<EncryptedCalendarItemJs>>
}
