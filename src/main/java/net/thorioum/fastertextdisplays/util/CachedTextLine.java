package net.thorioum.fastertextdisplays.util;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public final class CachedTextLine implements FormattedCharSequence {

    private static final Cache<CachedTextLine, PreparedEntry> preparedCache =
            CacheBuilder.newBuilder()
                    .weakKeys()
                    .maximumWeight(1_000_000)
                    .weigher((CachedTextLine line, PreparedEntry entry) ->
                            Math.max(1, line.characterCount))
                    .expireAfterAccess(30, TimeUnit.SECONDS)
                    .build();

    private final FormattedCharSequence delegate;
    private final boolean cacheable;
    private final int characterCount;

    public CachedTextLine(FormattedCharSequence delegate) {
        this.delegate = delegate;

        int[] count = {0};

        this.cacheable = delegate.accept((_, style, _) -> {
            count[0]++;
            return !style.isObfuscated() && style.getFont() instanceof FontDescription.Resource;
        });

        this.characterCount = count[0];
    }

    @Override
    public boolean accept(@NonNull FormattedCharSink sink) {
        return this.delegate.accept(sink);
    }

    //the optimization real
    //cache the prepared text
    public Font.PreparedText prepare(Font font, float x, float y, int color, boolean shadow, boolean includeEmpty, int backgroundColor, Supplier<Font.PreparedText> factory) {
        if (!this.cacheable) {
            return factory.get();
        }

        PreparationKey key = new PreparationKey(font, x, y, color, shadow, includeEmpty, backgroundColor);

        PreparedEntry cached = preparedCache.getIfPresent(this);

        if (cached != null && cached.key().equals(key)) {
            return cached.text();
        }

        //only needs to prepare once
        //Lnet/minecraft/client/gui/Font;prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;
        Font.PreparedText prepared = factory.get();

        preparedCache.put(this, new PreparedEntry(key, prepared));

        return prepared;
    }

    public static void invalidateAll() {
        preparedCache.invalidateAll();
    }

    private record PreparationKey(Font font, float x, float y, int color, boolean shadow, boolean includeEmpty, int backgroundColor) {}

    private record PreparedEntry(PreparationKey key, Font.PreparedText text) {}
}
