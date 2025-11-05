package lk.kanishka.naturaldates.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public class ParserResponse {
    private final String original;
    private final Optional<LocalDate> date;
    private final Optional<LocalDateTime> dateTime;
    private final String matchedRule;
    private final double confidence;
    private final String note;
    private final boolean hasNote;

    public ParserResponse(String original, Optional<LocalDate> date, Optional<LocalDateTime> dateTime,
                          String matchedRule, double confidence, String note) {
        this.original = original;
        this.date = date;
        this.dateTime = dateTime;
        this.matchedRule = matchedRule;
        this.confidence = confidence;
        this.note = (note == null || note.isBlank())
                ? "No details provided"
                : note;
        this.hasNote = !this.note.isBlank();
    }

    // For responses with only a date
    public static ParserResponse dateOnly(String original, LocalDate d, String rule, double conf) {
        return new ParserResponse(original, Optional.of(d), Optional.empty(), rule, conf, "Detected date: " + d);
    }

    // For responses with a full datetime
    public static ParserResponse dateTime(String original, LocalDateTime dt, String rule, double conf) {
        return new ParserResponse(original, Optional.empty(), Optional.of(dt), rule, conf, "Detected datetime: " + dt);
    }

    // For unrecognized or fallback inputs
    public static ParserResponse unspecified(String original) {
        String fallbackNote = "No match found — fallback contextual-time used.";
        return new ParserResponse(
                original,
                Optional.empty(),
                Optional.empty(),
                "contextual-time",
                0.4,
                fallbackNote
        );
    }

    // Getters
    public String getOriginal() {
        return original;
    }

    public Optional<LocalDate> getDate() {
        return date;
    }

    public Optional<LocalDateTime> getDateTime() {
        return dateTime;
    }

    public String getMatchedRule() {
        return matchedRule;
    }

    public double getConfidence() {
        return confidence;
    }

    public String getNote() {
        return note;
    }

    public boolean hasNote() {
        // Simply check if note is non-empty; now fallback notes will count
        return note != null && !note.isBlank();
    }
}
