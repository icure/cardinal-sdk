// auto-generated file
import {expectObject, expectString, extractEntry} from '../../internal/JsonDecodeUtils.mjs';
import {RangeQueryParameters} from './RangeQueryParameters.mjs';


export class ValueFilterParameters {

	/**
	 *
	 *
	 *   If not null, represents the key in the value object to check for filtering. If null, it means that the value is a scalar.
	 */
	valueKey: string | undefined;

	range: RangeQueryParameters;

	constructor(partial: Partial<ValueFilterParameters> & Pick<ValueFilterParameters, "valueKey" | "range">) {
		this.valueKey = partial.valueKey;
		this.range = partial.range;
	}

	toJSON(): object {
		const res: { [k: string]: any } = {}
		res['valueKey'] = this.valueKey ?? null
		res['range'] = this.range.toJSON()
		return res
	}

	static fromJSON(json: any, ignoreUnknownKeys: boolean = false,
			path: Array<string> = ['ValueFilterParameters']): ValueFilterParameters {
		if (typeof json != 'object') throw new Error(`Expected json object at path ${path.join("")}`)
		const jCpy = { ...json }
		const res = new ValueFilterParameters({
			valueKey: expectString(extractEntry(jCpy, 'valueKey', true, path), true, [...path, ".valueKey"]),
			range: expectObject(extractEntry(jCpy, 'range', true, path), false, ignoreUnknownKeys, [...path, ".range"], RangeQueryParameters.fromJSON),
		})
		if (!ignoreUnknownKeys) {
			const unused = Object.keys(jCpy)
			if (unused.length > 0) throw new Error(`Unexpected key(s) for json object ValueFilterParameters at path ${path.join("")}: ${unused}`)}
		return res
	}

}
