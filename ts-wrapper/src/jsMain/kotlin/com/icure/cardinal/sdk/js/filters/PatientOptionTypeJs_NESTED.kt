// auto-generated file
@file:JsQualifier("filters.PatientOptionType")

package com.icure.cardinal.sdk.js.filters

import com.icure.cardinal.sdk.js.crypto.entities.EntityWithEncryptionMetadataStubJs
import com.icure.cardinal.sdk.js.utils.PairJs
import kotlin.Array
import kotlin.String
import kotlin.js.JsName
import kotlin.js.JsQualifier

@JsName("BasicPatientOptionType")
public sealed external interface PatientOptionTypeJs_BasicPatientOptionTypeJs : PatientOptionTypeJs

@JsName("None")
public external object PatientOptionTypeJs_NoneJs : PatientOptionTypeJs_BasicPatientOptionTypeJs {
	override val ktClass: String
}

@JsName("SecretIds")
public external class PatientOptionTypeJs_SecretIdsJs(
	partial: dynamic,
) : PatientOptionTypeJs_BasicPatientOptionTypeJs {
	public val ids: Array<String>

	override val ktClass: String
}

@JsName("Patients")
public external class PatientOptionTypeJs_PatientsJs(
	partial: dynamic,
) : PatientOptionTypeJs {
	public val stubs: Array<PairJs<EntityWithEncryptionMetadataStubJs, String?>>

	override val ktClass: String
}
