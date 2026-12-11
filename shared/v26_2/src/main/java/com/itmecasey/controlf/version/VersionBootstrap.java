package com.itmecasey.controlf.version;

import com.itmecasey.controlf.ControlFConstants;
import com.itmecasey.controlf.platform.VersionBridge;
import com.itmecasey.controlf.v26_2.DevDemoWorld262;
import com.itmecasey.controlf.v26_2.HighlightRenderer262;
import com.itmecasey.controlf.v26_2.VersionBridge262;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public final class VersionBootstrap {

    private VersionBootstrap() {}

    public static void init() {
        VersionBridge.Holder.set(new VersionBridge262());
    }

    public static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> payloadType(String path) {
        return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(ControlFConstants.MOD_ID, path));
    }

    public static void renderHighlights(PoseStack poseStack, Camera camera) {
        HighlightRenderer262.render(poseStack, camera);
    }

    public static void onDevScreen(Screen screen) {
        DevDemoWorld262.onScreen(screen);
        if ("true".equalsIgnoreCase(System.getProperty("controlf.smokeExit")) && screen != null) {
            ControlFConstants.LOGGER.info("Control+F 26.2+ smoke test passed, stopping client.");
            net.minecraft.client.Minecraft.getInstance().stop();
        }
    }

    public static void onDevTick() {
        DevDemoWorld262.onTick();
    }
}
