package net.thorioum.fastertextdisplays.mixin;

import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import net.thorioum.fastertextdisplays.util.CachedTextLine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(DisplayRenderer.TextDisplayRenderer.class)
public class TextDisplayRendererMixin {

    //transform the saved lines into our custom CacheTextLine
    @Inject(method = "splitLines", at = @At("RETURN"), cancellable = true)
    private void wrapCachedLines(Component input, int width, CallbackInfoReturnable<Display.TextDisplay.CachedInfo> cir) {
        Display.TextDisplay.CachedInfo original = cir.getReturnValue();

        List<Display.TextDisplay.CachedLine> lines = new ArrayList<>(original.lines().size());

        for (Display.TextDisplay.CachedLine line : original.lines()) {
            lines.add(new Display.TextDisplay.CachedLine(new CachedTextLine(line.contents()), line.width()));
        }

        cir.setReturnValue(new Display.TextDisplay.CachedInfo(lines, original.width()));
    }
}
