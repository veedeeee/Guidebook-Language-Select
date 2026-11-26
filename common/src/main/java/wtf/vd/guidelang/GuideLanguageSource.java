package wtf.vd.guidelang;

import java.util.function.Predicate;

public record GuideLanguageSource(String id, Kind kind, String contributor) {
  public static GuideLanguageSource mod(String modId) {
    return new GuideLanguageSource(modId, Kind.MOD, "");
  }

  public static GuideLanguageSource guide(String guideId) {
    return new GuideLanguageSource(guideId, Kind.GUIDE, "");
  }

  public static GuideLanguageSource guideMe(String guideId, String guideNamespace, String pageNamespace,
                                            Predicate<String> isLoaded) {
    if (isLoaded.test(pageNamespace)) {
      return mod(pageNamespace);
    }
    if (pageNamespace.equals(guideNamespace)) {
      return guide(guideId);
    }
    return new GuideLanguageSource(guideId, Kind.CONTRIBUTION, pageNamespace);
  }

  public enum Kind {
    MOD,
    GUIDE,
    CONTRIBUTION
  }
}
