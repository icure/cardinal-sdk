package com.icure.cardinal.sdk.crypto.impl

import com.icure.cardinal.sdk.crypto.BaseSecurityMetadataDecryptor
import com.icure.cardinal.sdk.crypto.ExchangeDataManager
import com.icure.cardinal.sdk.crypto.ExchangeDataMapManager
import com.icure.cardinal.sdk.crypto.ExchangeKeysManager
import com.icure.cardinal.sdk.crypto.SecureDelegationsEncryption
import com.icure.cardinal.sdk.crypto.UserEncryptionKeysManager
import com.icure.cardinal.sdk.crypto.entities.DecryptedMetadataDetails
import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.cardinal.sdk.crypto.entities.ExchangeDataWithPotentiallyDecryptedContent
import com.icure.cardinal.sdk.crypto.entities.ExchangeDataWithUnencryptedContent
import com.icure.cardinal.sdk.crypto.entities.SdkBoundGroup
import com.icure.cardinal.sdk.crypto.entities.SecureDelegationMembersDetails
import com.icure.cardinal.sdk.crypto.entities.SecurityMetadataType
import com.icure.cardinal.sdk.crypto.entities.resolve
import com.icure.cardinal.sdk.crypto.entities.selfIdsAsReferenceStringsForEntityGroup
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.model.base.HasEncryptionMetadata
import com.icure.cardinal.sdk.model.embed.AccessLevel
import com.icure.cardinal.sdk.model.embed.Delegation
import com.icure.cardinal.sdk.model.embed.SecureDelegation
import com.icure.cardinal.sdk.model.specializations.SecureDelegationKeyString
import com.icure.kryptom.crypto.CryptoService
import com.icure.utils.InternalIcureApi
import com.icure.cardinal.sdk.utils.getLogger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

