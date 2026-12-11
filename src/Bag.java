public class Bag {
    private final String tag;     // Номер бирки
    private final String flight;  // Номер рейса
    private final double weight;  // Вес в килограммах

    public Bag(String tag, String flight, double weight) {
        this.tag = tag;
        this.flight = flight;
        this.weight = weight;
    }

    public String getTag() {
        return tag;
    }

    public String getFlight() {
        return flight;
    }

    public double getWeight() {
        return weight;
    }
}
