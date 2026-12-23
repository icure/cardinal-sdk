import {PartialXCryptoService} from "../crypto/CryptoService.mjs";
import {UserGroup} from "../model/UserGroup.mjs";
import {KeyStorageFacade} from "../storage/StorageFacade.mjs";
import {CryptoStrategies} from "../crypto/CryptoStrategies.mjs";
import {CardinalKeyStorageOptions} from "../cardinal-sdk-ts.mjs";
import {AnonymousDataOwnerNotificationMode} from "../subscription/AnonymousDataOwnerNotificationMode.mjs";

export interface SdkOptions {
  /**
   * Configure which fields of entities should be encrypted
   */
  readonly encryptedFields?: EncryptedFieldsConfiguration
  /**
   * Has only effect when logging in as an hcp user.
   *
   * If true the api will be initialized in a hierarchical mode, where each data owner is considered to have access
   * to all data of his parents (requires corresponding permission on the server side).
   * In this case the sdk will also expect to have access to at least a key for each parent data owner of the current
   * user.
   *
   * If false or undefined the api will ignore the data owner hierarchies.
   * Each data owner is considered to have access only to data shared explicitly with him, and has access only to his
   * own keys.
   */
  readonly useHierarchicalDataOwners?: boolean
  /**
   * If true (default) the sdk will automatically create the transfer keys for the current user if a new keypair is
   * created.
   */
  readonly createTransferKeys?: boolean
  /**
   * Service for encryption primitives.
   */
  readonly cryptoService?: PartialXCryptoService
  /**
   * An instance of iCure SDK is initialized for working as a specific user in a single group.
   * However, the user credentials may match multiple users in different groups (but at most one per group).
   * If that is the case, this function will be used to pick the actual user for which the sdk will be initialized.
   *
   * This is mandatory in multi-group applications, where a single user could exist in multiple groups.
   * If this parameter is null and the user credentials match multiple users the api initialisation will fail.
   * In single-group applications this parameter won't be used, so it can be left as null.
   */
  readonly groupSelector?: (availableGroups: Array<UserGroup>) => Promise<string>
  /**
   * Options to support the migration of data created using iCure versions from before 2018.
   * Leave it as false (default) unless explicitly instructed to set it to true by the iCure team.
   */
  readonly autoCreateEncryptionKeyForExistingLegacyData?: boolean
  /**
   * Implementation of key storage to use.
   * If not provided the sdk will store the keys in the StorageFacade provided to the api initialization method.
   */
  readonly keyStorage?: KeyStorageFacade | CardinalKeyStorageOptions
  /**
   * Custom crypto strategies. If not provided the sdk will use crypto strategies that:
   * - Allow for the creation of a new key of the data owner
   * - Do not use any custom key recovery solutions
   * - Considers any keys recovered using iCure's recovery methods as unverified
   * - Considers all public keys of other data owners as verified
   * - Considers patients as anonymous data owners
   */
  readonly cryptoStrategies?: CryptoStrategies
  /**
   * Patcher for the decrypted entities json.
   * This allows adapting to changes in the data model of entities even if the changes are done to the encrypted part
   * of the entity.
   */
  readonly jsonPatcher?: JsonPatcher
  /**
   * If true, on deserialization of data coming from the backend or from the decrypted content of an entity any
   * field that is not present in the data model will be ignored.
   *
   * Note that updating an entity where some fields were ignored during deserialization will result in data loss.
   *
   * If the ignored keys are coming from the encrypted content of an entity you can provide a {@link jsonPatcher}
   * to specify how the unknown fields should be migrated.
   *
   * This behaviour is disabled by default (strict by default).
   */
  readonly ignoreUnknownFields?: boolean
  /**
   * If not null the SDK will immediately set the data owner scope to the provided value after login.
   */
  readonly dataOwnerScope?: string
  /**
   * How the lists of entities returned by the read endpoints of the backend are decoded.
   * Refer to {@link EntityListDecodingStrategy}. Defaults to {@link EntityListDecodingStrategy.Strict}.
   */
  readonly entityListDecodingStrategy?: EntityListDecodingStrategy
  /**
   * The default {@link AnonymousDataOwnerNotificationMode} of each entity type, used by the methods that write entities
   * supporting subscriptions when their `notificationMode` parameter is undefined. Refer to
   * {@link AnonymousDataOwnerNotificationModes}.
   *
   * Defaults to {@link AnonymousDataOwnerNotificationMode.None} for all entity types.
   */
  readonly defaultAnonymousDataOwnerNotificationModes?: AnonymousDataOwnerNotificationModes
}

