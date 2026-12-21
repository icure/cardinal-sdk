package com.icure.cardinal.sdk.api

import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.cardinal.sdk.crypto.entities.ExchangeDataInjectionDetails
import com.icure.cardinal.sdk.crypto.entities.RawDecryptedExchangeData
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.model.specializations.KeypairFingerprintV1String
import com.icure.cardinal.sdk.model.specializations.Pkcs8Bytes
import com.icure.cardinal.sdk.model.specializations.SpkiHexString
import com.icure.cardinal.sdk.utils.DefaultValue


/**
 * Gives access to cryptographic operations that should be managed by the user, such as the creation of recovery data for keys.
 */
interface CryptoApi {
	val shamirKeysManager: ShamirKeysManagerApi
	val inGroup: CryptoInGroupApi

	/**
	 * @param entityType the type of entity to get access control keys for.
	 * @return a List containing all the access control keys for an entity type in the current group. This method returns a non-empty list
	 * only if the current data owner is not anonymous
	 */
	suspend fun getAccessControlKeys(entityType: EntityWithEncryptionMetadataTypeName): List<String>

	/**
	 * Clears the cache of the api and reloads the user keys and exchange keys.
	 * In some cases this method could allow users to retrieve and decrypt data that was shared with them after the api
	 * instantiation or last reload.
	 */
	suspend fun forceReload()

	/**
	 * Checks if there is new exchange data that the current data owner can use, and if so adds it to the
	 * cache of the SDK.
	 *
	 * Only relevant for anonymous data owners (data owners that use anonymous delegations, according to the crypto
	 * strategies, usually patients): the SDK loads all their exchange data when it is initialized, and then only looks
	 * for new exchange data when needed.
	 * For explicit data owners exchange data is loaded on demand, so there is nothing to discover: this method does
	 * nothing and returns false.
	 *
	 * The SDK automatically checks for new exchange data when it fails to decrypt an entity because it doesn't know the
	 * exchange data that the entity uses, for example when it receives an entity through a subscription. You don't need
	 * to call this method in that case.
	 * Instead, you should use this method to discover data that was shared with the current data owner after the SDK
	 * was initialized, and that the application was not notified about: for example when the application starts or
	 * resumes from the background, or periodically.
	 *
	 * Unlike [CryptoApi.forceReload], this method doesn't reload all the exchange data and keys: it only retrieves the
	 * exchange data that was created or modified since the latest known exchange data.
	 *
	 * @return true if at least one exchange data that the current data owner could not use before can now be used, for
	 * example newly shared exchange data, or known exchange data that became decryptable.
	 * For anonymous data owners the access control keys that the SDK sends with every request come from the exchange
	 * data, so if this method returns true, repeating a query could return entities that it didn't return before, and
	 * entities that could not be decrypted before may now be decryptable.
	 */
	suspend fun checkForNewExchangeData(): Boolean

	/**
	 * Get the available keys for the data owner associated to the instance of the SDK and, if using hierarchical data
	 * owners, also its parents.
	 * Note that the result does not necessarily include the keys of the current user's data owner: this might be the
	 * case if the SDK was initialized using the "parent delegator", "keyless", or "child-scoped" modes.
	 * The result is an (unordered) map containing all the available private keys, indexed by their data owner id and
	 * fingerprint.
	 * @param filterTrustedKeys if true (default) only keys fully trusted by this instance of the sdk will be returned.
	 * Otherwise, also unverified keys may be returned.
	 * @return the available keys
	 */
	suspend fun availableKeys(
		@DefaultValue("true")
		filterTrustedKeys: Boolean = true
	): Map<String, Map<KeypairFingerprintV1String, Pkcs8Bytes>>

	suspend fun keylessCreateExchangeDataTo(
		delegate: String
	): RawDecryptedExchangeData

