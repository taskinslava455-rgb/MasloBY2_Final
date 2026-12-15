package com.maslo.by2;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import net.minecraft.text.Text;

public final class MasloScreen extends Screen {
    private enum Page { HOME, COMBAT, VISUALS, BINDS }
    private Page page = Page.HOME;
    private String waitingForBind = null;

    public MasloScreen() { super(Text.literal("Maslo BY 2.1")); }

    @Override protected void init() {
        clearChildren();
        int left = width / 2 - 205, top = height / 2 - 125;
        addDrawableChild(btn("HOME", left + 10, top + 44, 80, () -> page(Page.HOME)));
        addDrawableChild(btn("COMBAT", left + 10, top + 74, 80, () -> page(Page.COMBAT)));
        addDrawableChild(btn("VISUALS", left + 10, top + 104, 80, () -> page(Page.VISUALS)));
        addDrawableChild(btn("BINDS", left + 10, top + 134, 80, () -> page(Page.BINDS)));
        addDrawableChild(btn("CLOSE", left + 10, top + 194, 80, this::close));
        int x = left + 112, y = top + 55, w = 280;
        switch (page) {
            case HOME -> {
                addDrawableChild(btn("Maslo BY 2.1  |  Fabric 1.21.11", x, y, w, () -> page(Page.COMBAT)));
                addDrawableChild(btn("Combat settings", x, y + 34, w, () -> page(Page.COMBAT)));
                addDrawableChild(btn("Crosshair settings", x, y + 68, w, () -> page(Page.VISUALS)));
                addDrawableChild(btn("Rebind menu key", x, y + 102, w, () -> page(Page.BINDS)));
            }
            case COMBAT -> {
                addDrawableChild(btn("Aim Assist UI: " + on(MasloClient.aimAssistEnabled), x, y, w,
                        () -> { MasloClient.aimAssistEnabled = !MasloClient.aimAssistEnabled; init(); }));
                addDrawableChild(btn("Trigger Bot UI: " + on(MasloClient.triggerBotEnabled), x, y + 29, w,
                        () -> { MasloClient.triggerBotEnabled = !MasloClient.triggerBotEnabled; init(); }));
                addDrawableChild(btn("Target filter: Players only " + on(MasloClient.playersOnly), x, y + 58, w,
                        () -> { MasloClient.playersOnly = !MasloClient.playersOnly; init(); }));
                addDrawableChild(btn("Mode: " + modeName(), x, y + 87, w, () -> {
                    MasloClient.combatMode = MasloClient.CombatMode.values()[
                            (MasloClient.combatMode.ordinal() + 1) % MasloClient.CombatMode.values().length]; init(); }));
                addDrawableChild(btn("Target lock: " + MasloClient.targetHoldSeconds + " sec", x, y + 116, w,
                        () -> { MasloClient.targetHoldSeconds = MasloClient.targetHoldSeconds == 6 ? 4 : 6; init(); }));
            }
            case VISUALS -> {
                addDrawableChild(btn("Custom Crosshair: " + on(MasloClient.customCrosshair), x, y, w,
                        () -> { MasloClient.customCrosshair = !MasloClient.customCrosshair; init(); }));
                addDrawableChild(btn("Crosshair size: " + MasloClient.crosshairSize, x, y + 34, w,
                        () -> { MasloClient.crosshairSize = MasloClient.crosshairSize >= 15 ? 5 : MasloClient.crosshairSize + 2; init(); }));
                addDrawableChild(btn("Crosshair gap: " + MasloClient.crosshairGap, x, y + 68, w,
                        () -> { MasloClient.crosshairGap = MasloClient.crosshairGap >= 8 ? 0 : MasloClient.crosshairGap + 2; init(); }));
                addDrawableChild(btn("Crosshair thickness: " + MasloClient.crosshairThickness, x, y + 102, w,
                        () -> { MasloClient.crosshairThickness = MasloClient.crosshairThickness >= 4 ? 1 : MasloClient.crosshairThickness + 1; init(); }));
                addDrawableChild(btn("Crosshair color: Blue / White", x, y + 136, w,
                        () -> { MasloClient.crosshairColor = MasloClient.crosshairColor == 0xFF39A0FF ? 0xFFFFFFFF : 0xFF39A0FF; init(); }));
            }
            case BINDS -> {
                addDrawableChild(bindBtn("Menu", MasloClient.openMenuKey, x, y));
                addDrawableChild(bindBtn("Aim Assist", MasloClient.aimAssistKey, x, y + 32));
                addDrawableChild(bindBtn("Trigger Bot", MasloClient.triggerBotKey, x, y + 64));
                addDrawableChild(bindBtn("Custom Crosshair", MasloClient.crosshairKey, x, y + 96));
            }
        }
    }

    private ButtonWidget bindBtn(String label, net.minecraft.client.option.KeyBinding key, int x, int y) {
        String shown = label + ": " + (label.equals(waitingForBind) ? "Press a key..." : key.getBoundKeyLocalizedText().getString());
        return btn(shown, x, y, 280, () -> { waitingForBind = label; init(); });
    }

    private void page(Page p) { page = p; init(); }
    private static String on(boolean v) { return v ? "ON" : "OFF"; }
    private static String modeName() {
        return switch (MasloClient.combatMode) {
            case CRITICAL -> "Critical"; case COMBO -> "Combo"; case MIXED -> "Mixed";
        };
    }
    private ButtonWidget btn(String label, int x, int y, int w, Runnable action) {
        return ButtonWidget.builder(Text.literal(label), b -> action.run()).dimensions(x, y, w, 20).build();
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        int l = width / 2 - 205, t = height / 2 - 125;
        ctx.fill(l, t, l + 410, t + 250, 0xF0101522);
        ctx.fill(l, t, l + 410, t + 31, 0xFF202D43);
        ctx.fill(l, t + 31, l + 99, t + 250, 0xFF151D2C);
        ctx.fill(l + 106, t + 39, l + 400, t + 239, 0xCC1B2638);
        ctx.drawTextWithShadow(textRenderer, "✦ MASLO BY 2.1", l + 12, t + 11, 0xFF58A7FF);
        String heading = switch (page) { case HOME -> "Dashboard"; case COMBAT -> "Combat"; case VISUALS -> "Visuals"; case BINDS -> "Keybinds"; };
        ctx.drawTextWithShadow(textRenderer, heading, l + 115, t + 47, 0xFFFFFFFF);
        if (page == Page.COMBAT)
            ctx.drawTextWithShadow(textRenderer, "Aim Assist lock: 6s. Trigger Bot auto-attacks while enabled; target must be under crosshair.", l + 115, t + 207, 0xFFFFC56E);
        if (page == Page.BINDS)
            ctx.drawTextWithShadow(textRenderer, waitingForBind == null ? "Select a row, then press the new key." : "Press any key to bind " + waitingForBind, l + 115, t + 207, 0xFFFFC56E);
        super.render(ctx, mouseX, mouseY, delta);
    }
    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForBind != null) {
            net.minecraft.client.option.KeyBinding target = switch (waitingForBind) {
                case "Menu" -> MasloClient.openMenuKey;
                case "Aim Assist" -> MasloClient.aimAssistKey;
                case "Trigger Bot" -> MasloClient.triggerBotKey;
                default -> MasloClient.crosshairKey;
            };
            target.setBoundKey(InputUtil.fromKeyCode(keyCode, scanCode));
            client.options.write();
            waitingForBind = null;
            init();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    @Override public boolean shouldPause() { return false; }
}
