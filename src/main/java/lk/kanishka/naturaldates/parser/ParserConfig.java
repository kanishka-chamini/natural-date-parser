package lk.kanishka.naturaldates.parser;

import java.time.LocalDate;
import java.util.Locale;
import java.time.ZoneId;

public class ParserConfig {
    private final LocalDate baseDate;
    private final Locale locale;
    private final ZoneId zone;
    private final boolean aiFallback;

    public ParserConfig(LocalDate baseDate, Locale locale, ZoneId zone, boolean aiFallback) {
        this.baseDate = baseDate;
        this.locale = locale;
        this.zone = zone;
        this.aiFallback = aiFallback;
    }
    public static ParserConfig defaults() {
        return new ParserConfig(LocalDate.now(), Locale.ENGLISH, ZoneId.systemDefault(), false);
    }

    public LocalDate getBaseDate() {
        return baseDate;
    }

    public Locale getLocale() {
        return locale;
    }

    public ZoneId getZone() {
        return zone;
    }

    public boolean isAiFallback() {
        return aiFallback;
    }


}

