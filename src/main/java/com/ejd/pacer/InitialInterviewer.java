package com.ejd.pacer;

import com.ejd.pacer.model.InitialInterviewForm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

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

    private String ask(Scanner scanner, String question) {
        System.out.print(" " + question);
        return scanner.nextLine();
    }

    private boolean askYesNo(Scanner scanner, String question) {
        System.out.print(" " + question);
        String answer = scanner.nextLine().trim().toLowerCase();
        return switch (answer) {
            case "y", "yes" -> true;
            case "n", "no" -> false;
            default -> throw new IllegalArgumentException("Invalid input: " + answer);
        };
    }

    private LocalDate askDate(Scanner scanner, String question) {
        System.out.print(" " + question);
        String date = scanner.nextLine().trim();
        try {
            // Parses the string directly since yyyy-MM-dd is the default format
            System.out.println("Successfully parsed date: " + date);
            return LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Error: Invalid date format. Please use yyyy-MM-dd.");
        }
    }

    private int askInt(Scanner scanner, String question) {
        System.out.print(" " + question);
        return scanner.nextInt();
    }
}
