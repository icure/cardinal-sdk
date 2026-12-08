// auto-generated file
import {expectObject, extractEntry} from '../../internal/JsonDecodeUtils.mjs';
import {KeyComponent} from './KeyComponent.mjs';


export class RangeQueryParameters {

	/**
	 *
	 *  The key component the range query starts from, inclusive.
	 */
	startKey: KeyComponent;

	/**
	 *
	 *  The key component the range query ends at, inclusive.
	 */
	endKey: KeyComponent;

	constructor(partial: Partial<RangeQueryParameters> & Pick<RangeQueryParameters, "startKey" | "endKey">) {
		this.startKey = partial.startKey;
		this.endKey = partial.endKey;
	}

	toJSON(): object {
		const res: { [k: string]: any } = {}
		res['startKey'] = this.startKey.toJSON()
		res['endKey'] = this.endKey.toJSON()
		return res
	}

	static fromJSON(json: any, ignoreUnknownKeys: boolean = false,
			path: Array<string> = ['RangeQueryParameters']): RangeQueryParameters {
		if (typeof json != 'object') throw new Error(`Expected json object at path ${path.join("")}`)
		const jCpy = { ...json }
		const res = new RangeQueryParameters({
			startKey: expectObject(extractEntry(jCpy, 'startKey', true, path), false, ignoreUnknownKeys, [...path, ".startKey"], KeyComponent.fromJSON),
			endKey: expectObject(extractEntry(jCpy, 'endKey', true, path), false, ignoreUnknownKeys, [...path, ".endKey"], KeyComponent.fromJSON),
		})
		if (!ignoreUnknownKeys) {
			const unused = Object.keys(jCpy)
			if (unused.length > 0) throw new Error(`Unexpected key(s) for json object RangeQueryParameters at path ${path.join("")}: ${unused}`)}
		return res
	}

}
