package com.icure.cardinal.sdk.crypto.impl

import com.icure.cardinal.sdk.api.raw.RawExchangeDataApi
import com.icure.cardinal.sdk.crypto.BaseExchangeDataManager
import com.icure.cardinal.sdk.model.EntityReferenceInGroup
import com.icure.cardinal.sdk.crypto.entities.DecryptionResult
import com.icure.cardinal.sdk.crypto.entities.ExchangeDataWithUnencryptedContent
import com.icure.cardinal.sdk.crypto.entities.RawDecryptedExchangeData
import com.icure.cardinal.sdk.crypto.entities.RsaDecryptionKeysSet
import com.icure.cardinal.sdk.crypto.entities.SdkBoundGroup
import com.icure.cardinal.sdk.crypto.entities.SelfVerifiedKeysSet
import com.icure.cardinal.sdk.crypto.entities.UnencryptedExchangeDataContent
import com.icure.cardinal.sdk.crypto.entities.VerifiedRsaEncryptionKeysSet
import com.icure.cardinal.sdk.crypto.entities.resolve
import com.icure.cardinal.sdk.crypto.entities.toPrivateKeyInfo
import com.icure.cardinal.sdk.model.DataOwnerType
import com.icure.cardinal.sdk.model.ExchangeData
import com.icure.cardinal.sdk.model.ListOfIds
import com.icure.cardinal.sdk.model.requests.BulkExchangeDataPieceCreationRequest
import com.icure.cardinal.sdk.model.requests.ExchangeDataPieceCreationRequest
import com.icure.cardinal.sdk.model.specializations.AccessControlSecret
import com.icure.cardinal.sdk.model.specializations.Base64String
import com.icure.cardinal.sdk.model.specializations.KeypairFingerprintV2String
import com.icure.cardinal.sdk.utils.base64Encode
import com.icure.cardinal.sdk.utils.decode
import com.icure.cardinal.sdk.utils.ensure
import com.icure.cardinal.sdk.utils.ensureNonNull
import com.icure.cardinal.sdk.utils.pagination.exhaustPaginatedRequest
import com.icure.cardinal.sdk.utils.validateResponseContent
import com.icure.kryptom.crypto.AesAlgorithm
import com.icure.kryptom.crypto.AesKey
import com.icure.kryptom.crypto.CryptoService
import com.icure.kryptom.crypto.HmacAlgorithm
import com.icure.kryptom.crypto.HmacKey
import com.icure.kryptom.crypto.PrivateRsaKey
import com.icure.kryptom.crypto.RsaAlgorithm
import com.icure.kryptom.utils.hexToByteArray
import com.icure.kryptom.utils.toHexString
import com.icure.utils.InternalIcureApi
import io.ktor.client.call.body
import io.ktor.http.isSuccess
import io.ktor.utils.io.charsets.Charsets
import io.ktor.utils.io.core.toByteArray
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.toSet
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import com.icure.cardinal.sdk.utils.Serialization
import kotlin.reflect.KProperty1

