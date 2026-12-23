// auto-generated file
import {BaseFilterOptions, BaseSortableFilterOptions, PaginatedListIterator} from '../cardinal-sdk-ts.mjs';
import {EntityAccessInformation} from '../crypto/entities/EntityAccessInformation.mjs';
import {CalendarItem, EncryptedCalendarItem} from '../model/CalendarItem.mjs';
import {CalendarItemOccupancy} from '../model/CalendarItemOccupancy.mjs';
import {GroupScoped} from '../model/GroupScoped.mjs';
import {StoredDocumentIdentifier} from '../model/StoredDocumentIdentifier.mjs';
import {AnonymousDataOwnerNotificationMode} from '../subscription/AnonymousDataOwnerNotificationMode.mjs';


export interface CalendarItemBasicInGroupApi {

	/**
	 *
	 *  In-group version of [CalendarItemBasicApi.matchCalendarItemsBy]
	 */
	matchCalendarItemsBy(groupId: string,
			filter: BaseFilterOptions<CalendarItem>): Promise<Array<string>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicApi.matchCalendarItemsBySorted]
	 */
	matchCalendarItemsBySorted(groupId: string,
			filter: BaseSortableFilterOptions<CalendarItem>): Promise<Array<string>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicApi.filterCalendarItemsBy]
	 */
	filterCalendarItemsBy(groupId: string,
			filter: BaseFilterOptions<CalendarItem>): Promise<PaginatedListIterator<GroupScoped<EncryptedCalendarItem>>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicApi.filterCalendarItemsBySorted]
	 */
	filterCalendarItemsBySorted(groupId: string,
			filter: BaseSortableFilterOptions<CalendarItem>): Promise<PaginatedListIterator<GroupScoped<EncryptedCalendarItem>>>;

	/**
	 *
	 *  In-group version of [getCalendarItemsOccupancyByPeriodForSelf].
	 */
	getCalendarItemsOccupancyByPeriodForSelf(groupId: string, startDate: number, endDate: number,
			extensionInDays: number | undefined): Promise<Array<CalendarItemOccupancy>>;

	/**
	 *
	 *  In-group version of [getCalendarItemsOccupancyByPeriodForHealthcareParty].
	 */
	getCalendarItemsOccupancyByPeriodForHealthcareParty(
			groupId: string,
			startDate: number,
			endDate: number,
			hcPartyId: string,
			extensionInDays: number | undefined
	): Promise<Array<CalendarItemOccupancy>>;

	/**
	 *
	 *  In-group version of [getCalendarItemsOccupancyByPeriodAndAgendaId].
	 */
	getCalendarItemsOccupancyByPeriodAndAgendaId(
			groupId: string,
			startDate: number,
			endDate: number,
			agendaId: string,
			extensionInDays: number | undefined
	): Promise<Array<CalendarItemOccupancy>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavourlessApi.deleteCalendarItemById]
	 */
	deleteCalendarItemById(entityId: GroupScoped<StoredDocumentIdentifier>,
			options?: { notificationMode?: AnonymousDataOwnerNotificationMode | undefined }): Promise<GroupScoped<StoredDocumentIdentifier>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavourlessApi.deleteCalendarItemsByIds]
	 */
	deleteCalendarItemsByIds(entityIds: Array<GroupScoped<StoredDocumentIdentifier>>,
			options?: { notificationMode?: AnonymousDataOwnerNotificationMode | undefined }): Promise<Array<GroupScoped<StoredDocumentIdentifier>>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavourlessApi.purgeCalendarItemById]
	 */
	purgeCalendarItemById(entityId: GroupScoped<StoredDocumentIdentifier>): Promise<void>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavourlessApi.purgeCalendarItemsByIds]
	 */
	purgeCalendarItemsByIds(entityIds: Array<GroupScoped<StoredDocumentIdentifier>>): Promise<Array<GroupScoped<StoredDocumentIdentifier>>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavourlessApi.deleteCalendarItem]
	 */
	deleteCalendarItem(calendarItem: GroupScoped<CalendarItem>,
			options?: { notificationMode?: AnonymousDataOwnerNotificationMode | undefined }): Promise<GroupScoped<StoredDocumentIdentifier>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavourlessApi.deleteCalendarItems]
	 */
	deleteCalendarItems(calendarItems: Array<GroupScoped<CalendarItem>>,
			options?: { notificationMode?: AnonymousDataOwnerNotificationMode | undefined }): Promise<Array<GroupScoped<StoredDocumentIdentifier>>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavourlessApi.purgeCalendarItem]
	 */
	purgeCalendarItem(calendarItem: GroupScoped<CalendarItem>): Promise<void>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavourlessApi.purgeCalendarItems]
	 */
	purgeCalendarItems(calendarItems: Array<GroupScoped<CalendarItem>>): Promise<Array<GroupScoped<StoredDocumentIdentifier>>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavourlessApi.getDataOwnersWithAccessTo].
	 */
	getDataOwnersWithAccessTo(calendarItem: GroupScoped<CalendarItem>): Promise<EntityAccessInformation>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavouredApi.createCalendarItem].
	 */
	createCalendarItem(entity: GroupScoped<EncryptedCalendarItem>,
			options?: { notificationMode?: AnonymousDataOwnerNotificationMode | undefined }): Promise<GroupScoped<EncryptedCalendarItem>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavouredApi.createCalendarItems].
	 */
	createCalendarItems(entities: Array<GroupScoped<EncryptedCalendarItem>>,
			options?: { notificationMode?: AnonymousDataOwnerNotificationMode | undefined }): Promise<Array<GroupScoped<EncryptedCalendarItem>>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavouredApi.undeleteCalendarItemById]
	 */
	undeleteCalendarItemById(entityId: GroupScoped<StoredDocumentIdentifier>,
			options?: { notificationMode?: AnonymousDataOwnerNotificationMode | undefined }): Promise<GroupScoped<EncryptedCalendarItem>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavouredApi.undeleteCalendarItemsByIds]
	 */
	undeleteCalendarItemsByIds(entityIds: Array<GroupScoped<StoredDocumentIdentifier>>,
			options?: { notificationMode?: AnonymousDataOwnerNotificationMode | undefined }): Promise<Array<GroupScoped<EncryptedCalendarItem>>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavouredApi.undeleteCalendarItem]
	 */
	undeleteCalendarItem(calendarItem: GroupScoped<CalendarItem>,
			options?: { notificationMode?: AnonymousDataOwnerNotificationMode | undefined }): Promise<GroupScoped<EncryptedCalendarItem>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavouredApi.undeleteCalendarItems]
	 */
	undeleteCalendarItems(calendarItems: Array<GroupScoped<EncryptedCalendarItem>>,
			options?: { notificationMode?: AnonymousDataOwnerNotificationMode | undefined }): Promise<Array<GroupScoped<EncryptedCalendarItem>>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavouredApi.modifyCalendarItem]
	 */
	modifyCalendarItem(entity: GroupScoped<EncryptedCalendarItem>,
			options?: { notificationMode?: AnonymousDataOwnerNotificationMode | undefined }): Promise<GroupScoped<EncryptedCalendarItem>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavouredApi.modifyCalendarItems]
	 */
	modifyCalendarItems(entities: Array<GroupScoped<EncryptedCalendarItem>>,
			options?: { notificationMode?: AnonymousDataOwnerNotificationMode | undefined }): Promise<Array<GroupScoped<EncryptedCalendarItem>>>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavouredApi.getCalendarItem]
	 */
	getCalendarItem(groupId: string,
			entityId: string): Promise<GroupScoped<EncryptedCalendarItem> | undefined>;

	/**
	 *
	 *  In-group version of [CalendarItemBasicFlavouredApi.getCalendarItems]
	 */
	getCalendarItems(groupId: string,
			entityIds: Array<string>): Promise<Array<GroupScoped<EncryptedCalendarItem>>>;

}