	/**
	 * Allows injecting exchange data that would not be readable or decryptable by the SDK otherwise.
	 * IMPORTANT: the SDK will not check that the provided exchange data details are valid for the provided exchange data
	 * id. Providing invalid details could cause permanent corruption of data.
	 * @param details the details of the exchange data to inject. Set verified to true to allow this data to be used for
	 * encryption of new entity.
	 * @param reEncryptWithOwnKeys can only be true if the api wasn't initialized in keyless mode. If true the injected
	 * data will be re-encrypted with also the current data owner key, allowing to access it in future instances without
	 * having to re-inject it (as long as the instance has access to the current private key).
	 */
	suspend fun injectExchangeData(
		groupId: String?,
		details: List<ExchangeDataInjectionDetails>,
		reEncryptWithOwnKeys: Boolean
	)

	/**
	 * Make sure that a data owner that is a member of the same simple-type group as the current data owner has access
	 * to all the exchange data of that group.
	 *
	 * [sharedSimpleDataOwnerGroupId] must be a simple-type data owner group, of the same data-owner-type as the current
	 * delegator actor, and both the current delegator actor data owner and the [delegate] data owner must be directly
	 * or indirectly through transitive links members of the [sharedSimpleDataOwnerGroupId] group; if they are not this
	 * method fails with a [IllegalArgumentException] without applying any change to the exchange data.
	 *
	 * If [delegatePublicKey] is null this method will simply check that for each exchange data of the group there is
	 * also a piece for the [delegate] data owner. If [delegatePublicKey] is not null this method will also check that
	 * the piece for the [delegate] data owner contains entries for the provided public key.
	 *
	 * This method returns true if all exchange data that was found for [sharedSimpleDataOwnerGroupId] could be
	 * successfully reshared with the [delegate] data owner, false if some data could not be shared (failed to update
	 * it, or there is no piece that the current sdk could decrypt); this method will do its best effort to share as
	 * much as possible (does not stop on the first failure)
	 */
	suspend fun ensureHasAccessToSharedSimpleDataOwnerGroupExchangeData(
		delegate: String,
		sharedSimpleDataOwnerGroupId: String,
		@DefaultValue("null")
		delegatePublicKey: SpkiHexString? = null,
	): Boolean
}

interface CryptoInGroupApi {
	suspend fun keylessCreateExchangeDataTo(
		groupId: String?,
		delegate: EntityReferenceInGroup
	): RawDecryptedExchangeData

	/**
	 * @param groupId the id of the group where the access control keys will be used.
	 * @param entityType the type of entity to get access control keys for.
	 * @return a List containing all the access control keys for an entity type in a specific group. This method returns a non-empty list
	 * only if the current data owner is not anonymous
	 */
	suspend fun getAccessControlKeys(groupId: String?, entityType: EntityWithEncryptionMetadataTypeName): List<String>

	/**
	 * Checks if there is new exchange data that the current data owner can use in a specific group, and if so adds it to the
	 * cache of the SDK.
	 *
	 * Only relevant for anonymous data owners (data owners that use anonymous delegations, according to the crypto
	 * strategies, usually patients): the SDK loads all their exchange data when it is initialized, and then only looks
	 * for new exchange data when needed.
	 * For explicit data owners exchange data is loaded on demand, so there is nothing to discover: this method does
	 * nothing and returns false.
	 *
	 * The SDK automatically checks for new exchange data when it fails to decrypt an entity because it doesn't know the
	 * exchange data that the entity uses, for example when it receives an entity through a subscription. You don't need
	 * to call this method in that case.
	 * Instead, you should use this method to discover data that was shared with the current data owner after the SDK
	 * was initialized, and that the application was not notified about: for example when the application starts or
	 * resumes from the background, or periodically.
	 *
	 * Unlike [CryptoApi.forceReload], this method doesn't reload all the exchange data and keys: it only retrieves the
	 * exchange data that was created or modified since the latest known exchange data.
	 *
	 * Requires a backend version that supports the retrieval of exchange data modified after a certain time.
	 *
	 * @param groupId the id of the group where to look for new exchange data, null for the group of the SDK.
	 * @return true if at least one exchange data that the current data owner could not use before can now be used, for
	 * example newly shared exchange data, or known exchange data that became decryptable.
	 * For anonymous data owners the access control keys that the SDK sends with every request come from the exchange
	 * data, so if this method returns true, repeating a query could return entities that it didn't return before, and
	 * entities that could not be decrypted before may now be decryptable.
	 */
	suspend fun checkForNewExchangeData(groupId: String?): Boolean
}
