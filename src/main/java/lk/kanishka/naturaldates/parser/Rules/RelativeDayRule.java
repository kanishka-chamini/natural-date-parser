package lk.kanishka.naturaldates.parser.Rules;

import lk.kanishka.naturaldates.model.ParseResult;

import java.time.LocalDate;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RelativeDayRule implements DateRule {


    private static final Pattern IN_DAYS = Pattern.compile("\\b(in)\\s+(\\d+)\\s+days?\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern IN_WEEKS = Pattern.compile("\\b(in)\\s+(\\d+)\\s+weeks?\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern AGO_DAYS = Pattern.compile("\\b(\\d+)\\s+days?\\s+ago\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern AGO_WEEKS = Pattern.compile("\\b(\\d+)\\s+weeks?\\s+ago\\b", Pattern.CASE_INSENSITIVE);


    private static final Pattern SINHALA_IN_DAYS = Pattern.compile("දින\\s*(\\d+)\\s*(කින්|ට පස්සේ|ට පසු)");
    private static final Pattern SINHALA_IN_WEEKS = Pattern.compile("සති\\s*(\\d+)\\s*(කින්|ට පස්සේ|ට පසු)");
    private static final Pattern SINHALA_AGO_DAYS = Pattern.compile("දින\\s*(\\d+)\\s*(කට පෙර|පෙර|අයට පෙර)");
    private static final Pattern SINHALA_AGO_WEEKS = Pattern.compile("සති\\s*(\\d+)\\s*(කට පෙර|පෙර|අයට පෙර)");

    @Override
    public Optional<ParseResult> apply(String text, LocalDate baseDate) {
        if (text == null || text.isBlank()) return Optional.empty();

        text = text.trim().toLowerCase();


        if (text.matches(".*\\btoday\\b.*"))
            return Optional.of(ParseResult.dateOnly(text, baseDate, "today", 1.0));

        if (text.matches(".*\\btomorrow\\b.*"))
            return Optional.of(ParseResult.dateOnly(text, baseDate.plusDays(1), "tomorrow", 1.0));

        if (text.matches(".*\\byesterday\\b.*"))
            return Optional.of(ParseResult.dateOnly(text, baseDate.minusDays(1), "yesterday", 1.0));

        Matcher m = IN_DAYS.matcher(text);
        if (m.find()) {
            int d = Integer.parseInt(m.group(2));
            return Optional.of(ParseResult.dateOnly(text, baseDate.plusDays(d), "in N days", 0.95));
        }

        m = IN_WEEKS.matcher(text);
        if (m.find()) {
            int w = Integer.parseInt(m.group(2));
            return Optional.of(ParseResult.dateOnly(text, baseDate.plusWeeks(w), "in N weeks", 0.95));
        }

        m = AGO_DAYS.matcher(text);
        if (m.find()) {
            int d = Integer.parseInt(m.group(1));
            return Optional.of(ParseResult.dateOnly(text, baseDate.minusDays(d), "N days ago", 0.95));
        }

        m = AGO_WEEKS.matcher(text);
        if (m.find()) {
            int w = Integer.parseInt(m.group(1));
            return Optional.of(ParseResult.dateOnly(text, baseDate.minusWeeks(w), "N weeks ago", 0.95));
        }


        if (text.contains("අද"))
            return Optional.of(ParseResult.dateOnly(text, baseDate, "today (Sinhala)", 1.0));

        if (text.contains("හෙට"))
            return Optional.of(ParseResult.dateOnly(text, baseDate.plusDays(1), "tomorrow (Sinhala)", 1.0));

        if (text.contains("ඊයේ"))
            return Optional.of(ParseResult.dateOnly(text, baseDate.minusDays(1), "yesterday (Sinhala)", 1.0));

        m = SINHALA_IN_DAYS.matcher(text);
        if (m.find()) {
            int d = Integer.parseInt(m.group(1));
            return Optional.of(ParseResult.dateOnly(text, baseDate.plusDays(d), "in N days (Sinhala)", 0.96));
        }

        m = SINHALA_IN_WEEKS.matcher(text);
        if (m.find()) {
            int w = Integer.parseInt(m.group(1));
            return Optional.of(ParseResult.dateOnly(text, baseDate.plusWeeks(w), "in N weeks (Sinhala)", 0.96));
        }

        m = SINHALA_AGO_DAYS.matcher(text);
        if (m.find()) {
            int d = Integer.parseInt(m.group(1));
            return Optional.of(ParseResult.dateOnly(text, baseDate.minusDays(d), "N days ago (Sinhala)", 0.96));
        }

        m = SINHALA_AGO_WEEKS.matcher(text);
        if (m.find()) {
            int w = Integer.parseInt(m.group(1));
            return Optional.of(ParseResult.dateOnly(text, baseDate.minusWeeks(w), "N weeks ago (Sinhala)", 0.96));
        }

        return Optional.empty();
    }
}
