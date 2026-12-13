package com.nomoreweakcreeper.client;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue SMOKE, DEBRIS, FIREBALL, SHOCKWAVE, VOLUME, FLASH, SHAKE;
    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        SMOKE = b.comment("Smoke and dust density").defineInRange("smokeDensity", 1.0, 0.0, 2.0);
        DEBRIS = b.comment("Debris and ember density").defineInRange("debrisDensity", 1.0, 0.0, 2.0);
        FIREBALL = b.comment("Fireball density").defineInRange("fireballDensity", 1.0, 0.0, 2.0);
        SHOCKWAVE = b.comment("Shockwave ring intensity").defineInRange("shockwaveIntensity", 1.0, 0.0, 2.0);
        VOLUME = b.comment("Explosion sound volume").defineInRange("explosionVolume", 1.0, 0.0, 1.0);
        FLASH = b.comment("Screen flash strength (set 0 if flashing lights bother you)").defineInRange("screenFlash", 0.6, 0.0, 1.0);
        SHAKE = b.comment("Camera shake strength (0 disables)").defineInRange("cameraShake", 1.0, 0.0, 2.0);
        SPEC = b.build();
    }
    private ClientConfig() {}
}
