package com.wizhy.expensetracker.domain.calculator

import com.wizhy.expensetracker.data.local.entity.RecurringRuleEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.domain.model.RecurrenceFrequency
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class RecurringOccurrence(
    val ruleId: Long,
    val dueDate: LocalDate,
    val dueEpochMs: Long,
    val instanceKey: String,
    val transaction: TransactionEntity,
)

data class RecurringPlanResult(
    val occurrences: List<RecurringOccurrence>,
    val nextDueDateEpochMs: Long,
    val shouldRemainActive: Boolean,
)

object RecurringCalculator {

    fun nextDate(current: LocalDate, frequency: RecurrenceFrequency): LocalDate {
        return when (frequency) {
            RecurrenceFrequency.DAILY -> current.plusDays(1)
            RecurrenceFrequency.WEEKLY -> current.plusWeeks(1)
            RecurrenceFrequency.MONTHLY -> current.plusMonths(1)
            RecurrenceFrequency.YEARLY -> current.plusYears(1)
        }
    }

    fun instanceKey(ruleId: Long, date: LocalDate): String = "${ruleId}_$date"

    /**
     * Generates all due occurrences for a rule up to [asOfDate] (inclusive),
     * skipping any whose [instanceKey] already exists in [existingKeys].
     * Guarantees idempotency across missed launches, repeated runs, and timezone shifts.
     */
    fun planDueOccurrences(
        rule: RecurringRuleEntity,
        asOfDate: LocalDate = LocalDate.now(),
        existingKeys: Set<String> = emptySet(),
        zoneId: ZoneId = ZoneId.systemDefault(),
        nowEpochMs: Long = System.currentTimeMillis(),
    ): RecurringPlanResult {
        if (!rule.isActive) {
            return RecurringPlanResult(emptyList(), rule.nextDueDateEpochMs, false)
        }

        val endDate = rule.endDateEpochMs?.let {
            Instant.ofEpochMilli(it).atZone(zoneId).toLocalDate()
        }
        var cursorDate = Instant.ofEpochMilli(rule.nextDueDateEpochMs).atZone(zoneId).toLocalDate()
        val occurrences = mutableListOf<RecurringOccurrence>()
        var safetyCounter = 0

        while (!cursorDate.isAfter(asOfDate) && safetyCounter < 366) {
            if (endDate != null && cursorDate.isAfter(endDate)) {
                return RecurringPlanResult(
                    occurrences = occurrences,
                    nextDueDateEpochMs = cursorDate.atStartOfDay(zoneId).toInstant().toEpochMilli(),
                    shouldRemainActive = false,
                )
            }

            val key = instanceKey(rule.id, cursorDate)
            val dueMs = cursorDate.atStartOfDay(zoneId).plusHours(9).toInstant().toEpochMilli()
            if (key !in existingKeys) {
                occurrences.add(
                    RecurringOccurrence(
                        ruleId = rule.id,
                        dueDate = cursorDate,
                        dueEpochMs = dueMs,
                        instanceKey = key,
                        transaction = TransactionEntity(
                            type = rule.type,
                            amountMinor = rule.amountMinor,
                            currencyCode = rule.currencyCode,
                            accountId = rule.accountId,
                            destinationAccountId = rule.destinationAccountId,
                            categoryId = rule.categoryId,
                            description = rule.description,
                            notes = "Auto-generated from recurring schedule",
                            dateEpochMs = dueMs,
                            recurringRuleId = rule.id,
                            recurringInstanceKey = key,
                            createdAtEpochMs = nowEpochMs,
                            updatedAtEpochMs = nowEpochMs,
                        ),
                    ),
                )
            }
            cursorDate = nextDate(cursorDate, rule.frequency)
            safetyCounter++
        }

        val stillActive = endDate == null || !cursorDate.isAfter(endDate)
        val nextMs = cursorDate.atStartOfDay(zoneId).plusHours(9).toInstant().toEpochMilli()
        return RecurringPlanResult(
            occurrences = occurrences,
            nextDueDateEpochMs = nextMs,
            shouldRemainActive = stillActive,
        )
    }
}
