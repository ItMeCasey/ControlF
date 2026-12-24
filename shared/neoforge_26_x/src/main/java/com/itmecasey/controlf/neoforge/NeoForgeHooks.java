package com.itmecasey.controlf.neoforge;

import com.itmecasey.controlf.network.ControlFPayloads;
import com.itmecasey.controlf.platform.VersionBridge;
import com.itmecasey.controlf.version.VersionBootstrap;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;

public final class NeoForgeHooks {

    private NeoForgeHooks() {}

    public static boolean isClient() {
        return FMLEnvironment.getDist() == Dist.CLIENT;
    }

    public static void registerKeyMapping(RegisterKeyMappingsEvent event, KeyMapping mapping) {
        event.registerCategory(mapping.getCategory());
        event.register(mapping);
    }

    public static void registerRenderHook() {
        NeoForge.EVENT_BUS.addListener(NeoForgeHooks::onRenderLevel);
    }

    private static void onRenderLevel(RenderLevelStageEvent.AfterTranslucentBlocks event) {
        VersionBootstrap.renderHighlights(event.getPoseStack(),
                VersionBridge.Holder.get().getMainCamera(Minecraft.getInstance()));
    }

    public static void sendToServer(ControlFPayloads.SearchRequestPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }
}
