// auto-generated file
package com.icure.cardinal.sdk.js.filters

import com.icure.cardinal.sdk.filters.BasicByKeysCustomFilterOption
import com.icure.cardinal.sdk.filters.BasicByRangeCustomFilterOption
import com.icure.cardinal.sdk.filters.ByKeysCustomFilterOption
import com.icure.cardinal.sdk.filters.ByRangeCustomFilterOption
import com.icure.cardinal.sdk.filters.CustomFilterOption
import com.icure.utils.InternalIcureApi
import kotlin.OptIn
import kotlin.Suppress

@Suppress("UNUSED_VARIABLE")
@OptIn(InternalIcureApi::class)
public fun customFilterOption_toJs(obj: CustomFilterOption): CustomFilterOptionJs = when (obj) {
	is BasicByKeysCustomFilterOption -> basicByKeysCustomFilterOption_toJs(obj)
	is BasicByRangeCustomFilterOption -> basicByRangeCustomFilterOption_toJs(obj)
	is ByKeysCustomFilterOption -> byKeysCustomFilterOption_toJs(obj)
	is ByRangeCustomFilterOption -> byRangeCustomFilterOption_toJs(obj)
}

@OptIn(InternalIcureApi::class)
public fun customFilterOption_fromJs(obj: CustomFilterOptionJs): CustomFilterOption = when {
	obj is BasicByKeysCustomFilterOptionJs || obj.ktClass == "com.icure.cardinal.sdk.filters.BasicByKeysCustomFilterOption" ->basicByKeysCustomFilterOption_fromJs(obj as com.icure.cardinal.sdk.js.filters.BasicByKeysCustomFilterOptionJs)
	obj is BasicByRangeCustomFilterOptionJs || obj.ktClass == "com.icure.cardinal.sdk.filters.BasicByRangeCustomFilterOption" ->basicByRangeCustomFilterOption_fromJs(obj as com.icure.cardinal.sdk.js.filters.BasicByRangeCustomFilterOptionJs)
	obj is ByKeysCustomFilterOptionJs || obj.ktClass == "com.icure.cardinal.sdk.filters.ByKeysCustomFilterOption" ->byKeysCustomFilterOption_fromJs(obj as com.icure.cardinal.sdk.js.filters.ByKeysCustomFilterOptionJs)
	obj is ByRangeCustomFilterOptionJs || obj.ktClass == "com.icure.cardinal.sdk.filters.ByRangeCustomFilterOption" ->byRangeCustomFilterOption_fromJs(obj as com.icure.cardinal.sdk.js.filters.ByRangeCustomFilterOptionJs)
	else -> throw IllegalArgumentException("""Unknown concrete implementation for com.icure.cardinal.sdk.filters.CustomFilterOption: $obj""")
}
