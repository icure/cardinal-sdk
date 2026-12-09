// auto-generated file
import {FilterOptions, PaginatedListIterator, SortableFilterOptions} from '../cardinal-sdk-ts.mjs';
import {DocumentDelegateOptions} from '../crypto/entities/DocumentDelegateOptions.mjs';
import {DocumentShareOptions} from '../crypto/entities/DocumentShareOptions.mjs';
import {EntityAccessInformation} from '../crypto/entities/EntityAccessInformation.mjs';
import {SecretIdUseOption} from '../crypto/entities/SecretIdUseOption.mjs';
import {CustomFilterOption} from '../filters/CustomFilterOption.mjs';
import {DecryptedDocument, Document, EncryptedDocument} from '../model/Document.mjs';
import {EntityReferenceInGroup} from '../model/EntityReferenceInGroup.mjs';
import {Message} from '../model/Message.mjs';
import {Patient} from '../model/Patient.mjs';
import {StoredDocumentIdentifier} from '../model/StoredDocumentIdentifier.mjs';
import {User} from '../model/User.mjs';
import {AccessLevel} from '../model/embed/AccessLevel.mjs';
import {HexString} from '../model/specializations/HexString.mjs';
import {DocumentFlavouredApi} from './DocumentFlavouredApi.mjs';
import {DocumentInGroupApi} from './DocumentInGroupApi.mjs';


export interface DocumentApi {

	encrypted: DocumentFlavouredApi<EncryptedDocument>;

	tryAndRecover: DocumentFlavouredApi<Document>;

	inGroup: DocumentInGroupApi;

	/**
	 *
	 *  Creates a new document with initialized encryption metadata
	 *  @param base a document with initialized content and uninitialized encryption metadata. The result of this
	 *  method takes the content from [base] if provided.
	 *  @param message the message linked to the document, if any.
	 *  @param user the current user, will be used for the auto-delegations if provided.
	 *  @param delegates additional data owners that will have access to the newly created entity. You may choose the
	 *  permissions that the delegates will have on the entity, but they will have access to all encryption metadata.
	 *  @param secretId specifies which secret id of [message] to use for the new document
	 *  @return a document with initialized encryption metadata.
	 *  @throws IllegalArgumentException if base is not null and has a revision or has encryption metadata.
	 */
	withEncryptionMetadataLinkedToMessage(base: DecryptedDocument | undefined, message: Message,
			options?: { user?: User | undefined, delegates?: { [ key: string ]: AccessLevel }, secretId?: SecretIdUseOption, alternateRootDelegateId?: string | undefined }): Promise<DecryptedDocument>;

	/**
	 *
	 *  Creates a new document with initialized encryption metadata, specifying fine-grained options for each additional data owner that
	 *  will have access to the entity.
	 *  @param base a document with initialized content and uninitialized encryption metadata. The result of this
	 *  method takes the content from [base] if provided.
	 *  @param message the message linked to the document, if any.
	 *  @param user the current user, will be used for the auto-delegations if provided.
	 *  @param delegates additional data owners that will have access to the newly created entity. You may choose the
	 *  permissions that the delegates will have on the entity and if they will have access to the secretIds, encryptionKeys, and/or
	 *  owningEntityIds of the new entity.
	 *  @param secretId specifies which secret id of [message] to use for the new document
	 *  @return a document with initialized encryption metadata.
	 *  @throws IllegalArgumentException if base is not null and has a revision or has encryption metadata.
	 */
	withEncryptionMetadataAndDelegatesLinkedToMessage(base: DecryptedDocument | undefined,
			message: Message, delegates: { [ key: string ]: DocumentDelegateOptions },
			options?: { user?: User | undefined, secretId?: SecretIdUseOption, alternateRootDelegateId?: string | undefined }): Promise<DecryptedDocument>;

