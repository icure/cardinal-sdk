# Sorted, latest-version-aware Service filter by tag and value date: Implementation Plan (Cardinal SDK)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Expose a **sortable** variant of `ServiceFilters.byTagAndValueDate…`. It requires a tag code, sorts by value date (ascending or descending), and can return only the services whose latest version matches. It is backed by the new kraken filter `ServiceByDataOwnerTagDateFilter`.

**Architecture:**
- **New factories.** Three new factories (for a data owner, for a data owner in a group, and for self) build two new internal filter-options classes, `ByTagAndValueDateSortedForDataOwner : BaseSortableFilterOptions<Service>` and `ByTagAndValueDateSortedForSelf : SortableFilterOptions<Service>`.
- **Mapping.** `mapServiceFilterOptions` maps both to the generated `ServiceByDataOwnerTagDateFilter` model.
- **Existing API untouched.** The existing unsorted `byTagAndValueDate…` factories are not changed, which keeps JVM binary compatibility.
- **Ordering.** Sorting is entirely server-side, and `matchServicesBySorted` / `filterServicesBySorted` already keep the backend's id order.

**Tech Stack:** Kotlin Multiplatform, kotlinx.serialization, Kotest (`StringSpec`), `sdk-codegen` for models and wrappers.

**Spec:** this plan. Backend counterpart: `kraken-cloud` branch `plan/service-tag-date-sorted-filter`, `docs/plans/2026-12-10-service-tag-date-sorted-filter.md`. Precedent: SDK commit `862477b1` (#794).

## Global Constraints

- Base branch: `release/v3`.
- **Generated files are never hand-edited.** `model/filter/service/ServiceByDataOwnerTagDateFilter.kt`, `serialization/AbstractFilterSerializers.kt`, and all of `ts-wrapper`, `python-wrapper`, `dart-wrapper` come from `sdk-codegen`, run against the kraken JSON produced by the backend plan's Task 5.
- **Factory names**, following the existing `For…` / `…InGroup` suffix convention:
  `byTagAndValueDateSortedForDataOwner`, `byTagAndValueDateSortedForDataOwnerInGroup`, `byTagAndValueDateSortedForSelf`.
- **Parameters, in this order:** the owner (`dataOwnerId: String` / `dataOwner: EntityReferenceInGroup` / none), then `tagType: String`, `tagCode: String` (**non-null**), then `startOfServiceValueDate: Long? = null`, `endOfServiceValueDate: Long? = null`, `descending: Boolean = false`, `versionFiltering: VersionFiltering? = null`. Every defaulted parameter has `@DefaultValue("…")`.
- **Mapping:** `versionFiltering` goes to `filterVersion` unchanged. `null` means "any version", matching the backend default.
- **Backend requirement:** the new factories only work against a kraken that has `ServiceByDataOwnerTagDateFilter`. Older backends reject the unknown filter type. That is intentional: it fails loudly instead of silently ignoring the sort or the version filtering.
- Tabs, max line 140, trailing commas, ktlint_official.

## Review Focus

1. **`descending = true` with `versionFiltering = Latest`.** Both flags must reach the generated model, not just one of them. Pinned in Task 2.
2. **An in-group data owner reference** (`EntityReferenceInGroup` with a `groupId` different from the bound group). It must be serialised through `asReferenceStringInGroup`, as the other in-group filters do. Pinned in Task 2.
3. **Using the `ForSelf` variant from a basic (non-data-owner) SDK.** It must fail through `ensureNonBaseEnvironment`, like `byTagAndValueDateForSelf`, and not send a request with a null owner. Pinned in Task 2.
4. **Passing a sortable options object to `filterServicesBy` (unsorted)** must keep working, since a sortable options object is also a plain filter options object. This is covered by the type hierarchy, so no test is needed. Listed so a reviewer can check the class declarations.
5. **TS / Python / Dart callers.** The generated wrappers must expose the new factories with a sortable return type, so they can be passed to `filterServicesBySorted` in each language. Pinned in Task 3 by the wrapper builds.

---

### Task 1: Generated model and serializer registration

**Files (generated, not hand-written):**
- Create: `cardinal-sdk/src/commonMain/kotlin/com/icure/cardinal/sdk/model/filter/service/ServiceByDataOwnerTagDateFilter.kt`
- Modify: `cardinal-sdk/src/commonMain/kotlin/com/icure/cardinal/sdk/serialization/AbstractFilterSerializers.kt`

**Interfaces:**
- Produces: `data class ServiceByDataOwnerTagDateFilter(desc: String? = null, dataOwnerId: String, tagType: String, tagCode: String, startValueDate: Long? = null, endValueDate: Long? = null, descending: Boolean = false, filterVersion: VersionFiltering? = null) : AbstractFilter<Service>`, with `@SerialName("ServiceByDataOwnerTagDateFilter")`.

- [ ] **Step 1: Run `sdk-codegen`** against the kraken JSON from the backend branch, limited to models and filter serializers. Expected: the two files above appear in the diff, and nothing else changes besides unrelated regeneration noise, which should be reverted.
- [ ] **Step 2: Compile.** Run `./gradlew :cardinal-sdk:compileKotlinJvm`. Expected: BUILD SUCCESSFUL.
- [ ] **Step 3: Commit:** `chore(codegen): add ServiceByDataOwnerTagDateFilter model`.

### Task 2: Sortable filter options, factories and mapping

**Files:**
- Modify: `cardinal-sdk/src/commonMain/kotlin/com/icure/cardinal/sdk/filters/ServiceFilters.kt`
  - **Factories:** place them right after `byTagAndValueDateForDataOwnerInGroup` (around line 210) and `byTagAndValueDateForSelf` (around line 380).
  - **Internal classes:** place them next to `ByTagAndValueDateForDataOwner` / `ByTagAndValueDateForSelf` (around lines 1326 and 1382).
  - **Mapping branches:** place them next to the existing `ByTagAndValueDate…` branches in `mapServiceFilterOptions` (around lines 1776 and 1834).
- Modify: `cardinal-sdk/src/commonMain/kotlin/com/icure/cardinal/sdk/filters/FilterOptionsCatalog.kt`. Add a `FilterOptionGroup(name = "byTagAndValueDateSorted", factoryMethods = [the three names], targetFilter = "ServiceByDataOwnerTagDateFilter")`.
- Test: `cardinal-sdk/src/commonTest/kotlin/com/icure/cardinal/sdk/filters/ServiceFiltersTest.kt`

**Interfaces:**
- Consumes: `ServiceByDataOwnerTagDateFilter` (Task 1).
- Produces:
  ```kotlin
  @Serializable internal class ByTagAndValueDateSortedForDataOwner(
  	val tagType: String, val tagCode: String,
  	val startOfServiceValueDate: Long?, val endOfServiceValueDate: Long?,
  	val descending: Boolean, val versionFiltering: VersionFiltering?,
  	val dataOwnerId: EntityReferenceInGroup,
  ) : BaseSortableFilterOptions<Service>

  @Serializable internal class ByTagAndValueDateSortedForSelf(
  	val tagType: String, val tagCode: String,
  	val startOfServiceValueDate: Long?, val endOfServiceValueDate: Long?,
  	val descending: Boolean, val versionFiltering: VersionFiltering?,
  ) : SortableFilterOptions<Service>
  ```
  The factories return `BaseSortableFilterOptions<Service>` for the data-owner and in-group variants, and `SortableFilterOptions<Service>` for the `ForSelf` variant.
  - **Mapping, data-owner variant:** `ServiceByDataOwnerTagDateFilter(dataOwnerId = filterOptions.dataOwnerId.asReferenceStringInGroup(requestGroup, boundGroup), tagType, tagCode, startValueDate, endValueDate, descending, filterVersion = versionFiltering)`.
  - **Mapping, self variant:** call `filterOptions.ensureNonBaseEnvironment(selfDataOwner, entityEncryptionService)` first, then use `selfDataOwner.asReferenceStringInGroup(requestGroup, boundGroup)`.
  - **KDoc on the factories** must state four things:
    - results are sorted by the service value date (`openingDate` if there is no value date);
    - with `versionFiltering = Latest`, a service whose latest version doesn't match is dropped;
    - with any version, a service appears once, at its first matching version in the requested order;
    - this needs a backend with `ServiceByDataOwnerTagDateFilter`.

- [ ] **Step 1: Write the failing tests** in `ServiceFiltersTest`, using the existing fixtures (`dataOwnerId`, `tagType`, `startDate`, `endDate`, `inGroupRef`, `mapped(...)`) plus a new `val tagCode = "clinical"`:
  - `"byTagAndValueDateSortedForDataOwner is sortable and maps to ServiceByDataOwnerTagDateFilter"`: `filter.shouldBeInstanceOf<BaseSortableFilterOptions<*>>()`, and `mapped(byTagAndValueDateSortedForDataOwner(dataOwnerId, tagType, tagCode, startDate, endDate, descending = true, versionFiltering = VersionFiltering.Latest)) shouldBe ServiceByDataOwnerTagDateFilter(dataOwnerId = dataOwnerId, tagType = tagType, tagCode = tagCode, startValueDate = startDate, endValueDate = endDate, descending = true, filterVersion = VersionFiltering.Latest)`.
  - `"byTagAndValueDateSortedForDataOwner defaults"`: `mapped(byTagAndValueDateSortedForDataOwner(dataOwnerId, tagType, tagCode)) shouldBe ServiceByDataOwnerTagDateFilter(dataOwnerId = dataOwnerId, tagType = tagType, tagCode = tagCode)`, so `descending = false` and `filterVersion = null`.
  - `"byTagAndValueDateSortedForDataOwnerInGroup passes reference through"`: the internal `dataOwnerId shouldBe inGroupRef`.
  - `"byTagAndValueDateSortedForSelf is sortable and requires a data owner environment"`: `shouldBeInstanceOf<SortableFilterOptions<*>>()`, and `shouldThrow<…>` from `mapped(...)`. Use the same exception type the existing `ForSelf` tests in this file expect when `selfDataOwner = null`.
- [ ] **Step 2: Run and see them fail.** Run `./gradlew :cardinal-sdk:jvmTest --tests "com.icure.cardinal.sdk.filters.ServiceFiltersTest"`. Expected: compilation failure (unresolved `byTagAndValueDateSortedForDataOwner`).
- [ ] **Step 3: Implement** the classes, factories, mapping branches and catalog entry described above.
- [ ] **Step 4: Run and see them pass.** Same command. Expected: all `ServiceFiltersTest` cases pass. Also run `./gradlew :cardinal-sdk:compileKotlinJs` to check the multiplatform build.
- [ ] **Step 5: Commit:** `feat(filters): sortable byTagAndValueDateSorted service filters with version filtering`.

### Task 3: Wrappers

**Files (generated):** `ts-wrapper/src/jsMain/typescript/filters/ServiceFilters.mts`, `ts-wrapper/src/jsMain/kotlin/com/icure/cardinal/sdk/js/filters/InternalServiceFiltersObj.kt`, `python-wrapper/src/python/filters/ServiceFilters.py`, `python-wrapper/src/commonMain/kotlin/com/icure/cardinal/sdk/py/filters/ServiceFilters/Declarations.kt`, `python-wrapper/src/python/kotlin_types.py`, `dart-wrapper/lib/src/commonMain/kotlin/com/icure/cardinal/sdk/dart/filters/ServiceFilters.kt`, `dart-wrapper/cardinal_sdk/lib/filters/service_filters.dart`, `dart-wrapper/cardinal_sdk/lib/plugin/filters/service_platform_filters.dart`, `dart-wrapper/cardinal_sdk/android/.../ServiceFiltersDispatcher.kt`, `dart-wrapper/cardinal_sdk/ios/Classes/filters/ServiceFiltersDispatcher.swift`, plus the model files for `ServiceByDataOwnerTagDateFilter` in each wrapper.

- [ ] **Step 1: Run `sdk-codegen`** for the wrappers. Expected:
  - the three factories appear in every wrapper;
  - TS returns `BaseSortableFilterOptions<Service>` / `SortableFilterOptions<Service>`;
  - `descending` and `versionFiltering` are optional, with the defaults above.
- [ ] **Step 2: Build.** Run `./gradlew :ts-wrapper:build :python-wrapper:build :dart-wrapper:lib:build`. Expected: BUILD SUCCESSFUL.
- [ ] **Step 3: Commit:** `chore(codegen): wrappers for byTagAndValueDateSorted service filters`.

### Task 4: End-to-end check against a backend that has the filter

- [ ] **Step 1: Publish a preview.** Use the `publish-preview` skill against the kraken-cloud branch that implements the backend plan.
- [ ] **Step 2: Check with a scratch script** (not committed), against that preview. Create one patient with services tagged `(CD-ITEM, clinical)` at three value dates, then edit one of them so that its latest version drops the tag. Expected:
  - `matchServicesBySorted(byTagAndValueDateSortedForSelf("CD-ITEM", "clinical"))` returns the ids in ascending date order;
  - `descending = true` returns the reverse;
  - `versionFiltering = Latest` omits the edited service.
  Record the result in the PR description.
- [ ] **Step 3: Open the PR** against `release/v3`, linking the kraken PRs.
