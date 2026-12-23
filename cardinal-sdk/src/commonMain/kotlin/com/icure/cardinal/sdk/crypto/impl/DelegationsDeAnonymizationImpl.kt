package com.icure.cardinal.sdk.crypto.impl

import com.icure.cardinal.sdk.api.raw.RawSecureDelegationKeyMapApi
import com.icure.cardinal.sdk.crypto.AccessControlKeysHeadersProvider
import com.icure.cardinal.sdk.crypto.BaseSecurityMetadataDecryptor
import com.icure.cardinal.sdk.crypto.DelegationsDeAnonymization
import com.icure.cardinal.sdk.crypto.EntityEncryptionService
import com.icure.cardinal.sdk.crypto.JsonEncryptionService
import com.icure.cardinal.sdk.crypto.UserEncryptionKeysManager
import com.icure.cardinal.sdk.crypto.entities.EntityAccessInformation
import com.icure.cardinal.sdk.crypto.entities.EntityWithEncryptionMetadataTypeName
import com.icure.cardinal.sdk.crypto.entities.SdkBoundGroup
import com.icure.cardinal.sdk.crypto.entities.SecretIdShareOptions
import com.icure.cardinal.sdk.crypto.entities.SecureDelegationMembersDetails
import com.icure.cardinal.sdk.crypto.entities.ShareMetadataBehaviour
import com.icure.cardinal.sdk.crypto.entities.SimpleDelegateShareOptionsImpl
import com.icure.cardinal.sdk.crypto.entities.resolve
import com.icure.cardinal.sdk.model.DecryptedSecureDelegationKeyMap
import com.icure.cardinal.sdk.model.EncryptedSecureDelegationKeyMap
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.model.ListOfIds
import com.icure.cardinal.sdk.model.SecureDelegationKeyMap
import com.icure.cardinal.sdk.model.base.HasEncryptionMetadata
import com.icure.cardinal.sdk.model.embed.AccessLevel
import com.icure.cardinal.sdk.model.extensions.toDefaultDelegateOptions
import com.icure.cardinal.sdk.model.requests.RequestedPermission
import com.icure.cardinal.sdk.model.specializations.SecureDelegationKeyString
import com.icure.cardinal.sdk.model.specializations.encodeAsAccessControlHeaders
import com.icure.cardinal.sdk.utils.Serialization
import com.icure.cardinal.sdk.utils.SynchronisedLruCache
import com.icure.cardinal.sdk.utils.ensure
import com.icure.cardinal.sdk.utils.getLogger
import com.icure.kryptom.crypto.CryptoService
import com.icure.utils.InternalIcureApi
import kotlinx.serialization.json.decodeFromJsonElement

