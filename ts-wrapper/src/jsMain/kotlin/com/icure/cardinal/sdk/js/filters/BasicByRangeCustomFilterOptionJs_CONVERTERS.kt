// auto-generated file
package com.icure.cardinal.sdk.js.filters

import com.icure.cardinal.sdk.filters.BasicByRangeCustomFilterOption
import com.icure.cardinal.sdk.js.model.CheckedConverters.arrayToList
import com.icure.cardinal.sdk.js.model.CheckedConverters.intToNumber
import com.icure.cardinal.sdk.js.model.CheckedConverters.listToArray
import com.icure.cardinal.sdk.js.model.CheckedConverters.numberToInt
import com.icure.cardinal.sdk.js.model.dao.KeyComponentJs
import com.icure.cardinal.sdk.js.model.dao.keyComponent_fromJs
import com.icure.cardinal.sdk.js.model.dao.keyComponent_toJs
import com.icure.cardinal.sdk.js.model.dao.rangeQueryParameters_fromJs
import com.icure.cardinal.sdk.js.model.dao.rangeQueryParameters_toJs
import com.icure.cardinal.sdk.model.dao.KeyComponent
import com.icure.utils.InternalIcureApi
import kotlin.Array
import kotlin.OptIn
import kotlin.Suppress
import kotlin.collections.List

@Suppress("UNUSED_VARIABLE")
@OptIn(InternalIcureApi::class)
public fun basicByRangeCustomFilterOption_toJs(obj: BasicByRangeCustomFilterOption): BasicByRangeCustomFilterOptionJs {
	val viewName = obj.viewName
	val limit = intToNumber(obj.limit)
	val forDataOwnerType = forDataOwnerFilterOptionType_BasicForDataOwnerFilterOptionType_toJs(obj.forDataOwnerType)
	val keyComponents = listToArray(
		obj.keyComponents,
		{ x1: List<KeyComponent> ->
			listToArray(
				x1,
				{ x2: KeyComponent ->
					keyComponent_toJs(x2)
				},
			)
		},
	)
	val range = rangeQueryParameters_toJs(obj.range)
	val patientOptionType = patientOptionType_BasicPatientOptionType_toJs(obj.patientOptionType)
	return BasicByRangeCustomFilterOptionJs(js("{" +
		"viewName:viewName," +
		"limit:limit," +
		"forDataOwnerType:forDataOwnerType," +
		"keyComponents:keyComponents," +
		"range:range," +
		"patientOptionType:patientOptionType" +
	"}"))
}

@OptIn(InternalIcureApi::class)
public fun basicByRangeCustomFilterOption_fromJs(obj: BasicByRangeCustomFilterOptionJs): BasicByRangeCustomFilterOption {
	val viewName = obj.viewName
	val limit = numberToInt(obj.limit, "obj.limit")
	val forDataOwnerType = forDataOwnerFilterOptionType_BasicForDataOwnerFilterOptionType_fromJs(obj.forDataOwnerType)
	val keyComponents = arrayToList(
		obj.keyComponents,
		"obj.keyComponents",
		{ x1: Array<KeyComponentJs> ->
			arrayToList(
				x1,
				"x1",
				{ x2: KeyComponentJs ->
					keyComponent_fromJs(x2)
				},
			)
		},
	)
	val range = rangeQueryParameters_fromJs(obj.range)
	val patientOptionType = patientOptionType_BasicPatientOptionType_fromJs(obj.patientOptionType)
	return BasicByRangeCustomFilterOption(
		viewName = viewName,
		limit = limit,
		forDataOwnerType = forDataOwnerType,
		keyComponents = keyComponents,
		range = range,
		patientOptionType = patientOptionType,
	)
}
