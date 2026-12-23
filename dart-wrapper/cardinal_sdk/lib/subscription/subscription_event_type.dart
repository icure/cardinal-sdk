// auto-generated file


enum SubscriptionEventType {
	create,
	update,
	securityMetadataUpdate;

	static String encode(SubscriptionEventType value) {
		switch (value) {
			case SubscriptionEventType.create:
				return 'Create';
			case SubscriptionEventType.update:
				return 'Update';
			case SubscriptionEventType.securityMetadataUpdate:
				return 'SecurityMetadataUpdate';
			}
	}


	static SubscriptionEventType fromJSON(String data) {
		switch (data) {
			case "Create":
				return SubscriptionEventType.create;
			case "Update":
				return SubscriptionEventType.update;
			case "SecurityMetadataUpdate":
				return SubscriptionEventType.securityMetadataUpdate;
			default:
				throw ArgumentError('Invalid SubscriptionEventType entry value $data');
			}
	}

}
