// auto-generated file
package com.icure.cardinal.sdk.js.api.`impl`

import com.icure.cardinal.sdk.api.HealthElementBasicApi
import com.icure.cardinal.sdk.filters.BaseFilterOptions
import com.icure.cardinal.sdk.filters.BaseSortableFilterOptions
import com.icure.cardinal.sdk.js.api.DefaultParametersSupport.convertingOptionOrDefaultNullable
import com.icure.cardinal.sdk.js.api.HealthElementBasicApiJs
import com.icure.cardinal.sdk.js.api.HealthElementBasicInGroupApiJs
import com.icure.cardinal.sdk.js.crypto.entities.EntityAccessInformationJs
import com.icure.cardinal.sdk.js.crypto.entities.entityAccessInformation_toJs
import com.icure.cardinal.sdk.js.filters.BaseFilterOptionsJs
import com.icure.cardinal.sdk.js.filters.BaseSortableFilterOptionsJs
import com.icure.cardinal.sdk.js.filters.baseFilterOptions_fromJs
import com.icure.cardinal.sdk.js.filters.baseSortableFilterOptions_fromJs
import com.icure.cardinal.sdk.js.model.CheckedConverters.arrayToList
import com.icure.cardinal.sdk.js.model.CheckedConverters.arrayToSet
import com.icure.cardinal.sdk.js.model.CheckedConverters.listToArray
import com.icure.cardinal.sdk.js.model.CheckedConverters.nullToUndefined
import com.icure.cardinal.sdk.js.model.EncryptedHealthElementJs
import com.icure.cardinal.sdk.js.model.GroupScopedJs
import com.icure.cardinal.sdk.js.model.HealthElementJs
import com.icure.cardinal.sdk.js.model.StoredDocumentIdentifierJs
import com.icure.cardinal.sdk.js.model.groupScoped_fromJs
import com.icure.cardinal.sdk.js.model.groupScoped_toJs
import com.icure.cardinal.sdk.js.model.healthElement_fromJs
import com.icure.cardinal.sdk.js.model.healthElement_toJs
import com.icure.cardinal.sdk.js.model.storedDocumentIdentifier_fromJs
import com.icure.cardinal.sdk.js.model.storedDocumentIdentifier_toJs
import com.icure.cardinal.sdk.js.subscription.EntitySubscriptionConfigurationJs
import com.icure.cardinal.sdk.js.subscription.EntitySubscriptionJs
import com.icure.cardinal.sdk.js.subscription.entitySubscriptionConfiguration_fromJs
import com.icure.cardinal.sdk.js.subscription.entitySubscription_toJs
import com.icure.cardinal.sdk.js.utils.pagination.PaginatedListIteratorJs
import com.icure.cardinal.sdk.js.utils.pagination.paginatedListIterator_toJs
import com.icure.cardinal.sdk.model.EncryptedHealthElement
import com.icure.cardinal.sdk.model.GroupScoped
import com.icure.cardinal.sdk.model.HealthElement
import com.icure.cardinal.sdk.model.StoredDocumentIdentifier
import com.icure.cardinal.sdk.subscription.AnonymousDataOwnerNotificationMode
import com.icure.cardinal.sdk.subscription.EntitySubscriptionConfiguration
import com.icure.cardinal.sdk.subscription.SubscriptionEventType
import kotlin.Array
import kotlin.OptIn
import kotlin.String
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.Set
import kotlin.js.Promise
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.promise

