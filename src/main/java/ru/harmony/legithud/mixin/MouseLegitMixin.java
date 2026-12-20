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

            // Check touch/click on the top-right GUI button
            if (LegitHudMod.showGuiButton) {
                double scale = client.getWindow().getScaleFactor();
                int sw = client.getWindow().getScaledWidth();
                int btnW = 54;
                int btnH = 18;
                int bx = sw - btnW - 8;
                int by = 8;

                double mx = client.mouse.getX() / scale;
                double my = client.mouse.getY() / scale;
                if (mx >= bx && mx <= bx + btnW && my >= by && my <= by + btnH) {
                    LegitHudMod.requestOpenGui();
                }
            }
        }
    }
}
