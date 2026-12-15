package com.maslo.by2;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class MasloClient implements ClientModInitializer {
    public static KeyBinding openMenuKey;
    public static KeyBinding aimAssistKey;
    public static KeyBinding triggerBotKey;
    public static KeyBinding crosshairKey;
    public static boolean customCrosshair = true;
    public static int crosshairSize = 9, crosshairGap = 3, crosshairThickness = 2;
    public static int crosshairColor = 0xFF39A0FF;
    public static boolean aimAssistEnabled = false;
    public static boolean triggerBotEnabled = false;
    public static boolean playersOnly = true;
    public static int targetHoldSeconds = 6;
    public static CombatMode combatMode = CombatMode.COMBO;
    public enum CombatMode { CRITICAL, COMBO, MIXED }

    @Override public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.masloby2.open_menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.masloby2"));
        aimAssistKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.masloby2.toggle_aim", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN, "category.masloby2"));
        triggerBotKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.masloby2.toggle_trigger", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN, "category.masloby2"));
        crosshairKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.masloby2.toggle_crosshair", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN, "category.masloby2"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MasloScreen());
            }
            while (aimAssistKey.wasPressed()) aimAssistEnabled = !aimAssistEnabled;
            while (triggerBotKey.wasPressed()) triggerBotEnabled = !triggerBotEnabled;
            while (crosshairKey.wasPressed()) customCrosshair = !customCrosshair;
            CombatController.tick(client);
        });
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            if (!customCrosshair) return;
            var client = net.minecraft.client.MinecraftClient.getInstance();
            if (client.options.hudHidden || client.currentScreen != null) return;
            int cx = client.getWindow().getScaledWidth() / 2;
            int cy = client.getWindow().getScaledHeight() / 2;
            int t = Math.max(1, crosshairThickness), g = Math.max(0, crosshairGap), s = Math.max(2, crosshairSize);
            drawContext.fill(cx - s - g, cy, cx - g, cy + t, crosshairColor);
            drawContext.fill(cx + g + 1, cy, cx + g + s + 1, cy + t, crosshairColor);
            drawContext.fill(cx, cy - s - g, cx + t, cy - g, crosshairColor);
            drawContext.fill(cx, cy + g + 1, cx + t, cy + g + s + 1, crosshairColor);
        });
    }
}