@OptIn(DelicateCoroutinesApi::class)
internal class HealthElementBasicApiImplJs(
	private val healthElementBasicApi: HealthElementBasicApi,
) : HealthElementBasicApiJs {
	override val inGroup: HealthElementBasicInGroupApiJs = object : HealthElementBasicInGroupApiJs {
		override fun matchHealthElementsBy(groupId: String, filter: BaseFilterOptionsJs<HealthElementJs>):
				Promise<Array<String>> = GlobalScope.promise {
			val groupIdConverted: String = groupId
			val filterConverted: BaseFilterOptions<HealthElement> = baseFilterOptions_fromJs(filter)
			val result = healthElementBasicApi.inGroup.matchHealthElementsBy(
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

		override fun matchHealthElementsBySorted(groupId: String,
				filter: BaseSortableFilterOptionsJs<HealthElementJs>): Promise<Array<String>> =
				GlobalScope.promise {
			val groupIdConverted: String = groupId
			val filterConverted: BaseSortableFilterOptions<HealthElement> =
					baseSortableFilterOptions_fromJs(filter)
			val result = healthElementBasicApi.inGroup.matchHealthElementsBySorted(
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

		override fun filterHealthElementsBy(groupId: String,
				filter: BaseFilterOptionsJs<HealthElementJs>):
				Promise<PaginatedListIteratorJs<GroupScopedJs<EncryptedHealthElementJs>>> =
				GlobalScope.promise {
			val groupIdConverted: String = groupId
			val filterConverted: BaseFilterOptions<HealthElement> = baseFilterOptions_fromJs(filter)
			val result = healthElementBasicApi.inGroup.filterHealthElementsBy(
				groupIdConverted,
				filterConverted,
			)
			paginatedListIterator_toJs(
				result,
				{ x1: GroupScoped<EncryptedHealthElement> ->
					groupScoped_toJs(
						x1,
						{ x2: EncryptedHealthElement ->
							healthElement_toJs(x2)
						},
					)
				},
			)
		}

		override fun filterHealthElementsBySorted(groupId: String,
				filter: BaseSortableFilterOptionsJs<HealthElementJs>):
				Promise<PaginatedListIteratorJs<GroupScopedJs<EncryptedHealthElementJs>>> =
				GlobalScope.promise {
			val groupIdConverted: String = groupId
			val filterConverted: BaseSortableFilterOptions<HealthElement> =
					baseSortableFilterOptions_fromJs(filter)
			val result = healthElementBasicApi.inGroup.filterHealthElementsBySorted(
				groupIdConverted,
				filterConverted,
			)
			paginatedListIterator_toJs(
				result,
				{ x1: GroupScoped<EncryptedHealthElement> ->
					groupScoped_toJs(
						x1,
						{ x2: EncryptedHealthElement ->
							healthElement_toJs(x2)
						},
					)
				},
			)
		}

		override fun deleteHealthElementById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>,
				options: dynamic): Promise<GroupScopedJs<StoredDocumentIdentifierJs>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val entityIdConverted: GroupScoped<StoredDocumentIdentifier> = groupScoped_fromJs(
					entityId,
					{ x1: StoredDocumentIdentifierJs ->
						storedDocumentIdentifier_fromJs(x1)
					},
				)
				val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
						convertingOptionOrDefaultNullable(
					_options,
					"notificationMode",
					null
				) { notificationMode: String? ->
					notificationMode?.let { nonNull1 ->
						AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
					}
				}
				val result = healthElementBasicApi.inGroup.deleteHealthElementById(
					entityIdConverted,
					notificationModeConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: StoredDocumentIdentifier ->
						storedDocumentIdentifier_toJs(x1)
					},
				)
			}
		}

		override
				fun deleteHealthElementsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>,
				options: dynamic): Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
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
				val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
						convertingOptionOrDefaultNullable(
					_options,
					"notificationMode",
					null
				) { notificationMode: String? ->
					notificationMode?.let { nonNull1 ->
						AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
					}
				}
				val result = healthElementBasicApi.inGroup.deleteHealthElementsByIds(
					entityIdsConverted,
					notificationModeConverted,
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
		}

		override fun purgeHealthElementById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>):
				Promise<Unit> = GlobalScope.promise {
			val entityIdConverted: GroupScoped<StoredDocumentIdentifier> = groupScoped_fromJs(
				entityId,
				{ x1: StoredDocumentIdentifierJs ->
					storedDocumentIdentifier_fromJs(x1)
				},
			)
			healthElementBasicApi.inGroup.purgeHealthElementById(
				entityIdConverted,
			)

		}

		override
				fun purgeHealthElementsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>):
				Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>> = GlobalScope.promise {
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
			val result = healthElementBasicApi.inGroup.purgeHealthElementsByIds(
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

		override fun deleteHealthElement(healthElement: GroupScopedJs<HealthElementJs>, options: dynamic):
				Promise<GroupScopedJs<StoredDocumentIdentifierJs>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val healthElementConverted: GroupScoped<HealthElement> = groupScoped_fromJs(
					healthElement,
					{ x1: HealthElementJs ->
						healthElement_fromJs(x1)
					},
				)
				val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
						convertingOptionOrDefaultNullable(
					_options,
					"notificationMode",
					null
				) { notificationMode: String? ->
					notificationMode?.let { nonNull1 ->
						AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
					}
				}
				val result = healthElementBasicApi.inGroup.deleteHealthElement(
					healthElementConverted,
					notificationModeConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: StoredDocumentIdentifier ->
						storedDocumentIdentifier_toJs(x1)
					},
				)
			}
		}

		override fun deleteHealthElements(healthElements: Array<GroupScopedJs<HealthElementJs>>,
				options: dynamic): Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val healthElementsConverted: List<GroupScoped<HealthElement>> = arrayToList(
					healthElements,
					"healthElements",
					{ x1: GroupScopedJs<HealthElementJs> ->
						groupScoped_fromJs(
							x1,
							{ x2: HealthElementJs ->
								healthElement_fromJs(x2)
							},
						)
					},
				)
				val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
						convertingOptionOrDefaultNullable(
					_options,
					"notificationMode",
					null
				) { notificationMode: String? ->
					notificationMode?.let { nonNull1 ->
						AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
					}
				}
				val result = healthElementBasicApi.inGroup.deleteHealthElements(
					healthElementsConverted,
					notificationModeConverted,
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
		}

		override fun purgeHealthElement(healthElement: GroupScopedJs<HealthElementJs>): Promise<Unit> =
				GlobalScope.promise {
			val healthElementConverted: GroupScoped<HealthElement> = groupScoped_fromJs(
				healthElement,
				{ x1: HealthElementJs ->
					healthElement_fromJs(x1)
				},
			)
			healthElementBasicApi.inGroup.purgeHealthElement(
				healthElementConverted,
			)

		}

		override fun purgeHealthElements(healthElements: Array<GroupScopedJs<HealthElementJs>>):
				Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>> = GlobalScope.promise {
			val healthElementsConverted: List<GroupScoped<HealthElement>> = arrayToList(
				healthElements,
				"healthElements",
				{ x1: GroupScopedJs<HealthElementJs> ->
					groupScoped_fromJs(
						x1,
						{ x2: HealthElementJs ->
							healthElement_fromJs(x2)
						},
					)
				},
			)
			val result = healthElementBasicApi.inGroup.purgeHealthElements(
				healthElementsConverted,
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

		override fun getDataOwnersWithAccessTo(healthElement: GroupScopedJs<HealthElementJs>):
				Promise<EntityAccessInformationJs> = GlobalScope.promise {
			val healthElementConverted: GroupScoped<HealthElement> = groupScoped_fromJs(
				healthElement,
				{ x1: HealthElementJs ->
					healthElement_fromJs(x1)
				},
			)
			val result = healthElementBasicApi.inGroup.getDataOwnersWithAccessTo(
				healthElementConverted,
			)
			entityAccessInformation_toJs(result)
		}

		override fun createHealthElement(entity: GroupScopedJs<EncryptedHealthElementJs>,
				options: dynamic): Promise<GroupScopedJs<EncryptedHealthElementJs>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val entityConverted: GroupScoped<EncryptedHealthElement> = groupScoped_fromJs(
					entity,
					{ x1: EncryptedHealthElementJs ->
						healthElement_fromJs(x1)
					},
				)
				val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
						convertingOptionOrDefaultNullable(
					_options,
					"notificationMode",
					null
				) { notificationMode: String? ->
					notificationMode?.let { nonNull1 ->
						AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
					}
				}
				val result = healthElementBasicApi.inGroup.createHealthElement(
					entityConverted,
					notificationModeConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: EncryptedHealthElement ->
						healthElement_toJs(x1)
					},
				)
			}
		}

		override fun createHealthElements(entities: Array<GroupScopedJs<EncryptedHealthElementJs>>,
				options: dynamic): Promise<Array<GroupScopedJs<EncryptedHealthElementJs>>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val entitiesConverted: List<GroupScoped<EncryptedHealthElement>> = arrayToList(
					entities,
					"entities",
					{ x1: GroupScopedJs<EncryptedHealthElementJs> ->
						groupScoped_fromJs(
							x1,
							{ x2: EncryptedHealthElementJs ->
								healthElement_fromJs(x2)
							},
						)
					},
				)
				val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
						convertingOptionOrDefaultNullable(
					_options,
					"notificationMode",
					null
				) { notificationMode: String? ->
					notificationMode?.let { nonNull1 ->
						AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
					}
				}
				val result = healthElementBasicApi.inGroup.createHealthElements(
					entitiesConverted,
					notificationModeConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<EncryptedHealthElement> ->
						groupScoped_toJs(
							x1,
							{ x2: EncryptedHealthElement ->
								healthElement_toJs(x2)
							},
						)
					},
				)
			}
		}

		override fun undeleteHealthElementById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>,
				options: dynamic): Promise<GroupScopedJs<EncryptedHealthElementJs>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val entityIdConverted: GroupScoped<StoredDocumentIdentifier> = groupScoped_fromJs(
					entityId,
					{ x1: StoredDocumentIdentifierJs ->
						storedDocumentIdentifier_fromJs(x1)
					},
				)
				val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
						convertingOptionOrDefaultNullable(
					_options,
					"notificationMode",
					null
				) { notificationMode: String? ->
					notificationMode?.let { nonNull1 ->
						AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
					}
				}
				val result = healthElementBasicApi.inGroup.undeleteHealthElementById(
					entityIdConverted,
					notificationModeConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: EncryptedHealthElement ->
						healthElement_toJs(x1)
					},
				)
			}
		}

		override
				fun undeleteHealthElementsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>,
				options: dynamic): Promise<Array<GroupScopedJs<EncryptedHealthElementJs>>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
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
				val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
						convertingOptionOrDefaultNullable(
					_options,
					"notificationMode",
					null
				) { notificationMode: String? ->
					notificationMode?.let { nonNull1 ->
						AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
					}
				}
				val result = healthElementBasicApi.inGroup.undeleteHealthElementsByIds(
					entityIdsConverted,
					notificationModeConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<EncryptedHealthElement> ->
						groupScoped_toJs(
							x1,
							{ x2: EncryptedHealthElement ->
								healthElement_toJs(x2)
							},
						)
					},
				)
			}
		}

		override fun undeleteHealthElement(healthElement: GroupScopedJs<HealthElementJs>,
				options: dynamic): Promise<GroupScopedJs<EncryptedHealthElementJs>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val healthElementConverted: GroupScoped<HealthElement> = groupScoped_fromJs(
					healthElement,
					{ x1: HealthElementJs ->
						healthElement_fromJs(x1)
					},
				)
				val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
						convertingOptionOrDefaultNullable(
					_options,
					"notificationMode",
					null
				) { notificationMode: String? ->
					notificationMode?.let { nonNull1 ->
						AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
					}
				}
				val result = healthElementBasicApi.inGroup.undeleteHealthElement(
					healthElementConverted,
					notificationModeConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: EncryptedHealthElement ->
						healthElement_toJs(x1)
					},
				)
			}
		}

		override
				fun undeleteHealthElements(healthElements: Array<GroupScopedJs<EncryptedHealthElementJs>>,
				options: dynamic): Promise<Array<GroupScopedJs<EncryptedHealthElementJs>>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val healthElementsConverted: List<GroupScoped<EncryptedHealthElement>> = arrayToList(
					healthElements,
					"healthElements",
					{ x1: GroupScopedJs<EncryptedHealthElementJs> ->
						groupScoped_fromJs(
							x1,
							{ x2: EncryptedHealthElementJs ->
								healthElement_fromJs(x2)
							},
						)
					},
				)
				val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
						convertingOptionOrDefaultNullable(
					_options,
					"notificationMode",
					null
				) { notificationMode: String? ->
					notificationMode?.let { nonNull1 ->
						AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
					}
				}
				val result = healthElementBasicApi.inGroup.undeleteHealthElements(
					healthElementsConverted,
					notificationModeConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<EncryptedHealthElement> ->
						groupScoped_toJs(
							x1,
							{ x2: EncryptedHealthElement ->
								healthElement_toJs(x2)
							},
						)
					},
				)
			}
		}

		override fun modifyHealthElement(entity: GroupScopedJs<EncryptedHealthElementJs>,
				options: dynamic): Promise<GroupScopedJs<EncryptedHealthElementJs>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val entityConverted: GroupScoped<EncryptedHealthElement> = groupScoped_fromJs(
					entity,
					{ x1: EncryptedHealthElementJs ->
						healthElement_fromJs(x1)
					},
				)
				val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
						convertingOptionOrDefaultNullable(
					_options,
					"notificationMode",
					null
				) { notificationMode: String? ->
					notificationMode?.let { nonNull1 ->
						AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
					}
				}
				val result = healthElementBasicApi.inGroup.modifyHealthElement(
					entityConverted,
					notificationModeConverted,
				)
				groupScoped_toJs(
					result,
					{ x1: EncryptedHealthElement ->
						healthElement_toJs(x1)
					},
				)
			}
		}

		override fun modifyHealthElements(entities: Array<GroupScopedJs<EncryptedHealthElementJs>>,
				options: dynamic): Promise<Array<GroupScopedJs<EncryptedHealthElementJs>>> {
			val _options = options ?: js("{}")
			return GlobalScope.promise {
				val entitiesConverted: List<GroupScoped<EncryptedHealthElement>> = arrayToList(
					entities,
					"entities",
					{ x1: GroupScopedJs<EncryptedHealthElementJs> ->
						groupScoped_fromJs(
							x1,
							{ x2: EncryptedHealthElementJs ->
								healthElement_fromJs(x2)
							},
						)
					},
				)
				val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
						convertingOptionOrDefaultNullable(
					_options,
					"notificationMode",
					null
				) { notificationMode: String? ->
					notificationMode?.let { nonNull1 ->
						AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
					}
				}
				val result = healthElementBasicApi.inGroup.modifyHealthElements(
					entitiesConverted,
					notificationModeConverted,
				)
				listToArray(
					result,
					{ x1: GroupScoped<EncryptedHealthElement> ->
						groupScoped_toJs(
							x1,
							{ x2: EncryptedHealthElement ->
								healthElement_toJs(x2)
							},
						)
					},
				)
			}
		}

		override fun getHealthElement(groupId: String, entityId: String):
				Promise<GroupScopedJs<EncryptedHealthElementJs>?> = GlobalScope.promise {
			val groupIdConverted: String = groupId
			val entityIdConverted: String = entityId
			val result = healthElementBasicApi.inGroup.getHealthElement(
				groupIdConverted,
				entityIdConverted,
			)
			nullToUndefined(
				result?.let { nonNull1 ->
					groupScoped_toJs(
						nonNull1,
						{ x1: EncryptedHealthElement ->
							healthElement_toJs(x1)
						},
					)
				}
			)
		}

		override fun getHealthElements(groupId: String, entityIds: Array<String>):
				Promise<Array<GroupScopedJs<EncryptedHealthElementJs>>> = GlobalScope.promise {
			val groupIdConverted: String = groupId
			val entityIdsConverted: List<String> = arrayToList(
				entityIds,
				"entityIds",
				{ x1: String ->
					x1
				},
			)
			val result = healthElementBasicApi.inGroup.getHealthElements(
				groupIdConverted,
				entityIdsConverted,
			)
			listToArray(
				result,
				{ x1: GroupScoped<EncryptedHealthElement> ->
					groupScoped_toJs(
						x1,
						{ x2: EncryptedHealthElement ->
							healthElement_toJs(x2)
						},
					)
				},
			)
		}
	}

	override fun matchHealthElementsBy(filter: BaseFilterOptionsJs<HealthElementJs>):
			Promise<Array<String>> = GlobalScope.promise {
		val filterConverted: BaseFilterOptions<HealthElement> = baseFilterOptions_fromJs(filter)
		val result = healthElementBasicApi.matchHealthElementsBy(
			filterConverted,
		)
		listToArray(
			result,
			{ x1: String ->
				x1
			},
		)
	}

	override fun matchHealthElementsBySorted(filter: BaseSortableFilterOptionsJs<HealthElementJs>):
			Promise<Array<String>> = GlobalScope.promise {
		val filterConverted: BaseSortableFilterOptions<HealthElement> =
				baseSortableFilterOptions_fromJs(filter)
		val result = healthElementBasicApi.matchHealthElementsBySorted(
			filterConverted,
		)
		listToArray(
			result,
			{ x1: String ->
				x1
			},
		)
	}

	override fun filterHealthElementsBy(filter: BaseFilterOptionsJs<HealthElementJs>):
			Promise<PaginatedListIteratorJs<EncryptedHealthElementJs>> = GlobalScope.promise {
		val filterConverted: BaseFilterOptions<HealthElement> = baseFilterOptions_fromJs(filter)
		val result = healthElementBasicApi.filterHealthElementsBy(
			filterConverted,
		)
		paginatedListIterator_toJs(
			result,
			{ x1: EncryptedHealthElement ->
				healthElement_toJs(x1)
			},
		)
	}

	override fun filterHealthElementsBySorted(filter: BaseSortableFilterOptionsJs<HealthElementJs>):
			Promise<PaginatedListIteratorJs<EncryptedHealthElementJs>> = GlobalScope.promise {
		val filterConverted: BaseSortableFilterOptions<HealthElement> =
				baseSortableFilterOptions_fromJs(filter)
		val result = healthElementBasicApi.filterHealthElementsBySorted(
			filterConverted,
		)
		paginatedListIterator_toJs(
			result,
			{ x1: EncryptedHealthElement ->
				healthElement_toJs(x1)
			},
		)
	}

	override fun deleteHealthElementById(
		entityId: String,
		rev: String,
		options: dynamic,
	): Promise<StoredDocumentIdentifierJs> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val entityIdConverted: String = entityId
			val revConverted: String = rev
			val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
					convertingOptionOrDefaultNullable(
				_options,
				"notificationMode",
				null
			) { notificationMode: String? ->
				notificationMode?.let { nonNull1 ->
					AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
				}
			}
			val result = healthElementBasicApi.deleteHealthElementById(
				entityIdConverted,
				revConverted,
				notificationModeConverted,
			)
			storedDocumentIdentifier_toJs(result)
		}
	}

	override fun deleteHealthElementsByIds(entityIds: Array<StoredDocumentIdentifierJs>,
			options: dynamic): Promise<Array<StoredDocumentIdentifierJs>> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val entityIdsConverted: List<StoredDocumentIdentifier> = arrayToList(
				entityIds,
				"entityIds",
				{ x1: StoredDocumentIdentifierJs ->
					storedDocumentIdentifier_fromJs(x1)
				},
			)
			val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
					convertingOptionOrDefaultNullable(
				_options,
				"notificationMode",
				null
			) { notificationMode: String? ->
				notificationMode?.let { nonNull1 ->
					AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
				}
			}
			val result = healthElementBasicApi.deleteHealthElementsByIds(
				entityIdsConverted,
				notificationModeConverted,
			)
			listToArray(
				result,
				{ x1: StoredDocumentIdentifier ->
					storedDocumentIdentifier_toJs(x1)
				},
			)
		}
	}

	override fun purgeHealthElementById(id: String, rev: String): Promise<Unit> = GlobalScope.promise {
		val idConverted: String = id
		val revConverted: String = rev
		healthElementBasicApi.purgeHealthElementById(
			idConverted,
			revConverted,
		)

	}

	override fun purgeHealthElementsByIds(entityIds: Array<StoredDocumentIdentifierJs>):
			Promise<Array<StoredDocumentIdentifierJs>> = GlobalScope.promise {
		val entityIdsConverted: List<StoredDocumentIdentifier> = arrayToList(
			entityIds,
			"entityIds",
			{ x1: StoredDocumentIdentifierJs ->
				storedDocumentIdentifier_fromJs(x1)
			},
		)
		val result = healthElementBasicApi.purgeHealthElementsByIds(
			entityIdsConverted,
		)
		listToArray(
			result,
			{ x1: StoredDocumentIdentifier ->
				storedDocumentIdentifier_toJs(x1)
			},
		)
	}

	override fun deleteHealthElement(healthElement: HealthElementJs, options: dynamic):
			Promise<StoredDocumentIdentifierJs> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val healthElementConverted: HealthElement = healthElement_fromJs(healthElement)
			val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
					convertingOptionOrDefaultNullable(
				_options,
				"notificationMode",
				null
			) { notificationMode: String? ->
				notificationMode?.let { nonNull1 ->
					AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
				}
			}
			val result = healthElementBasicApi.deleteHealthElement(
				healthElementConverted,
				notificationModeConverted,
			)
			storedDocumentIdentifier_toJs(result)
		}
	}

	override fun deleteHealthElements(healthElements: Array<HealthElementJs>, options: dynamic):
			Promise<Array<StoredDocumentIdentifierJs>> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val healthElementsConverted: List<HealthElement> = arrayToList(
				healthElements,
				"healthElements",
				{ x1: HealthElementJs ->
					healthElement_fromJs(x1)
				},
			)
			val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
					convertingOptionOrDefaultNullable(
				_options,
				"notificationMode",
				null
			) { notificationMode: String? ->
				notificationMode?.let { nonNull1 ->
					AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
				}
			}
			val result = healthElementBasicApi.deleteHealthElements(
				healthElementsConverted,
				notificationModeConverted,
			)
			listToArray(
				result,
				{ x1: StoredDocumentIdentifier ->
					storedDocumentIdentifier_toJs(x1)
				},
			)
		}
	}

	override fun purgeHealthElement(healthElement: HealthElementJs): Promise<Unit> =
			GlobalScope.promise {
		val healthElementConverted: HealthElement = healthElement_fromJs(healthElement)
		healthElementBasicApi.purgeHealthElement(
			healthElementConverted,
		)

	}

	override fun purgeHealthElements(healthElements: Array<HealthElementJs>):
			Promise<Array<StoredDocumentIdentifierJs>> = GlobalScope.promise {
		val healthElementsConverted: List<HealthElement> = arrayToList(
			healthElements,
			"healthElements",
			{ x1: HealthElementJs ->
				healthElement_fromJs(x1)
			},
		)
		val result = healthElementBasicApi.purgeHealthElements(
			healthElementsConverted,
		)
		listToArray(
			result,
			{ x1: StoredDocumentIdentifier ->
				storedDocumentIdentifier_toJs(x1)
			},
		)
	}

	override fun getDataOwnersWithAccessTo(healthElement: HealthElementJs):
			Promise<EntityAccessInformationJs> = GlobalScope.promise {
		val healthElementConverted: HealthElement = healthElement_fromJs(healthElement)
		val result = healthElementBasicApi.getDataOwnersWithAccessTo(
			healthElementConverted,
		)
		entityAccessInformation_toJs(result)
	}

	override fun createHealthElement(entity: EncryptedHealthElementJs, options: dynamic):
			Promise<EncryptedHealthElementJs> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val entityConverted: EncryptedHealthElement = healthElement_fromJs(entity)
			val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
					convertingOptionOrDefaultNullable(
				_options,
				"notificationMode",
				null
			) { notificationMode: String? ->
				notificationMode?.let { nonNull1 ->
					AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
				}
			}
			val result = healthElementBasicApi.createHealthElement(
				entityConverted,
				notificationModeConverted,
			)
			healthElement_toJs(result)
		}
	}

	override fun createHealthElements(entities: Array<EncryptedHealthElementJs>, options: dynamic):
			Promise<Array<EncryptedHealthElementJs>> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val entitiesConverted: List<EncryptedHealthElement> = arrayToList(
				entities,
				"entities",
				{ x1: EncryptedHealthElementJs ->
					healthElement_fromJs(x1)
				},
			)
			val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
					convertingOptionOrDefaultNullable(
				_options,
				"notificationMode",
				null
			) { notificationMode: String? ->
				notificationMode?.let { nonNull1 ->
					AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
				}
			}
			val result = healthElementBasicApi.createHealthElements(
				entitiesConverted,
				notificationModeConverted,
			)
			listToArray(
				result,
				{ x1: EncryptedHealthElement ->
					healthElement_toJs(x1)
				},
			)
		}
	}

	override fun undeleteHealthElementById(
		id: String,
		rev: String,
		options: dynamic,
	): Promise<EncryptedHealthElementJs> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val idConverted: String = id
			val revConverted: String = rev
			val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
					convertingOptionOrDefaultNullable(
				_options,
				"notificationMode",
				null
			) { notificationMode: String? ->
				notificationMode?.let { nonNull1 ->
					AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
				}
			}
			val result = healthElementBasicApi.undeleteHealthElementById(
				idConverted,
				revConverted,
				notificationModeConverted,
			)
			healthElement_toJs(result)
		}
	}

	override fun undeleteHealthElementsByIds(entityIds: Array<StoredDocumentIdentifierJs>,
			options: dynamic): Promise<Array<EncryptedHealthElementJs>> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val entityIdsConverted: List<StoredDocumentIdentifier> = arrayToList(
				entityIds,
				"entityIds",
				{ x1: StoredDocumentIdentifierJs ->
					storedDocumentIdentifier_fromJs(x1)
				},
			)
			val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
					convertingOptionOrDefaultNullable(
				_options,
				"notificationMode",
				null
			) { notificationMode: String? ->
				notificationMode?.let { nonNull1 ->
					AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
				}
			}
			val result = healthElementBasicApi.undeleteHealthElementsByIds(
				entityIdsConverted,
				notificationModeConverted,
			)
			listToArray(
				result,
				{ x1: EncryptedHealthElement ->
					healthElement_toJs(x1)
				},
			)
		}
	}

	override fun undeleteHealthElement(healthElement: HealthElementJs, options: dynamic):
			Promise<EncryptedHealthElementJs> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val healthElementConverted: HealthElement = healthElement_fromJs(healthElement)
			val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
					convertingOptionOrDefaultNullable(
				_options,
				"notificationMode",
				null
			) { notificationMode: String? ->
				notificationMode?.let { nonNull1 ->
					AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
				}
			}
			val result = healthElementBasicApi.undeleteHealthElement(
				healthElementConverted,
				notificationModeConverted,
			)
			healthElement_toJs(result)
		}
	}

	override fun undeleteHealthElements(healthElements: Array<HealthElementJs>, options: dynamic):
			Promise<Array<EncryptedHealthElementJs>> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val healthElementsConverted: List<HealthElement> = arrayToList(
				healthElements,
				"healthElements",
				{ x1: HealthElementJs ->
					healthElement_fromJs(x1)
				},
			)
			val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
					convertingOptionOrDefaultNullable(
				_options,
				"notificationMode",
				null
			) { notificationMode: String? ->
				notificationMode?.let { nonNull1 ->
					AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
				}
			}
			val result = healthElementBasicApi.undeleteHealthElements(
				healthElementsConverted,
				notificationModeConverted,
			)
			listToArray(
				result,
				{ x1: EncryptedHealthElement ->
					healthElement_toJs(x1)
				},
			)
		}
	}

	override fun modifyHealthElement(entity: EncryptedHealthElementJs, options: dynamic):
			Promise<EncryptedHealthElementJs> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val entityConverted: EncryptedHealthElement = healthElement_fromJs(entity)
			val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
					convertingOptionOrDefaultNullable(
				_options,
				"notificationMode",
				null
			) { notificationMode: String? ->
				notificationMode?.let { nonNull1 ->
					AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
				}
			}
			val result = healthElementBasicApi.modifyHealthElement(
				entityConverted,
				notificationModeConverted,
			)
			healthElement_toJs(result)
		}
	}

	override fun modifyHealthElements(entities: Array<EncryptedHealthElementJs>, options: dynamic):
			Promise<Array<EncryptedHealthElementJs>> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val entitiesConverted: List<EncryptedHealthElement> = arrayToList(
				entities,
				"entities",
				{ x1: EncryptedHealthElementJs ->
					healthElement_fromJs(x1)
				},
			)
			val notificationModeConverted: AnonymousDataOwnerNotificationMode? =
					convertingOptionOrDefaultNullable(
				_options,
				"notificationMode",
				null
			) { notificationMode: String? ->
				notificationMode?.let { nonNull1 ->
					AnonymousDataOwnerNotificationMode.valueOf(nonNull1)
				}
			}
			val result = healthElementBasicApi.modifyHealthElements(
				entitiesConverted,
				notificationModeConverted,
			)
			listToArray(
				result,
				{ x1: EncryptedHealthElement ->
					healthElement_toJs(x1)
				},
			)
		}
	}

	override fun getHealthElement(entityId: String): Promise<EncryptedHealthElementJs?> =
			GlobalScope.promise {
		val entityIdConverted: String = entityId
		val result = healthElementBasicApi.getHealthElement(
			entityIdConverted,
		)
		nullToUndefined(
			result?.let { nonNull1 ->
				healthElement_toJs(nonNull1)
			}
		)
	}

	override fun getHealthElements(entityIds: Array<String>): Promise<Array<EncryptedHealthElementJs>>
			= GlobalScope.promise {
		val entityIdsConverted: List<String> = arrayToList(
			entityIds,
			"entityIds",
			{ x1: String ->
				x1
			},
		)
		val result = healthElementBasicApi.getHealthElements(
			entityIdsConverted,
		)
		listToArray(
			result,
			{ x1: EncryptedHealthElement ->
				healthElement_toJs(x1)
			},
		)
	}

	override fun subscribeToEvents(
		events: Array<String>,
		filter: BaseFilterOptionsJs<HealthElementJs>,
		options: dynamic,
	): Promise<EntitySubscriptionJs<EncryptedHealthElementJs>> {
		val _options = options ?: js("{}")
		return GlobalScope.promise {
			val eventsConverted: Set<SubscriptionEventType> = arrayToSet(
				events,
				"events",
				{ x1: String ->
					SubscriptionEventType.valueOf(x1)
				},
			)
			val filterConverted: BaseFilterOptions<HealthElement> = baseFilterOptions_fromJs(filter)
			val subscriptionConfigConverted: EntitySubscriptionConfiguration? =
					convertingOptionOrDefaultNullable(
				_options,
				"subscriptionConfig",
				null
			) { subscriptionConfig: EntitySubscriptionConfigurationJs? ->
				subscriptionConfig?.let { nonNull1 ->
					entitySubscriptionConfiguration_fromJs(nonNull1)
				}
			}
			val result = healthElementBasicApi.subscribeToEvents(
				eventsConverted,
				filterConverted,
				subscriptionConfigConverted,
			)
			entitySubscription_toJs(
				result,
				{ x1: EncryptedHealthElement ->
					healthElement_toJs(x1)
				},
			)
		}
	}
}
