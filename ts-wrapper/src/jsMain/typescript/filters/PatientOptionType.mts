// auto-generated file
import {EntityWithEncryptionMetadataStub} from '../crypto/entities/EntityWithEncryptionMetadataStub.mjs';
import {Pair} from '../utils/Pair.mjs';


export type PatientOptionType = PatientOptionType.BasicPatientOptionType | PatientOptionType.Patients;

export namespace PatientOptionType {

	export type BasicPatientOptionType = typeof None | SecretIds;

	export const None: {
		readonly $ktClass: 'com.icure.cardinal.sdk.filters.PatientOptionType.None'
	} = {
		$ktClass: 'com.icure.cardinal.sdk.filters.PatientOptionType.None'
	}

	export class SecretIds {

		ids: Array<string>;

		readonly $ktClass: 'com.icure.cardinal.sdk.filters.PatientOptionType.SecretIds' = 'com.icure.cardinal.sdk.filters.PatientOptionType.SecretIds';

		constructor(partial: Partial<SecretIds> & Pick<SecretIds, "ids">) {
			this.ids = partial.ids;
		}

	}

	export class Patients {

		stubs: Array<Pair<EntityWithEncryptionMetadataStub, string | undefined>>;

		readonly $ktClass: 'com.icure.cardinal.sdk.filters.PatientOptionType.Patients' = 'com.icure.cardinal.sdk.filters.PatientOptionType.Patients';

		constructor(partial: Partial<Patients> & Pick<Patients, "stubs">) {
			this.stubs = partial.stubs;
		}

	}

}
