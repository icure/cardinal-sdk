package com.icure.cardinal.sdk.api

import com.icure.cardinal.sdk.CardinalSdk
import com.icure.cardinal.sdk.crypto.entities.SecretIdUseOption
import com.icure.cardinal.sdk.api.raw.impl.RawGroupApiImpl
import com.icure.cardinal.sdk.model.DatabaseInitialisation
import com.icure.cardinal.sdk.model.DecryptedCalendarItem
import com.icure.cardinal.sdk.model.DecryptedPatient
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.model.GroupScoped
import com.icure.cardinal.sdk.test.DefaultRawApiConfig
import com.icure.cardinal.sdk.test.autoCancelJob
import com.icure.cardinal.sdk.test.baseUrl
import com.icure.cardinal.sdk.test.createHcpUser
import com.icure.cardinal.sdk.test.initializeTestEnvironment
import com.icure.cardinal.sdk.test.superadminAuth
import com.icure.cardinal.sdk.test.uuid
import com.icure.cardinal.sdk.utils.DEFAULT_ENABLED
import com.icure.cardinal.sdk.utils.LOCAL_ENV_ONLY
import com.icure.utils.InternalIcureApi
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

@OptIn(InternalIcureApi::class)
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
		val linked = api.calendarItem.linkToPatient(calendarItem, patient, emptySet(), SecretIdUseOption.UseAnySharedWithHierarchy)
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
			api.calendarItem.linkToPatient(calendarItem, patient, emptySet(), SecretIdUseOption.UseAnySharedWithHierarchy)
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
		val linked = api.calendarItem.inGroup.linkToPatient(calendarItem, patient, emptySet(), SecretIdUseOption.UseAnySharedWithHierarchy)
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
			SecretIdUseOption.UseAnySharedWithHierarchy,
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
			SecretIdUseOption.UseAnySharedWithHierarchy,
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
			api.calendarItem.inGroup.linkToPatient(calendarItem, patient, emptySet(), SecretIdUseOption.UseAnySharedWithHierarchy)
		}
	}

	// Cross-group tests: an hcp in a parent group (inheriting permissions) can work on entities of its own group and
	// of a child group.
	var crossGroupIds: Pair<String, String>? = null
	suspend fun parentAndChildGroups(): Pair<String, String> = crossGroupIds ?: run {
		val parentGroupId = "parent-${uuid()}"
		val childGroupId = "child-${uuid()}"
		val groupApi = RawGroupApiImpl(baseUrl, superadminAuth(), DefaultRawApiConfig)
		groupApi.createGroup(
			parentGroupId,
			name = "parent",
			password = uuid(),
			initialisationData = DatabaseInitialisation(),
		).successBody()
		groupApi.createGroup(
			childGroupId,
			name = "child",
			password = uuid(),
			initialisationData = DatabaseInitialisation(),
			superGroup = parentGroupId,
		).successBody()
		(parentGroupId to childGroupId).also { crossGroupIds = it }
	}

	suspend fun testLinkAcrossGroups(calendarItemInParent: Boolean) {
		val (parentGroupId, childGroupId) = parentAndChildGroups()
		val calendarItemGroupId = if (calendarItemInParent) parentGroupId else childGroupId
		val patientGroupId = if (calendarItemInParent) childGroupId else parentGroupId
		val hcp = createHcpUser(inGroup = parentGroupId, inheritsPermissions = true)
		val delegate = createHcpUser(inGroup = parentGroupId, inheritsPermissions = true)
		val api = hcp.api(specJob)
		val delegateApi = delegate.api(specJob)
		val patient = createPatientInGroup(api, patientGroupId)
		val calendarItem = createCalendarItemInGroup(api, calendarItemGroupId, patient = null)
		val linked = api.calendarItem.inGroup.linkToPatient(calendarItem, patient, setOf(delegate.fullReference), SecretIdUseOption.UseAnySharedWithHierarchy)
		linked.groupId shouldBe calendarItemGroupId
		linked.entity.secretForeignKeys shouldBe api.patient.inGroup.getSecretIdsOf(patient).keys
		val expectedPatientReference = setOf(EntityReferenceInGroup(patient.entity.id, patientGroupId))
		api.calendarItem.inGroup.decryptPatientIdOf(linked) shouldBe expectedPatientReference
		// Same result as an item created already linked to the patient
		val createdLinked = createCalendarItemInGroup(api, calendarItemGroupId, patient)
		api.calendarItem.inGroup.decryptPatientIdOf(createdLinked) shouldBe expectedPatientReference
		// The delegate can read the link
		val retrievedByDelegate = delegateApi.calendarItem.inGroup.encrypted.getCalendarItem(
			calendarItemGroupId,
			linked.entity.id,
		).shouldNotBeNull()
		delegateApi.calendarItem.inGroup.decryptPatientIdOf(retrievedByDelegate) shouldBe expectedPatientReference
		// Sharing the linked item afterwards keeps the reference to the patient's group
		val otherDelegate = createHcpUser(inGroup = parentGroupId, inheritsPermissions = true)
		api.calendarItem.inGroup.shareWith(otherDelegate.fullReference, linked)
		val retrievedByOtherDelegate = otherDelegate.api(specJob).calendarItem.inGroup.encrypted.getCalendarItem(
			calendarItemGroupId,
			linked.entity.id,
		).shouldNotBeNull()
		otherDelegate.api(specJob).calendarItem.inGroup.decryptPatientIdOf(retrievedByOtherDelegate) shouldBe
			expectedPatientReference
	}

	"In group - should link a calendar item in the user's group to a patient in another group"
		.config(enabled = DEFAULT_ENABLED && LOCAL_ENV_ONLY) {
			testLinkAcrossGroups(calendarItemInParent = true)
		}

	"In group - should link a calendar item in another group to a patient in the user's group"
		.config(enabled = DEFAULT_ENABLED && LOCAL_ENV_ONLY) {
			testLinkAcrossGroups(calendarItemInParent = false)
		}
})
