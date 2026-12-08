// auto-generated file
import {KeyComponent} from '../model/dao/KeyComponent.mjs';
import {ValueFilterParameters} from '../model/dao/ValueFilterParameters.mjs';
import {ForDataOwnerFilterOptionType} from './ForDataOwnerFilterOptionType.mjs';
import {PatientOptionType} from './PatientOptionType.mjs';


export class BasicByKeysCustomFilterOption {

	viewName: string;

	limit: number;

	forDataOwnerType: ForDataOwnerFilterOptionType.BasicForDataOwnerFilterOptionType;

	keyComponents: Array<Array<KeyComponent>>;

	valueFilterParameters: ValueFilterParameters | undefined = undefined;

	patientOptionType: PatientOptionType.BasicPatientOptionType;

	readonly $ktClass: 'com.icure.cardinal.sdk.filters.BasicByKeysCustomFilterOption' = 'com.icure.cardinal.sdk.filters.BasicByKeysCustomFilterOption';

	constructor(partial: Partial<BasicByKeysCustomFilterOption> & Pick<BasicByKeysCustomFilterOption, "viewName" | "limit" | "forDataOwnerType" | "keyComponents" | "patientOptionType">) {
		this.viewName = partial.viewName;
		this.limit = partial.limit;
		this.forDataOwnerType = partial.forDataOwnerType;
		this.keyComponents = partial.keyComponents;
		if ('valueFilterParameters' in partial) this.valueFilterParameters = partial.valueFilterParameters;
		this.patientOptionType = partial.patientOptionType;
	}

}
