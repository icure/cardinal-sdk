package com.icure.cardinal.sdk.subscription

import com.icure.cardinal.sdk.CardinalSdk
import com.icure.cardinal.sdk.crypto.entities.CalendarItemShareOptions
import com.icure.cardinal.sdk.exceptions.UnidentifiedAnonymousDataOwnersException
import com.icure.cardinal.sdk.filters.CalendarItemFilters
import com.icure.cardinal.sdk.model.DecryptedCalendarItem
import com.icure.cardinal.sdk.model.EncryptedCalendarItem
import com.icure.cardinal.sdk.model.embed.AccessLevel
import com.icure.cardinal.sdk.model.requests.RequestedPermission
import com.icure.cardinal.sdk.options.SdkOptions
import com.icure.cardinal.sdk.test.DataOwnerDetails
import com.icure.cardinal.sdk.test.autoCancelJob
import com.icure.cardinal.sdk.test.createHcpUser
import com.icure.cardinal.sdk.test.createPatientUser
import com.icure.cardinal.sdk.test.initializeTestEnvironment
import com.icure.cardinal.sdk.test.uuid
import com.icure.cardinal.sdk.utils.DEFAULT_ENABLED
import com.icure.cardinal.sdk.utils.LOCAL_ENV_ONLY
import io.kotest.assertions.fail
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.Job
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Anonymous data owners (patients) receive the events of their subscriptions only when the writer names them as data
 * owners to notify (see [AnonymousDataOwnerNotificationMode]).
 */
