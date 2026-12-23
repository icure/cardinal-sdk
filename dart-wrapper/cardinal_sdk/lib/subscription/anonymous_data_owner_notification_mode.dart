// auto-generated file


enum AnonymousDataOwnerNotificationMode {
	none,
	required,
	available;

	static String encode(AnonymousDataOwnerNotificationMode value) {
		switch (value) {
			case AnonymousDataOwnerNotificationMode.none:
				return 'None';
			case AnonymousDataOwnerNotificationMode.required:
				return 'Required';
			case AnonymousDataOwnerNotificationMode.available:
				return 'Available';
			}
	}


	static AnonymousDataOwnerNotificationMode fromJSON(String data) {
		switch (data) {
			case "None":
				return AnonymousDataOwnerNotificationMode.none;
			case "Required":
				return AnonymousDataOwnerNotificationMode.required;
			case "Available":
				return AnonymousDataOwnerNotificationMode.available;
			default:
				throw ArgumentError('Invalid AnonymousDataOwnerNotificationMode entry value $data');
			}
	}

}
