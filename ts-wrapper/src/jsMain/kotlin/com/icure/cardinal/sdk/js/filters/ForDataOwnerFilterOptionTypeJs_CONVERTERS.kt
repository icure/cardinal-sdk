// auto-generated file
package com.icure.cardinal.sdk.js.filters

import com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType
import com.icure.cardinal.sdk.js.model.entityReferenceInGroup_fromJs
import com.icure.cardinal.sdk.js.model.entityReferenceInGroup_toJs
import kotlin.Suppress

@Suppress("UNUSED_VARIABLE")
public fun forDataOwnerFilterOptionType_BasicForDataOwnerFilterOptionType_toJs(obj: ForDataOwnerFilterOptionType.BasicForDataOwnerFilterOptionType): ForDataOwnerFilterOptionTypeJs_BasicForDataOwnerFilterOptionTypeJs = when (obj) {
	is ForDataOwnerFilterOptionType.None -> forDataOwnerFilterOptionType_None_toJs(obj)
	is ForDataOwnerFilterOptionType.ForDataOwner -> forDataOwnerFilterOptionType_ForDataOwner_toJs(obj)
}

public fun forDataOwnerFilterOptionType_BasicForDataOwnerFilterOptionType_fromJs(obj: ForDataOwnerFilterOptionTypeJs_BasicForDataOwnerFilterOptionTypeJs): ForDataOwnerFilterOptionType.BasicForDataOwnerFilterOptionType = when {
	obj is ForDataOwnerFilterOptionTypeJs_NoneJs || obj.ktClass == "com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType.None" ->forDataOwnerFilterOptionType_None_fromJs(obj as com.icure.cardinal.sdk.js.filters.ForDataOwnerFilterOptionTypeJs_NoneJs)
	obj is ForDataOwnerFilterOptionTypeJs_ForDataOwnerJs || obj.ktClass == "com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType.ForDataOwner" ->forDataOwnerFilterOptionType_ForDataOwner_fromJs(obj as com.icure.cardinal.sdk.js.filters.ForDataOwnerFilterOptionTypeJs_ForDataOwnerJs)
	else -> throw IllegalArgumentException("""Unknown concrete implementation for com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType.BasicForDataOwnerFilterOptionType: $obj""")
}

@Suppress("UNUSED_VARIABLE")
public fun forDataOwnerFilterOptionType_toJs(obj: ForDataOwnerFilterOptionType): ForDataOwnerFilterOptionTypeJs = when (obj) {
	is ForDataOwnerFilterOptionType.None -> forDataOwnerFilterOptionType_None_toJs(obj)
	is ForDataOwnerFilterOptionType.ForDataOwner -> forDataOwnerFilterOptionType_ForDataOwner_toJs(obj)
	is ForDataOwnerFilterOptionType.ForSelf -> forDataOwnerFilterOptionType_ForSelf_toJs(obj)
}

public fun forDataOwnerFilterOptionType_fromJs(obj: ForDataOwnerFilterOptionTypeJs): ForDataOwnerFilterOptionType = when {
	obj is ForDataOwnerFilterOptionTypeJs_NoneJs || obj.ktClass == "com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType.None" ->forDataOwnerFilterOptionType_None_fromJs(obj as com.icure.cardinal.sdk.js.filters.ForDataOwnerFilterOptionTypeJs_NoneJs)
	obj is ForDataOwnerFilterOptionTypeJs_ForDataOwnerJs || obj.ktClass == "com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType.ForDataOwner" ->forDataOwnerFilterOptionType_ForDataOwner_fromJs(obj as com.icure.cardinal.sdk.js.filters.ForDataOwnerFilterOptionTypeJs_ForDataOwnerJs)
	obj is ForDataOwnerFilterOptionTypeJs_ForSelfJs || obj.ktClass == "com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType.ForSelf" ->forDataOwnerFilterOptionType_ForSelf_fromJs(obj as com.icure.cardinal.sdk.js.filters.ForDataOwnerFilterOptionTypeJs_ForSelfJs)
	else -> throw IllegalArgumentException("""Unknown concrete implementation for com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType: $obj""")
}

@Suppress("UNUSED_VARIABLE")
public fun forDataOwnerFilterOptionType_None_toJs(obj: ForDataOwnerFilterOptionType.None): ForDataOwnerFilterOptionTypeJs_NoneJs = ForDataOwnerFilterOptionTypeJs_NoneJs

public fun forDataOwnerFilterOptionType_None_fromJs(obj: ForDataOwnerFilterOptionTypeJs_NoneJs): ForDataOwnerFilterOptionType.None = ForDataOwnerFilterOptionType.None

@Suppress("UNUSED_VARIABLE")
public fun forDataOwnerFilterOptionType_ForSelf_toJs(obj: ForDataOwnerFilterOptionType.ForSelf): ForDataOwnerFilterOptionTypeJs_ForSelfJs = ForDataOwnerFilterOptionTypeJs_ForSelfJs

public fun forDataOwnerFilterOptionType_ForSelf_fromJs(obj: ForDataOwnerFilterOptionTypeJs_ForSelfJs): ForDataOwnerFilterOptionType.ForSelf = ForDataOwnerFilterOptionType.ForSelf

@Suppress("UNUSED_VARIABLE")
public fun forDataOwnerFilterOptionType_ForDataOwner_toJs(obj: ForDataOwnerFilterOptionType.ForDataOwner): ForDataOwnerFilterOptionTypeJs_ForDataOwnerJs {
	val dataOwnerReference = entityReferenceInGroup_toJs(obj.dataOwnerReference)
	return ForDataOwnerFilterOptionTypeJs_ForDataOwnerJs(js("{" +
		"dataOwnerReference:dataOwnerReference" +
	"}"))
}

public fun forDataOwnerFilterOptionType_ForDataOwner_fromJs(obj: ForDataOwnerFilterOptionTypeJs_ForDataOwnerJs): ForDataOwnerFilterOptionType.ForDataOwner {
	val dataOwnerReference = entityReferenceInGroup_fromJs(obj.dataOwnerReference)
	return ForDataOwnerFilterOptionType.ForDataOwner(
		dataOwnerReference = dataOwnerReference,
	)
}
