package com.itmecasey.controlf.version;

import com.itmecasey.controlf.ControlFConstants;
import com.itmecasey.controlf.platform.VersionBridge;
import com.itmecasey.controlf.v1_21_1.DevOutlineTour;
import com.itmecasey.controlf.v1_21_1.HighlightRenderer1211;
import com.itmecasey.controlf.v1_21_1.VersionBridge1211;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public final class VersionBootstrap {

    private VersionBootstrap() {}

    public static void init() {
        VersionBridge.Holder.set(new VersionBridge1211());
    }

    public static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> payloadType(String path) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(ControlFConstants.MOD_ID, path));
    }

    public static void renderHighlights(PoseStack poseStack, Camera camera) {
        HighlightRenderer1211.render(poseStack, camera);
    }

    public static void onDevScreen(Screen screen) {
        DevOutlineTour.onScreen(screen);
    }

    public static void onDevTick() {
        DevOutlineTour.onTick();
    }
}
