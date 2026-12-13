package com.nevamind.meteorcare

import com.nevamind.meteorcare.data.AppData
import com.nevamind.meteorcare.data.OdometerReading
import com.nevamind.meteorcare.data.Schedule
import com.nevamind.meteorcare.data.ServiceRecord
import com.nevamind.meteorcare.logic.ServiceSchedule
import com.nevamind.meteorcare.logic.Severity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ServiceScheduleTest {

    private val schedule = Schedule() // RE Meteor 350 defaults: first 500, then every 5000

    @Test fun firstServiceWhenNoneLoggedYet() {
        assertEquals(500, ServiceSchedule.nextServiceKm(null, schedule))
    }

    @Test fun countsStepFromLastService() {
        assertEquals(5500, ServiceSchedule.nextServiceKm(500, schedule))
        assertEquals(10000, ServiceSchedule.nextServiceKm(5000, schedule))
        assertEquals(32200, ServiceSchedule.nextServiceKm(27200, schedule)) // off-milestone (after a reset)
    }

    @Test fun currentKmIsHighestOfReadingsAndServices() {
        val data = AppData(
            readings = listOf(OdometerReading("a", 0, 1200)),
            services = listOf(ServiceRecord("b", 0, 500)),
        )
        assertEquals(1200, ServiceSchedule.currentKm(data))
    }

    @Test fun noServiceYetAndFirstServicePassedIsOverdue() {
        val data = AppData(readings = listOf(OdometerReading("a", 0, 3760)))
        val status = ServiceSchedule.status(data, LocalDate.now())
        assertEquals(500, status.dueKm)
        assertEquals(Severity.OVERDUE, status.severity)
    }

    @Test fun afterAServiceNextIsStepLater() {
        val today = LocalDate.of(2026, 1, 10)
        val data = AppData(
            readings = listOf(OdometerReading("r", today.toEpochDay(), 3800)),
            services = listOf(ServiceRecord("s", today.minusDays(5).toEpochDay(), 520, "First service")),
        )
        val status = ServiceSchedule.status(data, today)
        assertEquals(5520, status.dueKm)        // 520 + 5000
        assertEquals(1720, status.kmRemaining)  // 5520 - 3800
        assertEquals(Severity.OK, status.severity)
    }

    @Test fun overdueByKmWhenIntervalPassedWithoutService() {
        val today = LocalDate.of(2026, 6, 1)
        val data = AppData(
            readings = listOf(OdometerReading("r", today.toEpochDay(), 11000)),
            services = listOf(ServiceRecord("s", today.minusMonths(2).toEpochDay(), 5000)),
        )
        val status = ServiceSchedule.status(data, today)
        assertEquals(10000, status.dueKm)        // 5000 + 5000
        assertEquals(-1000, status.kmRemaining)  // 1000 km overdue
        assertEquals(Severity.OVERDUE, status.severity)
        assertTrue(status.verdict.contains("Overdue"))
    }

    @Test fun baselineCountsLifetimeAndStepsFromLastService() {
        val today = LocalDate.of(2026, 12, 14)
        val data = AppData(
            odometerBaselineKm = 21000,                                          // lifetime before reset
            readings = listOf(OdometerReading("r", today.toEpochDay(), 3000)),   // dash 3000
            services = listOf(ServiceRecord("s", today.minusMonths(2).toEpochDay(), 100)), // dash 100
        )
        val status = ServiceSchedule.status(data, today)
        assertEquals(24000, status.currentKm)              // 21000 + 3000
        assertEquals(21100, status.lastServiceKmLifetime)  // 21000 + 100
        assertEquals(26100, status.dueKm)                  // 21100 + 5000
        assertEquals(2100, status.kmRemaining)             // 26100 - 24000
        assertEquals(Severity.OK, status.severity)
    }

    @Test fun progressReflectsIntervalFraction() {
        val today = LocalDate.of(2026, 6, 1)
        val data = AppData(
            readings = listOf(OdometerReading("r", today.toEpochDay(), 3000)),
            services = listOf(ServiceRecord("s", today.minusMonths(1).toEpochDay(), 500)),
        )
        val status = ServiceSchedule.status(data, today)
        assertEquals(0.5f, status.progress, 0.02f) // 2500 of 5000 km done
    }

    @Test fun dueSoonWithinThreshold() {
        val today = LocalDate.of(2026, 6, 1)
        val data = AppData(
            readings = listOf(OdometerReading("r", today.toEpochDay(), 5250)),
            services = listOf(ServiceRecord("s", today.minusMonths(1).toEpochDay(), 500)),
        )
        val status = ServiceSchedule.status(data, today)
        assertEquals(5500, status.dueKm)       // 500 + 5000
        assertEquals(250, status.kmRemaining)  // within the soon threshold
        assertEquals(Severity.SOON, status.severity)
    }
}
