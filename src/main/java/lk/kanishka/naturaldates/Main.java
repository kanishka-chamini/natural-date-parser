package lk.kanishka.naturaldates;

import lk.kanishka.naturaldates.model.ParseResult;
import lk.kanishka.naturaldates.model.ParserResponse;
import lk.kanishka.naturaldates.parser.HumanDateParser;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {

        LocalDate today = LocalDate.now();


        HumanDateParser englishParser = new HumanDateParser(today, "en");

        HumanDateParser sinhalaParser = new HumanDateParser(today, "si");

        String[] englishSamples = {
                "today",
                "tomorrow",
                "yesterday",
                "in 3 days",
                "next monday",
                "last friday",
                "25/12/2025",
                "2025-12-31",
                "25 December 2025",
                "5:30",
                "5:30 pm",
                "14:45",
                "tomorrow evening",
                "next Friday night",
                "lunch at noon",
                "party starts at midnight"
        };



        System.out.println("=============================================");
        System.out.println("TESTING ENGLISH INPUTS");
        System.out.println("=============================================");

        for (String input : englishSamples) {
            displayResults(englishParser, input);
        }




        System.out.println(" All English  samples processed successfully.");
    }

    private static void displayResults(HumanDateParser parser, String input) {
        System.out.println(" Input: " + input);

        try {
            ParseResult result = parser.parse(input);
            ParserResponse response = parser.parseToResponse(input);

            System.out.println("➡ Matched Rule: " + result.getMatchedRule());
            System.out.println("➡ Confidence: " + result.getConfidence());
            System.out.println("➡ Date: " + result.getDate().orElse(null));
            System.out.println("➡ DateTime: " + result.getDateTime().orElse(null));
            System.out.println("➡ Note: " + response.getNote());
            System.out.println("➡ Detected by: " + response.getMatchedRule());
        } catch (Exception e) {
            System.out.println("Error parsing input: " + e.getMessage());
        }

        System.out.println("----------------------------------------------------\n");
    }
}
