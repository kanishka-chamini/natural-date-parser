package lk.kanishka.naturaldates.parser;

import lk.kanishka.naturaldates.ai.NLPEngine;
import lk.kanishka.naturaldates.context.ContextualTimeHandler;
import lk.kanishka.naturaldates.core.KeywordMapper;
import lk.kanishka.naturaldates.i18n.LanguageManager;
import lk.kanishka.naturaldates.model.ParseResult;
import lk.kanishka.naturaldates.model.ParserResponse;
import lk.kanishka.naturaldates.parser.Rules.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;


public class HumanDateParser {

    private final AbsoluteDateRule absoluteHandler;
    private final RelativeDayRule relativeHandler;
    private final WeekdayRule weekdayHandler;
    private final TimeRule timeHandler;
    private final KeywordMapper keywordMapper;
    private final ContextualTimeHandler contextualHandler;
    private final NLPEngine aiEngine;
    private final LanguageManager languageManager;
    private final LocalDate baseDate;

    public HumanDateParser() {
        this(LocalDate.now(), "en");
    }

    public HumanDateParser(LocalDate baseDate, String languageCode) {
        this.baseDate = baseDate;
        this.keywordMapper = new KeywordMapper(languageCode);
        this.absoluteHandler = new AbsoluteDateRule();
        this.relativeHandler = new RelativeDayRule();
        this.weekdayHandler = new WeekdayRule();
        this.timeHandler = new TimeRule();
        this.contextualHandler = new ContextualTimeHandler();
        this.languageManager = new LanguageManager(languageCode);
        this.aiEngine = new NLPEngine(baseDate);
    }

    /**
     * Main parsing entry.
     */
    public ParseResult parse(String input) {
        if (input == null || input.isBlank()) {
            return ParseResult.unspecified("Empty input");
        }

        String normalized = keywordMapper.normalize(input);

        Optional<ParseResult> abs = absoluteHandler.apply(normalized, baseDate);
        Optional<ParseResult> rel = relativeHandler.apply(normalized, baseDate);
        Optional<ParseResult> week = weekdayHandler.apply(normalized, baseDate);
        Optional<ParseResult> timeResult = timeHandler.apply(normalized, baseDate);
        Optional<ParseResult> ctx = contextualHandler.apply(normalized, baseDate);


        ParseResult datePart = abs.or(() -> rel).or(() -> week).orElse(null);

        ParseResult timePart = timeResult.or(() -> ctx).orElse(null);

        if (datePart != null && timePart != null &&
                datePart.getDate().isPresent() && timePart.getDateTime().isPresent()) {
            LocalDateTime merged = LocalDateTime.of(
                    datePart.getDate().get(),
                    timePart.getDateTime().get().toLocalTime()
            );
            String ruleName = datePart.getMatchedRule() + "+" + timePart.getMatchedRule();
            double confidence = Math.max(datePart.getConfidence(), timePart.getConfidence());
            return ParseResult.dateTime(input, merged, ruleName, confidence);
        }

        if (datePart != null) return datePart;

        if (timePart != null) return timePart;


        ParseResult aiResult = aiEngine.parse(normalized);
        if (!aiResult.getMatchedRule().equals("unspecified")) {
            return aiResult;
        }


        return ParseResult.unspecified(input);
    }

    public ParserResponse parseToResponse(String input) {
        if (input == null || input.isBlank()) {
            return new ParserResponse(
                    input,
                    Optional.empty(),
                    Optional.empty(),
                    "unspecified",
                    0.0,
                    "No input provided — could not interpret input."
            );
        }

        ParseResult result = parse(input);
        String matchedRule = result.getMatchedRule() != null ? result.getMatchedRule() : "unspecified";

        // If dateTime is present
        if (result.getDateTime() != null && result.getDateTime().isPresent()) {
            return ParserResponse.dateTime(
                    input,
                    result.getDateTime().orElseThrow(),
                    matchedRule,
                    0.95
            );
        }

        // If date only is present
        if (result.getDate() != null && result.getDate().isPresent()) {
            return ParserResponse.dateOnly(
                    input,
                    result.getDate().orElseThrow(),
                    matchedRule,
                    0.95
            );
        }

        // For any vague/unrecognized input, return contextual-time
        return new ParserResponse(
                input,
                Optional.empty(),
                Optional.empty(),
                "contextual-time",
                0.4,
                "No match found — fallback contextual-time used."
        );
    }






}
