// auto-generated file
@file:JsQualifier("filters")

package com.icure.cardinal.sdk.js.filters

import com.icure.cardinal.sdk.js.model.dao.KeyComponentJs
import com.icure.cardinal.sdk.js.model.dao.ValueFilterParametersJs
import kotlin.Array
import kotlin.Double
import kotlin.String
import kotlin.js.JsName
import kotlin.js.JsQualifier

@JsName("BasicByKeysCustomFilterOption")
public external class BasicByKeysCustomFilterOptionJs(
	partial: dynamic,
) : ByKeysFilterOptionJs,
    BasicCustomFilterOptionJs {
	override val viewName: String

	override val limit: Double

	override val forDataOwnerType: ForDataOwnerFilterOptionTypeJs_BasicForDataOwnerFilterOptionTypeJs

	override val keyComponents: Array<Array<KeyComponentJs>>

	override val valueFilterParameters: ValueFilterParametersJs?

	override val patientOptionType: PatientOptionTypeJs_BasicPatientOptionTypeJs

	override val ktClass: String
}
