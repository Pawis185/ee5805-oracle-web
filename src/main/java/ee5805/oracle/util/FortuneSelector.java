package ee5805.oracle.util;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;

public final class FortuneSelector {
    private FortuneSelector() {
    }

    public static int select(LocalDate dateInChina, String bazi) {
        if (dateInChina == null || bazi == null || bazi.isBlank()) {
            throw new IllegalArgumentException("Date and BaZi are required");
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((dateInChina + "|" + normalize(bazi)).getBytes(StandardCharsets.UTF_8));
            long unsigned = Integer.toUnsignedLong(ByteBuffer.wrap(digest).getInt());
            return (int) (unsigned % 96) + 1;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }

    static String normalize(String bazi) {
        return bazi.replace('\u3000', ' ').trim().replaceAll("[\\s、，,]+", " ");
    }
}
