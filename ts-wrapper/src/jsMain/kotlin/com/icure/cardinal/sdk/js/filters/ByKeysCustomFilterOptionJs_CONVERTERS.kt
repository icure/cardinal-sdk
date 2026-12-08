// auto-generated file
package com.icure.cardinal.sdk.js.filters

import com.icure.cardinal.sdk.filters.ByKeysCustomFilterOption
import com.icure.cardinal.sdk.js.model.CheckedConverters.arrayToList
import com.icure.cardinal.sdk.js.model.CheckedConverters.intToNumber
import com.icure.cardinal.sdk.js.model.CheckedConverters.listToArray
import com.icure.cardinal.sdk.js.model.CheckedConverters.nullToUndefined
import com.icure.cardinal.sdk.js.model.CheckedConverters.numberToInt
import com.icure.cardinal.sdk.js.model.dao.KeyComponentJs
import com.icure.cardinal.sdk.js.model.dao.keyComponent_fromJs
import com.icure.cardinal.sdk.js.model.dao.keyComponent_toJs
import com.icure.cardinal.sdk.js.model.dao.valueFilterParameters_fromJs
import com.icure.cardinal.sdk.js.model.dao.valueFilterParameters_toJs
import com.icure.cardinal.sdk.model.dao.KeyComponent
import com.icure.utils.InternalIcureApi
import kotlin.Array
import kotlin.OptIn
import kotlin.Suppress
import kotlin.collections.List

@Suppress("UNUSED_VARIABLE")
@OptIn(InternalIcureApi::class)
public fun byKeysCustomFilterOption_toJs(obj: ByKeysCustomFilterOption): ByKeysCustomFilterOptionJs {
	val viewName = obj.viewName
	val limit = intToNumber(obj.limit)
	val forDataOwnerType = forDataOwnerFilterOptionType_toJs(obj.forDataOwnerType)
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
	val valueFilterParameters = nullToUndefined(
		obj.valueFilterParameters?.let { nonNull1 ->
			valueFilterParameters_toJs(nonNull1)
		}
	)
	val patientOptionType = patientOptionType_toJs(obj.patientOptionType)
	return ByKeysCustomFilterOptionJs(js("{" +
		"viewName:viewName," +
		"limit:limit," +
		"forDataOwnerType:forDataOwnerType," +
		"keyComponents:keyComponents," +
		"valueFilterParameters:valueFilterParameters," +
		"patientOptionType:patientOptionType" +
	"}"))
}

@OptIn(InternalIcureApi::class)
public fun byKeysCustomFilterOption_fromJs(obj: ByKeysCustomFilterOptionJs): ByKeysCustomFilterOption {
	val viewName = obj.viewName
	val limit = numberToInt(obj.limit, "obj.limit")
	val forDataOwnerType = forDataOwnerFilterOptionType_fromJs(obj.forDataOwnerType)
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
	val valueFilterParameters = obj.valueFilterParameters?.let { nonNull1 ->
		valueFilterParameters_fromJs(nonNull1)
	}
	val patientOptionType = patientOptionType_fromJs(obj.patientOptionType)
	return ByKeysCustomFilterOption(
		viewName = viewName,
		limit = limit,
		forDataOwnerType = forDataOwnerType,
		keyComponents = keyComponents,
		valueFilterParameters = valueFilterParameters,
		patientOptionType = patientOptionType,
	)
}
