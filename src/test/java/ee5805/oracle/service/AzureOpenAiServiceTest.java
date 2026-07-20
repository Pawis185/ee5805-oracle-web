package ee5805.oracle.service;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AzureOpenAiServiceTest {
    @Test
    void parsesJsonWrappedInMarkdownFence() throws IOException {
        JSONObject json = AzureOpenAiService.parseJsonObject("```json\n{\"bazi\":\"甲子乙丑丙寅丁卯\"}\n```");
        assertEquals("甲子乙丑丙寅丁卯", json.getString("bazi"));
    }

    @Test
    void rejectsEmptyAiContent() {
        assertThrows(IOException.class, () -> AzureOpenAiService.parseJsonObject("   "));
    }
}
