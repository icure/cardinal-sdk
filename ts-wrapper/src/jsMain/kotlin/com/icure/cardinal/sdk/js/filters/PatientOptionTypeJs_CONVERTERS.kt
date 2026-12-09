// auto-generated file
package com.icure.cardinal.sdk.js.filters

import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataStub
import com.icure.cardinal.sdk.filters.PatientOptionType
import com.icure.cardinal.sdk.js.crypto.entities.EntityWithEncryptionMetadataStubJs
import com.icure.cardinal.sdk.js.crypto.entities.entityWithEncryptionMetadataStub_fromJs
import com.icure.cardinal.sdk.js.crypto.entities.entityWithEncryptionMetadataStub_toJs
import com.icure.cardinal.sdk.js.model.CheckedConverters.arrayToList
import com.icure.cardinal.sdk.js.model.CheckedConverters.listToArray
import com.icure.cardinal.sdk.js.model.CheckedConverters.nullToUndefined
import com.icure.cardinal.sdk.js.model.CheckedConverters.pairToJs
import com.icure.cardinal.sdk.js.model.CheckedConverters.pairToKt
import com.icure.cardinal.sdk.js.model.CheckedConverters.undefinedToNull
import com.icure.cardinal.sdk.js.utils.PairJs
import com.icure.utils.InternalIcureApi
import kotlin.OptIn
import kotlin.Pair
import kotlin.String
import kotlin.Suppress

@Suppress("UNUSED_VARIABLE")
public fun patientOptionType_BasicPatientOptionType_toJs(obj: PatientOptionType.BasicPatientOptionType): PatientOptionTypeJs_BasicPatientOptionTypeJs = when (obj) {
	is PatientOptionType.None -> patientOptionType_None_toJs(obj)
	is PatientOptionType.SecretIds -> patientOptionType_SecretIds_toJs(obj)
}

public fun patientOptionType_BasicPatientOptionType_fromJs(obj: PatientOptionTypeJs_BasicPatientOptionTypeJs): PatientOptionType.BasicPatientOptionType = when {
	obj is PatientOptionTypeJs_NoneJs || obj.ktClass == "com.icure.cardinal.sdk.filters.PatientOptionType.None" ->patientOptionType_None_fromJs(obj as com.icure.cardinal.sdk.js.filters.PatientOptionTypeJs_NoneJs)
	obj is PatientOptionTypeJs_SecretIdsJs || obj.ktClass == "com.icure.cardinal.sdk.filters.PatientOptionType.SecretIds" ->patientOptionType_SecretIds_fromJs(obj as com.icure.cardinal.sdk.js.filters.PatientOptionTypeJs_SecretIdsJs)
	else -> throw IllegalArgumentException("""Unknown concrete implementation for com.icure.cardinal.sdk.filters.PatientOptionType.BasicPatientOptionType: $obj""")
}

@Suppress("UNUSED_VARIABLE")
@OptIn(InternalIcureApi::class)
public fun patientOptionType_toJs(obj: PatientOptionType): PatientOptionTypeJs = when (obj) {
	is PatientOptionType.None -> patientOptionType_None_toJs(obj)
	is PatientOptionType.SecretIds -> patientOptionType_SecretIds_toJs(obj)
	is PatientOptionType.Patients -> patientOptionType_Patients_toJs(obj)
}

@OptIn(InternalIcureApi::class)
public fun patientOptionType_fromJs(obj: PatientOptionTypeJs): PatientOptionType = when {
	obj is PatientOptionTypeJs_NoneJs || obj.ktClass == "com.icure.cardinal.sdk.filters.PatientOptionType.None" ->patientOptionType_None_fromJs(obj as com.icure.cardinal.sdk.js.filters.PatientOptionTypeJs_NoneJs)
	obj is PatientOptionTypeJs_SecretIdsJs || obj.ktClass == "com.icure.cardinal.sdk.filters.PatientOptionType.SecretIds" ->patientOptionType_SecretIds_fromJs(obj as com.icure.cardinal.sdk.js.filters.PatientOptionTypeJs_SecretIdsJs)
	obj is PatientOptionTypeJs_PatientsJs || obj.ktClass == "com.icure.cardinal.sdk.filters.PatientOptionType.Patients" ->patientOptionType_Patients_fromJs(obj as com.icure.cardinal.sdk.js.filters.PatientOptionTypeJs_PatientsJs)
	else -> throw IllegalArgumentException("""Unknown concrete implementation for com.icure.cardinal.sdk.filters.PatientOptionType: $obj""")
}

@Suppress("UNUSED_VARIABLE")
public fun patientOptionType_None_toJs(obj: PatientOptionType.None): PatientOptionTypeJs_NoneJs = PatientOptionTypeJs_NoneJs

public fun patientOptionType_None_fromJs(obj: PatientOptionTypeJs_NoneJs): PatientOptionType.None = PatientOptionType.None

@Suppress("UNUSED_VARIABLE")
public fun patientOptionType_SecretIds_toJs(obj: PatientOptionType.SecretIds): PatientOptionTypeJs_SecretIdsJs {
	val ids = listToArray(
		obj.ids,
		{ x1: String ->
			x1
		},
	)
	return PatientOptionTypeJs_SecretIdsJs(js("{" +
		"ids:ids" +
	"}"))
}

public fun patientOptionType_SecretIds_fromJs(obj: PatientOptionTypeJs_SecretIdsJs): PatientOptionType.SecretIds {
	val ids = arrayToList(
		obj.ids,
		"obj.ids",
		{ x1: String ->
			x1
		},
	)
	return PatientOptionType.SecretIds(
		ids = ids,
	)
}

@Suppress("UNUSED_VARIABLE")
@OptIn(InternalIcureApi::class)
public fun patientOptionType_Patients_toJs(obj: PatientOptionType.Patients): PatientOptionTypeJs_PatientsJs {
	val stubs = listToArray(
		obj.stubs,
		{ x1: Pair<EntityWithEncryptionMetadataStub, String?> ->
			pairToJs(
				x1,
				{ x2: EntityWithEncryptionMetadataStub ->
					entityWithEncryptionMetadataStub_toJs(x2)
				},
				{ x2: String? ->
					nullToUndefined(
						x2
					)
				},
			)
		},
	)
	return PatientOptionTypeJs_PatientsJs(js("{" +
		"stubs:stubs" +
	"}"))
}

@OptIn(InternalIcureApi::class)
public fun patientOptionType_Patients_fromJs(obj: PatientOptionTypeJs_PatientsJs): PatientOptionType.Patients {
	val stubs = arrayToList(
		obj.stubs,
		"obj.stubs",
		{ x1: PairJs<EntityWithEncryptionMetadataStubJs, String?> ->
			pairToKt(
				x1,
				"x1",
				{ x2: EntityWithEncryptionMetadataStubJs ->
					entityWithEncryptionMetadataStub_fromJs(x2)
				},
				{ x2: String? ->
					undefinedToNull(x2)
				},
			)
		},
	)
	return PatientOptionType.Patients(
		stubs = stubs,
	)
}
