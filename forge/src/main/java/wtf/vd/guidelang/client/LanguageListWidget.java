package wtf.vd.guidelang.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;

abstract class LanguageListWidget<E extends ObjectSelectionList.Entry<E>> extends ObjectSelectionList<E> {
  LanguageListWidget(Minecraft minecraft, int width, int height, int top, int bottom) {
    super(minecraft, width, height, top, bottom, 18);
  }
}
