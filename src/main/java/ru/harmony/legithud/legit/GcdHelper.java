package ru.harmony.legithud.legit;

import net.minecraft.client.MinecraftClient;

public final class GcdHelper {
    private GcdHelper() {}

    public static float getGcd(MinecraftClient client) {
        double sensitivity = client.options.getMouseSensitivity().getValue();
        double f = sensitivity * 0.6 + 0.2;
        double gcd = f * f * f * 8.0 * 0.15;
        return (float) gcd;
    }

    public static float applyGcd(MinecraftClient client, float deltaDeg) {
        float gcd = getGcd(client);
        if (gcd <= 0.0f) return deltaDeg;
        return Math.round(deltaDeg / gcd) * gcd;
    }
}
