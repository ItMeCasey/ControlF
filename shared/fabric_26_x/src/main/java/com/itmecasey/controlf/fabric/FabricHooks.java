package com.itmecasey.controlf.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import com.itmecasey.controlf.ControlFConstants;
import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.network.ControlFPayloads;
import com.itmecasey.controlf.platform.VersionBridge;
import com.itmecasey.controlf.version.VersionBootstrap;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class FabricHooks {

    private FabricHooks() {}

    public static void registerPayloads() {
        PayloadTypeRegistry.serverboundPlay().register(ControlFPayloads.SearchRequestPayload.TYPE, ControlFPayloads.SearchRequestPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ControlFPayloads.SearchResultPayload.TYPE, ControlFPayloads.SearchResultPayload.CODEC);
    }

    public static KeyMapping registerKeyMapping(KeyMapping mapping) {
        KeyMapping.Category.register(mapping.getCategory().id());
        return KeyMappingHelper.registerKeyMapping(mapping);
    }

    public static void registerScreenKeyHook(Minecraft client, Screen screen) {
        ScreenKeyboardEvents.allowKeyPress(screen).register((s, keyEvent) -> {
            if (keyEvent.key() == InputConstants.getKey("key.keyboard.f").getValue() && keyEvent.hasControlDown()) {
                double mx = client.mouseHandler.xpos() * client.getWindow().getGuiScaledWidth() / Math.max(1, client.getWindow().getScreenWidth());
                double my = client.mouseHandler.ypos() * client.getWindow().getGuiScaledHeight() / Math.max(1, client.getWindow().getScreenHeight());
                ControlFClient.onCtrlFPressed(s, mx, my);
                return false;
            }
            return true;
        });
    }

    public static void registerWorldRender() {
        LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(context ->
                VersionBootstrap.renderHighlights(context.poseStack(),
                        VersionBridge.Holder.get().getMainCamera(Minecraft.getInstance())));
    }
}
