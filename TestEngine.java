public class TestEngine{
    static void check(String name, double expected, double obtained){
        if (Math.abs(expected-obtained)<0.0001){
            System.out.println("OK     " + name);
        } else {
            System.out.println("ERROR " + name + " : expected " + expected + ", obtained : " + obtained);
        }
    }
}