	/**
	 *
	 *  Creates a new document with initialized encryption metadata.
	 *  @param base a document with initialized content and uninitialized encryption metadata. The result of this
	 *  method takes the content from [base] if provided.
	 *  @param patient the patient linked to the patient, if any.
	 *  @param user the current user, will be used for the auto-delegations if provided.
	 *  @param delegates additional data owners that will have access to the newly created entity. You may choose the
	 *  permissions that the delegates will have on the entity, but they will have access to all encryption metadata.
	 *  @param secretId specifies which secret id of [Message] to use for the new document
	 *  @return a document with initialized encryption metadata.
	 *  @throws IllegalArgumentException if base is not null and has a revision or has encryption metadata.
	 */
	withEncryptionMetadataLinkedToPatient(base: DecryptedDocument | undefined, patient: Patient,
			options?: { user?: User | undefined, delegates?: { [ key: string ]: AccessLevel }, secretId?: SecretIdUseOption, alternateRootDelegateId?: string | undefined }): Promise<DecryptedDocument>;

	/**
	 *
	 *  Creates a new document with initialized encryption metadata, specifying fine-grained options for each additional data owner that
	 *  will have access to the entity.
	 *  @param base a document with initialized content and uninitialized encryption metadata. The result of this
	 *  method takes the content from [base] if provided.
	 *  @param patient the patient linked to the patient, if any.
	 *  @param delegates additional data owners that will have access to the newly created entity. You may choose the
	 *  permissions that the delegates will have on the entity and if they will have access to the secretIds, encryptionKeys, and/or
	 *  owningEntityIds of the new entity.
	 *  @param secretId specifies which secret id of [Message] to use for the new document
	 *  @return a document with initialized encryption metadata.
	 *  @throws IllegalArgumentException if base is not null and has a revision or has encryption metadata.
	 */
	withEncryptionMetadataAndDelegatesLinkedToPatient(base: DecryptedDocument | undefined,
			patient: Patient, delegates: { [ key: string ]: DocumentDelegateOptions },
			options?: { user?: User | undefined, secretId?: SecretIdUseOption, alternateRootDelegateId?: string | undefined }): Promise<DecryptedDocument>;

	/**
	 *
	 *  Creates a new document with initialized encryption metadata
	 *  @param base a document with initialized content and uninitialized encryption metadata. The result of this
	 *  method takes the content from [base] if provided.
	 *  @param user the current user, will be used for the auto-delegations if provided.
	 *  @param delegates additional data owners that will have access to the newly created entity. You may choose the
	 *  permissions that the delegates will have on the entity, but they will have access to all encryption metadata.
	 *  @return a document with initialized encryption metadata.
	 *  @throws IllegalArgumentException if base is not null and has a revision or has encryption metadata.
	 */
	withEncryptionMetadataUnlinked(base: DecryptedDocument | undefined,
			options?: { user?: User | undefined, delegates?: { [ key: string ]: AccessLevel }, alternateRootDelegateId?: string | undefined }): Promise<DecryptedDocument>;

	/**
	 *
	 *  Creates a new document with initialized encryption metadata, specifying fine-grained options for each additional data owner that
	 *  will have access to the entity.
	 *  @param base a document with initialized content and uninitialized encryption metadata. The result of this
	 *  method takes the content from [base] if provided.
	 *  @param user the current user, will be used for the auto-delegations if provided.
	 *  @param delegates additional data owners that will have access to the newly created entity. You may choose the
	 *  permissions that the delegates will have on the entity and if they will have access to the secretIds, encryptionKeys, and/or
	 *  owningEntityIds of the new entity.
	 *  @return a document with initialized encryption metadata.
	 *  @throws IllegalArgumentException if base is not null and has a revision or has encryption metadata.
	 */
	withEncryptionMetadataAndDelegatesUnlinked(base: DecryptedDocument | undefined,
			delegates: { [ key: string ]: DocumentDelegateOptions },
			options?: { user?: User | undefined, alternateRootDelegateId?: string | undefined }): Promise<DecryptedDocument>;

	/**
	 *
	 *  Retrieves and tries to decrypt the main attachment of a document.
	 *  This method returns null if the user has no access to an encryption key of the document that allows to correctly
	 *  decrypt the attachment.
	 *
	 *  In cases where there could be multiple encryption keys associated to the document, you should also provide a
	 *  validator for the decrypted attachment: if you do after decrypting the result with the document encryption key
	 *  the sdk  will also pass the decrypted result to the validator before considering the decryption as successful.
	 *  This is because due to the nature of the AES-CBC encryption algorithm, it is impossible to know with 100%
	 *  certainty if the data was decrypted correctly, therefore additional context is needed.
	 *
	 *  @param document a document
	 *  @param decryptedAttachmentValidator a function to verify if the attachment was decrypted correctly. Should be
	 *  provided in cases where the document may have multiple encryption keys.
	 *  @return the decrypted main attachment of the document if it could be correctly decrypted using the keys available
	 *  to the current user, null otherwise.
	 */
	getAndTryDecryptMainAttachment(document: Document,
			options?: { decryptedAttachmentValidator?: (x1: Int8Array) => Promise<boolean> }): Promise<Int8Array | undefined>;