class AnonymousDataOwnerNotificationsTest : StringSpec({
	val specJob = autoCancelJob()
	beforeSpec { initializeTestEnvironment() }

	val enabled = DEFAULT_ENABLED && LOCAL_ENV_ONLY

	val from = 20261201000000
	val to = 20261231235959

	suspend fun DataOwnerDetails.apiWithMode(job: Job, mode: AnonymousDataOwnerNotificationMode): CardinalSdk =
		api(job, options = SdkOptions(defaultAnonymousDataOwnerNotificationModes = AnonymousDataOwnerNotificationModes(calendarItem = mode)))

	suspend fun CardinalSdk.subscribeToCalendarItems(events: Set<SubscriptionEventType>): EntitySubscription<EncryptedCalendarItem> =
		calendarItem.subscribeToEvents(events, CalendarItemFilters.byPeriodForSelf(from, to)).also { subscription ->
			withTimeoutOrNull(5.seconds) {
				subscription.eventChannel.receive() shouldBe EntitySubscriptionEvent.Connected
			} ?: fail("Didn't receive the connected event within 5 seconds")
		}

	suspend fun EntitySubscription<EncryptedCalendarItem>.nextEntity(
		description: String = "an entity event",
		timeout: Duration = 5.seconds,
	): EncryptedCalendarItem =
		withTimeoutOrNull(timeout) {
			eventChannel.receive().shouldBeInstanceOf<EntitySubscriptionEvent.EntityNotification<EncryptedCalendarItem>>().entity
		} ?: fail("Didn't receive $description within $timeout")

	suspend fun EntitySubscription<EncryptedCalendarItem>.shouldReceiveNothing(timeout: Duration = 3.seconds) {
		withTimeoutOrNull(timeout) { eventChannel.receive() }?.let {
			fail("Expected no event but got $it")
		}
	}

	suspend fun CardinalSdk.createCalendarItemSharedWith(
		delegates: Map<String, AccessLevel>,
		title: String = "Appointment",
		notificationMode: AnonymousDataOwnerNotificationMode? = null,
	): DecryptedCalendarItem =
		calendarItem.createCalendarItem(
			calendarItem.withEncryptionMetadata(
				DecryptedCalendarItem(id = uuid(), title = title, startTime = 20261222100000, endTime = 20261222110000),
				null,
				delegates = delegates,
			),
			notificationMode,
		)

	"An anonymous data owner should receive the events of changes made by writers that can identify it".config(enabled = enabled) {
		val hcp1 = createHcpUser()
		val hcp2 = createHcpUser()
		val patient = createPatientUser()
		val hcp1Api = hcp1.apiWithMode(specJob, AnonymousDataOwnerNotificationMode.Required)
		val hcp2Api = hcp2.apiWithMode(specJob, AnonymousDataOwnerNotificationMode.Required)
		val patientApi = patient.api(specJob)
		val subscription = patientApi.subscribeToCalendarItems(setOf(SubscriptionEventType.Create, SubscriptionEventType.Update))

		// The creator is the delegator of the delegation for the patient: it can identify it.
		val created = hcp1Api.createCalendarItemSharedWith(
			mapOf(hcp2.dataOwnerId to AccessLevel.Write, patient.dataOwnerId to AccessLevel.Read),
		)
		val received = subscription.nextEntity()
		received.id shouldBe created.id
		// The exchange data hcp1->patient was created after the initialization of the patient sdk.
		patientApi.calendarItem.decrypt(listOf(received)).single().title shouldBe "Appointment"

		// hcp2 can't identify the patient without de-anonymization metadata
		val toModify = hcp2Api.calendarItem.getCalendarItem(created.id)!!.copy(title = "Moved")
		shouldThrow<UnidentifiedAnonymousDataOwnersException> {
			hcp2Api.calendarItem.modifyCalendarItem(toModify)
		}.entityIds shouldContainExactly setOf(created.id)
		// Nothing was written
		hcp2Api.calendarItem.getCalendarItem(created.id)!!.rev shouldBe created.rev
		val modifiedWithoutNotification = hcp2Api.calendarItem.modifyCalendarItem(toModify, AnonymousDataOwnerNotificationMode.Available)
		subscription.shouldReceiveNothing()

		hcp1Api.calendarItem.createDelegationDeAnonymizationMetadata(created, setOf(hcp2.dataOwnerId))
		hcp2Api.calendarItem.modifyCalendarItem(modifiedWithoutNotification.copy(title = "Moved again"))
		subscription.nextEntity().let {
			it.id shouldBe created.id
			patientApi.calendarItem.decrypt(listOf(it)).single().title shouldBe "Moved again"
		}

		// Deleting only takes the id, the sdk retrieves the entity to identify the data owners to notify.
		val latest = hcp2Api.calendarItem.getCalendarItem(created.id)!!
		hcp2Api.calendarItem.deleteCalendarItemById(latest.id, latest.rev!!)
		subscription.nextEntity().let {
			it.id shouldBe created.id
			it.deletionDate.shouldNotBeNull()
		}
		subscription.close()
	}

"An anonymous data owner should receive the events of its own changes on its other sessions".config(enabled = enabled) {
		val hcpApi = createHcpUser().api(specJob)
		val patient = createPatientUser()
		val otherSession = patient.api(specJob).subscribeToCalendarItems(setOf(SubscriptionEventType.Update))
		val created = hcpApi.createCalendarItemSharedWith(mapOf(patient.dataOwnerId to AccessLevel.Write))
		// Initialized after the creation of the exchange data from the hcp to the patient
		val patientApi = patient.apiWithMode(specJob, AnonymousDataOwnerNotificationMode.Required)
		patientApi.calendarItem.modifyCalendarItem(patientApi.calendarItem.getCalendarItem(created.id)!!.copy(title = "Changed by patient"))
		otherSession.nextEntity("the change made by the patient").id shouldBe created.id
		otherSession.close()
	}

	"With the default notification mode anonymous data owners should not be notified".config(enabled = enabled) {
		// The default mode is configured by entity type: the mode of other entity types doesn't apply to calendar items
		val hcpApi = createHcpUser().api(
			specJob,
			options = SdkOptions(
				defaultAnonymousDataOwnerNotificationModes = AnonymousDataOwnerNotificationModes(
					healthElement = AnonymousDataOwnerNotificationMode.Available,
				),
			),
		)
		val patient = createPatientUser()
		val subscription = patient.api(specJob).subscribeToCalendarItems(setOf(SubscriptionEventType.Create))
		hcpApi.createCalendarItemSharedWith(mapOf(patient.dataOwnerId to AccessLevel.Read))
		subscription.shouldReceiveNothing()
		// The mode can be overridden on a single call
		val created = hcpApi.createCalendarItemSharedWith(
			mapOf(patient.dataOwnerId to AccessLevel.Read),
			notificationMode = AnonymousDataOwnerNotificationMode.Available
		)
		subscription.nextEntity().id shouldBe created.id
		subscription.close()
	}

	"In bulk requests each anonymous data owner should only be notified of the entities shared with it".config(enabled = enabled) {
		val hcp = createHcpUser()
		val hcpApi = hcp.apiWithMode(specJob, AnonymousDataOwnerNotificationMode.Required)
		val patient1 = createPatientUser()
		val patient2 = createPatientUser()
		val subscription1 = patient1.api(specJob).subscribeToCalendarItems(setOf(SubscriptionEventType.Create))
		val subscription2 = patient2.api(specJob).subscribeToCalendarItems(setOf(SubscriptionEventType.Create))
		val forPatient1 = hcpApi.calendarItem.withEncryptionMetadata(
			DecryptedCalendarItem(id = uuid(), title = "For 1", startTime = 20261222100000, endTime = 20261222110000),
			null,
			delegates = mapOf(patient1.dataOwnerId to AccessLevel.Read),
		)
		val forPatient2 = hcpApi.calendarItem.withEncryptionMetadata(
			DecryptedCalendarItem(id = uuid(), title = "For 2", startTime = 20261222100000, endTime = 20261222110000),
			null,
			delegates = mapOf(patient2.dataOwnerId to AccessLevel.Read),
		)
		hcpApi.calendarItem.createCalendarItems(listOf(forPatient1, forPatient2))
		subscription1.nextEntity("the creation of the entity for patient 1").id shouldBe forPatient1.id
		subscription1.shouldReceiveNothing()
		subscription2.nextEntity("the creation of the entity for patient 2").id shouldBe forPatient2.id
		subscription2.shouldReceiveNothing()
		subscription1.close()
		subscription2.close()
	}

	"Sharing an existing entity should notify the new delegates with a security metadata update event only".config(enabled = enabled) {
		val hcp = createHcpUser()
		val otherHcp = createHcpUser()
		val patient = createPatientUser()
		val hcpApi = hcp.apiWithMode(specJob, AnonymousDataOwnerNotificationMode.Required)
		val patientApi = patient.api(specJob)
		val otherHcpApi = otherHcp.api(specJob)
		val patientUpdates = patientApi.subscribeToCalendarItems(setOf(SubscriptionEventType.Update))
		val patientMetadataUpdates = patientApi.subscribeToCalendarItems(setOf(SubscriptionEventType.SecurityMetadataUpdate))
		val otherHcpMetadataUpdates = otherHcpApi.subscribeToCalendarItems(setOf(SubscriptionEventType.SecurityMetadataUpdate))
		val created = hcpApi.createCalendarItemSharedWith(emptyMap())

		hcpApi.calendarItem.shareWith(patient.dataOwnerId, created, CalendarItemShareOptions(requestedPermissions = RequestedPermission.FullRead))
		patientMetadataUpdates.nextEntity().let {
			it.id shouldBe created.id
			patientApi.calendarItem.decrypt(listOf(it)).single().title shouldBe "Appointment"
		}
		patientUpdates.shouldReceiveNothing()

		// Explicit data owners are notified by the backend. The patient has access and is notified too.
		val shared = hcpApi.calendarItem.getCalendarItem(created.id)!!
		hcpApi.calendarItem.shareWith(otherHcp.dataOwnerId, shared)
		otherHcpMetadataUpdates.nextEntity().id shouldBe created.id
		patientMetadataUpdates.nextEntity().id shouldBe created.id
		patientUpdates.shouldReceiveNothing()

		patientUpdates.close()
		patientMetadataUpdates.close()
		otherHcpMetadataUpdates.close()
	}
})
