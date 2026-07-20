package ee5805.oracle.model;

public record Fortune(int index, String category, String poem) {
    public int getIndex() { return index; }
    public String getCategory() { return category; }
    public String getPoem() { return poem; }
}
