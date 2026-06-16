package com.ejd.pacer;

import com.ejd.pacer.activity.Activity;
import com.ejd.pacer.activity.ActivityCsvParser;
import com.ejd.pacer.model.InitialInterviewForm;
import com.ejd.pacer.service.InitialInterviewer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

import static com.ejd.pacer.util.InterviewHelper.ask;

@Slf4j
@SpringBootApplication
@RequiredArgsConstructor
public class PacerApplication implements CommandLineRunner {
    private final ChatClient chatClient;
    private final InitialInterviewer initialInterviewer;
    private final ActivityCsvParser csvParser;

    static void main(String[] args) {
        SpringApplication.run(PacerApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        printBanner();
        try (Scanner scanner = new Scanner(System.in)) {
            log.info("Hi there! Let's start with an interview.");
            InitialInterviewForm input = initialInterviewer.start(scanner);
            String filePath = ask(scanner, "Additional record file path: ");
            Path absoluteFilePath = Path.of(filePath);
            List<Activity> activities = csvParser.parse(absoluteFilePath);
        }
    }

    private void printBanner() {
        // ASCII art. Note: '\' is an escape char in Java strings, so every
        // backslash in the art is written as '\\'. Edit freely.
        String[] banner = {
                "",
                "   ____   _    ____ _____ ____",
                "  |  _ \\ / \\  / ___| ____|  _ \\",
                "  | |_) / _ \\| |   |  _| | |_) |",
                "  |  __/ ___ \\ |___| |___|  _ <",
                "  |_|  /_/   \\_\\____|_____|_| \\_\\",
                "",
                "            your local running coach  \u00B7  v0.1",
                "",
                "                 __",
                "              __/  \\___",
                "             |  o      \\________________",
                "             |  o   //// ////            \\_______",
                "            /      //// ////                      \\___   . . zoom!",
                "           /  '--_ //// ////___________               \\",
                "          |      '////_////           '''---.__________|",
                "          |________////_////_____________________________",
                "          |______________________________________________|",
                "           \\_/\\_/\\_/\\_/\\_/\\_/\\_/\\_/\\_/\\_/\\_/\\_/\\_/\\_/\\_/\\_/",
                "",
                "  Ask anything about running. Type 'exit' to quit.",
                ""
        };
        for (String line : banner) {
            log.info(line);
        }
    }
}
