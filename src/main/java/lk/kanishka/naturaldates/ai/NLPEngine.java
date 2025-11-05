package lk.kanishka.naturaldates.ai;

import lk.kanishka.naturaldates.model.ParseResult;
import lk.kanishka.naturaldates.parser.Rules.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * NLPEngine — Core natural language date parser.
 * Supports English phrases such as:
 *  - "today", "tomorrow", "next Monday"
 *  - "in 3 days", "last Friday"
 *  - "25/12/2025", "25 December 2025"
 *  - "5:30 pm", "morning", "evening"
 */
public class NLPEngine {

    private final LocalDate baseDate;
    private final List<DateRule> rules;

    public NLPEngine(LocalDate baseDate) {
        this.baseDate = baseDate;
        this.rules = initializeRules();
    }

    /**
     * Initialize the rule chain for parsing.
     * Order matters — earlier rules have higher priority.
     */
    private List<DateRule> initializeRules() {
        List<DateRule> list = new ArrayList<>();
        list.add(new AbsoluteDateRule());  // e.g., 25/12/2025, 25 December 2025
        list.add(new RelativeDayRule());   // e.g., today, tomorrow, in 2 days
        list.add(new WeekdayRule());       // e.g., Monday, next Friday, last Sunday
        list.add(new TimeRule());          // e.g., 5:30 pm, morning, evening
        return list;
    }

    /**
     * Parse input text into a structured ParseResult.
     */
    public ParseResult parse(String input) {
        if (input == null || input.isBlank()) {
            return ParseResult.unspecified(input);
        }

        String text = input.trim().toLowerCase();

        for (DateRule rule : rules) {
            try {
                Optional<ParseResult> result = rule.apply(text, baseDate);
                if (result.isPresent()) {
                    return result.get();
                }
            } catch (Exception e) {

                System.err.println("⚠ Rule error in " + rule.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }


        return ParseResult.unspecified(text);
    }
}
