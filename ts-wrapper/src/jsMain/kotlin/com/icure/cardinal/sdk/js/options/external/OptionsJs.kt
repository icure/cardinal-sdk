@file:JsQualifier("options")
package com.icure.cardinal.sdk.js.options.external

import com.icure.cardinal.sdk.js.auth.CaptchaOptionsJs
import com.icure.cardinal.sdk.js.crypto.CryptoStrategiesJs
import com.icure.cardinal.sdk.js.model.UserGroupJs
import com.icure.cardinal.sdk.js.storage.KeyStorageFacadeJs
import com.icure.cardinal.sdk.options.EncryptedFieldsOptions
import com.icure.kryptom.crypto.external.XCryptoService
import kotlin.js.Promise

/*TODO
 * - New encrypted fields settings
 * - unversionedEntitiesDecryptedJsonStrictness
 */

@JsName("AuthenticationMethod")
external interface AuthenticationMethodJs

@JsName("SecretProviderAuthenticationOptions")
external interface SecretProviderAuthenticationOptionsJs {
	val loginUsername: String?
	val initialSecret: InitialSecretJs?
	val existingJwt: String?
	val existingRefreshJwt: String?
	val cacheSecrets: Boolean?
}

@JsName("AuthSecretProvider")
external interface AuthSecretProviderJs {
	fun getSecret(
		acceptedSecrets: Array<String>,
		previousAttempts: Array<AuthSecretDetailsJs>,
		authProcessApi: AuthenticationProcessApiJs
	): Promise<AuthSecretDetailsJs>
}

@JsName("AuthenticationProcessRequest")
external class AuthenticationProcessRequestJs(
	messageGwUrl: String,
	specId: String,
	requestId: String
) {
	val messageGwUrl: String
	val specId: String
	val requestId: String
}

@JsName("AuthSecretDetails")
external interface AuthSecretDetailsJs

@JsName("AuthenticationProcessApi")
external interface AuthenticationProcessApiJs {
	fun executeProcess(
		messageGatewayUrl: String,
		externalServicesSpecId: String,
		processId: String,
		userTelecomType: String,
		userTelecom: String,
		captchaOptions: CaptchaOptionsJs,
		processTemplateParameters: AuthenticationProcessTemplateParametersJs?
	): Promise<AuthenticationProcessRequestJs>
}

@JsName("AuthenticationProcessTemplateParameters")
external interface AuthenticationProcessTemplateParametersJs {
	val firstName: String?
	val lastName: String?
}

@JsName("SdkOptions")
external interface SdkOptionsJs {
	val useHierarchicalDataOwners: Boolean?
	val createTransferKeys: Boolean?
	val cryptoService: XCryptoService?
	val groupSelector: ((availableGroups: Array<UserGroupJs>) -> Promise<String>)?
	val autoCreateEncryptionKeyForExistingLegacyData: Boolean?
	val keyStorage: KeyStorageFacadeJs?
	val cryptoStrategies: CryptoStrategiesJs?
	val ignoreUnknownFields: Boolean?
	val dataOwnerScope: String?
	val unversionedEntitiesDecryptedJsonStrictness: String?
	val entityListDecodingStrategy: EntityListDecodingStrategyJs?
	val designDocSchemaVersion: Int?
}

@JsName("BasicToFullSdkOptions")
external interface BasicToFullSdkOptionsJs {
	val useHierarchicalDataOwners: Boolean?
	val createTransferKeys: Boolean?
	val autoCreateEncryptionKeyForExistingLegacyData: Boolean?
	val keyStorage: KeyStorageFacadeJs?
	val cryptoStrategies: CryptoStrategiesJs?
	val unversionedEntitiesDecryptedJsonStrictness: String?
}

@JsName("BasicSdkOptions")
external interface BasicSdkOptionsJs {
	val cryptoService: XCryptoService?
	val groupSelector: ((availableGroups: Array<UserGroupJs>) -> Promise<String>)?
	val ignoreUnknownFields: Boolean?
	val dataOwnerScope: String?
	val entityListDecodingStrategy: EntityListDecodingStrategyJs?
	val designDocSchemaVersion: Int?
}

@JsName("AnonymousSdkOptions")
external interface AnonymousSdkOptionsJs {
	val ignoreUnknownFields: Boolean?
	val entityListDecodingStrategy: EntityListDecodingStrategyJs?
}

@JsName("EntityListDecodingStrategy")
external interface EntityListDecodingStrategyJs {
	@JsName($$"$ktClass")
	val ktClass: String
}

@JsName("MalformedEntity")
external interface MalformedEntityJs {
	val entityType: String
	val entityId: String?
	val json: dynamic
	val error: String
	val requestUrl: String
}

@JsName("CustomisedSdkOptions")
external interface CustomisedSdkOptionsJs {
	val encryptedFieldsOptions: dynamic
	val knownCustomEntityTypes: Array<String>?
	val hiddenBuiltinEntityTypes: Array<String>?
	val customViewsOptions: String?
}
