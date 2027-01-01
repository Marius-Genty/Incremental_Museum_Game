import java.util.Arrays;

public class TestEngine{
    static int passed = 0;
    static int failed = 0;
    static int crashed = 0;

    static void check(String name, double expected, double actual){
        if (Math.abs(expected-actual)<0.0001){
            passed++;
            System.out.println("OK     " + name);
        }
        else {
            failed++;
            System.out.println("ERROR  " + name + " : expected " + expected + ", obtained : " + actual);
        }
    }

    static void checkBool(String name, boolean expected, boolean actual){
        if(expected == actual){
            passed++;
            System.out.println("OK     " + name);
        }
        else {
            failed++;
            System.out.println("ERROR  " + name + " : expected " + expected + ", obtained : " + actual);
        }
    }

    static void run(String name, Runnable test){
        System.out.println("--- " + name + " ---");
        try {
            test.run();
        } catch (Exception e) {
            crashed++;
            StackTraceElement where = e.getStackTrace()[0];
            System.out.println("CRASH  " + name + " : " + e.getClass().getSimpleName()
                    + " (" + where.getFileName() + ", line " + where.getLineNumber() + ")");
        }
    }

    static Player newEmptyPlayer(){
        Upgrade[] upgrades = {
            new Upgrade("Sophisme","None","None",0,10,1,1.0),
            new Upgrade("Aristotélisme","None","None",0,100,8,1.0),
            new Upgrade("Pragmatisme","None","None",0,1100,50,1.0),
            new Upgrade("Absurdisme","None","None",0,12000,300,1.0),
            new Upgrade("Stoïcisme","None","None",0,500,0,0.95)
        };
        return Engine.createPlayer(upgrades);
    }

    static Player newPlayer(){
        Player p = newEmptyPlayer();
        p.character[0] = newCharacter(Card.EFFECT_NONE, 1);
        return p;
    }

    static Card newArtwork(String effect, double value){
        return new Card("artwork","","","",effect,value,50,false,false);
    }

    static Card newCharacter(String effect, double value){
        return new Card("character","","","",effect,value,50,true,false);
    }

    static boolean contains(Card[] cards, Card card){
        for(int i = 0; i < cards.length; i++){
            if(cards[i] == card){
                return true;
            }
        }
        return false;
    }

    static void testFindFirstEmptyIndex(){
        check("hole in the middle", 1, Engine.findFirstEmptyIndex(new Object[]{"a", null, "c"}));
        check("empty array", 0, Engine.findFirstEmptyIndex(new Object[3]));
        check("full array", -1, Engine.findFirstEmptyIndex(new Object[]{"a", "b"}));
    }

    static void testValidIndex(){
        Object[] array = new Object[3];
        checkBool("index -1", false, Engine.validIndex(array, -1));
        checkBool("index 0", true, Engine.validIndex(array, 0));
        checkBool("index 2", true, Engine.validIndex(array, 2));
        checkBool("index 3", false, Engine.validIndex(array, 3));
    }

    static void testCompactArray(){
        Card a = newArtwork(Card.EFFECT_NONE, 1);
        Card b = newArtwork(Card.EFFECT_NONE, 1);
        Card c = newArtwork(Card.EFFECT_NONE, 1);

        Card[] holes = {a, null, b, null, c};
        Engine.compactArray(holes);
        checkBool("holes removed", true, Arrays.equals(new Card[]{a, b, c, null, null}, holes));

        Card[] full = {a, b, c};
        Engine.compactArray(full);
        checkBool("full array unchanged", true, Arrays.equals(new Card[]{a, b, c}, full));
    }

    static void testCreatePlayer(){
        Player p = newEmptyPlayer();
        check("thoughts", 0, p.thoughts);
        check("gold", 0, p.gold);
        check("upgrades", 5, p.upgrades.length);
        check("inventory size", 3, p.inventory.length);
        check("character size", 1, p.character.length);
        check("gallery size", 100, p.gallery.length);
        check("pantheon size", 10, p.pantheon.length);
        check("gallery count", 0, p.galleryCount);
        check("pantheon count", 0, p.pantheonCount);
        check("rebirth count", 0, p.rebirthCount);
        checkBool("no character", true, p.character[0] == null);
        checkBool("time is set", true, p.lastUpdateTime > 0);
    }

