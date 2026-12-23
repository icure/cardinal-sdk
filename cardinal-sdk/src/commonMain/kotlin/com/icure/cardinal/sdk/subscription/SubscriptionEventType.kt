package com.icure.cardinal.sdk.subscription

import kotlinx.serialization.Serializable

/**
 * The types of events that a subscription can receive.
 */
@Serializable
enum class SubscriptionEventType {
	/**
	 * An entity was created.
	 */
	Create,

	/**
	 * The content of an entity was modified, or the entity was deleted or undeleted.
	 *
	 * Changes to the security metadata of an entity (for example sharing it with a new data owner) don't trigger this
	 * event: subscribe to [SecurityMetadataUpdate] to receive them.
	 */
	Update,

	/**
	 * The security metadata of an entity changed, for example because the entity was shared with a new data owner.
	 *
	 * The event is sent to every subscriber with access to the entity after the change, including data owners that
	 * just gained access to it. The event doesn't say what changed: use the `getDataOwnersWithAccessTo` method of the
	 * entity's api if you need to know which data owners can access the entity.
	 */
	SecurityMetadataUpdate,
}
