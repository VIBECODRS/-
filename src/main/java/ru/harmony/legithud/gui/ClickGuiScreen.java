package ru.harmony.legithud.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import ru.harmony.legithud.LegitHudMod;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ClickGuiScreen extends Screen {
    private static final String[] TABS = {
        "Бой", "Движение", "Визуалы", "Игрок", "Разное", "Пресеты", "Аккаунты"
    };

    private static String selectedTab = "Бой";
    private static String searchQuery = "";
    private static boolean searchFocused = false;

    private final Map<String, List<ModuleEntry>> modulesByTab = new LinkedHashMap<>();
    private double scrollY = 0;

    private int panelX, panelY, panelW, panelH;
    private final int sidebarW = 148;

    public ClickGuiScreen() {
        super(Text.literal("Harmony ClickGUI"));
        initModules();
    }

    private void initModules() {
        modulesByTab.put("Бой", List.of(
            new ModuleEntry("HUD Overlay", "Драка", () -> LegitHudMod.showHud, v -> LegitHudMod.showHud = v),
            new ModuleEntry("Sprint Info", "Драка", () -> LegitHudMod.showSprint, v -> LegitHudMod.showSprint = v),
            new ModuleEntry("Target Info", "Драка", () -> LegitHudMod.showTarget, v -> LegitHudMod.showTarget = v),
            new ModuleEntry("Aim Assist (GCD)", "Инструменты", () -> LegitHudMod.aimAssistEnabled, v -> LegitHudMod.aimAssistEnabled = v)
        ));
        modulesByTab.put("Визуалы", List.of(
            new ModuleEntry("CPS Counter", "HUD", () -> LegitHudMod.showCps, v -> LegitHudMod.showCps = v),
            new ModuleEntry("Yaw Compass", "HUD", () -> LegitHudMod.showYaw, v -> LegitHudMod.showYaw = v),
            new ModuleEntry("GUI Button", "HUD", () -> LegitHudMod.showGuiButton, v -> LegitHudMod.showGuiButton = v)
        ));
        modulesByTab.put("Движение", List.of());
        modulesByTab.put("Игрок", List.of());
        modulesByTab.put("Разное", List.of());
        modulesByTab.put("Пресеты", List.of());
        modulesByTab.put("Аккаунты", List.of());
    }

    @Override
    protected void init() {
        panelW = Math.min(this.width - 40, 680);
        panelH = Math.min(this.height - 40, 400);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x88000000);
        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xFF141313);
        context.fill(panelX, panelY, panelX + sidebarW, panelY + panelH, 0xFF1B1919);

        context.drawTextWithShadow(this.textRenderer, "H", panelX + 18, panelY + 14, 0xFFFF6B5B);
        context.drawTextWithShadow(this.textRenderer, "ФУНКЦИИ", panelX + 14, panelY + 46, 0x7A7373);

        int tabY = panelY + 64;
        for (String tab : TABS) {
            boolean active = tab.equals(selectedTab);
            if (active) {
                context.fill(panelX + 8, tabY - 3, panelX + sidebarW - 8, tabY + 15, 0xFF2A2424);
            }
            int color = active ? 0xFFFFFF : 0xA8A0A0;
            context.drawTextWithShadow(this.textRenderer, tab, panelX + 18, tabY + 2, color);
            tabY += 24;
        }

        int contentX = panelX + sidebarW + 14;
        int contentW = panelW - sidebarW - 28;
        int searchY = panelY + 12;
        int searchBorder = searchFocused ? 0xFFFF6B5B : 0xFF2B2828;
        context.fill(contentX, searchY, contentX + contentW, searchY + 24, 0xFF1D1B1B);
        context.drawBorder(contentX, searchY, contentW, 24, searchBorder);
        String searchText = searchQuery.isEmpty() ? "Поиск..." : searchQuery;
        context.drawTextWithShadow(this.textRenderer, searchText, contentX + 10, searchY + 8,
            searchQuery.isEmpty() ? 0x7A7373 : 0xFFFFFF);

        int listTop = searchY + 36;
        int listBottom = panelY + panelH - 12;
        context.enableScissor(contentX, listTop, contentX + contentW, listBottom);

        List<ModuleEntry> filtered = getFilteredModules();
        int colGap = 12;
        int colW = (contentW - colGap) / 2;
        int[] colY = {listTop - (int) scrollY, listTop - (int) scrollY};

        Map<String, List<ModuleEntry>> grouped = new LinkedHashMap<>();
        for (ModuleEntry m : filtered) {
            grouped.computeIfAbsent(m.group, k -> new ArrayList<>()).add(m);
        }

        int idx = 0;
        for (Map.Entry<String, List<ModuleEntry>> entry : grouped.entrySet()) {
            int col = idx % 2;
            int x = contentX + col * (colW + colGap);
            int y = colY[col];

            int cardH = 24 + entry.getValue().size() * 28;
            context.fill(x, y, x + colW, y + cardH, 0xFF191717);
            context.drawBorder(x, y, colW, cardH, 0xFF262323);
            context.drawTextWithShadow(this.textRenderer, entry.getKey(), x + 10, y + 7, 0xE6DFDF);

            int rowY = y + 24;
            for (ModuleEntry mod : entry.getValue()) {
                boolean on = mod.getter.get();
                context.drawTextWithShadow(this.textRenderer, mod.name, x + 10, rowY + 6,
                    on ? 0xFFFFFF : 0x9C9494);

                int swW = 26;
                int swH = 12;
                int swX = x + colW - swW - 10;
                int swY = rowY + 5;
                context.fill(swX, swY, swX + swW, swY + swH, on ? 0xFF5C2B2B : 0xFF2B2828);
                int knobX = on ? (swX + swW - swH + 1) : (swX + 1);
                context.fill(knobX, swY + 1, knobX + swH - 2, swY + swH - 1, on ? 0xFFFF6B5B : 0xFF8A8282);

                rowY += 28;
            }

            colY[col] += cardH + 12;
            idx++;
        }

        context.disableScissor();
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        int tabY = panelY + 64;
        for (String tab : TABS) {
            if (mouseX >= panelX + 8 && mouseX <= panelX + sidebarW - 8 && mouseY >= tabY - 3 && mouseY <= tabY + 15) {
                selectedTab = tab;
                scrollY = 0;
                return true;
            }
            tabY += 24;
        }

        int contentX = panelX + sidebarW + 14;
        int contentW = panelW - sidebarW - 28;
        int searchY = panelY + 12;
        searchFocused = mouseX >= contentX && mouseX <= contentX + contentW && mouseY >= searchY && mouseY <= searchY + 24;

        int listTop = searchY + 36;
        int listBottom = panelY + panelH - 12;
        if (mouseY >= listTop && mouseY <= listBottom) {
            List<ModuleEntry> filtered = getFilteredModules();
            int colGap = 12;
            int colW = (contentW - colGap) / 2;
            int[] colY = {listTop - (int) scrollY, listTop - (int) scrollY};

            Map<String, List<ModuleEntry>> grouped = new LinkedHashMap<>();
            for (ModuleEntry m : filtered) {
                grouped.computeIfAbsent(m.group, k -> new ArrayList<>()).add(m);
            }

            int idx = 0;
            for (Map.Entry<String, List<ModuleEntry>> entry : grouped.entrySet()) {
                int col = idx % 2;
                int x = contentX + col * (colW + colGap);
                int y = colY[col];
                int cardH = 24 + entry.getValue().size() * 28;

                int rowY = y + 24;
                for (ModuleEntry mod : entry.getValue()) {
                    if (mouseX >= x && mouseX <= x + colW && mouseY >= rowY && mouseY <= rowY + 24) {
                        mod.setter.accept(!mod.getter.get());
                        return true;
                    }
                    rowY += 28;
                }
                colY[col] += cardH + 12;
                idx++;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollY = MathHelper.clamp(scrollY - verticalAmount * 20, 0, 400);
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && chr >= 32 && chr != 127) {
            searchQuery += chr;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchFocused && keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
            searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private List<ModuleEntry> getFilteredModules() {
        List<ModuleEntry> base = modulesByTab.getOrDefault(selectedTab, List.of());
        String q = searchQuery.trim().toLowerCase();
        if (q.isEmpty()) return base;
        List<ModuleEntry> out = new ArrayList<>();
        for (ModuleEntry m : base) {
            if (m.name.toLowerCase().contains(q) || m.group.toLowerCase().contains(q)) {
                out.add(m);
            }
        }
        return out;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private interface BoolGetter { boolean get(); }
    private interface BoolSetter { void accept(boolean v); }

    private record ModuleEntry(String name, String group, BoolGetter getter, BoolSetter setter) {}
}
