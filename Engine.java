public class Engine{
    public static final double REFLECTION_INTERVAL = 1.0;
    public static final double BASE_GOLD_PER_THOUGHT = 0.001;
    public static final double GOLD_PER_GALLERY_WORK = 0.01;
    public static final double PRICE_GROWTH =  1.15;
    public static final double BASE_REBIRTH_THRESHOLD = 1000000.0;
    public static final double REBIRTH_GROWTH = 10.0;
    public static final double REBIRTH_BONUS = 0.5;

    // GENERAL FUNCTIONS

    public static int findFirstEmptyIndex(Object[] array){
        for(int i=0; i<array.length; i++){
            if (array[i] == null) {
                return i;
            }
        }
        return -1;
    }

    public static boolean validIndex(Object[] array, int index){
        if(index>array.length-1 || index<0){
            return false;
        }
        return true;
    }

    public static void compactArray(Object[] array){
        if (array ==null){
            return;
        }
        int lastEmpty = 0;
        for(int current = 0;current<array.length;current++){
            if(array[current] != null){
                if(current!=lastEmpty){
                    array[lastEmpty] = array[current];
                    array[current] = null;
                }
                lastEmpty++;
            }
        }
    }



    // ------------------

    public static Player createPlayer(Upgrade[] upgrades){
        Player player = new Player();
        player.upgrades = upgrades;
        player.inventory = new Card[3];
        player.gallery = new Card[100];
        player.pantheon = new Card[10];
        player.character = new Card[1];
        player.lastUpdateTime = System.currentTimeMillis();
        return player;
    }

    public static int countWaterLilies(Player p){
        int total = 0;
        for(int i = 0; i<p.inventory.length;i++){
            Card card = p.inventory[i];
            if(card!=null && card.effect.equals(Card.EFFECT_WATER_LILIES)){
                total +=1;
            }
        }
        for(int i = 0; i<p.gallery.length;i++){
            Card card = p.gallery[i];
            if(card!=null&&card.effect.equals(Card.EFFECT_WATER_LILIES)){
                total+=1;
            }
        }
        return total;
    }

    public static boolean isInventoryEmpty(Player p){
        int i = 0;
        while(i<p.inventory.length){
            if(p.inventory[i]!=null){
                return false;
            }
            i+=1;
        }
        return true;
    }

    public static double multiplier(Player p, String target){
        double result = 1.0;
        for(int i=0;i<p.inventory.length;i++){
            Card card = p.inventory[i];
            if(card!=null && card.effect.equals(target)){
                result=result*card.value;
            }
        }
        for(int i=0;i<p.character.length;i++){
            Card card = p.character[i];
            if(card!=null & card.effect.equals(target)){
                result=result*card.value;
            }
        }
        return result;
    }

    public static double thoughtPerReflection(Player p){
        return REFLECTION_INTERVAL * multiplier(p,Card.EFFECT_THOUGHTS);
    }

    public static double interval(Player p){
        double result = REFLECTION_INTERVAL * multiplier(p,Card.EFFECT_TIME);
        for(int i = 0;i<p.upgrades.length;i++){
            result = result * p.upgrades[i].timeFactor;
        }
        return result;

    }

    public static double thoughtPerSecond(Player p){
        return (double) thoughtPerReflection(p)/interval(p);
    }

    public static double goldPerThought(Player p){
        return BASE_GOLD_PER_THOUGHT*multiplier(p, Card.EFFECT_GOLD);
    }

    public static double upgradePrice(Player p, int index){
        Upgrade upgrade = p.upgrades[index];
        return Math.round(upgrade.basePrice * Math.pow(PRICE_GROWTH,upgrade.level*multiplier(p,Card.EFFECT_PRICE)));
    }

    public static boolean buyUpgrade(Player p, int index){
        if(index<p.upgrades.length-1
                && index>=0
                && p.thoughts >= upgradePrice(p, index)){
            p.thoughts -= upgradePrice(p, index);
            p.upgrades[index].level += 1;
            return true;
                }
        return false;
    }

    public static void update(Player p, long now){
        long seconds = now-p.lastUpdateTime;
        double gain  = seconds*thoughtPerSecond(p);
        p.thoughts += gain;
        p.gold += gain*goldPerThought(p)+seconds*GOLD_PER_GALLERY_WORK*p.galleryCount;
        p.lastUpdateTime = now;
    }

    //Cards

    public static boolean addCard(Player p, Card card){
        int index;
        if(card.isCharacter){
            index = findFirstEmptyIndex(p.pantheon);
            if(index < 0){
                return false;
            }
            p.pantheon[index] = card;
            p.pantheonCount += 1;
            card.owned = true;
            return true;
        }
        index = findFirstEmptyIndex(p.gallery);
        if(index<0){
            return false;
        }
        p.gallery[index] = card;
        p.galleryCount += 1;
        card.owned = true;
        return true;
    }

    public static boolean buyCard(Player p, Card card){
        if(card.owned || p.gold < card.price){
            return false;
        }
        if(!(addCard(p,card))){
            return false;
        }
        p.gold -= card.price;
        return true;
    }




    public static boolean equipArtwork(Player p, int galleryIndex, int slot) {
        if (p == null || p.gallery == null || p.inventory == null) {
            return false;
        }
        if (!validIndex(p.gallery, galleryIndex) || !validIndex(p.inventory, slot)) {
            return false;
        }
        Card galleryCard = p.gallery[galleryIndex];
        if (galleryCard == null) {
            return false;
        }
        Card inventoryCard = p.inventory[slot];
        p.inventory[slot] = galleryCard;
        p.gallery[galleryIndex] = inventoryCard;
        if (inventoryCard == null) {
            p.galleryCount -= 1;
            compactArray(p.gallery);
        }
        return true;
    }



    public static boolean unequipArtwork(Player p, int slot){
        if(!validIndex(p.inventory, slot) || p.inventory[slot] == null){
            return false;
        }
        p.gallery[findFirstEmptyIndex(p.gallery)]=p.inventory[slot];
        p.inventory[slot] = null;
        p.galleryCount += 1;
        compactArray(p.inventory);
        return true;

    }

    public static boolean swapCharacter(Player p, int pantheonIndex, int characterSlot){
        if(!validIndex(p.pantheon,pantheonIndex)
        || !validIndex(p.character,characterSlot)
        || p.pantheon[pantheonIndex] == null ){
            return false;
        }
        Card pantheonCharacter = p.pantheon[pantheonIndex];
        Card equippedCharacter = p.character[characterSlot];
        p.pantheon[pantheonIndex] = equippedCharacter;
        p.character[characterSlot] = pantheonCharacter;
        if(equippedCharacter == null){
            p.pantheonCount -=1;
            compactArray(p.pantheon);
        }
        return true;

    }

    public static double rebirthThreshold(Player p){
        return BASE_REBIRTH_THRESHOLD * Math.pow(REBIRTH_GROWTH,p.rebirthCount);
    }

    public static boolean rebirth(Player p){
        if(p.thoughts < rebirthThreshold(p)){
            return false;
        }
        p.thoughts = 0;
        p.gold = 0;
        for(int i = 0;i<p.upgrades.length;i++){
            p.upgrades[i].level = 0;
        }
        p.rebirthCount += 1;
        return true;
    }


}
