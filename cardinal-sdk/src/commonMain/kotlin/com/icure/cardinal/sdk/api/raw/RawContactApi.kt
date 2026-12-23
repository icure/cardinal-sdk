package com.icure.cardinal.sdk.api.raw

import com.icure.cardinal.sdk.model.Contact
import com.icure.cardinal.sdk.model.EncryptedContact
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
import com.icure.cardinal.sdk.model.`data`.LabelledOccurence
import com.icure.cardinal.sdk.model.embed.EncryptedContent
import com.icure.cardinal.sdk.model.embed.EncryptedService
import com.icure.cardinal.sdk.model.embed.Service
import com.icure.cardinal.sdk.model.filter.AbstractFilter
import com.icure.cardinal.sdk.model.filter.CustomFilter
import com.icure.cardinal.sdk.model.filter.chain.FilterChain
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
public interface RawContactApi {
	// region common endpoints

	suspend fun getEmptyContent(): HttpResponse<EncryptedContent>

	suspend fun createContact(c: EncryptedContact): HttpResponse<EncryptedContact>

	public suspend fun createContactWithNotifications(contact: EntityWithNotifications<EncryptedContact>): HttpResponse<EncryptedContact>

	suspend fun getContact(contactId: String): HttpResponse<EncryptedContact>

	suspend fun getContacts(contactIds: ListOfIds): HttpResponse<List<EncryptedContact>>

	suspend fun getServiceCodesOccurrences(
		codeType: String,
		minOccurrences: Long,
	): HttpResponse<List<LabelledOccurence>>

	suspend fun listContactByHCPartyServiceId(
		hcPartyId: String,
		serviceId: String,
	): HttpResponse<List<EncryptedContact>>

	suspend fun listContactsByExternalId(externalId: String): HttpResponse<List<EncryptedContact>>

	suspend fun listContactsByHCPartyAndFormId(
		hcPartyId: String,
		formId: String,
	): HttpResponse<List<EncryptedContact>>

	suspend fun listContactsByHCPartyAndFormIds(
		hcPartyId: String,
		formIds: ListOfIds,
	): HttpResponse<List<EncryptedContact>>

	suspend fun listContactIdsByDataOwnerPatientOpeningDate(
		dataOwnerId: String,
		startDate: Long? = null,
		endDate: Long? = null,
		descending: Boolean? = null,
		secretPatientKeys: ListOfIds,
	): HttpResponse<List<String>>

	suspend fun findContactsDelegationsStubsByIds(contactIds: ListOfIds): HttpResponse<List<IcureStub>>

	suspend fun deleteContacts(contactIds: ListOfIds): HttpResponse<List<DocIdentifier>>

	public suspend fun deleteContactsWithNotifications(contacts: List<EntityWithNotifications<IdWithRev>>): HttpResponse<List<DocIdentifier>>

