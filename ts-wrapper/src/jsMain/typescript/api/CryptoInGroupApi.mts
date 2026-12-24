// auto-generated file
import {EntityWithEncryptionMetadataTypeName} from '../crypto/entities/EntityWithEncryptionMetadataTypeName.mjs';
import {RawDecryptedExchangeData} from '../crypto/entities/RawDecryptedExchangeData.mjs';
import {EntityReferenceInGroup} from '../model/EntityReferenceInGroup.mjs';


export interface CryptoInGroupApi {

	keylessCreateExchangeDataTo(groupId: string | undefined,
			delegate: EntityReferenceInGroup): Promise<RawDecryptedExchangeData>;

	/**
	 *
	 *  @param groupId the id of the group where the access control keys will be used.
	 *  @param entityType the type of entity to get access control keys for.
	 *  @return a List containing all the access control keys for an entity type in a specific group. This method returns a non-empty list
	 *  only if the current data owner is not anonymous
	 */
	getAccessControlKeys(groupId: string | undefined,
			entityType: EntityWithEncryptionMetadataTypeName): Promise<Array<string>>;

	/**
	 *
	 *  Checks if there is new exchange data that the current data owner can use in a specific group, and if so adds it to the
	 *  cache of the SDK.
	 *
	 *  Only relevant for anonymous data owners (data owners that use anonymous delegations, according to the crypto
	 *  strategies, usually patients): the SDK loads all their exchange data when it is initialized, and then only looks
	 *  for new exchange data when needed.
	 *  For explicit data owners exchange data is loaded on demand, so there is nothing to discover: this method does
	 *  nothing and returns false.
	 *
	 *  The SDK automatically checks for new exchange data when it fails to decrypt an entity because it doesn't know the
	 *  exchange data that the entity uses, for example when it receives an entity through a subscription. You don't need
	 *  to call this method in that case.
	 *  Instead, you should use this method to discover data that was shared with the current data owner after the SDK
	 *  was initialized, and that the application was not notified about: for example when the application starts or
	 *  resumes from the background, or periodically.
	 *
	 *  Unlike [CryptoApi.forceReload], this method doesn't reload all the exchange data and keys: it only retrieves the
	 *  exchange data that was created or modified since the latest known exchange data.
	 *
	 *  Requires a backend version that supports the retrieval of exchange data modified after a certain time.
	 *
	 *  @param groupId the id of the group where to look for new exchange data, null for the group of the SDK.
	 *  @return true if at least one exchange data that the current data owner could not use before can now be used, for
	 *  example newly shared exchange data, or known exchange data that became decryptable.
	 *  For anonymous data owners the access control keys that the SDK sends with every request come from the exchange
	 *  data, so if this method returns true, repeating a query could return entities that it didn't return before, and
	 *  entities that could not be decrypted before may now be decryptable.
	 */
	checkForNewExchangeData(groupId: string | undefined): Promise<boolean>;

}
