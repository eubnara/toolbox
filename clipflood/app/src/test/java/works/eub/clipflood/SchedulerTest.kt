package works.eub.clipflood

import java.util.Calendar
import java.util.GregorianCalendar
import org.junit.Assert.assertEquals
import org.junit.Test

class SchedulerTest {

    private fun at(day: Int, h: Int, m: Int, s: Int = 0): Calendar =
        GregorianCalendar(2026, Calendar.DECEMBER, day, h, m, s)

    private fun assertNext(expected: Calendar, now: Calendar, h: Int, m: Int) =
        assertEquals(expected.time, Scheduler.nextRunAfter(now, h, m).time)

    @Test
    fun laterToday() = assertNext(at(27, 2, 0), at(27, 1, 59, 59), 2, 0)

    @Test
    fun tomorrowWhenAlreadyPassed() = assertNext(at(28, 2, 0), at(27, 2, 0, 5), 2, 0)

    @Test
    fun tomorrowWhenExactlyNow() = assertNext(at(28, 2, 0), at(27, 2, 0), 2, 0)

    @Test
    fun rollsOverYearEnd() =
        assertNext(GregorianCalendar(2027, Calendar.JANUARY, 1, 2, 0), at(31, 23, 0), 2, 0)

    @Test
    fun countIsClamped() {
        assertEquals(Scheduler.MIN_COUNT, Scheduler.clampCount(-5))
        assertEquals(70, Scheduler.clampCount(70))
        assertEquals(Scheduler.MAX_COUNT, Scheduler.clampCount(9999))
    }
}
