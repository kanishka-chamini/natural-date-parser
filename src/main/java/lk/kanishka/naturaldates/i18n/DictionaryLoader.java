package lk.kanishka.naturaldates.i18n;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

/**
 * Loads keyword dictionaries for supported languages.
 * Each dictionary maps natural phrases to normalized English keywords.
 * Example (en.dict):
 *   tomorrow=tomorrow
 *   tmr=tomorrow
 *   lundi=monday
 */
public class DictionaryLoader {

    private static final String BASE_PATH = "/languages/";
    private static final String DEFAULT_LANG = "en";

    /**
     * Loads the dictionary for the given language code.
     * Falls back to English if the language file is missing.
     *
     * @param languageCode ISO language code (e.g., "en", "es", "si")
     * @return Map of phrase → normalized keyword
     */
    public static Map<String, String> loadDictionary(String languageCode) {
        Map<String, String> dictionary = new HashMap<>();
        try {
            Properties props = loadLanguageFile(languageCode);
            for (String key : props.stringPropertyNames()) {
                dictionary.put(key.trim().toLowerCase(), props.getProperty(key).trim().toLowerCase());
            }
        } catch (IOException e) {
            System.err.println("[DictionaryLoader] Failed to load dictionary for " + languageCode + ", using default English.");
            return loadDictionary(DEFAULT_LANG);
        }
        return dictionary;
    }

    /**
     * Reads a `.dict` properties file from resources.
     */
    private static Properties loadLanguageFile(String languageCode) throws IOException {
        String filename = BASE_PATH + languageCode + ".dict";
        InputStream in = DictionaryLoader.class.getResourceAsStream(filename);
        if (in == null) {
            throw new IOException("Language file not found: " + filename);
        }
        Properties props = new Properties();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            props.load(reader);
        }
        return props;
    }

    /**
     * Lists all available dictionaries found in /languages.
     */
    public static List<String> listAvailableLanguages() {

        return Arrays.asList("en", "es", "fr", "si", "ta");
    }
}