    static void testNewGame(){
        Player p = newEmptyPlayer();
        check("thoughts per second", 1, Engine.thoughtPerSecond(p));
        check("first price", 10, Engine.upgradePrice(p, 0));
        checkBool("purchase refused", false, Engine.buyUpgrade(p, 0));
    }

    static void testCountWaterLilies(){
        Player p = newPlayer();
        check("none", 0, Engine.countWaterLilies(p));
        p.inventory[0] = newArtwork(Card.EFFECT_WATER_LILIES, 1.5);
        p.gallery[0] = newArtwork(Card.EFFECT_WATER_LILIES, 1.5);
        p.galleryCount = 1;
        check("inventory and gallery", 2, Engine.countWaterLilies(p));
    }

    static void testIsInventoryEmpty(){
        Player p = newPlayer();
        checkBool("empty, even with a character", true, Engine.isInventoryEmpty(p));
        p.inventory[2] = newArtwork(Card.EFFECT_NONE, 1);
        checkBool("one artwork", false, Engine.isInventoryEmpty(p));
    }

    static void testMultiplierNoCard(){
        Player p = newEmptyPlayer();
        check("thoughts", 1, Engine.multiplier(p, Card.EFFECT_THOUGHTS));
        check("time", 1, Engine.multiplier(p, Card.EFFECT_TIME));
        check("gold", 1, Engine.multiplier(p, Card.EFFECT_GOLD));
        check("price", 1, Engine.multiplier(p, Card.EFFECT_PRICE));
    }

    static void testMultiplierCards(){
        Player p = newPlayer();
        p.inventory[0] = newArtwork(Card.EFFECT_THOUGHTS, 1.05);
        p.inventory[1] = newArtwork(Card.EFFECT_TIME, 0.9);
        p.inventory[2] = newArtwork(Card.EFFECT_PRICE, 0.9);
        p.character[0] = newCharacter(Card.EFFECT_PRICE, 0.5);
        check("thoughts", 1.05, Engine.multiplier(p, Card.EFFECT_THOUGHTS));
        check("time", 0.9, Engine.multiplier(p, Card.EFFECT_TIME));
        check("two price cards", 0.45, Engine.multiplier(p, Card.EFFECT_PRICE));
        check("no gold card", 1, Engine.multiplier(p, Card.EFFECT_GOLD));
    }

    static void testPlato(){
        Player p = newPlayer();
        p.character[0] = newCharacter(Card.EFFECT_NO_ARTWORK, 1.2);
        check("without artwork", 1.2, Engine.multiplier(p, Card.EFFECT_THOUGHTS));
        p.inventory[0] = newArtwork(Card.EFFECT_TIME, 0.9);
        check("with artwork", 1, Engine.multiplier(p, Card.EFFECT_THOUGHTS));
    }

    static void testWaterLiliesBonus(){
        Player p = newPlayer();
        p.inventory[0] = newArtwork(Card.EFFECT_WATER_LILIES, 1.5);
        p.gallery[0] = newArtwork(Card.EFFECT_WATER_LILIES, 1.5);
        p.galleryCount = 1;
        check("one equipped, two owned", 3, Engine.multiplier(p, Card.EFFECT_GOLD));

        p.gallery[1] = p.inventory[0];
        p.inventory[0] = null;
        p.galleryCount = 2;
        check("none equipped", 1, Engine.multiplier(p, Card.EFFECT_GOLD));
    }

    static void testRebirthBonus(){
        Player p = newPlayer();
        p.rebirthCount = 1;
        check("one rebirth", 1.5, Engine.multiplier(p, Card.EFFECT_THOUGHTS));
        p.rebirthCount = 2;
        check("two rebirths", 2, Engine.multiplier(p, Card.EFFECT_THOUGHTS));
    }

    static void testThoughtPerReflection(){
        Player p = newPlayer();
        check("base", 1, Engine.thoughtPerReflection(p));
        p.upgrades[0].level = 2;
        check("two Sophisme", 3, Engine.thoughtPerReflection(p));
        p.inventory[0] = newArtwork(Card.EFFECT_THOUGHTS, 1.05);
        check("with Delacroix", 3.15, Engine.thoughtPerReflection(p));
    }

