import {PartialXCryptoService} from "../crypto/CryptoService.mjs";
import {UserGroup} from "../model/UserGroup.mjs";
import {KeyStorageFacade} from "../storage/StorageFacade.mjs";
import {CryptoStrategies} from "../crypto/CryptoStrategies.mjs";
import {CardinalKeyStorageOptions} from "../cardinal-sdk-ts.mjs";
import {DecryptedJsonStrictness} from "./DecryptedJsonStrictness.mjs";

export interface SdkOptions {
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
   * If true, on deserialization of data coming from the backend any field that is not present in the data model will
   * be ignored.
   *
   * If false any unknown field will cause the deserialization to fail. This can happen if:
   * - You are using data that was created using the legacy iCure typescript SDK (pre-cardinal).
   * - A new field has been added to the data model, and a new version of your application already uses the new field,
   *   but this instance still depends on an older version of the SDK.
   *
   * Note that updating an entity where some fields were ignored during deserialization will potentially result in
   * data loss.
   *
   * If a custom [HttpSdkOptions.httpClientJson] is provided, this option must be unconfigured (null) or match the
   * ignoreUnknownKeys configuration of that.
   * If no [HttpSdkOptions.httpClientJson] is configured the default for this behaviour is disabled by default (strict
   * by default).
   */
  readonly ignoreUnknownFields?: boolean
  /**
   * If not null the SDK will immediately set the data owner scope to the provided value after login.
   */
  readonly dataOwnerScope?: string
  /**
   * Specifies how strict json decoding should be when decoding the encrypted content of an entity that is not using
   * the versioned data model (created before cardinal 3.0). For all entities that are already using the versioned
   * data model the decoding is always equivalent to [DecryptedJsonStrictness.IgnoreBadValues].
   *
   * We recommend to use [DecryptedJsonStrictness.Strict]:
   * - If your application does not depend on data coming from the legacy iCure typescript SDK then your application
   *   will not have content that is invalid for cardinal
   * - If your application uses data from the legacy iCure typescript SDK AND that data is not fully supported by
   *   cardinal you can detect it before potentially destroying part of its content. A future version of cardinal
   *   will allow you to specify a "patcher" that can modify the encrypted content before cardinal tries to interpret
   *   it so that you can migrate the existing data to a format understandable by cardinal.
   *
   * When [ignoreUnknownFields] is false or defaults to false then this defaults to [DecryptedJsonStrictness.Strict],
   * else it defaults to [DecryptedJsonStrictness.IgnoreUnknownFields].
   *
   * It is still possible to override the default with any value of [DecryptedJsonStrictness] regardless of the value
   * of [ignoreUnknownFields].
   */
  readonly unversionedEntitiesDecryptedJsonStrictness?: DecryptedJsonStrictness
  /**
   * How the lists of entities returned by the read endpoints of the backend are decoded.
   * Refer to {@link EntityListDecodingStrategy}. Defaults to {@link EntityListDecodingStrategy.Strict}.
   */
  readonly entityListDecodingStrategy?: EntityListDecodingStrategy
  /**
   * The version of the design doc schema (custom views) to use. If undefined, the latest version available on the
   * group is used.
   */
  readonly designDocSchemaVersion?: number
}

export interface BasicSdkOptions {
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
   * If true, on deserialization of data coming from the backend any field that is not present in the data model will
   * be ignored.
   *
   * If false any unknown field will cause the deserialization to fail. This can happen if:
   * - You are using data that was created using the legacy iCure typescript SDK (pre-cardinal).
   * - A new field has been added to the data model, and a new version of your application already uses the new field,
   *   but this instance still depends on an older version of the SDK.
   *
   * Note that updating an entity where some fields were ignored during deserialization will potentially result in
   * data loss.
   *
   * If a custom [HttpSdkOptions.httpClientJson] is provided, this option must be unconfigured (null) or match the
   * ignoreUnknownKeys configuration of that.
   * If no [HttpSdkOptions.httpClientJson] is configured the default for this behaviour is disabled by default (strict
   * by default).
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
   * Refer to {@link SdkOptions.designDocSchemaVersion }
   */
  readonly designDocSchemaVersion?: number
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
   * Refer to {@link SdkOptions.unversionedEntitiesDecryptedJsonStrictness }
   */
  readonly unversionedEntitiesDecryptedJsonStrictness?: DecryptedJsonStrictness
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
