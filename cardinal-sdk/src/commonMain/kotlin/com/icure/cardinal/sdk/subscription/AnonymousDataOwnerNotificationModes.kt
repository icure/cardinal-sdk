package com.icure.cardinal.sdk.subscription

import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.utils.InternalIcureApi
import kotlinx.serialization.Serializable

/**
 * The default [AnonymousDataOwnerNotificationMode] of each entity type that supports subscriptions, used by the methods
 * that write entities of that type when their `notificationMode` parameter is null (the default).
 *
 * All the modes default to [AnonymousDataOwnerNotificationMode.None]: anonymous data owners (usually patients) don't
 * receive the events of their subscriptions for changes made by other data owners. Set the mode of an entity type to
 * [AnonymousDataOwnerNotificationMode.Required] or [AnonymousDataOwnerNotificationMode.Available] if your application
 * uses subscriptions to that entity type for anonymous data owners.
 */
@Serializable
data class AnonymousDataOwnerNotificationModes(
	val calendarItem: AnonymousDataOwnerNotificationMode = AnonymousDataOwnerNotificationMode.None,
	val contact: AnonymousDataOwnerNotificationMode = AnonymousDataOwnerNotificationMode.None,
	val healthElement: AnonymousDataOwnerNotificationMode = AnonymousDataOwnerNotificationMode.None,
	val maintenanceTask: AnonymousDataOwnerNotificationMode = AnonymousDataOwnerNotificationMode.None,
	val message: AnonymousDataOwnerNotificationMode = AnonymousDataOwnerNotificationMode.None,
	val patient: AnonymousDataOwnerNotificationMode = AnonymousDataOwnerNotificationMode.None,
	val topic: AnonymousDataOwnerNotificationMode = AnonymousDataOwnerNotificationMode.None,
) {
	/**
	 * The default mode for entities of type [entityType]. Entity types that don't support notifications to anonymous
	 * data owners always use [AnonymousDataOwnerNotificationMode.None].
	 */
	@InternalIcureApi
	internal fun forEntityType(entityType: EntityWithEncryptionMetadataTypeName): AnonymousDataOwnerNotificationMode =
		when (entityType) {
			EntityWithEncryptionMetadataTypeName.CalendarItem -> calendarItem
			EntityWithEncryptionMetadataTypeName.Contact -> contact
			EntityWithEncryptionMetadataTypeName.HealthElement -> healthElement
			EntityWithEncryptionMetadataTypeName.MaintenanceTask -> maintenanceTask
			EntityWithEncryptionMetadataTypeName.Message -> message
			EntityWithEncryptionMetadataTypeName.Patient -> patient
			EntityWithEncryptionMetadataTypeName.Topic -> topic
			else -> AnonymousDataOwnerNotificationMode.None
		}
}
