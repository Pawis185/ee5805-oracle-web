package ee5805.oracle.model;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

public record User(long id, String username, String birthPlace,
                   LocalDateTime birthDateTime, OffsetDateTime beijingDateTime,
                   String bazi) {
    public long getId() { return id; }
    public String getUsername() { return username; }
    public String getBirthPlace() { return birthPlace; }
    public LocalDateTime getBirthDateTime() { return birthDateTime; }
    public OffsetDateTime getBeijingDateTime() { return beijingDateTime; }
    public String getBazi() { return bazi; }
}
