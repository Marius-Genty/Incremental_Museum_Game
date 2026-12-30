public class Card{
    public static final String EFFECT_THOUGHTS = "THOUGHTS";
    public static final String EFFECT_TIME = "TIME";
    public static final String EFFECT_GOLD = "GOLD";
    public static final String EFFECT_PRICE = "PRICE";
    public static final String EFFECT_WATER_LILIES = "WATER_LILIES";
    public static final String EFFECT_NO_ARTWORK = "NO_ARTWORK";
    public static final String EFFECT_NONE = "NONE";





    public String name;
    public String author;
    public String description;
    public String preview;
    public String effect;
    public double value;
    public double price;
    public boolean isCharacter;
    public boolean owned;

    public Card(String name, String author, String description, String preview, String effect, double value, double price, boolean isCharacter, boolean owned){
        this.name = name;
        this.author = author;
        this.description = description;
        this.preview = preview;
        this.effect = effect;
        this.value = value;
        this.price = price;
        this.isCharacter = isCharacter;
        this.owned = owned;
    }
}
