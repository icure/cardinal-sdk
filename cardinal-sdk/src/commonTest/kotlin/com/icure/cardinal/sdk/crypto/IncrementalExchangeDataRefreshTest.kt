package com.icure.cardinal.sdk.crypto

import com.icure.cardinal.sdk.CardinalSdk
import com.icure.cardinal.sdk.api.raw.impl.RawExchangeDataApiImpl
import com.icure.cardinal.sdk.crypto.entities.CardinalKeyInfo
import com.icure.cardinal.sdk.crypto.entities.ExchangeDataInjectionDetails
import com.icure.cardinal.sdk.crypto.entities.RsaDecryptionKeysSet
import com.icure.cardinal.sdk.crypto.impl.BaseExchangeDataManagerImpl
import com.icure.cardinal.sdk.model.DecryptedCalendarItem
import com.icure.cardinal.sdk.model.DecryptedHealthElement
import com.icure.cardinal.sdk.model.DecryptedPatient
import com.icure.cardinal.sdk.model.EncryptedHealthElement
import com.icure.cardinal.sdk.crypto.impl.exportSpkiHex
import com.icure.cardinal.sdk.model.sdk.KeyPairUpdateNotification
import com.icure.cardinal.sdk.model.embed.AccessLevel
import com.icure.cardinal.sdk.test.DataOwnerDetails
import com.icure.cardinal.sdk.test.DefaultRawApiConfig
import com.icure.cardinal.sdk.test.autoCancelJob
import com.icure.cardinal.sdk.test.baseUrl
import com.icure.cardinal.sdk.test.createHcpUser
import com.icure.cardinal.sdk.test.createPatientUser
import com.icure.cardinal.sdk.test.initializeTestEnvironment
import com.icure.cardinal.sdk.test.uuid
import com.icure.cardinal.sdk.utils.DEFAULT_ENABLED
import com.icure.cardinal.sdk.utils.LOCAL_ENV_ONLY
import com.icure.cardinal.sdk.utils.EntityEncryptionException
import com.icure.cardinal.sdk.utils.base64Encode
import com.icure.utils.InternalIcureApi
import com.icure.kryptom.crypto.defaultCryptoService
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/**
 * Anonymous data owners (patients) keep a full cache of their exchange data, loaded at initialization. These tests
 * verify that exchange data created after the initialization is discovered incrementally, either through
 * [com.icure.cardinal.sdk.api.CryptoApi.checkForNewExchangeData] or automatically when decrypting an entity that uses it.
 */
