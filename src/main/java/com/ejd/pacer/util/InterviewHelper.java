package com.ejd.pacer.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InterviewHelper {
    public static String ask(Scanner scanner, String question) {
        System.out.print(" " + question);
        return scanner.nextLine();
    }

    public static boolean askYesNo(Scanner scanner, String question) {
        System.out.print(" " + question);
        String answer = scanner.nextLine().trim().toLowerCase();
        return switch (answer) {
            case "y", "yes" -> true;
            case "n", "no" -> false;
            default -> throw new IllegalArgumentException("Invalid input: " + answer);
        };
    }

    public static LocalDate askDate(Scanner scanner, String question) {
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

    public static int askInt(Scanner scanner, String question) {
        System.out.print(" " + question);
        return scanner.nextInt();
    }
}
