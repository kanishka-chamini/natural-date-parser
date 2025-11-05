package lk.kanishka.naturaldates.parser;

import org.apache.commons.lang3.StringUtils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;


public class Normalizer {

    private static final Map<String, String> siDictionary = new HashMap<>();

    static {

        try (InputStream input = Normalizer.class.getResourceAsStream("/languages/si.dict")) {
            if (input == null) {
                System.err.println("⚠ Sinhala dictionary file not found at /languages/si.dict");
            } else {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty() || line.startsWith("#")) continue;


                        int idx = line.indexOf('=');
                        if (idx > 0 && idx < line.length() - 1) {
                            String key = line.substring(0, idx).trim();
                            String value = line.substring(idx + 1).trim();
                            if (!key.isEmpty() && !value.isEmpty()) {
                                siDictionary.put(key, value);
                            }
                        }
                    }
                }
                System.out.println("✅ Sinhala dictionary loaded successfully. Entries: " + siDictionary.size());
            }
        } catch (Exception e) {
            System.err.println("⚠ Error loading Sinhala dictionary: " + e.getMessage());
        }
    }

    /**
     * Normalize a string (default English).
     */
    public static String normalize(String input) {
        return normalize(input, "en");
    }

    /**
     * Normalize a string by language.
     * @param input the text to normalize
     * @param lang language code: "en" or "si"
     */
    public static String normalize(String input, String lang) {
        if (input == null) return "";
        String s = input.toLowerCase().trim();
        s = s.replaceAll("[,;]", " ");
        s = s.replaceAll("\\s+", " ");
        s = StringUtils.stripAccents(s);

        if ("si".equalsIgnoreCase(lang)) {
            s = applySinhalaDictionary(s);
        }

        return s;
    }

    /**
     * Apply Sinhala dictionary replacements safely.
     */
    private static String applySinhalaDictionary(String text) {
        String result = text;
        for (Map.Entry<String, String> entry : siDictionary.entrySet()) {
            String key = Pattern.quote(entry.getKey());
            result = result.replaceAll("(?i)\\b" + key + "\\b", entry.getValue());
        }
        return result;
    }
}
