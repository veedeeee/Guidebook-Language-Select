package wtf.vd.guidelang.client;

import com.mojang.logging.LogUtils;
import java.util.Comparator;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import wtf.vd.guidelang.GuidebookLanguage;

public final class LanguageSelectScreen extends Screen {
  private static final Logger LOGGER = LogUtils.getLogger();
  private static final String TEXT = "screen.guidebook_language_select.";
  private final Screen parent;
  private final Predicate<String> isLoaded;
  private final Function<String, String> modName;
  private LanguageList languageList;
  private Set<String> available = Set.of();
  private Button applyButton;
  private Button doneButton;
  private Component status = Component.empty();
  private String pendingLanguage;
  private String resultLanguage;
  private int ticksUntilReload;
  private boolean inProgress;

  public LanguageSelectScreen(Screen parent, Predicate<String> isLoaded, Function<String, String> modName) {
    super(Component.translatable(TEXT + "title"));
    this.parent = parent;
    this.isLoaded = isLoaded;
    this.modName = modName;
  }

  @Override
  protected void init() {
    String previousSelection = languageList == null ? LanguageSettings.language() : languageList.selectedCode();
    ClientGuideLanguages.refresh(minecraft, isLoaded);
    available = ClientGuideLanguages.languages();
    int x = width / 2 - 100;
    int y = height - 27;
    languageList = addRenderableWidget(new LanguageList());
    languageList.populate(previousSelection);
    applyButton = addRenderableWidget(Button.builder(Component.translatable(TEXT + "apply"),
        button -> beginApply()).bounds(x, y, 96, 20).build());
    doneButton = addRenderableWidget(Button.builder(Component.translatable("gui.done"),
        button -> onClose()).bounds(x + 104, y, 96, 20).build());
    setBusy(inProgress);
  }

  @Override
  public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
    graphics.fill(0, 0, width, height, 0xD0101010);
    super.render(graphics, mouseX, mouseY, delta);
    String configured = LanguageSettings.language();
    Component hint;
    if (!GuidebookLanguage.FOLLOW_GAME.equals(configured) && !available.contains(configured)) {
      hint = Component.translatable(TEXT + "unavailable", configured);
    } else {
      hint = Component.translatable(TEXT + (available.isEmpty() ? "empty" : "hint"));
    }
    graphics.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
    graphics.drawCenteredString(font, hint, width / 2, 28, 0xD0D0D0);
    graphics.drawCenteredString(font, status, width / 2, height - 42, 0xFFFFFF);
  }

  @Override
  public void tick() {
    if (resultLanguage != null && minecraft.getOverlay() == null) {
      String language = resultLanguage;
      resultLanguage = null;
      ClientGuideLanguages.refresh(minecraft, isLoaded);
      minecraft.setScreen(new LanguageReportScreen(this, languageLabel(language), language, modName));
      return;
    }
    if (!inProgress && !available.equals(ClientGuideLanguages.languages())) {
      available = ClientGuideLanguages.languages();
      languageList.populate(languageList.selectedCode());
    }
    if (pendingLanguage != null && ticksUntilReload > 0) {
      --ticksUntilReload;
    }
    if (pendingLanguage != null && ticksUntilReload == 0 && minecraft.getOverlay() == null) {
      String value = pendingLanguage;
      pendingLanguage = null;
      applyLanguage(value);
    }
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    return inProgress || super.mouseClicked(mouseX, mouseY, button);
  }

  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    return inProgress || super.keyPressed(keyCode, scanCode, modifiers);
  }

  @Override
  public void onClose() {
    if (!inProgress) {
      minecraft.setScreen(parent);
    }
  }

  private void beginApply() {
    if (inProgress) {
      return;
    }
    setBusy(true);
    pendingLanguage = languageList.selectedCode();
    ticksUntilReload = 2;
    report("starting");
  }

  private void applyLanguage(String value) {
    var target = GuidebookLanguage.reloadTarget(isLoaded.test("patchouli"),
        isLoaded.test("guideme"), minecraft.level != null);
    try {
      LanguageSettings.save(value);
      switch (target) {
        case CLIENT_RESOURCES -> ClientResourceReload.start(minecraft, failure -> finish(value, failure));
        case PATCHOULI -> {
          PatchouliReload.reload();
          finish(value, null);
        }
        case NONE -> finish(value, null);
      }
    } catch (Exception | LinkageError failure) {
      finish(value, failure);
    }
  }

  private void finish(String language, Throwable failure) {
    if (failure != null) {
      LOGGER.error("Could not apply guidebook language", failure);
    } else if (!GuidebookLanguage.FOLLOW_GAME.equals(language)) {
      resultLanguage = language;
    }
    report(failure == null ? "complete" : "failed");
    setBusy(false);
  }

  private Component languageLabel(String code) {
    var info = minecraft.getLanguageManager().getLanguage(code);
    return info == null ? Component.literal(code) : info.toComponent();
  }

  private void report(String key) {
    status = Component.translatable(TEXT + key);
    if (minecraft.player != null) {
      minecraft.player.sendSystemMessage(status);
    }
  }

  private void setBusy(boolean busy) {
    inProgress = busy;
    applyButton.active = !busy;
    doneButton.active = !busy;
  }

  private final class LanguageList extends LanguageListWidget<LanguageList.Entry> {
    private LanguageList() {
      super(LanguageSelectScreen.this.minecraft, LanguageSelectScreen.this.width,
          LanguageSelectScreen.this.height, 42, LanguageSelectScreen.this.height - 50);
    }

    private void populate(String preferred) {
      clearEntries();
      var followGame = new Entry(GuidebookLanguage.FOLLOW_GAME, Component.translatable(TEXT + "follow_game"));
      addEntry(followGame);
      setSelected(followGame);
      available.stream()
          .map(code -> new Entry(code, languageLabel(code)))
          .sorted(Comparator.comparing((Entry entry) -> entry.label.getString(), String.CASE_INSENSITIVE_ORDER)
              .thenComparing(entry -> entry.code))
          .forEach(entry -> {
            addEntry(entry);
            if (entry.code.equals(preferred)) {
              setSelected(entry);
            }
          });
      centerScrollOn(getSelected());
    }

    private String selectedCode() {
      var selected = getSelected();
      return selected == null ? GuidebookLanguage.FOLLOW_GAME : selected.code;
    }

    private final class Entry extends ObjectSelectionList.Entry<Entry> {
      private final String code;
      private final Component label;

      private Entry(String code, Component label) {
        this.code = code;
        this.label = label;
      }

      @Override
      public void render(GuiGraphics graphics, int index, int top, int left, int width, int height,
                         int mouseX, int mouseY, boolean hovered, float delta) {
        graphics.drawCenteredString(font, label, left + width / 2, top + (height - font.lineHeight) / 2, 0xFFFFFF);
      }

      @Override
      public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
          return false;
        }
        setSelected(this);
        return true;
      }

      @Override
      public Component getNarration() {
        return label;
      }
    }
  }
}
