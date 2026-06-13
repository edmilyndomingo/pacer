package com.ejd.pacer.model;

import java.time.LocalDate;

public record InitialInterviewForm(
        String runningExperience,
        boolean hasUpcomingRace,
        LocalDate eventDate,
        String distance,
        String pace,
        String goal,
        int trainingFrequency,
        String otherActivities) {
}
