package wtf.vd.guidelang;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import wtf.vd.guidelang.GuidebookLanguage.ReloadTarget;

class GuidebookLanguageTest {
  @Test
  void resolvesAnOverrideWithoutChangingTheGameLanguage() {
    String override = GuidebookLanguage.normalize("  JA_JP ");
    assertTrue(GuidebookLanguage.isValid(override));
    assertEquals("ja_jp", GuidebookLanguage.resolve(override, "en_us"));
    assertEquals("en_us", GuidebookLanguage.resolve(GuidebookLanguage.FOLLOW_GAME, "en_us"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "../en_us", "en-us", "en__us", "en_$1"})
  void rejectsInvalidPathOrReplacementValues(String value) {
    assertFalse(GuidebookLanguage.isValid(value));
  }

  @ParameterizedTest
  @CsvSource({
      "false, false, false, NONE",
      "false, false, true, NONE",
      "true, false, false, NONE",
      "true, false, true, PATCHOULI",
      "false, true, false, CLIENT_RESOURCES",
      "false, true, true, CLIENT_RESOURCES",
      "true, true, false, CLIENT_RESOURCES",
      "true, true, true, CLIENT_RESOURCES"
  })
  void selectsOneReloadForTheInstalledMods(boolean patchouli, boolean guideMe,
                                          boolean inWorld, ReloadTarget expected) {
    assertEquals(expected, GuidebookLanguage.reloadTarget(patchouli, guideMe, inWorld));
  }
}
