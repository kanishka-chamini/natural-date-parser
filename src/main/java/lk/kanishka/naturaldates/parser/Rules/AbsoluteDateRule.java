package lk.kanishka.naturaldates.parser.Rules;

import lk.kanishka.naturaldates.model.ParseResult;
import lk.kanishka.naturaldates.parser.Normalizer;

import java.time.LocalDate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class AbsoluteDateRule implements DateRule {


    private static final Pattern YMD = Pattern.compile("\\b(\\d{4})[/-](\\d{1,2})[/-](\\d{1,2})\\b");
    private static final Pattern DMY = Pattern.compile("\\b(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})\\b");
    private static final Pattern TEXTUAL =
            Pattern.compile("\\b(\\d{1,2})\\s+([A-Za-z]+)\\s+(\\d{4})\\b");


    private static final Pattern SINHALA_TEXTUAL =
            Pattern.compile("\\b(\\d{1,2})\\s+([\\p{L}]+)\\s+(\\d{4})\\b");

    private static final Map<String, Integer> SINHALA_MONTHS = new HashMap<>();

    static {

        SINHALA_MONTHS.put("ජනවාරි", 1);
        SINHALA_MONTHS.put("පෙබරවාරි", 2);
        SINHALA_MONTHS.put("මාර්තු", 3);
        SINHALA_MONTHS.put("අප්‍රේල්", 4);
        SINHALA_MONTHS.put("මැයි", 5);
        SINHALA_MONTHS.put("ජූනි", 6);
        SINHALA_MONTHS.put("ජූලි", 7);
        SINHALA_MONTHS.put("අගෝස්තු", 8);
        SINHALA_MONTHS.put("සැප්තැම්බර්", 9);
        SINHALA_MONTHS.put("ඔක්තෝබර්", 10);
        SINHALA_MONTHS.put("නොවැම්බර්", 11);
        SINHALA_MONTHS.put("දෙසැම්බර්", 12);

        SINHALA_MONTHS.put("දෙසැම", 12);
        SINHALA_MONTHS.put("ඔක්", 10);
        SINHALA_MONTHS.put("සැප්", 9);
    }

    @Override
    public Optional<ParseResult> apply(String text, LocalDate baseDate) {
        if (text == null || text.trim().isEmpty()) return Optional.empty();


        String normalized = Normalizer.normalize(text, "si");


        Matcher m = YMD.matcher(normalized);
        if (m.find()) {
            return parseYMD(m, normalized);
        }


        m = DMY.matcher(normalized);
        if (m.find()) {
            return parseDMY(m, normalized);
        }

        m = TEXTUAL.matcher(normalized);
        if (m.find()) {
            return parseEnglishTextual(m, normalized);
        }

        m = SINHALA_TEXTUAL.matcher(normalized);
        if (m.find()) {
            return parseSinhalaTextual(m, normalized);
        }

        return Optional.empty();
    }

    private Optional<ParseResult> parseYMD(Matcher m, String text) {
        int year = Integer.parseInt(m.group(1));
        int month = Integer.parseInt(m.group(2));
        int day = Integer.parseInt(m.group(3));
        try {
            LocalDate date = LocalDate.of(year, month, day);
            return Optional.of(ParseResult.dateOnly(text, date, "absolute ymd", 1.0));
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    private Optional<ParseResult> parseDMY(Matcher m, String text) {
        int day = Integer.parseInt(m.group(1));
        int month = Integer.parseInt(m.group(2));
        int year = Integer.parseInt(m.group(3));
        if (year < 100) year += 2000;
        try {
            LocalDate date = LocalDate.of(year, month, day);
            return Optional.of(ParseResult.dateOnly(text, date, "absolute dmy", 1.0));
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    private Optional<ParseResult> parseEnglishTextual(Matcher m, String text) {
        int day = Integer.parseInt(m.group(1));
        String monthText = m.group(2).toLowerCase();
        int year = Integer.parseInt(m.group(3));

        int month = switch (monthText) {
            case "january" -> 1;
            case "february" -> 2;
            case "march" -> 3;
            case "april" -> 4;
            case "may" -> 5;
            case "june" -> 6;
            case "july" -> 7;
            case "august" -> 8;
            case "september" -> 9;
            case "october" -> 10;
            case "november" -> 11;
            case "december" -> 12;
            default -> -1;
        };

        if (month != -1) {
            try {
                LocalDate date = LocalDate.of(year, month, day);
                return Optional.of(ParseResult.dateOnly(text, date, "absolute text", 1.0));
            } catch (Exception ignored) {}
        }
        return Optional.empty();
    }

    private Optional<ParseResult> parseSinhalaTextual(Matcher m, String text) {
        int day = Integer.parseInt(m.group(1));
        String monthText = m.group(2).trim();
        int year = Integer.parseInt(m.group(3));

        Integer month = SINHALA_MONTHS.get(monthText);
        if (month == null) {

            for (Map.Entry<String, Integer> entry : SINHALA_MONTHS.entrySet()) {
                if (monthText.contains(entry.getKey())) {
                    month = entry.getValue();
                    break;
                }
            }
        }

        if (month != null) {
            try {
                LocalDate date = LocalDate.of(year, month, day);
                return Optional.of(ParseResult.dateOnly(text, date, "absolute sinhala text", 1.0));
            } catch (Exception ignored) {}
        }
        return Optional.empty();
    }
}
