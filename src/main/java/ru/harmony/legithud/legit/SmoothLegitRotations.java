package ru.harmony.legithud.legit;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class SmoothLegitRotations {
    private SmoothLegitRotations() {}

    public static float[] computeStep(MinecraftClient client, Entity target, float maxSpeedPerSec, float jitterDeg) {
        if (client.player == null || target == null) {
            return new float[]{0f, 0f};
        }

        Vec3d eyePos = client.player.getEyePos();
        Vec3d aimPos = target.getBoundingBox().getCenter();

        double dx = aimPos.x - eyePos.x;
        double dy = aimPos.y - eyePos.y;
        double dz = aimPos.z - eyePos.z;
        double horizDist = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (MathHelper.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
        float targetPitch = (float) (-(MathHelper.atan2(dy, horizDist) * (180.0 / Math.PI)));

        float yawDiff = MathHelper.wrapDegrees(targetYaw - client.player.getYaw());
        float pitchDiff = MathHelper.wrapDegrees(targetPitch - client.player.getPitch());

        float frameScale = Math.min(1.0f / Math.max(client.getCurrentFps(), 1), 0.05f);
        float maxStep = maxSpeedPerSec * frameScale;

        float noiseYaw = (float) ((Math.random() - 0.5) * 2.0 * jitterDeg);
        float noisePitch = (float) ((Math.random() - 0.5) * 2.0 * jitterDeg * 0.5);

        float stepYaw = GcdHelper.applyGcd(client, MathHelper.clamp(yawDiff, -maxStep, maxStep) + noiseYaw);
        float stepPitch = GcdHelper.applyGcd(client, MathHelper.clamp(pitchDiff, -maxStep, maxStep) + noisePitch);

        return new float[]{stepYaw, stepPitch};
    }
}
