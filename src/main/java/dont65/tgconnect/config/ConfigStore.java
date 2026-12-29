package dont65.tgconnect.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dont65.tgconnect.lang.Language;
import dont65.tgconnect.lang.Text;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Чтение и запись настроек. @author Dont65 */
public class ConfigStore {
    private final Path dir = FabricLoader.getInstance().getConfigDir();
    private final Path file = dir.resolve("tgconnect.json");
    private final Path oldFile = dir.resolve("tgoverlay.json"); // настройки до переименования
    private Config config = new Config();

    public Config load() {
        try {
            Path source = Files.exists(file) ? file : oldFile;
            if (Files.exists(source)) {
                Config read = new Gson().fromJson(Files.readString(source), Config.class);
                if (read != null) config = read;
            }
            if (!Files.exists(file)) save();
        } catch (Exception e) {
            System.err.println("[tgConnect] could not read the config");
        }
        Text.setLanguage(Language.byCode(config.language));
        return config;
    }

    public void save() {
        try {
            Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(config));
        } catch (IOException e) {
            System.err.println("[tgConnect] could not save the config");
        }
    }
}
