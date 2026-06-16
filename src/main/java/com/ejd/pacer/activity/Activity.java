package com.ejd.pacer.activity;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * One activity from the export, narrowed to the fields a running coach actually
 * uses. The Garmin CSV has ~38 columns; we keep the handful that matter and drop
 * the rest (power, cadence, vertical oscillation, etc.) — add them here later if
 * you want them.
 *
 * Optional numeric fields are boxed (Integer / Duration) and may be null when the
 * source had "--" (e.g. pace and HR are absent for strength sessions).
 */
public record Activity(
        ActivityType type,
        LocalDateTime dateTime,
        String title,
        double distanceKm,
        Duration duration,
        Integer avgHr,
        Integer maxHr,
        Duration avgPacePerKm,
        Integer totalAscentM,
        Integer calories
) {

    public boolean isRun() {
        return type == ActivityType.RUNNING;
    }

    public LocalDate date() {
        return dateTime.toLocalDate();
    }
}