	/**
	 *
	 *  Similar to [getAndTryDecryptMainAttachment] but throws an exception instead of returning null if the attachment
	 *  could not be decrypted.
	 *  @param document a document
	 *  @param decryptedAttachmentValidator a function to verify if the attachment was decrypted correctly. Should be
	 *  provided in cases where the document may have multiple encryption keys.
	 *  @return the decrypted main attachment of the document
	 *  @throws EntityEncryptionException if the main attachment of the document could not be decrypted
	 */
	getAndDecryptMainAttachment(document: Document,
			options?: { decryptedAttachmentValidator?: (x1: Int8Array) => Promise<boolean> }): Promise<Int8Array>;

	/**
	 *
	 *  Encrypts the provided main attachment using the key of the document and then saves it to the backend, overwriting
	 *  the previous attachment if any.
	 *  @param document a document
	 *  @param utis uniform type identifiers for the attachment (https://en.wikipedia.org/wiki/Uniform_Type_Identifier).
	 *  If null and there is already a main attachment for the document the current utis will be reused, otherwise it
	 *  null will be considered as an empty list. In all other cases overwrites any existing value.
	 *  @param attachment the clear main attachment to encrypt and set
	 *  @throws EntityEncryptionException if the current user does not have access to any encryption key of the provided
	 *  document.
	 *  @return the updated document
	 */
	encryptAndSetMainAttachment(document: Document, utis: Array<string> | undefined,
			attachment: Int8Array): Promise<EncryptedDocument>;

	/**
	 *
	 *  Same as [getAndDecryptMainAttachment] but instead of getting the main attachment of the entity gets the secondary
	 *  attachment associated with the provided key.
	 *  @param document a document
	 *  @param key the key of a secondary attachment in the document
	 *  @param decryptedAttachmentValidator a function to verify if the attachment was decrypted correctly. Should be
	 *  provided in cases where the document may have multiple encryption keys.
	 *  @return the decrypted secondary attachment of the document associated with the provided key
	 *  @throws EntityEncryptionException if the main attachment of the document could not be decrypted
	 */
	getAndDecryptSecondaryAttachment(document: Document, key: string,
			options?: { decryptedAttachmentValidator?: (x1: Int8Array) => Promise<boolean> }): Promise<Int8Array>;

	/**
	 *
	 *  Encrypts the provided secondary attachment using the key of the document and then saves it to the backend,
	 *  overwriting the previous attachment if any.
	 *  @param document a document
	 *  @param key a key to distinguish the secondary attachment from other secondary attachments. The key can be any
	 *  string except for the id of the document, which is by convention reserved for the main attachment of the document.
	 *  @param utis uniform type identifiers for the attachment (https://en.wikipedia.org/wiki/Uniform_Type_Identifier).
	 *  If null and there is already a secondary attachment at key for the document the current utis will be reused,
	 *  otherwise it null will be considered as an empty list. In all other cases overwrites any existing value.
	 *  @param attachment the clear main attachment to encrypt and set
	 *  @throws EntityEncryptionException if the current user does not have access to any encryption key of the provided
	 *  document.
	 *  @return the updated document
	 */
	encryptAndSetSecondaryAttachment(document: Document, key: string, utis: Array<string> | undefined,
			attachment: Int8Array): Promise<EncryptedDocument>;

	/**
	 *
	 *  Attempts to extract the encryption keys of a document. If the user does not have access to any encryption key
	 *  of the access log the method will return an empty set.
	 *  Note: entities now have only one encryption key, but this method returns a set for compatibility with older
	 *  versions of iCure where this was not a guarantee.
	 *  Note: this method throws if the data needed to decrypt the encryption metadata can't be loaded (e.g. network
	 *  errors).
	 *  @param document a document
	 *  @return the encryption keys extracted from the provided document.
	 */
	getEncryptionKeysOf(document: Document): Promise<Array<HexString>>;

