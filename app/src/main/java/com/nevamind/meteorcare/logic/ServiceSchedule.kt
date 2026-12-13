package com.nevamind.meteorcare.logic

import com.nevamind.meteorcare.data.AppData
import com.nevamind.meteorcare.data.Schedule
import com.nevamind.meteorcare.data.ServiceRecord
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class Severity { OK, SOON, OVERDUE }

data class ServiceStatus(
    val currentKm: Int,
    val lastService: ServiceRecord?,
    /** Last service odometer as lifetime km (dash value + baseline), null if none. */
    val lastServiceKmLifetime: Int?,
    val dueKm: Int,
    /** Positive = km left until due; negative = km overdue. */
    val kmRemaining: Int,
    val dueDate: LocalDate?,
    /** Positive = days left; negative = days overdue; null = no date basis. */
    val daysRemaining: Long?,
    val severity: Severity,
    val verdict: String,
    /** How far through the interval, 0 (just serviced) to 1 (due); can exceed 1 when overdue. */
    val progress: Float,
)

object ServiceSchedule {

    /** Thresholds at which a service becomes "due soon". */
    private const val SOON_KM = 300
    private const val SOON_DAYS = 14L

    /**
     * Next service odometer (lifetime km). Counted from the last service:
     * [lastServiceLifetimeKm] + the step. With no service yet (null), it's the
     * first-service milestone.
     */
    fun nextServiceKm(lastServiceLifetimeKm: Int?, schedule: Schedule): Int {
        val step = schedule.stepKm.coerceAtLeast(1)
        return if (lastServiceLifetimeKm == null) schedule.firstServiceKm
        else lastServiceLifetimeKm + step
    }

    /** Highest raw dash value entered: the latest reading or service, without the baseline. */
    fun latestRawKm(data: AppData): Int = maxOf(
        data.readings.maxOfOrNull { it.km } ?: 0,
        data.services.maxOfOrNull { it.km } ?: 0,
    )

    /** Current lifetime km: the highest dash value plus any pre-reset baseline. */
    fun currentKm(data: AppData): Int = data.odometerBaselineKm + latestRawKm(data)

    private fun latestService(data: AppData): ServiceRecord? =
        data.services.maxWithOrNull(compareBy({ it.epochDay }, { it.km }))

    fun status(data: AppData, today: LocalDate): ServiceStatus {
        val current = currentKm(data)
        val last = latestService(data)
        val lastLifetimeKm = last?.let { data.odometerBaselineKm + it.km }
        val dueKm = nextServiceKm(lastLifetimeKm, data.schedule)
        val kmRemaining = dueKm - current

        val dueDate: LocalDate? = when {
            last != null -> LocalDate.ofEpochDay(last.epochDay).plusMonths(data.schedule.intervalMonths.toLong())
            data.purchaseEpochDay != null ->
                LocalDate.ofEpochDay(data.purchaseEpochDay).plusDays(data.schedule.firstServiceDays.toLong())
            else -> null
        }
        val daysRemaining = dueDate?.let { ChronoUnit.DAYS.between(today, it) }

        // How far through the interval, taking the km and date clocks and using whichever is further along.
        val anchorKm = lastLifetimeKm ?: 0
        val kmFraction = (current - anchorKm).toFloat() / (dueKm - anchorKm).coerceAtLeast(1)
        val startDate = last?.let { LocalDate.ofEpochDay(it.epochDay) }
            ?: data.purchaseEpochDay?.let { LocalDate.ofEpochDay(it) }
        val dateFraction = if (dueDate != null && startDate != null) {
            val span = ChronoUnit.DAYS.between(startDate, dueDate).coerceAtLeast(1)
            ChronoUnit.DAYS.between(startDate, today).toFloat() / span
        } else null
        val progress = maxOf(kmFraction, dateFraction ?: kmFraction).coerceAtLeast(0f)

        val overdue = kmRemaining < 0 || (daysRemaining != null && daysRemaining < 0)
        val soon = !overdue &&
            (progress >= 0.85f || kmRemaining <= SOON_KM || (daysRemaining != null && daysRemaining <= SOON_DAYS))
        val severity = when {
            overdue -> Severity.OVERDUE
            soon -> Severity.SOON
            else -> Severity.OK
        }

        return ServiceStatus(
            currentKm = current,
            lastService = last,
            lastServiceKmLifetime = lastLifetimeKm,
            dueKm = dueKm,
            kmRemaining = kmRemaining,
            dueDate = dueDate,
            daysRemaining = daysRemaining,
            severity = severity,
            verdict = buildVerdict(severity, kmRemaining, daysRemaining),
            progress = progress,
        )
    }

    private fun buildVerdict(severity: Severity, kmRemaining: Int, daysRemaining: Long?): String {
        fun km(n: Int) = "%,d km".format(n)
        return when (severity) {
            Severity.OVERDUE -> {
                val parts = mutableListOf<String>()
                if (kmRemaining < 0) parts += km(-kmRemaining)
                if (daysRemaining != null && daysRemaining < 0) parts += "${-daysRemaining} days"
                if (parts.isEmpty()) "Service overdue" else "Overdue by " + parts.joinToString(" / ")
            }
            Severity.SOON -> {
                val parts = mutableListOf<String>()
                parts += km(kmRemaining.coerceAtLeast(0))
                if (daysRemaining != null) parts += "${daysRemaining.coerceAtLeast(0)} days"
                "Due soon — " + parts.joinToString(" or ") + " left"
            }
            Severity.OK -> {
                val parts = mutableListOf<String>()
                parts += km(kmRemaining)
                if (daysRemaining != null) parts += "$daysRemaining days"
                "Next service in " + parts.joinToString(" or ")
            }
        }
    }
}
