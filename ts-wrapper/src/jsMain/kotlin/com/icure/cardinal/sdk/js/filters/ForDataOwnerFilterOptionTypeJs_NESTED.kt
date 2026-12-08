// auto-generated file
@file:JsQualifier("filters.ForDataOwnerFilterOptionType")

package com.icure.cardinal.sdk.js.filters

import com.icure.cardinal.sdk.js.model.EntityReferenceInGroupJs
import kotlin.String
import kotlin.js.JsName
import kotlin.js.JsQualifier

@JsName("BasicForDataOwnerFilterOptionType")
public sealed external interface ForDataOwnerFilterOptionTypeJs_BasicForDataOwnerFilterOptionTypeJs : ForDataOwnerFilterOptionTypeJs

@JsName("None")
public external object ForDataOwnerFilterOptionTypeJs_NoneJs : ForDataOwnerFilterOptionTypeJs_BasicForDataOwnerFilterOptionTypeJs {
	override val ktClass: String
}

@JsName("ForSelf")
public external object ForDataOwnerFilterOptionTypeJs_ForSelfJs : ForDataOwnerFilterOptionTypeJs {
	override val ktClass: String
}

@JsName("ForDataOwner")
public external class ForDataOwnerFilterOptionTypeJs_ForDataOwnerJs(
	partial: dynamic,
) : ForDataOwnerFilterOptionTypeJs_BasicForDataOwnerFilterOptionTypeJs {
	public val dataOwnerReference: EntityReferenceInGroupJs

	override val ktClass: String
}