	/**
	 *
	 *  Get all the secret ids that the current data owner can access from the provided document.
	 *  @param document a document
	 *  @return a map where the keys are the secret ids of the document and the value is a set of references
	 *  ([EntityReferenceInGroup]) to the data owners that the current user knows have access to that secret id.
	 */
	getSecretIdsOf(document: Document): Promise<{ [ key: string ]: Array<EntityReferenceInGroup> }>;

	/**
	 *
	 *  Specifies if the current user has write access to a document through delegations.
	 *  Doesn't consider actual permissions on the server side: for example, if the data owner has access to all entities
	 *  thanks to extended permission but has no delegation on the provided entity this method returns false. Similarly,
	 *  if the SDK was initialized in hierarchical mode but the user is lacking the hierarchical permission on the server
	 *  side this method will still return true if there is a delegation to the parent.
	 *  @param document a document
	 *  @return if the current user has write access to the provided document
	 */
	hasWriteAccess(document: Document): Promise<boolean>;

	/**
	 *
	 *  Attempts to extract the patient id linked to a document.
	 *  Note: documents usually should be linked with only one patient, but this method returns a set for compatibility
	 *  with older versions of iCure
	 *  Note: this method throws if the data needed to decrypt the encryption metadata can't be loaded (e.g. network
	 *  errors).
	 *  @param document a document
	 *  @return the id of the patient linked to the document, or empty if the current user can't access any patient id
	 *  of the document.
	 */
	decryptOwningEntityIdsOf(document: Document): Promise<Array<EntityReferenceInGroup>>;

	/**
	 *
	 *  Create metadata to allow other users to identify the anonymous delegates of a document.
	 *
	 *  When calling this method the SDK will use all the information available to the current user to try to identify
	 *  any anonymous data-owners in the delegations of the provided document. The SDK will be able to identify the
	 *  anonymous data owners of the delegations only under the following conditions:
	 *  - The other participant of the delegation is the current data owner
	 *  - The SDK is using hierarchical data owners and the other participant of the delegation is a parent of the
	 *  current data owner
	 *  - There is de-anonymization metadata for the delegation shared with the current data owner.
	 *
	 *  After identifying the anonymous delegates in the document the sdk will create the corresponding de-anonymization
	 *  metadata if it does not yet exist, and then share it with the provided delegates.
	 *
	 *  Note that this delegation metadata may be used to de-anonymize the corresponding delegation in any Document,
	 *  not only in the provided instance.
	 *
	 *  ## Example
	 *
	 *  If you have a document E, and you have shared it with patient P and healthcare party H, H will not
	 *  be able to know that P has access to E until you create delegations de anonymization metadata and share that with
	 *  H. From now on, for any document that you have shared with P, H will be able to know that the document was
	 *  shared with P, regardless of whether it was created before or after the corresponding de-anonymization metadata.
	 *
	 *  At the same time since the de-anonymization metadata applies to a specific delegation and therefore to a specific
	 *  delegator-delegate pair, you will not be able to see if P has access to a document that was created by H and
	 *  shared with you and P unless also H creates delegations de-anonymization metadata.
	 *
	 *  Note: this method throws if the data needed to decrypt the encryption metadata can't be loaded (e.g. network
	 *  errors).
	 *
	 *  @param entity a document
	 *  @param delegates a set of data owner ids
	 */
	createDelegationDeAnonymizationMetadata(entity: Document, delegates: Array<string>): Promise<void>;

	/**
	 *
	 *  Decrypts a document, throwing an exception if it is not possible.
	 *  @param document a document
	 *  @return the decrypted document
	 *  @throws EntityEncryptionException if the document could not be decrypted
	 */
	decrypt(document: EncryptedDocument): Promise<DecryptedDocument>;

	/**
	 *
	 *  Tries to decrypt a document, returns the input if it is not possible.
	 *  Entities that can't be decrypted because the current user has no key for them (or whose content can't be decrypted
	 *  or deserialized) are returned encrypted; failures to load the data needed for decryption (e.g. network errors) are
	 *  thrown instead.
	 *  @param document an encrypted document
	 *  @return the decrypted document if the decryption was successful or the input if it was not.
	 */
	tryDecrypt(document: EncryptedDocument): Promise<Document>;

