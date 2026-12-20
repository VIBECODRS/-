package ru.harmony.legithud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import ru.harmony.legithud.gui.ClickGuiScreen;
import ru.harmony.legithud.legit.LegitTargetInfo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class LegitHudMod implements ClientModInitializer {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();

    public static boolean showHud = true;
    public static boolean showCps = true;
    public static boolean showSprint = true;
    public static boolean showYaw = true;
    public static boolean showTarget = true;
    public static boolean aimAssistEnabled = false;

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.legithud.menu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "category.legithud"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> renderHud(context));
    }

    private static void renderHud(DrawContext context) {
        if (!showHud) return;

        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null || client.options.hudHidden) return;

        long now = System.currentTimeMillis();
        pruneOldClicks(now);

        List<String> lines = new ArrayList<>();
        if (showCps) lines.add("CPS: " + LEFT_CLICKS.size());
        if (showSprint) lines.add(player.isSprinting() ? "Sprint: ON" : "Sprint: OFF");
        if (showYaw) lines.add(String.format("Yaw: %.1f", normalizeYaw(player.getYaw())));
        if (showTarget) lines.add("Target: " + LegitTargetInfo.getCrosshairTargetName(client));
        if (aimAssistEnabled) lines.add("AimAssist: ON");

        if (lines.isEmpty()) return;

        TextRenderer tr = client.textRenderer;
        int x = 8;
        int y = 8;
        int boxH = lines.size() * 11 + 4;

        context.fill(x - 4, y - 4, x + 148, y + boxH, 0x80000000);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int color = line.startsWith("CPS:") ? 0x00FFAA
                : line.startsWith("Yaw:") ? 0xA0C4FF
                : line.startsWith("Target:") ? 0xFFD166
                : line.startsWith("AimAssist:") ? 0xFF6B5B
                : 0xFFFFFF;
            context.drawTextWithShadow(tr, line, x, y + i * 11, color);
        }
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