@InternalIcureApi
class BaseExchangeDataManagerImpl(
	private val raw: RawExchangeDataApi,
	private val cryptoService: CryptoService,
	private val sdkBoundGroup: SdkBoundGroup?
) : BaseExchangeDataManager {
	override suspend fun getAllExchangeDataForDataOwner(dataOwnerId: String, inGroup: String?): List<ExchangeData> {
		val targetReferenceString = EntityReferenceInGroup(dataOwnerId, null)
			.asReferenceStringInGroup(inGroup, sdkBoundGroup)
		return exhaustPaginatedRequest { next ->
			val nextKeys = (
				if (next == null) {
					// Want to get both group and non-group exchange data for current data owner; even a anonymous data
					// owner may create exchange data to simple-type group.
					JsonArray(listOf(JsonNull, JsonPrimitive(dataOwnerId)))
				} else {
					next.startKey
				}
			).toString() // must pass as json to method
			sdkBoundGroup.resolve(inGroup)?.let {
				raw.getExchangeDataByParticipantForRecipients(
					dataOwnerId = targetReferenceString,
					startDocumentId = next?.startKeyDocId,
					groupId = it,
					recipients = nextKeys
				).successBody()
			} ?: raw.getExchangeDataByParticipantForRecipients(
				dataOwnerId = targetReferenceString,
				startDocumentId = next?.startKeyDocId,
				recipients = nextKeys
			).successBody()
		}.toList()
	}

	override suspend fun getDirectLocalParticipantCounterparts(
		dataOwnerId: EntityReferenceInGroup,
		counterpartsTypes: Set<DataOwnerType>,
		ignoreOnEntryForFingerprint: KeypairFingerprintV2String?,
	): Set<String> = exhaustPaginatedRequest { next ->
		val nextKey = if (next == null) {
			null
		} else {
			val parsed = (next.startKey as? JsonPrimitive?)?.takeIf { it.isString }?.content
			validateResponseContent(parsed != null) {
				"Received next key should be an string"
			}
			parsed
		} // must pass as plain string value to method if not null, else must be omitted
		raw.findNonGroupPieceCounterparts(
			dataOwnerId = dataOwnerId.asReferenceStringInGroup(null, sdkBoundGroup),
			counterpartsTypes = counterpartsTypes.joinToString(",") { it.name },
			ignoreOnEntryForFingerprint = ignoreOnEntryForFingerprint?.s,
			startKey = nextKey,
		).successBody()
	}.toSet()

	override suspend fun getExchangeDataForDataOwnerModifiedAfter(
		dataOwnerId: String,
		inGroup: String?,
		since: Long,
	): List<ExchangeData> {
		val targetReferenceString = EntityReferenceInGroup(dataOwnerId, null)
			.asReferenceStringInGroup(inGroup, sdkBoundGroup)
		// Same recipients as getAllExchangeDataForDataOwner: both group and non-group exchange data for the data owner.
		// The recipients (and since) must be the same for every page.
		val recipients = JsonArray(listOf(JsonNull, JsonPrimitive(dataOwnerId))).toString()
		val resolvedGroup = sdkBoundGroup.resolve(inGroup)
		return exhaustPaginatedRequest { next ->
			val startKey = next?.startKey?.let { Serialization.json.encodeToString(JsonElement.serializer(), it) }
			if (resolvedGroup != null) {
				raw.getExchangeDataByParticipantModifiedAfter(
					dataOwnerId = targetReferenceString,
					recipients = recipients,
					since = since,
					startKey = startKey,
					startDocumentId = next?.startKeyDocId,
					groupId = resolvedGroup,
				).successBody()
			} else {
				raw.getExchangeDataByParticipantModifiedAfter(
					dataOwnerId = targetReferenceString,
					recipients = recipients,
					since = since,
					startKey = startKey,
					startDocumentId = next?.startKeyDocId,
				).successBody()
			}
		}.toList()
	}

	override suspend fun getExchangeDataByDelegatorDelegatePair(
		inGroup: String?,
		delegatorReference: EntityReferenceInGroup,
		delegateReference: EntityReferenceInGroup,
		recipients: Set<EntityReferenceInGroup>,
	): List<ExchangeData> {
		val delegatorReferenceString = delegatorReference.asReferenceStringInGroup(inGroup, sdkBoundGroup)
		val delegateReferenceString = delegateReference.asReferenceStringInGroup(inGroup, sdkBoundGroup)
		val resolvedGroup = sdkBoundGroup.resolve(inGroup)
		return exhaustPaginatedRequest { next ->
			val nextRecipients = (
				next?.startKey ?:
					JsonArray(listOf(JsonNull) + recipients.map { JsonPrimitive(it.asReferenceStringInGroup(inGroup, sdkBoundGroup)) })
			).toString()
			resolvedGroup?.let {
				raw.getExchangeDataByDelegatorDelegateForRecipients(
					delegatorId = delegatorReferenceString,
					delegateId = delegateReferenceString,
					groupId = it,
					startDocumentId = next?.startKeyDocId,
					recipients = nextRecipients
				).successBody()
			} ?: raw.getExchangeDataByDelegatorDelegateForRecipients(
				delegatorId = delegatorReferenceString,
				delegateId = delegateReferenceString,
				startDocumentId = next?.startKeyDocId,
				recipients = nextRecipients
			).successBody()
		}.toList()
	}

	@Deprecated("Usages might be incorrect", level = DeprecationLevel.ERROR)
	override suspend fun getExchangeDataByIds(
		inGroup: String?,
		exchangeDataIds: Set<String>
	): List<ExchangeData> = exchangeDataIds.chunked(200).flatMap { chunk ->
		sdkBoundGroup.resolve(inGroup)?.let {
			raw.getExchangeDataByIds(
				exchangeDataIds = ListOfIds(chunk),
				groupId = it
			).successBody()
		} ?: raw.getExchangeDataByIds(
			exchangeDataIds = ListOfIds(chunk),
		).successBody()
	}

	override suspend fun getExchangeDataPiecesByIdsForRecipients(
		inGroup: String?,
		exchangeDataGroupIds: Set<String>,
		recipients: Set<EntityReferenceInGroup>,
	): Map<String, Map<String, ExchangeData>> {
		val res = mutableMapOf<String, MutableMap<String, ExchangeData>>()
		val resolvedGroup = sdkBoundGroup.resolve(inGroup)
		exchangeDataGroupIds.flatMap { exchangeDataGroupId ->
			listOf(exchangeDataGroupId) + recipients.map { recipient ->
				ExchangeData.idForNonDelegatorPiece(
					exchangeDataGroupId = exchangeDataGroupId,
					recipient = recipient.asReferenceStringInGroup(inGroup, sdkBoundGroup),
					cryptoService = cryptoService
				)
			}
		}.chunked(200).forEach { chunk ->
			(
				resolvedGroup?.let {
					raw.getExchangeDataByIds(
						exchangeDataIds = ListOfIds(chunk),
						groupId = it
					).successBody()
					} ?: raw.getExchangeDataByIds(
					exchangeDataIds = ListOfIds(chunk),
				).successBody()
			).forEach {
				val exchangeDataGroupId = ensureNonNull(it.exchangeDataGroupId) {
					"Got exchange data with no group id in getExchangeDataPiecesByIdsForRecipients"
				}
				val recipient = ensureNonNull(it.recipient) {
					"Got exchange data with no recipient in getExchangeDataPiecesByIdsForRecipients"
				}
				res.getOrPut(exchangeDataGroupId) { mutableMapOf() }[recipient] = it
			}
		}
		return res
	}

	override suspend fun updateExchangeDataGroupPieces(
		inGroup: String?,
		requests: List<BaseExchangeDataManager.UpdateExistingExchangeDataGroupPieceRequest>,
	): List<String> {
		if (requests.isEmpty()) return emptyList()
		val requestsDto = requests.map { request ->
			val encryptedExchangeKey = cryptoService.encryptDataWithKeys(
				exportExchangeKey(request.groupUnencryptedContent.exchangeKey),
				request.newPieceEncryptionKeys,
				KeyIdentifierFormat.FingerprintV2
			)
			val encryptedSharedSignatureKey = cryptoService.encryptDataWithKeys(
				exportSharedSignatureKey(request.groupUnencryptedContent.sharedSignatureKey),
				request.newPieceEncryptionKeys,
				KeyIdentifierFormat.FingerprintV2
			)
			val encryptedAccessControlSecret = cryptoService.encryptDataWithKeys(
				exportAccessControlSecret(request.groupUnencryptedContent.accessControlSecret),
				request.newPieceEncryptionKeys,
				KeyIdentifierFormat.FingerprintV2
			)
			request.existingPiece.copy(
				exchangeKey = request.existingPiece.exchangeKey + encryptedExchangeKey,
				sharedSignatureKey = request.existingPiece.sharedSignatureKey + encryptedSharedSignatureKey,
				accessControlSecret = request.existingPiece.accessControlSecret + encryptedAccessControlSecret,
			)
		}
		val res = sdkBoundGroup.resolve(inGroup)?.let {
			raw.modifyExchangeDataInBulk(
				exchangeDatas = requestsDto,
				groupId = it
			)
		} ?: raw.modifyExchangeDataInBulk(
			exchangeDatas = requestsDto,
		)
		return res.successBody().map { it.exchangeDataGroupId!! }
	}

	override suspend fun createPiecesForExistingExchangeDataGroup(
		inGroup: String?,
		requests: List<BaseExchangeDataManager.CreatePieceForExistingExchangeDataGroupRequest>,
	): List<String> {
		if (requests.isEmpty()) return emptyList()
		val fullRequest = requests.map { request ->
			val encryptedExchangeKey = cryptoService.encryptDataWithKeys(
				exportExchangeKey(request.groupUnencryptedContent.exchangeKey),
				request.newPieceEncryptionKeys,
				KeyIdentifierFormat.FingerprintV2
			)
			val encryptedSharedSignatureKey = cryptoService.encryptDataWithKeys(
				exportSharedSignatureKey(request.groupUnencryptedContent.sharedSignatureKey),
				request.newPieceEncryptionKeys,
				KeyIdentifierFormat.FingerprintV2
			)
			val encryptedAccessControlSecret = cryptoService.encryptDataWithKeys(
				exportAccessControlSecret(request.groupUnencryptedContent.accessControlSecret),
				request.newPieceEncryptionKeys,
				KeyIdentifierFormat.FingerprintV2
			)
			BulkExchangeDataPieceCreationRequest(
				exchangeKey = encryptedExchangeKey,
				sharedSignatureKey = encryptedSharedSignatureKey,
				accessControlSecret = encryptedAccessControlSecret,
				sharedSignature = null,
				delegatorSignature = emptyMap(),
				recipient = request.recipientReference.asReferenceStringInGroup(inGroup, sdkBoundGroup),
				exchangeDataGroupId = request.exchangeDataGroupId,
				delegate = request.delegateReferenceString,
				delegator = request.delegatorReferenceString,
			)
		}
		val res = sdkBoundGroup.resolve(inGroup)?.let {
			raw.bulkCreateExchangeDataGroupPieces(
				requests = fullRequest,
				groupId = it
			)
		} ?: raw.bulkCreateExchangeDataGroupPieces(
			requests = fullRequest,
		)
		return res.successBody().map { it.exchangeDataGroupId!! }
	}

	override suspend fun verifyExchangeData(
		data: ExchangeDataWithUnencryptedContent,
		delegatorSignatureKeys: SelfVerifiedKeysSet,
		verifyAsDelegator: String?
	): Boolean {
		if (data.exchangeData.sharedSignature == null) return false
		if (
			verifyAsDelegator != null && (
				data.exchangeData.delegator != verifyAsDelegator
				|| !(verifyDelegatorSignature(data.exchangeData, data.unencryptedContent.sharedSignatureKey, delegatorSignatureKeys))
			)
		) return false
		val sharedSignatureData = bytesToSignForSharedSignature(
			delegator = data.exchangeData.delegator,
			delegate = data.exchangeData.delegate,
			decryptedAccessControlSecret = data.unencryptedContent.accessControlSecret,
			decryptedExchangeKey = data.unencryptedContent.exchangeKey,
			publicKeysFingerprints = (
				data.exchangeData.exchangeKey.keys
					+ data.exchangeData.accessControlSecret.keys
					+ data.exchangeData.sharedSignatureKey.keys
			)
		)
		return cryptoService.hmac.verify(
			signature = data.exchangeData.sharedSignature.decode(),
			data = sharedSignatureData,
			key = data.unencryptedContent.sharedSignatureKey
		)
	}

	override suspend fun tryDecryptAccessControlSecret(
		exchangeData: List<ExchangeData>,
		decryptionKeys: RsaDecryptionKeysSet
	): DecryptionResult<ExchangeData, AccessControlSecret> =
		tryDecryptExchangeData(
			exchangeData,
			decryptionKeys,
			ExchangeData::accessControlSecret,
			::importAccessControlSecret
		)

	override suspend fun tryDecryptExchangeKeys(
		exchangeData: List<ExchangeData>,
		decryptionKeys: RsaDecryptionKeysSet
	): DecryptionResult<ExchangeData, AesKey<AesAlgorithm.CbcWithPkcs7Padding>> =
		tryDecryptExchangeData(
			exchangeData,
			decryptionKeys,
			ExchangeData::exchangeKey,
			::importExchangeKey
		)

	override suspend fun tryDecryptSharedSignatureKeys(
		exchangeData: List<ExchangeData>,
		decryptionKeys: RsaDecryptionKeysSet
	): DecryptionResult<ExchangeData, HmacKey<HmacAlgorithm.HmacSha512>> =
		tryDecryptExchangeData(
			exchangeData,
			decryptionKeys,
			ExchangeData::sharedSignatureKey,
			::importSharedSignatureKey
		)

	override suspend fun tryDecryptExchangeDataContentAndGetVerified(
		exchangeData: ExchangeData,
		decryptionKeys: RsaDecryptionKeysSet,
		delegatorSignatureKeys: SelfVerifiedKeysSet,
		verifyAsDelegator: String?
	): Pair<UnencryptedExchangeDataContent, Boolean>? {
		val decryptedExchangeKeyResult = tryDecryptExchangeKeys(listOf(exchangeData), decryptionKeys)
		val decryptedExchangeKey = decryptedExchangeKeyResult.successfulDecryptions.firstOrNull()
			?: return null

		val decryptedAccessControlSecretResult = tryDecryptAccessControlSecret(listOf(exchangeData), decryptionKeys)
		val decryptedAccessControlSecret = decryptedAccessControlSecretResult.successfulDecryptions.firstOrNull()
			?: throw IllegalStateException("Decryption key could be decrypted but access control secret could not for data $exchangeData")

		val decryptedSharedSignatureKeyResult = tryDecryptSharedSignatureKeys(listOf(exchangeData), decryptionKeys)
		val decryptedSharedSignatureKey = decryptedSharedSignatureKeyResult.successfulDecryptions.firstOrNull()
			?: throw IllegalStateException("Decryption key could be decrypted but shared signature key could not for data $exchangeData")
		val unencryptedContent = UnencryptedExchangeDataContent(
			accessControlSecret = decryptedAccessControlSecret,
			exchangeKey = decryptedExchangeKey,
			sharedSignatureKey = decryptedSharedSignatureKey
		)
		val verified = verifyExchangeData(
			ExchangeDataWithUnencryptedContent(
				exchangeData = exchangeData,
				unencryptedContent = unencryptedContent
			),
			delegatorSignatureKeys,
			verifyAsDelegator
		)
		return Pair(unencryptedContent, verified)
	}

	override suspend fun createExchangeData(
		inGroup: String?,
		delegatorReference: EntityReferenceInGroup,
		delegateReference: EntityReferenceInGroup,
		signatureKeys: SelfVerifiedKeysSet,
		encryptionKeys: VerifiedRsaEncryptionKeysSet,
		exchangeDataId: String?
	): ExchangeDataWithUnencryptedContent {
		ensure (encryptionKeys.isNotEmpty()) {
			"At least one encryption key should have been provided"
		}
		val (exchangeKey, rawExchangeKey) = generateExchangeKey()
		val (sharedSignatureKey, rawSharedSignatureKey) = generateSharedSignatureKey()
		val (accessControlSecret, rawAccessControlSecret) = generateAccessControlSecret()
		val encryptedExchangeKey = cryptoService.encryptDataWithKeys(rawExchangeKey, encryptionKeys, KeyIdentifierFormat.FingerprintV2)
		val encryptedSharedSignatureKey = cryptoService.encryptDataWithKeys(rawSharedSignatureKey, encryptionKeys, KeyIdentifierFormat.FingerprintV2)
		val encryptedAccessControlSecret = cryptoService.encryptDataWithKeys(rawAccessControlSecret, encryptionKeys, KeyIdentifierFormat.FingerprintV2)
		val delegatorReferenceString = delegatorReference.asReferenceStringInGroup(inGroup, sdkBoundGroup)
		val delegateReferenceString = delegateReference.asReferenceStringInGroup(inGroup, sdkBoundGroup)
		val sharedSignature = cryptoService.hmac.sign(
			bytesToSignForSharedSignature(
				delegator = delegatorReferenceString,
				delegate = delegateReferenceString,
				decryptedAccessControlSecret = accessControlSecret,
				decryptedExchangeKey = exchangeKey,
				publicKeysFingerprints = encryptionKeys.allKeys.mapTo(mutableSetOf()) { it.pubSpkiHexString.fingerprintV2() }
			),
			sharedSignatureKey
		).base64Encode()
		val delegatorSignatureBytes = bytesToSignForDelegatorSignature(sharedSignatureKey = sharedSignatureKey)
		val delegatorSignature = signatureKeys.allKeys.associate { keyInfo ->
			keyInfo.pubSpkiHexString.fingerprintV2() to cryptoService.hmac.sign(
				delegatorSignatureBytes,
				selfEncryptionKeyToHmac(keyInfo.key)
			).base64Encode()
		}
		val exchangeData = ExchangeData(
			id = exchangeDataId ?: cryptoService.strongRandom.randomUUID(),
			delegator = delegatorReferenceString,
			delegate = delegateReferenceString,
			exchangeKey = encryptedExchangeKey,
			accessControlSecret = encryptedAccessControlSecret,
			sharedSignatureKey = encryptedSharedSignatureKey,
			sharedSignature = sharedSignature,
			delegatorSignature = delegatorSignature
		)
		val created = (
			sdkBoundGroup.resolve(inGroup)?.let { raw.createExchangeData(exchangeData, it) }
				?: raw.createExchangeData(exchangeData)
		).successBody()
		return ExchangeDataWithUnencryptedContent(
			exchangeData = created,
			unencryptedContent = UnencryptedExchangeDataContent(
				exchangeKey = exchangeKey,
				accessControlSecret = accessControlSecret,
				sharedSignatureKey = sharedSignatureKey
			)
		)
	}

	override suspend fun createSimpleGroupExchangeDataAndGetMasterPiece(
		inGroup: String?,
		delegatorReference: EntityReferenceInGroup,
		delegateReference: EntityReferenceInGroup,
		signatureKeys: SelfVerifiedKeysSet,
		delegatorEncryptionKeys: VerifiedRsaEncryptionKeysSet,
		delegateMembersEncryptionKeys: Map<EntityReferenceInGroup, VerifiedRsaEncryptionKeysSet>,
	): ExchangeDataWithUnencryptedContent {
		ensure (delegatorEncryptionKeys.isNotEmpty()) {
			"At least one encryption key for delegator should have been provided"
		}
		val (exchangeKey, rawExchangeKey) = generateExchangeKey()
		val (sharedSignatureKey, rawSharedSignatureKey) = generateSharedSignatureKey()
		val (accessControlSecret, rawAccessControlSecret) = generateAccessControlSecret()
		val exchangeDataGroupId = cryptoService.strongRandom.randomUUID()
		val delegatorReferenceString = delegatorReference.asReferenceStringInGroup(inGroup, sdkBoundGroup)
		val delegateReferenceString = delegateReference.asReferenceStringInGroup(inGroup, sdkBoundGroup)
		suspend fun makePiece(
			pieceEncryptionKeys: VerifiedRsaEncryptionKeysSet,
			delegatorSignature: Map<KeypairFingerprintV2String, Base64String>,
			sharedSignature: Base64String?,
		): ExchangeDataPieceCreationRequest {
			val encryptedExchangeKey = cryptoService.encryptDataWithKeys(rawExchangeKey, pieceEncryptionKeys, KeyIdentifierFormat.FingerprintV2)
			val encryptedSharedSignatureKey = cryptoService.encryptDataWithKeys(rawSharedSignatureKey, pieceEncryptionKeys, KeyIdentifierFormat.FingerprintV2)
			val encryptedAccessControlSecret = cryptoService.encryptDataWithKeys(rawAccessControlSecret, pieceEncryptionKeys, KeyIdentifierFormat.FingerprintV2)
			return ExchangeDataPieceCreationRequest(
				exchangeKey = encryptedExchangeKey,
				sharedSignatureKey = encryptedSharedSignatureKey,
				accessControlSecret = encryptedAccessControlSecret,
				sharedSignature = sharedSignature,
				delegatorSignature = delegatorSignature,
			)
		}
		val delegatorPiece = run {
			val delegatorSignatureBytes = bytesToSignForDelegatorSignature(sharedSignatureKey = sharedSignatureKey)
			val delegatorSignature = signatureKeys.allKeys.associate { keyInfo ->
				keyInfo.pubSpkiHexString.fingerprintV2() to cryptoService.hmac.sign(
					delegatorSignatureBytes,
					selfEncryptionKeyToHmac(keyInfo.key)
				).base64Encode()
			}
			val sharedSignature = cryptoService.hmac.sign(
				bytesToSignForSharedSignature(
					delegator = delegatorReferenceString,
					delegate = delegateReferenceString,
					decryptedAccessControlSecret = accessControlSecret,
					decryptedExchangeKey = exchangeKey,
					publicKeysFingerprints = delegatorEncryptionKeys.allKeys.mapTo(mutableSetOf()) { it.pubSpkiHexString.fingerprintV2() }
				),
				sharedSignatureKey
			).base64Encode()
			Pair(
				delegatorReferenceString,
				makePiece(
					pieceEncryptionKeys = delegatorEncryptionKeys,
					delegatorSignature = delegatorSignature,
					sharedSignature = sharedSignature
				)
			)
		}
		val otherPieces = delegateMembersEncryptionKeys.map { (recipient, recipientKeys) ->
			Pair(
				recipient.asReferenceStringInGroup(inGroup, sdkBoundGroup),
				makePiece(
					pieceEncryptionKeys = recipientKeys,
					delegatorSignature = emptyMap(),
					sharedSignature = null
				)
			)
		}
		sequence {
			yield(delegatorPiece) // delegator piece must be first
			yieldAll(otherPieces)
		}.chunked(100).forEach { chunk ->
			(
				sdkBoundGroup.resolve(inGroup)?.let {
					raw.createExchangeDataGroupPieces(
						exchangeDataGroupId = exchangeDataGroupId,
						delegator = delegatorReferenceString,
						delegate = delegateReferenceString,
						piecesByRecipient = chunk.toMap(),
						groupId = it
					)
				} ?: raw.createExchangeDataGroupPieces(
					exchangeDataGroupId = exchangeDataGroupId,
					delegator = delegatorReferenceString,
					delegate = delegateReferenceString,
					piecesByRecipient = chunk.toMap(),
				)
			).successBody()
		}
		return ExchangeDataWithUnencryptedContent(
			exchangeData = (
				sdkBoundGroup.resolve(inGroup)?.let { raw.getExchangeDataById(exchangeDataGroupId, it) }
					?: raw.getExchangeDataById(exchangeDataGroupId)
				).successBody(),
			unencryptedContent = UnencryptedExchangeDataContent(
				exchangeKey = exchangeKey,
				accessControlSecret = accessControlSecret,
				sharedSignatureKey = sharedSignatureKey
			)
		)
	}

	override suspend fun tryRawDecryptExchangeData(
		exchangeData: ExchangeData,
		decryptionKeys: RsaDecryptionKeysSet
	): RawDecryptedExchangeData? {
		val decryptedExchangeKey = tryDecrypt(exchangeData.exchangeKey, decryptionKeys) ?: return null
		val decryptedAccessControlSecret = tryDecrypt(exchangeData.accessControlSecret, decryptionKeys) ?: return null
		val decryptedSharedSignatureKey = tryDecrypt(exchangeData.sharedSignatureKey, decryptionKeys) ?: return null
		return RawDecryptedExchangeData(
			exchangeDataId = exchangeData.id,
			exchangeKey = decryptedExchangeKey,
			accessControlSecret = decryptedAccessControlSecret,
			sharedSignatureKey = decryptedSharedSignatureKey
		)
	}

	override suspend fun tryUpdateExchangeData(
		exchangeData: ExchangeData,
		decryptionKeys: RsaDecryptionKeysSet,
		newEncryptionKeys: VerifiedRsaEncryptionKeysSet,
		delegatorSignatureKeys: Pair<EntityReferenceInGroup, SelfVerifiedKeysSet>?,
		): ExchangeDataWithUnencryptedContent? = tryRawDecryptExchangeData(exchangeData, decryptionKeys)?.let {
		updateExchangeDataWithRawDecryptedContent(
			exchangeData = exchangeData,
			newEncryptionKeys = newEncryptionKeys,
			delegatorSignatureKeys = delegatorSignatureKeys,
			rawExchangeKey = it.exchangeKey,
			rawAccessControlSecret = it.accessControlSecret,
			rawSharedSignatureKey = it.sharedSignatureKey
		)
	}

	override suspend fun updateExchangeDataWithRawDecryptedContent(
		exchangeData: ExchangeData,
		newEncryptionKeys: VerifiedRsaEncryptionKeysSet,
		delegatorSignatureKeys: Pair<EntityReferenceInGroup, SelfVerifiedKeysSet>?,
		rawExchangeKey: ByteArray,
		rawAccessControlSecret: ByteArray,
		rawSharedSignatureKey: ByteArray,
	): ExchangeDataWithUnencryptedContent {
		val exchangeKey = importExchangeKey(rawExchangeKey)
		val accessControlSecret = importAccessControlSecret(rawAccessControlSecret)
		val sharedSignatureKey = importSharedSignatureKey(rawSharedSignatureKey)
		return updateExchangeDataWithDecryptedContent(
			exchangeData = exchangeData,
			newEncryptionKeys = newEncryptionKeys,
			delegatorSignatureKeys = delegatorSignatureKeys,
			unencryptedExchangeDataContent = UnencryptedExchangeDataContent(
				exchangeKey = exchangeKey,
				accessControlSecret = accessControlSecret,
				sharedSignatureKey = sharedSignatureKey
			)
		)
	}

	override suspend fun updateExchangeDataWithDecryptedContent(
		exchangeData: ExchangeData,
		newEncryptionKeys: VerifiedRsaEncryptionKeysSet,
		delegatorSignatureKeys: Pair<EntityReferenceInGroup, SelfVerifiedKeysSet>?,
		unencryptedExchangeDataContent: UnencryptedExchangeDataContent,
	): ExchangeDataWithUnencryptedContent {
		val existingExchangeKeyEntries = exchangeData.exchangeKey.keys.toSet()
		val existingAcsEntries = exchangeData.accessControlSecret.keys.toSet()
		val existingSharedSignatureKeyEntries = exchangeData.sharedSignatureKey.keys.toSet()

		val missingEncryptionEntries = newEncryptionKeys.allKeys.filter {
			!existingAcsEntries.contains(it.pubSpkiHexString.fingerprintV2()) ||
				!existingExchangeKeyEntries.contains(it.pubSpkiHexString.fingerprintV2()) ||
				!existingSharedSignatureKeyEntries.contains(it.pubSpkiHexString.fingerprintV2())
		}

		val existingDelegatorSignatureKeys = exchangeData.delegatorSignature.keys
		val delegatorMatches = delegatorSignatureKeys != null && exchangeData.delegator == delegatorSignatureKeys.first.asReferenceStringInGroup(
			inGroup = null,
			sdkGroupId = sdkBoundGroup
		)
		val missingDelegatorSignatureEntries =
			if (delegatorMatches)
				delegatorSignatureKeys.second.allKeys.filter { k -> !existingDelegatorSignatureKeys.contains(k.pubSpkiHexString.fingerprintV2()) }
			else
				emptySet()

		if (missingEncryptionEntries.isEmpty() && missingDelegatorSignatureEntries.isEmpty()) {
			return ExchangeDataWithUnencryptedContent(
				exchangeData = exchangeData,
				unencryptedContent = UnencryptedExchangeDataContent(
					exchangeKey = unencryptedExchangeDataContent.exchangeKey,
					accessControlSecret = unencryptedExchangeDataContent.accessControlSecret,
					sharedSignatureKey = unencryptedExchangeDataContent.sharedSignatureKey
				)
			)
		}

		val encryptionKeysForMissingEntries = VerifiedRsaEncryptionKeysSet(missingEncryptionEntries)
		val updatedExchangeData = exchangeData.copy(
			exchangeKey = exchangeData.exchangeKey + cryptoService.encryptDataWithKeys(
				exportExchangeKey(unencryptedExchangeDataContent.exchangeKey),
				encryptionKeysForMissingEntries,
				KeyIdentifierFormat.FingerprintV2
			),
			accessControlSecret = exchangeData.accessControlSecret + cryptoService.encryptDataWithKeys(
				exportAccessControlSecret(unencryptedExchangeDataContent.accessControlSecret),
				encryptionKeysForMissingEntries,
				KeyIdentifierFormat.FingerprintV2
			),
			sharedSignatureKey = exchangeData.sharedSignatureKey + cryptoService.encryptDataWithKeys(
				exportSharedSignatureKey(unencryptedExchangeDataContent.sharedSignatureKey),
				encryptionKeysForMissingEntries,
				KeyIdentifierFormat.FingerprintV2
			),
		).let {
			val isVerified = verifyExchangeData(
				data = ExchangeDataWithUnencryptedContent(
					exchangeData = exchangeData,
					unencryptedContent = UnencryptedExchangeDataContent(
						exchangeKey = unencryptedExchangeDataContent.exchangeKey,
						accessControlSecret = unencryptedExchangeDataContent.accessControlSecret,
						sharedSignatureKey = unencryptedExchangeDataContent.sharedSignatureKey
					)
				),
				delegatorSignatureKeys = SelfVerifiedKeysSet.empty,
				verifyAsDelegator = null
			)
			if (isVerified) {
				val withUpdatedSharedSignature = it.copy(
					sharedSignature = cryptoService.hmac.sign(
						bytesToSignForSharedSignature(
							delegator = it.delegator,
							delegate = it.delegate,
							decryptedAccessControlSecret = unencryptedExchangeDataContent.accessControlSecret,
							decryptedExchangeKey = unencryptedExchangeDataContent.exchangeKey,
							publicKeysFingerprints = (it.exchangeKey.keys + it.accessControlSecret.keys + it.sharedSignatureKey.keys)
						),
						unencryptedExchangeDataContent.sharedSignatureKey
					).base64Encode()
				)
				if (
					missingDelegatorSignatureEntries.isNotEmpty() && (
						it.delegatorSignature.isEmpty() || verifyDelegatorSignature(
							it,
							unencryptedExchangeDataContent.sharedSignatureKey,
							delegatorSignatureKeys!!.second
						)
					)
				) {
					val delegatorSignatureBytes = bytesToSignForDelegatorSignature(sharedSignatureKey = unencryptedExchangeDataContent.sharedSignatureKey)
					withUpdatedSharedSignature.copy(
						delegatorSignature = withUpdatedSharedSignature.delegatorSignature + missingDelegatorSignatureEntries.associate { keyInfo ->
							keyInfo.pubSpkiHexString.fingerprintV2() to cryptoService.hmac.sign(
								delegatorSignatureBytes,
								selfEncryptionKeyToHmac(keyInfo.key)
							).base64Encode()
						}
					)
				} else withUpdatedSharedSignature
			} else it
		}

		return ExchangeDataWithUnencryptedContent(
			exchangeData = raw.modifyExchangeData(updatedExchangeData).successBody(),
			unencryptedContent = UnencryptedExchangeDataContent(
				exchangeKey = unencryptedExchangeDataContent.exchangeKey,
				accessControlSecret = unencryptedExchangeDataContent.accessControlSecret,
				sharedSignatureKey = unencryptedExchangeDataContent.sharedSignatureKey
			)
		)
	}

	private suspend fun <T> tryDecryptExchangeData(
		exchangeData: List<ExchangeData>,
		decryptionKeys: RsaDecryptionKeysSet,
		encryptedData: KProperty1<ExchangeData, Map<KeypairFingerprintV2String, Base64String>>,
		unmarshalDecrypted: suspend (ByteArray) -> T
	): DecryptionResult<ExchangeData, T> {
		val successfulDecryptions = mutableListOf<T>()
		val failedDecryptions = mutableListOf<ExchangeData>()
		exchangeData.forEach { data ->
			currentCoroutineContext().ensureActive()
			runCatching {
				tryDecrypt(encryptedData.get(data), decryptionKeys)?.let { unmarshalDecrypted(it) }
			}.getOrNull()?.let {
				successfulDecryptions.add(it)
			} ?: failedDecryptions.add(data)
		}
		return DecryptionResult(failedDecryptions, successfulDecryptions)
	}

	private suspend fun tryDecrypt(
		encryptedData: Map<KeypairFingerprintV2String, Base64String>,
		decryptionKeys: RsaDecryptionKeysSet,
	): ByteArray? =
		cryptoService.decryptDataWithKeys(encryptedData, decryptionKeys, KeyIdentifierFormat.FingerprintV2, EncodedDataFormat.Base64)

	private suspend fun selfEncryptionKeyToHmac(
		key: PrivateRsaKey<RsaAlgorithm.RsaEncryptionAlgorithm>
	): HmacKey<HmacAlgorithm.HmacSha512> {
		val keyBytes = cryptoService.digest.sha512(cryptoService.rsa.exportPrivateKeyPkcs8(key))
		return cryptoService.hmac.loadKey(HmacAlgorithm.HmacSha512, keyBytes)
	}

	private suspend fun verifyDelegatorSignature(
		exchangeData: ExchangeData,
		sharedSignatureKey: HmacKey<HmacAlgorithm.HmacSha512>,
		delegatorSignatureKeys: SelfVerifiedKeysSet
	): Boolean {
		val delegatorSignatureData = bytesToSignForDelegatorSignature(sharedSignatureKey = sharedSignatureKey)
		/*
		 * Have access to at least a signature key and all the available keys validate the signature
		 */
		return exchangeData.delegatorSignature.mapNotNull { (fp, signature) ->
			delegatorSignatureKeys.getByFingerprintV2(fp)?.let { it to signature }
		}.takeIf { it.isNotEmpty() }?.all { (key, signature) ->
			cryptoService.hmac.verify(
				signature = signature.decode(),
				data = delegatorSignatureData,
				key = selfEncryptionKeyToHmac(key)
			)
		} == true
	}

	private suspend fun bytesToSignForSharedSignature(
		delegator: String,
		delegate: String,
		decryptedAccessControlSecret: AccessControlSecret,
		decryptedExchangeKey: AesKey<AesAlgorithm.CbcWithPkcs7Padding>,
		publicKeysFingerprints: Set<KeypairFingerprintV2String>
	): ByteArray =
		buildString {
			append("[[\"delegator\",\"")
			append(delegator)
			append("\"],[\"delegate\",\"")
			append(delegate)
			append("\"],[\"exchangeKey\",\"")
			append(cryptoService.aes.exportKey(decryptedExchangeKey).toHexString())
			append("\"],[\"accessControlSecret\",\"")
			append(decryptedAccessControlSecret)
			append("\"],[\"publicKeysFingerprints\",[")
			publicKeysFingerprints.sortedBy { it.s }.forEachIndexed { index, fingerprint ->
				if (index > 0) append(",\"") else append('"')
				append(fingerprint.s)
				append('"')
			}
			append("]]")
		}.toByteArray(Charsets.UTF_8)

	private suspend fun bytesToSignForDelegatorSignature(
		sharedSignatureKey: HmacKey<HmacAlgorithm.HmacSha512>
	): ByteArray =
		cryptoService.digest.sha256(cryptoService.hmac.exportKey(sharedSignatureKey))

	private suspend fun generateExchangeKey(): Pair<AesKey<AesAlgorithm.CbcWithPkcs7Padding>, ByteArray> =
		cryptoService.aes.generateKey(AesAlgorithm.CbcWithPkcs7Padding).let { it to cryptoService.aes.exportKey(it) }

	override suspend fun importExchangeKey(decryptedBytes: ByteArray): AesKey<AesAlgorithm.CbcWithPkcs7Padding> =
		cryptoService.aes.loadKey(AesAlgorithm.CbcWithPkcs7Padding, decryptedBytes)

	override suspend fun exportExchangeKey(decryptedExchangeKey: AesKey<AesAlgorithm.CbcWithPkcs7Padding>): ByteArray =
		cryptoService.aes.exportKey(decryptedExchangeKey)

	private suspend fun generateSharedSignatureKey(): Pair<HmacKey<HmacAlgorithm.HmacSha512>, ByteArray> =
		cryptoService.hmac.generateKey(HmacAlgorithm.HmacSha512).let { it to cryptoService.hmac.exportKey(it) }

	override suspend fun importSharedSignatureKey(decryptedBytes: ByteArray): HmacKey<HmacAlgorithm.HmacSha512> =
		cryptoService.hmac.loadKey(HmacAlgorithm.HmacSha512, decryptedBytes)

	override suspend fun exportSharedSignatureKey(decryptedSharedSignatureKey: HmacKey<HmacAlgorithm>): ByteArray =
		cryptoService.hmac.exportKey(decryptedSharedSignatureKey)

	// Generates a new access control secret
	private fun generateAccessControlSecret(): Pair<AccessControlSecret, ByteArray> =
		cryptoService.strongRandom.randomBytes(16).let { AccessControlSecret(it.toHexString()) to it }

	override fun importAccessControlSecret(decryptedBytes: ByteArray): AccessControlSecret =
		AccessControlSecret(decryptedBytes.toHexString())

	override fun exportAccessControlSecret(decryptedAccessControlSecret: AccessControlSecret): ByteArray =
		hexToByteArray(decryptedAccessControlSecret.s)

	override fun getMainExchangeDataIdsForParticipant(participant: String): Flow<String> =
		exhaustPaginatedRequest {
			raw.findMainExchangeDataIdsByParticipant(
				participant,
				it?.startKeyDocId
			).successBody()
		}
}
