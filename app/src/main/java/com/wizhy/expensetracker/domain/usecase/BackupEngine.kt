package com.wizhy.expensetracker.domain.usecase

import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.BudgetEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.RecurringRuleEntity
import com.wizhy.expensetracker.data.local.entity.TagEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.data.local.entity.TransactionTagCrossRef
import com.wizhy.expensetracker.domain.model.AccountType
import com.wizhy.expensetracker.domain.model.BudgetPeriodType
import com.wizhy.expensetracker.domain.model.CategoryType
import com.wizhy.expensetracker.domain.model.RecurrenceFrequency
import com.wizhy.expensetracker.domain.model.TransactionType
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
    val schemaVersion: Int,
    val exportedAtEpochMs: Long,
    val accounts: List<AccountEntity>,
    val categories: List<CategoryEntity>,
    val transactions: List<TransactionEntity>,
    val tags: List<TagEntity>,
    val transactionTags: List<TransactionTagCrossRef>,
    val budgets: List<BudgetEntity>,
    val recurringRules: List<RecurringRuleEntity>,
)

object BackupEngine {

    const val CURRENT_SCHEMA_VERSION = 1

    fun serialize(payload: BackupPayload): String {
        val root = JSONObject()
        root.put("schemaVersion", payload.schemaVersion)
        root.put("exportedAtEpochMs", payload.exportedAtEpochMs)

        root.put(
            "accounts",
            JSONArray().apply {
                payload.accounts.forEach { a ->
                    put(
                        JSONObject().apply {
                            put("id", a.id)
                            put("name", a.name)
                            put("type", a.type.name)
                            put("currencyCode", a.currencyCode)
                            put("openingBalanceMinor", a.openingBalanceMinor)
                            put("creditLimitMinor", a.creditLimitMinor ?: JSONObject.NULL)
                            put("iconName", a.iconName)
                            put("colorHex", a.colorHex)
                            put("isArchived", a.isArchived)
                            put("createdAtEpochMs", a.createdAtEpochMs)
                            put("updatedAtEpochMs", a.updatedAtEpochMs)
                        },
                    )
                }
            },
        )

        root.put(
            "categories",
            JSONArray().apply {
                payload.categories.forEach { c ->
                    put(
                        JSONObject().apply {
                            put("id", c.id)
                            put("name", c.name)
                            put("type", c.type.name)
                            put("iconName", c.iconName)
                            put("colorHex", c.colorHex)
                            put("isSystem", c.isSystem)
                            put("sortOrder", c.sortOrder)
                        },
                    )
                }
            },
        )

        root.put(
            "transactions",
            JSONArray().apply {
                payload.transactions.forEach { t ->
                    put(
                        JSONObject().apply {
                            put("id", t.id)
                            put("type", t.type.name)
                            put("amountMinor", t.amountMinor)
                            put("currencyCode", t.currencyCode)
                            put("accountId", t.accountId)
                            put("destinationAccountId", t.destinationAccountId ?: JSONObject.NULL)
                            put("categoryId", t.categoryId ?: JSONObject.NULL)
                            put("description", t.description)
                            put("notes", t.notes ?: JSONObject.NULL)
                            put("dateEpochMs", t.dateEpochMs)
                            put("recurringRuleId", t.recurringRuleId ?: JSONObject.NULL)
                            put("recurringInstanceKey", t.recurringInstanceKey ?: JSONObject.NULL)
                            put("createdAtEpochMs", t.createdAtEpochMs)
                            put("updatedAtEpochMs", t.updatedAtEpochMs)
                        },
                    )
                }
            },
        )

        root.put(
            "tags",
            JSONArray().apply {
                payload.tags.forEach { tag ->
                    put(JSONObject().apply { put("id", tag.id); put("name", tag.name) })
                }
            },
        )

        root.put(
            "transactionTags",
            JSONArray().apply {
                payload.transactionTags.forEach { ref ->
                    put(
                        JSONObject().apply {
                            put("transactionId", ref.transactionId)
                            put("tagId", ref.tagId)
                        },
                    )
                }
            },
        )

        root.put(
            "budgets",
            JSONArray().apply {
                payload.budgets.forEach { b ->
                    put(
                        JSONObject().apply {
                            put("id", b.id)
                            put("name", b.name)
                            put("categoryId", b.categoryId ?: JSONObject.NULL)
                            put("periodType", b.periodType.name)
                            put("amountMinor", b.amountMinor)
                            put("currencyCode", b.currencyCode)
                            put("startDateEpochMs", b.startDateEpochMs)
                            put("endDateEpochMs", b.endDateEpochMs ?: JSONObject.NULL)
                            put("alertThresholdsCsv", b.alertThresholdsCsv)
                            put("isActive", b.isActive)
                        },
                    )
                }
            },
        )

        root.put(
            "recurringRules",
            JSONArray().apply {
                payload.recurringRules.forEach { r ->
                    put(
                        JSONObject().apply {
                            put("id", r.id)
                            put("type", r.type.name)
                            put("amountMinor", r.amountMinor)
                            put("currencyCode", r.currencyCode)
                            put("accountId", r.accountId)
                            put("destinationAccountId", r.destinationAccountId ?: JSONObject.NULL)
                            put("categoryId", r.categoryId ?: JSONObject.NULL)
                            put("description", r.description)
                            put("frequency", r.frequency.name)
                            put("startDateEpochMs", r.startDateEpochMs)
                            put("endDateEpochMs", r.endDateEpochMs ?: JSONObject.NULL)
                            put("nextDueDateEpochMs", r.nextDueDateEpochMs)
                            put("isActive", r.isActive)
                        },
                    )
                }
            },
        )

        return root.toString(2)
    }

