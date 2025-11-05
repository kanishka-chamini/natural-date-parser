package lk.kanishka.naturaldates.parser.Rules;

import lk.kanishka.naturaldates.model.ParseResult;
import lk.kanishka.naturaldates.parser.Normalizer;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WeekdayRule implements DateRule {

    private static final Pattern NEXT_WEEKDAY =
            Pattern.compile("\\b(next|coming)\\s+(monday|tuesday|wednesday|thursday|friday|saturday|sunday)\\b",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern LAST_WEEKDAY =
            Pattern.compile("\\blast\\s+(monday|tuesday|wednesday|thursday|friday|saturday|sunday)\\b",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern THIS_WEEKDAY =
            Pattern.compile("\\bthis\\s+(monday|tuesday|wednesday|thursday|friday|saturday|sunday)\\b",
                    Pattern.CASE_INSENSITIVE);

    private static final String[] SINHALA_WEEKDAYS = {
            "සඳුදා", "අඟහරුවාදා", "බදාදා", "බ්‍රහස්පතින්දා", "සිකුරාදා", "සෙනසුරාදා", "ඉරිදා"
    };
    private static final String[] SINHALA_SHORT = {
            "සඳු", "අග", "බදා", "බ්‍රහස්පතින්", "සිකු", "සෙන", "ඉරි"
    };

    private static DayOfWeek sinhalaToDay(String word) {
        for (int i = 0; i < SINHALA_WEEKDAYS.length; i++) {
            if (word.equals(SINHALA_WEEKDAYS[i]) || word.equals(SINHALA_SHORT[i])) {
                return DayOfWeek.of(i + 1);
            }
        }
        return null;
    }

    @Override
    public Optional<ParseResult> apply(String text, LocalDate baseDate) {
        if (text == null || text.isBlank()) return Optional.empty();

        String normalized = Normalizer.normalize(text, "si");

        Matcher m = NEXT_WEEKDAY.matcher(normalized);
        if (m.find() && m.groupCount() >= 2) {
            DayOfWeek target = DayOfWeek.valueOf(m.group(2).toUpperCase());
            int diff = (target.getValue() - baseDate.getDayOfWeek().getValue() + 7) % 7;
            if (diff == 0) diff = 7;
            return Optional.of(ParseResult.dateOnly(text, baseDate.plusDays(diff), "next-weekday", 0.98));
        }

        m = LAST_WEEKDAY.matcher(normalized);
        if (m.find() && m.groupCount() >= 1) {
            DayOfWeek target = DayOfWeek.valueOf(m.group(1).toUpperCase());
            int diff = (baseDate.getDayOfWeek().getValue() - target.getValue() + 7) % 7;
            if (diff == 0) diff = 7;
            return Optional.of(ParseResult.dateOnly(text, baseDate.minusDays(diff), "last-weekday", 0.97));
        }

        m = THIS_WEEKDAY.matcher(normalized);
        if (m.find() && m.groupCount() >= 1) {
            DayOfWeek target = DayOfWeek.valueOf(m.group(1).toUpperCase());
            int diff = (target.getValue() - baseDate.getDayOfWeek().getValue() + 7) % 7;
            LocalDate targetDate = baseDate.plusDays(diff);
            return Optional.of(ParseResult.dateOnly(text, targetDate, "this-weekday", 0.96));
        }

        String[] words = normalized.split("\\s+");
        boolean isNext = false;
        boolean isLast = false;

        for (String w : words) {
            if (w.equals("ඉදිරි") || w.equals("ඊළඟ") || w.equals("අගාමී") || w.equals("ඉදිරියට"))
                isNext = true;
            if (w.equals("ගිය") || w.equals("පසුගිය"))
                isLast = true;
        }

        for (String word : words) {
            DayOfWeek target = sinhalaToDay(word);
            if (target != null) {
                int diff = (target.getValue() - baseDate.getDayOfWeek().getValue() + 7) % 7;
                if (diff == 0) diff = 7;

                LocalDate date;
                String type;

                if (isNext) {
                    date = baseDate.plusDays(diff);
                    type = "next-weekday (Sinhala)";
                } else if (isLast) {
                    date = baseDate.minusDays(diff);
                    type = "last-weekday (Sinhala)";
                } else {
                    date = baseDate.plusDays(diff);
                    type = "weekday (Sinhala)";
                }

                return Optional.of(ParseResult.dateOnly(text, date, type, 0.95));
            }
        }

        return Optional.empty();
    }
}
