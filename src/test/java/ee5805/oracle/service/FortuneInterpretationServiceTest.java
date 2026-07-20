package ee5805.oracle.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FortuneInterpretationServiceTest {
    @Test
    void removesMarkdownMarkersBeforeRendering() {
        assertEquals("Career\n- Stay focused", FortuneInterpretationService.normalizeForDisplay("### Career\n* Stay focused"));
    }
}
