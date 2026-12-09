// auto-generated file
import {EntityReferenceInGroup} from '../model/EntityReferenceInGroup.mjs';


export type ForDataOwnerFilterOptionType = ForDataOwnerFilterOptionType.BasicForDataOwnerFilterOptionType | typeof ForDataOwnerFilterOptionType.ForSelf;

export namespace ForDataOwnerFilterOptionType {

	export type BasicForDataOwnerFilterOptionType = typeof None | ForDataOwner;

	export const None: {
		readonly $ktClass: 'com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType.None'
	} = {
		$ktClass: 'com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType.None'
	}

	export const ForSelf: {
		readonly $ktClass: 'com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType.ForSelf'
	} = {
		$ktClass: 'com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType.ForSelf'
	}

	export class ForDataOwner {

		dataOwnerReference: EntityReferenceInGroup;

		readonly $ktClass: 'com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType.ForDataOwner' = 'com.icure.cardinal.sdk.filters.ForDataOwnerFilterOptionType.ForDataOwner';

		constructor(partial: Partial<ForDataOwner> & Pick<ForDataOwner, "dataOwnerReference">) {
			this.dataOwnerReference = partial.dataOwnerReference;
		}

	}

}
