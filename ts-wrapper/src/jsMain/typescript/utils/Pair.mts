/**
 * A generic pair of two values, equivalent of `kotlin.Pair`.
 *
 * @param A type of the first value.
 * @param B type of the second value.
 */
export class Pair<A, B> {
  constructor(
    readonly first: A,
    readonly second: B,
  ) {}

  /**
   * The values of this pair as a tuple `[first, second]`.
   */
  toArray(): [A, B] {
    return [this.first, this.second]
  }

  toString(): string {
    return `(${this.first}, ${this.second})`
  }
}
