// auto-generated file
import {expectBoolean, expectNumber, expectString, extractEntry} from '../../internal/JsonDecodeUtils.mjs';


export type KeyComponent = KeyComponent.IntKeyComponent | KeyComponent.LongKeyComponent | KeyComponent.DoubleKeyComponent | KeyComponent.BooleanKeyComponent | KeyComponent.StringKeyComponent;

export namespace KeyComponent {

	export class IntKeyComponent {

		value: number | undefined;

		readonly $ktClass: 'com.icure.cardinal.sdk.model.dao.KeyComponent.IntKeyComponent' = 'com.icure.cardinal.sdk.model.dao.KeyComponent.IntKeyComponent';

		constructor(partial: Partial<IntKeyComponent> & Pick<IntKeyComponent, "value">) {
			this.value = partial.value;
		}

		toJSON(): object {
			const res: { [k: string]: any } = {}
			res['value'] = this.value ?? null
			res['$ktClass'] = 'com.icure.cardinal.sdk.model.dao.KeyComponent.IntKeyComponent'
			return res
		}

		static fromJSON(json: any, ignoreUnknownKeys: boolean = false,
				path: Array<string> = ['IntKeyComponent']): IntKeyComponent {
			if (typeof json != 'object') throw new Error(`Expected json object at path ${path.join("")}`)
			const jCpy = { ...json }
			if (extractEntry(jCpy, '\$ktClass', true, path) !== 'com.icure.cardinal.sdk.model.dao.KeyComponent.IntKeyComponent') throw new Error(`Unexpected value for ${path.join("")} class marker, should be "com.icure.cardinal.sdk.model.dao.KeyComponent.IntKeyComponent". The provided json doesn't represent a IntKeyComponent`)
			const res = new IntKeyComponent({
				value: expectNumber(extractEntry(jCpy, 'value', true, path), true, true, [...path, ".value"]),
			})
			if (!ignoreUnknownKeys) {
				const unused = Object.keys(jCpy)
				if (unused.length > 0) throw new Error(`Unexpected key(s) for json object IntKeyComponent at path ${path.join("")}: ${unused}`)}
			return res
		}

	}

	export class LongKeyComponent {

		value: number | undefined;

		readonly $ktClass: 'com.icure.cardinal.sdk.model.dao.KeyComponent.LongKeyComponent' = 'com.icure.cardinal.sdk.model.dao.KeyComponent.LongKeyComponent';

		constructor(partial: Partial<LongKeyComponent> & Pick<LongKeyComponent, "value">) {
			this.value = partial.value;
		}

		toJSON(): object {
			const res: { [k: string]: any } = {}
			res['value'] = this.value ?? null
			res['$ktClass'] = 'com.icure.cardinal.sdk.model.dao.KeyComponent.LongKeyComponent'
			return res
		}

		static fromJSON(json: any, ignoreUnknownKeys: boolean = false,
				path: Array<string> = ['LongKeyComponent']): LongKeyComponent {
			if (typeof json != 'object') throw new Error(`Expected json object at path ${path.join("")}`)
			const jCpy = { ...json }
			if (extractEntry(jCpy, '\$ktClass', true, path) !== 'com.icure.cardinal.sdk.model.dao.KeyComponent.LongKeyComponent') throw new Error(`Unexpected value for ${path.join("")} class marker, should be "com.icure.cardinal.sdk.model.dao.KeyComponent.LongKeyComponent". The provided json doesn't represent a LongKeyComponent`)
			const res = new LongKeyComponent({
				value: expectNumber(extractEntry(jCpy, 'value', true, path), true, true, [...path, ".value"]),
			})
			if (!ignoreUnknownKeys) {
				const unused = Object.keys(jCpy)
				if (unused.length > 0) throw new Error(`Unexpected key(s) for json object LongKeyComponent at path ${path.join("")}: ${unused}`)}
			return res
		}

	}

	export class DoubleKeyComponent {

		value: number | undefined;

		readonly $ktClass: 'com.icure.cardinal.sdk.model.dao.KeyComponent.DoubleKeyComponent' = 'com.icure.cardinal.sdk.model.dao.KeyComponent.DoubleKeyComponent';

		constructor(partial: Partial<DoubleKeyComponent> & Pick<DoubleKeyComponent, "value">) {
			this.value = partial.value;
		}

		toJSON(): object {
			const res: { [k: string]: any } = {}
			res['value'] = this.value ?? null
			res['$ktClass'] = 'com.icure.cardinal.sdk.model.dao.KeyComponent.DoubleKeyComponent'
			return res
		}

		static fromJSON(json: any, ignoreUnknownKeys: boolean = false,
				path: Array<string> = ['DoubleKeyComponent']): DoubleKeyComponent {
			if (typeof json != 'object') throw new Error(`Expected json object at path ${path.join("")}`)
			const jCpy = { ...json }
			if (extractEntry(jCpy, '\$ktClass', true, path) !== 'com.icure.cardinal.sdk.model.dao.KeyComponent.DoubleKeyComponent') throw new Error(`Unexpected value for ${path.join("")} class marker, should be "com.icure.cardinal.sdk.model.dao.KeyComponent.DoubleKeyComponent". The provided json doesn't represent a DoubleKeyComponent`)
			const res = new DoubleKeyComponent({
				value: expectNumber(extractEntry(jCpy, 'value', true, path), true, false, [...path, ".value"]),
			})
			if (!ignoreUnknownKeys) {
				const unused = Object.keys(jCpy)
				if (unused.length > 0) throw new Error(`Unexpected key(s) for json object DoubleKeyComponent at path ${path.join("")}: ${unused}`)}
			return res
		}

	}

