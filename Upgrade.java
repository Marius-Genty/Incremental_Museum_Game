public class Upgrade {
    String name;
    String description;
    String story;
    int level;
    double basePrice;
    double production;

    public Upgrade(String name, String description, String story, int level, double basePrice, double production){
        this.name = name;
        this.description = description;
        this.story = story;
        this.level = level;
        this.basePrice = basePrice;
        this.production = production;
    }
}
