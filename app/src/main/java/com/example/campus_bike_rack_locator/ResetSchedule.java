package com.example.campus_bike_rack_locator;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * The daily reset rule: rack occupancy goes back to Empty every day at 3:00 AM (Eastern time).
 */
public final class ResetSchedule
{

    public static final ZoneId ZONE = ZoneId.of("America/New_York");
    private static final int[] RESET_HOURS = {3};

    private ResetSchedule() { }

    // The most recent reset at or before the given moment, in epoch millis.
    public static long lastResetMillis(long nowMillis)
    {
        ZonedDateTime now = Instant.ofEpochMilli(nowMillis).atZone(ZONE);
        LocalDate day = now.toLocalDate();
        for (int i = RESET_HOURS.length - 1; i >= 0; i--)
        {
            ZonedDateTime reset = day.atTime(RESET_HOURS[i], 0).atZone(ZONE);
            if (!reset.isAfter(now)) return reset.toInstant().toEpochMilli();
        }
        // Earlier than today's first reset: the last one was yesterday.
        return day.minusDays(1).atTime(RESET_HOURS[RESET_HOURS.length - 1], 0)
                .atZone(ZONE).toInstant().toEpochMilli();
    }
    public static boolean wasReset(RackStatus stored, long lastReportMillis, long nowMillis)
    {
        return stored != null && lastReportMillis > 0 && lastReportMillis < lastResetMillis(nowMillis);
    }


     // Racks nobody has ever reported stay null ("no reports yet").
    public static RackStatus effectiveStatus(RackStatus stored, long lastReportMillis, long nowMillis)
    {
        return wasReset(stored, lastReportMillis, nowMillis) ? RackStatus.EMPTY : stored;
    }

    public static String lastResetLabel(long nowMillis)
    {
        int hour = Instant.ofEpochMilli(lastResetMillis(nowMillis)).atZone(ZONE).getHour();
        String suffix = hour < 12 ? "AM" : "PM";
        int display = hour % 12 == 0 ? 12 : hour % 12;
        return display + ":00 " + suffix;
    }
}