export interface BasicSdkOptions {
  /**
   * Configure which fields of entities should be encrypted
   */
  readonly encryptedFields?: EncryptedFieldsConfiguration
  /**
   * Service for encryption primitives.
   */
  readonly cryptoService?: PartialXCryptoService
  /**
   * An instance of iCure SDK is initialized for working as a specific user in a single group.
   * However, the user credentials may match multiple users in different groups (but at most one per group).
   * If that is the case, this function will be used to pick the actual user for which the sdk will be initialized.
   *
   * This is mandatory in multi-group applications, where a single user could exist in multiple groups.
   * If this parameter is null and the user credentials match multiple users the api initialisation will fail.
   * In single-group applications this parameter won't be used, so it can be left as null.
   */
  readonly groupSelector?: (availableGroups: Array<UserGroup>) => Promise<string>
  /**
   * If true, on deserialization of data coming from the backend or from the decrypted content of an entity any
   * field that is not present in the data model will be ignored.
   *
   * Note that updating an entity where some fields were ignored during deserialization will result in data loss.
   *
   * This behaviour is disabled by default (strict by default).
   */
  readonly ignoreUnknownFields?: boolean
  /**
   * If not null the SDK will immediately set the data owner scope to the provided value after login.
   */
  readonly dataOwnerScope?: string
  /**
   * Refer to {@link SdkOptions.entityListDecodingStrategy }
   */
  readonly entityListDecodingStrategy?: EntityListDecodingStrategy
  /**
   * Refer to {@link SdkOptions.defaultAnonymousDataOwnerNotificationModes }
   */
  readonly defaultAnonymousDataOwnerNotificationModes?: AnonymousDataOwnerNotificationModes
}

/**
 * Optional parameters used in the conversion from a basic sdk to a full sdk.
 */
export interface BasicToFullSdkOptions {
  /**
   * Refer to {@link SdkOptions.useHierarchicalDataOwners }
   */
  readonly useHierarchicalDataOwners?: boolean
  /**
   * Refer to {@link SdkOptions.createTransferKeys }
   */
  readonly createTransferKeys?: boolean
  /**
   * Refer to {@link SdkOptions.autoCreateEncryptionKeyForExistingLegacyData }
   */
  readonly autoCreateEncryptionKeyForExistingLegacyData?: boolean
  /**
   * Refer to {@link SdkOptions.keyStorage }
   */
  readonly keyStorage?: KeyStorageFacade | CardinalKeyStorageOptions
  /**
   * Refer to {@link SdkOptions.cryptoStrategies }
   */
  readonly cryptoStrategies?: CryptoStrategies
  /**
   * Refer to {@link SdkOptions.jsonPatcher }
   */
  readonly jsonPatcher?: JsonPatcher
}


export interface AnonymousSdkOptions {
  /**
   * If true, on deserialization of data coming from the backend or from the decrypted content of an entity any
   * field that is not present in the data model will be ignored.
   *
   * Note that updating an entity where some fields were ignored during deserialization will result in data loss.
   *
   * This behaviour is disabled by default (strict by default).
   */
  readonly ignoreUnknownFields?: boolean
  /**
   * Refer to {@link SdkOptions.entityListDecodingStrategy }
   */
  readonly entityListDecodingStrategy?: EntityListDecodingStrategy
}

/**
 * Strategy used to decode the lists of entities returned by the read endpoints of the backend (get by ids, filter,
 * find, list, ...).
 */
export type EntityListDecodingStrategy = typeof EntityListDecodingStrategy.Strict | EntityListDecodingStrategy.DiscardMalformed

export namespace EntityListDecodingStrategy {
  /**
   * If an entity of the list can't be deserialized the whole request fails. This is the default behaviour.
   */
  export const Strict: {
    readonly $ktClass: 'com.icure.cardinal.sdk.options.EntityListDecodingStrategy.Strict'
  } = {
    $ktClass: 'com.icure.cardinal.sdk.options.EntityListDecodingStrategy.Strict'
  }

  /**
   * The entities of the list that can't be deserialized are dropped from the result instead of failing the whole
   * request, and {@link handler} is called once for each dropped entity. Methods returning lists may then return fewer
   * entities than requested, and pages may contain fewer rows than their limit.
   *
   * Single entity reads, write operations and the entities used internally by the crypto layer are never affected.
   * Only type mismatches inside a valid json are recoverable: a response that is not valid json still fails.
   * If {@link handler} throws, the request fails with that error.
   *
   * The `json` of the entity contains all its non-encrypted data, including personal data: avoid logging it as is.
   */
  export class DiscardMalformed {
    readonly $ktClass: 'com.icure.cardinal.sdk.options.EntityListDecodingStrategy.DiscardMalformed' =
      'com.icure.cardinal.sdk.options.EntityListDecodingStrategy.DiscardMalformed'

    constructor(readonly handler: (entity: MalformedEntity) => void) {}
  }
}

