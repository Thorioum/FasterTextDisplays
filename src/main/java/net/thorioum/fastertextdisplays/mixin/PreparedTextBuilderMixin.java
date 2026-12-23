package net.thorioum.fastertextdisplays.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.Font$PreparedTextBuilder")
public abstract class PreparedTextBuilderMixin {

    @Unique
    private FontDescription lastFont;

    @Unique
    private int lastCodePoint;

    @Unique
    private BakedGlyph lastGlyph;

    //more targeted towards image style text displays
    //multiple "pixel" characters all same glyph different colors
    @WrapOperation(method = "accept(ILnet/minecraft/network/chat/Style;I)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;getGlyph(" +
                            "ILnet/minecraft/network/chat/Style;" +
                            ")Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;"))
    private BakedGlyph cacheGlyphLookup(Font font, int codepoint, Style style, Operation<BakedGlyph> original) {
        FontDescription description = style.getFont();

        if (style.isObfuscated() || !(description instanceof FontDescription.Resource)) {
            return original.call(font, codepoint, style);
        }

        //simple comparison of current to previous
        if (this.lastGlyph != null && this.lastCodePoint == codepoint && description.equals(this.lastFont)) {
            return this.lastGlyph;
        }

        BakedGlyph glyph = original.call(font, codepoint, style);

        this.lastFont = description;
        this.lastCodePoint = codepoint;
        this.lastGlyph = glyph;

        return glyph;
    }
}