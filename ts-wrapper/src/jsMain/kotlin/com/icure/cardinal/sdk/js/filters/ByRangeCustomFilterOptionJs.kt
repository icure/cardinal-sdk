// auto-generated file
@file:JsQualifier("filters")

package com.icure.cardinal.sdk.js.filters

import com.icure.cardinal.sdk.js.model.dao.KeyComponentJs
import com.icure.cardinal.sdk.js.model.dao.RangeQueryParametersJs
import kotlin.Array
import kotlin.Double
import kotlin.String
import kotlin.js.JsName
import kotlin.js.JsQualifier

@JsName("ByRangeCustomFilterOption")
public external class ByRangeCustomFilterOptionJs(
	partial: dynamic,
) : ByRangeFilterOptionJs {
	override val viewName: String

	override val limit: Double

	override val forDataOwnerType: ForDataOwnerFilterOptionTypeJs

	override val keyComponents: Array<Array<KeyComponentJs>>

	override val range: RangeQueryParametersJs

	override val patientOptionType: PatientOptionTypeJs

	override val ktClass: String
}
