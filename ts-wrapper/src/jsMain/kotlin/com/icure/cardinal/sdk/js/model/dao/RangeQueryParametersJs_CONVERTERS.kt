// auto-generated file
package com.icure.cardinal.sdk.js.model.dao

import com.icure.cardinal.sdk.model.dao.RangeQueryParameters
import kotlin.Suppress

@Suppress("UNUSED_VARIABLE")
public fun rangeQueryParameters_toJs(obj: RangeQueryParameters): RangeQueryParametersJs {
	val startKey = keyComponent_toJs(obj.startKey)
	val endKey = keyComponent_toJs(obj.endKey)
	return RangeQueryParametersJs(js("{" +
		"startKey:startKey," +
		"endKey:endKey" +
	"}"))
}

public fun rangeQueryParameters_fromJs(obj: RangeQueryParametersJs): RangeQueryParameters {
	val startKey = keyComponent_fromJs(obj.startKey)
	val endKey = keyComponent_fromJs(obj.endKey)
	return RangeQueryParameters(
		startKey = startKey,
		endKey = endKey,
	)
}