/**
 * An entity returned by the backend in a list that could not be deserialized and was discarded.
 */
export interface MalformedEntity {
  /**
   * Serial name of the expected type of the entity, e.g. "com.icure.cardinal.sdk.model.EncryptedPatient".
   */
  readonly entityType: string
  /**
   * Id of the entity, if it could be read from its raw json.
   */
  readonly entityId: string | undefined
  /**
   * The raw json of the entity, as returned by the backend.
   */
  readonly json: any
  /**
   * Message of the deserialization error.
   */
  readonly error: string
  /**
   * Url of the request that returned the entity.
   */
  readonly requestUrl: string
}

export interface EncryptedFieldsConfiguration {
  readonly accessLog?: Array<string>
  readonly calendarItem?: Array<string>
  readonly contact?: Array<string>
  readonly service?: Array<string>
  readonly healthElement?: Array<string>
  readonly maintenanceTask?: Array<string>
  readonly patient?: Array<string>
  readonly message?: Array<string>
  readonly topic?: Array<string>
  readonly document?: Array<string>
  readonly form?: Array<string>
  readonly receipt?: Array<string>
  readonly classification?: Array<string>
  readonly timeTable?: Array<string>
  readonly invoice?: Array<string>
}

/**
 * Provides methods to patch the json representing a certain type of entity after decryption and before validation and
 * proper deserialization.
 * Each of these methods takes in input the parsed json of the decrypted entity and must return the patched json.
 * All the patchers are optional, if you don't define a patcher the json of the entity will be used by the sdk as is
 * without any patching.
 *
 *
 */
export interface JsonPatcher {
  /**
   * Patches the decrypted json of an AccessLog
   */
  readonly patchAccessLog?: ((json: any) => any)
  /**
   * Patches the decrypted json of a CalendarItem
   */
  readonly patchCalendarItem?: ((json: any) => any)
  /**
   * Patches the decrypted json of a Contact
   */
  readonly patchContact?: ((json: any) => any)
  /**
   * Patches the decrypted json of a Service.
   * This method is used only when a service is retrieved by itself, without the rest of the contact.
   * Services retrieved as part of a contact should be patched as part of {@link patchContact}
   */
  readonly patchIndividualService?: ((json: any) => any)
  /**
   * Patches the decrypted json of a HealthElement
   */
  readonly patchHealthElement?: ((json: any) => any)
  /**
   * Patches the decrypted json of a MaintenanceTask
   */
  readonly patchMaintenanceTask?: ((json: any) => any)
  /**
   * Patches the decrypted json of a Patient
   */
  readonly patchPatient?: ((json: any) => any)
  /**
   * Patches the decrypted json of a Message
   */
  readonly patchMessage?: ((json: any) => any)
  /**
   * Patches the decrypted json of a Topic
   */
  readonly patchTopic?: ((json: any) => any)
  /**
   * Patches the decrypted json of a Document
   */
  readonly patchDocument?: ((json: any) => any)
  /**
   * Patches the decrypted json of a Form
   */
  readonly patchForm?: ((json: any) => any)
  /**
   * Patches the decrypted json of a Receipt
   */
  readonly patchReceipt?: ((json: any) => any)
  /**
   * Patches the decrypted json of a Classification
   */
  readonly patchClassification?: ((json: any) => any)
  /**
   * Patches the decrypted json of a TimeTable
   */
  readonly patchTimeTable?: ((json: any) => any)
  /**
   * Patches the decrypted json of a Invoice
   */
  readonly patchInvoice?: ((json: any) => any)
}

/**
 * The default {@link AnonymousDataOwnerNotificationMode} of each entity type that supports subscriptions, used by the
 * methods that write entities of that type when their `notificationMode` parameter is undefined.
 *
 * All the modes default to {@link AnonymousDataOwnerNotificationMode.None}: anonymous data owners (usually patients)
 * don't receive the events of their subscriptions for changes made by other data owners. Set the mode of an entity type
 * to {@link AnonymousDataOwnerNotificationMode.Required} or {@link AnonymousDataOwnerNotificationMode.Available} if
 * your application uses subscriptions to that entity type for anonymous data owners.
 */
export interface AnonymousDataOwnerNotificationModes {
  readonly calendarItem?: AnonymousDataOwnerNotificationMode
  readonly contact?: AnonymousDataOwnerNotificationMode
  readonly healthElement?: AnonymousDataOwnerNotificationMode
  readonly maintenanceTask?: AnonymousDataOwnerNotificationMode
  readonly message?: AnonymousDataOwnerNotificationMode
  readonly patient?: AnonymousDataOwnerNotificationMode
  readonly topic?: AnonymousDataOwnerNotificationMode
}
