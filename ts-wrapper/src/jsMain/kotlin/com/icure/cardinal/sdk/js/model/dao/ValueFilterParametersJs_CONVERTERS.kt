// auto-generated file
package com.icure.cardinal.sdk.js.model.dao

import com.icure.cardinal.sdk.js.model.CheckedConverters.nullToUndefined
import com.icure.cardinal.sdk.js.model.CheckedConverters.undefinedToNull
import com.icure.cardinal.sdk.model.dao.ValueFilterParameters
import kotlin.Suppress

@Suppress("UNUSED_VARIABLE")
public fun valueFilterParameters_toJs(obj: ValueFilterParameters): ValueFilterParametersJs {
	val valueKey = nullToUndefined(
		obj.valueKey
	)
	val range = rangeQueryParameters_toJs(obj.range)
	return ValueFilterParametersJs(js("{" +
		"valueKey:valueKey," +
		"range:range" +
	"}"))
}

public fun valueFilterParameters_fromJs(obj: ValueFilterParametersJs): ValueFilterParameters {
	val valueKey = undefinedToNull(obj.valueKey)
	val range = rangeQueryParameters_fromJs(obj.range)
	return ValueFilterParameters(
		valueKey = valueKey,
		range = range,
	)
}