	/**
	 *
	 *  Tries to decrypt the attachment of a document, returning null if it is not possible. This method can be used
	 *  to decrypt an already retrieved raw attachment.
	 *
	 *  In cases where there could be multiple encryption keys associated to the document, you should also provide a
	 *  validator for the decrypted attachment: if you do after decrypting the result with the document encryption key
	 *  the sdk  will also pass the decrypted result to the validator before considering the decryption as successful.
	 *  This is because due to the nature of the AES-CBC encryption algorithm, it is impossible to know with 100%
	 *  certainty if the data was decrypted correctly, therefore additional context is needed.
	 *
	 *  Failures to load the data needed for decryption (e.g. network errors) are thrown instead of returning null.
	 *
	 *  @param document a document
	 *  @param encryptedAttachment a raw attachment of the document
	 *  @param decryptedAttachmentValidator a function to verify if the attachment was decrypted correctly. Should be
	 *  provided in cases where the document may have multiple encryption keys.
	 *  @return the decrypted attachment if it could be decrypted using the keys available to the current data owner,
	 *  null otherwise.
	 */
	tryDecryptAttachment(document: Document, encryptedAttachment: Int8Array,
			options?: { decryptedAttachmentValidator?: (x1: Int8Array) => Promise<boolean> }): Promise<Int8Array | undefined>;

	/**
	 *
	 *  Get the ids of all documents matching the provided filter.
	 *
	 *  This method does not guarantee that the returned data will be ordered when using sortable filter options.
	 *  Even if the data obtained from an invocation of the method appears to be ordered, any changes to the stored data,
	 *  or to the internal iCure implementations, may cause future invocations to return unordered data.
	 *  If you need ordered data use [matchDocumentsBySorted] instead.
	 *
	 *  @param filter a document filter
	 *  @return a list of document ids
	 */
	matchDocumentsBy(filter: FilterOptions<Document>): Promise<Array<string>>;

	/**
	 *
	 *  Get the ids of all documents matching the provided filter.
	 *
	 *  This method guarantees that the returned data will be ordered using the rules specified by the provided filter,
	 *  but the operation may take longer than [matchDocumentsBy].
	 *
	 *  @param filter a document filter
	 *  @return a list of document ids
	 */
	matchDocumentsBySorted(filter: SortableFilterOptions<Document>): Promise<Array<string>>;

	matchDocumentsByCustomFilter(filter: CustomFilterOption): Promise<PaginatedListIterator<string>>;

	/**
	 *
	 *  Deletes a document. If you don't have write access to the document the method will fail.
	 *  @param entityId id of the document.
	 *  @param rev the latest known rev of the document to delete
	 *  @return the id and revision of the deleted document.
	 *  @throws RevisionConflictException if the provided revision doesn't match the latest known revision
	 */
	deleteDocumentById(entityId: string, rev: string): Promise<StoredDocumentIdentifier>;

	/**
	 *
	 *  Deletes many documents. Ids that don't correspond to an entity, or that correspond to an entity for which
	 *  you don't have write access will be ignored.
	 *  @param entityIds ids and revisions of the documents to delete.
	 *  @return the id and revision of the deleted documents. If some entities couldn't be deleted (for example
	 *  because you had no write access to them) they will not be included in this list.
	 */
	deleteDocumentsByIds(entityIds: Array<StoredDocumentIdentifier>): Promise<Array<StoredDocumentIdentifier>>;

	/**
	 *
	 *  Permanently deletes a document.
	 *  @param id id of the document to purge
	 *  @param rev latest revision of the document
	 *  @throws RevisionConflictException if the provided revision doesn't match the latest known revision
	 */
	purgeDocumentById(id: string, rev: string): Promise<void>;

	/**
	 *
	 *  Permanently deletes many documents.
	 *  @param entityIds ids and revisions of the documents to delete
	 *  @return the id and revision of the deleted documents. If some entities couldn't be deleted (for example
	 *  because you had no write access to them) they will not be included in this list.
	 */
	purgeDocumentsByIds(entityIds: Array<StoredDocumentIdentifier>): Promise<Array<StoredDocumentIdentifier>>;

