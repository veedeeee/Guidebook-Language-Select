package wtf.vd.guidelang.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import wtf.vd.guidelang.GuidebookLanguageSelect;
import wtf.vd.guidelang.client.ClientGuideLanguages;
import wtf.vd.guidelang.client.ClientResourceReload;
import wtf.vd.guidelang.client.LanguageSelectScreen;
import wtf.vd.guidelang.client.LanguageSettings;

@Mod(GuidebookLanguageSelect.MOD_ID)
public final class GuidebookLanguageSelectForge {
  public GuidebookLanguageSelectForge() {
    if (FMLEnvironment.dist == Dist.CLIENT) {
      Client.register();
    }
  }

  private static final class Client {
    @SuppressWarnings("removal")
    private static void register() {
      LanguageSettings.initialize(FMLPaths.CONFIGDIR.get());
      ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
          () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) ->
              new LanguageSelectScreen(parent, ModList.get()::isLoaded, Client::modName)));
      FMLJavaModLoadingContext.get().getModEventBus().addListener(Client::registerReloadListener);
      MinecraftForge.EVENT_BUS.addListener(Client::onTick);
    }

    private static String modName(String id) {
      return ModList.get().getModContainerById(id).map(mod -> mod.getModInfo().getDisplayName()).orElse(id);
    }

    private static void registerReloadListener(RegisterClientReloadListenersEvent event) {
      event.registerReloadListener((ResourceManagerReloadListener) ClientGuideLanguages::onResourceReload);
    }

    private static void onTick(TickEvent.ClientTickEvent event) {
      if (event.phase == TickEvent.Phase.END) {
        var client = Minecraft.getInstance();
        ClientResourceReload.tick(client);
        ClientGuideLanguages.refresh(client, ModList.get()::isLoaded);
      }
    }
  }
}