    static void testInterval(){
        Player p = newPlayer();
        check("base", 1, Engine.interval(p));
        p.inventory[0] = newArtwork(Card.EFFECT_TIME, 0.9);
        check("with Dali", 0.9, Engine.interval(p));
    }

    static void testTimeUpgrade(){
        Player p = newPlayer();
        p.upgrades[4].level = 1;
        check("level 1", 0.95, Engine.interval(p));
        p.upgrades[4].level = 2;
        check("level 2", 0.9025, Engine.interval(p));
    }

    static void testThoughtPerSecond(){
        Player p = newPlayer();
        p.inventory[0] = newArtwork(Card.EFFECT_TIME, 0.9);
        check("with Dali", 1 / 0.9, Engine.thoughtPerSecond(p));
    }

    static void testGoldPerThought(){
        Player p = newPlayer();
        check("base", 0.001, Engine.goldPerThought(p));
        p.inventory[0] = newArtwork(Card.EFFECT_WATER_LILIES, 1.5);
        p.gallery[0] = newArtwork(Card.EFFECT_WATER_LILIES, 1.5);
        p.galleryCount = 1;
        check("two water lilies", 0.003, Engine.goldPerThought(p));
    }

    static void testUpgradePrice(){
        Player p = newPlayer();
        check("level 0", 10, Engine.upgradePrice(p, 0));
        p.upgrades[0].level = 1;
        check("level 1", 12, Engine.upgradePrice(p, 0));
        p.character[0] = newCharacter(Card.EFFECT_PRICE, 0.5);
        check("level 1 with Marx", 6, Engine.upgradePrice(p, 0));
        p.upgrades[0].level = 0;
        check("level 0 with Marx", 5, Engine.upgradePrice(p, 0));
    }

    static void testBuyUpgrade(){
        Player p = newPlayer();
        p.thoughts = 10;
        checkBool("accepted", true, Engine.buyUpgrade(p, 0));
        check("thoughts left", 0, p.thoughts);
        check("level", 1, p.upgrades[0].level);
        checkBool("not enough thoughts", false, Engine.buyUpgrade(p, 0));
        checkBool("index -1", false, Engine.buyUpgrade(p, -1));
        checkBool("index 5", false, Engine.buyUpgrade(p, 5));
    }

    static void testBuyLastUpgrade(){
        Player p = newPlayer();
        p.thoughts = 500;
        checkBool("last upgrade accepted", true, Engine.buyUpgrade(p, 4));
        check("last upgrade level", 1, p.upgrades[4].level);
    }

    static void testUpdate(){
        Player p = newPlayer();
        long now = p.lastUpdateTime + 10000;
        Engine.update(p, now);
        check("thoughts after 10 s", 10, p.thoughts);
        check("gold after 10 s", 0.01, p.gold);
        checkBool("time saved", true, p.lastUpdateTime == now);
    }

    static void testGalleryGold(){
        Player p = newPlayer();
        p.gallery[0] = newArtwork(Card.EFFECT_NONE, 1);
        p.gallery[1] = newArtwork(Card.EFFECT_NONE, 1);
        p.galleryCount = 2;
        Engine.update(p, p.lastUpdateTime + 10000);
        check("gold with two stored artworks", 0.21, p.gold);
    }

    static void testAddCard(){
        Player p = newPlayer();
        Card artwork = newArtwork(Card.EFFECT_NONE, 1);
        Card character = newCharacter(Card.EFFECT_NONE, 1);

        checkBool("artwork accepted", true, Engine.addCard(p, artwork));
        checkBool("artwork in gallery", true, contains(p.gallery, artwork));
        check("gallery count", 1, p.galleryCount);
        checkBool("artwork owned", true, artwork.owned);

        checkBool("character accepted", true, Engine.addCard(p, character));
        checkBool("character in pantheon", true, contains(p.pantheon, character));
        check("pantheon count", 1, p.pantheonCount);
        checkBool("character owned", true, character.owned);
    }

    static void testAddCardFull(){
        Player p = newPlayer();
        for(int i = 0; i < p.gallery.length; i++){
            p.gallery[i] = newArtwork(Card.EFFECT_NONE, 1);
        }
        p.galleryCount = p.gallery.length;
        checkBool("refused when full", false, Engine.addCard(p, newArtwork(Card.EFFECT_NONE, 1)));
        check("count unchanged", 100, p.galleryCount);
    }

