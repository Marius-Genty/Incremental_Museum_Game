public class Upgrade {
    String name;
    String description;
    String history;
    int level;
    double basePrice;
    double production;
    double timeFactor;

    public Upgrade(String name, String description, String history, int level, double basePrice, double production, double timeFactor){
        this.name = name;
        this.description = description;
        this.history = history;
        this.level = level;
        this.basePrice = basePrice;
        this.production = production;
        this.timeFactor = timeFactor;
    }
}
