package wtf.vd.guidelang.client;

import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import wtf.vd.guidelang.GuideLanguageCoverage;
import wtf.vd.guidelang.GuideLanguageDiscovery;
import wtf.vd.guidelang.GuideLanguageSource;

public final class ClientGuideLanguages {
  private static final Logger LOGGER = LogUtils.getLogger();
  private static final String PATCHOULI_ROOT = "patchouli_books";
  private static Set<String> languages = Set.of();
  private static Map<GuideLanguageSource, GuideLanguageCoverage> coverage = Map.of();
  private static boolean dirty = true;

  private ClientGuideLanguages() {
  }

  public static void onResourceReload(ResourceManager manager) {
    dirty = true;
  }

  public static void refresh(Minecraft minecraft, Predicate<String> isLoaded) {
    if (!dirty || minecraft.getOverlay() != null) {
      return;
    }
    // Both guide registries must finish applying the reload before they are queried.
    dirty = false;
    var resources = minecraft.getResourceManager();
    Map<GuideLanguageSource, GuideLanguageCoverage> found = new HashMap<>();
    if (isLoaded.test("patchouli")) {
      try {
        collectPatchouli(resources, found);
      } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
        LOGGER.warn("Could not discover Patchouli guide languages", failure);
      }
    }
    if (isLoaded.test("guideme")) {
      try {
        collectGuideMe(resources, minecraft.getLanguageManager().getLanguages().keySet(), isLoaded, found);
      } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
        LOGGER.warn("Could not discover GuideME guide languages", failure);
      }
    }
    coverage = Map.copyOf(found);
    Set<String> available = new HashSet<>();
    coverage.values().forEach(entry -> available.addAll(entry.languages()));
    languages = Set.copyOf(available);
  }

  static Set<String> languages() {
    return languages;
  }

  static Map<GuideLanguageSource, GuideLanguageCoverage> coverage() {
    return coverage;
  }

  private static void collectPatchouli(ResourceManager resources, Map<GuideLanguageSource, GuideLanguageCoverage> found)
      throws ReflectiveOperationException {
    Class<?> registry = Class.forName("vazkii.patchouli.common.book.BookRegistry");
    var books = (Map<?, ?>) registry.getField("books").get(registry.getField("INSTANCE").get(null));
    var bookClass = Class.forName("vazkii.patchouli.common.book.Book");
    var external = bookClass.getField("isExternal");
    var ownerField = bookClass.getField("owner");
    var ownerId = ownerField.getType().getMethod("getId");
    Map<String, GuideLanguageSource> installedBooks = new HashMap<>();
    for (var entry : books.entrySet()) {
      if (!external.getBoolean(entry.getValue())) {
        var owner = ownerField.get(entry.getValue());
        String id = entry.getKey().toString();
        installedBooks.put(id, owner == null ? GuideLanguageSource.guide(id)
            : GuideLanguageSource.mod((String) ownerId.invoke(owner)));
      }
    }
    Map<String, Set<String>> pathsByBook = new HashMap<>();
    for (var resource : resources.listResources(PATCHOULI_ROOT, id -> id.getPath().endsWith(".json")).keySet()) {
      String path = resource.getPath().substring(PATCHOULI_ROOT.length() + 1);
      int separator = path.indexOf('/');
      if (separator < 0) {
        continue;
      }
      String id = resource.getNamespace() + ":" + path.substring(0, separator);
      if (installedBooks.containsKey(id)) {
        pathsByBook.computeIfAbsent(id, key -> new HashSet<>()).add(path.substring(separator + 1));
      }
    }
    pathsByBook.forEach((id, paths) -> addCoverage(found, installedBooks.get(id),
        GuideLanguageDiscovery.patchouli(paths)));
  }

  private static void collectGuideMe(ResourceManager resources, Set<String> knownLanguages, Predicate<String> isLoaded,
                                     Map<GuideLanguageSource, GuideLanguageCoverage> found)
      throws ReflectiveOperationException {
    var registry = Class.forName("guideme.Guides");
    var guides = (Collection<?>) registry.getMethod("getAll").invoke(null);
    var guideClass = Class.forName("guideme.Guide");
    var contentRoot = guideClass.getMethod("getContentRootFolder");
    var guideId = guideClass.getMethod("getId");
    var defaultLanguage = Class.forName("guideme.internal.MutableGuide").getMethod("getDefaultLanguage");
    var client = Class.forName("guideme.internal.GuideMEClient");
    boolean ignoreTranslations = (boolean) client.getMethod("isIgnoreTranslatedGuides")
        .invoke(client.getMethod("instance").invoke(null));
    for (Object guide : guides) {
      var id = (ResourceLocation) guideId.invoke(guide);
      String root = (String) contentRoot.invoke(guide);
      String original = (String) defaultLanguage.invoke(guide);
      Map<String, Set<String>> pathsByNamespace = new HashMap<>();
      for (var resource : resources.listResources(root, file -> file.getPath().endsWith(".md")).keySet()) {
        pathsByNamespace.computeIfAbsent(resource.getNamespace(), key -> new HashSet<>())
            .add(resource.getPath().substring(root.length() + 1));
      }
      pathsByNamespace.forEach((namespace, paths) -> addCoverage(found,
          GuideLanguageSource.guideMe(id.toString(), id.getNamespace(), namespace, isLoaded),
          GuideLanguageDiscovery.guideMe(paths, knownLanguages, original, ignoreTranslations)));
    }
  }

  private static void addCoverage(Map<GuideLanguageSource, GuideLanguageCoverage> found,
                                  GuideLanguageSource source, GuideLanguageCoverage guide) {
    if (guide.total() > 0) {
      found.merge(source, guide, GuideLanguageCoverage::plus);
    }
  }
}