@InternalIcureApi
class DelegationsDeAnonymizationImpl(
	private val securityMetadataDecryptor: BaseSecurityMetadataDecryptor,
	private val delegationKeyMapsApi: RawSecureDelegationKeyMapApi,
	private val accessControlKeysHeadersProvider: AccessControlKeysHeadersProvider,
	private val entity: EntityEncryptionService,
	private val crypto: CryptoService,
	private val boundGroup: SdkBoundGroup?,
	private val encryptionKeys: UserEncryptionKeysManager
) : DelegationsDeAnonymization {
	companion object {
		private val log = getLogger("DelegationsDeAnonymization")

		private val delegationKeyMapFieldsToEncrypt =
			JsonEncryptionService.parseEncryptedFields(setOf("delegate", "delegator"), "SecureDelegationKeyMap.")

		private const val DELEGATION_MEMBERS_CACHE_SIZE = 10_000
	}

	/**
	 * Members of a delegation as decrypted from a [SecureDelegationKeyMap], as references relative to the group of the
	 * entity.
	 */
	private data class DelegationKeyMembers(
		val delegator: String?,
		val delegate: String?,
	)

	/**
	 * Members of delegations resolved through secure delegation key maps, by group (resolved) and delegation key.
	 * The members of a delegation never change, so the cache doesn't need to expire. It only contains fully resolved
	 * members: de-anonymization info could be created or shared with the current data owner at any time, so a missing
	 * or incomplete key map isn't cached.
	 */
	private val delegationMembersCache = SynchronisedLruCache<Pair<String?, String>, DelegationKeyMembers>(DELEGATION_MEMBERS_CACHE_SIZE)

	override suspend fun clearCache() {
		delegationMembersCache.clear()
	}

	override suspend fun createOrUpdateDeAnonymizationInfo(
		entityGroupId: String?,
		entity: HasEncryptionMetadata,
		entityType: EntityWithEncryptionMetadataTypeName,
		shareWithDataOwners: Set<EntityReferenceInGroup>
	) {
		val normalizedDataOwners = shareWithDataOwners.mapTo(mutableSetOf()) { it.normalized(boundGroup) }
		require(normalizedDataOwners.size == shareWithDataOwners.size) {
			"Duplicate delegate data owners for request in-group following normalization"
		}
		val delegationDetails = securityMetadataDecryptor.getSecureDelegationMemberDetails(entityGroupId, entity, entityType)
		val delegationsForDeanonInfoSharing = delegationDetails.filter { (_, delegation) ->
			// Drop fully explicit ones: they don't need de-anonymization info
			!delegation.fullyExplicit
		}
		// A subset of delegations for which deanon info is relevant AND for which we can also create new info if there is existing that we can share.
		val delegationsForNewDeanonInfoCreation = delegationsForDeanonInfoSharing.filter { (_, delegation) ->
			// Drop those for which we don't have the full information needed for the creation of new data.
			delegation.delegate != null && delegation.delegator != null && delegation.accessControlSecret != null
		}
		val existingDelegationsMap = getDecryptedSecureDelegationKeyMaps(
			entityGroupId,
			delegationsForDeanonInfoSharing.map { it.key.s }.toSet(),
			entityType
		)
		existingDelegationsMap.forEach { delMapToShare ->
			ensureDelegationKeyMapSharedWith(entityGroupId, entityType, delMapToShare, normalizedDataOwners)
		}
		val existingDelegationsMapKeys = existingDelegationsMap.mapTo(mutableSetOf()) { it.delegationKey }
		delegationsForNewDeanonInfoCreation.filter { (k, _) -> k.s !in existingDelegationsMapKeys }.forEach { (k, v) ->
			createSecureDelegationKeyMap(entityGroupId, entityType, k.s, v, normalizedDataOwners)
		}
	}

	override suspend fun getDataOwnersWithAccessTo(
		entityGroupId: String?,
		entity: HasEncryptionMetadata,
		entityType: EntityWithEncryptionMetadataTypeName
	): EntityAccessInformation =
		getDataOwnersWithAccessToMany(entityGroupId, listOf(entity), entityType).getValue(entity.id)

	override suspend fun getDataOwnersWithAccessToMany(
		entityGroupId: String?,
		entities: Collection<HasEncryptionMetadata>,
		entityType: EntityWithEncryptionMetadataTypeName
	): Map<String, EntityAccessInformation> {
		val secureDelegationDetailsByEntity = entities.associate { entity ->
			entity.id to securityMetadataDecryptor.getSecureDelegationMemberDetails(entityGroupId, entity, entityType)
		}
		// Retrieve the members of the delegations with unknown members of all entities at once
		val delegationKeyMembers = getDelegationKeyMembers(
			entityGroupId,
			secureDelegationDetailsByEntity.values.flatMapTo(mutableSetOf()) { details ->
				details.mapNotNull { (canonicalKey, delegation) ->
					canonicalKey.s.takeIf { delegation.delegate == null || delegation.delegator == null }
				}
			},
			entityType
		)
		return entities.associate { entity ->
			entity.id to getDataOwnersWithAccessToSecureDelegations(
				entityGroupId,
				secureDelegationDetailsByEntity.getValue(entity.id),
				delegationKeyMembers
			).merge(
				EntityAccessInformation(
					permissionsByDataOwnerId = entity.delegations.keys.associate {
						EntityReferenceInGroup(it, null) to AccessLevel.Write
					},
					hasUnknownAnonymousDataOwners = false
				)
			)
		}
	}

	private fun getDataOwnersWithAccessToSecureDelegations(
		entityGroupId: String?,
		secureDelegationDetails: Map<SecureDelegationKeyString, SecureDelegationMembersDetails>,
		secureDelegationKeyMapsByDelegationKey: Map<String, DelegationKeyMembers>,
	): EntityAccessInformation {
		val secureDelegationWithUnknownMembers =
			secureDelegationDetails.entries.mapNotNull { (canonicalKey, delegation) ->
				if (delegation.delegate == null || delegation.delegator == null)
					canonicalKey to delegation
				else
					null
			}.toMap()
		val permissionsByDataOwnerId = EntityAccessInformation.buildPermissionsMap(
			secureDelegationDetails.values.flatMap { d ->
				listOfNotNull(
					d.delegate?.let { it to d.accessLevel },
					d.delegator?.let { it to d.accessLevel }
				)
			} + secureDelegationWithUnknownMembers.flatMap { (k, v) ->
				val keyMap = secureDelegationKeyMapsByDelegationKey[k.s]
				listOfNotNull(
					keyMap?.delegate?.let {
						EntityReferenceInGroup.parse(it, entityGroupId, boundGroup) to v.accessLevel
					},
					keyMap?.delegator?.let {
						EntityReferenceInGroup.parse(it, entityGroupId, boundGroup) to v.accessLevel
					}
				)
			}
		)
		val hasUnknownAnonymousDataOwners = secureDelegationWithUnknownMembers.keys.any { k ->
			secureDelegationKeyMapsByDelegationKey[k.s]?.takeIf {
				it.delegator != null && it.delegate != null
			} == null
		}
		return EntityAccessInformation(permissionsByDataOwnerId, hasUnknownAnonymousDataOwners)
	}

	private suspend fun getDelegationKeyMembers(
		entityGroupId: String?,
		delegationKeys: Set<String>,
		entityType: EntityWithEncryptionMetadataTypeName
	): Map<String, DelegationKeyMembers> {
		if (delegationKeys.isEmpty()) return emptyMap()
		val resolvedGroup = boundGroup.resolve(entityGroupId)
		val cached = delegationMembersCache.getMany(delegationKeys.map { resolvedGroup to it }).mapKeys { it.key.second }
		val missingKeys = delegationKeys - cached.keys
		val retrieved = getDecryptedSecureDelegationKeyMaps(entityGroupId, missingKeys, entityType).associate {
			it.delegationKey to DelegationKeyMembers(delegator = it.delegator, delegate = it.delegate)
		}
		delegationMembersCache.setMany(
			retrieved.mapNotNull { (key, members) ->
				if (members.delegator != null && members.delegate != null) Pair(resolvedGroup to key, members) else null
			}
		)
		return cached + retrieved
	}

	private suspend fun getDecryptedSecureDelegationKeyMaps(
		entityGroupId: String?,
		delegationIds: Set<String>,
		entityType: EntityWithEncryptionMetadataTypeName
	): List<DecryptedSecureDelegationKeyMap> =
		if (delegationIds.isNotEmpty()) {
			val accessControlKeys = accessControlKeysHeadersProvider.getAccessControlKeysHeadersFor(entityGroupId, entityType)
			val ids = ListOfIds(delegationIds.toList())
			val resolvedGroup = boundGroup.resolve(entityGroupId)
			val encryptedMaps = (
				if (resolvedGroup != null)
					delegationKeyMapsApi.findByDelegationKeys(
						delegationKeys = ids,
						groupId = resolvedGroup,
						accessControlKeysHeaderValues = accessControlKeys
					)
				else
					delegationKeyMapsApi.findByDelegationKeys(
						delegationKeys = ids,
						accessControlKeysHeaderValues = accessControlKeys
					)
			).successBody()
			entity.tryDecryptEntities(
				entityGroupId,
				encryptedMaps,
				entityType,
				EncryptedSecureDelegationKeyMap.serializer(),
			) {
				Serialization.json.decodeFromJsonElement<DecryptedSecureDelegationKeyMap>(it)
			}.filterIsInstance<DecryptedSecureDelegationKeyMap>()
		} else emptyList()

	// Important: to avoid potentially leaking links between entities of different types the key map calculates the secure delegation keys using the
	// same entity type as the delegation key for which they are mapping information.
	private suspend fun ensureDelegationKeyMapSharedWith(
		entityGroupId: String?,
		entityType: EntityWithEncryptionMetadataTypeName,
		keyMap: SecureDelegationKeyMap,
		delegates: Set<EntityReferenceInGroup>
	) {
		ensure(keyMap.delegator != null && keyMap.delegate != null) { "Key map is missing delegator or delegate info." }
		val dataOwnersWithAccessToMapThroughDelegation =
			securityMetadataDecryptor.getSecureDelegationMemberDetails(entityGroupId, keyMap, entityType)
				.flatMap { (_, v) -> listOfNotNull(v.delegate, v.delegator) }
		// Delegator and delegate got access to the entity when it was first created: no need to share with them ever.
		val dataOwnersWithAccessToMap = setOfNotNull(
			keyMap.delegate?.let { EntityReferenceInGroup.parse(it, entityGroupId, boundGroup) },
			keyMap.delegator?.let { EntityReferenceInGroup.parse(it, entityGroupId, boundGroup) },
			*dataOwnersWithAccessToMapThroughDelegation.toTypedArray()
		)
		val dataOwnersNeedingShare = delegates.filter { it !in dataOwnersWithAccessToMap }
		val accessControlKeysHeaders = accessControlKeysHeadersProvider.getAccessControlKeysHeadersFor(entityGroupId, entityType)
		val resolvedGroup = boundGroup.resolve(entityGroupId)
		if (dataOwnersNeedingShare.isNotEmpty()) {
			entity.simpleShareOrUpdateEncryptedEntityMetadata(
				entityGroupId,
				keyMap,
				entityType,
				dataOwnersNeedingShare.associateWith {
					SimpleDelegateShareOptionsImpl(
						shareSecretIds = SecretIdShareOptions.UseExactly(emptySet(), false),
						shareEncryptionKey = ShareMetadataBehaviour.Required,
						shareOwningEntityIds = ShareMetadataBehaviour.Never,
						requestedPermissions = RequestedPermission.FullRead
					)
				},
				true,
				{ id ->
					getDecryptedSecureDelegationKeyMaps(
						resolvedGroup,
						setOf(keyMap.delegationKey),
						entityType
					).first { it.id == id }
				},
				if (resolvedGroup != null) {
					{
						delegationKeyMapsApi.bulkShare(
							request = it,
							groupId = resolvedGroup,
							accessControlKeysHeaderValues = accessControlKeysHeaders
						).successBody()
					}
				} else {
					{
						delegationKeyMapsApi.bulkShare(
							request = it,
							accessControlKeysHeaderValues = accessControlKeysHeaders
						).successBody()
					}
				}
			).updatedEntityOrThrow()
		}
	}

	// Important: to avoid potentially leaking links between entities of different types the key map calculates the secure delegation keys using the
	// same entity type as the delegation key for which they are mapping information.
	private suspend fun createSecureDelegationKeyMap(
		entityGroupId: String?,
		entityType: EntityWithEncryptionMetadataTypeName,
		delegationKey: String,
		delegationMembersDetails: SecureDelegationMembersDetails,
		delegates: Set<EntityReferenceInGroup>
	) {
		ensure(
			delegationMembersDetails.delegate != null
				&& delegationMembersDetails.delegator != null
				&& delegationMembersDetails.accessControlSecret != null
		) {
			"Delegation members details are missing delegate, delegator or access control secret info."
		}
		val delegatorReference = EntityReferenceInGroup(encryptionKeys.delegatorActorId(), null)
		val initialDelegates = setOf(
			delegationMembersDetails.delegate,
			delegationMembersDetails.delegator,
			*delegates.toTypedArray()
		).filter { it != delegatorReference }
		val resolvedGroup = boundGroup.resolve(entityGroupId)
		val initialMapInfo = entity.entityWithInitializedEncryptedMetadata(
			entityGroupId = resolvedGroup,
			entity = DecryptedSecureDelegationKeyMap(
				id = crypto.strongRandom.randomUUID(),
				delegate = delegationMembersDetails.delegate.asReferenceStringInGroup(entityGroupId, boundGroup),
				delegator = delegationMembersDetails.delegator.asReferenceStringInGroup(entityGroupId, boundGroup),
				delegationKey = delegationKey
			),
			entityType = entityType,
			owningEntityDetails = null,
			initializeEncryptionKey = true,
			autoDelegations = initialDelegates.associateWith { AccessLevel.Read }.mapValues { it.value.toDefaultDelegateOptions() }
		)
		val encryptedKeyMap = entity.encryptEntities(
			resolvedGroup,
			listOf(initialMapInfo.updatedEntity),
			entityType,
			DecryptedSecureDelegationKeyMap.serializer(),
			delegationKeyMapFieldsToEncrypt,
		) {
			Serialization.json.decodeFromJsonElement<EncryptedSecureDelegationKeyMap>(it)
		}.first()
		val accessControlKeyHeaders = listOf(delegationMembersDetails.accessControlSecret.toAccessControlKeyStringFor(entityType, crypto)).encodeAsAccessControlHeaders().map { it.s }
		if (resolvedGroup != null) {
			delegationKeyMapsApi.createSecureDelegationKeyMap(
				secureDelegationKeyMap = encryptedKeyMap,
				groupId = resolvedGroup,
				accessControlKeysHeaderValues = accessControlKeyHeaders
			).successBody()
		} else {
			delegationKeyMapsApi.createSecureDelegationKeyMap(
				secureDelegationKeyMap = encryptedKeyMap,
				accessControlKeysHeaderValues = accessControlKeyHeaders
			).successBody()
		}
	}
}
