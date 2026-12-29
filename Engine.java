public class Engine{
    public static final double REFLECTION_INTERVAL = 1.0;
    public static final double BASE_GOLD_PER_THOUGHT = 0.001;
    public static final double GOLD_PER_GALLERY_WORK = 0.01;
    public static final double PRICE_GROWTH =  1.15;
    public static final double BASE_REBIRTH_THRESHOLD = 1000000.0;
    public static final double REBIRTH_GROWTH = 10.0;
    public static final double REBIRTH_BONUS = 0.5;

    Player createPlayer(Upgrade[] upgrades){
        Player player = new Player();
        player.upgrades = upgrades;
        player.inventory = new Card[3];
        player.gallery = new Card[100];
        player.pantheon = new Card[10];
        player.character = new Card[1];
        player.lastUpdateTime = System.currentTimeMillis();
        return player;
    }

}
