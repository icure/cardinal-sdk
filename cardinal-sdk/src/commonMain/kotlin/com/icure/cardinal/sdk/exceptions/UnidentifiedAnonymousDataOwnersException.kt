@file:OptIn(ExperimentalJsExport::class)

package com.icure.cardinal.sdk.exceptions

import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

/**
 * Thrown by methods that write entities using [com.icure.cardinal.sdk.subscription.AnonymousDataOwnerNotificationMode.Required]
 * when the current user can't identify all the anonymous data owners with access to some of the entities.
 *
 * Nothing was sent to the backend: no entity was written.
 *
 * @param entityIds ids of the entities shared with anonymous data owners that the current user can't identify.
 */
@JsExport
class UnidentifiedAnonymousDataOwnersException internal constructor(
	@JsExport.Ignore
	val entityIds: Set<String>,
) : Exception(
	"Can't identify all the anonymous data owners to notify for the entities $entityIds. " +
		"Share de-anonymization metadata with the current data owner, or use another AnonymousDataOwnerNotificationMode."
)
