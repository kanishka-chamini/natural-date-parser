package lk.kanishka.naturaldates.context;

import lk.kanishka.naturaldates.model.ParseResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles human contextual time phrases like:
 * "morning", "evening", "after lunch", "before dawn", etc.
 * Supports both English and Sinhala phrases.
 */
public class ContextualTimeHandler {


    private final Map<String, Integer> timeMap = new HashMap<>();

    private final Map<String, String> phraseAliases = new HashMap<>();


    private static final Pattern NUMERIC_TIME_PATTERN =
            Pattern.compile("(\\d{1,2})(?:[:.]?(\\d{1,2}))?");

    public ContextualTimeHandler() {
        loadBaseMappings();
    }

    /**
     * Parses contextual phrases and numeric times (both English + Sinhala)
     */
    public Optional<ParseResult> apply(String input, LocalDate baseDate) {
        if (input == null || input.isBlank()) return Optional.empty();

        String text = input.trim().toLowerCase();


        for (Map.Entry<String, Integer> entry : timeMap.entrySet()) {
            String keyword = entry.getKey();
            if (text.contains(keyword)) {

                int hour = entry.getValue();
                int minute = 0;

                Matcher m = NUMERIC_TIME_PATTERN.matcher(text.replace(keyword, "").trim());
                if (m.find()) {
                    hour = Integer.parseInt(m.group(1));
                    if (m.group(2) != null) {
                        try {
                            minute = Integer.parseInt(m.group(2));
                        } catch (NumberFormatException ignored) {}
                    }


                    if (isPmContext(keyword) && hour < 12) hour += 12;
                }

                LocalDateTime dateTime = baseDate.atTime(hour % 24, minute);
                return Optional.of(ParseResult.dateTime(input, dateTime, "contextual-time", 0.93));
            }
        }

        for (Map.Entry<String, String> alias : phraseAliases.entrySet()) {
            if (text.contains(alias.getKey())) {
                String mapped = alias.getValue();
                if (timeMap.containsKey(mapped)) {
                    int hour = timeMap.get(mapped);
                    int minute = 0;

                    Matcher m = NUMERIC_TIME_PATTERN.matcher(text.replace(alias.getKey(), "").trim());
                    if (m.find()) {
                        hour = Integer.parseInt(m.group(1));
                        if (m.group(2) != null) {
                            try {
                                minute = Integer.parseInt(m.group(2));
                            } catch (NumberFormatException ignored) {}
                        }
                        if (isPmContext(mapped) && hour < 12) hour += 12;
                    }

                    LocalDateTime dateTime = baseDate.atTime(hour % 24, minute);
                    return Optional.of(ParseResult.dateTime(input, dateTime, "contextual-alias", 0.92));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Identifies if a keyword implies PM context (Sinhala + English)
     */
    private boolean isPmContext(String keyword) {
        return switch (keyword) {
            case "afternoon", "evening", "night", "pm",
                 "පස්වරු", "සවස", "රාත්‍රී", "අද රාත්‍රී" -> true;
            default -> false;
        };
    }

    /**
     * Load English + Sinhala direct time words and aliases
     */
    private void loadBaseMappings() {
        // ----------------------------

        // ----------------------------
        timeMap.put("morning", 9);
        timeMap.put("noon", 12);
        timeMap.put("afternoon", 15);
        timeMap.put("evening", 18);
        timeMap.put("night", 21);
        timeMap.put("midnight", 0);
        timeMap.put("dawn", 5);
        timeMap.put("sunrise", 6);
        timeMap.put("sunset", 18);
        timeMap.put("tonight", 20);

        // ----------------------------

        // ----------------------------
        timeMap.put("උදේ", 9);
        timeMap.put("පෙරවරු", 9);
        timeMap.put("දවල්", 12);
        timeMap.put("පස්වරු", 15);
        timeMap.put("සවස", 18);
        timeMap.put("රාත්‍රී", 21);
        timeMap.put("මධ්‍යරෑ", 0);
        timeMap.put("අරුණෝදය", 6);
        timeMap.put("අවසාන ආරෝහණය", 18);
        timeMap.put("අද රාත්‍රී", 20);

        // ----------------------------

        // ----------------------------
        phraseAliases.put("after lunch", "afternoon");
        phraseAliases.put("before dawn", "dawn");
        phraseAliases.put("early morning", "morning");
        phraseAliases.put("late night", "night");
        phraseAliases.put("late evening", "night");
        phraseAliases.put("before sunset", "evening");

        // ----------------------------

        // ----------------------------
        phraseAliases.put("උදේ පසුව", "morning");
        phraseAliases.put("දවල් පසුව", "afternoon");
        phraseAliases.put("රාත්‍රී පෙර", "night");
    }
}
