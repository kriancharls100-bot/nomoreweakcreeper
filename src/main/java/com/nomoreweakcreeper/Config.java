package com.nomoreweakcreeper;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    public static final ModConfigSpec SERVER_SPEC;
    public static final ModConfigSpec.DoubleValue RADIUS, CHARGED_MULTIPLIER, DAMAGE, KNOCKBACK;
    public static final ModConfigSpec.BooleanValue BLOCK_DAMAGE, FIRE;
    public static final ModConfigSpec.IntValue AFTERMATH_SECONDS;
    public static final ModConfigSpec.DoubleValue FOLLOW_RANGE, SENSE_RANGE, CHASE_SPEED;
    public static final ModConfigSpec.IntValue MEMORY_SECONDS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("explosion");
        RADIUS = b.comment("Explosion power of a normal creeper (vanilla is 3)").defineInRange("radius", 8.0, 3.0, 20.0);
        CHARGED_MULTIPLIER = b.comment("Radius and damage multiplier for charged creepers").defineInRange("chargedMultiplier", 1.6, 1.0, 2.0);
        DAMAGE = b.comment("Entity damage multiplier").defineInRange("damageMultiplier", 1.0, 0.0, 5.0);
        KNOCKBACK = b.comment("Knockback multiplier").defineInRange("knockbackMultiplier", 1.6, 0.0, 4.0);
        BLOCK_DAMAGE = b.comment("Destroy blocks (the mobGriefing gamerule must also be true)").define("blockDestruction", true);
        FIRE = b.comment("Leave temporary, non-spreading fire (needs mobGriefing)").define("fire", true);
        AFTERMATH_SECONDS = b.comment("How long smoke, embers and fire linger").defineInRange("aftermathSeconds", 10, 1, 60);
        b.pop();
        b.push("behavior");
        FOLLOW_RANGE = b.comment("Chase/detection range in blocks (vanilla is 16)").defineInRange("followRange", 40.0, 16.0, 96.0);
        SENSE_RANGE = b.comment("Players this close are noticed even through walls. 0 disables").defineInRange("senseThroughWallsRange", 12.0, 0.0, 32.0);
        CHASE_SPEED = b.comment("Extra speed while chasing (0.2 = +20%)").defineInRange("chaseSpeedBonus", 0.2, 0.0, 0.6);
        MEMORY_SECONDS = b.comment("How long a creeper remembers an unseen target").defineInRange("memorySeconds", 15, 3, 60);
        b.pop();
        SERVER_SPEC = b.build();
    }
    private Config() {}
}
