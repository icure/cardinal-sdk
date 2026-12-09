// auto-generated file
import {BaseFilterOptions, BaseSortableFilterOptions, PaginatedListIterator} from '../cardinal-sdk-ts.mjs';
import {EntityAccessInformation} from '../crypto/entities/EntityAccessInformation.mjs';
import {BasicCustomFilterOption} from '../filters/BasicCustomFilterOption.mjs';
import {EncryptedPatient, Patient} from '../model/Patient.mjs';
import {StoredDocumentIdentifier} from '../model/StoredDocumentIdentifier.mjs';
import {EntitySubscription} from '../subscription/EntitySubscription.mjs';
import {EntitySubscriptionConfiguration} from '../subscription/EntitySubscriptionConfiguration.mjs';
import {SubscriptionEventType} from '../subscription/SubscriptionEventType.mjs';
import {PatientBasicInGroupApi} from './PatientBasicInGroupApi.mjs';


export interface PatientBasicApi {

	inGroup: PatientBasicInGroupApi;

	/**
	 *
	 *  Get the ids of all patients matching the provided filter.
	 *
	 *  This method does not guarantee that the returned data will be ordered when using sortable filter options.
	 *  Even if the data obtained from an invocation of the method appears to be ordered, any changes to the stored data,
	 *  or to the internal iCure implementations, may cause future invocations to return unordered data.
	 *  If you need ordered data use [matchPatientsBySorted] instead.
	 *
	 *  @param filter a patient filter
	 *  @return a list of patient ids
	 */
	matchPatientsBy(filter: BaseFilterOptions<Patient>): Promise<Array<string>>;

	/**
	 *
	 *  Get the ids of all patients matching the provided filter.
	 *
	 *  This method guarantees that the returned data will be ordered using the rules specified by the provided filter,
	 *  but the operation may take longer than [matchPatientsBy].
	 *
	 *  @param filter a patient filter
	 *  @return a list of patient ids
	 */
	matchPatientsBySorted(filter: BaseSortableFilterOptions<Patient>): Promise<Array<string>>;

	/**
	 *
	 *  Get an iterator that iterates through all patients matching the provided filter, executing multiple requests to
	 *  the api if needed.
	 *
	 *  This method does not guarantee that the returned data will be ordered when using sortable filter options.
	 *  Even if the data obtained from an invocation of the method appears to be ordered, any changes to the stored data,
	 *  or to the internal iCure implementations, may cause future invocations to return unordered data.
	 *  If you need ordered data use [filterPatientsBySorted] instead.
	 *
	 *  @param filter a patient filter
	 *  @return an iterator that iterates over all patients matching the provided filter.
	 */
	filterPatientsBy(filter: BaseFilterOptions<Patient>): Promise<PaginatedListIterator<EncryptedPatient>>;

	/**
	 *
	 *  Get an iterator that iterates through all patients matching the provided filter, executing multiple requests to
	 *  the api if needed.
	 *
	 *  This method guarantees that the returned data will be ordered using the rules specified by the provided filter,
	 *  but the operation may take longer than [filterPatientsBy].
	 *
	 *  @param filter a patient filter
	 *  @return an iterator that iterates over all patients matching the provided filter.
	 */
	filterPatientsBySorted(filter: BaseSortableFilterOptions<Patient>): Promise<PaginatedListIterator<EncryptedPatient>>;

	matchPatientsByCustomFilter(filter: BasicCustomFilterOption): Promise<PaginatedListIterator<string>>;

	/**
	 *
	 *  Deletes a patient. If you don't have write access to the patient the method will fail.
	 *  @param entityId id of the patient.
	 *  @param rev the latest known rev of the patient to delete
	 *  @return the id and revision of the deleted patient.
	 *  @throws RevisionConflictException if the provided revision doesn't match the latest known revision
	 */
	deletePatientById(entityId: string, rev: string): Promise<StoredDocumentIdentifier>;

