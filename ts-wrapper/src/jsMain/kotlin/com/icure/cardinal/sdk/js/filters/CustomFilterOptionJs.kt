// auto-generated file
@file:JsQualifier("filters")

package com.icure.cardinal.sdk.js.filters

import com.icure.cardinal.sdk.js.model.dao.KeyComponentJs
import kotlin.Array
import kotlin.Double
import kotlin.String
import kotlin.js.JsName
import kotlin.js.JsQualifier

@JsName("CustomFilterOption")
public sealed external interface CustomFilterOptionJs {
	public val viewName: String

	public val limit: Double

	public val forDataOwnerType: ForDataOwnerFilterOptionTypeJs

	public val patientOptionType: PatientOptionTypeJs

	public val keyComponents: Array<out Array<out KeyComponentJs>>

	@JsName("${'$'}ktClass")
	public val ktClass: String
}