    static void testBuyCard(){
        Player p = newPlayer();
        Card card = newArtwork(Card.EFFECT_NONE, 1);
        p.gold = 50;
        checkBool("accepted", true, Engine.buyCard(p, card));
        check("gold left", 0, p.gold);
        check("gallery count", 1, p.galleryCount);
        checkBool("not enough gold", false, Engine.buyCard(p, newArtwork(Card.EFFECT_NONE, 1)));
        p.gold = 50;
        checkBool("already owned", false, Engine.buyCard(p, card));
        check("gold kept", 50, p.gold);
    }

    static void testEquipInEmptySlot(){
        Player p = newPlayer();
        Card a = newArtwork(Card.EFFECT_NONE, 1);
        Card b = newArtwork(Card.EFFECT_NONE, 1);
        Card c = newArtwork(Card.EFFECT_NONE, 1);
        p.gallery[0] = a;
        p.gallery[1] = b;
        p.gallery[2] = c;
        p.galleryCount = 3;

        checkBool("accepted", true, Engine.equipArtwork(p, 1, 0));
        checkBool("card equipped", true, p.inventory[0] == b);
        checkBool("card left the gallery", false, contains(p.gallery, b));
        checkBool("first card kept", true, contains(p.gallery, a));
        checkBool("third card kept", true, contains(p.gallery, c));
        check("gallery count", 2, p.galleryCount);
    }

    static void testEquipInUsedSlot(){
        Player p = newPlayer();
        Card equipped = newArtwork(Card.EFFECT_NONE, 1);
        Card stored = newArtwork(Card.EFFECT_NONE, 1);
        p.inventory[0] = equipped;
        p.gallery[0] = stored;
        p.galleryCount = 1;

        checkBool("accepted", true, Engine.equipArtwork(p, 0, 0));
        checkBool("new card equipped", true, p.inventory[0] == stored);
        checkBool("old card in gallery", true, contains(p.gallery, equipped));
        check("gallery count", 1, p.galleryCount);
        checkBool("gallery index -1", false, Engine.equipArtwork(p, -1, 0));
        checkBool("slot 3", false, Engine.equipArtwork(p, 0, 3));
        checkBool("empty gallery place", false, Engine.equipArtwork(p, 5, 0));
    }

    static void testUnequipArtwork(){
        Player p = newPlayer();
        Card a = newArtwork(Card.EFFECT_NONE, 1);
        Card b = newArtwork(Card.EFFECT_NONE, 1);
        Card c = newArtwork(Card.EFFECT_NONE, 1);
        p.inventory[0] = a;
        p.inventory[1] = b;
        p.inventory[2] = c;

        checkBool("accepted", true, Engine.unequipArtwork(p, 2));
        checkBool("card in gallery", true, contains(p.gallery, c));
        checkBool("card left the inventory", false, contains(p.inventory, c));
        checkBool("first card still equipped", true, contains(p.inventory, a));
        checkBool("second card still equipped", true, contains(p.inventory, b));
        check("gallery count", 1, p.galleryCount);
        checkBool("empty slot", false, Engine.unequipArtwork(p, 2));
        checkBool("slot 3", false, Engine.unequipArtwork(p, 3));
    }

    static void testSwapCharacterEmptySlot(){
        Player p = newEmptyPlayer();
        Card a = newCharacter(Card.EFFECT_NONE, 1);
        Card b = newCharacter(Card.EFFECT_NONE, 1);
        Card c = newCharacter(Card.EFFECT_NONE, 1);
        p.pantheon[0] = a;
        p.pantheon[1] = b;
        p.pantheon[2] = c;
        p.pantheonCount = 3;

        checkBool("accepted", true, Engine.swapCharacter(p, 2, 0));
        checkBool("character equipped", true, p.character[0] == c);
        checkBool("character left the pantheon", false, contains(p.pantheon, c));
        checkBool("first character kept", true, contains(p.pantheon, a));
        checkBool("second character kept", true, contains(p.pantheon, b));
        check("pantheon count", 2, p.pantheonCount);
    }

