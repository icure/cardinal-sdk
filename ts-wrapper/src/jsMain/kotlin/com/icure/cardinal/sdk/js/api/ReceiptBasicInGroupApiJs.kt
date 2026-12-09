// auto-generated file
@file:JsQualifier("api")

package com.icure.cardinal.sdk.js.api

import com.icure.cardinal.sdk.js.crypto.entities.EntityAccessInformationJs
import com.icure.cardinal.sdk.js.filters.BasicCustomFilterOptionJs
import com.icure.cardinal.sdk.js.model.EncryptedReceiptJs
import com.icure.cardinal.sdk.js.model.GroupScopedJs
import com.icure.cardinal.sdk.js.model.ReceiptJs
import com.icure.cardinal.sdk.js.model.StoredDocumentIdentifierJs
import com.icure.cardinal.sdk.js.utils.pagination.PaginatedListIteratorJs
import kotlin.Array
import kotlin.ByteArray
import kotlin.String
import kotlin.Unit
import kotlin.js.JsName
import kotlin.js.JsQualifier
import kotlin.js.Promise

@JsName("ReceiptBasicInGroupApi")
public external interface ReceiptBasicInGroupApiJs {
	public fun matchReceiptsByCustomFilter(groupId: String, filter: BasicCustomFilterOptionJs): Promise<PaginatedListIteratorJs<String>>

	public fun deleteReceiptById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>): Promise<GroupScopedJs<StoredDocumentIdentifierJs>>

	public fun deleteReceiptsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>): Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>>

	public fun purgeReceiptById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>): Promise<Unit>

	public fun purgeReceiptsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>): Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>>

	public fun deleteReceipt(receipt: GroupScopedJs<ReceiptJs>): Promise<GroupScopedJs<StoredDocumentIdentifierJs>>

	public fun deleteReceipts(receipts: Array<GroupScopedJs<ReceiptJs>>): Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>>

	public fun purgeReceipt(receipt: GroupScopedJs<ReceiptJs>): Promise<Unit>

	public fun purgeReceipts(receipts: Array<GroupScopedJs<ReceiptJs>>): Promise<Array<GroupScopedJs<StoredDocumentIdentifierJs>>>

	public fun getRawReceiptAttachment(
		groupId: String,
		receiptId: String,
		attachmentId: String,
	): Promise<ByteArray>

	public fun getDataOwnersWithAccessTo(receipt: GroupScopedJs<ReceiptJs>): Promise<EntityAccessInformationJs>

	public fun createReceipt(entity: GroupScopedJs<EncryptedReceiptJs>): Promise<GroupScopedJs<EncryptedReceiptJs>>

	public fun createReceipts(entities: Array<GroupScopedJs<EncryptedReceiptJs>>): Promise<Array<GroupScopedJs<EncryptedReceiptJs>>>

	public fun undeleteReceiptById(entityId: GroupScopedJs<StoredDocumentIdentifierJs>): Promise<GroupScopedJs<EncryptedReceiptJs>>

	public fun undeleteReceiptsByIds(entityIds: Array<GroupScopedJs<StoredDocumentIdentifierJs>>): Promise<Array<GroupScopedJs<EncryptedReceiptJs>>>

	public fun undeleteReceipt(receipt: GroupScopedJs<ReceiptJs>): Promise<GroupScopedJs<EncryptedReceiptJs>>

	public fun undeleteReceipts(receipts: Array<GroupScopedJs<EncryptedReceiptJs>>): Promise<Array<GroupScopedJs<EncryptedReceiptJs>>>

	public fun modifyReceipt(entity: GroupScopedJs<EncryptedReceiptJs>): Promise<GroupScopedJs<EncryptedReceiptJs>>

	public fun modifyReceipts(entities: Array<GroupScopedJs<EncryptedReceiptJs>>): Promise<Array<GroupScopedJs<EncryptedReceiptJs>>>

	public fun getReceipt(groupId: String, entityId: String): Promise<GroupScopedJs<EncryptedReceiptJs>?>

	public fun getReceipts(groupId: String, entityIds: Array<String>): Promise<Array<GroupScopedJs<EncryptedReceiptJs>>>

	public fun listReceiptsBetweenDates(groupId: String, options: dynamic): Promise<Array<GroupScopedJs<EncryptedReceiptJs>>>
}
