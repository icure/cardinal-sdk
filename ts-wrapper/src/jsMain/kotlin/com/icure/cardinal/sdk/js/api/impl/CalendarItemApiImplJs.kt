// auto-generated file
package com.icure.cardinal.sdk.js.api.`impl`

import com.icure.cardinal.sdk.api.CalendarItemApi
import com.icure.cardinal.sdk.crypto.entities.CalendarItemDelegateOptions
import com.icure.cardinal.sdk.crypto.entities.CalendarItemShareOptions
import com.icure.cardinal.sdk.crypto.entities.SecretIdUseOption
import com.icure.cardinal.sdk.filters.CustomFilterOption
import com.icure.cardinal.sdk.filters.FilterOptions
import com.icure.cardinal.sdk.filters.SortableFilterOptions
import com.icure.cardinal.sdk.js.api.CalendarItemApiJs
import com.icure.cardinal.sdk.js.api.CalendarItemFlavouredApiJs
import com.icure.cardinal.sdk.js.api.CalendarItemFlavouredInGroupApiJs
import com.icure.cardinal.sdk.js.api.CalendarItemInGroupApiJs
import com.icure.cardinal.sdk.js.api.DefaultParametersSupport.convertingOptionOrDefaultNonNull
import com.icure.cardinal.sdk.js.api.DefaultParametersSupport.convertingOptionOrDefaultNullable
import com.icure.cardinal.sdk.js.crypto.entities.BulkShareByIdsResultJs
import com.icure.cardinal.sdk.js.crypto.entities.CalendarItemDelegateOptionsJs
import com.icure.cardinal.sdk.js.crypto.entities.CalendarItemShareOptionsJs
import com.icure.cardinal.sdk.js.crypto.entities.EntityAccessInformationJs
import com.icure.cardinal.sdk.js.crypto.entities.SecretIdUseOptionJs
import com.icure.cardinal.sdk.js.crypto.entities.bulkShareByIdsResult_toJs
import com.icure.cardinal.sdk.js.crypto.entities.calendarItemDelegateOptions_fromJs
import com.icure.cardinal.sdk.js.crypto.entities.calendarItemShareOptions_fromJs
import com.icure.cardinal.sdk.js.crypto.entities.entityAccessInformation_toJs
import com.icure.cardinal.sdk.js.crypto.entities.secretIdUseOption_fromJs
import com.icure.cardinal.sdk.js.filters.CustomFilterOptionJs
import com.icure.cardinal.sdk.js.filters.FilterOptionsJs
import com.icure.cardinal.sdk.js.filters.SortableFilterOptionsJs
import com.icure.cardinal.sdk.js.filters.customFilterOption_fromJs
import com.icure.cardinal.sdk.js.filters.filterOptions_fromJs
import com.icure.cardinal.sdk.js.filters.sortableFilterOptions_fromJs
import com.icure.cardinal.sdk.js.model.CalendarItemJs
import com.icure.cardinal.sdk.js.model.CalendarItemOccupancyJs
import com.icure.cardinal.sdk.js.model.CheckedConverters.arrayToList
import com.icure.cardinal.sdk.js.model.CheckedConverters.arrayToSet
import com.icure.cardinal.sdk.js.model.CheckedConverters.listToArray
import com.icure.cardinal.sdk.js.model.CheckedConverters.mapToObject
import com.icure.cardinal.sdk.js.model.CheckedConverters.nullToUndefined
import com.icure.cardinal.sdk.js.model.CheckedConverters.numberToInt
import com.icure.cardinal.sdk.js.model.CheckedConverters.numberToLong
import com.icure.cardinal.sdk.js.model.CheckedConverters.objectToMap
import com.icure.cardinal.sdk.js.model.CheckedConverters.setToArray
import com.icure.cardinal.sdk.js.model.CheckedConverters.undefinedToNull
import com.icure.cardinal.sdk.js.model.DecryptedCalendarItemJs
import com.icure.cardinal.sdk.js.model.EncryptedCalendarItemJs
import com.icure.cardinal.sdk.js.model.EntityReferenceInGroupJs
import com.icure.cardinal.sdk.js.model.GroupScopedJs
import com.icure.cardinal.sdk.js.model.PatientJs
import com.icure.cardinal.sdk.js.model.StoredDocumentIdentifierJs
import com.icure.cardinal.sdk.js.model.UserJs
import com.icure.cardinal.sdk.js.model.calendarItemOccupancy_toJs
import com.icure.cardinal.sdk.js.model.calendarItem_fromJs
import com.icure.cardinal.sdk.js.model.calendarItem_toJs
import com.icure.cardinal.sdk.js.model.entityReferenceInGroup_fromJs
import com.icure.cardinal.sdk.js.model.entityReferenceInGroup_toJs
import com.icure.cardinal.sdk.js.model.groupScoped_fromJs
import com.icure.cardinal.sdk.js.model.groupScoped_toJs
import com.icure.cardinal.sdk.js.model.patient_fromJs
import com.icure.cardinal.sdk.js.model.specializations.hexString_toJs
import com.icure.cardinal.sdk.js.model.storedDocumentIdentifier_fromJs
import com.icure.cardinal.sdk.js.model.storedDocumentIdentifier_toJs
import com.icure.cardinal.sdk.js.model.user_fromJs
import com.icure.cardinal.sdk.js.subscription.EntitySubscriptionConfigurationJs
import com.icure.cardinal.sdk.js.subscription.EntitySubscriptionJs
import com.icure.cardinal.sdk.js.subscription.entitySubscriptionConfiguration_fromJs
import com.icure.cardinal.sdk.js.subscription.entitySubscription_toJs
import com.icure.cardinal.sdk.js.synthetic.mapasobjectarray.EntityReferenceInGroupToAccessLevelMapObject_delegate_accessLevel
import com.icure.cardinal.sdk.js.synthetic.mapasobjectarray.EntityReferenceInGroupToAccessLevelMapObject_delegate_accessLevel_fromJs
import com.icure.cardinal.sdk.js.synthetic.mapasobjectarray.EntityReferenceInGroupToCalendarItemDelegateOptionsMapObject_delegate_delegateOptions
import com.icure.cardinal.sdk.js.synthetic.mapasobjectarray.EntityReferenceInGroupToCalendarItemDelegateOptionsMapObject_delegate_delegateOptions_fromJs
import com.icure.cardinal.sdk.js.synthetic.mapasobjectarray.EntityReferenceInGroupToCalendarItemShareOptionsMapObject_delegate_shareOptions
import com.icure.cardinal.sdk.js.synthetic.mapasobjectarray.EntityReferenceInGroupToCalendarItemShareOptionsMapObject_delegate_shareOptions_fromJs
import com.icure.cardinal.sdk.js.utils.Record
import com.icure.cardinal.sdk.js.utils.pagination.PaginatedListIteratorJs
import com.icure.cardinal.sdk.js.utils.pagination.paginatedListIterator_toJs
import com.icure.cardinal.sdk.model.CalendarItem
import com.icure.cardinal.sdk.model.CalendarItemOccupancy
import com.icure.cardinal.sdk.model.DecryptedCalendarItem
import com.icure.cardinal.sdk.model.EncryptedCalendarItem
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.model.GroupScoped
import com.icure.cardinal.sdk.model.Patient
import com.icure.cardinal.sdk.model.StoredDocumentIdentifier
import com.icure.cardinal.sdk.model.User
import com.icure.cardinal.sdk.model.embed.AccessLevel
import com.icure.cardinal.sdk.model.specializations.HexString
import com.icure.cardinal.sdk.subscription.EntitySubscriptionConfiguration
import com.icure.cardinal.sdk.subscription.SubscriptionEventType
import kotlin.Array
import kotlin.Boolean
import kotlin.Double
import kotlin.Int
import kotlin.Long
import kotlin.OptIn
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.Set
import kotlin.js.Promise
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.promise