	/**
	 *
	 *  Deletes a document. If you don't have write access to the document the method will fail.
	 *  @param document the document to delete
	 *  @return the id and revision of the deleted document.
	 *  @throws RevisionConflictException if the provided document doesn't match the latest known revision
	 */
	deleteDocument(document: Document): Promise<StoredDocumentIdentifier>;

	/**
	 *
	 *  Deletes many documents. Ignores document for which you don't have write access or that don't match the latest revision.
	 *  @param documents the documents to delete
	 *  @return the id and revision of the deleted documents. If some entities couldn't be deleted they will not be
	 *  included in this list.
	 */
	deleteDocuments(documents: Array<Document>): Promise<Array<StoredDocumentIdentifier>>;

	/**
	 *
	 *  Permanently deletes a document.
	 *  @param document the document to purge.
	 *  @throws RevisionConflictException if the provided document doesn't match the latest known revision
	 */
	purgeDocument(document: Document): Promise<void>;

	/**
	 *
	 *  Permanently deletes many documents.
	 *  @param documents the documents to purge.
	 *  @return the id and revision of the deleted documents. If some entities couldn't be deleted (for example
	 *  because you had no write access to them) they will not be included in this list.
	 */
	purgeDocuments(documents: Array<Document>): Promise<Array<StoredDocumentIdentifier>>;

	/**
	 *
	 *  Get the main attachment from the document with the provided id as raw bytes. This method will not
	 *  perform any transformation on the attachment, and if the attachment was encrypted the returned data is encrypted.
	 *  @param documentId a document id
	 *  @return the main attachment of the document with id [documentId], as stored in the backend.
	 */
	getRawMainAttachment(documentId: string): Promise<Int8Array>;

	/**
	 *
	 *  Get the secondary attachment at [key] from the document with the provided id as raw bytes. This method will not
	 *  perform any transformation on the attachment, and if the attachment was encrypted the returned data is encrypted.
	 *  @param documentId a document id
	 *  @param key the key of the secondary attachment to retrieve.
	 *  @return the secondary attachment at [key] of the document with id [documentId], as stored in the backend.
	 */
	getRawSecondaryAttachment(documentId: string, key: string): Promise<Int8Array>;

	/**
	 *
	 *  Sets the main attachment for a document without performing any transformation. Most notably the attachment
	 *  will not be encrypted by this method.
	 *  If a main attachment already exist on the document it will be replaced.
	 *  @param documentId the id of the document.
	 *
	 *  @param rev the revision of the document
	 *  @param utis uniform type identifiers for the attachment (https://en.wikipedia.org/wiki/Uniform_Type_Identifier).
	 *  If null and there is already a main attachment for the document the current utis will be reused, otherwise it
	 *  null will be considered as an empty list. In all other cases overwrites any existing value.
	 *  @param attachment the attachment to set
	 *  @param encrypted specifies if the attachment you provided is encrypted or not. This will only be used to
	 *  have a more accurate representation of the type of attachment in the attachment storage servers; the document
	 *  entity won't be affected by this value.
	 *  @return the updated document
	 */
	setRawMainAttachment(
			documentId: string,
			rev: string,
			utis: Array<string> | undefined,
			attachment: Int8Array,
			encrypted: boolean
	): Promise<EncryptedDocument>;

	/**
	 *
	 *  Sets the secondary attachment at the provided key for a document without performing any transformation. Most
	 *  notably the attachment will not be encrypted by this method.
	 *  If there is already a secondary attachment for the provided key on the document it will be replaced.
	 *  @param documentId the id of the document.
	 *  @param key a key to distinguish the secondary attachment from other secondary attachments. The key can be any
	 *  string except for the [documentId], which is by convention reserved for the main attachment of the document.
	 *  @param rev the revision of the document
	 *  @param utis uniform type identifiers for the attachment (https://en.wikipedia.org/wiki/Uniform_Type_Identifier).
	 *  If null and there is already a secondary attachment at key for the document the current utis will be reused,
	 *  otherwise it null will be considered as an empty list. In all other cases overwrites any existing value.
	 *  @param attachment the attachment to set
	 *  @param encrypted specifies if the attachment you provided is encrypted or not. This will only be used to
	 *  have a more accurate representation of the type of attachment in the attachment storage servers; the document
	 *  entity won't be affected by this value.
	 *  @return the updated document
	 */
	setRawSecondaryAttachment(
			documentId: string,
			key: string,
			rev: string,
			utis: Array<string> | undefined,
			attachment: Int8Array,
			encrypted: boolean
	): Promise<EncryptedDocument>;

