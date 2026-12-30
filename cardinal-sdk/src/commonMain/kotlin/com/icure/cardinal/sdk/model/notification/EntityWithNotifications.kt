// WARNING: This file is auto-generated. If you change it manually, your changes will be lost.
// If you want to change the way this class is generated, see [this repo](https://github.com/icure/sdk-codegen).
package com.icure.cardinal.sdk.model.notification

import com.icure.cardinal.sdk.utils.DefaultValue
import kotlinx.serialization.Serializable
import kotlin.String
import kotlin.collections.Set

/**
 *
 *  An entity to create, modify, delete or undelete, with the data owners to notify of the change.
 *  The server can't identify the data owners that access an entity only through anonymous
 * delegations, so the writer
 *  names them: their subscriptions receive the event for this entity even though the server can't
 * verify their access.
 */
@Serializable
data class EntityWithNotifications<T>(
	/**
	 *
	 *  The entity to create or modify, or the id and revision of the entity to delete or undelete.
	 */
	public val entity: T,
	/**
	 *
	 *  Ids of the data owners to notify of the change, in addition to the subscribers that the server
	 * can identify as
	 *  having access to the entity. They are only used to publish the event, and are not stored.
	 */
	@param:DefaultValue("emptySet()")
	public val notify: Set<String> = emptySet(),
) {
	// region EntityWithNotifications-EntityWithNotifications

	// endregion
}
