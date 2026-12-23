package net.thorioum.fastertextdisplays.mixin;

import net.minecraft.client.Minecraft;
import net.thorioum.fastertextdisplays.FasterTextDisplays;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onInit(CallbackInfo info) {
        FasterTextDisplays.INSTANCE.onInitializeClient();
    }

}
