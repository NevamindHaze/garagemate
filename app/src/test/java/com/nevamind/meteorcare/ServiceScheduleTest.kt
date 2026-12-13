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

    private val schedule = Schedule() // RE Meteor 350 defaults: 500 then every 5000

    @Test fun firstMilestoneBeforeRunningIn() {
        assertEquals(500, ServiceSchedule.nextServiceKm(0, schedule))
        assertEquals(500, ServiceSchedule.nextServiceKm(300, schedule))
    }

    @Test fun milestonesStepBy5000AfterFirst() {
        assertEquals(5000, ServiceSchedule.nextServiceKm(500, schedule))
        assertEquals(10000, ServiceSchedule.nextServiceKm(5000, schedule))
        assertEquals(10000, ServiceSchedule.nextServiceKm(6000, schedule))
        assertEquals(15000, ServiceSchedule.nextServiceKm(10000, schedule))
    }

    @Test fun currentKmIsHighestOfReadingsAndServices() {
        val data = AppData(
            readings = listOf(OdometerReading("a", 0, 1200)),
            services = listOf(ServiceRecord("b", 0, 500)),
        )
        assertEquals(1200, ServiceSchedule.currentKm(data))
    }

    @Test fun noServiceYetAndFirstMilestonePassedIsOverdue() {
        val data = AppData(readings = listOf(OdometerReading("a", 0, 3760)))
        val status = ServiceSchedule.status(data, LocalDate.now())
        // No service yet -> first milestone 500 already passed -> overdue on km.
        assertEquals(500, status.dueKm)
        assertEquals(Severity.OVERDUE, status.severity)
    }

    @Test fun afterFirstServiceNextIsFiveThousand() {
        val today = LocalDate.of(2026, 1, 10)
        val data = AppData(
            readings = listOf(OdometerReading("r", today.toEpochDay(), 3800)),
            services = listOf(ServiceRecord("s", today.minusDays(5).toEpochDay(), 520, "First service")),
        )
        val status = ServiceSchedule.status(data, today)
        assertEquals(5000, status.dueKm)
        assertEquals(1200, status.kmRemaining)
        assertEquals(Severity.OK, status.severity)
    }

    @Test fun overdueByKmWhenMilestonePassedWithoutService() {
        val today = LocalDate.of(2026, 6, 1)
        val data = AppData(
            readings = listOf(OdometerReading("r", today.toEpochDay(), 11000)),
            services = listOf(ServiceRecord("s", today.minusMonths(2).toEpochDay(), 5000)),
        )
        val status = ServiceSchedule.status(data, today)
        assertEquals(10000, status.dueKm)
        assertEquals(-1000, status.kmRemaining) // 1000 km overdue
        assertEquals(Severity.OVERDUE, status.severity)
        assertTrue(status.verdict.contains("Overdue"))
    }

    @Test fun baselineAddsToDashReadingsForLifetimeKm() {
        val today = LocalDate.of(2026, 12, 14)
        val data = AppData(
            odometerBaselineKm = 21000,                 // lifetime before the odometer reset
            readings = listOf(OdometerReading("r", today.toEpochDay(), 3000)),            // dash shows 3000
            services = listOf(ServiceRecord("s", today.minusMonths(2).toEpochDay(), 100)), // serviced at dash 100
        )
        val status = ServiceSchedule.status(data, today)
        assertEquals(24000, status.currentKm)               // 21000 + 3000
        assertEquals(21100, status.lastServiceKmLifetime)   // 21000 + 100
        assertEquals(25000, status.dueKm)                   // next 5000 milestone after 21100
        assertEquals(1000, status.kmRemaining)              // 25000 - 24000
        assertEquals(Severity.OK, status.severity)
    }

    @Test fun dueSoonWithinThreshold() {
        val today = LocalDate.of(2026, 6, 1)
        val data = AppData(
            readings = listOf(OdometerReading("r", today.toEpochDay(), 4850)),
            services = listOf(ServiceRecord("s", today.minusMonths(1).toEpochDay(), 500)),
        )
        val status = ServiceSchedule.status(data, today)
        assertEquals(5000, status.dueKm)
        assertEquals(150, status.kmRemaining)
        assertEquals(Severity.SOON, status.severity)
    }
}
