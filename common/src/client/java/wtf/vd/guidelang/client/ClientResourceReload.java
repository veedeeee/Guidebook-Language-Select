package wtf.vd.guidelang.client;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Overlay;

public final class ClientResourceReload {
  private static Pending active;

  private ClientResourceReload() {
  }

  static void start(Minecraft minecraft, Consumer<Throwable> onFinish) {
    if (active != null || minecraft.getOverlay() != null) {
      throw new IllegalStateException("A client resource reload is already in progress");
    }
    var completion = minecraft.reloadResourcePacks();
    active = new Pending(completion, minecraft.getOverlay(), onFinish);
  }

  public static void tick(Minecraft minecraft) {
    Pending pending = active;
    if (pending == null) {
      return;
    }
    if (pending.completion().isDone()) {
      active = null;
      pending.completion().whenComplete((unused, failure) -> pending.onFinish().accept(failure));
    } else if (minecraft.getOverlay() != pending.overlay()) {
      // Vanilla leaves the original future pending when it replaces the overlay to recover.
      active = null;
      pending.onFinish().accept(new IllegalStateException("Client resource reload did not complete"));
    }
  }

  private record Pending(CompletableFuture<Void> completion, Overlay overlay,
                         Consumer<Throwable> onFinish) {
  }
}
