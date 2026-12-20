package ru.harmony.legithud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import ru.harmony.legithud.legit.LegitTargetInfo;

import java.util.ArrayDeque;
import java.util.Deque;

public class LegitHudMod implements ClientModInitializer {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static boolean showSprint = true;

    @Override
    public void onInitializeClient() {
        // Используем анонимный класс, чтобы не зависеть от версии параметра tickCounter в лямбде
        HudRenderCallback.EVENT.register((context, tickCounter) -> renderHud(context));
    }

    private static void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null || client.options.hudHidden) return;

        long now = System.currentTimeMillis();
        pruneOldClicks(now);

        int cps = LEFT_CLICKS.size();
        String sprintStatus = (showSprint && player.isSprinting()) ? "Sprint: ON" : "Sprint: OFF";
        String yawText = String.format("Yaw: %.1f", normalizeYaw(player.getYaw()));
        String targetName = LegitTargetInfo.getCrosshairTargetName(client);

        TextRenderer tr = client.textRenderer;
        int x = 8;
        int y = 8;

        context.fill(x - 4, y - 4, x + 148, y + 48, 0x80000000);
        context.drawTextWithShadow(tr, "CPS: " + cps, x, y, 0x00FFAA);
        context.drawTextWithShadow(tr, sprintStatus, x, y + 11, 0xFFFFFF);
        context.drawTextWithShadow(tr, yawText, x, y + 22, 0xA0C4FF);
        context.drawTextWithShadow(tr, "Target: " + targetName, x, y + 33, 0xFFD166);
    }

    public static void recordLeftClick() {
        LEFT_CLICKS.addLast(System.currentTimeMillis());
    }

    private static void pruneOldClicks(long now) {
        while (!LEFT_CLICKS.isEmpty() && now - LEFT_CLICKS.peekFirst() > 1000L) {
            LEFT_CLICKS.pollFirst();
        }
    }

    private static float normalizeYaw(float yaw) {
        float normalized = yaw % 360.0f;
        return normalized < 0 ? normalized + 360.0f : normalized;
    }
}
