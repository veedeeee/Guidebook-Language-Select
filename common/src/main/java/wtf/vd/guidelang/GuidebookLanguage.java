package wtf.vd.guidelang;

import java.util.Locale;

public final class GuidebookLanguage {
  public static final String FOLLOW_GAME = "follow_game";

  private GuidebookLanguage() {
  }

  public static String normalize(String value) {
    return value.strip().toLowerCase(Locale.ROOT);
  }

  public static boolean isValid(String value) {
    return value.length() <= 64 && value.matches("[a-z0-9]+(?:_[a-z0-9]+)*");
  }

  public static String resolve(String configured, String gameLanguage) {
    return FOLLOW_GAME.equals(configured) ? gameLanguage : configured;
  }

  public static ReloadTarget reloadTarget(boolean patchouli, boolean guideMe, boolean inWorld) {
    if (guideMe) {
      return ReloadTarget.CLIENT_RESOURCES;
    }
    return patchouli && inWorld ? ReloadTarget.PATCHOULI : ReloadTarget.NONE;
  }

  public enum ReloadTarget {
    NONE,
    PATCHOULI,
    CLIENT_RESOURCES
  }
}
