package com.ejd.pacer.activity;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Component
public class ActivityCsvParser {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public List<Activity> parse(Path csvPath) {
        try (Reader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            return parse(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read activities file: " + csvPath, e);
        }
    }

    public List<Activity> parse(Reader reader) throws IOException {
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreSurroundingSpaces(true)
                .setTrim(true)
                .build();

        List<Activity> activities = new ArrayList<>();
        try (CSVParser parser = format.parse(reader)) {
            for (CSVRecord r : parser) {
                try {
                    activities.add(toActivity(r));
                } catch (Exception ex) {
                    log.warn("Skipping unparseable row {}: {}", r.getRecordNumber(), ex.getMessage());
                }
            }
        }
        activities.sort(Comparator.comparing(Activity::dateTime));
        log.debug("Parsed {} activities from CSV", activities.size());
        return activities;
    }

    private Activity toActivity(CSVRecord r) {
        return new Activity(
            ActivityType.fromCsv(r.get("Activity Type")),
            LocalDateTime.parse(r.get("Date"), DATE_FMT),
            r.get("Title"),
            parseDouble(r.get("Distance")),
            parseDuration(r.get("Time")),
            parseInt(r.get("Avg HR")),
            parseInt(r.get("Max HR")),
            parsePace(r.get("Avg Pace")),
            parseInt(r.get("Total Ascent")),
            parseInt(r.get("Calories"))
        );
    }

    // ---- field parsing helpers -------------------------------------------------

    /** "--" or blank -> true (treat as missing). */
    private static boolean isBlank(String v) {
        return v == null || v.isBlank() || v.equals("--");
    }

    private static double parseDouble(String v) {
        if (isBlank(v)) {
            return 0.0;
        }
        return Double.parseDouble(v.replace(",", ""));
    }

    /** Integers may carry thousands separators, e.g. "14,132". */
    private static Integer parseInt(String v) {
        if (isBlank(v)) {
            return null;
        }
        return Integer.valueOf(v.replace(",", "").trim());
    }

    /** "HH:MM:SS" or "MM:SS" (fractional seconds tolerated) -> Duration. */
    private static Duration parseDuration(String v) {
        if (isBlank(v)) {
            return null;
        }
        String[] parts = v.split(":");
        try {
            if (parts.length == 3) {
                long h = Long.parseLong(parts[0]);
                long m = Long.parseLong(parts[1]);
                long s = (long) Double.parseDouble(parts[2]);
                return Duration.ofHours(h).plusMinutes(m).plusSeconds(s);
            } else if (parts.length == 2) {
                long m = Long.parseLong(parts[0]);
                long s = (long) Double.parseDouble(parts[1]);
                return Duration.ofMinutes(m).plusSeconds(s);
            }
        } catch (NumberFormatException ignored) {
            // fall through
        }
        return null;
    }

    /** Pace is "M:SS" per km -> Duration. */
    private static Duration parsePace(String v) {
        if (isBlank(v)) {
            return null;
        }
        String[] parts = v.split(":");
        if (parts.length == 2) {
            try {
                long m = Long.parseLong(parts[0]);
                long s = Long.parseLong(parts[1]);
                return Duration.ofMinutes(m).plusSeconds(s);
            } catch (NumberFormatException ignored) {
                // fall through
            }
        }
        return null;
    }
}
