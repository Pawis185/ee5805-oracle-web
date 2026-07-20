package ee5805.oracle.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.stream.IntStream;

class FortuneSelectorTest {
    @Test
    void sameDateAndBaziAlwaysProduceTheSameFortune() {
        int first = FortuneSelector.select(LocalDate.of(2026, 7, 20), "甲子 乙丑 丙寅 丁卯");
        int second = FortuneSelector.select(LocalDate.of(2026, 7, 20), "甲子 乙丑 丙寅 丁卯");
        assertEquals(first, second);
        assertTrue(first >= 1 && first <= 96);
    }

    @Test
    void whitespaceAndTraditionalSeparatorsAreCanonicalized() {
        assertEquals(
                FortuneSelector.select(LocalDate.of(2026, 7, 20), "甲子 乙丑 丙寅 丁卯"),
                FortuneSelector.select(LocalDate.of(2026, 7, 20), "甲子、乙丑，丙寅 丁卯"));
    }

    @Test
    void fullWidthWhitespaceAndParallelCallsRemainStable() {
        int expected = FortuneSelector.select(LocalDate.of(2026, 7, 20), "甲子\u3000乙丑\u3000丙寅\u3000丁卯");
        assertTrue(IntStream.range(0, 100).parallel()
                .allMatch(i -> FortuneSelector.select(LocalDate.of(2026, 7, 20), "甲子\u3000乙丑\u3000丙寅\u3000丁卯") == expected));
    }

    @Test
    void canProduceMinimumBoundary() {
        assertEquals(1, FortuneSelector.select(LocalDate.of(2026, 7, 20), "甲子 乙丑 丙寅 丁卯 11"));
    }

    @Test
    void canProduceMaximumBoundary() {
        assertEquals(96, FortuneSelector.select(LocalDate.of(2026, 7, 20), "甲子 乙丑 丙寅 丁卯 116"));
    }
}
