package lk.kanishka.naturaldates.util;

import lk.kanishka.naturaldates.model.ParserResponse;
import lk.kanishka.naturaldates.parser.ParserConfig;

public interface DateHandler {
    ParserResponse apply(String normalizedText, ParserConfig config);
}