	/**
	 *
	 *  Deletes many patients. Ids that do not correspond to an entity, or that correspond to an entity for which
	 *  you don't have write access will be ignored.
	 *  @param entityIds ids and revisions of the patients to delete.
	 *  @return the id and revision of the deleted patients. If some entities could not be deleted (for example
	 *  because you had no write access to them) they will not be included in this list.
	 */
	deletePatientsByIds(entityIds: Array<StoredDocumentIdentifier>): Promise<Array<StoredDocumentIdentifier>>;

	/**
	 *
	 *  Permanently deletes a patient.
	 *  @param id id of the patient to purge
	 *  @param rev latest revision of the patient
	 *  @throws RevisionConflictException if the provided revision doesn't match the latest known revision
	 */
	purgePatientById(id: string, rev: string): Promise<void>;

	/**
	 *
	 *  Permanently deletes many patients.
	 *  @param entityIds ids and revisions of the patients to delete
	 *  @return the id and revision of the deleted patients. If some entities couldn't be deleted (for example
	 *  because you had no write access to them) they will not be included in this list.
	 */
	purgePatientsByIds(entityIds: Array<StoredDocumentIdentifier>): Promise<Array<StoredDocumentIdentifier>>;

	/**
	 *
	 *  Deletes a patient. If you don't have write access to the patient the method will fail.
	 *  @param patient the patient to delete
	 *  @return the id and revision of the deleted patient.
	 *  @throws RevisionConflictException if the provided patient doesn't match the latest known revision
	 */
	deletePatient(patient: Patient): Promise<StoredDocumentIdentifier>;

	/**
	 *
	 *  Deletes many patients. Ignores patient for which you don't have write access or that don't match the latest revision.
	 *  @param patients the patients to delete
	 *  @return the id and revision of the deleted patients. If some entities couldn't be deleted they will not be
	 *  included in this list.
	 */
	deletePatients(patients: Array<Patient>): Promise<Array<StoredDocumentIdentifier>>;

	/**
	 *
	 *  Permanently deletes a patient.
	 *  @param patient the patient to purge.
	 *  @throws RevisionConflictException if the provided patient doesn't match the latest known revision
	 */
	purgePatient(patient: Patient): Promise<void>;

	/**
	 *
	 *  Permanently deletes many patients.
	 *  @param patients the patients to purge.
	 *  @return the id and revision of the deleted patients. If some entities couldn't be deleted (for example
	 *  because you had no write access to them) they will not be included in this list.
	 */
	purgePatients(patients: Array<Patient>): Promise<Array<StoredDocumentIdentifier>>;

	/**
	 *
	 *  Get all data owners with access to the provided patient, attempting to identify any unknown anonymous data owners
	 *  using delegations de-anonymization metadata.
	 *  @param patient a patient
	 *  @return information on users with access to the provided patient
	 */
	getDataOwnersWithAccessTo(patient: Patient): Promise<EntityAccessInformation>;

	/**
	 *
	 *  Create a new patient. The provided patient must have the encryption metadata initialized.
	 *  @param patient a patient with initialized encryption metadata
	 *  @return the created patient with updated revision.
	 *  @throws IllegalArgumentException if the encryption metadata of the input wasn't initialized.
	 */
	createPatient(patient: EncryptedPatient): Promise<EncryptedPatient>;

	/**
	 *
	 *  Bulk version of [createPatient], returns all the successfully created patients.
	 *  If a patient couldn't be created (for example because there is already a patient with the same id) it will be
	 *  excluded from the result.
	 */
	createPatients(patients: Array<EncryptedPatient>): Promise<Array<EncryptedPatient>>;

	/**
	 *
	 *  Restores a patient that was marked as deleted.
	 *  @param patient the patient to undelete
	 *  @return the restored patient.
	 *  @throws RevisionConflictException if the provided patient doesn't match the latest known revision
	 */
	undeletePatient(patient: Patient): Promise<Patient>;

	/**
	 *
	 *  Restores a batch of patients that were marked as deleted.
	 *  @param patients the patients to restore.
	 *  @return the restored patients. If some entities couldn't be restored (because the user does not have access or the revision is not
	 *  up-to-date), then those entities will not be restored and will not appear in this list.
	 */
	undeletePatients(patients: Array<Patient>): Promise<Array<EncryptedPatient>>;