@InternalIcureApi
internal class BaseSecurityMetadataDecryptorImpl(
	private val boundGroup: SdkBoundGroup?,
	private val cryptoService: CryptoService,
	private val exchangeKeysManager: ExchangeKeysManager,
	private val exchangeDataManager: ExchangeDataManager,
	private val secureDelegationsEncryption: SecureDelegationsEncryption,
	private val exchangeDataMap: ExchangeDataMapManager,
	private val encryptionKeysManager: UserEncryptionKeysManager
) : BaseSecurityMetadataDecryptor {
	private companion object {
		val log = getLogger("BaseSecurityMetadataDecryptor")
	}

	override suspend fun <T : Any> decryptLegacyDelegations(
		entitiesGroupId: String?,
		entities: Collection<HasEncryptionMetadata>,
		entitiesType: EntityWithEncryptionMetadataTypeName,
		dataOwnersHierarchySubset: Set<String>,
		metadataType: SecurityMetadataType<T>
	): Map<String, Set<T>> {
		require(dataOwnersHierarchySubset.isNotEmpty()) { "Data owners hierarchy subset can't be empty" }
		// Legacy delegations use only cached data, no need to operate in bulk
		return entities.associate { e ->
			e.id to extractFromLegacyDelegations(
				entitiesGroupId,
				e,
				dataOwnersHierarchySubset,
				metadataType
			).map {
				it.value
			}.toSet()
		}
	}

	private suspend fun <T : Any> extractFromLegacyDelegations(
		entitiesGroupId: String?,
		entity: HasEncryptionMetadata,
		dataOwnersHierarchySubset: Set<String>,
		metadataType: SecurityMetadataType<T>
	): List<DecryptedMetadataDetails<T>> = if (boundGroup.resolve(entitiesGroupId) != null) {
		// Legacy delegations don't support inter-group sharing
		emptyList()
	} else {
		metadataType.extractLegacyDelegations(entity).flatMap { (delegateId, delegations) ->
			populateLegacyDelegationDelegate(
				delegateId,
				if (delegateId in dataOwnersHierarchySubset) {
					delegations
				} else {
					delegations.filterTo(mutableSetOf()) { it.owner in dataOwnersHierarchySubset }
				}
			)
		}.mapNotNull { delegation ->
			tryDecryptLegacyDelegation(delegation, metadataType)?.let { decryptedValue ->
				DecryptedMetadataDetails(
					metadataType.mapLegacyDecrypted(decryptedValue),
					setOfNotNull(
						delegation.delegatedTo,
						delegation.owner,
					).mapTo(mutableSetOf()) {
						EntityReferenceInGroup(it, null)
					}
				)
			}
		}
	}

	private fun populateLegacyDelegationDelegate(delegateId: String, delegations: Set<Delegation>): Set<Delegation> {
		return delegations.mapTo(mutableSetOf()) {
			if (it.delegatedTo == delegateId) it else it.copy(delegatedTo = delegateId)
		}
	}

	private suspend fun tryDecryptLegacyDelegation(
		delegation: Delegation,
		metadataType: SecurityMetadataType<*>
	): String? {
		if (delegation.key == null) {
			return null
		}
		if (delegation.owner == null || delegation.delegatedTo == null) {
			return null
		}
		val exchangeKeys = exchangeKeysManager.getDecryptionExchangeKeysFor(
			delegatorId = delegation.owner,
			delegateId = delegation.delegatedTo,
		)
		return exchangeKeys.firstNotNullOfOrNull {
			currentCoroutineContext().ensureActive()
			kotlin.runCatching {
				// Format of encrypted key for any delegation should be entityId:key, but with the merging of entities the entityId might not match the
				// current id. As a checksum we are only verifying that the decrypted bytes can be represented as a string with exactly one ':'.
				// Additionally, we also have a validator that is specific for each type of delegation content (encryption key, secret id, ...)
				cryptoService.aes.decrypt(delegation.key.decodedBytes(), it)
					.decodeToString().split(":").takeIf { it.size == 2 }?.last()
					?.takeIf { metadataType.validateLegacyDecrypted(it) }
			}.getOrNull()
		}
	}

	override suspend fun <T : Any> decryptSecureDelegationsUsingCache(
		entitiesGroupId: String?,
		entities: Collection<HasEncryptionMetadata>,
		entitiesType: EntityWithEncryptionMetadataTypeName,
		dataOwnersHierarchySubset: Set<String>,
		metadataType: SecurityMetadataType<T>
	): Map<String, Set<T>> {
		val dataOwnersHierarchyReferences = selfHierarchyIdsAsReferenceStrings(
			dataOwnersHierarchySubset,
			entitiesGroupId
		)
		val toSearchById = mutableSetOf<String>()
		val toSearchByDelegationKey = mutableSetOf<SecureDelegationKeyString>()
		entities.forEach { e ->
			e.securityMetadata?.secureDelegations?.forEach { (delegationKey, delegation) ->
				if (
					delegation.delegator == null ||
					delegation.delegate == null ||
					delegation.delegator in dataOwnersHierarchyReferences ||
					delegation.delegate in dataOwnersHierarchyReferences
				) {
					if (delegation.exchangeDataId != null) {
						toSearchById.add(delegation.exchangeDataId)
					} else {
						toSearchByDelegationKey.add(delegationKey)
					}
				}
			}
		}
		val cacheStateBeforeLookup = exchangeDataManager.getCacheStateToken(entitiesGroupId)
		var cachedByExchangeDataId = exchangeDataManager.getDecryptionDataByExchangeDataGroupIds(
			entitiesGroupId,
			toSearchById,
			false
		)
		var cachedByDelegationKey = exchangeDataManager.getCachedDecryptionDataKeyByAccessControlHash(
			entitiesGroupId,
			toSearchByDelegationKey,
		)
		if (refreshExchangeDataIfNoUsableDelegation(entitiesGroupId, entities, dataOwnersHierarchyReferences, cacheStateBeforeLookup)) {
			cachedByExchangeDataId = exchangeDataManager.getDecryptionDataByExchangeDataGroupIds(
				entitiesGroupId,
				toSearchById,
				false
			)
			cachedByDelegationKey = exchangeDataManager.getCachedDecryptionDataKeyByAccessControlHash(
				entitiesGroupId,
				toSearchByDelegationKey
			)
		}
		return entities.associate { entity ->
			entity.id to entity.securityMetadata?.secureDelegations?.flatMapTo(mutableSetOf()) { (delegationKey, delegation) ->
				val cached =
					if (delegation.exchangeDataId != null)
						cachedByExchangeDataId[delegation.exchangeDataId]
					else
						cachedByDelegationKey[delegationKey]
				val exchangeKey = cached?.unencryptedContent?.exchangeKey
				if (
					exchangeKey != null && (
						cached.exchangeData.delegate in dataOwnersHierarchyReferences ||
							cached.exchangeData.delegator in dataOwnersHierarchyReferences
					)
				) {
					metadataType.decryptSecureDelegation(delegation, exchangeKey, secureDelegationsEncryption)
				} else emptySet()
			}.orEmpty()
		}
	}

	override suspend fun <T : Any> decryptSecureDelegationsUsingKnownExchangeData(
		entitiesGroupId: String?,
		entities: Collection<HasEncryptionMetadata>,
		entitiesType: EntityWithEncryptionMetadataTypeName,
		dataOwnersHierarchySubset: Set<String>,
		metadataType: SecurityMetadataType<T>
	): Map<String, Set<T>> {
		val dataOwnersHierarchyReferences = selfHierarchyIdsAsReferenceStrings(
			dataOwnersHierarchySubset,
			entitiesGroupId
		)
		val toSearchById = entities.flatMapTo(mutableSetOf()) { e ->
			e.securityMetadata?.secureDelegations?.values?.mapNotNull { delegation ->
				if (
					(
						delegation.delegate in dataOwnersHierarchyReferences ||
						delegation.delegator in dataOwnersHierarchyReferences
					) && delegation.exchangeDataId != null && metadataType.hasValueIn(delegation)
				) {
					delegation.exchangeDataId
				} else null
			}.orEmpty()
		}
		val retrievedByExchangeDataId = if (toSearchById.isNotEmpty()) exchangeDataManager.getDecryptionDataByExchangeDataGroupIds(
			entitiesGroupId,
			toSearchById,
			true
		) else emptyMap()
		return entities.associate { entity ->
			entity.id to entity.securityMetadata?.secureDelegations?.values?.flatMapTo(mutableSetOf()) { delegation ->
				val cached =
					if (delegation.exchangeDataId != null)
						retrievedByExchangeDataId[delegation.exchangeDataId]
					else
						null
				val exchangeKey = cached?.unencryptedContent?.exchangeKey
				if (exchangeKey != null) {
					metadataType.decryptSecureDelegation(delegation, exchangeKey, secureDelegationsEncryption)
				} else emptySet()
			}.orEmpty()
		}
	}

	override suspend fun <T : Any> decryptSecureDelegationsUsingExchangeDataMap(
		entitiesGroupId: String?,
		entities: Collection<HasEncryptionMetadata>,
		entitiesType: EntityWithEncryptionMetadataTypeName,
		dataOwnersHierarchySubset: Set<String>,
		metadataType: SecurityMetadataType<T>
	): Map<String, Set<T>> {
		val dataOwnersHierarchyReferences = selfHierarchyIdsAsReferenceStrings(
			dataOwnersHierarchySubset,
			entitiesGroupId
		)
		val toSearchByDelegationKey = entities.flatMapTo(mutableSetOf()) { e ->
			e.securityMetadata?.secureDelegations?.mapNotNull { (delegationKey, delegation) ->
				if (
					(
						delegation.delegate in dataOwnersHierarchyReferences ||
							delegation.delegator in dataOwnersHierarchyReferences
					) && delegation.exchangeDataId == null && metadataType.hasValueIn(delegation)
				) {
					// Note: if the data owner was anonymous we already got the data before.
					delegationKey
				} else null
			}.orEmpty()
		}
		// Note cached could have more than what was cached at decryptSecureDelegationsUsingCache in case of parallel requests
		val alreadyCached = exchangeDataManager.getCachedDecryptionDataKeyByAccessControlHash(
			entitiesGroupId,
			toSearchByDelegationKey
		)
		val exchangeDataIdByDelegationKey = getExchangeDataMapsAndDecrypt(
			entitiesGroupId,
			toSearchByDelegationKey.filterTo(mutableSetOf()) { it !in alreadyCached }
		)
		val retrievedByExchangeDataId = if (exchangeDataIdByDelegationKey.isNotEmpty()) exchangeDataManager.getDecryptionDataByExchangeDataGroupIds(
			entitiesGroupId,
			exchangeDataIdByDelegationKey.values.toSet(),
			true
		) else emptyMap()
		return entities.associate { entity ->
			entity.id to entity.securityMetadata?.secureDelegations?.flatMapTo(mutableSetOf()) { (delegationKey, delegation) ->
				val cached = alreadyCached[delegationKey] ?:
					exchangeDataIdByDelegationKey[delegationKey]?.let { retrievedByExchangeDataId[it] }
				val exchangeKey = cached?.unencryptedContent?.exchangeKey
				if (exchangeKey != null) {
					metadataType.decryptSecureDelegation(delegation, exchangeKey, secureDelegationsEncryption)
				} else emptySet()
			}.orEmpty()
		}
	}

	override suspend fun <T : Any> decryptAll(
		entitiesGroupId: String?,
		entities: List<HasEncryptionMetadata>,
		entitiesType: EntityWithEncryptionMetadataTypeName,
		dataOwnersHierarchySubset: Set<String>,
		metadataType: SecurityMetadataType<T>
	): Map<String, List<DecryptedMetadataDetails<T>>> {
		val fromLegacyDelegations = decryptAllLegacyDelegations(
			entitiesGroupId,
			entities,
			entitiesType,
			dataOwnersHierarchySubset,
			metadataType
		)
		val fromSecureDelegations = decryptAllSecureDelegations(
			entitiesGroupId,
			entities,
			entitiesType,
			dataOwnersHierarchySubset,
			metadataType
		)
		return (fromSecureDelegations.toList() + fromLegacyDelegations.toList()).groupingBy {
			it.first
		}.aggregate { _, accumulator, element, _ ->
			if (accumulator == null) element.second else accumulator + element.second
		}
	}

	override suspend fun <T : Any> decryptAllLegacyDelegations(
		entitiesGroupId: String?,
		entities: List<HasEncryptionMetadata>,
		entitiesType: EntityWithEncryptionMetadataTypeName,
		dataOwnersHierarchySubset: Set<String>,
		metadataType: SecurityMetadataType<T>
	): Map<String, List<DecryptedMetadataDetails<T>>> =
		entities.associate {
			it.id to extractFromLegacyDelegations(
				entitiesGroupId,
				it,
				dataOwnersHierarchySubset,
				metadataType
			)
		}

	override suspend fun <T : Any> decryptAllSecureDelegations(
		entitiesGroupId: String?,
		entities: List<HasEncryptionMetadata>,
		entitiesType: EntityWithEncryptionMetadataTypeName,
		dataOwnersHierarchySubset: Set<String>,
		metadataType: SecurityMetadataType<T>
	): Map<String, List<DecryptedMetadataDetails<T>>> {
		val loadedExchangeData = loadAllExchangeDataForEntitiesSecureDelegations(
			entitiesGroupId,
			entities,
			dataOwnersHierarchySubset
		) {
			metadataType.hasValueIn(it)
		}
		return entities.associate { e ->
			e.id to e.securityMetadata?.secureDelegations?.flatMap { (delegationKey, delegation) ->
				val exchangeDataToUse = loadedExchangeData.getExchangeDataFor(delegationKey, delegation)
				exchangeDataToUse?.unencryptedContent?.exchangeKey?.let {
					metadataType.decryptSecureDelegation(delegation, it, secureDelegationsEncryption)
				}?.let { decrypted ->
					val plainMembers = setOf(
						exchangeDataToUse.exchangeData.delegate,
						exchangeDataToUse.exchangeData.delegator,
					).mapTo(mutableSetOf()) { dataOwnerReferenceString ->
						EntityReferenceInGroup.parse(
							dataOwnerReferenceString,
							entitiesGroupId,
							boundGroup
						)
					}
					decrypted.map {
						DecryptedMetadataDetails(it, plainMembers)
					}
				}.orEmpty()
			}.orEmpty()
		}
	}

	override suspend fun getSecureDelegationMemberDetails(
		entityGroupId: String?,
		entity: HasEncryptionMetadata,
		entityType: EntityWithEncryptionMetadataTypeName,
	): Map<SecureDelegationKeyString, SecureDelegationMembersDetails> {
		val loadedExchangeData = loadAllExchangeDataForEntitiesSecureDelegations(
			entityGroupId,
			listOf(entity),
			encryptionKeysManager.delegatorActorFullHierarchy().flattened()
		) {
			it.delegate == null || it.delegator == null
		}
		return entity.securityMetadata?.secureDelegations?.mapValues { (delegationKey, delegation) ->
			if (delegation.delegate != null && delegation.delegator != null) {
				SecureDelegationMembersDetails(
					delegator = EntityReferenceInGroup.parse(delegation.delegator, entityGroupId, boundGroup),
					delegate = EntityReferenceInGroup.parse(delegation.delegate, entityGroupId, boundGroup),
					fullyExplicit = true,
					accessControlSecret = null,
					accessLevel = delegation.permissions
				)
			} else {
				val exchangeData = loadedExchangeData.getExchangeDataFor(delegationKey, delegation)
				SecureDelegationMembersDetails(
					delegator = (delegation.delegator ?: exchangeData?.exchangeData?.delegator)?.let {
						EntityReferenceInGroup.parse(it, entityGroupId, boundGroup)
					},
					delegate = (delegation.delegate ?: exchangeData?.exchangeData?.delegate)?.let {
						EntityReferenceInGroup.parse(it, entityGroupId, boundGroup)
					},
					fullyExplicit = false,
					accessControlSecret = exchangeData?.unencryptedContent?.accessControlSecret,
					accessLevel = delegation.permissions
				)
			}
		}.orEmpty()
	}

	override suspend fun getEntityAccessLevel(
		entityGroupId: String?,
		entity: HasEncryptionMetadata,
		entityType: EntityWithEncryptionMetadataTypeName,
		dataOwnersHierarchySubset: Set<String>
	): AccessLevel? {
		val legacyAccess = getEntityLegacyDelegationAccessLevel(entityGroupId, entity, entityType, dataOwnersHierarchySubset)
		if (legacyAccess != null) return legacyAccess // Legacy access is always max access.
		return getEntitySecureDelegationsAccessLevel(entityGroupId, entity, entityType, dataOwnersHierarchySubset)
	}

	override suspend fun getEntityLegacyDelegationAccessLevel(
		entityGroupId: String?,
		entity: HasEncryptionMetadata,
		entityType: EntityWithEncryptionMetadataTypeName,
		dataOwnersHierarchySubset: Set<String>
	): AccessLevel? = if (
		boundGroup.resolve(entityGroupId) == null
		&& dataOwnersHierarchySubset.any { entity.delegations.containsKey(it) }
	) AccessLevel.Write else null

	override suspend fun getEntitySecureDelegationsAccessLevel(
		entityGroupId: String?,
		entity: HasEncryptionMetadata,
		entityType: EntityWithEncryptionMetadataTypeName,
		dataOwnersHierarchySubset: Set<String>
	): AccessLevel? {
		require(dataOwnersHierarchySubset.isNotEmpty()) { "`dataOwnersHierarchySubset` can't be empty" }
		val dataOwnersHierarchyReferences = selfHierarchyIdsAsReferenceStrings(
			dataOwnersHierarchySubset,
			entityGroupId
		)
		val securityMetadata = entity.securityMetadata
		if (securityMetadata == null || securityMetadata.secureDelegations.isEmpty()) return null
		// The delegations of an explicit data owner always have its id in plaintext (as delegator or delegate), while the
		// delegations of an anonymous data owner never do: they can only be found through the delegation key, using the
		// access control secrets of the cached exchange data. No mixed scenario is possible, so we look for delegations by
		// key only if no delegation explicitly involves the current data owner hierarchy.
		// An anonymous data owner may receive entities that use exchange data created after its cache was loaded (for
		// example through a subscription): if no delegation can be found with the cache, look for new exchange data and
		// try again.
		val cacheStateBeforeLookup = exchangeDataManager.getCacheStateToken(entityGroupId)
		suspend fun getAccessibleAnonymousDelegations() = exchangeDataManager.getCachedDecryptionDataKeyByAccessControlHash(
			entityGroupId,
			securityMetadata.secureDelegations.keys
		).keys.let { accessibleDelegationKeys ->
			securityMetadata.secureDelegations.mapNotNull { if (it.key in accessibleDelegationKeys) it.value else null }
		}
		val accessibleDelegations = securityMetadata.secureDelegations.values.filter {
			it.delegate in dataOwnersHierarchyReferences || it.delegator in dataOwnersHierarchyReferences
		}.takeIf { it.isNotEmpty() } ?: getAccessibleAnonymousDelegations().let { cachedAccessible ->
			if (
				cachedAccessible.isEmpty() &&
				refreshExchangeDataIfNoUsableDelegation(entityGroupId, listOf(entity), dataOwnersHierarchyReferences, cacheStateBeforeLookup)
			) {
				getAccessibleAnonymousDelegations()
			} else cachedAccessible
		}
		return when {
			accessibleDelegations.isEmpty() -> null
			accessibleDelegations.any { it.permissions == AccessLevel.Write } -> AccessLevel.Write
			else -> AccessLevel.Read
		}
	}

	override fun hasAnyValueOfType(entity: HasEncryptionMetadata, metadataType: SecurityMetadataType<*>): Boolean =
		entity.securityMetadata?.secureDelegations?.values?.any { metadataType.hasValueIn(it) } == true
			|| metadataType.extractLegacyDelegations(entity).any { it.value.isNotEmpty() }

	private fun selfHierarchyIdsAsReferenceStrings(
		dataOwnerHierarchyIds: Set<String>,
		entityGroupId: String?
	) = boundGroup.selfIdsAsReferenceStringsForEntityGroup(entityGroupId, dataOwnerHierarchyIds)

	/**
	 * Anonymous data owners keep a full cache of their exchange data, loaded at initialization.
	 * Entities that they could not get through a query (for example entities received through a subscription, or
	 * entities explicitly linked to them) may use exchange data created after the cache was loaded.
	 * If any of the provided entities has anonymous delegations, has no delegation that explicitly involves the current
	 * data owner hierarchy, and none of its delegations can be used with the cached exchange data, this method
	 * looks for exchange data created or modified since the last cache update.
	 *
	 * For explicit data owners the refresh does nothing: their exchange data is loaded on demand.
	 *
	 * Failures of the refresh are logged and ignored: the entities are then treated as not decryptable.
	 *
	 * @param cacheStateBeforeLookup the [ExchangeDataManager.getCacheStateToken] obtained before the caller's cache lookups.
	 * @return true if the cache changed since [cacheStateBeforeLookup]: the cache lookups should be done again.
	 * Note that this is not the same as the refresh finding something new: a concurrent refresh may have updated the
	 * cache after the caller's lookups, and the refresh done by this method (which never reuses a refresh started before
	 * the call) may then find nothing new.
	 */
	private suspend fun refreshExchangeDataIfNoUsableDelegation(
		entitiesGroupId: String?,
		entities: Collection<HasEncryptionMetadata>,
		dataOwnersHierarchyReferences: Set<String>,
		cacheStateBeforeLookup: Any,
	): Boolean {
		val candidates = entities.mapNotNull { e ->
			e.securityMetadata?.secureDelegations?.takeIf { delegations ->
				delegations.values.any { it.delegator == null || it.delegate == null } &&
					delegations.values.none {
						it.delegator in dataOwnersHierarchyReferences || it.delegate in dataOwnersHierarchyReferences
					}
			}
		}
		if (candidates.isEmpty()) return false
		val cachedKeys = exchangeDataManager.getCachedDecryptionDataKeyByAccessControlHash(
			entitiesGroupId,
			candidates.flatMapTo(mutableSetOf()) { it.keys }
		).keys
		if (candidates.all { delegations -> delegations.keys.any { it in cachedKeys } }) return false
		// Why we compare cache states instead of using the result of checkForNewExchangeData: this method can be called
		// concurrently, for example when decrypting in parallel several entities received through subscriptions.
		// 1. Callers A and B do their cache lookups, and neither finds the new exchange data.
		// 2. A starts refresh R1, which finds the new exchange data, adds it to the cache, and returns true.
		// 3. B calls checkForNewExchangeData while R1 is running. It doesn't reuse R1 (it could have started before
		//    the exchange data B needs was created): B waits for a new refresh R2, which starts after R1 completes.
		// 4. R2 finds nothing new (R1 already added it) and returns false.
		// If B relied on that false it wouldn't repeat its lookups from step 1, and would fail to decrypt even though
		// the cache now has what it needs. Instead, B repeats its lookups if the cache changed since before its lookups,
		// whoever changed it. This also covers a refresh that failed for B while another caller's refresh succeeded.
		// Note that the token must be taken BEFORE the lookups: taken after, a change between the lookups and the token
		// would be missed.
		try {
			exchangeDataManager.checkForNewExchangeData(entitiesGroupId)
		} catch (e: CancellationException) {
			throw e
		} catch (e: Exception) {
			log.w(e) { "Failed to check for new exchange data" }
		}
		return exchangeDataManager.getCacheStateToken(entitiesGroupId) !== cacheStateBeforeLookup
	}

	private suspend fun getExchangeDataMapsAndDecrypt(
		entitiesGroupId: String?,
		delegationKeys: Set<SecureDelegationKeyString>
	): Map<SecureDelegationKeyString, String> {
		if (delegationKeys.isEmpty()) return emptyMap()
		val exchangeDataMaps = exchangeDataMap.getExchangeDataMapBatch(
			entitiesGroupId,
			delegationKeys
		)
		return exchangeDataMaps.mapNotNull { exchangeDataMap ->
			secureDelegationsEncryption.decryptExchangeDataId(exchangeDataMap.encryptedExchangeDataIds)?.let {
				SecureDelegationKeyString(exchangeDataMap.id) to it
			}
		}.toMap()
	}

	private suspend fun loadAllExchangeDataForEntitiesSecureDelegations(
		entitiesGroupId: String?,
		entities: List<HasEncryptionMetadata>,
		dataOwnersHierarchySubset: Set<String>,
		secureDelegationFilter: (SecureDelegation) -> Boolean
	): LoadedExchangeData {
		val dataOwnersHierarchyReferences = selfHierarchyIdsAsReferenceStrings(
			dataOwnersHierarchySubset,
			entitiesGroupId
		)
		val toSearchByDelegationKey = entities.flatMapTo(mutableSetOf()) { e ->
			e.securityMetadata?.secureDelegations?.mapNotNull {
				if (it.value.exchangeDataId == null && secureDelegationFilter(it.value)) it.key else null
			}.orEmpty()
		}
		val cacheStateBeforeLookup = exchangeDataManager.getCacheStateToken(entitiesGroupId)
		val exchangeDataByDelegationKey = exchangeDataManager.getCachedDecryptionDataKeyByAccessControlHash(
			entitiesGroupId,
			toSearchByDelegationKey
		).let { initiallyCached ->
			if (refreshExchangeDataIfNoUsableDelegation(entitiesGroupId, entities, dataOwnersHierarchyReferences, cacheStateBeforeLookup)) {
				exchangeDataManager.getCachedDecryptionDataKeyByAccessControlHash(entitiesGroupId, toSearchByDelegationKey)
			} else initiallyCached
		}
		val toSearchWithExchangeDataMap = entities.flatMapTo(mutableSetOf()) { e ->
			e.securityMetadata?.secureDelegations?.mapNotNull { (delegationKey, delegation) ->
				if (
					delegation.exchangeDataId == null
					&& (delegation.delegate in dataOwnersHierarchyReferences || delegation.delegator in dataOwnersHierarchyReferences)
					&& !exchangeDataByDelegationKey.containsKey(delegationKey)
					&& secureDelegationFilter(delegation)
				) delegationKey else null
			}.orEmpty()
		}
		val exchangeDataIdByDelegationKey = getExchangeDataMapsAndDecrypt(entitiesGroupId, toSearchWithExchangeDataMap)
		val toSearchDirectlyById = entities.flatMapTo(mutableSetOf()) { e ->
			e.securityMetadata?.secureDelegations?.mapNotNull { (delegationKey, delegation) ->
				if (
					delegation.exchangeDataId != null
					&& (delegation.delegate in dataOwnersHierarchyReferences || delegation.delegator in dataOwnersHierarchyReferences)
					&& !exchangeDataByDelegationKey.containsKey(delegationKey)
					&& secureDelegationFilter(delegation)
				) delegation.exchangeDataId else null
			}.orEmpty()
		}
		val exchangeDataById = (toSearchDirectlyById + exchangeDataIdByDelegationKey.values).takeIf { it.isNotEmpty() }?.let {
			exchangeDataManager.getDecryptionDataByExchangeDataGroupIds(entitiesGroupId, it, true)
		}.orEmpty()
		return LoadedExchangeData(exchangeDataByDelegationKey, exchangeDataIdByDelegationKey, exchangeDataById)
	}

	private class LoadedExchangeData(
		private val exchangeDataByDelegationKey: Map<SecureDelegationKeyString, ExchangeDataWithUnencryptedContent>,
		private val exchangeDataIdByDelegationKey: Map<SecureDelegationKeyString, String>,
		private val exchangeDataById: Map<String, ExchangeDataWithPotentiallyDecryptedContent>,
	) {
		fun getExchangeDataFor(
			delegationKey: SecureDelegationKeyString,
			delegation: SecureDelegation
		): ExchangeDataWithPotentiallyDecryptedContent? =
			exchangeDataByDelegationKey[delegationKey]
				?: delegation.exchangeDataId?.let { exchangeDataById[it] }
				?: exchangeDataIdByDelegationKey[delegationKey]?.let { exchangeDataById[it] }
	}
}