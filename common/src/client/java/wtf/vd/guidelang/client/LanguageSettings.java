package wtf.vd.guidelang.client;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import org.slf4j.Logger;
import wtf.vd.guidelang.GuidebookLanguage;
import wtf.vd.guidelang.GuidebookLanguageSelect;

public final class LanguageSettings {
  private static final Logger LOGGER = LogUtils.getLogger();
  private static final String KEY = "guidebookLanguage";
  private static volatile String language = GuidebookLanguage.FOLLOW_GAME;
  private static Path file;

  private LanguageSettings() {
  }

  public static void initialize(Path configDirectory) {
    file = configDirectory.resolve(GuidebookLanguageSelect.MOD_ID + ".properties");
    if (Files.notExists(file)) {
      return;
    }
    try (var reader = Files.newBufferedReader(file)) {
      var config = new Properties();
      config.load(reader);
      var saved = GuidebookLanguage.normalize(config.getProperty(KEY, GuidebookLanguage.FOLLOW_GAME));
      if (GuidebookLanguage.isValid(saved)) {
        language = saved;
      } else {
        LOGGER.warn("Invalid guidebook language in {}", file);
      }
    } catch (IOException | IllegalArgumentException e) {
      LOGGER.warn("Could not read guidebook language settings", e);
    }
  }

  public static String language() {
    return language;
  }

  static void save(String value) throws IOException {
    Files.createDirectories(file.getParent());
    var pending = Files.createTempFile(file.getParent(), GuidebookLanguageSelect.MOD_ID, ".tmp");
    try {
      Files.writeString(pending, KEY + "=" + value + "\n");
      Files.move(pending, file, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(pending);
    }
    language = value;
  }
}
