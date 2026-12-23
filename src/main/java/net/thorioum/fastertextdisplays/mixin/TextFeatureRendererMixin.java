package net.thorioum.fastertextdisplays.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import net.minecraft.util.FormattedCharSequence;
import net.thorioum.fastertextdisplays.util.CachedTextLine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TextFeatureRenderer.class)
public abstract class TextFeatureRendererMixin {

    @WrapOperation(method = "renderText", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;"))
    private static Font.PreparedText cachePreparedText(Font font, FormattedCharSequence text, float x, float y, int originalColor, boolean drawShadow, boolean includeEmpty, int backgroundColor, Operation<Font.PreparedText> original) {
        if (text instanceof CachedTextLine cached) {
            return cached.prepare(font, x, y, originalColor, drawShadow, includeEmpty, backgroundColor,() -> {
                    //this only gets called when the prepared text isn't cached
                    return original.call(font, text, x, y, originalColor, drawShadow, includeEmpty, backgroundColor);
                }
            );
        }

        return original.call(font, text, x, y, originalColor, drawShadow, includeEmpty, backgroundColor);
    }
}