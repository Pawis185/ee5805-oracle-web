package ee5805.oracle.service;

import ee5805.oracle.model.BaziProfile;
import org.json.JSONObject;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

public class BaziService {
    private final AzureOpenAiService ai = new AzureOpenAiService();

    public BaziProfile calculate(String birthPlace, LocalDateTime localBirthDateTime)
            throws IOException, InterruptedException {
        if (localBirthDateTime == null || localBirthDateTime.isAfter(LocalDateTime.now(ZoneId.of("Asia/Shanghai")).plusMinutes(5))) {
            throw new IllegalArgumentException("Birth date and time cannot be in the future.");
        }
        String system = """
                You are a precise Chinese calendar conversion engine. Determine the historical time zone,
                including daylight-saving rules, for the stated birthplace and local civil time. Convert it
                to China Standard Time (UTC+08:00), then calculate the Four Pillars BaZi using solar terms.
                Return JSON only with exactly: {"beijingDateTime":"ISO-8601 offset datetime","bazi":"8 Chinese characters grouped as four pillars"}.
                Do not include markdown or explanatory text.
                """;
        String user = "Birthplace: " + birthPlace + "\nLocal birth date and time: " + localBirthDateTime;
        JSONObject json = AzureOpenAiService.parseJsonObject(ai.complete(system, user, 220));
        String bazi = json.optString("bazi", "").trim();
        if (bazi.isBlank()) {
            throw new IOException("AI response omitted BaZi");
        }
        String compactBazi = bazi.replaceAll("[\\s、，,]+", "");
        if (compactBazi.codePointCount(0, compactBazi.length()) != 8) {
            throw new IOException("AI response contained an invalid BaZi profile");
        }
        try {
            OffsetDateTime beijing = OffsetDateTime.parse(json.getString("beijingDateTime"));
            if (beijing.getOffset().getTotalSeconds() != 8 * 3600) {
                throw new IOException("AI response did not use UTC+08:00");
            }
            return new BaziProfile(beijing, bazi);
        } catch (DateTimeParseException | org.json.JSONException e) {
            throw new IOException("AI response contained an invalid Beijing time", e);
        }
    }
}
