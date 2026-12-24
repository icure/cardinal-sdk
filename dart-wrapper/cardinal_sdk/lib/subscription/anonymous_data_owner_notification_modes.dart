import 'package:cardinal_sdk/subscription/anonymous_data_owner_notification_mode.dart';

/// The default [AnonymousDataOwnerNotificationMode] of each entity type that supports subscriptions, used by the
/// methods that write entities of that type when their `notificationMode` parameter is null.
///
/// All the modes default to [AnonymousDataOwnerNotificationMode.none]: anonymous data owners (usually patients) don't
/// receive the events of their subscriptions for changes made by other data owners. Set the mode of an entity type to
/// [AnonymousDataOwnerNotificationMode.required] or [AnonymousDataOwnerNotificationMode.available] if your application
/// uses subscriptions to that entity type for anonymous data owners.
class AnonymousDataOwnerNotificationModes {
  final AnonymousDataOwnerNotificationMode calendarItem;
  final AnonymousDataOwnerNotificationMode contact;
  final AnonymousDataOwnerNotificationMode healthElement;
  final AnonymousDataOwnerNotificationMode maintenanceTask;
  final AnonymousDataOwnerNotificationMode message;
  final AnonymousDataOwnerNotificationMode patient;
  final AnonymousDataOwnerNotificationMode topic;

  const AnonymousDataOwnerNotificationModes({
    this.calendarItem = AnonymousDataOwnerNotificationMode.none,
    this.contact = AnonymousDataOwnerNotificationMode.none,
    this.healthElement = AnonymousDataOwnerNotificationMode.none,
    this.maintenanceTask = AnonymousDataOwnerNotificationMode.none,
    this.message = AnonymousDataOwnerNotificationMode.none,
    this.patient = AnonymousDataOwnerNotificationMode.none,
    this.topic = AnonymousDataOwnerNotificationMode.none,
  });

  static Map<String, dynamic> encode(AnonymousDataOwnerNotificationModes value) {
    Map<String, dynamic> entityAsMap = {
      "calendarItem": AnonymousDataOwnerNotificationMode.encode(value.calendarItem),
      "contact": AnonymousDataOwnerNotificationMode.encode(value.contact),
      "healthElement": AnonymousDataOwnerNotificationMode.encode(value.healthElement),
      "maintenanceTask": AnonymousDataOwnerNotificationMode.encode(value.maintenanceTask),
      "message": AnonymousDataOwnerNotificationMode.encode(value.message),
      "patient": AnonymousDataOwnerNotificationMode.encode(value.patient),
      "topic": AnonymousDataOwnerNotificationMode.encode(value.topic),
    };
    return entityAsMap;
  }
}
