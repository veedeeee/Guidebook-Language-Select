package wtf.vd.guidelang;

import java.util.HashMap;
import java.util.Set;

public final class GuideLanguageDiscovery {
  private static final String PATCHOULI_DEFAULT = "en_us";

  private GuideLanguageDiscovery() {
  }

  public static GuideLanguageCoverage patchouli(Set<String> paths) {
    var counts = new HashMap<String, Integer>();
    for (String path : paths) {
      int separator = path.indexOf('/');
      if (separator < 0 || !path.endsWith(".json")) {
        continue;
      }
      String language = path.substring(0, separator);
      String file = path.substring(separator + 1);
      if ((file.startsWith("entries/") || file.startsWith("categories/") || file.startsWith("templates/"))
          && paths.contains(PATCHOULI_DEFAULT + "/" + file) && isLanguageCode(language)) {
        counts.merge(language, 1, Integer::sum);
      }
    }
    return new GuideLanguageCoverage(counts.getOrDefault(PATCHOULI_DEFAULT, 0), counts);
  }

  public static GuideLanguageCoverage guideMe(Set<String> paths, Set<String> knownLanguages,
                                               String defaultLanguage, boolean ignoreTranslations) {
    var counts = new HashMap<String, Integer>();
    int total = 0;
    for (String path : paths) {
      if (!path.endsWith(".md")) {
        continue;
      }
      String translation = guideMeLanguage(path, knownLanguages);
      if (translation == null) {
        total++;
      } else if (!ignoreTranslations && !translation.equals(defaultLanguage)) {
        String base = path.substring(path.indexOf('/') + 1);
        if (guideMeLanguage(base, knownLanguages) == null && paths.contains(base)) {
          counts.merge(translation, 1, Integer::sum);
        }
      }
    }
    if (total > 0 && isLanguageCode(defaultLanguage)) {
      counts.put(defaultLanguage, total);
    }
    return new GuideLanguageCoverage(total, counts);
  }

  private static String guideMeLanguage(String path, Set<String> knownLanguages) {
    int separator = path.indexOf('/');
    if (!path.startsWith("_") || separator < 2) {
      return null;
    }
    String code = path.substring(1, separator);
    return knownLanguages.contains(code) && isLanguageCode(code) ? code : null;
  }

  private static boolean isLanguageCode(String code) {
    return !GuidebookLanguage.FOLLOW_GAME.equals(code) && GuidebookLanguage.isValid(code);
  }
}
