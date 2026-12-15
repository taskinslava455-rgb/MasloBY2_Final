package com.maslo.by2;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Client-side PvP helpers. Trigger Bot runs while enabled; target must be under the crosshair. */
public final class CombatController {
    private static PlayerEntity lockedTarget;
    private static long lockUntilMs;
    private static long lastAttackMs;
    private static boolean mixedCriticalNext;
    private CombatController() {}

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null || client.currentScreen != null) {
            clearIfWorldGone(client);
            return;
        }
        boolean attackHeld = client.options.attackKey.isPressed();
        PlayerEntity crosshairPlayer = getCrosshairPlayer(client);

        // Capture a valid player under the crosshair while either combat module is enabled.
        if ((MasloClient.aimAssistEnabled || MasloClient.triggerBotEnabled)
                && crosshairPlayer != null && isValid(client, crosshairPlayer)) {
            lockedTarget = crosshairPlayer;
            lockUntilMs = System.currentTimeMillis() + MasloClient.targetHoldSeconds * 1000L;
        }
        if (lockedTarget != null && (!isValid(client, lockedTarget) || System.currentTimeMillis() > lockUntilMs)) {
            lockedTarget = null;
        }

        if (MasloClient.aimAssistEnabled && lockedTarget != null) {
            steerTo(client, lockedTarget, 0.22f);
        }

        // Trigger Bot attacks automatically while enabled; no LMB hold is required.
        if (MasloClient.triggerBotEnabled && crosshairPlayer != null
                && isValid(client, crosshairPlayer) && client.player.getAttackCooldownProgress(0.5f) >= 0.92f
                && modeAllowsAttack(client)) {
            long now = System.currentTimeMillis();
            if (now - lastAttackMs >= 90L) {
                client.interactionManager.attackEntity(client.player, crosshairPlayer);
                client.player.swingHand(Hand.MAIN_HAND);
                lastAttackMs = now;
                lockedTarget = crosshairPlayer;
                lockUntilMs = now + MasloClient.targetHoldSeconds * 1000L;
            }
        }
    }

    private static boolean modeAllowsAttack(MinecraftClient client) {
        boolean criticalWindow = !client.player.isOnGround()
                && client.player.getVelocity().y < -0.02
                && client.player.fallDistance > 0.0f;
        return switch (MasloClient.combatMode) {
            case CRITICAL -> criticalWindow;
            case COMBO -> true;
            case MIXED -> {
                // Mixed alternates between a critical-window hit and a regular cooldown hit.
                boolean allowed = mixedCriticalNext ? criticalWindow : true;
                if (allowed) mixedCriticalNext = !mixedCriticalNext;
                yield allowed;
            }
        };
    }

    private static PlayerEntity getCrosshairPlayer(MinecraftClient client) {
        if (client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof PlayerEntity player
                && player != client.player) return player;
        return null;
    }

    private static boolean isValid(MinecraftClient client, Entity entity) {
        if (entity == null || entity.isRemoved() || !entity.isAlive() || entity == client.player) return false;
        if (MasloClient.playersOnly && !(entity instanceof PlayerEntity)) return false;
        return client.player.distanceTo(entity) <= 6.0f;
    }

    private static void steerTo(MinecraftClient client, Entity target, float smoothing) {
        Vec3d eyes = client.player.getEyePos();
        Vec3d aim = target.getEyePos().add(0.0, -0.12, 0.0);
        double dx = aim.x - eyes.x, dy = aim.y - eyes.y, dz = aim.z - eyes.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float desiredYaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float desiredPitch = (float)-Math.toDegrees(Math.atan2(dy, horizontal));
        float yawDelta = MathHelper.wrapDegrees(desiredYaw - client.player.getYaw());
        float pitchDelta = MathHelper.wrapDegrees(desiredPitch - client.player.getPitch());
        client.player.setYaw(client.player.getYaw() + yawDelta * smoothing);
        client.player.setPitch(MathHelper.clamp(client.player.getPitch() + pitchDelta * smoothing, -90.0f, 90.0f));
    }

    private static void clearIfWorldGone(MinecraftClient client) {
        if (client.player == null || client.world == null) lockedTarget = null;
    }
}
