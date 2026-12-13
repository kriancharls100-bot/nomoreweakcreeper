package com.nomoreweakcreeper;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.ArrayList;
import java.util.List;

public final class MegaExplosion {
    private static final double BASE_DAMAGE_POWER = 4.5;
    public static Explosion detonate(ServerLevel level, Creeper creeper, double x, double y, double z) {
        boolean charged = creeper.isPowered();
        double boost = charged ? Config.CHARGED_MULTIPLIER.get() : 1.0;
        float radius = (float) (Config.RADIUS.get() * boost);
        int aftermath = Config.AFTERMATH_SECONDS.get() * 20;
        List<Integer> debris = sampleTerrain(level, BlockPos.containing(x, y, z), radius);
        Explosion explosion = level.explode(creeper, null,
                new Calculator(new Vec3(x, y, z), radius, BASE_DAMAGE_POWER * boost),
                x, y, z, radius, false,
                Config.BLOCK_DAMAGE.get() ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE,
                ModRegistry.NONE.get(), ModRegistry.NONE.get(), ModRegistry.SILENT);
        if (Config.FIRE.get() && EventHooks.canEntityGrief(level, creeper))
            scatterFire(level, BlockPos.containing(x, y, z), radius, aftermath);
        PacketDistributor.sendToPlayersNear(level, null, x, y, z, 192.0,
                new BlastPayload(x, y, z, radius, charged, aftermath, debris));
        return explosion;
    }
    private static List<Integer> sampleTerrain(ServerLevel level, BlockPos center, float radius) {
        List<Integer> states = new ArrayList<>();
        RandomSource random = level.random;
        int r = Math.max(2, (int) (radius * 0.6F));
        for (int i = 0; i < 48 && states.size() < 6; i++) {
            BlockPos pos = center.offset(random.nextInt(r * 2 + 1) - r, -random.nextInt(3),
                    random.nextInt(r * 2 + 1) - r);
            BlockState state = level.getBlockState(pos);
            if (state.getRenderShape() == RenderShape.MODEL && !states.contains(Block.getId(state)))
                states.add(Block.getId(state));
        }
        return states;
    }
    private static void scatterFire(ServerLevel level, BlockPos center, float radius, int aftermath) {
        RandomSource random = level.random;
        int wanted = Math.min(40, (int) (radius * 2.5F));
        int placed = 0;
        for (int attempt = 0; attempt < wanted * 4 && placed < wanted; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = Math.sqrt(random.nextDouble()) * radius * 0.85;
            BlockPos.MutableBlockPos pos = center.offset((int) Math.round(Math.cos(angle) * dist), 4,
                    (int) Math.round(Math.sin(angle) * dist)).mutable();
            for (int down = 0; down < 14; down++, pos.move(0, -1, 0)) {
                if (level.isEmptyBlock(pos) && ModRegistry.EMBER_FIRE.get().defaultBlockState().canSurvive(level, pos)) {
                    BlockPos at = pos.immutable();
                    level.setBlock(at, ModRegistry.EMBER_FIRE.get().defaultBlockState(), Block.UPDATE_ALL);
                    level.scheduleTick(at, ModRegistry.EMBER_FIRE.get(),
                            aftermath / 2 + random.nextInt(aftermath / 2 + 1));
                    placed++;
                    break;
                }
            }
        }
    }
    private static final class Calculator extends ExplosionDamageCalculator {
        private final Vec3 center;
        private final float radius;
        private final double power;
        Calculator(Vec3 center, float radius, double power) { this.center = center; this.radius = radius; this.power = power; }
        @Override public float getEntityDamageAmount(Explosion explosion, Entity entity) {
            double distance = Math.sqrt(entity.distanceToSqr(center)) / (radius * 2.0);
            double impact = Math.max(0, 1.0 - distance) * Explosion.getSeenPercent(center, entity);
            double amount = (impact * impact + impact) / 2.0 * 7.0 * power * 2.0 + 1.0;
            return (float) (amount * Config.DAMAGE.get());
        }
        @Override public float getKnockbackMultiplier(Entity entity) { return Config.KNOCKBACK.get().floatValue(); }
    }
    private MegaExplosion() {}
}
