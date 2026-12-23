package net.thorioum.fastertextdisplays.mixin;

import net.minecraft.client.gui.font.FontManager;
import net.thorioum.fastertextdisplays.util.CachedTextLine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FontManager.class)
public class FontManagerMixin {

    //clear cache
    @Inject(method = {"apply", "updateOptions", "close"}, at = @At("HEAD"))
    private void invalidatePreparedText(CallbackInfo ci) {
        CachedTextLine.invalidateAll();
    }
}
