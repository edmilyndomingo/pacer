package com.ejd.pacer.activity;

/**
 * The kinds of activity found in a Garmin export. Running is what we analyze;
 * the others count as "other activities" / cross-training load.
 */
public enum ActivityType {
    RUNNING,
    WALKING,
    STRENGTH_TRAINING,
    CYCLING,
    OTHER;

    /**
     * Map Garmin's "Activity Type" text (e.g. "Strength Training") to an enum.
     */
    public static ActivityType fromCsv(String raw) {
        if (raw == null) {
            return OTHER;
        }
        return switch (raw.trim().toLowerCase()) {
            case "running" -> RUNNING;
            case "walking" -> WALKING;
            case "strength training" -> STRENGTH_TRAINING;
            case "cycling" -> CYCLING;
            default -> OTHER;
        };
    }
}