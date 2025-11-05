package lk.kanishka.naturaldates.parser.Rules;

import lk.kanishka.naturaldates.context.ContextualTimeHandler;
import lk.kanishka.naturaldates.model.ParseResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TimeRule implements DateRule {


    private static final Pattern TIME_12H =
            Pattern.compile("\\b(1[0-2]|0?[1-9])(?::([0-5][0-9]))?\\s*(am|pm)\\b", Pattern.CASE_INSENSITIVE);


    private static final Pattern TIME_24H =
            Pattern.compile("\\b([01]?\\d|2[0-3]):([0-5]\\d)\\b");

    private static final Pattern SINHALA_TIME_WORDS =
            Pattern.compile("(උදේ|මධ්‍යහ්නය|සවස|රාත්‍රී|අළුයම)");

    private final ContextualTimeHandler contextHandler = new ContextualTimeHandler();

    @Override
    public Optional<ParseResult> apply(String text, LocalDate baseDate) {
        if (text == null || text.isBlank()) return Optional.empty();

        String normalized = text.trim().toLowerCase();


        Matcher m = TIME_12H.matcher(normalized);
        if (m.find()) {
            int hour = Integer.parseInt(m.group(1));
            int minute = (m.group(2) != null) ? Integer.parseInt(m.group(2)) : 0;
            String ampm = m.group(3);

            if ("pm".equals(ampm) && hour != 12) hour += 12;
            if ("am".equals(ampm) && hour == 12) hour = 0;

            LocalDateTime dateTime = LocalDateTime.of(baseDate,
                    java.time.LocalTime.of(hour, minute));

            return Optional.of(ParseResult.dateTime(text, dateTime, "time-12h", 0.99));
        }


        m = TIME_24H.matcher(normalized);
        if (m.find()) {
            int hour = Integer.parseInt(m.group(1));
            int minute = Integer.parseInt(m.group(2));

            LocalDateTime dateTime = LocalDateTime.of(baseDate,
                    java.time.LocalTime.of(hour, minute));

            return Optional.of(ParseResult.dateTime(text, dateTime, "time-24h", 0.98));
        }

        m = SINHALA_TIME_WORDS.matcher(text);
        if (m.find()) {
            String timeWord = m.group(1);
            int hour = 9;
            double confidence = 0.9;

            switch (timeWord) {
                case "උදේ": hour = 9; break;
                case "මධ්‍යහ්නය": hour = 12; break;
                case "සවස": hour = 17; break;
                case "රාත්‍රී": hour = 21; break;
                case "අළුයම": hour = 5; break;
            }

            LocalDateTime dateTime = LocalDateTime.of(baseDate, java.time.LocalTime.of(hour, 0));
            return Optional.of(ParseResult.dateTime(text, dateTime, "time-sinhala", confidence));
        }

        Optional<ParseResult> contextResult = contextHandler.apply(text, baseDate);
        if (contextResult.isPresent()) {
            return contextResult;
        }

        return Optional.empty();
    }
}
