public class Upgrade {
    String name;
    String description;
    String history;
    int level;
    double basePrice;
    double production;

    public Upgrade(String name, String description, String history, int level, double basePrice, double production){
        this.name = name;
        this.description = description;
        this.history = history;
        this.level = level;
        this.basePrice = basePrice;
        this.production = production;
    }
}
