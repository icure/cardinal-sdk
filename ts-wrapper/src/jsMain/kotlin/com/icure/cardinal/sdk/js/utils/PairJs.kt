@file:JsQualifier("utils")
package com.icure.cardinal.sdk.js.utils

/**
 * Kotlin view of the typescript `Pair` class (`typescript/utils/Pair.mts`), equivalent of [kotlin.Pair].
 */
@JsName("Pair")
external class PairJs<out A, out B>(
	first: A,
	second: B,
) {
	val first: A
	val second: B
}