@OptIn(InternalIcureApi::class)
class IncrementalExchangeDataRefreshTest : StringSpec({
	val specJob = autoCancelJob()
	beforeSpec { initializeTestEnvironment() }

	/**
	 * Creates, as the hcp, a health element shared with [delegateId], and returns it in its encrypted form.
	 * The health element is linked to a new patient (unrelated to the delegate) created by the hcp.
	 */
	suspend fun CardinalSdk.createHealthElementSharedWith(delegateId: String, description: String): EncryptedHealthElement {
		val linkedPatient = patient.createPatient(
			patient.withEncryptionMetadata(
				DecryptedPatient(id = uuid(), firstName = "Linked", lastName = "Patient"),
			)
		)
		val created = healthElement.createHealthElement(
			healthElement.withEncryptionMetadata(
				DecryptedHealthElement(id = uuid(), descr = description, note = "Secret $description"),
				linkedPatient,
				delegates = mapOf(delegateId to AccessLevel.Read),
			)
		)
		return healthElement.encrypted.getHealthElement(created.id).shouldNotBeNull()
	}

	/**
	 * Creates a calendar item (not linked to any patient) shared with [delegateId].
	 */
	suspend fun CardinalSdk.createCalendarItemSharedWith(delegateId: String, title: String): DecryptedCalendarItem =
		calendarItem.createCalendarItem(
			calendarItem.withEncryptionMetadata(
				DecryptedCalendarItem(
					id = uuid(),
					title = title,
					startTime = 20261221100000,
					endTime = 20261221110000,
					details = "Secret $title",
				),
				null,
				delegates = mapOf(delegateId to AccessLevel.Read),
			)
		)

	/**
	 * Raw api to read and modify exchange data as the [user], bypassing the sdk and its caches.
	 */
	suspend fun rawExchangeDataApiOf(user: DataOwnerDetails) = RawExchangeDataApiImpl(baseUrl, user.authService(), DefaultRawApiConfig)

	"Decrypting an entity that uses exchange data created after the initialization of the sdk of an anonymous data owner should automatically discover the new exchange data".config(enabled = DEFAULT_ENABLED && LOCAL_ENV_ONLY) {
		val hcpApi = createHcpUser().api(specJob)
		val patientApi = createPatientUser().api(specJob)
		// Ensure the initial full load is complete before the exchange data hcp->patient is created
		patientApi.crypto.checkForNewExchangeData() shouldBe false
		val encryptedHe = hcpApi.createHealthElementSharedWith(patientApi.dataOwnerId(), "first")
		// Simulates receiving the entity through a subscription: the patient can't retrieve it with the current access
		// control keys, but it can decrypt it if it receives it.
		val decrypted = patientApi.healthElement.decrypt(listOf(encryptedHe)).single()
		decrypted.note shouldBe "Secret first"
		// The refresh triggered by the decryption already added the new exchange data to the cache
		patientApi.crypto.checkForNewExchangeData() shouldBe false
		patientApi.healthElement.getHealthElement(encryptedHe.id).shouldNotBeNull().note shouldBe "Secret first"
	}

	"checkForNewExchangeData should return true only if new usable exchange data was found, and make entities shared through it retrievable".config(enabled = DEFAULT_ENABLED && LOCAL_ENV_ONLY) {
		val hcpApi = createHcpUser().api(specJob)
		val otherHcpApi = createHcpUser().api(specJob)
		val patientApi = createPatientUser().api(specJob)
		patientApi.crypto.checkForNewExchangeData() shouldBe false
		val firstHe = hcpApi.createHealthElementSharedWith(patientApi.dataOwnerId(), "first")
		// Without the new exchange data the patient has no access control key that gives it access to the entity
		runCatching { patientApi.healthElement.getHealthElement(firstHe.id) }.getOrNull().shouldBeNull()
		patientApi.crypto.checkForNewExchangeData() shouldBe true
		patientApi.crypto.checkForNewExchangeData() shouldBe false
		patientApi.healthElement.getHealthElement(firstHe.id).shouldNotBeNull().note shouldBe "Secret first"
		// Reuses the existing exchange data hcp->patient: nothing new to discover
		val secondHe = hcpApi.createHealthElementSharedWith(patientApi.dataOwnerId(), "second")
		patientApi.crypto.checkForNewExchangeData() shouldBe false
		patientApi.healthElement.getHealthElement(secondHe.id).shouldNotBeNull().note shouldBe "Secret second"
		// New exchange data from another hcp
		val thirdHe = otherHcpApi.createHealthElementSharedWith(patientApi.dataOwnerId(), "third")
		patientApi.crypto.checkForNewExchangeData() shouldBe true
		patientApi.healthElement.getHealthElements(listOf(firstHe.id, secondHe.id, thirdHe.id)).map { it.note } shouldContainExactlyInAnyOrder listOf(
			"Secret first",
			"Secret second",
			"Secret third",
		)
	}

	/*
	 * Each decryption triggers a refresh. The first starts a refresh that finds all the new exchange data, while most of
	 * the others arrive while it is running, and wait for a second refresh that finds nothing new. They must still
	 * succeed, because the cache changed since their lookups (see BaseSecurityMetadataDecryptorImpl): if they relied
	 * only on whether their own refresh found something new, they would fail.
	 * Repeated over several rounds, each with new exchange data, to make it very unlikely that a wrong implementation
	 * passes by chance.
	 */
	"Concurrent decryptions needing new exchange data should all succeed".config(enabled = DEFAULT_ENABLED && LOCAL_ENV_ONLY) {
		val patientUser = createPatientUser()
		val patientApi = patientUser.api(specJob)
		patientApi.crypto.checkForNewExchangeData() shouldBe false
		repeat(3) { round ->
			// New hcps: new exchange data hcp->patient, unknown to the patient sdk
			val labels = List(2) { hcpIndex -> List(4) { heIndex -> "r$round-h$hcpIndex-e$heIndex" } }
			val encryptedHes = labels.flatMap { hcpLabels ->
				val hcpApi = createHcpUser().api(specJob)
				hcpLabels.map { hcpApi.createHealthElementSharedWith(patientUser.dataOwnerId, it) }
			}
			val decrypted = coroutineScope {
				encryptedHes.map { he ->
					async(Dispatchers.Default) { patientApi.healthElement.decrypt(listOf(he)).single() }
				}.awaitAll()
			}
			decrypted.map { it.note } shouldBe labels.flatten().map { "Secret $it" }
			patientApi.crypto.checkForNewExchangeData() shouldBe false
		}
	}

	"Known exchange data that becomes decryptable after being re-encrypted (give access back after key loss) should be discovered".config(enabled = DEFAULT_ENABLED && LOCAL_ENV_ONLY) {
		val hcp1Api = createHcpUser().api(specJob)
		val hcp2Api = createHcpUser().api(specJob)
		val patientUser = createPatientUser()
		val heFromHcp1 = hcp1Api.createHealthElementSharedWith(patientUser.dataOwnerId, "hcp1")
		val heFromHcp2 = hcp2Api.createHealthElementSharedWith(patientUser.dataOwnerId, "hcp2")
		val (patientApi, newKey) = patientUser.apiWithLostKeys(specJob)
		// The exchange data hcp->patient is known by the new sdk instance (full load at initialization) but it is
		// encrypted only with the lost key
		patientApi.crypto.checkForNewExchangeData() shouldBe false
		shouldThrow<EntityEncryptionException> { patientApi.healthElement.decrypt(listOf(heFromHcp1)) }
		shouldThrow<EntityEncryptionException> { patientApi.healthElement.decrypt(listOf(heFromHcp2)) }
		val keyPairUpdate = KeyPairUpdateNotification(
			newPublicKey = defaultCryptoService.rsa.exportSpkiHex(newKey.public),
			concernedDataOwnerId = patientUser.dataOwnerId,
		)
		// Re-encrypts the existing exchange data hcp1->patient also with the new key of the patient
		hcp1Api.cardinalMaintenanceTask.applyKeyPairUpdate(keyPairUpdate)
		// Decryption automatically discovers that the exchange data was modified and is now decryptable
		patientApi.healthElement.decrypt(listOf(heFromHcp1)).single().note shouldBe "Secret hcp1"
		patientApi.crypto.checkForNewExchangeData() shouldBe false
		shouldThrow<EntityEncryptionException> { patientApi.healthElement.decrypt(listOf(heFromHcp2)) }
		hcp2Api.cardinalMaintenanceTask.applyKeyPairUpdate(keyPairUpdate)
		patientApi.crypto.checkForNewExchangeData() shouldBe true
		patientApi.crypto.checkForNewExchangeData() shouldBe false
		patientApi.healthElement.decrypt(listOf(heFromHcp2)).single().note shouldBe "Secret hcp2"
		patientApi.healthElement.getHealthElements(listOf(heFromHcp1.id, heFromHcp2.id)).map { it.note } shouldContainExactlyInAnyOrder listOf(
			"Secret hcp1",
			"Secret hcp2",
		)
	}

	"Entities that can't be decrypted even after a refresh should fail as usual without breaking the sdk".config(enabled = DEFAULT_ENABLED && LOCAL_ENV_ONLY) {
		val hcpApi = createHcpUser().api(specJob)
		val patientUser = createPatientUser()
		val otherPatientUser = createPatientUser()
		val patientApi = patientUser.api(specJob)
		patientApi.crypto.checkForNewExchangeData() shouldBe false
		// Uses exchange data created after the initialization of the patient sdk: decryptable after a refresh
		val sharedWithPatient = hcpApi.createHealthElementSharedWith(patientUser.dataOwnerId, "patient")
		// Has an anonymous delegation, but to another patient: never decryptable, even after a refresh
		val sharedWithOtherPatient = hcpApi.createHealthElementSharedWith(otherPatientUser.dataOwnerId, "other")
		// Has only explicit delegations to the hcp: never decryptable, does not trigger any refresh
		val notShared = hcpApi.healthElement.encrypted.getHealthElement(
			hcpApi.healthElement.createHealthElement(
				hcpApi.healthElement.withEncryptionMetadata(
					DecryptedHealthElement(id = uuid(), descr = "not shared", note = "Secret not shared"),
					hcpApi.patient.createPatient(
						hcpApi.patient.withEncryptionMetadata(DecryptedPatient(id = uuid(), firstName = "Linked", lastName = "Patient"))
					),
				)
			).id
		).shouldNotBeNull()
		val allReceived = listOf(sharedWithPatient, sharedWithOtherPatient, notShared)
		// Repeated attempts should give the same results
		repeat(2) {
			patientApi.healthElement.tryDecrypt(allReceived).let { results ->
				results.map { it.id } shouldBe allReceived.map { it.id }
				results[0].shouldBeInstanceOf<DecryptedHealthElement>().note shouldBe "Secret patient"
				results[1].shouldBeInstanceOf<EncryptedHealthElement>()
				results[2].shouldBeInstanceOf<EncryptedHealthElement>()
			}
			shouldThrow<EntityEncryptionException> { patientApi.healthElement.decrypt(listOf(sharedWithOtherPatient)) }
			shouldThrow<EntityEncryptionException> { patientApi.healthElement.decrypt(listOf(notShared)) }
			shouldThrow<EntityEncryptionException> { patientApi.healthElement.decrypt(allReceived) }
		}
		patientApi.crypto.checkForNewExchangeData() shouldBe false
		// The sdk should keep working normally
		patientApi.healthElement.decrypt(listOf(sharedWithPatient)).single().note shouldBe "Secret patient"
		patientApi.healthElement.getHealthElement(sharedWithPatient.id).shouldNotBeNull().note shouldBe "Secret patient"
		// The patient entity of a test patient user is created without encryption metadata: initialize it
		val ownPatient = patientApi.patient.decrypt(listOf(patientApi.patient.ensureEncryptionMetadataForSelfIsInitialized())).single()
		val createdByPatient = patientApi.healthElement.createHealthElement(
			patientApi.healthElement.withEncryptionMetadata(
				DecryptedHealthElement(id = uuid(), descr = "by patient", note = "Secret by patient"),
				ownPatient,
				delegates = mapOf(hcpApi.dataOwnerId() to AccessLevel.Read),
			)
		)
		patientApi.healthElement.getHealthElement(createdByPatient.id).shouldNotBeNull().note shouldBe "Secret by patient"
		hcpApi.healthElement.getHealthElement(createdByPatient.id).shouldNotBeNull().note shouldBe "Secret by patient"
		// The other patient (initialized after the share) can decrypt its entity, but not the one of the first patient
		val otherPatientApi = otherPatientUser.api(specJob)
		otherPatientApi.healthElement.tryDecrypt(listOf(sharedWithOtherPatient, sharedWithPatient)).let { results ->
			results[0].shouldBeInstanceOf<DecryptedHealthElement>().note shouldBe "Secret other"
			results[1].shouldBeInstanceOf<EncryptedHealthElement>()
		}
	}

	/*
	 * The anonymous data owner can only use exchange data it created as delegator for encryption if it is verified,
	 * that is if the delegator signature can be verified with one of its keys. After a key loss, exchange data
	 * re-encrypted by the delegate can be decrypted, but it is signed only with the lost key: it is unverified, and the
	 * sdk would create new exchange data for the delegate on the next encryption. If an instance of the data owner
	 * that has both the old and the new key adds the signature for the new key, the other instances should discover
	 * on the next refresh that the exchange data is now verified, and start using it for encryption.
	 */
	"A refresh should mark cached exchange data as verified if the new version has a valid delegator signature".config(enabled = DEFAULT_ENABLED && LOCAL_ENV_ONLY) {
		val hcpApi = createHcpUser().api(specJob)
		val hcpId = hcpApi.dataOwnerId()
		val patientUser = createPatientUser()
		val oldKey = patientUser.keypair.shouldNotBeNull()
		val rawExchangeDataApi = rawExchangeDataApiOf(patientUser)
		suspend fun exchangeDataPatientToHcp() =
			rawExchangeDataApi.getExchangeDataByDelegatorDelegateForRecipients(patientUser.dataOwnerId, hcpId, recipients = "[null]").successBody().rows
		val oldKeyApi = patientUser.api(specJob)
		val firstCi = oldKeyApi.createCalendarItemSharedWith(hcpId, "first")
		val exchangeDataId = exchangeDataPatientToHcp().single().id
		val (newKeyApi, newKey) = patientUser.apiWithLostKeys(specJob)
		val newKeyFingerprint = defaultCryptoService.rsa.exportSpkiHex(newKey.public).fingerprintV2()
		newKeyApi.crypto.checkForNewExchangeData() shouldBe false
		hcpApi.cardinalMaintenanceTask.applyKeyPairUpdate(
			KeyPairUpdateNotification(
				newPublicKey = defaultCryptoService.rsa.exportSpkiHex(newKey.public),
				concernedDataOwnerId = patientUser.dataOwnerId,
			)
		)
		// Now decryptable with the new key, but the delegator signature is only for the old key: unverified
		newKeyApi.crypto.checkForNewExchangeData() shouldBe true
		newKeyApi.calendarItem.getCalendarItem(firstCi.id).shouldNotBeNull().details shouldBe "Secret first"
		exchangeDataPatientToHcp().single().delegatorSignature.keys shouldNotContain newKeyFingerprint
		// An instance with both keys verifies the exchange data with the old key and signs it also with the new key
		val bothKeysApi = patientUser.apiWithKeys(specJob, oldKey, newKey)
		// The initialization of an instance with both keys creates transfer keys, updating the exchange data
		// patient->patient so that the new key can access it: discover it now so that the next refresh only gets the
		// result of the injection
		newKeyApi.crypto.checkForNewExchangeData()
		val rawContent = BaseExchangeDataManagerImpl(rawExchangeDataApi, defaultCryptoService, null).tryRawDecryptExchangeData(
			exchangeDataPatientToHcp().single(),
			RsaDecryptionKeysSet(listOf(CardinalKeyInfo(defaultCryptoService.rsa.exportSpkiHex(oldKey.public), oldKey.private))),
		).shouldNotBeNull()
		bothKeysApi.crypto.injectExchangeData(
			patientUser.groupId,
			listOf(
				ExchangeDataInjectionDetails(
					exchangeDataId = exchangeDataId,
					exchangeKey = rawContent.exchangeKey,
					accessControlSecret = rawContent.accessControlSecret,
					sharedSignatureKey = rawContent.sharedSignatureKey,
					verified = true,
				)
			),
			true,
		)
		exchangeDataPatientToHcp().single().delegatorSignature.keys shouldContain newKeyFingerprint
		// The exchange data was already usable for decryption: nothing new
		newKeyApi.crypto.checkForNewExchangeData() shouldBe false
		// But it is now verified, so it is used for encryption instead of creating new exchange data
		val secondCi = newKeyApi.createCalendarItemSharedWith(hcpId, "second")
		exchangeDataPatientToHcp().map { it.id } shouldBe listOf(exchangeDataId)
		hcpApi.calendarItem.getCalendarItem(secondCi.id).shouldNotBeNull().details shouldBe "Secret second"
	}

	/*
	 * If a new version of exchange data created by the current data owner has a delegator signature that can't be
	 * verified anymore (e.g. it was tampered with), the sdk should stop using it for encryption after a refresh, but it
	 * can still use its content (decrypted from a previous version) for decryption.
	 */
	"A refresh should mark cached exchange data as unverified if the new version has an invalid delegator signature".config(enabled = DEFAULT_ENABLED && LOCAL_ENV_ONLY) {
		val hcpApi = createHcpUser().api(specJob)
		val hcpId = hcpApi.dataOwnerId()
		val patientUser = createPatientUser()
		val rawExchangeDataApi = rawExchangeDataApiOf(patientUser)
		suspend fun exchangeDataPatientToHcp() =
			rawExchangeDataApi.getExchangeDataByDelegatorDelegateForRecipients(patientUser.dataOwnerId, hcpId, recipients = "[null]").successBody().rows
		val patientApi = patientUser.api(specJob)
		patientApi.crypto.checkForNewExchangeData() shouldBe false
		val firstCi = patientApi.createCalendarItemSharedWith(hcpId, "first")
		val original = exchangeDataPatientToHcp().single()
		// Before the tampering the exchange data is verified: used again for encryption
		val secondCi = patientApi.createCalendarItemSharedWith(hcpId, "second")
		exchangeDataPatientToHcp().map { it.id } shouldBe listOf(original.id)
		rawExchangeDataApi.modifyExchangeData(
			original.copy(
				delegatorSignature = original.delegatorSignature.mapValues {
					defaultCryptoService.strongRandom.randomBytes(64).base64Encode()
				}
			)
		).successBody()
		patientApi.crypto.checkForNewExchangeData() shouldBe false
		// The content is still usable for decryption
		patientApi.calendarItem.getCalendarItems(listOf(firstCi.id, secondCi.id)).map { it.details } shouldContainExactlyInAnyOrder listOf(
			"Secret first",
			"Secret second",
		)
		// But not for encryption anymore: new exchange data is created
		val thirdCi = patientApi.createCalendarItemSharedWith(hcpId, "third")
		val allExchangeData = exchangeDataPatientToHcp()
		allExchangeData shouldHaveSize 2
		allExchangeData.map { it.id } shouldContain original.id
		hcpApi.calendarItem.getCalendarItems(listOf(firstCi.id, secondCi.id, thirdCi.id)).map { it.details } shouldContainExactlyInAnyOrder listOf(
			"Secret first",
			"Secret second",
			"Secret third",
		)
	}

	"checkForNewExchangeData should do nothing for explicit data owners".config(enabled = DEFAULT_ENABLED && LOCAL_ENV_ONLY) {
		val hcpApi = createHcpUser().api(specJob)
		val otherHcpApi = createHcpUser().api(specJob)
		hcpApi.crypto.checkForNewExchangeData() shouldBe false
		val he = otherHcpApi.createHealthElementSharedWith(hcpApi.dataOwnerId(), "explicit")
		hcpApi.crypto.checkForNewExchangeData() shouldBe false
		hcpApi.healthElement.getHealthElement(he.id).shouldNotBeNull().note shouldBe "Secret explicit"
	}
})

private suspend fun CardinalSdk.dataOwnerId() = dataOwner.getCurrentDataOwnerId()
