package com.icure.cardinal.sdk.crypto.impl

import com.icure.cardinal.sdk.api.DataOwnerApi
import com.icure.cardinal.sdk.crypto.BaseExchangeDataManager
import com.icure.cardinal.sdk.crypto.CryptoStrategies
import com.icure.cardinal.sdk.crypto.UserEncryptionKeysManager
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.cardinal.sdk.crypto.entities.ExchangeDataWithPotentiallyDecryptedContent
import com.icure.cardinal.sdk.crypto.entities.ExchangeDataWithUnencryptedContent
import com.icure.cardinal.sdk.crypto.entities.SdkBoundGroup
import com.icure.cardinal.sdk.crypto.entities.UndecryptableExchangeData
import com.icure.cardinal.sdk.model.ExchangeData
import com.icure.cardinal.sdk.model.specializations.Base64String
import com.icure.cardinal.sdk.model.specializations.SecureDelegationKeyString
import com.icure.cardinal.sdk.model.specializations.encodeAsAccessControlHeaders
import com.icure.cardinal.sdk.utils.ensureNonNull
import com.icure.kryptom.crypto.CryptoService
import com.icure.utils.InternalIcureApi
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.completeWith
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.concurrent.Volatile

@InternalIcureApi
class FullyCachedExchangeDataManager(
	base: BaseExchangeDataManager,
	userEncryptionKeys: UserEncryptionKeysManager,
	cryptoStrategies: CryptoStrategies,
	dataOwnerApi: DataOwnerApi,
	cryptoService: CryptoService,
	sdkScope: CoroutineScope,
	sdkBoundGroup: SdkBoundGroup?,
	knownEntityTypes: Set<EntityWithEncryptionMetadataTypeName>,
) : AbstractExchangeDataManager(
	base = base,
	userEncryptionKeys = userEncryptionKeys,
	cryptoStrategies = cryptoStrategies,
	dataOwnerApi = dataOwnerApi,
	cryptoService = cryptoService,
	sdkScope = sdkScope,
	sdkBoundGroup = sdkBoundGroup,
	knownEntityTypes = knownEntityTypes,
) {
	override fun createManagerForGroup(groupId: String?): AbstractExchangeDataManagerInGroup =
		FullyCachedExchangeDataManagerInGroup(
			base = base,
			userEncryptionKeys = userEncryptionKeys,
			cryptoStrategies = cryptoStrategies,
			dataOwnerApi = dataOwnerApi,
			cryptoService = cryptoService,
			sdkBoundGroup = sdkBoundGroup,
			sdkScope = sdkScope,
			requestGroup = groupId,
			knownEntityTypes = knownEntityTypes,
		)
}

