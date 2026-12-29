public class Player{
    public double thoughts;
    public double gold;
    public Upgrade[] upgrades;
    public Card[] inventory;
    public Card[] character;
    public Card[] gallery;
    public int galleryCount;
    public Card[] pantheon;
    public int pantheonCount;
    public int rebirthCount;
    public long lastUpdateTime;

    public Player(double thoughts, double gold, Upgrade[] upgrades, Card[] inventory, Card[] character,Card[] gallery, int galleryCount, Card[] pantheon,  int pantheonCount, int rebirthCount, long lastUpdateTime){
        this.thoughts = thoughts;
        this.gold = gold;
        this.upgrades = upgrades;
        this.inventory = inventory;
        this.character = character;
        this.gallery = gallery;
        this.galleryCount = galleryCount;
        this.pantheon = pantheon;
        this.pantheonCount = pantheonCount;
        this.rebirthCount = rebirthCount;
        this.lastUpdateTime = lastUpdateTime;
    }
}
