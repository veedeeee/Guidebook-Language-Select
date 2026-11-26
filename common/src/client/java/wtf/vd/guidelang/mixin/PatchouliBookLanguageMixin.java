package wtf.vd.guidelang.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import wtf.vd.guidelang.GuidebookLanguage;
import wtf.vd.guidelang.client.LanguageSettings;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.BookContentsBuilder", remap = false)
abstract class PatchouliBookLanguageMixin {
  @ModifyArg(method = "loadLocalizedJson",
      at = @At(value = "INVOKE",
          target = "Ljava/lang/String;replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"),
      index = 1)
  private static String guidebookLanguageSelect$selectLanguage(String gameLanguage) {
    return GuidebookLanguage.resolve(LanguageSettings.language(), gameLanguage);
  }
}
