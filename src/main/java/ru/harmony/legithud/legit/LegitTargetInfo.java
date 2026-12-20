package ru.harmony.legithud.legit;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public final class LegitTargetInfo {
    private LegitTargetInfo() {}

    public static String getCrosshairTargetName(MinecraftClient client) {
        HitResult hit = client.crosshairTarget;
        if (!(hit instanceof EntityHitResult entityHit)) {
            return "None";
        }
        Entity entity = entityHit.getEntity();
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
            return "None";
        }
        return living.getName().getString();
    }
}