@InternalIcureApi
private class FullyCachedExchangeDataManagerInGroup(
	base: BaseExchangeDataManager,
	userEncryptionKeys: UserEncryptionKeysManager,
	cryptoStrategies: CryptoStrategies,
	dataOwnerApi: DataOwnerApi,
	cryptoService: CryptoService,
	sdkBoundGroup: SdkBoundGroup?,
	sdkScope: CoroutineScope,
	requestGroup: String?,
	knownEntityTypes: Set<EntityWithEncryptionMetadataTypeName>,
) : AbstractExchangeDataManagerInGroup(
	base = base,
	userEncryptionKeys = userEncryptionKeys,
	cryptoStrategies = cryptoStrategies,
	dataOwnerApi = dataOwnerApi,
	cryptoService = cryptoService,
	sdkBoundGroup = sdkBoundGroup,
	requestGroup = requestGroup,
	knownEntityTypes = knownEntityTypes,
) {
	private companion object {
		/**
		 * The server assigns the modified timestamp of exchange data before storing it, and the clocks of different
		 * backend nodes may differ, so exchange data with timestamp T may become visible after exchange data with a
		 * timestamp greater than T. Incremental refreshes look back this much from the latest known timestamp: this
		 * gives back some exchange data that is already known, but it is ignored if it is not more up-to-date than the
		 * cached version.
		 */
		const val INCREMENTAL_REFRESH_SAFETY_MARGIN_MS = 60_000L

		/**
		 * The server treats exchange data without timestamp (legacy data, created before the server started tracking
		 * timestamps and never modified since) as having timestamp 0, and the `since` parameter is inclusive.
		 * Incremental refreshes always start at least from 1 to skip legacy data: it is all already loaded by the initial
		 * full load.
		 */
		const val INCREMENTAL_REFRESH_MIN_SINCE = 1L

		fun ExchangeData.serverTimestamp(): Long? = modified ?: created

		fun maxOfNullable(a: Long?, b: Long?): Long? = if (a == null) b else if (b == null) a else maxOf(a, b)

		/**
		 * True if [retrieved] is a more up-to-date version of the same exchange data than [cached] (or if there is no
		 * cached version).
		 *
		 * Versions are ordered by the server-assigned timestamp, not by rev: in case of conflicts in the couchdb cluster
		 * the current winning revision may have the same generation as a previous winning revision, or even a lower one
		 * (when a conflict is resolved by deleting the branch with more edits).
		 * With equal timestamps and different revs the retrieved version, which is the current one on the server, wins.
		 */
		fun isMoreUpToDateThanCached(retrieved: ExchangeData, cached: ExchangeData?): Boolean {
			if (cached == null) return true
			if (cached.rev == retrieved.rev) return false
			val cachedTimestamp = cached.serverTimestamp() ?: return true
			val retrievedTimestamp = retrieved.serverTimestamp() ?: return false
			return retrievedTimestamp >= cachedTimestamp
		}
	}

	private class Caches(
		// TODO Currently this is exchange data only by real group id; we don't support yet anonymous data owners part of simple type groups, might change in future
		val dataById: Map<String, CachedExchangeDataDetails>,
		val dataByDelegationKey: Map<SecureDelegationKeyString, CachedExchangeDataDetails>,
		val verifiedDataByDelegateId: Map<String, CachedExchangeDataDetails>,
		/**
		 * The latest server-assigned timestamp of all the exchange data received from the server, or null if none had a
		 * timestamp. Only uses values provided by the server, never the local clock.
		 * Kept separately from the cached exchange data because a refresh may receive versions of exchange data that it
		 * doesn't put in the cache, but that still count as seen.
		 */
		val lastSeenTimestamp: Long?,
	) {
		private val accessControlKeysCacheLock = Mutex()
		@Volatile
		private var entityTypeToAccessControlKeysValueCache: Map<String, List<Base64String>> = emptyMap()

		suspend fun getAccessControlKeysValue(
			entityType: EntityWithEncryptionMetadataTypeName,
			cryptoService: CryptoService
		): List<Base64String> =
			entityTypeToAccessControlKeysValueCache[entityType.id] ?: accessControlKeysCacheLock.withLock {
				// First check again if it exists after we got the lock, maybe someone added it since then
				entityTypeToAccessControlKeysValueCache[entityType.id] ?: kotlin.run {
					val allAccessControlSecrets = dataById.values.mapNotNull {
						it.decryptedDetails?.decryptedContent?.accessControlSecret
					}
					// Compute inside the lock, blocks potentially parallel computation for other kinds of entities, but
					// at least prevents many parallel computation for same entity.
					val computed = allAccessControlSecrets.map { s ->
						s.toAccessControlKeyStringFor(entityType, cryptoService)
					}.encodeAsAccessControlHeaders()
					entityTypeToAccessControlKeysValueCache += entityType.id to computed
					computed
				}
			}


		fun getEncryptionDataTo(delegateReferenceString: String): ExchangeDataWithUnencryptedContent? =
			verifiedDataByDelegateId[delegateReferenceString]?.let { data ->
				ExchangeDataWithUnencryptedContent(
					data.exchangeData,
					ensureNonNull(data.decryptedDetails) {
						"Decrypted details of cached verified data can't be null"
					}.decryptedContent,
				)
			}
	}

	private val cacheUpdateAndNewDataCreationScope = CoroutineScope(Dispatchers.Default + SupervisorJob(sdkScope.coroutineContext.job))

	@Volatile
	private var caches: Deferred<Caches> = cacheUpdateAndNewDataCreationScope.async { getAllKeysInfo() }
	private val creationJobs = mutableMapOf<String, Deferred<ExchangeDataWithUnencryptedContent>>()

	// No need to keep two different mutexes for creation job and reload of caches in case of error.
	// If caches is successful once then it can never become failed (unless this scope is canceled: in that case new
	// requests will start using a new instance of FullyCachedExchangeDataManagerInGroup so should be ok).
	// If caches is failed or incomplete then we don't start any creation job until it completes successfully
	private val creationAndCachesErrorReloadMutex = Mutex()

	// Coalescing of incremental refreshes: at most one refresh is running, and at most one is waiting to start after it.
	// A caller never reuses a refresh that started before its call (it could miss exchange data created just before
	// the call), but shares the pending refresh with any other caller that arrived while the running one was in progress.
	private val refreshMutex = Mutex()
	private var runningRefresh: Deferred<Boolean>? = null
	private var pendingRefresh: Deferred<Boolean>? = null

	@OptIn(ExperimentalCoroutinesApi::class)
	private suspend fun getCachesAndAwaited(): Pair<Deferred<Caches>, Caches> { // promise to contained value
		val currCache = caches
		return if (currCache.isCompleted) {
			if (currCache.getCompletionExceptionOrNull() != null) {
				// If cache failed with an exception we have to reload
				creationAndCachesErrorReloadMutex.withLock {
					if (caches === currCache) { // Only start job if no one else started it yet.
						cacheUpdateAndNewDataCreationScope.async { getAllKeysInfo() }.also { caches = it }
					} else caches// Else wait on the job the others have just started. Ok to fail if that fails.
				}.let { Pair(it, it.await()) } // Important to await outside the lock
			} else Pair(currCache, currCache.getCompleted())
		} else Pair(currCache, currCache.await())
	}

	override suspend fun getOrCreateEncryptionDataTo(
		delegateReference: EntityReferenceInGroup,
		allowCreationWithoutDelegateKey: Boolean,
		allowCreationWithoutDelegatorKey: Boolean,
	): ExchangeDataWithUnencryptedContent {
		val delegateReferenceString = delegateReference.asReferenceStringInGroup(requestGroup, sdkBoundGroup)
		val (currCachesDeferred, awaitedCaches) = getCachesAndAwaited()
		return awaitedCaches.getEncryptionDataTo(delegateReferenceString)
			?: awaitOrStartExchangeDataCreationJob(
				checkedCachesDeferred = currCachesDeferred,
				delegateReference = delegateReference,
				delegateReferenceString = delegateReferenceString,
				allowCreationWithoutDelegateKey = allowCreationWithoutDelegateKey,
				allowCreationWithoutDelegatorKey = allowCreationWithoutDelegatorKey
			)
	}

	private suspend fun awaitOrStartExchangeDataCreationJob(
		checkedCachesDeferred: Deferred<Caches>,
		delegateReference: EntityReferenceInGroup,
		delegateReferenceString: String,
		allowCreationWithoutDelegateKey: Boolean,
		allowCreationWithoutDelegatorKey: Boolean,
	): ExchangeDataWithUnencryptedContent {
		val (shouldRetryIfFailure, creationJob) = creationAndCachesErrorReloadMutex.withLock {
			val existingJob = creationJobs[delegateReferenceString]
			when {
				existingJob == null -> Pair(
					false,
					startCreationJob(checkedCachesDeferred, delegateReference, delegateReferenceString, allowCreationWithoutDelegateKey, allowCreationWithoutDelegatorKey).also {
						creationJobs[delegateReferenceString] = it
					},
				)

				existingJob.isCompleted -> Pair(true, existingJob)
				else -> Pair(false, existingJob)
			}
		}
		return if (shouldRetryIfFailure) {
			try {
				creationJob.await()
			} catch (_: Throwable) {
				creationAndCachesErrorReloadMutex.withLock {
					val updatedExistingJob = creationJobs[delegateReferenceString]
					// If updated existing job became null it should mean someone will have updated the caches with the new encryption-to data
					// We will start a very short-lived job that will just get the value from the updated caches without creating anything new
					if (updatedExistingJob == null || updatedExistingJob === creationJob) { // only start job if no one else started it yet.
						startCreationJob(
							checkedCachesDeferred = checkedCachesDeferred,
							delegateReference = delegateReference,
							delegateReferenceString = delegateReferenceString,
							allowCreationWithoutDelegateKey = allowCreationWithoutDelegateKey,
							allowCreationWithoutDelegatorKey = allowCreationWithoutDelegatorKey
						).also {
							creationJobs[delegateReferenceString] = it
						}
					} else updatedExistingJob // Else wait on the job the others have just started. Ok to fail if that fails.
				}.await()
			}
		} else {
			creationJob.await()
		}
	}

	private fun startCreationJob(
		checkedCachesDeferred: Deferred<Caches>,
		delegateReference: EntityReferenceInGroup,
		delegateReferenceString: String,
		allowCreationWithoutDelegateKey: Boolean,
		allowCreationWithoutDelegatorKey: Boolean,
	) = cacheUpdateAndNewDataCreationScope.async {
		// It could be possible that the caches have been updated between the last time we tried and the
		// time we got the lock.
		// In case they changed we need to check again.
		caches.takeIf { it !== checkedCachesDeferred }?.await()?.getEncryptionDataTo(delegateReferenceString)?.also {
			creationAndCachesErrorReloadMutex.withLock {
				@Suppress("DeferredResultUnused")
				creationJobs.remove(delegateReferenceString)
			}
		} ?: doCreateAndCacheEncryptionDataTo(
			delegateReference = delegateReference,
			delegateReferenceString = delegateReferenceString,
			allowCreationWithoutDelegateKey = allowCreationWithoutDelegateKey,
			allowCreationWithoutDelegatorKey = allowCreationWithoutDelegatorKey,
		)
	}

	private suspend fun doCreateAndCacheEncryptionDataTo(
		delegateReference: EntityReferenceInGroup,
		delegateReferenceString: String,
		allowCreationWithoutDelegateKey: Boolean,
		allowCreationWithoutDelegatorKey: Boolean,
	): ExchangeDataWithUnencryptedContent = createNewExchangeData(
		delegateReference,
		allowCreationWithoutDelegateKey,
		allowCreationWithoutDelegatorKey,
	).also { created ->
		creationAndCachesErrorReloadMutex.withLock {
			val prevCaches = caches
			caches = cacheUpdateAndNewDataCreationScope.async {
				val awaitedPrevCaches = prevCaches.await()
				val secureDelegationKeys = knownEntityTypes.mapTo(mutableSetOf()) {
					created.unencryptedContent.accessControlSecret
						.toSecureDelegationKeyFor(it, cryptoService)
				}
				val cachedDetails = CachedExchangeDataDetails(
					created.exchangeData,
					CachedDecryptedDetails(
						created.unencryptedContent,
						true,
						secureDelegationKeys,
					),
				)
				cachesFrom(
					dataById = awaitedPrevCaches.dataById + (created.exchangeData.id to cachedDetails),
					verifiedDataByDelegateId = awaitedPrevCaches.verifiedDataByDelegateId + (delegateReferenceString to cachedDetails),
					dataByDelegationKey = awaitedPrevCaches.dataByDelegationKey + secureDelegationKeys.associateWith { cachedDetails },
					lastSeenTimestamp = maxOfNullable(awaitedPrevCaches.lastSeenTimestamp, created.exchangeData.serverTimestamp()),
				)
			}
			@Suppress("DeferredResultUnused")
			creationJobs.remove(delegateReferenceString)
		}
	}

	override suspend fun getCachedDecryptionDataKeyByAccessControlHash(
		hashes: Set<SecureDelegationKeyString>,
	): Map<SecureDelegationKeyString, ExchangeDataWithUnencryptedContent> =
		getCachesAndAwaited().second.let {
			hashes.mapNotNull { hash ->
				it.dataByDelegationKey[hash]?.let { data ->
					hash to ExchangeDataWithUnencryptedContent(
						data.exchangeData,
						ensureNonNull(data.decryptedDetails) {
							"Decrypted details of data cached by hash can't be null"
						}.decryptedContent,
					)
				}
			}.toMap()
		}

	override suspend fun getDecryptionDataByExchangeDataGroupIds(
		ids: Set<String>,
		waitOrRetrieveUncached: Boolean,
	): Map<String, ExchangeDataWithPotentiallyDecryptedContent> =
		getCachesAndAwaited().second.let {
			ids.mapNotNull { id ->
				it.dataById[id]?.let { data ->
					if (data.decryptedDetails != null) {
						id to ExchangeDataWithUnencryptedContent(
							data.exchangeData,
							data.decryptedDetails.decryptedContent,
						)
					} else {
						id to UndecryptableExchangeData(data.exchangeData)
					}
				}
			}.toMap()
		}

	override suspend fun getEncodedAccessControlKeysValue(entityType: EntityWithEncryptionMetadataTypeName): List<Base64String> =
		getCachesAndAwaited().second.getAccessControlKeysValue(entityType, cryptoService)

	override suspend fun cacheInjectedExchangeData(exchangeDataDetails: List<Pair<ExchangeDataWithUnencryptedContent, Boolean>>) {
		creationAndCachesErrorReloadMutex.withLock {
			val currCaches = caches
			cacheUpdateAndNewDataCreationScope.async {
				val awaited = currCaches.await()
				val exchangeDataDetailsMap = exchangeDataDetails.associate { (data, isVerified) ->
					val secureDelegationKeys = knownEntityTypes.mapTo(mutableSetOf()) {
						data.unencryptedContent.accessControlSecret.toSecureDelegationKeyFor(it, cryptoService)
					}

					data.exchangeData.id to CachedExchangeDataDetails(
						data.exchangeData,
						CachedDecryptedDetails(
							data.unencryptedContent, isVerified,
							secureDelegationKeys,
						),
					)
				}
				cachesFrom(
					dataById = awaited.dataById + exchangeDataDetailsMap,
					dataByDelegationKey = awaited.dataByDelegationKey + exchangeDataDetailsMap.values
						.flatMap { it.decryptedDetails?.secureDelegationKeys?.map { k -> k to it } ?: emptyList() }
						.associate { it },
					verifiedDataByDelegateId = awaited.verifiedDataByDelegateId + exchangeDataDetailsMap.values.filter {
						it.decryptedDetails?.verified == true &&
							it.exchangeData.delegator == userEncryptionKeys.delegatorActorReferenceString()
						}
						.associateBy { it.exchangeData.delegate },
					lastSeenTimestamp = exchangeDataDetailsMap.values.fold(awaited.lastSeenTimestamp) { acc, it ->
						maxOfNullable(acc, it.exchangeData.serverTimestamp())
					},
				)
			}.also { caches = it }
		}.await()
	}

	// Every change to the cache replaces the caches deferred with a new instance, also across manager instances
	// (forceReload creates new managers), so it can be used as token.
	override fun getCacheStateToken(): Any = caches

	override suspend fun checkForNewExchangeData(): Boolean = refreshMutex.withLock {
		pendingRefresh ?: run {
			val previous = runningRefresh
			// Child of the scope: cancelled if the manager is disposed, so that waiting callers don't hang.
			val refresh = CompletableDeferred<Boolean>(cacheUpdateAndNewDataCreationScope.coroutineContext.job)
			pendingRefresh = refresh
			cacheUpdateAndNewDataCreationScope.launch {
				previous?.join()
				refreshMutex.withLock {
					// pendingRefresh is only replaced when null, so it is still this refresh
					pendingRefresh = null
					runningRefresh = refresh
				}
				refresh.completeWith(runCatching { doRefreshIncremental() })
			}
			refresh
		}
	}.await()

	private suspend fun doRefreshIncremental(): Boolean {
		val snapshot = getCachesAndAwaited().second
		val since = snapshot.lastSeenTimestamp?.let {
			maxOf(INCREMENTAL_REFRESH_MIN_SINCE, it - INCREMENTAL_REFRESH_SAFETY_MARGIN_MS)
		} ?: INCREMENTAL_REFRESH_MIN_SINCE
		val retrieved = base.getExchangeDataForDataOwnerModifiedAfter(
			dataOwnerId = userEncryptionKeys.delegatorActorId(),
			inGroup = requestGroup,
			since = since,
		)
		val retrievedLastTimestamp = retrieved.maxOfOrNull { it.serverTimestamp() ?: Long.MIN_VALUE }?.takeIf { it != Long.MIN_VALUE }
		// The same document should not appear twice in the response, but if it does keep the most up-to-date version.
		val updates = retrieved.groupBy { it.id }.values.map { versions ->
			versions.reduce { current, other -> if (isMoreUpToDateThanCached(other, current)) other else current }
		}.mapNotNull { exchangeData ->
			val cached = snapshot.dataById[exchangeData.id]
			if (isMoreUpToDateThanCached(exchangeData, cached?.exchangeData)) {
				val cachedDecrypted = cached?.decryptedDetails
				if (cachedDecrypted != null) {
					// The decrypted content of exchange data never changes: only verify the new version with it
					CachedExchangeDataDetails(
						exchangeData,
						cachedDecrypted.copy(verified = verifyData(exchangeData, cachedDecrypted.decryptedContent)),
					)
				} else {
					decryptAndBuildCachedDetails(exchangeData)
				}
			} else null
		}
		if (updates.isEmpty() && (retrievedLastTimestamp == null || retrievedLastTimestamp <= (snapshot.lastSeenTimestamp ?: Long.MIN_VALUE))) {
			return false
		}
		return creationAndCachesErrorReloadMutex.withLock {
			// Caches may have changed since the snapshot (e.g. new exchange data created or injected): merge in the latest
			val prevCaches = caches
			val mergeJob = cacheUpdateAndNewDataCreationScope.async {
				mergeRefreshedData(prevCaches.await(), updates, retrievedLastTimestamp)
			}
			caches = cacheUpdateAndNewDataCreationScope.async { mergeJob.await().first }
			mergeJob
		}.await().second
	}

	/**
	 * Merges updated exchange data in the caches.
	 * - Versions that are not more up-to-date than the currently cached version are ignored (the cache may have changed
	 * since the refresh retrieved them).
	 * - Decrypted content is never replaced: if the cached version was decrypted, the new version keeps the cached
	 * decrypted content, but its verified status is computed for the new version (it may change in both directions).
	 * - Otherwise the new version replaces the cached one, decrypted if possible.
	 * @param retrievedLastTimestamp the latest timestamp of all exchange data retrieved by the refresh, including
	 * versions that are not used.
	 * @return the new caches, and true if any of the updates is exchange data that could not be used before and now can.
	 */
	private suspend fun mergeRefreshedData(
		prevCaches: Caches,
		updates: List<CachedExchangeDataDetails>,
		retrievedLastTimestamp: Long?,
	): Pair<Caches, Boolean> {
		val dataById = prevCaches.dataById.toMutableMap()
		val dataByDelegationKey = prevCaches.dataByDelegationKey.toMutableMap()
		val verifiedDataByDelegateId = prevCaches.verifiedDataByDelegateId.toMutableMap()
		val selfReference = userEncryptionKeys.delegatorActorReferenceString()
		var foundNewUsableData = false
		updates.forEach { retrieved ->
			val id = retrieved.exchangeData.id
			val old = dataById[id]
			if (!isMoreUpToDateThanCached(retrieved.exchangeData, old?.exchangeData)) return@forEach
			val oldDecryptedDetails = old?.decryptedDetails
			val updated = when {
				oldDecryptedDetails == null -> retrieved
				// Usual case: the refresh already reused the content decrypted from the cached version
				retrieved.decryptedDetails != null -> retrieved
				// The cached version became decrypted after the refresh retrieved the new version (e.g. injected)
				else -> CachedExchangeDataDetails(
					retrieved.exchangeData,
					oldDecryptedDetails.copy(verified = verifyData(retrieved.exchangeData, oldDecryptedDetails.decryptedContent)),
				)
			}
			dataById[id] = updated
			val newDecryptedDetails = updated.decryptedDetails ?: return@forEach
			if (oldDecryptedDetails == null) foundNewUsableData = true
			// The content didn't change, so the keys are the same: only point them to the new version
			newDecryptedDetails.secureDelegationKeys.forEach { key -> dataByDelegationKey[key] = updated }
			val delegate = updated.exchangeData.delegate
			val currentForDelegate = verifiedDataByDelegateId[delegate]
			if (newDecryptedDetails.verified && updated.exchangeData.delegator == selfReference) {
				// Keep using the same exchange data for encryption if we already had some
				if (currentForDelegate == null || currentForDelegate.exchangeData.id == id) {
					verifiedDataByDelegateId[delegate] = updated
				}
			} else if (currentForDelegate?.exchangeData?.id == id) {
				verifiedDataByDelegateId.remove(delegate)
			}
		}
		return Pair(
			cachesFrom(
				dataById,
				dataByDelegationKey,
				verifiedDataByDelegateId,
				maxOfNullable(prevCaches.lastSeenTimestamp, retrievedLastTimestamp),
			),
			foundNewUsableData,
		)
	}

	override fun dispose() {
		cacheUpdateAndNewDataCreationScope.cancel()
	}

	private suspend fun decryptAndBuildCachedDetails(exchangeData: ExchangeData): CachedExchangeDataDetails {
		val decryptedInfo = decryptData(exchangeData) ?: return CachedExchangeDataDetails(exchangeData, null)
		val secureDelegationKeys = knownEntityTypes.mapTo(mutableSetOf()) {
			decryptedInfo.first.accessControlSecret.toSecureDelegationKeyFor(it, cryptoService)
		}
		return CachedExchangeDataDetails(
			exchangeData,
			CachedDecryptedDetails(
				decryptedInfo.first,
				decryptedInfo.second,
				secureDelegationKeys,
			),
		)
	}

	private suspend fun getAllKeysInfo(): Caches {
		val cacheById = mutableMapOf<String, CachedExchangeDataDetails>()
		val cacheByHash = mutableMapOf<SecureDelegationKeyString, CachedExchangeDataDetails>()
		val cacheByDelegateId = mutableMapOf<String, CachedExchangeDataDetails>()
		val selfReference = userEncryptionKeys.delegatorActorReferenceString()
		base.getAllExchangeDataForDataOwner(userEncryptionKeys.delegatorActorId(), requestGroup).forEach { exchangeData ->
			val cachedDetails = decryptAndBuildCachedDetails(exchangeData)
			cacheById[exchangeData.id] = cachedDetails
			val decryptedDetails = cachedDetails.decryptedDetails
			if (decryptedDetails != null) {
				decryptedDetails.secureDelegationKeys.forEach {
					cacheByHash[it] = cachedDetails
				}
				if (decryptedDetails.verified && exchangeData.delegator == selfReference) {
					cacheByDelegateId[exchangeData.delegate] = cachedDetails
				}
			}
		}
		return cachesFrom(
			cacheById,
			cacheByHash,
			cacheByDelegateId,
			cacheById.values.mapNotNull { it.exchangeData.serverTimestamp() }.maxOrNull(),
		)
	}

	private fun cachesFrom(
		dataById: Map<String, CachedExchangeDataDetails>,
		dataByDelegationKey: Map<SecureDelegationKeyString, CachedExchangeDataDetails>,
		verifiedDataByDelegateId: Map<String, CachedExchangeDataDetails>,
		lastSeenTimestamp: Long?,
	) = Caches(
		dataById,
		dataByDelegationKey,
		verifiedDataByDelegateId,
		lastSeenTimestamp,
	)

	private fun UserEncryptionKeysManager.delegatorActorReferenceString() =
		EntityReferenceInGroup(
			entityId = delegatorActorId(),
			groupId = null,
		).asReferenceStringInGroup(
			requestGroup,
			sdkBoundGroup,
		)
}
