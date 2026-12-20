package ru.harmony.legithud.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.harmony.legithud.LegitHudMod;

@Mixin(Mouse.class)
public class MouseLegitMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void harmony$onMouseButton(long window, int button, int action, int mods, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.currentScreen != null) return;

        if (button == 0 && action == 1) {
            LegitHudMod.recordLeftClick();
        }
    }
}
