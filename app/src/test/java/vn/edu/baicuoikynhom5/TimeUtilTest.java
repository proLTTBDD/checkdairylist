package vn.edu.baicuoikynhom5;

import org.junit.Test;
import vn.edu.baicuoikynhom5.api.Models;
import static org.junit.Assert.*;

public class TimeUtilTest {

    @Test
    public void testHhmm() {
        assertEquals("14:30", TimeUtil.hhmm("14:30:00"));
        assertEquals("09:05", TimeUtil.hhmm("09:05"));
        assertNull(TimeUtil.hhmm(null));
        assertNull(TimeUtil.hhmm("9:00"));
    }

    @Test
    public void testDurationFormatting() {
        assertEquals("1 phút", TimeUtil.duration(0));
        assertEquals("15 phút", TimeUtil.duration(15 * 60_000L));
        assertEquals("2 giờ 5 phút", TimeUtil.duration(125 * 60_000L));
        assertEquals("1 ngày 2 giờ", TimeUtil.duration(26 * 60 * 60_000L));
    }

    @Test
    public void testCountdownDone() {
        Models.Task task = new Models.Task();
        task.status = "DONE";
        task.taskDate = "2020-01-01";
        task.taskTime = "08:00:00";
        TimeUtil.Countdown cd = TimeUtil.countdown(task);
        assertEquals(TimeUtil.STATE_DONE, cd.state);
        assertEquals("Đã hoàn thành", cd.text);
    }

    @Test
    public void testDueMillisInvalidOrNull() {
        assertEquals(-1, TimeUtil.dueMillis(null, "09:00"));
        assertEquals(-1, TimeUtil.dueMillis("2026-11-27", null));
        assertTrue(TimeUtil.dueMillis("2026-11-27", "09:00:00") > 0);
    }
}
