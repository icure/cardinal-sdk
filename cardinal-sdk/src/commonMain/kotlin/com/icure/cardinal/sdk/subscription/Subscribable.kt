package com.icure.cardinal.sdk.subscription

import com.icure.cardinal.sdk.filters.FilterOptions
import com.icure.cardinal.sdk.model.base.Identifiable
import com.icure.cardinal.sdk.utils.DefaultValue

interface Subscribable<EntityBaseType : Identifiable<String>, EntityEventType : EntityBaseType, FilterOptionsType : FilterOptions<EntityBaseType>> {
	/**
	 * Subscribe to receive real-time notifications when an entity is updated.
	 *
	 * The subscription receives the events of the entities that match [filter] and that the backend can verify the
	 * current data owner has access to. [SubscriptionEventType.Update] events don't include changes to the security
	 * metadata of entities, such as sharing an entity with a new data owner: subscribe to
	 * [SubscriptionEventType.SecurityMetadataUpdate] for those.
	 *
	 * ## Anonymous data owners
	 *
	 * The backend can't verify that an anonymous data owner (usually a patient) has access to an entity through an
	 * anonymous delegation. An anonymous data owner receives the event of a change only if:
	 * - it has an explicit link to the entity (for example its own patient), or
	 * - the writer of the change named it as a data owner to notify. This depends on the
	 *   [AnonymousDataOwnerNotificationMode] used by the writer, and on whether the writer can identify the anonymous
	 *   data owner: when the writer is not the creator of the delegation for the anonymous data owner, the creator must
	 *   have shared delegation de-anonymization metadata with the writer (see `createDelegationDeAnonymizationMetadata`).
	 *
	 * Decrypting an entity received through a subscription may need exchange data created after the sdk was initialized:
	 * the sdk retrieves it automatically when needed.
	 *
	 * @param events the type of events that will be notified to the subscription
	 * @param filter the subscription will receive notifications only for entities matching this filter, you should
	 * make the filter as restrictive as possible.
	 * @param subscriptionConfig customize the configuration for the subscription
	 * @return a subscription that receives notifications for the configured events.
	 */
	suspend fun subscribeToEvents(
		events: Set<SubscriptionEventType>,
		filter: FilterOptionsType,
		@DefaultValue("null")
		subscriptionConfig: EntitySubscriptionConfiguration? = null
	): EntitySubscription<EntityEventType>
}
