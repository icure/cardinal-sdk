// auto-generated file
package com.icure.cardinal.sdk.js.model.dao

import com.icure.cardinal.sdk.js.model.CheckedConverters.intToNumber
import com.icure.cardinal.sdk.js.model.CheckedConverters.longToNumber
import com.icure.cardinal.sdk.js.model.CheckedConverters.nullToUndefined
import com.icure.cardinal.sdk.js.model.CheckedConverters.numberToInt
import com.icure.cardinal.sdk.js.model.CheckedConverters.numberToLong
import com.icure.cardinal.sdk.js.model.CheckedConverters.undefinedToNull
import com.icure.cardinal.sdk.model.dao.KeyComponent
import kotlin.Suppress

@Suppress("UNUSED_VARIABLE")
public fun keyComponent_toJs(obj: KeyComponent): KeyComponentJs = when (obj) {
	is KeyComponent.IntKeyComponent -> keyComponent_IntKeyComponent_toJs(obj)
	is KeyComponent.LongKeyComponent -> keyComponent_LongKeyComponent_toJs(obj)
	is KeyComponent.DoubleKeyComponent -> keyComponent_DoubleKeyComponent_toJs(obj)
	is KeyComponent.BooleanKeyComponent -> keyComponent_BooleanKeyComponent_toJs(obj)
	is KeyComponent.StringKeyComponent -> keyComponent_StringKeyComponent_toJs(obj)
}

public fun keyComponent_fromJs(obj: KeyComponentJs): KeyComponent = when {
	obj is KeyComponentJs_IntKeyComponentJs || obj.ktClass == "com.icure.cardinal.sdk.model.dao.KeyComponent.IntKeyComponent" ->keyComponent_IntKeyComponent_fromJs(obj as com.icure.cardinal.sdk.js.model.dao.KeyComponentJs_IntKeyComponentJs)
	obj is KeyComponentJs_LongKeyComponentJs || obj.ktClass == "com.icure.cardinal.sdk.model.dao.KeyComponent.LongKeyComponent" ->keyComponent_LongKeyComponent_fromJs(obj as com.icure.cardinal.sdk.js.model.dao.KeyComponentJs_LongKeyComponentJs)
	obj is KeyComponentJs_DoubleKeyComponentJs || obj.ktClass == "com.icure.cardinal.sdk.model.dao.KeyComponent.DoubleKeyComponent" ->keyComponent_DoubleKeyComponent_fromJs(obj as com.icure.cardinal.sdk.js.model.dao.KeyComponentJs_DoubleKeyComponentJs)
	obj is KeyComponentJs_BooleanKeyComponentJs || obj.ktClass == "com.icure.cardinal.sdk.model.dao.KeyComponent.BooleanKeyComponent" ->keyComponent_BooleanKeyComponent_fromJs(obj as com.icure.cardinal.sdk.js.model.dao.KeyComponentJs_BooleanKeyComponentJs)
	obj is KeyComponentJs_StringKeyComponentJs || obj.ktClass == "com.icure.cardinal.sdk.model.dao.KeyComponent.StringKeyComponent" ->keyComponent_StringKeyComponent_fromJs(obj as com.icure.cardinal.sdk.js.model.dao.KeyComponentJs_StringKeyComponentJs)
	else -> throw IllegalArgumentException("""Unknown concrete implementation for com.icure.cardinal.sdk.model.dao.KeyComponent: $obj""")
}

@Suppress("UNUSED_VARIABLE")
public fun keyComponent_IntKeyComponent_toJs(obj: KeyComponent.IntKeyComponent): KeyComponentJs_IntKeyComponentJs {
	val value = nullToUndefined(
		intToNumber(obj.value)
	)
	return KeyComponentJs_IntKeyComponentJs(js("{" +
		"value:value" +
	"}"))
}

public fun keyComponent_IntKeyComponent_fromJs(obj: KeyComponentJs_IntKeyComponentJs): KeyComponent.IntKeyComponent {
	val value = numberToInt(obj.value, "obj.value")
	return KeyComponent.IntKeyComponent(
		value = value,
	)
}

@Suppress("UNUSED_VARIABLE")
public fun keyComponent_LongKeyComponent_toJs(obj: KeyComponent.LongKeyComponent): KeyComponentJs_LongKeyComponentJs {
	val value = nullToUndefined(
		longToNumber(obj.value)
	)
	return KeyComponentJs_LongKeyComponentJs(js("{" +
		"value:value" +
	"}"))
}

public fun keyComponent_LongKeyComponent_fromJs(obj: KeyComponentJs_LongKeyComponentJs): KeyComponent.LongKeyComponent {
	val value = numberToLong(obj.value, "obj.value")
	return KeyComponent.LongKeyComponent(
		value = value,
	)
}

@Suppress("UNUSED_VARIABLE")
public fun keyComponent_DoubleKeyComponent_toJs(obj: KeyComponent.DoubleKeyComponent): KeyComponentJs_DoubleKeyComponentJs {
	val value = nullToUndefined(
		obj.value
	)
	return KeyComponentJs_DoubleKeyComponentJs(js("{" +
		"value:value" +
	"}"))
}

public fun keyComponent_DoubleKeyComponent_fromJs(obj: KeyComponentJs_DoubleKeyComponentJs): KeyComponent.DoubleKeyComponent {
	val value = undefinedToNull(obj.value)
	return KeyComponent.DoubleKeyComponent(
		value = value,
	)
}

@Suppress("UNUSED_VARIABLE")
public fun keyComponent_BooleanKeyComponent_toJs(obj: KeyComponent.BooleanKeyComponent): KeyComponentJs_BooleanKeyComponentJs {
	val value = nullToUndefined(
		obj.value
	)
	return KeyComponentJs_BooleanKeyComponentJs(js("{" +
		"value:value" +
	"}"))
}

public fun keyComponent_BooleanKeyComponent_fromJs(obj: KeyComponentJs_BooleanKeyComponentJs): KeyComponent.BooleanKeyComponent {
	val value = undefinedToNull(obj.value)
	return KeyComponent.BooleanKeyComponent(
		value = value,
	)
}

@Suppress("UNUSED_VARIABLE")
public fun keyComponent_StringKeyComponent_toJs(obj: KeyComponent.StringKeyComponent): KeyComponentJs_StringKeyComponentJs {
	val value = nullToUndefined(
		obj.value
	)
	return KeyComponentJs_StringKeyComponentJs(js("{" +
		"value:value" +
	"}"))
}

public fun keyComponent_StringKeyComponent_fromJs(obj: KeyComponentJs_StringKeyComponentJs): KeyComponent.StringKeyComponent {
	val value = undefinedToNull(obj.value)
	return KeyComponent.StringKeyComponent(
		value = value,
	)
}
