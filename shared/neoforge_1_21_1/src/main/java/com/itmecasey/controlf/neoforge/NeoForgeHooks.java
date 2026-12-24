package com.itmecasey.controlf.neoforge;

import com.itmecasey.controlf.network.ControlFPayloads;
import com.itmecasey.controlf.version.VersionBootstrap;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

public final class NeoForgeHooks {

    private NeoForgeHooks() {}

    public static boolean isClient() {
        return FMLEnvironment.dist == Dist.CLIENT;
    }

    public static void registerKeyMapping(RegisterKeyMappingsEvent event, KeyMapping mapping) {
        event.register(mapping);
    }

    public static void registerRenderHook() {
        NeoForge.EVENT_BUS.addListener(NeoForgeHooks::onRenderLevel);
    }

    private static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            VersionBootstrap.renderHighlights(event.getPoseStack(), event.getCamera());
        }
    }

    public static void sendToServer(ControlFPayloads.SearchRequestPayload payload) {
        PacketDistributor.sendToServer(payload);
    }
}
