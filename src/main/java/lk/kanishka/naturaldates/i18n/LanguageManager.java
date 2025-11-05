package lk.kanishka.naturaldates.i18n;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Handles multilingual keyword management.
 * Loads language-specific dictionaries and provides translation/normalization helpers.
 * Supports multi-word phrases for better Sinhala + English handling.
 */
public class LanguageManager {

    private final String languageCode;
    private final Map<String, String> dictionary;

    public LanguageManager(String languageCode) {
        this.languageCode = (languageCode == null || languageCode.isBlank())
                ? Locale.getDefault().getLanguage()
                : languageCode.toLowerCase();

        this.dictionary = new HashMap<>(DictionaryLoader.loadDictionary(this.languageCode));
    }

    /**
     * Normalizes a word using the loaded dictionary.
     * Example: "mañana" (Spanish) → "tomorrow"
     */
    public String normalizeWord(String word) {
        if (word == null || word.isBlank()) return word;
        String lower = word.trim().toLowerCase();
        return dictionary.getOrDefault(lower, lower);
    }

    /**
     * Normalizes a full sentence by replacing known words and multi-word phrases.
     * Example: "mañana por la tarde" → "tomorrow afternoon"
     */
    public String normalizeSentence(String sentence) {
        if (sentence == null || sentence.isBlank()) return sentence;
        String lower = sentence.toLowerCase();


        for (String key : dictionary.keySet()) {
            if (key.contains(" ") && lower.contains(key)) {
                lower = lower.replace(key, dictionary.get(key));
            }
        }


        StringBuilder sb = new StringBuilder();
        for (String token : lower.split("\\s+")) {
            sb.append(normalizeWord(token)).append(" ");
        }

        return sb.toString().trim();
    }

    /**
     * Checks if the given keyword exists in the dictionary.
     */
    public boolean hasWord(String word) {
        if (word == null) return false;
        return dictionary.containsKey(word.toLowerCase());
    }

    /**
     * Returns the currently loaded language code.
     */
    public String getLanguageCode() {
        return languageCode;
    }

    /**
     * Returns the internal dictionary (read-only).
     */
    public Map<String, String> getDictionary() {
        return Map.copyOf(dictionary);
    }

    /**
     * Tries to translate a normalized keyword back to the native term (reverse lookup).
     * Example: "tomorrow" → "mañana"
     */
    public Optional<String> translateBack(String normalized) {
        return dictionary.entrySet().stream()
                .filter(e -> e.getValue().equalsIgnoreCase(normalized))
                .map(Map.Entry::getKey)
                .findFirst();
    }
}
