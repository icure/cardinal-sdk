// auto-generated file
import {expectMap, expectString, extractEntry} from '../../internal/JsonDecodeUtils.mjs';
import {CodeIdentification} from './CodeIdentification.mjs';


/**
 *
 *
 *   A lightweight reference to a code from a codification system, used as a stub in entities that reference codes
 *   without embedding the full code definition. The id is typically formatted as type|code|version.
 */
export class CodeStub implements CodeIdentification<string | undefined> {

	/**
	 *
	 *  The unique identifier, formatted as type|code|version.
	 */
	id: string | undefined = undefined;

	/**
	 *
	 *  The context where this code is used when embedded in another entity.
	 */
	context: string | undefined = undefined;

	/**
	 *
	 *  The codification system type (e.g. ICD, ICPC-2).
	 */
	type: string | undefined = undefined;

	/**
	 *
	 *  The code value within the codification system.
	 */
	code: string | undefined = undefined;

	/**
	 *
	 *  The version of the codification system.
	 */
	version: string | undefined = undefined;

	/**
	 *
	 *  A human-readable label for the context.
	 */
	contextLabel: string | undefined = undefined;

	/**
	 *
	 *  A map of language codes to localized labels for this code.
	 */
	label: { [ key: string ]: string } | undefined = undefined;

	/**
	 *  The id of the annotation this code is attached to, if any.
	 */
	annotationId: string | undefined = undefined;

	constructor(partial: Partial<CodeStub>) {
		if ('id' in partial) this.id = partial.id;
		if ('context' in partial) this.context = partial.context;
		if ('type' in partial) this.type = partial.type;
		if ('code' in partial) this.code = partial.code;
		if ('version' in partial) this.version = partial.version;
		if ('contextLabel' in partial) this.contextLabel = partial.contextLabel;
		if ('label' in partial) this.label = partial.label;
		if ('annotationId' in partial) this.annotationId = partial.annotationId;
	}

	toJSON(): object {
		const res: { [k: string]: any } = {}
		if (this.id != undefined) res['id'] = this.id
		if (this.context != undefined) res['context'] = this.context
		if (this.type != undefined) res['type'] = this.type
		if (this.code != undefined) res['code'] = this.code
		if (this.version != undefined) res['version'] = this.version
		if (this.contextLabel != undefined) res['contextLabel'] = this.contextLabel
		if (this.label != undefined) res['label'] = Object.fromEntries(Object.entries(this.label).map(([k0, v0]) => [k0, v0]))
		if (this.annotationId != undefined) res['annotationId'] = this.annotationId
		return res
	}

	static fromJSON(json: any, ignoreUnknownKeys: boolean = false,
			path: Array<string> = ['CodeStub']): CodeStub {
		if (typeof json != 'object') throw new Error(`Expected json object at path ${path.join("")}`)
		const jCpy = { ...json }
		const res = new CodeStub({
			id: expectString(extractEntry(jCpy, 'id', false, path), true, [...path, ".id"]),
			context: expectString(extractEntry(jCpy, 'context', false, path), true, [...path, ".context"]),
			type: expectString(extractEntry(jCpy, 'type', false, path), true, [...path, ".type"]),
			code: expectString(extractEntry(jCpy, 'code', false, path), true, [...path, ".code"]),
			version: expectString(extractEntry(jCpy, 'version', false, path), true, [...path, ".version"]),
			contextLabel: expectString(extractEntry(jCpy, 'contextLabel', false, path), true, [...path, ".contextLabel"]),
			label: expectMap(
				extractEntry(jCpy, 'label', false, path),
				true,
				[...path, ".label"],
				(k0, p0) => expectString(k0, false, p0),
				(v0, p0) => expectString(v0, false, p0)
			),
			annotationId: expectString(extractEntry(jCpy, 'annotationId', false, path), true, [...path, ".annotationId"]),
		})
		if (!ignoreUnknownKeys) {
			const unused = Object.keys(jCpy)
			if (unused.length > 0) throw new Error(`Unexpected key(s) for json object CodeStub at path ${path.join("")}: ${unused}`)}
		return res
	}

}
