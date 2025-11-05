# HumanDateParser (initial)


A starting Java library that converts human-friendly date/time phrases into `LocalDate` / `LocalDateTime`.


## Features (initial)
- "today", "tomorrow", "yesterday"
- "in N days/weeks/months"
- "next Monday", "last Friday"
- absolute date formats `dd/mm/yyyy` and `dd-mm-yyyy`
- simple time parsing: `HH:mm`, `5pm`, `noon`, `midnight`


## Quickstart
1. Build: `mvn clean install`
2. Run tests: `mvn test`


## Next steps
- Combine date + time when both appear (currently time rule returns a dateTime only when base date used)
- Add contextual phrases ("evening", "after lunch")
- Add i18n dictionaries and LanguageManager
- Add AI fallback for fuzzy sentences