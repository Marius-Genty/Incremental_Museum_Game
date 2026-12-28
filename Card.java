public class Card{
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
