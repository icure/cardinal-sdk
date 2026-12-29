// WARNING: This file is auto-generated. If you change it manually, your changes will be lost.
// If you want to change the way this class is generated, see [this repo](https://github.com/icure/sdk-codegen).
package com.icure.cardinal.sdk.model.notification

import com.icure.cardinal.sdk.model.requests.BulkShareOrUpdateMetadataParams
import com.icure.cardinal.sdk.utils.DefaultValue
import kotlinx.serialization.Serializable
import kotlin.String
import kotlin.collections.Map
import kotlin.collections.Set

/**
 *
 *  Requests to share entities or to update their shared metadata, with the data owners to notify of
 * the change of each
 *  entity.
 *  The server can't identify the data owners that access an entity only through anonymous
 * delegations, so the writer
 *  names them: their subscriptions receive the event for an entity even though the server can't
 * verify their access.
 */
@Serializable
data class BulkShareWithNotifications(
	/**
	 *
	 *  The share or shared metadata update requests.
	 */
	public val request: BulkShareOrUpdateMetadataParams,
	/**
	 *
	 *  Ids of the data owners to notify of the change of each entity, by entity id, in addition to the
	 * subscribers that the
	 *  server can identify as having access to the entity. They are only used to publish the event,
	 * and are not stored.
	 */
	@param:DefaultValue("emptyMap()")
	public val notify: Map<String, Set<String>> = emptyMap(),
) {
	// region BulkShareWithNotifications-BulkShareWithNotifications

	// endregion
}