    static void testSwapCharacterUsedSlot(){
        Player p = newEmptyPlayer();
        Card equipped = newCharacter(Card.EFFECT_NONE, 1);
        Card stored = newCharacter(Card.EFFECT_NONE, 1);
        p.character[0] = equipped;
        p.pantheon[0] = stored;
        p.pantheonCount = 1;

        checkBool("accepted", true, Engine.swapCharacter(p, 0, 0));
        checkBool("new character equipped", true, p.character[0] == stored);
        checkBool("old character in pantheon", true, contains(p.pantheon, equipped));
        check("pantheon count", 1, p.pantheonCount);
        checkBool("pantheon index -1", false, Engine.swapCharacter(p, -1, 0));
        checkBool("slot 1", false, Engine.swapCharacter(p, 0, 1));
        checkBool("empty pantheon place", false, Engine.swapCharacter(p, 5, 0));
    }

    static void testRebirthThreshold(){
        Player p = newPlayer();
        check("first", 1000000, Engine.rebirthThreshold(p));
        p.rebirthCount = 1;
        check("second", 10000000, Engine.rebirthThreshold(p));
    }

    static void testRebirth(){
        Player p = newPlayer();
        Card card = newArtwork(Card.EFFECT_NONE, 1);
        p.gallery[0] = card;
        p.galleryCount = 1;
        p.upgrades[0].level = 3;
        p.gold = 20;

        p.thoughts = 999999;
        checkBool("refused", false, Engine.rebirth(p));

        p.thoughts = 1000000;
        checkBool("accepted", true, Engine.rebirth(p));
        check("thoughts reset", 0, p.thoughts);
        check("gold reset", 0, p.gold);
        check("level reset", 0, p.upgrades[0].level);
        check("rebirth count", 1, p.rebirthCount);
        checkBool("cards kept", true, contains(p.gallery, card));
    }

    public static void main(String[] args){
        run("findFirstEmptyIndex", TestEngine::testFindFirstEmptyIndex);
        run("validIndex", TestEngine::testValidIndex);
        run("compactArray", TestEngine::testCompactArray);
        run("createPlayer", TestEngine::testCreatePlayer);
        run("new game", TestEngine::testNewGame);
        run("countWaterLilies", TestEngine::testCountWaterLilies);
        run("isInventoryEmpty", TestEngine::testIsInventoryEmpty);
        run("multiplier without card", TestEngine::testMultiplierNoCard);
        run("multiplier with cards", TestEngine::testMultiplierCards);
        run("multiplier Plato", TestEngine::testPlato);
        run("multiplier water lilies", TestEngine::testWaterLiliesBonus);
        run("multiplier rebirth", TestEngine::testRebirthBonus);
        run("thoughtPerReflection", TestEngine::testThoughtPerReflection);
        run("interval", TestEngine::testInterval);
        run("interval with time upgrade", TestEngine::testTimeUpgrade);
        run("thoughtPerSecond", TestEngine::testThoughtPerSecond);
        run("goldPerThought", TestEngine::testGoldPerThought);
        run("upgradePrice", TestEngine::testUpgradePrice);
        run("buyUpgrade", TestEngine::testBuyUpgrade);
        run("buyUpgrade last", TestEngine::testBuyLastUpgrade);
        run("update", TestEngine::testUpdate);
        run("update gallery gold", TestEngine::testGalleryGold);
        run("addCard", TestEngine::testAddCard);
        run("addCard full", TestEngine::testAddCardFull);
        run("buyCard", TestEngine::testBuyCard);
        run("equipArtwork empty slot", TestEngine::testEquipInEmptySlot);
        run("equipArtwork used slot", TestEngine::testEquipInUsedSlot);
        run("unequipArtwork", TestEngine::testUnequipArtwork);
        run("swapCharacter empty slot", TestEngine::testSwapCharacterEmptySlot);
        run("swapCharacter used slot", TestEngine::testSwapCharacterUsedSlot);
        run("rebirthThreshold", TestEngine::testRebirthThreshold);
        run("rebirth", TestEngine::testRebirth);

        System.out.println();
        System.out.println("passed : " + passed + ", failed : " + failed + ", crashed : " + crashed);
    }
}