	/**
	 *
	 *  Modifies a patient. You need to have write access to the entity.
	 *  Flavoured method.
	 *  @param entity a patient with update content
	 *  @return the patient updated with the provided content and a new revision.
	 */
	modifyPatient(entity: EncryptedPatient): Promise<EncryptedPatient>;

	/**
	 *
	 *  Restores a patient that was marked as deleted.
	 *  @param id the id of the entity
	 *  @param rev the latest revision of the entity.
	 *  @return the restored entity.
	 *  @throws RevisionConflictException if the provided revision doesn't match the latest known revision
	 */
	undeletePatientById(id: string, rev: string): Promise<EncryptedPatient>;

	/**
	 *
	 *  Restores one or more patients that were marked as deleted.
	 *  Ignores any entities that the current user is not allowed to restore or that have a revision different from the
	 *  provided revision.
	 *  @param ids the ids and revisions of the patients to restore
	 *  @return the restored entities.
	 */
	undeletePatientsByIds(ids: Array<StoredDocumentIdentifier>): Promise<Array<EncryptedPatient>>;

	/**
	 *
	 *  Get a patient by its id. You must have read access to the entity. Fails if the id does not correspond to any
	 *  entity, corresponds to an entity that is not a patient, or corresponds to an entity for which you don't have
	 *  read access.
	 *  Flavoured method.
	 *  @param entityId a patient id.
	 *  @return the patient with id [entityId].
	 */
	getPatient(entityId: string): Promise<EncryptedPatient | undefined>;

	/**
	 *
	 *  Get the patient with the provided id and follows the chain of patient merges indicated by the
	 *  [Patient.mergeToPatientId] field until a patient that was not merged into another patient is reached, then that
	 *  patient is returned.
	 *  You can optionally limit the maximum depth of merges this method will go through by providing a [maxMergeDepth]
	 *  parameter. This parameter limits the amount of links that will be resolved: if by the time the [maxMergeDepth] is
	 *  reached the end of the merge chain is not yet reached this method will throw an exception.
	 *  @param patientId the id of a patient
	 *  @param maxMergeDepth a number greater than 0 or null if you don't want to limit the merge depth
	 *  @return the patient at the end of the merge chain
	 *  @throws IllegalArgumentException if maxMergeLevel is less than 1, or if the max merge level has been reached but
	 *  the end of the merge chain was not yet reached.
	 */
	getPatientResolvingMerges(patientId: string,
			maxMergeDepth: number | undefined): Promise<EncryptedPatient>;

	/**
	 *
	 *  Get multiple patients by their ids. Ignores all ids that do not correspond to an entity, correspond to
	 *  an entity that is not a patient, or correspond to an entity for which you don't have read access.
	 *  Flavoured method.
	 *  @param patientIds a list of patients ids
	 *  @return all patients that you can access with one of the provided ids.
	 */
	getPatients(patientIds: Array<string>): Promise<Array<EncryptedPatient>>;

	/**
	 *
	 *  Bulk version of [modifyPatient], returns all the successfully updated patients.
	 *  If a patient couldn't be updated (for example because of a revision mismatch) it will be excluded from the
	 *  result.
	 */
	modifyPatients(patients: Array<EncryptedPatient>): Promise<Array<EncryptedPatient>>;

