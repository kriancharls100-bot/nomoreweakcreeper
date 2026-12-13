package com.nomoreweakcreeper;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(NoMoreWeakCreeper.MODID)
public class NoMoreWeakCreeper {
    public static final String MODID = "nomoreweakcreeper";

    public NoMoreWeakCreeper(IEventBus modBus, ModContainer container) {
        ModRegistry.register(modBus);
        modBus.addListener(BlastPayload::register);
        container.registerConfig(ModConfig.Type.SERVER, Config.SERVER_SPEC);
        NeoForge.EVENT_BUS.addListener(CreeperAI::onJoin);
        NeoForge.EVENT_BUS.addListener(CreeperAI::onTick);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
