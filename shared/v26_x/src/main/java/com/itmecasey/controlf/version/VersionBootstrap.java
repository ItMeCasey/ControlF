package com.itmecasey.controlf.version;

import com.itmecasey.controlf.ControlFConstants;
import com.itmecasey.controlf.platform.VersionBridge;
import com.itmecasey.controlf.v26_x.HighlightRenderer26x;
import com.itmecasey.controlf.v26_x.VersionBridge26x;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public final class VersionBootstrap {

    private VersionBootstrap() {}

    public static void init() {
        VersionBridge.Holder.set(new VersionBridge26x());
    }

    public static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> payloadType(String path) {
        return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(ControlFConstants.MOD_ID, path));
    }

    public static void renderHighlights(PoseStack poseStack, Camera camera) {
        HighlightRenderer26x.render(poseStack, camera);
    }

    public static void onDevScreen(Screen screen) {
        if ("true".equalsIgnoreCase(System.getProperty("controlf.smokeExit"))
                && screen instanceof net.minecraft.client.gui.screens.TitleScreen) {
            ControlFConstants.LOGGER.info("Control+F 26.x smoke test passed, stopping client.");
            net.minecraft.client.Minecraft.getInstance().stop();
        }
    }

    public static void onDevTick() {}
}
