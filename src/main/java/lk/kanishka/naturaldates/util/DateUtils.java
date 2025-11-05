package lk.kanishka.naturaldates.util;

import java.time.*;

public class DateUtils {

    public static LocalDate addRelative(LocalDate base, int days, int months, int years) {
        if (base == null) return null;
        return base.plusYears(years).plusMonths(months).plusDays(days);
    }

    public static LocalDateTime toDateTime(LocalDate date, LocalTime time) {
        if (date == null || time == null) return null;
        return date.atTime(time);
    }

    public static LocalDate nextWeekday(LocalDate base, DayOfWeek target) {
        int diff = (target.getValue() - base.getDayOfWeek().getValue() + 7) % 7;
        return base.plusDays(diff == 0 ? 7 : diff);
    }

    public static LocalDate endOfMonth(LocalDate date) {
        if (date == null) return null;
        return date.withDayOfMonth(date.lengthOfMonth());
    }

    public static LocalDate startOfNextMonth(LocalDate date) {
        if (date == null) return null;
        return date.plusMonths(1).withDayOfMonth(1);
    }

    public static DayOfWeek sinhalaToDayOfWeek(String word) {
        if (word == null) return null;
        switch (word) {
            case "සඳුදා": case "සඳු": return DayOfWeek.MONDAY;
            case "අගහරුවාදා": case "අග": return DayOfWeek.TUESDAY;
            case "බදාදා": case "බදා": return DayOfWeek.WEDNESDAY;
            case "බ්‍රහස්පතින්දා": case "බ්‍රහස්පතින්": return DayOfWeek.THURSDAY;
            case "සිකුරාදා": case "සිකු": return DayOfWeek.FRIDAY;
            case "සෙනසුරාදා": case "සෙන": return DayOfWeek.SATURDAY;
            case "ඉරිදා": case "ඉරි": return DayOfWeek.SUNDAY;
            default: return null;
        }
    }

    public static LocalDate nextSinhalaWeekday(LocalDate base, String sinhalaWord) {
        DayOfWeek target = sinhalaToDayOfWeek(sinhalaWord);
        if (target == null) return null;
        return nextWeekday(base, target);
    }



    public static LocalDate inSinhalaDays(LocalDate base, int days) {
        if (base == null) return null;
        return base.plusDays(days);
    }

    public static LocalDate inSinhalaWeeks(LocalDate base, int weeks) {
        if (base == null) return null;
        return base.plusWeeks(weeks);
    }
}
