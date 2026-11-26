package wtf.vd.guidelang;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import wtf.vd.guidelang.GuideLanguageCoverage.Status;
import wtf.vd.guidelang.GuideLanguageSource.Kind;

class GuideLanguageSourceTest {
  @Test
  void attributesAddonPagesSeparatelyFromTheHostGuide() {
    String addonId = "assemblermatrix_prioritization";
    var installed = Set.of("ae2", addonId);
    var knownLanguages = Set.of("en_us", "ja_jp");
    var results = Map.of(
        GuideLanguageSource.guideMe("ae2:guide", "ae2", "ae2", installed::contains),
        GuideLanguageDiscovery.guideMe(Set.of("index.md"), knownLanguages, "en_us", false),
        GuideLanguageSource.guideMe("ae2:guide", "ae2", addonId, installed::contains),
        GuideLanguageDiscovery.guideMe(Set.of("index.md", "_ja_jp/index.md"), knownLanguages, "en_us", false));

    assertEquals(Status.FALLBACK, results.get(GuideLanguageSource.mod("ae2")).status("ja_jp"));
    assertEquals(Status.SUPPORTED, results.get(GuideLanguageSource.mod(addonId)).status("ja_jp"));
  }

  @Test
  void leavesUnattributedPagesSeparateInsteadOfCreditingTheHostMod() {
    var installed = Set.of("ae2");
    assertEquals(new GuideLanguageSource("ae2:guide", Kind.CONTRIBUTION, "pack_pages"),
        GuideLanguageSource.guideMe("ae2:guide", "ae2", "pack_pages", installed::contains));
    assertEquals(GuideLanguageSource.guide("pack_pages:guide"),
        GuideLanguageSource.guideMe("pack_pages:guide", "pack_pages", "pack_pages", installed::contains));
  }
}
