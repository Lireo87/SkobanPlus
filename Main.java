import game.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        var sc = new Scanner(System.in);

        System.out.println("Choisir un niveau :");
        System.out.println("1 - Facile");
        System.out.println("2 - Difficile");
        System.out.println("3 - Sans solution");

        int choix = Integer.parseInt(sc.nextLine().trim());
        String file = "levels/niveau" + choix + ".json";

        var level = Loader.load(file);
        var game = new Game(level, sc);
        game.run();
    }
}
