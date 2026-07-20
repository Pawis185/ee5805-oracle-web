package ee5805.oracle.service;

import ee5805.oracle.model.Fortune;
import ee5805.oracle.model.User;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;

public class FortuneInterpretationService {
    private static final Map<String, String> LANGUAGE_NAMES = Map.of(
            "zh", "Simplified Chinese", "en", "English", "ja", "Japanese");
    private final AzureOpenAiService ai = new AzureOpenAiService();

    public String interpret(User user, Fortune fortune, String interests, String language)
            throws IOException, InterruptedException {
        String system = """
                You are Oracle, a culturally respectful Chinese fortune-poem interpreter.
                Produce an engaging but grounded reading for entertainment and education only.
                Do not claim certainty, predict death or disease, or give medical, legal, or financial instructions.
                Use short headings and 3-5 concise paragraphs. End with one practical reflection.
                Write only in the requested language.
                """;
        String prompt = """
                BaZi: %s
                Fortune number: %d
                Category: %s
                Poem: %s
                User interests: %s
                Output language: %s
                Beijing date: %s
                Interpret the poem in relation to the selected interests.
                """.formatted(user.bazi(), fortune.index(), fortune.category(), fortune.poem(),
                interests, LANGUAGE_NAMES.get(language), LocalDate.now(ZoneId.of("Asia/Shanghai")));
        String interpretation = normalizeForDisplay(ai.complete(system, prompt, 700));
        if (interpretation.isBlank()) {
            throw new IOException("Azure OpenAI returned an empty interpretation");
        }
        return interpretation;
    }

    static String normalizeForDisplay(String interpretation) {
        return interpretation
                .replaceAll("(?m)^\\s*#{1,6}\\s*", "")
                .replaceAll("(?m)^\\s*[-*]\\s+", "- ")
                .trim();
    }
}
