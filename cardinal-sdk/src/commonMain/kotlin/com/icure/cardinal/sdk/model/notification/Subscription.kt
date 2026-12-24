// WARNING: This file is auto-generated. If you change it manually, your changes will be lost.
// If you want to change the way this class is generated, see [this repo](https://github.com/icure/sdk-codegen).
package com.icure.cardinal.sdk.model.notification

import com.icure.cardinal.sdk.model.base.Identifiable
import com.icure.cardinal.sdk.model.filter.chain.FilterChain
import com.icure.cardinal.sdk.model.specializations.AccessControlKeyHexString
import com.icure.cardinal.sdk.utils.DefaultValue
import kotlin.Boolean
import kotlin.String
import kotlin.collections.List

/**
 * Represents a real-time event subscription for a specific entity class. Clients use this DTO to
 * declare which event types and optional filter criteria they want to be notified about.
 * /
 */

data class Subscription<O : Identifiable<String>>(
	/**
	 * The list of event types (CREATE, UPDATE, DELETE) to subscribe to.
	 */
	public val eventTypes: List<SubscriptionEventType>,
	/**
	 * The fully-qualified or short class name of the entity to observe.
	 */
	public val entityClass: String,
	/**
	 * An optional filter chain that narrows which entity instances trigger notifications.
	 */
	public val filter: FilterChain<O>?,
	/**
	 *
	 *  Deprecated and ignored: kept so that existing clients can still send it. Access control keys
	 * never grant access to
	 *  the events of a subscription. Data owners that access an entity only through anonymous
	 * delegations receive its
	 *  events when its writer names them in the data owners to notify.
	 */
	public val accessControlKeys: List<AccessControlKeyHexString>?,
	/**
	 * When true, uses Cardinal model serialization for the entity payloads.
	 */
	public val useCardinalModelSerialization: Boolean? = null,
	/**
	 * When true, uses Cardinal model serialization for the entity payloads.
	 */
	public val cardinalSdkVersion: String? = null,
	/**
	 * When true, uses Cardinal model serialization for the entity payloads.
	 */
	@param:DefaultValue("false")
	public val includeLegacyFields: Boolean = false,
) {
  // region Subscription-Subscription

  // endregion
}
