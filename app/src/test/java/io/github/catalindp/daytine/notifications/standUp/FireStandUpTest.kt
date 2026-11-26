package io.github.catalindp.daytine.notifications.standUp

import io.github.catalindp.daytine.fakes.FakeReminderNotifier
import io.github.catalindp.daytine.model.StandUpConfig
import io.github.catalindp.daytine.model.StandUpInterval
import io.github.catalindp.daytine.notifications.ReminderNotifier
import io.github.catalindp.daytine.notifications.StandUpReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FireStandUpTest {

    private val config = StandUpConfig(interval = StandUpInterval.TWO)

    private class RecordingScheduler : StandUpReminderScheduler {
        val rescheduled = mutableListOf<StandUpConfig>()
        override fun reschedule(config: StandUpConfig) { rescheduled += config }
        override fun cancel() = Unit
    }

    @Test
    fun fireStandUp_armsNextAlarm() {
        val scheduler = RecordingScheduler()

        fireStandUp(config, scheduler, FakeReminderNotifier())

        assertEquals(listOf(config), scheduler.rescheduled)
    }

    @Test
    fun fireStandUp_notifierFails_nextAlarmIsStillArmed() {
        val scheduler = RecordingScheduler()
        val failingNotifier = object : ReminderNotifier by FakeReminderNotifier() {
            override fun showStandUp() = throw IllegalStateException("post failed")
        }

        assertThrows(IllegalStateException::class.java) {
            fireStandUp(config, scheduler, failingNotifier)
        }

        assertEquals(listOf(config), scheduler.rescheduled)
    }
}
