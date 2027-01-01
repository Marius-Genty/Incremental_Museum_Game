public class TestEngine{
    static void check(String name, double expected, double actual){
        if (Math.abs(expected-actual)<0.0001){
            System.out.println("OK     " + name);
        }
        else {
            System.out.println("ERROR " + name + " : expected " + expected + ", obtained : " + actual);
        }
    }

    static void checkBool(String name, boolean expected, boolean actual){
        if(expected == actual){
            System.out.println("OK     " + name);
        }
        else {
            System.out.println("ERROR " + name + " : expected " + expected + ", obtained : " + actual);
        }
    }

    static Player newPlayer(){
        Player p = new Player();
        p.upgrades = new Upgrade[]{
            new Upgrade("Sophisme","None","None",0,10,1,1.0),
                new Upgrade("Aristotélisme","None","None",0,100,8,1.0),
                new Upgrade("Pragmatisme","None","None",0,1100,50,1.0),
                new Upgrade("Absurdisme","None","None",0,12000,300,1.0),
                new Upgrade("Stoïcisme","None","None",0,500,0,0.95)};
        p.lastUpdateTime = System.currentTimeMillis();
        return p;
    }



}
