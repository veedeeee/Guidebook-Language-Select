package wtf.vd.guidelang.client;

final class PatchouliReload {
  private PatchouliReload() {
  }

  static void reload() throws ReflectiveOperationException {
    // Patchouli exposes no public API for reloading the already-open client's books.
    var registry = Class.forName("vazkii.patchouli.client.book.ClientBookRegistry");
    var instance = registry.getField("INSTANCE").get(null);
    registry.getMethod("reload").invoke(instance);
  }
}