	/**
	 *
	 *  Deletes the main attachment of a document.
	 *  @param entityId the id of the document
	 *  @param rev the last known revision of the document
	 *  @return the updated document
	 */
	deleteMainAttachment(entityId: string, rev: string): Promise<EncryptedDocument>;

	/**
	 *
	 *  Deletes a secondary attachment of a document.
	 *  @param documentId the id of the document
	 *  @param key key of the secondary attachment to delete
	 *  @param rev the last known revision of the document
	 *  @return the updated document
	 */
	deleteSecondaryAttachment(documentId: string, key: string,
			rev: string): Promise<EncryptedDocument>;

	/**
	 *
	 *  Get all data owners with access to the provided document, attempting to identify any unknown anonymous data owners
	 *  using delegations de-anonymization metadata.
	 *  See [com.icure.cardinal.sdk.crypto.EntityAccessInformationProvider.getDataOwnersWithAccessTo] for the semantics of
	 *  anonymous data owners and the behaviour of basic apis.
	 *  @param document a document
	 *  @return information on users with access to the provided document
	 */
	getDataOwnersWithAccessTo(document: Document): Promise<EntityAccessInformation>;

	/**
	 *
	 *  Share a document with another data owner. The document must already exist in the database for this method to
	 *  succeed. If you want to share the document before creation you should instead pass provide the delegates in
	 *  the initialize encryption metadata method.
	 *  Note: this method only updates the security metadata. If the input entity has unsaved changes they may be lost.
	 *  @param delegateId the owner that will gain access to the document
	 *  @param document the document to share with [delegateId]
	 *  @param options specifies how the document will be shared. By default, all data available to the current user
	 *  will be shared, and the delegate will have the same permissions as the current user on the document. Refer
	 *  to the documentation of [DocumentShareOptions] for more information.
	 *  @return the updated document if the sharing was successful, or details on the errors if the sharing failed.
	 */
	shareWith(delegateId: string, document: DecryptedDocument,
			options?: { options?: DocumentShareOptions | undefined }): Promise<DecryptedDocument>;

	/**
	 *
	 *  Share a document with multiple data owners. The document must already exist in the database for this method to
	 *  succeed. If you want to share the document before creation you should instead pass provide the delegates in
	 *  the initialize encryption metadata method.
	 *  Note: this method only updates the security metadata. If the input entity has unsaved changes they may be lost.
	 *  Throws an exception if the operation fails.
	 *  @param document the document to share
	 *  @param delegates specify the data owners which will gain access to the entity and the options for sharing with
	 *  each of them.
	 *  @return the updated document.
	 */
	shareWithMany(document: DecryptedDocument,
			delegates: { [ key: string ]: DocumentShareOptions }): Promise<DecryptedDocument>;

	/**
	 *
	 *  Get an iterator that iterates through all documents matching the provided filter, executing multiple requests to
	 *  the api if needed.
	 *
	 *  This method does not guarantee that the returned data will be ordered when using sortable filter options.
	 *  Even if the data obtained from an invocation of the method appears to be ordered, any changes to the stored data,
	 *  or to the internal iCure implementations, may cause future invocations to return unordered data.
	 *  If you need ordered data use [filterDocumentsBySorted] instead.
	 *
	 *  @param filter a document filter
	 *  @return an iterator that iterates over all documents matching the provided filter.
	 */
	filterDocumentsBy(filter: FilterOptions<Document>): Promise<PaginatedListIterator<DecryptedDocument>>;

	/**
	 *
	 *  Get an iterator that iterates through all documents matching the provided filter, executing multiple requests to
	 *  the api if needed.
	 *
	 *  This method guarantees that the returned data will be ordered using the rules specified by the provided filter,
	 *  but the operation may take longer than [filterDocumentsBy].
	 *
	 *  @param filter a document filter
	 *  @return an iterator that iterates over all documents matching the provided filter.
	 */
	filterDocumentsBySorted(filter: SortableFilterOptions<Document>): Promise<PaginatedListIterator<DecryptedDocument>>;

