package lk.kanishka.naturaldates.parser.Rules;

import lk.kanishka.naturaldates.model.ParseResult;
import java.util.Optional;

public interface DateRule {
    Optional<ParseResult> apply(String normalizedText, java.time.LocalDate baseDate);
}
