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

}
