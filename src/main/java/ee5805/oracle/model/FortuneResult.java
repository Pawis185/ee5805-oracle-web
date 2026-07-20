package ee5805.oracle.model;

public record FortuneResult(Fortune fortune, String interests, String language,
                            String interpretation) {
    public Fortune getFortune() { return fortune; }
    public String getInterests() { return interests; }
    public String getLanguage() { return language; }
    public String getInterpretation() { return interpretation; }
}
