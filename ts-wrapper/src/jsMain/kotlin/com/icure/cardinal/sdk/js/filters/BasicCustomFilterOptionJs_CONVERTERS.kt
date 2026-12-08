// auto-generated file
package com.icure.cardinal.sdk.js.filters

import com.icure.cardinal.sdk.filters.BasicByKeysCustomFilterOption
import com.icure.cardinal.sdk.filters.BasicByRangeCustomFilterOption
import com.icure.cardinal.sdk.filters.BasicCustomFilterOption
import com.icure.utils.InternalIcureApi
import kotlin.OptIn
import kotlin.Suppress

@Suppress("UNUSED_VARIABLE")
@OptIn(InternalIcureApi::class)
public fun basicCustomFilterOption_toJs(obj: BasicCustomFilterOption): BasicCustomFilterOptionJs = when (obj) {
	is BasicByKeysCustomFilterOption -> basicByKeysCustomFilterOption_toJs(obj)
	is BasicByRangeCustomFilterOption -> basicByRangeCustomFilterOption_toJs(obj)
}

@OptIn(InternalIcureApi::class)
public fun basicCustomFilterOption_fromJs(obj: BasicCustomFilterOptionJs): BasicCustomFilterOption = when {
	obj is BasicByKeysCustomFilterOptionJs || obj.ktClass == "com.icure.cardinal.sdk.filters.BasicByKeysCustomFilterOption" ->basicByKeysCustomFilterOption_fromJs(obj as com.icure.cardinal.sdk.js.filters.BasicByKeysCustomFilterOptionJs)
	obj is BasicByRangeCustomFilterOptionJs || obj.ktClass == "com.icure.cardinal.sdk.filters.BasicByRangeCustomFilterOption" ->basicByRangeCustomFilterOption_fromJs(obj as com.icure.cardinal.sdk.js.filters.BasicByRangeCustomFilterOptionJs)
	else -> throw IllegalArgumentException("""Unknown concrete implementation for com.icure.cardinal.sdk.filters.BasicCustomFilterOption: $obj""")
}
