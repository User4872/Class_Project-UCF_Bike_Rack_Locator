package com.example.campus_bike_rack_locator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.ZonedDateTime;

/** The rule: every rack goes back to Empty at 3:00 AM Eastern. */
public class ResetScheduleTest {

    /** Epoch millis for a moment in Eastern time. */
    private static long at(int year, int month, int day, int hour, int minute) {
        return ZonedDateTime.of(year, month, day, hour, minute, 0, 0, ResetSchedule.ZONE)
                .toInstant().toEpochMilli();
    }

    // ---------- lastResetMillis ----------

    @Test
    public void afternoon_lastResetWasThisMorningAtThree() {
        assertEquals(at(2026, 11, 28, 3, 0), ResetSchedule.lastResetMillis(at(2026, 11, 28, 15, 0)));
    }

    @Test
    public void lateNight_lastResetStillThisMorning() {
        assertEquals(at(2026, 11, 28, 3, 0), ResetSchedule.lastResetMillis(at(2026, 11, 28, 23, 59)));
    }

    @Test
    public void justBeforeThreeAm_lastResetWasYesterday() {
        assertEquals(at(2026, 11, 27, 3, 0), ResetSchedule.lastResetMillis(at(2026, 11, 28, 2, 59)));
    }

    @Test
    public void atThreeAm_resetHasHappened() {
        assertEquals(at(2026, 11, 28, 3, 0), ResetSchedule.lastResetMillis(at(2026, 11, 28, 3, 0)));
    }

    @Test
    public void justAfterMidnight_noResetYet_lastWasYesterdayThreeAm() {
        assertEquals(at(2026, 11, 28, 3, 0), ResetSchedule.lastResetMillis(at(2026, 11, 29, 0, 1)) );
    }

    // ---------- effectiveStatus ----------

    @Test
    public void reportedBeforeThreeAm_showsEmptyAfterwards() {
        long reported = at(2026, 11, 28, 2, 50);
        long now = at(2026, 11, 28, 3, 1);
        assertSame(RackStatus.EMPTY, ResetSchedule.effectiveStatus(RackStatus.FULL, reported, now));
        assertTrue(ResetSchedule.wasReset(RackStatus.FULL, reported, now));
    }

    @Test
    public void reportedAfterThreeAm_keepsItsStatusAllDay() {
        long reported = at(2026, 11, 28, 3, 5);
        long now = at(2026, 11, 28, 23, 30);
        assertSame(RackStatus.FULL, ResetSchedule.effectiveStatus(RackStatus.FULL, reported, now));
        assertFalse(ResetSchedule.wasReset(RackStatus.FULL, reported, now));
    }

    @Test
    public void reportedLateEvening_clearedAtThreeAm() {
        long reported = at(2026, 11, 27, 23, 59);
        assertSame(RackStatus.EMPTY,
                ResetSchedule.effectiveStatus(RackStatus.NEARLY_FULL, reported, at(2026, 11, 28, 3, 1)));
    }

    @Test
    public void reportedLateEvening_stillShownBeforeThreeAm() {
        long reported = at(2026, 11, 27, 23, 59);
        assertSame(RackStatus.NEARLY_FULL,
                ResetSchedule.effectiveStatus(RackStatus.NEARLY_FULL, reported, at(2026, 11, 28, 2, 30)));
    }

    @Test
    public void reportedExactlyAtResetTime_isNotWiped() {
        long reported = at(2026, 11, 28, 3, 0);
        assertSame(RackStatus.HALF,
                ResetSchedule.effectiveStatus(RackStatus.HALF, reported, at(2026, 11, 28, 12, 0)));
    }

    @Test
    public void reportedYesterdayAfternoon_isWipedThisMorning() {
        long reported = at(2026, 11, 27, 16, 0);
        assertSame(RackStatus.EMPTY,
                ResetSchedule.effectiveStatus(RackStatus.LOW, reported, at(2026, 11, 28, 8, 0)));
    }

    @Test
    public void neverReportedRack_staysNull() {
        assertNull(ResetSchedule.effectiveStatus(null, 0, at(2026, 11, 28, 16, 0)));
        assertFalse(ResetSchedule.wasReset(null, 0, at(2026, 11, 28, 16, 0)));
    }

    // ---------- label and clock changes ----------

    @Test
    public void label_isAlwaysThreeAm() {
        assertEquals("3:00 AM", ResetSchedule.lastResetLabel(at(2026, 11, 28, 9, 0)));
        assertEquals("3:00 AM", ResetSchedule.lastResetLabel(at(2026, 11, 28, 1, 0)));
    }

    @Test
    public void usesEasternTime_acrossDaylightSavingChange() {
        // Clocks spring forward on March 8, 2026 (2:00 AM jumps to 3:00 AM); the reset is still at 3:00 AM.
        assertEquals(at(2026, 3, 8, 3, 0), ResetSchedule.lastResetMillis(at(2026, 3, 8, 10, 0)));
        // Clocks fall back on November 1, 2026.
        assertEquals(at(2026, 11, 1, 3, 0), ResetSchedule.lastResetMillis(at(2026, 11, 1, 10, 0)));
    }
}