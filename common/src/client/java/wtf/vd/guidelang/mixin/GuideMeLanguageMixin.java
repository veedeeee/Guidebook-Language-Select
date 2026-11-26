package wtf.vd.guidelang.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import wtf.vd.guidelang.GuidebookLanguage;
import wtf.vd.guidelang.client.LanguageSettings;

@Pseudo
@Mixin(targets = "guideme.internal.util.LangUtil", remap = false)
abstract class GuideMeLanguageMixin {
  @Inject(method = "getCurrentLanguage", at = @At("HEAD"), cancellable = true)
  private static void guidebookLanguageSelect$selectLanguage(CallbackInfoReturnable<String> callback) {
    String language = LanguageSettings.language();
    if (!GuidebookLanguage.FOLLOW_GAME.equals(language)) {
      callback.setReturnValue(language);
    }
  }
}
