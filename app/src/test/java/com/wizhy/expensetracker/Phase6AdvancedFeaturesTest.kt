package com.wizhy.expensetracker

import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.RecurringRuleEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.domain.calculator.RecurringCalculator
import com.wizhy.expensetracker.domain.model.AccountType
import com.wizhy.expensetracker.domain.model.CategoryType
import com.wizhy.expensetracker.domain.model.RecurrenceFrequency
import com.wizhy.expensetracker.domain.model.TransactionType
import com.wizhy.expensetracker.domain.usecase.BackupEngine
import com.wizhy.expensetracker.domain.usecase.BackupPayload
import com.wizhy.expensetracker.domain.usecase.ExportEngine
import com.wizhy.expensetracker.security.PinHasher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class Phase6AdvancedFeaturesTest {

    private val zone = ZoneId.of("Asia/Kolkata")

    @Test
    fun recurringCalculator_generatesIdempotentlyAcrossMissedDaysAndRepeatedRuns() {
        val startDate = LocalDate.of(2026, 11, 1)
        val asOfDate = LocalDate.of(2026, 11, 3)
        val startMs = startDate.atStartOfDay(zone).plusHours(9).toInstant().toEpochMilli()

        val rule = RecurringRuleEntity(
            id = 42L,
            type = TransactionType.EXPENSE,
            amountMinor = 10_000L,
            currencyCode = "INR",
            accountId = 1L,
            destinationAccountId = null,
            categoryId = 10L,
            description = "Daily Coffee",
            frequency = RecurrenceFrequency.DAILY,
            startDateEpochMs = startMs,
            endDateEpochMs = null,
            nextDueDateEpochMs = startMs,
            isActive = true,
        )

        val firstRun = RecurringCalculator.planDueOccurrences(rule, asOfDate, emptySet(), zone)
        assertEquals(3, firstRun.occurrences.size)
        assertEquals(listOf("42_2026-11-01", "42_2026-11-02", "42_2026-11-03"), firstRun.occurrences.map { it.instanceKey })

        // Re-running with existing keys must produce 0 duplicates
        val existing = firstRun.occurrences.map { it.instanceKey }.toSet()
        val repeatRun = RecurringCalculator.planDueOccurrences(rule, asOfDate, existing, zone)
        assertTrue(repeatRun.occurrences.isEmpty())
    }

    @Test
    fun exportEngine_generatesAccurateEscapedCsv() {
        val accounts = mapOf(
            1L to AccountEntity(1L, "HDFC, Main", AccountType.BANK, "INR", 0L, null, "bank", 0L, false, 0L, 0L),
        )
        val categories = mapOf(
            10L to CategoryEntity(10L, "Food & Dining", CategoryType.EXPENSE, "restaurant", 0L, true, 1),
        )
        val tx = TransactionEntity(
            id = 1L,
            type = TransactionType.EXPENSE,
            amountMinor = 25050L,
            currencyCode = "INR",
            accountId = 1L,
            destinationAccountId = null,
            categoryId = 10L,
            description = "Lunch, Cafe",
            notes = "Team outing",
            dateEpochMs = LocalDate.of(2026, 11, 28).atStartOfDay(zone).toInstant().toEpochMilli(),
            createdAtEpochMs = 0L,
            updatedAtEpochMs = 0L,
        )

        val csv = ExportEngine.generateCsv(listOf(tx), accounts, categories, zone)
        assertTrue(csv.contains("\"Lunch, Cafe\""))
        assertTrue(csv.contains("\"HDFC, Main\""))
        assertTrue(csv.contains("₹250.50"))
    }

    @Test
    fun backupEngine_roundTripsValidPayloadAndRejectsCorruptedOrWrongVersion() {
        val payload = BackupPayload(
            schemaVersion = BackupEngine.CURRENT_SCHEMA_VERSION,
            exportedAtEpochMs = 1700000000000L,
            accounts = listOf(AccountEntity(1L, "Cash", AccountType.CASH, "INR", 50_000L, null, "wallet", 0xFF00E676, false, 1L, 1L)),
            categories = listOf(CategoryEntity(10L, "Food", CategoryType.EXPENSE, "restaurant", 0xFFFF7043, true, 1)),
            transactions = listOf(TransactionEntity(1L, TransactionType.EXPENSE, 10_000L, "INR", 1L, null, 10L, "Snack", null, 100L, null, null, 1L, 1L)),
            tags = emptyList(),
            transactionTags = emptyList(),
            budgets = emptyList(),
            recurringRules = emptyList(),
        )

        val json = BackupEngine.serialize(payload)
        val restored = BackupEngine.deserializeAndValidate(json)
        assertTrue(restored.isSuccess)
        assertEquals(1, restored.getOrThrow().transactions.size)
        assertEquals("Snack", restored.getOrThrow().transactions[0].description)

        val badVersion = BackupEngine.deserializeAndValidate("""{"schemaVersion":99}""")
        assertTrue(badVersion.isFailure)

        val corrupted = BackupEngine.deserializeAndValidate("not json at all")
        assertTrue(corrupted.isFailure)
    }

    @Test
    fun pinHasher_hashesAndVerifiesWithSaltWithoutPlaintext() {
        val salt = PinHasher.generateSaltBase64()
        val hash = PinHasher.hashPin("4829", salt)
        assertFalse(hash.contains("4829"))
        assertTrue(PinHasher.verifyPin("4829", salt, hash))
        assertFalse(PinHasher.verifyPin("0000", salt, hash))
    }
}
