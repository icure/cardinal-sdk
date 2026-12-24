// auto-generated file

/**
 *
 *  Decides whether a method that writes an entity notifies the subscriptions of the anonymous data owners with access
 *  to the entity.
 *
 *  The backend can't identify the data owners that access an entity only through anonymous delegations (usually
 *  patients), so it can't send them the events of their subscriptions on its own. Instead, the writer identifies them
 *  and names them in the request.
 *  The writer can identify an anonymous data owner if:
 *  - the writer is the delegator or the delegate of the anonymous delegation, or
 *  - de-anonymization metadata for the delegation was shared with the writer (see `createDelegationDeAnonymizationMetadata`
 *    in the api of the entity).
 *
 *  Identifying the data owners may need some extra requests to the backend (to get the de-anonymization metadata, and
 *  for delete and undelete methods to get the entity being deleted or undeleted), which are not done when using [None].
 *
 *  Methods that take a mode as a nullable parameter use the default mode configured in the sdk options for the type of
 *  the entity when the parameter is null (see [AnonymousDataOwnerNotificationModes]).
 */
export enum AnonymousDataOwnerNotificationMode {
	None = "None",
	Required = "Required",
	Available = "Available"
}
