package com.nomoreweakcreeper;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistry {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, NoMoreWeakCreeper.MODID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, NoMoreWeakCreeper.MODID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, NoMoreWeakCreeper.MODID);
    public static final DeferredHolder<Block, EmberFireBlock> EMBER_FIRE = BLOCKS.register("ember_fire",
            () -> new EmberFireBlock(BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).replaceable()
                    .noCollission().instabreak().lightLevel(s -> 15).sound(SoundType.WOOL)
                    .noLootTable().pushReaction(PushReaction.DESTROY)));
    public static final DeferredHolder<SoundEvent, SoundEvent> SILENT = sound("silent");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLAST = sound("blast");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLAST_FAR = sound("blast_far");
    public static final DeferredHolder<SoundEvent, SoundEvent> RUMBLE = sound("rumble");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEBRIS = sound("debris");
    public static final DeferredHolder<SoundEvent, SoundEvent> AFTERSHOCK = sound("aftershock");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> NONE = particle("none");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FLASH = particle("flash");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FIREBALL = particle("fireball");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SMOKE = particle("smoke");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> DUST = particle("dust");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> EMBER = particle("ember");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SHOCKWAVE = particle("shockwave");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SCORCH = particle("scorch");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SHIMMER = particle("shimmer");
    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(NoMoreWeakCreeper.id(name)));
    }
    private static DeferredHolder<ParticleType<?>, SimpleParticleType> particle(String name) {
        return PARTICLES.register(name, () -> new SimpleParticleType(true));
    }
    static void register(IEventBus bus) { BLOCKS.register(bus); SOUNDS.register(bus); PARTICLES.register(bus); }
    private ModRegistry() {}
}
