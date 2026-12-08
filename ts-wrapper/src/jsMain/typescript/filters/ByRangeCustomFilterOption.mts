// auto-generated file
import {KeyComponent} from '../model/dao/KeyComponent.mjs';
import {RangeQueryParameters} from '../model/dao/RangeQueryParameters.mjs';
import {ForDataOwnerFilterOptionType} from './ForDataOwnerFilterOptionType.mjs';
import {PatientOptionType} from './PatientOptionType.mjs';


export class ByRangeCustomFilterOption {

	viewName: string;

	limit: number;

	forDataOwnerType: ForDataOwnerFilterOptionType;

	keyComponents: Array<Array<KeyComponent>>;

	range: RangeQueryParameters;

	patientOptionType: PatientOptionType;

	readonly $ktClass: 'com.icure.cardinal.sdk.filters.ByRangeCustomFilterOption' = 'com.icure.cardinal.sdk.filters.ByRangeCustomFilterOption';

	constructor(partial: Partial<ByRangeCustomFilterOption> & Pick<ByRangeCustomFilterOption, "viewName" | "limit" | "forDataOwnerType" | "keyComponents" | "range" | "patientOptionType">) {
		this.viewName = partial.viewName;
		this.limit = partial.limit;
		this.forDataOwnerType = partial.forDataOwnerType;
		this.keyComponents = partial.keyComponents;
		this.range = partial.range;
		this.patientOptionType = partial.patientOptionType;
	}

}