	export class BooleanKeyComponent {

		value: boolean | undefined;

		readonly $ktClass: 'com.icure.cardinal.sdk.model.dao.KeyComponent.BooleanKeyComponent' = 'com.icure.cardinal.sdk.model.dao.KeyComponent.BooleanKeyComponent';

		constructor(partial: Partial<BooleanKeyComponent> & Pick<BooleanKeyComponent, "value">) {
			this.value = partial.value;
		}

		toJSON(): object {
			const res: { [k: string]: any } = {}
			res['value'] = this.value ?? null
			res['$ktClass'] = 'com.icure.cardinal.sdk.model.dao.KeyComponent.BooleanKeyComponent'
			return res
		}

		static fromJSON(json: any, ignoreUnknownKeys: boolean = false,
				path: Array<string> = ['BooleanKeyComponent']): BooleanKeyComponent {
			if (typeof json != 'object') throw new Error(`Expected json object at path ${path.join("")}`)
			const jCpy = { ...json }
			if (extractEntry(jCpy, '\$ktClass', true, path) !== 'com.icure.cardinal.sdk.model.dao.KeyComponent.BooleanKeyComponent') throw new Error(`Unexpected value for ${path.join("")} class marker, should be "com.icure.cardinal.sdk.model.dao.KeyComponent.BooleanKeyComponent". The provided json doesn't represent a BooleanKeyComponent`)
			const res = new BooleanKeyComponent({
				value: expectBoolean(extractEntry(jCpy, 'value', true, path), true, [...path, ".value"]),
			})
			if (!ignoreUnknownKeys) {
				const unused = Object.keys(jCpy)
				if (unused.length > 0) throw new Error(`Unexpected key(s) for json object BooleanKeyComponent at path ${path.join("")}: ${unused}`)}
			return res
		}

	}

	export class StringKeyComponent {

		value: string | undefined;

		readonly $ktClass: 'com.icure.cardinal.sdk.model.dao.KeyComponent.StringKeyComponent' = 'com.icure.cardinal.sdk.model.dao.KeyComponent.StringKeyComponent';

		constructor(partial: Partial<StringKeyComponent> & Pick<StringKeyComponent, "value">) {
			this.value = partial.value;
		}

		toJSON(): object {
			const res: { [k: string]: any } = {}
			res['value'] = this.value ?? null
			res['$ktClass'] = 'com.icure.cardinal.sdk.model.dao.KeyComponent.StringKeyComponent'
			return res
		}

		static fromJSON(json: any, ignoreUnknownKeys: boolean = false,
				path: Array<string> = ['StringKeyComponent']): StringKeyComponent {
			if (typeof json != 'object') throw new Error(`Expected json object at path ${path.join("")}`)
			const jCpy = { ...json }
			if (extractEntry(jCpy, '\$ktClass', true, path) !== 'com.icure.cardinal.sdk.model.dao.KeyComponent.StringKeyComponent') throw new Error(`Unexpected value for ${path.join("")} class marker, should be "com.icure.cardinal.sdk.model.dao.KeyComponent.StringKeyComponent". The provided json doesn't represent a StringKeyComponent`)
			const res = new StringKeyComponent({
				value: expectString(extractEntry(jCpy, 'value', true, path), true, [...path, ".value"]),
			})
			if (!ignoreUnknownKeys) {
				const unused = Object.keys(jCpy)
				if (unused.length > 0) throw new Error(`Unexpected key(s) for json object StringKeyComponent at path ${path.join("")}: ${unused}`)}
			return res
		}

	}

	export function fromJSON(json: any, ignoreUnknownKeys: boolean = false,
			path: Array<string> = ['KeyComponent']): KeyComponent {
		switch ((json as KeyComponent).$ktClass) {
			case 'com.icure.cardinal.sdk.model.dao.KeyComponent.IntKeyComponent': return IntKeyComponent.fromJSON(json, ignoreUnknownKeys)
			case 'com.icure.cardinal.sdk.model.dao.KeyComponent.LongKeyComponent': return LongKeyComponent.fromJSON(json, ignoreUnknownKeys)
			case 'com.icure.cardinal.sdk.model.dao.KeyComponent.DoubleKeyComponent': return DoubleKeyComponent.fromJSON(json, ignoreUnknownKeys)
			case 'com.icure.cardinal.sdk.model.dao.KeyComponent.BooleanKeyComponent': return BooleanKeyComponent.fromJSON(json, ignoreUnknownKeys)
			case 'com.icure.cardinal.sdk.model.dao.KeyComponent.StringKeyComponent': return StringKeyComponent.fromJSON(json, ignoreUnknownKeys)
			default: throw new Error('Unexpected discriminator for KeyComponent: ' + json.$ktClass)
		}
	}

}
