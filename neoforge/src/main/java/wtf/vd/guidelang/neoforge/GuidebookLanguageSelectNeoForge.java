package wtf.vd.guidelang.neoforge;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import wtf.vd.guidelang.GuidebookLanguageSelect;
import wtf.vd.guidelang.client.ClientGuideLanguages;
import wtf.vd.guidelang.client.ClientResourceReload;
import wtf.vd.guidelang.client.LanguageSelectScreen;
import wtf.vd.guidelang.client.LanguageSettings;

@Mod(value = GuidebookLanguageSelect.MOD_ID, dist = Dist.CLIENT)
public final class GuidebookLanguageSelectNeoForge {
  public GuidebookLanguageSelectNeoForge(ModContainer container, IEventBus modBus) {
    LanguageSettings.initialize(FMLPaths.CONFIGDIR.get());
    container.registerExtensionPoint(IConfigScreenFactory.class,
        (mod, parent) -> new LanguageSelectScreen(parent, ModList.get()::isLoaded,
            GuidebookLanguageSelectNeoForge::modName));
    modBus.addListener(GuidebookLanguageSelectNeoForge::registerReloadListener);
    NeoForge.EVENT_BUS.addListener(GuidebookLanguageSelectNeoForge::onTick);
  }

  private static String modName(String id) {
    return ModList.get().getModContainerById(id).map(mod -> mod.getModInfo().getDisplayName()).orElse(id);
  }

  private static void registerReloadListener(RegisterClientReloadListenersEvent event) {
    event.registerReloadListener((ResourceManagerReloadListener) ClientGuideLanguages::onResourceReload);
  }

  private static void onTick(ClientTickEvent.Post event) {
    var client = Minecraft.getInstance();
    ClientResourceReload.tick(client);
    ClientGuideLanguages.refresh(client, ModList.get()::isLoaded);
  }
}
