package com.ejd.pacer.service;

import com.ejd.pacer.model.InitialInterviewForm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Scanner;

import static com.ejd.pacer.util.InterviewHelper.*;

@Service
@Slf4j
public class InitialInterviewer {

    public InitialInterviewForm start(Scanner scanner) {
        String runningExperience = ask(scanner, "How long have you been a runner?");
        boolean hasUpcomingRaces = askYesNo(scanner, "Are you training for a specific event/race? (Y/N)");
        LocalDate eventDate = null;
        String pace = null;
        String distance = null;
        String goal = null;
        if (hasUpcomingRaces) {
            eventDate = askDate(scanner, "When is it? (YYYY-MM-DD)");
            distance = ask(scanner, "Target distance? (e.g. 10K)");
            pace = ask(scanner, "Target pace or finish time?");
        } else {
            goal = ask(scanner, "Can you describe goal?");
        }
        String others = ask(scanner, "Any other activities? (gym, sport, physical job)");
        int trainingFrequency = askInt(scanner, "How many days/week can you train? (e.g. 3)");

        return new InitialInterviewForm(
            runningExperience,
            hasUpcomingRaces,
            eventDate,
            distance,
            pace,
            goal,
            trainingFrequency,
            others
        );
    }
}
