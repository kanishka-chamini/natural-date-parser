package lk.kanishka.naturaldates.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Represents the result of a natural language date/time parse.
 * Supports both date-only and date-time results, along with confidence and matched rule.
 */
public class ParseResult {
    private final String original;
    private final Optional<LocalDate> date;
    private final Optional<LocalDateTime> dateTime;
    private final String matchedRule;
    private final double confidence;

    private ParseResult(String original, Optional<LocalDate> date, Optional<LocalDateTime> dateTime,
                        String matchedRule, double confidence) {
        this.original = original;
        this.date = date;
        this.dateTime = dateTime;
        this.matchedRule = matchedRule;
        this.confidence = confidence;
    }

    /** Factory for date-only result */
    public static ParseResult ofDate(String original, LocalDate date) {
        return new ParseResult(original, Optional.of(date), Optional.empty(), "date", 0.9);
    }

    /** Factory for datetime result */
    public static ParseResult ofDateTime(String original, LocalDateTime dateTime) {
        return new ParseResult(original, Optional.empty(), Optional.of(dateTime), "datetime", 0.95);
    }

    /** Factory for rule-based date */
    public static ParseResult dateOnly(String original, LocalDate date, String rule, double confidence) {
        return new ParseResult(original, Optional.of(date), Optional.empty(), rule, confidence);
    }

    /** Factory for rule-based datetime */
    public static ParseResult dateTime(String original, LocalDateTime dt, String rule, double confidence) {
        return new ParseResult(original, Optional.empty(), Optional.of(dt), rule, confidence);
    }

    /** Factory for unspecified/unrecognized input */
    public static ParseResult unspecified(String original) {
        return new ParseResult(original, Optional.empty(), Optional.empty(), "unspecified", 0.0);
    }

    // Getters
    public Optional<LocalDate> getDate() { return date; }
    public Optional<LocalDateTime> getDateTime() { return dateTime; }
    public String getMatchedRule() { return matchedRule; }
    public double getConfidence() { return confidence; }
    public String getOriginal() { return original; }

    /** Utility: check if this result includes a time component */
    public boolean hasTime() {
        return dateTime.isPresent();
    }

    /** Utility: check if parsing was successful */
    public boolean isResolved() {
        return date.isPresent() || dateTime.isPresent();
    }

    @Override
    public String toString() {
        return "ParseResult{" +
                "original='" + original + '\'' +
                ", date=" + date.map(LocalDate::toString).orElse("N/A") +
                ", dateTime=" + dateTime.map(LocalDateTime::toString).orElse("N/A") +
                ", rule='" + matchedRule + '\'' +
                ", confidence=" + confidence +
                '}';
    }
}