@OptIn(DelicateCoroutinesApi::class)
internal class CalendarItemApiImplJs(
	private val calendarItemApi: CalendarItemApi,
) : CalendarItemApiJs {
	override val encrypted: CalendarItemFlavouredApiJs<EncryptedCalendarItemJs> =
			object : CalendarItemFlavouredApiJs<EncryptedCalendarItemJs> {
		override fun shareWith(
			delegateId: String,
			calendarItem: EncryptedCalendarItemJs,
			options: dynamic,
		): Promise<EncryptedCalendarItemJs> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val delegateIdConverted: String = delegateId
				val calendarItemConverted: EncryptedCalendarItem = calendarItem_fromJs(calendarItem)
				val optionsConverted: CalendarItemShareOptions? = convertingOptionOrDefaultNullable(
					_options,
					"options",
					null
				) { options: CalendarItemShareOptionsJs? ->
					options?.let { nonNull1 ->
						calendarItemShareOptions_fromJs(nonNull1)
					}
				}
				val result = calendarItemApi.encrypted.shareWith(
					delegateIdConverted,
					calendarItemConverted,
					optionsConverted,
				)
				calendarItem_toJs(result)
			}
		}

		override fun shareWithMany(calendarItem: EncryptedCalendarItemJs, delegates: Record<String, CalendarItemShareOptionsJs>): Promise<EncryptedCalendarItemJs> = GlobalScope.promise {
			val calendarItemConverted: EncryptedCalendarItem = calendarItem_fromJs(calendarItem)
			val delegatesConverted: Map<String, CalendarItemShareOptions> = objectToMap(
				delegates,
				"delegates",
				{ x1: String ->
					x1
				},
				{ x1: CalendarItemShareOptionsJs ->
					calendarItemShareOptions_fromJs(x1)
				},
			)
			val result = calendarItemApi.encrypted.shareWithMany(
				calendarItemConverted,
				delegatesConverted,
			)
			calendarItem_toJs(result)
		}

		override fun linkToPatient(
			calendarItem: EncryptedCalendarItemJs,
			patient: PatientJs,
			shareLinkWithDelegates: Array<String>,
			secretIdUseOption: SecretIdUseOptionJs,
		): Promise<EncryptedCalendarItemJs> = GlobalScope.promise {
			val calendarItemConverted: EncryptedCalendarItem = calendarItem_fromJs(calendarItem)
			val patientConverted: Patient = patient_fromJs(patient)
			val shareLinkWithDelegatesConverted: Set<String> = arrayToSet(
				shareLinkWithDelegates,
				"shareLinkWithDelegates",
				{ x1: String ->
					x1
				},
			)
			val secretIdUseOptionConverted: SecretIdUseOption = secretIdUseOption_fromJs(secretIdUseOption)
			val result = calendarItemApi.encrypted.linkToPatient(
				calendarItemConverted,
				patientConverted,
				shareLinkWithDelegatesConverted,
				secretIdUseOptionConverted,
			)
			calendarItem_toJs(result)
		}

		override fun filterCalendarItemsBy(filter: FilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<EncryptedCalendarItemJs>> = GlobalScope.promise {
			val filterConverted: FilterOptions<CalendarItem> = filterOptions_fromJs(filter)
			val result = calendarItemApi.encrypted.filterCalendarItemsBy(
				filterConverted,
			)
			paginatedListIterator_toJs(
				result,
				{ x1: EncryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun filterCalendarItemsBySorted(filter: SortableFilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<EncryptedCalendarItemJs>> = GlobalScope.promise {
			val filterConverted: SortableFilterOptions<CalendarItem> = sortableFilterOptions_fromJs(filter)
			val result = calendarItemApi.encrypted.filterCalendarItemsBySorted(
				filterConverted,
			)
			paginatedListIterator_toJs(
				result,
				{ x1: EncryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun createCalendarItem(entity: EncryptedCalendarItemJs): Promise<EncryptedCalendarItemJs> = GlobalScope.promise {
			val entityConverted: EncryptedCalendarItem = calendarItem_fromJs(entity)
			val result = calendarItemApi.encrypted.createCalendarItem(
				entityConverted,
			)
			calendarItem_toJs(result)
		}

		override fun createCalendarItems(entities: Array<EncryptedCalendarItemJs>): Promise<Array<EncryptedCalendarItemJs>> = GlobalScope.promise {
			val entitiesConverted: List<EncryptedCalendarItem> = arrayToList(
				entities,
				"entities",
				{ x1: EncryptedCalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.encrypted.createCalendarItems(
				entitiesConverted,
			)
			listToArray(
				result,
				{ x1: EncryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun bookCalendarItemCheckingAvailability(entity: EncryptedCalendarItemJs): Promise<EncryptedCalendarItemJs> = GlobalScope.promise {
			val entityConverted: EncryptedCalendarItem = calendarItem_fromJs(entity)
			val result = calendarItemApi.encrypted.bookCalendarItemCheckingAvailability(
				entityConverted,
			)
			calendarItem_toJs(result)
		}

		override fun undeleteCalendarItemById(id: String, rev: String): Promise<EncryptedCalendarItemJs> = GlobalScope.promise {
			val idConverted: String = id
			val revConverted: String = rev
			val result = calendarItemApi.encrypted.undeleteCalendarItemById(
				idConverted,
				revConverted,
			)
			calendarItem_toJs(result)
		}

		override fun undeleteCalendarItemsByIds(entityIds: Array<StoredDocumentIdentifierJs>): Promise<Array<EncryptedCalendarItemJs>> = GlobalScope.promise {
			val entityIdsConverted: List<StoredDocumentIdentifier> = arrayToList(
				entityIds,
				"entityIds",
				{ x1: StoredDocumentIdentifierJs ->
					storedDocumentIdentifier_fromJs(x1)
				},
			)
			val result = calendarItemApi.encrypted.undeleteCalendarItemsByIds(
				entityIdsConverted,
			)
			listToArray(
				result,
				{ x1: EncryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun undeleteCalendarItem(calendarItem: CalendarItemJs): Promise<EncryptedCalendarItemJs> = GlobalScope.promise {
			val calendarItemConverted: CalendarItem = calendarItem_fromJs(calendarItem)
			val result = calendarItemApi.encrypted.undeleteCalendarItem(
				calendarItemConverted,
			)
			calendarItem_toJs(result)
		}

		override fun undeleteCalendarItems(calendarItems: Array<CalendarItemJs>): Promise<Array<EncryptedCalendarItemJs>> = GlobalScope.promise {
			val calendarItemsConverted: List<CalendarItem> = arrayToList(
				calendarItems,
				"calendarItems",
				{ x1: CalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.encrypted.undeleteCalendarItems(
				calendarItemsConverted,
			)
			listToArray(
				result,
				{ x1: EncryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun modifyCalendarItem(entity: EncryptedCalendarItemJs): Promise<EncryptedCalendarItemJs> = GlobalScope.promise {
			val entityConverted: EncryptedCalendarItem = calendarItem_fromJs(entity)
			val result = calendarItemApi.encrypted.modifyCalendarItem(
				entityConverted,
			)
			calendarItem_toJs(result)
		}

		override fun modifyCalendarItems(entities: Array<EncryptedCalendarItemJs>): Promise<Array<EncryptedCalendarItemJs>> = GlobalScope.promise {
			val entitiesConverted: List<EncryptedCalendarItem> = arrayToList(
				entities,
				"entities",
				{ x1: EncryptedCalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.encrypted.modifyCalendarItems(
				entitiesConverted,
			)
			listToArray(
				result,
				{ x1: EncryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun getCalendarItem(entityId: String): Promise<EncryptedCalendarItemJs?> = GlobalScope.promise {
			val entityIdConverted: String = entityId
			val result = calendarItemApi.encrypted.getCalendarItem(
				entityIdConverted,
			)
			nullToUndefined(
				result?.let { nonNull1 ->
					calendarItem_toJs(nonNull1)
				}
			)
		}

		override fun getCalendarItems(entityIds: Array<String>): Promise<Array<EncryptedCalendarItemJs>> = GlobalScope.promise {
			val entityIdsConverted: List<String> = arrayToList(
				entityIds,
				"entityIds",
				{ x1: String ->
					x1
				},
			)
			val result = calendarItemApi.encrypted.getCalendarItems(
				entityIdsConverted,
			)
			listToArray(
				result,
				{ x1: EncryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}
	}

	override val tryAndRecover: CalendarItemFlavouredApiJs<CalendarItemJs> =
			object : CalendarItemFlavouredApiJs<CalendarItemJs> {
		override fun shareWith(
			delegateId: String,
			calendarItem: CalendarItemJs,
			options: dynamic,
		): Promise<CalendarItemJs> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val delegateIdConverted: String = delegateId
				val calendarItemConverted: CalendarItem = calendarItem_fromJs(calendarItem)
				val optionsConverted: CalendarItemShareOptions? = convertingOptionOrDefaultNullable(
					_options,
					"options",
					null
				) { options: CalendarItemShareOptionsJs? ->
					options?.let { nonNull1 ->
						calendarItemShareOptions_fromJs(nonNull1)
					}
				}
				val result = calendarItemApi.tryAndRecover.shareWith(
					delegateIdConverted,
					calendarItemConverted,
					optionsConverted,
				)
				calendarItem_toJs(result)
			}
		}

		override fun shareWithMany(calendarItem: CalendarItemJs, delegates: Record<String, CalendarItemShareOptionsJs>): Promise<CalendarItemJs> = GlobalScope.promise {
			val calendarItemConverted: CalendarItem = calendarItem_fromJs(calendarItem)
			val delegatesConverted: Map<String, CalendarItemShareOptions> = objectToMap(
				delegates,
				"delegates",
				{ x1: String ->
					x1
				},
				{ x1: CalendarItemShareOptionsJs ->
					calendarItemShareOptions_fromJs(x1)
				},
			)
			val result = calendarItemApi.tryAndRecover.shareWithMany(
				calendarItemConverted,
				delegatesConverted,
			)
			calendarItem_toJs(result)
		}

		override fun linkToPatient(
			calendarItem: CalendarItemJs,
			patient: PatientJs,
			shareLinkWithDelegates: Array<String>,
			secretIdUseOption: SecretIdUseOptionJs,
		): Promise<CalendarItemJs> = GlobalScope.promise {
			val calendarItemConverted: CalendarItem = calendarItem_fromJs(calendarItem)
			val patientConverted: Patient = patient_fromJs(patient)
			val shareLinkWithDelegatesConverted: Set<String> = arrayToSet(
				shareLinkWithDelegates,
				"shareLinkWithDelegates",
				{ x1: String ->
					x1
				},
			)
			val secretIdUseOptionConverted: SecretIdUseOption = secretIdUseOption_fromJs(secretIdUseOption)
			val result = calendarItemApi.tryAndRecover.linkToPatient(
				calendarItemConverted,
				patientConverted,
				shareLinkWithDelegatesConverted,
				secretIdUseOptionConverted,
			)
			calendarItem_toJs(result)
		}

		override fun filterCalendarItemsBy(filter: FilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<CalendarItemJs>> = GlobalScope.promise {
			val filterConverted: FilterOptions<CalendarItem> = filterOptions_fromJs(filter)
			val result = calendarItemApi.tryAndRecover.filterCalendarItemsBy(
				filterConverted,
			)
			paginatedListIterator_toJs(
				result,
				{ x1: CalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun filterCalendarItemsBySorted(filter: SortableFilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<CalendarItemJs>> = GlobalScope.promise {
			val filterConverted: SortableFilterOptions<CalendarItem> = sortableFilterOptions_fromJs(filter)
			val result = calendarItemApi.tryAndRecover.filterCalendarItemsBySorted(
				filterConverted,
			)
			paginatedListIterator_toJs(
				result,
				{ x1: CalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun createCalendarItem(entity: CalendarItemJs): Promise<CalendarItemJs> = GlobalScope.promise {
			val entityConverted: CalendarItem = calendarItem_fromJs(entity)
			val result = calendarItemApi.tryAndRecover.createCalendarItem(
				entityConverted,
			)
			calendarItem_toJs(result)
		}

		override fun createCalendarItems(entities: Array<CalendarItemJs>): Promise<Array<CalendarItemJs>> = GlobalScope.promise {
			val entitiesConverted: List<CalendarItem> = arrayToList(
				entities,
				"entities",
				{ x1: CalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.tryAndRecover.createCalendarItems(
				entitiesConverted,
			)
			listToArray(
				result,
				{ x1: CalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun bookCalendarItemCheckingAvailability(entity: CalendarItemJs): Promise<CalendarItemJs> = GlobalScope.promise {
			val entityConverted: CalendarItem = calendarItem_fromJs(entity)
			val result = calendarItemApi.tryAndRecover.bookCalendarItemCheckingAvailability(
				entityConverted,
			)
			calendarItem_toJs(result)
		}

		override fun undeleteCalendarItemById(id: String, rev: String): Promise<CalendarItemJs> = GlobalScope.promise {
			val idConverted: String = id
			val revConverted: String = rev
			val result = calendarItemApi.tryAndRecover.undeleteCalendarItemById(
				idConverted,
				revConverted,
			)
			calendarItem_toJs(result)
		}

		override fun undeleteCalendarItemsByIds(entityIds: Array<StoredDocumentIdentifierJs>): Promise<Array<CalendarItemJs>> = GlobalScope.promise {
			val entityIdsConverted: List<StoredDocumentIdentifier> = arrayToList(
				entityIds,
				"entityIds",
				{ x1: StoredDocumentIdentifierJs ->
					storedDocumentIdentifier_fromJs(x1)
				},
			)
			val result = calendarItemApi.tryAndRecover.undeleteCalendarItemsByIds(
				entityIdsConverted,
			)
			listToArray(
				result,
				{ x1: CalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun undeleteCalendarItem(calendarItem: CalendarItemJs): Promise<CalendarItemJs> = GlobalScope.promise {
			val calendarItemConverted: CalendarItem = calendarItem_fromJs(calendarItem)
			val result = calendarItemApi.tryAndRecover.undeleteCalendarItem(
				calendarItemConverted,
			)
			calendarItem_toJs(result)
		}

		override fun undeleteCalendarItems(calendarItems: Array<CalendarItemJs>): Promise<Array<CalendarItemJs>> = GlobalScope.promise {
			val calendarItemsConverted: List<CalendarItem> = arrayToList(
				calendarItems,
				"calendarItems",
				{ x1: CalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.tryAndRecover.undeleteCalendarItems(
				calendarItemsConverted,
			)
			listToArray(
				result,
				{ x1: CalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun modifyCalendarItem(entity: CalendarItemJs): Promise<CalendarItemJs> = GlobalScope.promise {
			val entityConverted: CalendarItem = calendarItem_fromJs(entity)
			val result = calendarItemApi.tryAndRecover.modifyCalendarItem(
				entityConverted,
			)
			calendarItem_toJs(result)
		}

		override fun modifyCalendarItems(entities: Array<CalendarItemJs>): Promise<Array<CalendarItemJs>> = GlobalScope.promise {
			val entitiesConverted: List<CalendarItem> = arrayToList(
				entities,
				"entities",
				{ x1: CalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.tryAndRecover.modifyCalendarItems(
				entitiesConverted,
			)
			listToArray(
				result,
				{ x1: CalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun getCalendarItem(entityId: String): Promise<CalendarItemJs?> = GlobalScope.promise {
			val entityIdConverted: String = entityId
			val result = calendarItemApi.tryAndRecover.getCalendarItem(
				entityIdConverted,
			)
			nullToUndefined(
				result?.let { nonNull1 ->
					calendarItem_toJs(nonNull1)
				}
			)
		}

		override fun getCalendarItems(entityIds: Array<String>): Promise<Array<CalendarItemJs>> = GlobalScope.promise {
			val entityIdsConverted: List<String> = arrayToList(
				entityIds,
				"entityIds",
				{ x1: String ->
					x1
				},
			)
			val result = calendarItemApi.tryAndRecover.getCalendarItems(
				entityIdsConverted,
			)
			listToArray(
				result,
				{ x1: CalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}
	}

	override val inGroup: CalendarItemInGroupApiJs = object : CalendarItemInGroupApiJs {
		override val encrypted: CalendarItemFlavouredInGroupApiJs<EncryptedCalendarItemJs> =
				object : CalendarItemFlavouredInGroupApiJs<EncryptedCalendarItemJs> {
			override fun shareWith(
				`delegate`: EntityReferenceInGroupJs,
				calendarItem: GroupScopedJs<EncryptedCalendarItemJs>,
				options: dynamic,
			): Promise<GroupScopedJs<EncryptedCalendarItemJs>> {
				val _options = options ?: js("{}")
				return GlobalScope.promise {
					val delegateConverted: EntityReferenceInGroup = entityReferenceInGroup_fromJs(delegate)
					val calendarItemConverted: GroupScoped<EncryptedCalendarItem> = groupScoped_fromJs(
						calendarItem,
						{ x1: EncryptedCalendarItemJs ->
							calendarItem_fromJs(x1)
						},
					)
					val optionsConverted: CalendarItemShareOptions? = convertingOptionOrDefaultNullable(
						_options,
						"options",
						null
					) { options: CalendarItemShareOptionsJs? ->
						options?.let { nonNull1 ->
							calendarItemShareOptions_fromJs(nonNull1)
						}
					}
					val result = calendarItemApi.inGroup.encrypted.shareWith(
						delegateConverted,
						calendarItemConverted,
						optionsConverted,
					)
					groupScoped_toJs(
						result,
						{ x1: EncryptedCalendarItem ->
							calendarItem_toJs(x1)
						},
					)
				}
			}

			override fun shareWithMany(calendarItem: GroupScopedJs<EncryptedCalendarItemJs>, delegates: Array<EntityReferenceInGroupToCalendarItemShareOptionsMapObject_delegate_shareOptions>): Promise<GroupScopedJs<EncryptedCalendarItemJs>> = GlobalScope.promise {
				val calendarItemConverted: GroupScoped<EncryptedCalendarItem> = groupScoped_fromJs(
					calendarItem,
					{ x1: EncryptedCalendarItemJs ->
						calendarItem_fromJs(x1)
					},
				)
				val delegatesConverted: Map<EntityReferenceInGroup, CalendarItemShareOptions> = EntityReferenceInGroupToCalendarItemShareOptionsMapObject_delegate_shareOptions_fromJs(delegates)
				val result = calendarItemApi.inGroup.encrypted.shareWithMany(
					calendarItemConverted,
					delegatesConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: EncryptedCalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}

			override fun linkToPatient(
				calendarItem: GroupScopedJs<EncryptedCalendarItemJs>,
				patient: GroupScopedJs<PatientJs>,
				shareLinkWithDelegates: Array<EntityReferenceInGroupJs>,
				secretIdUseOption: SecretIdUseOptionJs,
			): Promise<GroupScopedJs<EncryptedCalendarItemJs>> = GlobalScope.promise {
				val calendarItemConverted: GroupScoped<EncryptedCalendarItem> = groupScoped_fromJs(
					calendarItem,
					{ x1: EncryptedCalendarItemJs ->
						calendarItem_fromJs(x1)
					},
				)
				val patientConverted: GroupScoped<Patient> = groupScoped_fromJs(
					patient,
					{ x1: PatientJs ->
						patient_fromJs(x1)
					},
				)
				val shareLinkWithDelegatesConverted: Set<EntityReferenceInGroup> = arrayToSet(
					shareLinkWithDelegates,
					"shareLinkWithDelegates",
					{ x1: EntityReferenceInGroupJs ->
						entityReferenceInGroup_fromJs(x1)
					},
				)
				val secretIdUseOptionConverted: SecretIdUseOption = secretIdUseOption_fromJs(secretIdUseOption)
				val result = calendarItemApi.inGroup.encrypted.linkToPatient(
					calendarItemConverted,
					patientConverted,
					shareLinkWithDelegatesConverted,
					secretIdUseOptionConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: EncryptedCalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}

			override fun filterCalendarItemsBy(groupId: String, filter: FilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<GroupScopedJs<EncryptedCalendarItemJs>>> = GlobalScope.promise {
				val groupIdConverted: String = groupId
				val filterConverted: FilterOptions<CalendarItem> = filterOptions_fromJs(filter)
				val result = calendarItemApi.inGroup.encrypted.filterCalendarItemsBy(
					groupIdConverted,
					filterConverted,
				)
				paginatedListIterator_toJs(
					result,
					{ x1: GroupScoped<EncryptedCalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: EncryptedCalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}

			override fun filterCalendarItemsBySorted(groupId: String, filter: SortableFilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<GroupScopedJs<EncryptedCalendarItemJs>>> = GlobalScope.promise {
				val groupIdConverted: String = groupId
				val filterConverted: SortableFilterOptions<CalendarItem> = sortableFilterOptions_fromJs(filter)
				val result = calendarItemApi.inGroup.encrypted.filterCalendarItemsBySorted(
					groupIdConverted,
					filterConverted,
				)
				paginatedListIterator_toJs(
					result,
					{ x1: GroupScoped<EncryptedCalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: EncryptedCalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}

			override fun createCalendarItem(entity: GroupScopedJs<EncryptedCalendarItemJs>): Promise<GroupScopedJs<EncryptedCalendarItemJs>> = GlobalScope.promise {
				val entityConverted: GroupScoped<EncryptedCalendarItem> = groupScoped_fromJs(
					entity,
					{ x1: EncryptedCalendarItemJs ->
						calendarItem_fromJs(x1)
					},
				)
				val result = calendarItemApi.inGroup.encrypted.createCalendarItem(
					entityConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: EncryptedCalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}

			override fun createCalendarItems(entities: Array<GroupScopedJs<EncryptedCalendarItemJs>>): Promise<Array<GroupScopedJs<EncryptedCalendarItemJs>>> = GlobalScope.promise {
				val entitiesConverted: List<GroupScoped<EncryptedCalendarItem>> = arrayToList(
					entities,
					"entities",
					{ x1: GroupScopedJs<EncryptedCalendarItemJs> ->
						groupScoped_fromJs(
							x1,
							{ x2: EncryptedCalendarItemJs ->
								calendarItem_fromJs(x2)
							},
						)
					},
				)
				val result = calendarItemApi.inGroup.encrypted.createCalendarItems(
					entitiesConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<EncryptedCalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: EncryptedCalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}

			override fun undeleteCalendarItemById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>): Promise<GroupScopedJs<EncryptedCalendarItemJs>> = GlobalScope.promise {
				val entityIdConverted: GroupScoped<StoredDocumentIdentifier> = groupScoped_fromJs(
					entityId,
					{ x1: StoredDocumentIdentifierJs ->
						storedDocumentIdentifier_fromJs(x1)
					},
				)
				val result = calendarItemApi.inGroup.encrypted.undeleteCalendarItemById(
					entityIdConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: EncryptedCalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}

			override fun undeleteCalendarItemsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>): Promise<Array<GroupScopedJs<EncryptedCalendarItemJs>>> = GlobalScope.promise {
				val entityIdsConverted: List<GroupScoped<StoredDocumentIdentifier>> = arrayToList(
					entityIds,
					"entityIds",
					{ x1: GroupScopedJs<StoredDocumentIdentifierJs> ->
						groupScoped_fromJs(
							x1,
							{ x2: StoredDocumentIdentifierJs ->
								storedDocumentIdentifier_fromJs(x2)
							},
						)
					},
				)
				val result = calendarItemApi.inGroup.encrypted.undeleteCalendarItemsByIds(
					entityIdsConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<EncryptedCalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: EncryptedCalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}

			override fun undeleteCalendarItem(calendarItem: GroupScopedJs<CalendarItemJs>): Promise<GroupScopedJs<EncryptedCalendarItemJs>> = GlobalScope.promise {
				val calendarItemConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
					calendarItem,
					{ x1: CalendarItemJs ->
						calendarItem_fromJs(x1)
					},
				)
				val result = calendarItemApi.inGroup.encrypted.undeleteCalendarItem(
					calendarItemConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: EncryptedCalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}

			override fun undeleteCalendarItems(calendarItems: Array<GroupScopedJs<EncryptedCalendarItemJs>>): Promise<Array<GroupScopedJs<EncryptedCalendarItemJs>>> = GlobalScope.promise {
				val calendarItemsConverted: List<GroupScoped<EncryptedCalendarItem>> = arrayToList(
					calendarItems,
					"calendarItems",
					{ x1: GroupScopedJs<EncryptedCalendarItemJs> ->
						groupScoped_fromJs(
							x1,
							{ x2: EncryptedCalendarItemJs ->
								calendarItem_fromJs(x2)
							},
						)
					},
				)
				val result = calendarItemApi.inGroup.encrypted.undeleteCalendarItems(
					calendarItemsConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<EncryptedCalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: EncryptedCalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}

			override fun modifyCalendarItem(entity: GroupScopedJs<EncryptedCalendarItemJs>): Promise<GroupScopedJs<EncryptedCalendarItemJs>> = GlobalScope.promise {
				val entityConverted: GroupScoped<EncryptedCalendarItem> = groupScoped_fromJs(
					entity,
					{ x1: EncryptedCalendarItemJs ->
						calendarItem_fromJs(x1)
					},
				)
				val result = calendarItemApi.inGroup.encrypted.modifyCalendarItem(
					entityConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: EncryptedCalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}

			override fun modifyCalendarItems(entities: Array<GroupScopedJs<EncryptedCalendarItemJs>>): Promise<Array<GroupScopedJs<EncryptedCalendarItemJs>>> = GlobalScope.promise {
				val entitiesConverted: List<GroupScoped<EncryptedCalendarItem>> = arrayToList(
					entities,
					"entities",
					{ x1: GroupScopedJs<EncryptedCalendarItemJs> ->
						groupScoped_fromJs(
							x1,
							{ x2: EncryptedCalendarItemJs ->
								calendarItem_fromJs(x2)
							},
						)
					},
				)
				val result = calendarItemApi.inGroup.encrypted.modifyCalendarItems(
					entitiesConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<EncryptedCalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: EncryptedCalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}

			override fun getCalendarItem(groupId: String, entityId: String): Promise<GroupScopedJs<EncryptedCalendarItemJs>?> = GlobalScope.promise {
				val groupIdConverted: String = groupId
				val entityIdConverted: String = entityId
				val result = calendarItemApi.inGroup.encrypted.getCalendarItem(
					groupIdConverted,
					entityIdConverted,
				)
				nullToUndefined(
					result?.let { nonNull1 ->
						groupScoped_toJs(
							nonNull1,
							{ x1: EncryptedCalendarItem ->
								calendarItem_toJs(x1)
							},
						)
					}
				)
			}

			override fun getCalendarItems(groupId: String, entityIds: Array<String>): Promise<Array<GroupScopedJs<EncryptedCalendarItemJs>>> = GlobalScope.promise {
				val groupIdConverted: String = groupId
				val entityIdsConverted: List<String> = arrayToList(
					entityIds,
					"entityIds",
					{ x1: String ->
						x1
					},
				)
				val result = calendarItemApi.inGroup.encrypted.getCalendarItems(
					groupIdConverted,
					entityIdsConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<EncryptedCalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: EncryptedCalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}
		}

		override val tryAndRecover: CalendarItemFlavouredInGroupApiJs<CalendarItemJs> =
				object : CalendarItemFlavouredInGroupApiJs<CalendarItemJs> {
			override fun shareWith(
				`delegate`: EntityReferenceInGroupJs,
				calendarItem: GroupScopedJs<CalendarItemJs>,
				options: dynamic,
			): Promise<GroupScopedJs<CalendarItemJs>> {
				val _options = options ?: js("{}")
				return GlobalScope.promise {
					val delegateConverted: EntityReferenceInGroup = entityReferenceInGroup_fromJs(delegate)
					val calendarItemConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
						calendarItem,
						{ x1: CalendarItemJs ->
							calendarItem_fromJs(x1)
						},
					)
					val optionsConverted: CalendarItemShareOptions? = convertingOptionOrDefaultNullable(
						_options,
						"options",
						null
					) { options: CalendarItemShareOptionsJs? ->
						options?.let { nonNull1 ->
							calendarItemShareOptions_fromJs(nonNull1)
						}
					}
					val result = calendarItemApi.inGroup.tryAndRecover.shareWith(
						delegateConverted,
						calendarItemConverted,
						optionsConverted,
					)
					groupScoped_toJs(
						result,
						{ x1: CalendarItem ->
							calendarItem_toJs(x1)
						},
					)
				}
			}

			override fun shareWithMany(calendarItem: GroupScopedJs<CalendarItemJs>, delegates: Array<EntityReferenceInGroupToCalendarItemShareOptionsMapObject_delegate_shareOptions>): Promise<GroupScopedJs<CalendarItemJs>> = GlobalScope.promise {
				val calendarItemConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
					calendarItem,
					{ x1: CalendarItemJs ->
						calendarItem_fromJs(x1)
					},
				)
				val delegatesConverted: Map<EntityReferenceInGroup, CalendarItemShareOptions> = EntityReferenceInGroupToCalendarItemShareOptionsMapObject_delegate_shareOptions_fromJs(delegates)
				val result = calendarItemApi.inGroup.tryAndRecover.shareWithMany(
					calendarItemConverted,
					delegatesConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: CalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}

			override fun linkToPatient(
				calendarItem: GroupScopedJs<CalendarItemJs>,
				patient: GroupScopedJs<PatientJs>,
				shareLinkWithDelegates: Array<EntityReferenceInGroupJs>,
				secretIdUseOption: SecretIdUseOptionJs,
			): Promise<GroupScopedJs<CalendarItemJs>> = GlobalScope.promise {
				val calendarItemConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
					calendarItem,
					{ x1: CalendarItemJs ->
						calendarItem_fromJs(x1)
					},
				)
				val patientConverted: GroupScoped<Patient> = groupScoped_fromJs(
					patient,
					{ x1: PatientJs ->
						patient_fromJs(x1)
					},
				)
				val shareLinkWithDelegatesConverted: Set<EntityReferenceInGroup> = arrayToSet(
					shareLinkWithDelegates,
					"shareLinkWithDelegates",
					{ x1: EntityReferenceInGroupJs ->
						entityReferenceInGroup_fromJs(x1)
					},
				)
				val secretIdUseOptionConverted: SecretIdUseOption = secretIdUseOption_fromJs(secretIdUseOption)
				val result = calendarItemApi.inGroup.tryAndRecover.linkToPatient(
					calendarItemConverted,
					patientConverted,
					shareLinkWithDelegatesConverted,
					secretIdUseOptionConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: CalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}

			override fun filterCalendarItemsBy(groupId: String, filter: FilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<GroupScopedJs<CalendarItemJs>>> = GlobalScope.promise {
				val groupIdConverted: String = groupId
				val filterConverted: FilterOptions<CalendarItem> = filterOptions_fromJs(filter)
				val result = calendarItemApi.inGroup.tryAndRecover.filterCalendarItemsBy(
					groupIdConverted,
					filterConverted,
				)
				paginatedListIterator_toJs(
					result,
					{ x1: GroupScoped<CalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: CalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}

			override fun filterCalendarItemsBySorted(groupId: String, filter: SortableFilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<GroupScopedJs<CalendarItemJs>>> = GlobalScope.promise {
				val groupIdConverted: String = groupId
				val filterConverted: SortableFilterOptions<CalendarItem> = sortableFilterOptions_fromJs(filter)
				val result = calendarItemApi.inGroup.tryAndRecover.filterCalendarItemsBySorted(
					groupIdConverted,
					filterConverted,
				)
				paginatedListIterator_toJs(
					result,
					{ x1: GroupScoped<CalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: CalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}

			override fun createCalendarItem(entity: GroupScopedJs<CalendarItemJs>): Promise<GroupScopedJs<CalendarItemJs>> = GlobalScope.promise {
				val entityConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
					entity,
					{ x1: CalendarItemJs ->
						calendarItem_fromJs(x1)
					},
				)
				val result = calendarItemApi.inGroup.tryAndRecover.createCalendarItem(
					entityConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: CalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}

			override fun createCalendarItems(entities: Array<GroupScopedJs<CalendarItemJs>>): Promise<Array<GroupScopedJs<CalendarItemJs>>> = GlobalScope.promise {
				val entitiesConverted: List<GroupScoped<CalendarItem>> = arrayToList(
					entities,
					"entities",
					{ x1: GroupScopedJs<CalendarItemJs> ->
						groupScoped_fromJs(
							x1,
							{ x2: CalendarItemJs ->
								calendarItem_fromJs(x2)
							},
						)
					},
				)
				val result = calendarItemApi.inGroup.tryAndRecover.createCalendarItems(
					entitiesConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<CalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: CalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}

			override fun undeleteCalendarItemById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>): Promise<GroupScopedJs<CalendarItemJs>> = GlobalScope.promise {
				val entityIdConverted: GroupScoped<StoredDocumentIdentifier> = groupScoped_fromJs(
					entityId,
					{ x1: StoredDocumentIdentifierJs ->
						storedDocumentIdentifier_fromJs(x1)
					},
				)
				val result = calendarItemApi.inGroup.tryAndRecover.undeleteCalendarItemById(
					entityIdConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: CalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}

			override fun undeleteCalendarItemsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>): Promise<Array<GroupScopedJs<CalendarItemJs>>> = GlobalScope.promise {
				val entityIdsConverted: List<GroupScoped<StoredDocumentIdentifier>> = arrayToList(
					entityIds,
					"entityIds",
					{ x1: GroupScopedJs<StoredDocumentIdentifierJs> ->
						groupScoped_fromJs(
							x1,
							{ x2: StoredDocumentIdentifierJs ->
								storedDocumentIdentifier_fromJs(x2)
							},
						)
					},
				)
				val result = calendarItemApi.inGroup.tryAndRecover.undeleteCalendarItemsByIds(
					entityIdsConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<CalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: CalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}

			override fun undeleteCalendarItem(calendarItem: GroupScopedJs<CalendarItemJs>): Promise<GroupScopedJs<CalendarItemJs>> = GlobalScope.promise {
				val calendarItemConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
					calendarItem,
					{ x1: CalendarItemJs ->
						calendarItem_fromJs(x1)
					},
				)
				val result = calendarItemApi.inGroup.tryAndRecover.undeleteCalendarItem(
					calendarItemConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: CalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}

			override fun undeleteCalendarItems(calendarItems: Array<GroupScopedJs<CalendarItemJs>>): Promise<Array<GroupScopedJs<CalendarItemJs>>> = GlobalScope.promise {
				val calendarItemsConverted: List<GroupScoped<CalendarItem>> = arrayToList(
					calendarItems,
					"calendarItems",
					{ x1: GroupScopedJs<CalendarItemJs> ->
						groupScoped_fromJs(
							x1,
							{ x2: CalendarItemJs ->
								calendarItem_fromJs(x2)
							},
						)
					},
				)
				val result = calendarItemApi.inGroup.tryAndRecover.undeleteCalendarItems(
					calendarItemsConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<CalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: CalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}

			override fun modifyCalendarItem(entity: GroupScopedJs<CalendarItemJs>): Promise<GroupScopedJs<CalendarItemJs>> = GlobalScope.promise {
				val entityConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
					entity,
					{ x1: CalendarItemJs ->
						calendarItem_fromJs(x1)
					},
				)
				val result = calendarItemApi.inGroup.tryAndRecover.modifyCalendarItem(
					entityConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: CalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}

			override fun modifyCalendarItems(entities: Array<GroupScopedJs<CalendarItemJs>>): Promise<Array<GroupScopedJs<CalendarItemJs>>> = GlobalScope.promise {
				val entitiesConverted: List<GroupScoped<CalendarItem>> = arrayToList(
					entities,
					"entities",
					{ x1: GroupScopedJs<CalendarItemJs> ->
						groupScoped_fromJs(
							x1,
							{ x2: CalendarItemJs ->
								calendarItem_fromJs(x2)
							},
						)
					},
				)
				val result = calendarItemApi.inGroup.tryAndRecover.modifyCalendarItems(
					entitiesConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<CalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: CalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}

			override fun getCalendarItem(groupId: String, entityId: String): Promise<GroupScopedJs<CalendarItemJs>?> = GlobalScope.promise {
				val groupIdConverted: String = groupId
				val entityIdConverted: String = entityId
				val result = calendarItemApi.inGroup.tryAndRecover.getCalendarItem(
					groupIdConverted,
					entityIdConverted,
				)
				nullToUndefined(
					result?.let { nonNull1 ->
						groupScoped_toJs(
							nonNull1,
							{ x1: CalendarItem ->
								calendarItem_toJs(x1)
							},
						)
					}
				)
			}

			override fun getCalendarItems(groupId: String, entityIds: Array<String>): Promise<Array<GroupScopedJs<CalendarItemJs>>> = GlobalScope.promise {
				val groupIdConverted: String = groupId
				val entityIdsConverted: List<String> = arrayToList(
					entityIds,
					"entityIds",
					{ x1: String ->
						x1
					},
				)
				val result = calendarItemApi.inGroup.tryAndRecover.getCalendarItems(
					groupIdConverted,
					entityIdsConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<CalendarItem> ->
						groupScoped_toJs(
							x1,
							{ x2: CalendarItem ->
								calendarItem_toJs(x2)
							},
						)
					},
				)
			}
		}

		override fun withEncryptionMetadata(
			entityGroupId: String,
			base: DecryptedCalendarItemJs?,
			patient: GroupScopedJs<PatientJs>?,
			options: dynamic,
		): Promise<GroupScopedJs<DecryptedCalendarItemJs>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val entityGroupIdConverted: String = entityGroupId
				val baseConverted: DecryptedCalendarItem? = base?.let { nonNull1 ->
					calendarItem_fromJs(nonNull1)
				}
				val patientConverted: GroupScoped<Patient>? = patient?.let { nonNull1 ->
					groupScoped_fromJs(
						nonNull1,
						{ x1: PatientJs ->
							patient_fromJs(x1)
						},
					)
				}
				val userConverted: User? = convertingOptionOrDefaultNullable(
					_options,
					"user",
					null
				) { user: UserJs? ->
					user?.let { nonNull1 ->
						user_fromJs(nonNull1)
					}
				}
				val delegatesConverted: Map<EntityReferenceInGroup, AccessLevel> = convertingOptionOrDefaultNonNull(
					_options,
					"delegates",
					emptyMap()
				) { delegates: Array<EntityReferenceInGroupToAccessLevelMapObject_delegate_accessLevel> ->
					EntityReferenceInGroupToAccessLevelMapObject_delegate_accessLevel_fromJs(delegates)
				}
				val secretIdConverted: SecretIdUseOption = convertingOptionOrDefaultNonNull(
					_options,
					"secretId",
					com.icure.cardinal.sdk.crypto.entities.SecretIdUseOption.UseAnySharedWithHierarchy
				) { secretId: SecretIdUseOptionJs ->
					secretIdUseOption_fromJs(secretId)
				}
				val alternateRootDelegateReferenceConverted: EntityReferenceInGroup? = convertingOptionOrDefaultNullable(
					_options,
					"alternateRootDelegateReference",
					null
				) { alternateRootDelegateReference: EntityReferenceInGroupJs? ->
					alternateRootDelegateReference?.let { nonNull1 ->
						entityReferenceInGroup_fromJs(nonNull1)
					}
				}
				val result = calendarItemApi.inGroup.withEncryptionMetadata(
					entityGroupIdConverted,
					baseConverted,
					patientConverted,
					userConverted,
					delegatesConverted,
					secretIdConverted,
					alternateRootDelegateReferenceConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: DecryptedCalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}
		}

		override fun withEncryptionMetadataAndDelegates(
			entityGroupId: String,
			base: DecryptedCalendarItemJs?,
			patient: GroupScopedJs<PatientJs>?,
			delegates: Array<EntityReferenceInGroupToCalendarItemDelegateOptionsMapObject_delegate_delegateOptions>,
			user: UserJs?,
			options: dynamic,
		): Promise<GroupScopedJs<DecryptedCalendarItemJs>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val entityGroupIdConverted: String = entityGroupId
				val baseConverted: DecryptedCalendarItem? = base?.let { nonNull1 ->
					calendarItem_fromJs(nonNull1)
				}
				val patientConverted: GroupScoped<Patient>? = patient?.let { nonNull1 ->
					groupScoped_fromJs(
						nonNull1,
						{ x1: PatientJs ->
							patient_fromJs(x1)
						},
					)
				}
				val delegatesConverted: Map<EntityReferenceInGroup, CalendarItemDelegateOptions> = EntityReferenceInGroupToCalendarItemDelegateOptionsMapObject_delegate_delegateOptions_fromJs(delegates)
				val userConverted: User? = user?.let { nonNull1 ->
					user_fromJs(nonNull1)
				}
				val secretIdConverted: SecretIdUseOption = convertingOptionOrDefaultNonNull(
					_options,
					"secretId",
					com.icure.cardinal.sdk.crypto.entities.SecretIdUseOption.UseAnySharedWithHierarchy
				) { secretId: SecretIdUseOptionJs ->
					secretIdUseOption_fromJs(secretId)
				}
				val alternateRootDelegateReferenceConverted: EntityReferenceInGroup? = convertingOptionOrDefaultNullable(
					_options,
					"alternateRootDelegateReference",
					null
				) { alternateRootDelegateReference: EntityReferenceInGroupJs? ->
					alternateRootDelegateReference?.let { nonNull1 ->
						entityReferenceInGroup_fromJs(nonNull1)
					}
				}
				val result = calendarItemApi.inGroup.withEncryptionMetadataAndDelegates(
					entityGroupIdConverted,
					baseConverted,
					patientConverted,
					delegatesConverted,
					userConverted,
					secretIdConverted,
					alternateRootDelegateReferenceConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: DecryptedCalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}
		}

		override fun getEncryptionKeysOf(calendarItem: GroupScopedJs<CalendarItemJs>): Promise<Array<String>> = GlobalScope.promise {
			val calendarItemConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
				calendarItem,
				{ x1: CalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.inGroup.getEncryptionKeysOf(
				calendarItemConverted,
			)
			setToArray(
				result,
				{ x1: HexString ->
					hexString_toJs(x1)
				},
			)
		}

		override fun getSecretIdsOf(calendarItem: GroupScopedJs<CalendarItemJs>): Promise<Record<String, Array<EntityReferenceInGroupJs>>> = GlobalScope.promise {
			val calendarItemConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
				calendarItem,
				{ x1: CalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.inGroup.getSecretIdsOf(
				calendarItemConverted,
			)
			mapToObject(
				result,
				{ x1: String ->
					x1
				},
				{ x1: Set<EntityReferenceInGroup> ->
					setToArray(
						x1,
						{ x2: EntityReferenceInGroup ->
							entityReferenceInGroup_toJs(x2)
						},
					)
				},
			)
		}

		override fun hasWriteAccess(calendarItem: GroupScopedJs<CalendarItemJs>): Promise<Boolean> = GlobalScope.promise {
			val calendarItemConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
				calendarItem,
				{ x1: CalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.inGroup.hasWriteAccess(
				calendarItemConverted,
			)
			result
		}

		override fun decryptPatientIdOf(calendarItem: GroupScopedJs<CalendarItemJs>): Promise<Array<EntityReferenceInGroupJs>> = GlobalScope.promise {
			val calendarItemConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
				calendarItem,
				{ x1: CalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.inGroup.decryptPatientIdOf(
				calendarItemConverted,
			)
			setToArray(
				result,
				{ x1: EntityReferenceInGroup ->
					entityReferenceInGroup_toJs(x1)
				},
			)
		}

		override fun createDelegationDeAnonymizationMetadata(entity: GroupScopedJs<CalendarItemJs>, delegates: Array<EntityReferenceInGroupJs>): Promise<Unit> = GlobalScope.promise {
			val entityConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
				entity,
				{ x1: CalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val delegatesConverted: Set<EntityReferenceInGroup> = arrayToSet(
				delegates,
				"delegates",
				{ x1: EntityReferenceInGroupJs ->
					entityReferenceInGroup_fromJs(x1)
				},
			)
			calendarItemApi.inGroup.createDelegationDeAnonymizationMetadata(
				entityConverted,
				delegatesConverted,
			)

		}

		override fun decrypt(calendarItems: Array<GroupScopedJs<EncryptedCalendarItemJs>>): Promise<Array<GroupScopedJs<DecryptedCalendarItemJs>>> = GlobalScope.promise {
			val calendarItemsConverted: List<GroupScoped<EncryptedCalendarItem>> = arrayToList(
				calendarItems,
				"calendarItems",
				{ x1: GroupScopedJs<EncryptedCalendarItemJs> ->
					groupScoped_fromJs(
						x1,
						{ x2: EncryptedCalendarItemJs ->
							calendarItem_fromJs(x2)
						},
					)
				},
			)
			val result = calendarItemApi.inGroup.decrypt(
				calendarItemsConverted,
			)
			listToArray(
				result,
				{ x1: GroupScoped<DecryptedCalendarItem> ->
					groupScoped_toJs(
						x1,
						{ x2: DecryptedCalendarItem ->
							calendarItem_toJs(x2)
						},
					)
				},
			)
		}

		override fun tryDecrypt(calendarItems: Array<GroupScopedJs<EncryptedCalendarItemJs>>): Promise<Array<GroupScopedJs<CalendarItemJs>>> = GlobalScope.promise {
			val calendarItemsConverted: List<GroupScoped<EncryptedCalendarItem>> = arrayToList(
				calendarItems,
				"calendarItems",
				{ x1: GroupScopedJs<EncryptedCalendarItemJs> ->
					groupScoped_fromJs(
						x1,
						{ x2: EncryptedCalendarItemJs ->
							calendarItem_fromJs(x2)
						},
					)
				},
			)
			val result = calendarItemApi.inGroup.tryDecrypt(
				calendarItemsConverted,
			)
			listToArray(
				result,
				{ x1: GroupScoped<CalendarItem> ->
					groupScoped_toJs(
						x1,
						{ x2: CalendarItem ->
							calendarItem_toJs(x2)
						},
					)
				},
			)
		}

		override fun encryptOrValidate(calendarItems: Array<GroupScopedJs<CalendarItemJs>>): Promise<Array<GroupScopedJs<EncryptedCalendarItemJs>>> = GlobalScope.promise {
			val calendarItemsConverted: List<GroupScoped<CalendarItem>> = arrayToList(
				calendarItems,
				"calendarItems",
				{ x1: GroupScopedJs<CalendarItemJs> ->
					groupScoped_fromJs(
						x1,
						{ x2: CalendarItemJs ->
							calendarItem_fromJs(x2)
						},
					)
				},
			)
			val result = calendarItemApi.inGroup.encryptOrValidate(
				calendarItemsConverted,
			)
			listToArray(
				result,
				{ x1: GroupScoped<EncryptedCalendarItem> ->
					groupScoped_toJs(
						x1,
						{ x2: EncryptedCalendarItem ->
							calendarItem_toJs(x2)
						},
					)
				},
			)
		}

		override fun matchCalendarItemsBy(groupId: String, filter: FilterOptionsJs<CalendarItemJs>): Promise<Array<String>> = GlobalScope.promise {
			val groupIdConverted: String = groupId
			val filterConverted: FilterOptions<CalendarItem> = filterOptions_fromJs(filter)
			val result = calendarItemApi.inGroup.matchCalendarItemsBy(
				groupIdConverted,
				filterConverted,
			)
			listToArray(
				result,
				{ x1: String ->
					x1
				},
			)
		}

		override fun matchCalendarItemsBySorted(groupId: String, filter: SortableFilterOptionsJs<CalendarItemJs>): Promise<Array<String>> = GlobalScope.promise {
			val groupIdConverted: String = groupId
			val filterConverted: SortableFilterOptions<CalendarItem> = sortableFilterOptions_fromJs(filter)
			val result = calendarItemApi.inGroup.matchCalendarItemsBySorted(
				groupIdConverted,
				filterConverted,
			)
			listToArray(
				result,
				{ x1: String ->
					x1
				},
			)
		}

		override fun getCalendarItemsOccupancyByPeriodForSelf(
			groupId: String,
			startDate: Double,
			endDate: Double,
			extensionInDays: Double?,
		): Promise<Array<CalendarItemOccupancyJs>> = GlobalScope.promise {
			val groupIdConverted: String = groupId
			val startDateConverted: Long = numberToLong(startDate, "startDate")
			val endDateConverted: Long = numberToLong(endDate, "endDate")
			val extensionInDaysConverted: Int? = numberToInt(extensionInDays, "extensionInDays")
			val result = calendarItemApi.inGroup.getCalendarItemsOccupancyByPeriodForSelf(
				groupIdConverted,
				startDateConverted,
				endDateConverted,
				extensionInDaysConverted,
			)
			listToArray(
				result,
				{ x1: CalendarItemOccupancy ->
					calendarItemOccupancy_toJs(x1)
				},
			)
		}

		override fun getCalendarItemsOccupancyByPeriodForHealthcareParty(
			groupId: String,
			startDate: Double,
			endDate: Double,
			hcPartyId: String,
			extensionInDays: Double?,
		): Promise<Array<CalendarItemOccupancyJs>> = GlobalScope.promise {
			val groupIdConverted: String = groupId
			val startDateConverted: Long = numberToLong(startDate, "startDate")
			val endDateConverted: Long = numberToLong(endDate, "endDate")
			val hcPartyIdConverted: String = hcPartyId
			val extensionInDaysConverted: Int? = numberToInt(extensionInDays, "extensionInDays")
			val result = calendarItemApi.inGroup.getCalendarItemsOccupancyByPeriodForHealthcareParty(
				groupIdConverted,
				startDateConverted,
				endDateConverted,
				hcPartyIdConverted,
				extensionInDaysConverted,
			)
			listToArray(
				result,
				{ x1: CalendarItemOccupancy ->
					calendarItemOccupancy_toJs(x1)
				},
			)
		}

		override fun getCalendarItemsOccupancyByPeriodAndAgendaId(
			groupId: String,
			startDate: Double,
			endDate: Double,
			agendaId: String,
			extensionInDays: Double?,
		): Promise<Array<CalendarItemOccupancyJs>> = GlobalScope.promise {
			val groupIdConverted: String = groupId
			val startDateConverted: Long = numberToLong(startDate, "startDate")
			val endDateConverted: Long = numberToLong(endDate, "endDate")
			val agendaIdConverted: String = agendaId
			val extensionInDaysConverted: Int? = numberToInt(extensionInDays, "extensionInDays")
			val result = calendarItemApi.inGroup.getCalendarItemsOccupancyByPeriodAndAgendaId(
				groupIdConverted,
				startDateConverted,
				endDateConverted,
				agendaIdConverted,
				extensionInDaysConverted,
			)
			listToArray(
				result,
				{ x1: CalendarItemOccupancy ->
					calendarItemOccupancy_toJs(x1)
				},
			)
		}

		override fun matchCalendarItemsByCustomFilter(groupId: String, filter: CustomFilterOptionJs): Promise<PaginatedListIteratorJs<String>> = GlobalScope.promise {
			val groupIdConverted: String = groupId
			val filterConverted: CustomFilterOption = customFilterOption_fromJs(filter)
			val result = calendarItemApi.inGroup.matchCalendarItemsByCustomFilter(
				groupIdConverted,
				filterConverted,
			)
			paginatedListIterator_toJs(
				result,
				{ x1: String ->
					x1
				},
			)
		}

		override fun deleteCalendarItemById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>): Promise<GroupScopedJs<StoredDocumentIdentifierJs>> = GlobalScope.promise {
			val entityIdConverted: GroupScoped<StoredDocumentIdentifier> = groupScoped_fromJs(
				entityId,
				{ x1: StoredDocumentIdentifierJs ->
					storedDocumentIdentifier_fromJs(x1)
				},
			)
			val result = calendarItemApi.inGroup.deleteCalendarItemById(
				entityIdConverted,
			)
			groupScoped_toJs(
				result,
				{ x1: StoredDocumentIdentifier ->
					storedDocumentIdentifier_toJs(x1)
				},
			)
		}

		override fun deleteCalendarItemsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>): Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>> = GlobalScope.promise {
			val entityIdsConverted: List<GroupScoped<StoredDocumentIdentifier>> = arrayToList(
				entityIds,
				"entityIds",
				{ x1: GroupScopedJs<StoredDocumentIdentifierJs> ->
					groupScoped_fromJs(
						x1,
						{ x2: StoredDocumentIdentifierJs ->
							storedDocumentIdentifier_fromJs(x2)
						},
					)
				},
			)
			val result = calendarItemApi.inGroup.deleteCalendarItemsByIds(
				entityIdsConverted,
			)
			listToArray(
				result,
				{ x1: GroupScoped<StoredDocumentIdentifier> ->
					groupScoped_toJs(
						x1,
						{ x2: StoredDocumentIdentifier ->
							storedDocumentIdentifier_toJs(x2)
						},
					)
				},
			)
		}

		override fun purgeCalendarItemById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>): Promise<Unit> = GlobalScope.promise {
			val entityIdConverted: GroupScoped<StoredDocumentIdentifier> = groupScoped_fromJs(
				entityId,
				{ x1: StoredDocumentIdentifierJs ->
					storedDocumentIdentifier_fromJs(x1)
				},
			)
			calendarItemApi.inGroup.purgeCalendarItemById(
				entityIdConverted,
			)

		}

		override fun purgeCalendarItemsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>): Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>> = GlobalScope.promise {
			val entityIdsConverted: List<GroupScoped<StoredDocumentIdentifier>> = arrayToList(
				entityIds,
				"entityIds",
				{ x1: GroupScopedJs<StoredDocumentIdentifierJs> ->
					groupScoped_fromJs(
						x1,
						{ x2: StoredDocumentIdentifierJs ->
							storedDocumentIdentifier_fromJs(x2)
						},
					)
				},
			)
			val result = calendarItemApi.inGroup.purgeCalendarItemsByIds(
				entityIdsConverted,
			)
			listToArray(
				result,
				{ x1: GroupScoped<StoredDocumentIdentifier> ->
					groupScoped_toJs(
						x1,
						{ x2: StoredDocumentIdentifier ->
							storedDocumentIdentifier_toJs(x2)
						},
					)
				},
			)
		}

		override fun deleteCalendarItem(calendarItem: GroupScopedJs<CalendarItemJs>): Promise<GroupScopedJs<StoredDocumentIdentifierJs>> = GlobalScope.promise {
			val calendarItemConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
				calendarItem,
				{ x1: CalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.inGroup.deleteCalendarItem(
				calendarItemConverted,
			)
			groupScoped_toJs(
				result,
				{ x1: StoredDocumentIdentifier ->
					storedDocumentIdentifier_toJs(x1)
				},
			)
		}

		override fun deleteCalendarItems(calendarItems: Array<GroupScopedJs<CalendarItemJs>>): Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>> = GlobalScope.promise {
			val calendarItemsConverted: List<GroupScoped<CalendarItem>> = arrayToList(
				calendarItems,
				"calendarItems",
				{ x1: GroupScopedJs<CalendarItemJs> ->
					groupScoped_fromJs(
						x1,
						{ x2: CalendarItemJs ->
							calendarItem_fromJs(x2)
						},
					)
				},
			)
			val result = calendarItemApi.inGroup.deleteCalendarItems(
				calendarItemsConverted,
			)
			listToArray(
				result,
				{ x1: GroupScoped<StoredDocumentIdentifier> ->
					groupScoped_toJs(
						x1,
						{ x2: StoredDocumentIdentifier ->
							storedDocumentIdentifier_toJs(x2)
						},
					)
				},
			)
		}

		override fun purgeCalendarItem(calendarItem: GroupScopedJs<CalendarItemJs>): Promise<Unit> = GlobalScope.promise {
			val calendarItemConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
				calendarItem,
				{ x1: CalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			calendarItemApi.inGroup.purgeCalendarItem(
				calendarItemConverted,
			)

		}

		override fun purgeCalendarItems(calendarItems: Array<GroupScopedJs<CalendarItemJs>>): Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>> = GlobalScope.promise {
			val calendarItemsConverted: List<GroupScoped<CalendarItem>> = arrayToList(
				calendarItems,
				"calendarItems",
				{ x1: GroupScopedJs<CalendarItemJs> ->
					groupScoped_fromJs(
						x1,
						{ x2: CalendarItemJs ->
							calendarItem_fromJs(x2)
						},
					)
				},
			)
			val result = calendarItemApi.inGroup.purgeCalendarItems(
				calendarItemsConverted,
			)
			listToArray(
				result,
				{ x1: GroupScoped<StoredDocumentIdentifier> ->
					groupScoped_toJs(
						x1,
						{ x2: StoredDocumentIdentifier ->
							storedDocumentIdentifier_toJs(x2)
						},
					)
				},
			)
		}

		override fun getDataOwnersWithAccessTo(calendarItem: GroupScopedJs<CalendarItemJs>): Promise<EntityAccessInformationJs> = GlobalScope.promise {
			val calendarItemConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
				calendarItem,
				{ x1: CalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.inGroup.getDataOwnersWithAccessTo(
				calendarItemConverted,
			)
			entityAccessInformation_toJs(result)
		}

		override fun shareWith(
			`delegate`: EntityReferenceInGroupJs,
			calendarItem: GroupScopedJs<DecryptedCalendarItemJs>,
			options: dynamic,
		): Promise<GroupScopedJs<DecryptedCalendarItemJs>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val delegateConverted: EntityReferenceInGroup = entityReferenceInGroup_fromJs(delegate)
				val calendarItemConverted: GroupScoped<DecryptedCalendarItem> = groupScoped_fromJs(
					calendarItem,
					{ x1: DecryptedCalendarItemJs ->
						calendarItem_fromJs(x1)
					},
				)
				val optionsConverted: CalendarItemShareOptions? = convertingOptionOrDefaultNullable(
					_options,
					"options",
					null
				) { options: CalendarItemShareOptionsJs? ->
					options?.let { nonNull1 ->
						calendarItemShareOptions_fromJs(nonNull1)
					}
				}
				val result = calendarItemApi.inGroup.shareWith(
					delegateConverted,
					calendarItemConverted,
					optionsConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: DecryptedCalendarItem ->
						calendarItem_toJs(x1)
					},
				)
			}
		}

		override fun shareWithMany(calendarItem: GroupScopedJs<DecryptedCalendarItemJs>, delegates: Array<EntityReferenceInGroupToCalendarItemShareOptionsMapObject_delegate_shareOptions>): Promise<GroupScopedJs<DecryptedCalendarItemJs>> = GlobalScope.promise {
			val calendarItemConverted: GroupScoped<DecryptedCalendarItem> = groupScoped_fromJs(
				calendarItem,
				{ x1: DecryptedCalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val delegatesConverted: Map<EntityReferenceInGroup, CalendarItemShareOptions> = EntityReferenceInGroupToCalendarItemShareOptionsMapObject_delegate_shareOptions_fromJs(delegates)
			val result = calendarItemApi.inGroup.shareWithMany(
				calendarItemConverted,
				delegatesConverted,
			)
			groupScoped_toJs(
				result,
				{ x1: DecryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun linkToPatient(
			calendarItem: GroupScopedJs<DecryptedCalendarItemJs>,
			patient: GroupScopedJs<PatientJs>,
			shareLinkWithDelegates: Array<EntityReferenceInGroupJs>,
			secretIdUseOption: SecretIdUseOptionJs,
		): Promise<GroupScopedJs<DecryptedCalendarItemJs>> = GlobalScope.promise {
			val calendarItemConverted: GroupScoped<DecryptedCalendarItem> = groupScoped_fromJs(
				calendarItem,
				{ x1: DecryptedCalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val patientConverted: GroupScoped<Patient> = groupScoped_fromJs(
				patient,
				{ x1: PatientJs ->
					patient_fromJs(x1)
				},
			)
			val shareLinkWithDelegatesConverted: Set<EntityReferenceInGroup> = arrayToSet(
				shareLinkWithDelegates,
				"shareLinkWithDelegates",
				{ x1: EntityReferenceInGroupJs ->
					entityReferenceInGroup_fromJs(x1)
				},
			)
			val secretIdUseOptionConverted: SecretIdUseOption = secretIdUseOption_fromJs(secretIdUseOption)
			val result = calendarItemApi.inGroup.linkToPatient(
				calendarItemConverted,
				patientConverted,
				shareLinkWithDelegatesConverted,
				secretIdUseOptionConverted,
			)
			groupScoped_toJs(
				result,
				{ x1: DecryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun filterCalendarItemsBy(groupId: String, filter: FilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<GroupScopedJs<DecryptedCalendarItemJs>>> = GlobalScope.promise {
			val groupIdConverted: String = groupId
			val filterConverted: FilterOptions<CalendarItem> = filterOptions_fromJs(filter)
			val result = calendarItemApi.inGroup.filterCalendarItemsBy(
				groupIdConverted,
				filterConverted,
			)
			paginatedListIterator_toJs(
				result,
				{ x1: GroupScoped<DecryptedCalendarItem> ->
					groupScoped_toJs(
						x1,
						{ x2: DecryptedCalendarItem ->
							calendarItem_toJs(x2)
						},
					)
				},
			)
		}

		override fun filterCalendarItemsBySorted(groupId: String, filter: SortableFilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<GroupScopedJs<DecryptedCalendarItemJs>>> = GlobalScope.promise {
			val groupIdConverted: String = groupId
			val filterConverted: SortableFilterOptions<CalendarItem> = sortableFilterOptions_fromJs(filter)
			val result = calendarItemApi.inGroup.filterCalendarItemsBySorted(
				groupIdConverted,
				filterConverted,
			)
			paginatedListIterator_toJs(
				result,
				{ x1: GroupScoped<DecryptedCalendarItem> ->
					groupScoped_toJs(
						x1,
						{ x2: DecryptedCalendarItem ->
							calendarItem_toJs(x2)
						},
					)
				},
			)
		}

		override fun createCalendarItem(entity: GroupScopedJs<DecryptedCalendarItemJs>): Promise<GroupScopedJs<DecryptedCalendarItemJs>> = GlobalScope.promise {
			val entityConverted: GroupScoped<DecryptedCalendarItem> = groupScoped_fromJs(
				entity,
				{ x1: DecryptedCalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.inGroup.createCalendarItem(
				entityConverted,
			)
			groupScoped_toJs(
				result,
				{ x1: DecryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun createCalendarItems(entities: Array<GroupScopedJs<DecryptedCalendarItemJs>>): Promise<Array<GroupScopedJs<DecryptedCalendarItemJs>>> = GlobalScope.promise {
			val entitiesConverted: List<GroupScoped<DecryptedCalendarItem>> = arrayToList(
				entities,
				"entities",
				{ x1: GroupScopedJs<DecryptedCalendarItemJs> ->
					groupScoped_fromJs(
						x1,
						{ x2: DecryptedCalendarItemJs ->
							calendarItem_fromJs(x2)
						},
					)
				},
			)
			val result = calendarItemApi.inGroup.createCalendarItems(
				entitiesConverted,
			)
			listToArray(
				result,
				{ x1: GroupScoped<DecryptedCalendarItem> ->
					groupScoped_toJs(
						x1,
						{ x2: DecryptedCalendarItem ->
							calendarItem_toJs(x2)
						},
					)
				},
			)
		}

		override fun undeleteCalendarItemById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>): Promise<GroupScopedJs<DecryptedCalendarItemJs>> = GlobalScope.promise {
			val entityIdConverted: GroupScoped<StoredDocumentIdentifier> = groupScoped_fromJs(
				entityId,
				{ x1: StoredDocumentIdentifierJs ->
					storedDocumentIdentifier_fromJs(x1)
				},
			)
			val result = calendarItemApi.inGroup.undeleteCalendarItemById(
				entityIdConverted,
			)
			groupScoped_toJs(
				result,
				{ x1: DecryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun undeleteCalendarItemsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>): Promise<Array<GroupScopedJs<DecryptedCalendarItemJs>>> = GlobalScope.promise {
			val entityIdsConverted: List<GroupScoped<StoredDocumentIdentifier>> = arrayToList(
				entityIds,
				"entityIds",
				{ x1: GroupScopedJs<StoredDocumentIdentifierJs> ->
					groupScoped_fromJs(
						x1,
						{ x2: StoredDocumentIdentifierJs ->
							storedDocumentIdentifier_fromJs(x2)
						},
					)
				},
			)
			val result = calendarItemApi.inGroup.undeleteCalendarItemsByIds(
				entityIdsConverted,
			)
			listToArray(
				result,
				{ x1: GroupScoped<DecryptedCalendarItem> ->
					groupScoped_toJs(
						x1,
						{ x2: DecryptedCalendarItem ->
							calendarItem_toJs(x2)
						},
					)
				},
			)
		}

		override fun undeleteCalendarItem(calendarItem: GroupScopedJs<CalendarItemJs>): Promise<GroupScopedJs<DecryptedCalendarItemJs>> = GlobalScope.promise {
			val calendarItemConverted: GroupScoped<CalendarItem> = groupScoped_fromJs(
				calendarItem,
				{ x1: CalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.inGroup.undeleteCalendarItem(
				calendarItemConverted,
			)
			groupScoped_toJs(
				result,
				{ x1: DecryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun undeleteCalendarItems(calendarItems: Array<GroupScopedJs<DecryptedCalendarItemJs>>): Promise<Array<GroupScopedJs<DecryptedCalendarItemJs>>> = GlobalScope.promise {
			val calendarItemsConverted: List<GroupScoped<DecryptedCalendarItem>> = arrayToList(
				calendarItems,
				"calendarItems",
				{ x1: GroupScopedJs<DecryptedCalendarItemJs> ->
					groupScoped_fromJs(
						x1,
						{ x2: DecryptedCalendarItemJs ->
							calendarItem_fromJs(x2)
						},
					)
				},
			)
			val result = calendarItemApi.inGroup.undeleteCalendarItems(
				calendarItemsConverted,
			)
			listToArray(
				result,
				{ x1: GroupScoped<DecryptedCalendarItem> ->
					groupScoped_toJs(
						x1,
						{ x2: DecryptedCalendarItem ->
							calendarItem_toJs(x2)
						},
					)
				},
			)
		}

		override fun modifyCalendarItem(entity: GroupScopedJs<DecryptedCalendarItemJs>): Promise<GroupScopedJs<DecryptedCalendarItemJs>> = GlobalScope.promise {
			val entityConverted: GroupScoped<DecryptedCalendarItem> = groupScoped_fromJs(
				entity,
				{ x1: DecryptedCalendarItemJs ->
					calendarItem_fromJs(x1)
				},
			)
			val result = calendarItemApi.inGroup.modifyCalendarItem(
				entityConverted,
			)
			groupScoped_toJs(
				result,
				{ x1: DecryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}

		override fun modifyCalendarItems(entities: Array<GroupScopedJs<DecryptedCalendarItemJs>>): Promise<Array<GroupScopedJs<DecryptedCalendarItemJs>>> = GlobalScope.promise {
			val entitiesConverted: List<GroupScoped<DecryptedCalendarItem>> = arrayToList(
				entities,
				"entities",
				{ x1: GroupScopedJs<DecryptedCalendarItemJs> ->
					groupScoped_fromJs(
						x1,
						{ x2: DecryptedCalendarItemJs ->
							calendarItem_fromJs(x2)
						},
					)
				},
			)
			val result = calendarItemApi.inGroup.modifyCalendarItems(
				entitiesConverted,
			)
			listToArray(
				result,
				{ x1: GroupScoped<DecryptedCalendarItem> ->
					groupScoped_toJs(
						x1,
						{ x2: DecryptedCalendarItem ->
							calendarItem_toJs(x2)
						},
					)
				},
			)
		}

		override fun getCalendarItem(groupId: String, entityId: String): Promise<GroupScopedJs<DecryptedCalendarItemJs>?> = GlobalScope.promise {
			val groupIdConverted: String = groupId
			val entityIdConverted: String = entityId
			val result = calendarItemApi.inGroup.getCalendarItem(
				groupIdConverted,
				entityIdConverted,
			)
			nullToUndefined(
				result?.let { nonNull1 ->
					groupScoped_toJs(
						nonNull1,
						{ x1: DecryptedCalendarItem ->
							calendarItem_toJs(x1)
						},
					)
				}
			)
		}

		override fun getCalendarItems(groupId: String, entityIds: Array<String>): Promise<Array<GroupScopedJs<DecryptedCalendarItemJs>>> = GlobalScope.promise {
			val groupIdConverted: String = groupId
			val entityIdsConverted: List<String> = arrayToList(
				entityIds,
				"entityIds",
				{ x1: String ->
					x1
				},
			)
			val result = calendarItemApi.inGroup.getCalendarItems(
				groupIdConverted,
				entityIdsConverted,
			)
			listToArray(
				result,
				{ x1: GroupScoped<DecryptedCalendarItem> ->
					groupScoped_toJs(
						x1,
						{ x2: DecryptedCalendarItem ->
							calendarItem_toJs(x2)
						},
					)
				},
			)
		}
	}

	override fun withEncryptionMetadata(
		base: DecryptedCalendarItemJs?,
		patient: PatientJs?,
		options: dynamic,
	): Promise<DecryptedCalendarItemJs> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val baseConverted: DecryptedCalendarItem? = base?.let { nonNull1 ->
				calendarItem_fromJs(nonNull1)
			}
			val patientConverted: Patient? = patient?.let { nonNull1 ->
				patient_fromJs(nonNull1)
			}
			val userConverted: User? = convertingOptionOrDefaultNullable(
				_options,
				"user",
				null
			) { user: UserJs? ->
				user?.let { nonNull1 ->
					user_fromJs(nonNull1)
				}
			}
			val delegatesConverted: Map<String, AccessLevel> = convertingOptionOrDefaultNonNull(
				_options,
				"delegates",
				emptyMap()
			) { delegates: Record<String, String> ->
				objectToMap(
					delegates,
					"delegates",
					{ x1: String ->
						x1
					},
					{ x1: String ->
						AccessLevel.valueOf(x1)
					},
				)
			}
			val secretIdConverted: SecretIdUseOption = convertingOptionOrDefaultNonNull(
				_options,
				"secretId",
				com.icure.cardinal.sdk.crypto.entities.SecretIdUseOption.UseAnySharedWithHierarchy
			) { secretId: SecretIdUseOptionJs ->
				secretIdUseOption_fromJs(secretId)
			}
			val alternateRootDelegateIdConverted: String? = convertingOptionOrDefaultNullable(
				_options,
				"alternateRootDelegateId",
				null
			) { alternateRootDelegateId: String? ->
				undefinedToNull(alternateRootDelegateId)
			}
			val result = calendarItemApi.withEncryptionMetadata(
				baseConverted,
				patientConverted,
				userConverted,
				delegatesConverted,
				secretIdConverted,
				alternateRootDelegateIdConverted,
			)
			calendarItem_toJs(result)
		}
	}

	override fun withEncryptionMetadataAndDelegates(
		base: DecryptedCalendarItemJs?,
		patient: PatientJs?,
		delegates: Record<String, CalendarItemDelegateOptionsJs>,
		options: dynamic,
	): Promise<DecryptedCalendarItemJs> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val baseConverted: DecryptedCalendarItem? = base?.let { nonNull1 ->
				calendarItem_fromJs(nonNull1)
			}
			val patientConverted: Patient? = patient?.let { nonNull1 ->
				patient_fromJs(nonNull1)
			}
			val delegatesConverted: Map<String, CalendarItemDelegateOptions> = objectToMap(
				delegates,
				"delegates",
				{ x1: String ->
					x1
				},
				{ x1: CalendarItemDelegateOptionsJs ->
					calendarItemDelegateOptions_fromJs(x1)
				},
			)
			val userConverted: User? = convertingOptionOrDefaultNullable(
				_options,
				"user",
				null
			) { user: UserJs? ->
				user?.let { nonNull1 ->
					user_fromJs(nonNull1)
				}
			}
			val secretIdConverted: SecretIdUseOption = convertingOptionOrDefaultNonNull(
				_options,
				"secretId",
				com.icure.cardinal.sdk.crypto.entities.SecretIdUseOption.UseAnySharedWithHierarchy
			) { secretId: SecretIdUseOptionJs ->
				secretIdUseOption_fromJs(secretId)
			}
			val alternateRootDelegateIdConverted: String? = convertingOptionOrDefaultNullable(
				_options,
				"alternateRootDelegateId",
				null
			) { alternateRootDelegateId: String? ->
				undefinedToNull(alternateRootDelegateId)
			}
			val result = calendarItemApi.withEncryptionMetadataAndDelegates(
				baseConverted,
				patientConverted,
				delegatesConverted,
				userConverted,
				secretIdConverted,
				alternateRootDelegateIdConverted,
			)
			calendarItem_toJs(result)
		}
	}

	override fun getEncryptionKeysOf(calendarItem: CalendarItemJs): Promise<Array<String>> = GlobalScope.promise {
		val calendarItemConverted: CalendarItem = calendarItem_fromJs(calendarItem)
		val result = calendarItemApi.getEncryptionKeysOf(
			calendarItemConverted,
		)
		setToArray(
			result,
			{ x1: HexString ->
				hexString_toJs(x1)
			},
		)
	}

	override fun getSecretIdsOf(calendarItem: CalendarItemJs): Promise<Record<String, Array<EntityReferenceInGroupJs>>> = GlobalScope.promise {
		val calendarItemConverted: CalendarItem = calendarItem_fromJs(calendarItem)
		val result = calendarItemApi.getSecretIdsOf(
			calendarItemConverted,
		)
		mapToObject(
			result,
			{ x1: String ->
				x1
			},
			{ x1: Set<EntityReferenceInGroup> ->
				setToArray(
					x1,
					{ x2: EntityReferenceInGroup ->
						entityReferenceInGroup_toJs(x2)
					},
				)
			},
		)
	}

	override fun hasWriteAccess(calendarItem: CalendarItemJs): Promise<Boolean> = GlobalScope.promise {
		val calendarItemConverted: CalendarItem = calendarItem_fromJs(calendarItem)
		val result = calendarItemApi.hasWriteAccess(
			calendarItemConverted,
		)
		result
	}

	override fun decryptPatientIdOf(calendarItem: CalendarItemJs): Promise<Array<EntityReferenceInGroupJs>> = GlobalScope.promise {
		val calendarItemConverted: CalendarItem = calendarItem_fromJs(calendarItem)
		val result = calendarItemApi.decryptPatientIdOf(
			calendarItemConverted,
		)
		setToArray(
			result,
			{ x1: EntityReferenceInGroup ->
				entityReferenceInGroup_toJs(x1)
			},
		)
	}

	override fun createDelegationDeAnonymizationMetadata(entity: CalendarItemJs, delegates: Array<String>): Promise<Unit> = GlobalScope.promise {
		val entityConverted: CalendarItem = calendarItem_fromJs(entity)
		val delegatesConverted: Set<String> = arrayToSet(
			delegates,
			"delegates",
			{ x1: String ->
				x1
			},
		)
		calendarItemApi.createDelegationDeAnonymizationMetadata(
			entityConverted,
			delegatesConverted,
		)

	}

	override fun decrypt(calendarItems: Array<EncryptedCalendarItemJs>): Promise<Array<DecryptedCalendarItemJs>> = GlobalScope.promise {
		val calendarItemsConverted: List<EncryptedCalendarItem> = arrayToList(
			calendarItems,
			"calendarItems",
			{ x1: EncryptedCalendarItemJs ->
				calendarItem_fromJs(x1)
			},
		)
		val result = calendarItemApi.decrypt(
			calendarItemsConverted,
		)
		listToArray(
			result,
			{ x1: DecryptedCalendarItem ->
				calendarItem_toJs(x1)
			},
		)
	}

	override fun tryDecrypt(calendarItems: Array<EncryptedCalendarItemJs>): Promise<Array<CalendarItemJs>> = GlobalScope.promise {
		val calendarItemsConverted: List<EncryptedCalendarItem> = arrayToList(
			calendarItems,
			"calendarItems",
			{ x1: EncryptedCalendarItemJs ->
				calendarItem_fromJs(x1)
			},
		)
		val result = calendarItemApi.tryDecrypt(
			calendarItemsConverted,
		)
		listToArray(
			result,
			{ x1: CalendarItem ->
				calendarItem_toJs(x1)
			},
		)
	}

	override fun encryptOrValidate(calendarItems: Array<CalendarItemJs>): Promise<Array<EncryptedCalendarItemJs>> = GlobalScope.promise {
		val calendarItemsConverted: List<CalendarItem> = arrayToList(
			calendarItems,
			"calendarItems",
			{ x1: CalendarItemJs ->
				calendarItem_fromJs(x1)
			},
		)
		val result = calendarItemApi.encryptOrValidate(
			calendarItemsConverted,
		)
		listToArray(
			result,
			{ x1: EncryptedCalendarItem ->
				calendarItem_toJs(x1)
			},
		)
	}

	override fun matchCalendarItemsBy(filter: FilterOptionsJs<CalendarItemJs>): Promise<Array<String>> = GlobalScope.promise {
		val filterConverted: FilterOptions<CalendarItem> = filterOptions_fromJs(filter)
		val result = calendarItemApi.matchCalendarItemsBy(
			filterConverted,
		)
		listToArray(
			result,
			{ x1: String ->
				x1
			},
		)
	}

	override fun matchCalendarItemsBySorted(filter: SortableFilterOptionsJs<CalendarItemJs>): Promise<Array<String>> = GlobalScope.promise {
		val filterConverted: SortableFilterOptions<CalendarItem> = sortableFilterOptions_fromJs(filter)
		val result = calendarItemApi.matchCalendarItemsBySorted(
			filterConverted,
		)
		listToArray(
			result,
			{ x1: String ->
				x1
			},
		)
	}

	override fun getCalendarItemsOccupancyByPeriodForSelf(
		startDate: Double,
		endDate: Double,
		extensionInDays: Double?,
	): Promise<Array<CalendarItemOccupancyJs>> = GlobalScope.promise {
		val startDateConverted: Long = numberToLong(startDate, "startDate")
		val endDateConverted: Long = numberToLong(endDate, "endDate")
		val extensionInDaysConverted: Int? = numberToInt(extensionInDays, "extensionInDays")
		val result = calendarItemApi.getCalendarItemsOccupancyByPeriodForSelf(
			startDateConverted,
			endDateConverted,
			extensionInDaysConverted,
		)
		listToArray(
			result,
			{ x1: CalendarItemOccupancy ->
				calendarItemOccupancy_toJs(x1)
			},
		)
	}

	override fun getCalendarItemsOccupancyByPeriodForHealthcareParty(
		startDate: Double,
		endDate: Double,
		hcPartyId: String,
		extensionInDays: Double?,
	): Promise<Array<CalendarItemOccupancyJs>> = GlobalScope.promise {
		val startDateConverted: Long = numberToLong(startDate, "startDate")
		val endDateConverted: Long = numberToLong(endDate, "endDate")
		val hcPartyIdConverted: String = hcPartyId
		val extensionInDaysConverted: Int? = numberToInt(extensionInDays, "extensionInDays")
		val result = calendarItemApi.getCalendarItemsOccupancyByPeriodForHealthcareParty(
			startDateConverted,
			endDateConverted,
			hcPartyIdConverted,
			extensionInDaysConverted,
		)
		listToArray(
			result,
			{ x1: CalendarItemOccupancy ->
				calendarItemOccupancy_toJs(x1)
			},
		)
	}

	override fun getCalendarItemsOccupancyByPeriodAndAgendaId(
		startDate: Double,
		endDate: Double,
		agendaId: String,
		extensionInDays: Double?,
	): Promise<Array<CalendarItemOccupancyJs>> = GlobalScope.promise {
		val startDateConverted: Long = numberToLong(startDate, "startDate")
		val endDateConverted: Long = numberToLong(endDate, "endDate")
		val agendaIdConverted: String = agendaId
		val extensionInDaysConverted: Int? = numberToInt(extensionInDays, "extensionInDays")
		val result = calendarItemApi.getCalendarItemsOccupancyByPeriodAndAgendaId(
			startDateConverted,
			endDateConverted,
			agendaIdConverted,
			extensionInDaysConverted,
		)
		listToArray(
			result,
			{ x1: CalendarItemOccupancy ->
				calendarItemOccupancy_toJs(x1)
			},
		)
	}

	override fun shareCalendarItemsByIds(calendarItemIds: Array<String>, delegates: Record<String, CalendarItemShareOptionsJs>): Promise<BulkShareByIdsResultJs> = GlobalScope.promise {
		val calendarItemIdsConverted: List<String> = arrayToList(
			calendarItemIds,
			"calendarItemIds",
			{ x1: String ->
				x1
			},
		)
		val delegatesConverted: Map<String, CalendarItemShareOptions> = objectToMap(
			delegates,
			"delegates",
			{ x1: String ->
				x1
			},
			{ x1: CalendarItemShareOptionsJs ->
				calendarItemShareOptions_fromJs(x1)
			},
		)
		val result = calendarItemApi.shareCalendarItemsByIds(
			calendarItemIdsConverted,
			delegatesConverted,
		)
		bulkShareByIdsResult_toJs(result)
	}

	override fun matchCalendarItemsByCustomFilter(filter: CustomFilterOptionJs): Promise<PaginatedListIteratorJs<String>> = GlobalScope.promise {
		val filterConverted: CustomFilterOption = customFilterOption_fromJs(filter)
		val result = calendarItemApi.matchCalendarItemsByCustomFilter(
			filterConverted,
		)
		paginatedListIterator_toJs(
			result,
			{ x1: String ->
				x1
			},
		)
	}

	override fun deleteCalendarItemById(entityId: String, rev: String): Promise<StoredDocumentIdentifierJs> = GlobalScope.promise {
		val entityIdConverted: String = entityId
		val revConverted: String = rev
		val result = calendarItemApi.deleteCalendarItemById(
			entityIdConverted,
			revConverted,
		)
		storedDocumentIdentifier_toJs(result)
	}

	override fun deleteCalendarItemsByIds(entityIds: Array<StoredDocumentIdentifierJs>): Promise<Array<StoredDocumentIdentifierJs>> = GlobalScope.promise {
		val entityIdsConverted: List<StoredDocumentIdentifier> = arrayToList(
			entityIds,
			"entityIds",
			{ x1: StoredDocumentIdentifierJs ->
				storedDocumentIdentifier_fromJs(x1)
			},
		)
		val result = calendarItemApi.deleteCalendarItemsByIds(
			entityIdsConverted,
		)
		listToArray(
			result,
			{ x1: StoredDocumentIdentifier ->
				storedDocumentIdentifier_toJs(x1)
			},
		)
	}

	override fun purgeCalendarItemById(id: String, rev: String): Promise<Unit> = GlobalScope.promise {
		val idConverted: String = id
		val revConverted: String = rev
		calendarItemApi.purgeCalendarItemById(
			idConverted,
			revConverted,
		)

	}

	override fun purgeCalendarItemsByIds(entityIds: Array<StoredDocumentIdentifierJs>): Promise<Array<StoredDocumentIdentifierJs>> = GlobalScope.promise {
		val entityIdsConverted: List<StoredDocumentIdentifier> = arrayToList(
			entityIds,
			"entityIds",
			{ x1: StoredDocumentIdentifierJs ->
				storedDocumentIdentifier_fromJs(x1)
			},
		)
		val result = calendarItemApi.purgeCalendarItemsByIds(
			entityIdsConverted,
		)
		listToArray(
			result,
			{ x1: StoredDocumentIdentifier ->
				storedDocumentIdentifier_toJs(x1)
			},
		)
	}

	override fun deleteCalendarItem(calendarItem: CalendarItemJs): Promise<StoredDocumentIdentifierJs> = GlobalScope.promise {
		val calendarItemConverted: CalendarItem = calendarItem_fromJs(calendarItem)
		val result = calendarItemApi.deleteCalendarItem(
			calendarItemConverted,
		)
		storedDocumentIdentifier_toJs(result)
	}

	override fun deleteCalendarItems(calendarItems: Array<CalendarItemJs>): Promise<Array<StoredDocumentIdentifierJs>> = GlobalScope.promise {
		val calendarItemsConverted: List<CalendarItem> = arrayToList(
			calendarItems,
			"calendarItems",
			{ x1: CalendarItemJs ->
				calendarItem_fromJs(x1)
			},
		)
		val result = calendarItemApi.deleteCalendarItems(
			calendarItemsConverted,
		)
		listToArray(
			result,
			{ x1: StoredDocumentIdentifier ->
				storedDocumentIdentifier_toJs(x1)
			},
		)
	}

	override fun purgeCalendarItem(calendarItem: CalendarItemJs): Promise<Unit> = GlobalScope.promise {
		val calendarItemConverted: CalendarItem = calendarItem_fromJs(calendarItem)
		calendarItemApi.purgeCalendarItem(
			calendarItemConverted,
		)

	}

	override fun purgeCalendarItems(calendarItems: Array<CalendarItemJs>): Promise<Array<StoredDocumentIdentifierJs>> = GlobalScope.promise {
		val calendarItemsConverted: List<CalendarItem> = arrayToList(
			calendarItems,
			"calendarItems",
			{ x1: CalendarItemJs ->
				calendarItem_fromJs(x1)
			},
		)
		val result = calendarItemApi.purgeCalendarItems(
			calendarItemsConverted,
		)
		listToArray(
			result,
			{ x1: StoredDocumentIdentifier ->
				storedDocumentIdentifier_toJs(x1)
			},
		)
	}

	override fun getDataOwnersWithAccessTo(calendarItem: CalendarItemJs): Promise<EntityAccessInformationJs> = GlobalScope.promise {
		val calendarItemConverted: CalendarItem = calendarItem_fromJs(calendarItem)
		val result = calendarItemApi.getDataOwnersWithAccessTo(
			calendarItemConverted,
		)
		entityAccessInformation_toJs(result)
	}

	override fun shareWith(
		delegateId: String,
		calendarItem: DecryptedCalendarItemJs,
		options: dynamic,
	): Promise<DecryptedCalendarItemJs> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val delegateIdConverted: String = delegateId
			val calendarItemConverted: DecryptedCalendarItem = calendarItem_fromJs(calendarItem)
			val optionsConverted: CalendarItemShareOptions? = convertingOptionOrDefaultNullable(
				_options,
				"options",
				null
			) { options: CalendarItemShareOptionsJs? ->
				options?.let { nonNull1 ->
					calendarItemShareOptions_fromJs(nonNull1)
				}
			}
			val result = calendarItemApi.shareWith(
				delegateIdConverted,
				calendarItemConverted,
				optionsConverted,
			)
			calendarItem_toJs(result)
		}
	}

	override fun shareWithMany(calendarItem: DecryptedCalendarItemJs, delegates: Record<String, CalendarItemShareOptionsJs>): Promise<DecryptedCalendarItemJs> = GlobalScope.promise {
		val calendarItemConverted: DecryptedCalendarItem = calendarItem_fromJs(calendarItem)
		val delegatesConverted: Map<String, CalendarItemShareOptions> = objectToMap(
			delegates,
			"delegates",
			{ x1: String ->
				x1
			},
			{ x1: CalendarItemShareOptionsJs ->
				calendarItemShareOptions_fromJs(x1)
			},
		)
		val result = calendarItemApi.shareWithMany(
			calendarItemConverted,
			delegatesConverted,
		)
		calendarItem_toJs(result)
	}

	override fun linkToPatient(
		calendarItem: DecryptedCalendarItemJs,
		patient: PatientJs,
		shareLinkWithDelegates: Array<String>,
		secretIdUseOption: SecretIdUseOptionJs,
	): Promise<DecryptedCalendarItemJs> = GlobalScope.promise {
		val calendarItemConverted: DecryptedCalendarItem = calendarItem_fromJs(calendarItem)
		val patientConverted: Patient = patient_fromJs(patient)
		val shareLinkWithDelegatesConverted: Set<String> = arrayToSet(
			shareLinkWithDelegates,
			"shareLinkWithDelegates",
			{ x1: String ->
				x1
			},
		)
		val secretIdUseOptionConverted: SecretIdUseOption = secretIdUseOption_fromJs(secretIdUseOption)
		val result = calendarItemApi.linkToPatient(
			calendarItemConverted,
			patientConverted,
			shareLinkWithDelegatesConverted,
			secretIdUseOptionConverted,
		)
		calendarItem_toJs(result)
	}

	override fun filterCalendarItemsBy(filter: FilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<DecryptedCalendarItemJs>> = GlobalScope.promise {
		val filterConverted: FilterOptions<CalendarItem> = filterOptions_fromJs(filter)
		val result = calendarItemApi.filterCalendarItemsBy(
			filterConverted,
		)
		paginatedListIterator_toJs(
			result,
			{ x1: DecryptedCalendarItem ->
				calendarItem_toJs(x1)
			},
		)
	}

	override fun filterCalendarItemsBySorted(filter: SortableFilterOptionsJs<CalendarItemJs>): Promise<PaginatedListIteratorJs<DecryptedCalendarItemJs>> = GlobalScope.promise {
		val filterConverted: SortableFilterOptions<CalendarItem> = sortableFilterOptions_fromJs(filter)
		val result = calendarItemApi.filterCalendarItemsBySorted(
			filterConverted,
		)
		paginatedListIterator_toJs(
			result,
			{ x1: DecryptedCalendarItem ->
				calendarItem_toJs(x1)
			},
		)
	}

	override fun createCalendarItem(entity: DecryptedCalendarItemJs): Promise<DecryptedCalendarItemJs> = GlobalScope.promise {
		val entityConverted: DecryptedCalendarItem = calendarItem_fromJs(entity)
		val result = calendarItemApi.createCalendarItem(
			entityConverted,
		)
		calendarItem_toJs(result)
	}

	override fun createCalendarItems(entities: Array<DecryptedCalendarItemJs>): Promise<Array<DecryptedCalendarItemJs>> = GlobalScope.promise {
		val entitiesConverted: List<DecryptedCalendarItem> = arrayToList(
			entities,
			"entities",
			{ x1: DecryptedCalendarItemJs ->
				calendarItem_fromJs(x1)
			},
		)
		val result = calendarItemApi.createCalendarItems(
			entitiesConverted,
		)
		listToArray(
			result,
			{ x1: DecryptedCalendarItem ->
				calendarItem_toJs(x1)
			},
		)
	}

	override fun bookCalendarItemCheckingAvailability(entity: DecryptedCalendarItemJs): Promise<DecryptedCalendarItemJs> = GlobalScope.promise {
		val entityConverted: DecryptedCalendarItem = calendarItem_fromJs(entity)
		val result = calendarItemApi.bookCalendarItemCheckingAvailability(
			entityConverted,
		)
		calendarItem_toJs(result)
	}

	override fun undeleteCalendarItemById(id: String, rev: String): Promise<DecryptedCalendarItemJs> = GlobalScope.promise {
		val idConverted: String = id
		val revConverted: String = rev
		val result = calendarItemApi.undeleteCalendarItemById(
			idConverted,
			revConverted,
		)
		calendarItem_toJs(result)
	}

	override fun undeleteCalendarItemsByIds(entityIds: Array<StoredDocumentIdentifierJs>): Promise<Array<DecryptedCalendarItemJs>> = GlobalScope.promise {
		val entityIdsConverted: List<StoredDocumentIdentifier> = arrayToList(
			entityIds,
			"entityIds",
			{ x1: StoredDocumentIdentifierJs ->
				storedDocumentIdentifier_fromJs(x1)
			},
		)
		val result = calendarItemApi.undeleteCalendarItemsByIds(
			entityIdsConverted,
		)
		listToArray(
			result,
			{ x1: DecryptedCalendarItem ->
				calendarItem_toJs(x1)
			},
		)
	}

	override fun undeleteCalendarItem(calendarItem: CalendarItemJs): Promise<DecryptedCalendarItemJs> = GlobalScope.promise {
		val calendarItemConverted: CalendarItem = calendarItem_fromJs(calendarItem)
		val result = calendarItemApi.undeleteCalendarItem(
			calendarItemConverted,
		)
		calendarItem_toJs(result)
	}

	override fun undeleteCalendarItems(calendarItems: Array<CalendarItemJs>): Promise<Array<DecryptedCalendarItemJs>> = GlobalScope.promise {
		val calendarItemsConverted: List<CalendarItem> = arrayToList(
			calendarItems,
			"calendarItems",
			{ x1: CalendarItemJs ->
				calendarItem_fromJs(x1)
			},
		)
		val result = calendarItemApi.undeleteCalendarItems(
			calendarItemsConverted,
		)
		listToArray(
			result,
			{ x1: DecryptedCalendarItem ->
				calendarItem_toJs(x1)
			},
		)
	}

	override fun modifyCalendarItem(entity: DecryptedCalendarItemJs): Promise<DecryptedCalendarItemJs> = GlobalScope.promise {
		val entityConverted: DecryptedCalendarItem = calendarItem_fromJs(entity)
		val result = calendarItemApi.modifyCalendarItem(
			entityConverted,
		)
		calendarItem_toJs(result)
	}

	override fun modifyCalendarItems(entities: Array<DecryptedCalendarItemJs>): Promise<Array<DecryptedCalendarItemJs>> = GlobalScope.promise {
		val entitiesConverted: List<DecryptedCalendarItem> = arrayToList(
			entities,
			"entities",
			{ x1: DecryptedCalendarItemJs ->
				calendarItem_fromJs(x1)
			},
		)
		val result = calendarItemApi.modifyCalendarItems(
			entitiesConverted,
		)
		listToArray(
			result,
			{ x1: DecryptedCalendarItem ->
				calendarItem_toJs(x1)
			},
		)
	}

	override fun getCalendarItem(entityId: String): Promise<DecryptedCalendarItemJs?> = GlobalScope.promise {
		val entityIdConverted: String = entityId
		val result = calendarItemApi.getCalendarItem(
			entityIdConverted,
		)
		nullToUndefined(
			result?.let { nonNull1 ->
				calendarItem_toJs(nonNull1)
			}
		)
	}

	override fun getCalendarItems(entityIds: Array<String>): Promise<Array<DecryptedCalendarItemJs>> = GlobalScope.promise {
		val entityIdsConverted: List<String> = arrayToList(
			entityIds,
			"entityIds",
			{ x1: String ->
				x1
			},
		)
		val result = calendarItemApi.getCalendarItems(
			entityIdsConverted,
		)
		listToArray(
			result,
			{ x1: DecryptedCalendarItem ->
				calendarItem_toJs(x1)
			},
		)
	}

	override fun subscribeToEvents(
		events: Array<String>,
		filter: FilterOptionsJs<CalendarItemJs>,
		options: dynamic,
	): Promise<EntitySubscriptionJs<EncryptedCalendarItemJs>> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val eventsConverted: Set<SubscriptionEventType> = arrayToSet(
				events,
				"events",
				{ x1: String ->
					SubscriptionEventType.valueOf(x1)
				},
			)
			val filterConverted: FilterOptions<CalendarItem> = filterOptions_fromJs(filter)
			val subscriptionConfigConverted: EntitySubscriptionConfiguration? = convertingOptionOrDefaultNullable(
				_options,
				"subscriptionConfig",
				null
			) { subscriptionConfig: EntitySubscriptionConfigurationJs? ->
				subscriptionConfig?.let { nonNull1 ->
					entitySubscriptionConfiguration_fromJs(nonNull1)
				}
			}
			val result = calendarItemApi.subscribeToEvents(
				eventsConverted,
				filterConverted,
				subscriptionConfigConverted,
			)
			entitySubscription_toJs(
				result,
				{ x1: EncryptedCalendarItem ->
					calendarItem_toJs(x1)
				},
			)
		}
	}
}
