package com.nomoreweakcreeper.client;

import com.nomoreweakcreeper.ModRegistry;
import com.nomoreweakcreeper.NoMoreWeakCreeper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = NoMoreWeakCreeper.MODID, dist = Dist.CLIENT)
public class NoMoreWeakCreeperClient {
    public NoMoreWeakCreeperClient(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(NoMoreWeakCreeperClient::particles);
        modBus.addListener((RegisterGuiLayersEvent e) ->
                e.registerAboveAll(NoMoreWeakCreeper.id("flash"), BlastEffects::renderFlash));
        NeoForge.EVENT_BUS.addListener(BlastEffects::tick);
        NeoForge.EVENT_BUS.addListener(BlastEffects::shake);
        NeoForge.EVENT_BUS.addListener(BlastEffects::logout);
    }
    private static void particles(RegisterParticleProvidersEvent e) {
        e.registerSpecial(ModRegistry.NONE.get(), (type, level, x, y, z, vx, vy, vz) -> null);
        for (BlastParticle.Kind kind : BlastParticle.Kind.values()) {
            e.registerSpriteSet(kind.type.get(), sprites -> (type, level, x, y, z, vx, vy, vz) ->
                    new BlastParticle(level, x, y, z, vx, vy, vz, kind, sprites));
        }
    }
}
