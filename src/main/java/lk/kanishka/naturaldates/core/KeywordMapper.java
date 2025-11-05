package lk.kanishka.naturaldates.core;

import lk.kanishka.naturaldates.i18n.LanguageManager;

import java.util.HashMap;
import java.util.Map;

/**
 * Combines language normalization + slang mapping + cleaning.
 * Converts user input into a standardized, parsable form.
 * Supports both English and Sinhala keywords/slang.
 */
public class KeywordMapper {

    private final LanguageManager languageManager;
    private final Map<String, String> slangMap = new HashMap<>();

    public KeywordMapper(String languageCode) {
        this.languageManager = new LanguageManager(languageCode);
        loadSlangMappings();
    }

    /**
     * Normalizes the given sentence by:
     *  1. Cleaning punctuation
     *  2. Translating via dictionary
     *  3. Expanding slang or short forms
     */
    public String normalize(String input) {
        if (input == null || input.isBlank()) return input;


        String cleaned = cleanInput(input);

        String translated = languageManager.normalizeSentence(cleaned);

        String expanded = expandSlang(translated);

        return expanded.trim().toLowerCase();
    }


    private String expandSlang(String sentence) {
        String result = sentence;
        for (Map.Entry<String, String> e : slangMap.entrySet()) {
            result = result.replaceAll("\\b" + e.getKey() + "\\b", e.getValue());
        }
        return result;
    }


    private String cleanInput(String input) {
        return input
                .replaceAll("[^\\p{L}\\p{N}\\s:/.-]", "")
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase();
    }

    private void loadSlangMappings() {

        slangMap.put("tmrw", "tomorrow");
        slangMap.put("2moro", "tomorrow");
        slangMap.put("2morow", "tomorrow");
        slangMap.put("2day", "today");
        slangMap.put("yday", "yesterday");
        slangMap.put("nite", "night");
        slangMap.put("mon", "monday");
        slangMap.put("tue", "tuesday");
        slangMap.put("wed", "wednesday");
        slangMap.put("thu", "thursday");
        slangMap.put("fri", "friday");
        slangMap.put("sat", "saturday");
        slangMap.put("sun", "sunday");
        slangMap.put("tmr", "tomorrow");
        slangMap.put("noonish", "noon");
        slangMap.put("aftn", "afternoon");
        slangMap.put("morn", "morning");

        slangMap.put("අදට", "අද");
        slangMap.put("හෙටට", "හෙට");
        slangMap.put("ඊයේක", "ඊයේ");


        slangMap.put("ඊළඟ දිනය", "day after tomorrow");
        slangMap.put("පෙර දිනය", "day before yesterday");


        slangMap.put("සඳුදා", "monday");
        slangMap.put("අගහරුවාදා", "tuesday");
        slangMap.put("බදාදා", "wednesday");
        slangMap.put("බ්‍රහස්පතින්දා", "thursday");
        slangMap.put("සිකුරාදා", "friday");
        slangMap.put("සෙනසුරාදා", "saturday");
        slangMap.put("ඉරිදා", "sunday");


        slangMap.put("උදේ", "morning");
        slangMap.put("පෙරවරු", "morning");
        slangMap.put("දවල්", "afternoon");
        slangMap.put("පස්වරු", "afternoon");
        slangMap.put("ප.ව", "afternoon");
        slangMap.put("සවස", "evening");
        slangMap.put("රාත්‍රී", "night");
        slangMap.put("මැදියම", "midnight");
        slangMap.put("අලුයම", "dawn");
        slangMap.put("දවල්", "noon");
    }

    public LanguageManager getLanguageManager() {
        return languageManager;
    }
}
