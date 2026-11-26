package wtf.vd.guidelang;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import wtf.vd.guidelang.GuideLanguageCoverage.Status;

class GuideLanguageDiscoveryTest {
  private static final Set<String> KNOWN = Set.of("en_us", "fr_fr", "de_de", "ja_jp", "it_it", "ko_kr");

  @Test
  void combinesLanguagesAcrossGuidesWithoutRequiringEveryGuideToSupportThem() {
    Set<String> available = new HashSet<>(GuideLanguageDiscovery.patchouli(
        Set.of("en_us/entries/intro.json", "fr_fr/entries/intro.json")).languages());
    available.addAll(GuideLanguageDiscovery.guideMe(
        Set.of("intro.md", "_de_de/intro.md"), KNOWN, "en_us", false).languages());
    available.addAll(GuideLanguageDiscovery.guideMe(
        Set.of("intro.md", "_ja_jp/intro.md"), KNOWN, "en_us", false).languages());
    assertEquals(Set.of("en_us", "fr_fr", "de_de", "ja_jp"), available);
  }

  @Test
  void patchouliCountsOnlyTranslationsWithAMatchingEnglishFile() {
    var paths = Set.of("en_us/entries/nested/intro.json", "fr_fr/entries/nested/intro.json",
        "de_de/entries/orphan.json", "en_us/assets/image.json", "ja_jp/assets/image.json",
        "zh_cn/entries/nested/intro.png");
    assertEquals(Set.of("en_us", "fr_fr"), GuideLanguageDiscovery.patchouli(paths).languages());
  }

  @Test
  void guideMeUsesTheGuidesOriginalLanguageAndIgnoresUnmatchedTranslations() {
    var paths = Set.of("_examples/start.md", "_ja_jp/_examples/start.md", "_it_it/orphan.md",
        "image.png", "_en_us/image.png", "_ja_jp/_en_us/image.png");
    assertEquals(Set.of("fr_fr", "ja_jp"), GuideLanguageDiscovery.guideMe(paths, KNOWN, "fr_fr", false).languages());
    assertEquals(Set.of("fr_fr"), GuideLanguageDiscovery.guideMe(paths, KNOWN, "fr_fr", true).languages());
    assertEquals(Set.of(), GuideLanguageDiscovery.guideMe(Set.of("_it_it/orphan.md"), KNOWN, "fr_fr", false).languages());
  }

  @Test
  void reportsCoverageAcrossBothGuideFormatsForOneMod() {
    var patchouli = GuideLanguageDiscovery.patchouli(Set.of(
        "en_us/entries/intro.json", "fr_fr/entries/intro.json", "ja_jp/entries/orphan.json"));
    var guideMe = GuideLanguageDiscovery.guideMe(Set.of(
        "index.md", "untranslated.md", "_fr_fr/index.md"), KNOWN, "en_us", false);

    assertEquals(Status.SUPPORTED, patchouli.status("fr_fr"));
    assertEquals(Status.PARTIAL, guideMe.status("fr_fr"));
    assertEquals(Status.PARTIAL, patchouli.plus(guideMe).status("fr_fr"));
    assertEquals(Status.SUPPORTED, patchouli.plus(guideMe).status("en_us"));
    assertEquals(Status.FALLBACK, patchouli.plus(guideMe).status("ja_jp"));
  }

  @Test
  void countsTheGuideOriginalAsSupportedEvenWithAnExplicitOverrideForSomePages() {
    var guide = GuideLanguageDiscovery.guideMe(Set.of(
        "index.md", "more.md", "_fr_fr/index.md"), KNOWN, "fr_fr", false);
    assertEquals(Status.SUPPORTED, guide.status("fr_fr"));
  }
}
