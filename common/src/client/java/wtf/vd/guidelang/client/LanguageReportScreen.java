package wtf.vd.guidelang.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import wtf.vd.guidelang.GuideLanguageCoverage.Status;

final class LanguageReportScreen extends Screen {
  private static final String TEXT = "screen.guidebook_language_select.report.";
  private final Screen parent;
  private final Component language;
  private final List<Row> supported = new ArrayList<>();
  private final List<Row> fallback = new ArrayList<>();

  LanguageReportScreen(Screen parent, Component language, String code, Function<String, String> modName) {
    super(Component.translatable(TEXT + "title"));
    this.parent = parent;
    this.language = language;
    ClientGuideLanguages.coverage().forEach((source, coverage) -> {
      Component name = switch (source.kind()) {
        case MOD -> Component.literal(modName.apply(source.id()));
        case GUIDE -> Component.translatable(TEXT + "guide", source.id());
        case CONTRIBUTION -> Component.translatable(TEXT + "contribution", source.id(), source.contributor());
      };
      Status status = coverage.status(code);
      if (status == Status.PARTIAL) {
        supported.add(new Row(name.getString(), Component.translatable(TEXT + "partial", name)));
      } else {
        (status == Status.SUPPORTED ? supported : fallback).add(new Row(name.getString(), name));
      }
    });
    var order = Comparator.comparing(Row::sortKey, String.CASE_INSENSITIVE_ORDER).thenComparing(Row::sortKey);
    supported.sort(order);
    fallback.sort(order);
  }

  @Override
  protected void init() {
    addRenderableWidget(new ReportList());
    addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
        .bounds(width / 2 - 50, height - 27, 100, 20).build());
  }

  @Override
  public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
    graphics.fill(0, 0, width, height, 0xD0101010);
    super.render(graphics, mouseX, mouseY, delta);
    graphics.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
    graphics.drawCenteredString(font, language, width / 2, 28, 0xD0D0D0);
  }

  @Override
  public void onClose() {
    minecraft.setScreen(parent);
  }

  private record Row(String sortKey, Component label) {
  }

  private final class ReportList extends LanguageListWidget<ReportList.Entry> {
    private ReportList() {
      super(LanguageReportScreen.this.minecraft, LanguageReportScreen.this.width,
          LanguageReportScreen.this.height, 42, LanguageReportScreen.this.height - 34);
      addSection(Component.translatable(TEXT + "supported", language), 0x55FF55, supported);
      addSection(Component.translatable(TEXT + "fallback"), 0xFF5555, fallback);
    }

    @Override
    public int getRowWidth() {
      return Math.min(LanguageReportScreen.this.width - 30, 340);
    }

    private void addSection(Component title, int color, List<Row> rows) {
      addEntry(new Entry(title, color));
      if (rows.isEmpty()) {
        addEntry(new Entry(Component.translatable(TEXT + "none"), 0xA0A0A0));
      } else {
        rows.forEach(row -> addEntry(new Entry(row.label(), 0xFFFFFF)));
      }
    }

    private final class Entry extends ObjectSelectionList.Entry<Entry> {
      private final Component label;
      private final int color;

      private Entry(Component label, int color) {
        this.label = label;
        this.color = color;
      }

      @Override
      public void render(GuiGraphics graphics, int index, int top, int left, int width, int height,
                         int mouseX, int mouseY, boolean hovered, float delta) {
        int y = top + (height - font.lineHeight) / 2;
        if (font.width(label) <= width - 8) {
          graphics.drawString(font, label, left + 4, y, color);
        } else {
          String shortened = font.plainSubstrByWidth(label.getString(), width - 8 - font.width("..."));
          graphics.drawString(font, shortened + "...", left + 4, y, color);
        }
      }

      @Override
      public Component getNarration() {
        return label;
      }
    }
  }
}