    fun deserializeAndValidate(json: String): Result<BackupPayload> {
        return runCatching {
            val root = JSONObject(json)
            val version = root.optInt("schemaVersion", -1)
            if (version != CURRENT_SCHEMA_VERSION) {
                throw IllegalArgumentException("Unsupported backup schema version: $version")
            }
            val exportedAt = root.getLong("exportedAtEpochMs")

            val accountsArr = root.getJSONArray("accounts")
            val accounts = (0 until accountsArr.length()).map { i ->
                val o = accountsArr.getJSONObject(i)
                AccountEntity(
                    id = o.getLong("id"),
                    name = o.getString("name"),
                    type = AccountType.valueOf(o.getString("type")),
                    currencyCode = o.getString("currencyCode"),
                    openingBalanceMinor = o.getLong("openingBalanceMinor"),
                    creditLimitMinor = o.optLongOrNull("creditLimitMinor"),
                    iconName = o.optString("iconName", "wallet"),
                    colorHex = o.getLong("colorHex"),
                    isArchived = o.getBoolean("isArchived"),
                    createdAtEpochMs = o.getLong("createdAtEpochMs"),
                    updatedAtEpochMs = o.getLong("updatedAtEpochMs"),
                )
            }

            val categoriesArr = root.getJSONArray("categories")
            val categories = (0 until categoriesArr.length()).map { i ->
                val o = categoriesArr.getJSONObject(i)
                CategoryEntity(
                    id = o.getLong("id"),
                    name = o.getString("name"),
                    type = CategoryType.valueOf(o.getString("type")),
                    iconName = o.getString("iconName"),
                    colorHex = o.getLong("colorHex"),
                    isSystem = o.getBoolean("isSystem"),
                    sortOrder = o.getInt("sortOrder"),
                )
            }

            val txArr = root.getJSONArray("transactions")
            val transactions = (0 until txArr.length()).map { i ->
                val o = txArr.getJSONObject(i)
                val amt = o.getLong("amountMinor")
                if (amt <= 0L) throw IllegalArgumentException("Invalid transaction amount in backup.")
                TransactionEntity(
                    id = o.getLong("id"),
                    type = TransactionType.valueOf(o.getString("type")),
                    amountMinor = amt,
                    currencyCode = o.getString("currencyCode"),
                    accountId = o.getLong("accountId"),
                    destinationAccountId = o.optLongOrNull("destinationAccountId"),
                    categoryId = o.optLongOrNull("categoryId"),
                    description = o.getString("description"),
                    notes = o.optStringOrNull("notes"),
                    dateEpochMs = o.getLong("dateEpochMs"),
                    recurringRuleId = o.optLongOrNull("recurringRuleId"),
                    recurringInstanceKey = o.optStringOrNull("recurringInstanceKey"),
                    createdAtEpochMs = o.getLong("createdAtEpochMs"),
                    updatedAtEpochMs = o.getLong("updatedAtEpochMs"),
                )
            }

            val tagsArr = root.optJSONArray("tags") ?: JSONArray()
            val tags = (0 until tagsArr.length()).map { i ->
                val o = tagsArr.getJSONObject(i)
                TagEntity(id = o.getLong("id"), name = o.getString("name"))
            }

            val refArr = root.optJSONArray("transactionTags") ?: JSONArray()
            val refs = (0 until refArr.length()).map { i ->
                val o = refArr.getJSONObject(i)
                TransactionTagCrossRef(
                    transactionId = o.getLong("transactionId"),
                    tagId = o.getLong("tagId"),
                )
            }

            val budgetArr = root.optJSONArray("budgets") ?: JSONArray()
            val budgets = (0 until budgetArr.length()).map { i ->
                val o = budgetArr.getJSONObject(i)
                val amt = o.getLong("amountMinor")
                if (amt <= 0L) throw IllegalArgumentException("Invalid budget amount in backup.")
                BudgetEntity(
                    id = o.getLong("id"),
                    name = o.getString("name"),
                    categoryId = o.optLongOrNull("categoryId"),
                    periodType = BudgetPeriodType.valueOf(o.getString("periodType")),
                    amountMinor = amt,
                    currencyCode = o.getString("currencyCode"),
                    startDateEpochMs = o.getLong("startDateEpochMs"),
                    endDateEpochMs = o.optLongOrNull("endDateEpochMs"),
                    alertThresholdsCsv = o.optString("alertThresholdsCsv", "50,75,90,100"),
                    isActive = o.getBoolean("isActive"),
                )
            }

            val recArr = root.optJSONArray("recurringRules") ?: JSONArray()
            val recurring = (0 until recArr.length()).map { i ->
                val o = recArr.getJSONObject(i)
                RecurringRuleEntity(
                    id = o.getLong("id"),
                    type = TransactionType.valueOf(o.getString("type")),
                    amountMinor = o.getLong("amountMinor"),
                    currencyCode = o.getString("currencyCode"),
                    accountId = o.getLong("accountId"),
                    destinationAccountId = o.optLongOrNull("destinationAccountId"),
                    categoryId = o.optLongOrNull("categoryId"),
                    description = o.getString("description"),
                    frequency = RecurrenceFrequency.valueOf(o.getString("frequency")),
                    startDateEpochMs = o.getLong("startDateEpochMs"),
                    endDateEpochMs = o.optLongOrNull("endDateEpochMs"),
                    nextDueDateEpochMs = o.getLong("nextDueDateEpochMs"),
                    isActive = o.getBoolean("isActive"),
                )
            }

            BackupPayload(
                schemaVersion = version,
                exportedAtEpochMs = exportedAt,
                accounts = accounts,
                categories = categories,
                transactions = transactions,
                tags = tags,
                transactionTags = refs,
                budgets = budgets,
                recurringRules = recurring,
            )
        }
    }

    private fun JSONObject.optLongOrNull(key: String): Long? =
        if (isNull(key) || !has(key)) null else getLong(key)

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (isNull(key) || !has(key)) null else getString(key)
}
