package com.nomoreweakcreeper.mixin;

import com.nomoreweakcreeper.MegaExplosion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Replaces the creeper's vanilla explosion while preserving its normal detonation lifecycle. */
@Mixin(Creeper.class)
public abstract class CreeperMixin {
    @Redirect(method = "explodeCreeper", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;DDDFLnet/minecraft/world/level/Level$ExplosionInteraction;)Lnet/minecraft/world/level/Explosion;"))
    private Explosion nmwc$megaExplosion(Level level, Entity source, double x, double y, double z,
                                         float radius, Level.ExplosionInteraction interaction) {
        if (level instanceof ServerLevel server && source instanceof Creeper creeper) {
            return MegaExplosion.detonate(server, creeper, x, y, z);
        }
        return level.explode(source, x, y, z, radius, interaction);
    }
}
