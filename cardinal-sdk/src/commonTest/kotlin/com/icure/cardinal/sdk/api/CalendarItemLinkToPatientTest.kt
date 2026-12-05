package com.icure.cardinal.sdk.api

import com.icure.cardinal.sdk.CardinalSdk
import com.icure.cardinal.sdk.model.DecryptedCalendarItem
import com.icure.cardinal.sdk.model.DecryptedPatient
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.model.GroupScoped
import com.icure.cardinal.sdk.test.autoCancelJob
import com.icure.cardinal.sdk.test.createHcpUser
import com.icure.cardinal.sdk.test.initializeTestEnvironment
import com.icure.cardinal.sdk.test.uuid
import com.icure.cardinal.sdk.utils.DEFAULT_ENABLED
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

class CalendarItemLinkToPatientTest : StringSpec({
	val specJob = autoCancelJob()

	beforeSpec {
		initializeTestEnvironment()
	}

	suspend fun createPatientWithApi(api: CardinalSdk): DecryptedPatient =
		api.patient.createPatient(
			api.patient.withEncryptionMetadata(
				DecryptedPatient(
					id = uuid(),
					firstName = "John",
					lastName = "Doe",
				)
			)
		)

	"Should be able to link a calendar item without a linked patient to a patient".config(enabled = DEFAULT_ENABLED) {
		val api = createHcpUser().api(specJob)
		val patient = createPatientWithApi(api)
		val calendarItem = api.calendarItem.createCalendarItem(
			api.calendarItem.withEncryptionMetadata(
				DecryptedCalendarItem(
					id = uuid(),
					title = "Unlinked calendar item",
				),
				patient = null,
			)
		)
		calendarItem.secretForeignKeys.shouldBeEmpty()
		val linked = api.calendarItem.linkToPatient(calendarItem, patient, emptySet())
		linked.secretForeignKeys shouldBe api.patient.getSecretIdsOf(patient).keys
		api.calendarItem.decryptPatientIdOf(linked) shouldBe setOf(EntityReferenceInGroup(patient.id, null))
	}

	"Linking a calendar item that is already linked to a patient should fail".config(enabled = DEFAULT_ENABLED) {
		val api = createHcpUser().api(specJob)
		val patient = createPatientWithApi(api)
		val calendarItem = api.calendarItem.createCalendarItem(
			api.calendarItem.withEncryptionMetadata(
				DecryptedCalendarItem(
					id = uuid(),
					title = "Linked calendar item",
				),
				patient,
			)
		)
		shouldThrow<IllegalArgumentException> {
			api.calendarItem.linkToPatient(calendarItem, patient, emptySet())
		}
	}

	suspend fun createPatientInGroup(api: CardinalSdk, groupId: String): GroupScoped<DecryptedPatient> =
		api.patient.inGroup.createPatient(
			api.patient.inGroup.withEncryptionMetadata(
				entityGroupId = groupId,
				base = DecryptedPatient(
					id = uuid(),
					firstName = "John",
					lastName = "Doe",
				),
			),
		)

	suspend fun createCalendarItemInGroup(
		api: CardinalSdk,
		groupId: String,
		patient: GroupScoped<DecryptedPatient>?,
	): GroupScoped<DecryptedCalendarItem> =
		api.calendarItem.inGroup.createCalendarItem(
			api.calendarItem.inGroup.withEncryptionMetadata(
				entityGroupId = groupId,
				base = DecryptedCalendarItem(
					id = uuid(),
					title = "Calendar item in group",
				),
				patient = patient,
			),
		)

	"In group - should be able to link a calendar item without a linked patient to a patient".config(enabled = DEFAULT_ENABLED) {
		val hcp = createHcpUser()
		val api = hcp.api(specJob)
		val patient = createPatientInGroup(api, hcp.groupId)
		val calendarItem = createCalendarItemInGroup(api, hcp.groupId, patient = null)
		calendarItem.entity.secretForeignKeys.shouldBeEmpty()
		val linked = api.calendarItem.inGroup.linkToPatient(calendarItem, patient, emptySet())
		linked.groupId shouldBe hcp.groupId
		linked.entity.id shouldBe calendarItem.entity.id
		linked.entity.title shouldBe calendarItem.entity.title
		linked.entity.secretForeignKeys shouldBe api.patient.inGroup.getSecretIdsOf(patient).keys
		api.calendarItem.inGroup.decryptPatientIdOf(linked).map { it.entityId }.toSet() shouldBe setOf(patient.entity.id)
		// The link is persisted
		val retrieved = api.calendarItem.inGroup.getCalendarItem(hcp.groupId, calendarItem.entity.id).shouldNotBeNull()
		retrieved.entity.secretForeignKeys shouldBe linked.entity.secretForeignKeys
		retrieved.entity.rev shouldBe linked.entity.rev
	}

	"In group - the link should be shared with the requested delegates".config(enabled = DEFAULT_ENABLED) {
		val hcp = createHcpUser()
		val delegate = createHcpUser()
		val api = hcp.api(specJob)
		val delegateApi = delegate.api(specJob)
		val patient = createPatientInGroup(api, hcp.groupId)
		val calendarItem = createCalendarItemInGroup(api, hcp.groupId, patient = null)
		val linked = api.calendarItem.inGroup.linkToPatient(
			calendarItem,
			patient,
			setOf(delegate.fullReference),
		)
		val retrievedByDelegate = delegateApi.calendarItem.inGroup.encrypted.getCalendarItem(
			delegate.groupId,
			linked.entity.id,
		).shouldNotBeNull()
		delegateApi.calendarItem.inGroup.decryptPatientIdOf(retrievedByDelegate).map { it.entityId }.toSet() shouldBe
			setOf(patient.entity.id)
	}

	"In group - passing the current data owner with an explicit group as delegate should not duplicate it".config(enabled = DEFAULT_ENABLED) {
		val hcp = createHcpUser()
		val api = hcp.api(specJob)
		val patient = createPatientInGroup(api, hcp.groupId)
		val calendarItem = createCalendarItemInGroup(api, hcp.groupId, patient = null)
		val linked = api.calendarItem.inGroup.linkToPatient(
			calendarItem,
			patient,
			setOf(hcp.fullReference),
		)
		linked.entity.secretForeignKeys shouldBe api.patient.inGroup.getSecretIdsOf(patient).keys
		api.calendarItem.inGroup.decryptPatientIdOf(linked).map { it.entityId }.toSet() shouldBe setOf(patient.entity.id)
		// The existing self-delegation is updated: no extra delegation is created for the current data owner
		linked.entity.securityMetadata.shouldNotBeNull().secureDelegations.size shouldBe
			calendarItem.entity.securityMetadata.shouldNotBeNull().secureDelegations.size
	}

	"In group - linking a calendar item that is already linked to a patient should fail".config(enabled = DEFAULT_ENABLED) {
		val hcp = createHcpUser()
		val api = hcp.api(specJob)
		val patient = createPatientInGroup(api, hcp.groupId)
		val calendarItem = createCalendarItemInGroup(api, hcp.groupId, patient)
		shouldThrow<IllegalArgumentException> {
			api.calendarItem.inGroup.linkToPatient(calendarItem, patient, emptySet())
		}
	}

	"In group - linking a calendar item to a patient in a different group should fail".config(enabled = DEFAULT_ENABLED) {
		val hcp = createHcpUser()
		val api = hcp.api(specJob)
		val patient = createPatientInGroup(api, hcp.groupId)
		val calendarItem = createCalendarItemInGroup(api, hcp.groupId, patient = null)
		val otherGroupId = "other-${uuid()}"
		shouldThrow<IllegalArgumentException> {
			api.calendarItem.inGroup.linkToPatient(
				calendarItem,
				GroupScoped(patient.entity, otherGroupId),
				emptySet(),
			)
		}.message.shouldNotBeNull() shouldContain "must be in the same group"
		// The calendar item must not have been modified
		api.calendarItem.inGroup.getCalendarItem(hcp.groupId, calendarItem.entity.id).shouldNotBeNull().also {
			it.entity.rev shouldBe calendarItem.entity.rev
			it.entity.secretForeignKeys.shouldBeEmpty()
		}
	}
})
