package wtf.vd.guidelang;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public record GuideLanguageCoverage(int total, Map<String, Integer> available) {
  public GuideLanguageCoverage {
    available = Map.copyOf(available);
  }

  public Set<String> languages() {
    return available.keySet();
  }

  public GuideLanguageCoverage plus(GuideLanguageCoverage other) {
    var counts = new HashMap<>(available);
    other.available.forEach((language, count) -> counts.merge(language, count, Integer::sum));
    return new GuideLanguageCoverage(total + other.total, counts);
  }

  public Status status(String language) {
    int count = available.getOrDefault(language, 0);
    return count == 0 ? Status.FALLBACK : count < total ? Status.PARTIAL : Status.SUPPORTED;
  }

  public enum Status {
    SUPPORTED,
    PARTIAL,
    FALLBACK
  }
}
