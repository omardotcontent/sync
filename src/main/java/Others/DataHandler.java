package Others;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class DataHandler {
    private final JSONObject data;
    public static DataHandler INSTANCE;

    public DataHandler() {
        INSTANCE = this;

        JSONObject data;

        final File file = new File("data.json");

        try {
            data = file.createNewFile() ? new JSONObject() : new JSONObject(Files.readString(file.toPath()));
        } catch (final JSONException | IOException ignored) {
            data = new JSONObject();
        }

        this.data = data;
    }

    public JSONObject getData() {
        return data;
    }

    public void saveData() {
        final File file = new File("data.json");

        try {
            Files.writeString(file.toPath(), data.toString());
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }

}