	/**
	 *
	 *  Create a new document. The provided document must have the encryption metadata initialized.
	 *  @param entity a document with initialized encryption metadata
	 *  @return the created document with updated revision.
	 *  @throws IllegalArgumentException if the encryption metadata of the input was not initialized.
	 */
	createDocument(entity: DecryptedDocument): Promise<DecryptedDocument>;

	/**
	 *
	 *  Create a batch of new documents. All the provided documents must have the encryption metadata initialized.
	 *  @param entities the documents with initialized encryption metadata
	 *  @return the created documents with updated revision.
	 *  @throws IllegalArgumentException if the encryption metadata was not initialized in any of the entities.
	 */
	createDocuments(entities: Array<DecryptedDocument>): Promise<Array<DecryptedDocument>>;

	/**
	 *
	 *  Restores a document that was marked as deleted.
	 *  @param id the id of the entity
	 *  @param rev the latest revision of the entity.
	 *  @return the restored entity.
	 *  @throws RevisionConflictException if the provided revision doesn't match the latest known revision
	 */
	undeleteDocumentById(id: string, rev: string): Promise<DecryptedDocument>;

	/**
	 *
	 *  Restores a batch of documents that were marked as deleted.
	 *  @param entityIds the ids and the revisions of the documents to restore.
	 *  @return the restored documents. If some entities couldn't be restored (because the user does not have access or the revision is not
	 *  up-to-date), then those entities will not be restored and will not appear in this list.
	 */
	undeleteDocumentsByIds(entityIds: Array<StoredDocumentIdentifier>): Promise<Array<DecryptedDocument>>;

	/**
	 *
	 *  Restores a document that was marked as deleted.
	 *  @param document the document to undelete
	 *  @return the restored document.
	 *  @throws RevisionConflictException if the provided document doesn't match the latest known revision
	 */
	undeleteDocument(document: Document): Promise<DecryptedDocument>;

	/**
	 *
	 *  Restores a batch of documents that were marked as deleted.
	 *  @param documents the documents to restore.
	 *  @return the restored documents. If some entities couldn't be restored (because the user does not have access or the revision is not
	 *  up-to-date), then those entities will not be restored and will not appear in this list.
	 */
	undeleteDocuments(documents: Array<DecryptedDocument>): Promise<Array<DecryptedDocument>>;

	/**
	 *
	 *  Modifies a document. You need to have write access to the entity. Note that you can't use this method to
	 *  change the attachments and/or attachment metadata on the document. You should use various set attachment methods
	 *  instead.
	 *  Flavoured method.
	 *  @param entity a document with update content
	 *  @return the document updated with the provided content and a new revision.
	 */
	modifyDocument(entity: DecryptedDocument): Promise<DecryptedDocument>;

	/**
	 *
	 *  Modifies multiple documents. Ignores all documents for which you don't have write access.
	 *  Flavoured method.
	 *  @param entities documents with update content
	 *  @return the updated documents with a new revision. If some entities couldn't be updated (because the user does not have access or the revision is not
	 *  up-to-date), then those entities will not be updated and will not appear in this list.
	 */
	modifyDocuments(entities: Array<DecryptedDocument>): Promise<Array<DecryptedDocument>>;

	/**
	 *
	 *  Get a document by its id. You must have read access to the entity. Fails if the id does not correspond to any
	 *  entity, corresponds to an entity that is not a document, or corresponds to an entity for which you don't have
	 *  read access.
	 *  Flavoured method.
	 *  @param entityId a document id.
	 *  @return the document with id [entityId].
	 */
	getDocument(entityId: string): Promise<DecryptedDocument | undefined>;

	/**
	 *
	 *  Get multiple documents by their ids. Ignores all ids that do not correspond to an entity, correspond to
	 *  an entity that is not a document, or correspond to an entity for which you don't have read access.
	 *  Flavoured method.
	 *  @param entityIds a list of documents ids
	 *  @return all documents that you can access with one of the provided ids.
	 */
	getDocuments(entityIds: Array<string>): Promise<Array<DecryptedDocument>>;

}