	suspend fun deleteContactsWithRev(contactIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>>

	suspend fun deleteContact(
		contactId: String,
		rev: String? = null,
	): HttpResponse<DocIdentifier>

	suspend fun deleteContactWithNotifications(contact: EntityWithNotifications<IdWithRev>): HttpResponse<DocIdentifier>

	suspend fun undeleteContact(
		contactId: String,
		rev: String,
	): HttpResponse<EncryptedContact>

	suspend fun undeleteContactWithNotifications(contact: EntityWithNotifications<IdWithRev>): HttpResponse<EncryptedContact>

	suspend fun undeleteContacts(contactIds: ListOfIdsAndRev): HttpResponse<List<EncryptedContact>>

	public suspend fun undeleteContactsWithNotifications(
		contacts: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<EncryptedContact>>

	suspend fun purgeContact(
		contactId: String,
		rev: String,
	): HttpResponse<DocIdentifier>

	suspend fun purgeContacts(contactIds: ListOfIdsAndRev): HttpResponse<List<DocIdentifier>>

	suspend fun modifyContact(contactDto: EncryptedContact): HttpResponse<EncryptedContact>

	public suspend fun modifyContactWithNotifications(contact: EntityWithNotifications<EncryptedContact>): HttpResponse<EncryptedContact>

	suspend fun modifyContacts(contactDtos: List<EncryptedContact>): HttpResponse<List<EncryptedContact>>

	public suspend fun modifyContactsWithNotifications(
		contacts: List<EntityWithNotifications<EncryptedContact>>,
	): HttpResponse<List<EncryptedContact>>

	suspend fun createContacts(contactDtos: List<EncryptedContact>): HttpResponse<List<EncryptedContact>>

	public suspend fun createContactsWithNotifications(
		contacts: List<EntityWithNotifications<EncryptedContact>>,
	): HttpResponse<List<EncryptedContact>>

	suspend fun filterContactsBy(
		startDocumentId: String? = null,
		limit: Int? = null,
		filterChain: FilterChain<Contact>,
	): HttpResponse<PaginatedList<EncryptedContact>>

	suspend fun matchContactsBy(filter: AbstractFilter<Contact>): HttpResponse<List<String>>

	suspend fun getService(serviceId: String): HttpResponse<EncryptedService>

	suspend fun filterServicesBy(
		startDocumentId: String? = null,
		limit: Int? = null,
		filterChain: FilterChain<Service>,
	): HttpResponse<PaginatedList<EncryptedService>>

	suspend fun matchServicesBy(filter: AbstractFilter<Service>): HttpResponse<List<String>>

	suspend fun getServices(ids: ListOfIds): HttpResponse<List<EncryptedService>>

	suspend fun getServicesLinkedTo(
		linkType: String? = null,
		ids: ListOfIds,
	): HttpResponse<List<EncryptedService>>

	suspend fun listServicesByAssociationId(associationId: String): HttpResponse<List<EncryptedService>>

	suspend fun listServicesByHealthElementId(
		healthElementId: String,
		hcPartyId: String,
	): HttpResponse<List<EncryptedService>>

	suspend fun findContactsByOpeningDate(
		startDate: Long,
		endDate: Long,
		hcPartyId: String,
		startKey: String? = null,
		startDocumentId: String? = null,
		limit: Int? = null,
	): HttpResponse<PaginatedList<EncryptedContact>>

	suspend fun bulkShare(request: BulkShareOrUpdateMetadataParams): HttpResponse<List<EntityBulkShareResult<EncryptedContact>>>

	suspend fun bulkShareWithNotifications(bulkShare: BulkShareWithNotifications): HttpResponse<List<EntityBulkShareResult<EncryptedContact>>>

	suspend fun bulkShareMinimal(request: BulkShareOrUpdateMetadataParams): HttpResponse<List<EntityBulkShareResult<Nothing>>>

	suspend fun bulkShareMinimalWithNotifications(bulkShare: BulkShareWithNotifications): HttpResponse<List<EntityBulkShareResult<Nothing>>>

	suspend fun getConflictingEntitiesIds(): HttpResponse<List<String>>

	suspend fun getConflictsForEntity(entityId: String): HttpResponse<List<EncryptedContact>>

	suspend fun declareConflictWinner(
		request: ConflictResolutionRequest<EncryptedContact>,
	): HttpResponse<ConflictResolutionResult<EncryptedContact>>

	suspend fun autoSolveConflicts(
		entityIds: List<String>,
		strategy: ConflictResolutionStrategy?,
	): HttpResponse<List<MergeResult>>

	suspend fun matchContactsByCustomFilter(filter: CustomFilter): HttpResponse<PaginatedList<IdWithValue>>

	suspend fun matchServicesByCustomFilter(filter: CustomFilter): HttpResponse<PaginatedList<IdWithValue>>
	// endregion

	// region cloud endpoints

	suspend fun createContactInGroup(
		groupId: String,
		contactDto: EncryptedContact,
	): HttpResponse<EncryptedContact>

	suspend fun createContactInGroupWithNotifications(
		groupId: String,
		contact: EntityWithNotifications<EncryptedContact>,
	): HttpResponse<EncryptedContact>

	suspend fun createContactsInGroup(
		groupId: String,
		contactDtos: List<EncryptedContact>,
	): HttpResponse<List<EncryptedContact>>

	suspend fun createContactsInGroupWithNotifications(
		groupId: String,
		contacts: List<EntityWithNotifications<EncryptedContact>>,
	): HttpResponse<List<EncryptedContact>>

	suspend fun modifyContactInGroup(
		groupId: String,
		contactDto: EncryptedContact,
	): HttpResponse<EncryptedContact>

	suspend fun modifyContactInGroupWithNotifications(
		groupId: String,
		contact: EntityWithNotifications<EncryptedContact>,
	): HttpResponse<EncryptedContact>

	suspend fun modifyContactsInGroup(
		groupId: String,
		contactDtos: List<EncryptedContact>,
	): HttpResponse<List<EncryptedContact>>

	suspend fun modifyContactsInGroupWithNotifications(
		groupId: String,
		contacts: List<EntityWithNotifications<EncryptedContact>>,
	): HttpResponse<List<EncryptedContact>>

	suspend fun getContactInGroup(
		groupId: String,
		contactId: String,
	): HttpResponse<EncryptedContact>

	suspend fun getContactsInGroup(
		groupId: String,
		contactIds: ListOfIds,
	): HttpResponse<List<EncryptedContact>>

	suspend fun deleteContactInGroup(
		groupId: String,
		contactId: String,
		rev: String,
	): HttpResponse<DocIdentifier>

	suspend fun deleteContactsInGroup(
		groupId: String,
		contactIds: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>>

	suspend fun deleteContactInGroupWithNotifications(
		groupId: String,
		contact: EntityWithNotifications<IdWithRev>,
	): HttpResponse<DocIdentifier>

	suspend fun deleteContactsInGroupWithNotifications(
		groupId: String,
		contacts: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<DocIdentifier>>

	suspend fun undeleteContactInGroup(
		groupId: String,
		contactId: String,
		rev: String,
	): HttpResponse<EncryptedContact>

	suspend fun undeleteContactsInGroup(
		groupId: String,
		contactIds: ListOfIdsAndRev,
	): HttpResponse<List<EncryptedContact>>

	suspend fun undeleteContactInGroupWithNotifications(
		groupId: String,
		contact: EntityWithNotifications<IdWithRev>,
	): HttpResponse<EncryptedContact>

	suspend fun undeleteContactsInGroupWithNotifications(
		groupId: String,
		contacts: List<EntityWithNotifications<IdWithRev>>,
	): HttpResponse<List<EncryptedContact>>

	suspend fun purgeContactInGroup(
		groupId: String,
		contactId: String,
		rev: String,
	): HttpResponse<DocIdentifier>

	suspend fun purgeContactsInGroup(
		groupId: String,
		contactIds: ListOfIdsAndRev,
	): HttpResponse<List<DocIdentifier>>

	suspend fun bulkShare(
		request: BulkShareOrUpdateMetadataParams,
		groupId: String,
	): HttpResponse<List<EntityBulkShareResult<EncryptedContact>>>

	suspend fun bulkShareInGroupWithNotifications(
		groupId: String,
		bulkShare: BulkShareWithNotifications,
	): HttpResponse<List<EntityBulkShareResult<EncryptedContact>>>

	suspend fun matchContactsInGroupBy(
		filter: AbstractFilter<Contact>,
		groupId: String,
	): HttpResponse<List<String>>

	suspend fun getServiceInGroup(
		groupId: String,
		serviceId: String,
	): HttpResponse<EncryptedService>

	suspend fun getServicesInGroup(
		groupId: String,
		ids: ListOfIds,
	): HttpResponse<List<EncryptedService>>

	suspend fun matchServicesInGroupBy(
		groupId: String,
		filter: AbstractFilter<Service>,
	): HttpResponse<List<String>>

	suspend fun getConflictingEntitiesIdsInGroup(groupId: String): HttpResponse<List<String>>

	suspend fun getConflictsForEntityInGroup(
		groupId: String,
		entityId: String,
	): HttpResponse<List<EncryptedContact>>

	suspend fun declareConflictWinnerInGroup(
		groupId: String,
		request: ConflictResolutionRequest<EncryptedContact>,
	): HttpResponse<ConflictResolutionResult<EncryptedContact>>

	suspend fun autoSolveConflictsInGroup(
		groupId: String,
		entityIds: List<String>,
		strategy: ConflictResolutionStrategy?,
	): HttpResponse<List<MergeResult>>

	suspend fun matchContactsByCustomFilterInGroup(
		groupId: String,
		filter: CustomFilter,
	): HttpResponse<PaginatedList<IdWithValue>>

	suspend fun matchServicesByCustomFilterInGroup(
		groupId: String,
		filter: CustomFilter,
	): HttpResponse<PaginatedList<IdWithValue>>
	// endregion
}
