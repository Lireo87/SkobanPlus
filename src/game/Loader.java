package game;

import com.google.gson.Gson;
import java.nio.file.*;

public class Loader {

    public static Level load(String filename) throws Exception {
        var json = Files.readString(Path.of(filename));
        return new Gson().fromJson(json, Level.class);
    }
}