	/**
	 *
	 *  Merge two patients into one. This method performs the following operations:
	 *  - The `from` patient will be soft-deleted, and it will point to the `into` patient. Only the `deletionDate` and `mergeToPatientId` fields of the
	 *    patient will be changed (automatically by this method). Note that the value of [from] is only used to verify that the client is aware of
	 *    the last version of the `from` patient: any changes to its content and/or metadata compared to what is actually stored in the database will be
	 *    ignored.
	 *  - The metadata of the `into` patient will be automatically updated to contain also the metadata of the `from` patient and to keep track of the
	 *    merge:
	 *    - the `mergedIds` will be updated to contain the `from` patient id
	 *    - all secret ids of the `from` patient will be added to the `into` patient
	 *    - all data owners (including anonymous data owners) with access to the `from` patient will have the same access to the merged `into` patient
	 *      (unless they already had greater access to the `into` patient, in which case they keep the greater access)
	 *  - The content of the `into` patient will be updated to match the content (name, address, note, ...) of the provided [mergedInto] parameter.
	 *    Note that since the metadata is automatically updated by this method you must not change the metadata of the `mergedInto` patient
	 *    (`delegations`, mergedInto`, ...): if there is any change between the metadata of the provided `mergedInto` patient and the stored patient this
	 *    method will fail.
	 *  - Encryption keys WILL NOT be merged
	 *
	 *  In case the revisions of [from] and/or [mergedInto] does not match the latest revisions for these patients in the database this
	 *  method will fail without soft-deleting the `from` patient and without updating the `into` patient with the merged content and metadata. You will
	 *  have to retrieve the updated versions of both patients before retrying the merge.
	 *
	 *  Finally, note that this method only merges existing data, and does not perform any automatic sharing of the data. The secret ids and encryption
	 *  keys will not be shared with users that had access only to one of the entity, you will have to use a share method after the merge
	 *  if you want to do so.
	 *  For example consider hcps A, B with access to P' and hcps A, C with access to P'', and we merge P'' into P'. After the merge:
	 *  - A has access to all secret ids of the merged patient and to the encryption key of the merged patient
	 *  - B has access to the encryption key of the merged patient (since it is the same as in P'), but only to the secret id which was originally from
	 *    the unmerged P'
	 *  - C has no access to the encryption key of the merged patient, and has access only to the secret id which was originally from the unmerged P''
	 *
	 *  Note that the user performing this operation must have write access to both patients.
	 *
	 *  # Merging encrypted patients
	 *
	 *  When merging encrypted patients make sure that you don't merge `encryptedSelf` values coming from different
	 *  patients, as that will create an undecryptable patient
	 *
	 *  @param from the original, unmodified `from` patient. Its content will be unchanged and its metadata will be automatically updated by this method
	 *  to reflect the merge.
	 *  @param mergedInto the `into` patient with updated content result of the merge with the `from` patient, as specified by your application logic.
	 *  The metadata of the `mergedInto` patient must not differ from the metadata of the stored version of the patient, since it will be automatically
	 *  updated by the method.
	 *  @return the updated `into` patient.
	 */
	mergePatients(from: Patient, mergedInto: EncryptedPatient): Promise<EncryptedPatient>;

	/**
	 *
	 *  Subscribe to receive real-time notifications when an entity is updated.
	 *
	 *  # Access control
	 *
	 *  The subscription will only receive notifications about entities that the SDK user can access; currently this
	 *  validation varies slightly from standard read methods.
	 *
	 *  ## Encryptable entities
	 *
	 *  Applies the same access control rules as the standard read methods; depending on the permissions of the user the
	 *  entity might need to have a direct delegation to the user, or to a parent, or if the user has the permission to
	 *  read any entity of the type regardless of delegations then all notification of entities (matching the filter)
	 *  will be received.
	 *
	 *  ## Healthcare party
	 *
	 *  Currently, regardless of user permissions, only notifications about healthcare parties that have the current SDK
	 *  data owner as a DIRECT link will be returned.
	 *
	 *  This behaviour is not in line with current Cardinal SDK ideology and is subject to change in future versions.
	 *
	 *  @param events the type of events that will be notified to the subscription
	 *  @param filter the subscription will receive notifications only for entities matching this filter, you should
	 *  make the filter as restrictive as possible.
	 *  @param subscriptionConfig customize the configuration for the subscription
	 *  @return a subscription that receives notifications for the configured events.
	 */
	subscribeToEvents(events: Array<SubscriptionEventType>, filter: BaseFilterOptions<Patient>,
			options?: { subscriptionConfig?: EntitySubscriptionConfiguration | undefined }): Promise<EntitySubscription<EncryptedPatient>>;

}
