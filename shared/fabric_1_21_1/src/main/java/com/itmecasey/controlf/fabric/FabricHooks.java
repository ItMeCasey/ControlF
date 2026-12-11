package com.itmecasey.controlf.fabric;

import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.network.ControlFPayloads;
import com.itmecasey.controlf.version.VersionBootstrap;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;

public final class FabricHooks {

    private FabricHooks() {}

    public static void registerPayloads() {
        PayloadTypeRegistry.playC2S().register(ControlFPayloads.SearchRequestPayload.TYPE, ControlFPayloads.SearchRequestPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ControlFPayloads.SearchResultPayload.TYPE, ControlFPayloads.SearchResultPayload.CODEC);
    }

    public static KeyMapping registerKeyMapping(KeyMapping mapping) {
        return KeyBindingHelper.registerKeyBinding(mapping);
    }

    public static void registerScreenKeyHook(Minecraft client, Screen screen) {
        ScreenKeyboardEvents.allowKeyPress(screen).register((s, key, scancode, modifiers) -> {
            if (key == GLFW.GLFW_KEY_F && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
                double mx = client.mouseHandler.xpos() * client.getWindow().getGuiScaledWidth() / Math.max(1, client.getWindow().getScreenWidth());
                double my = client.mouseHandler.ypos() * client.getWindow().getGuiScaledHeight() / Math.max(1, client.getWindow().getScreenHeight());
                ControlFClient.onCtrlFPressed(s, mx, my);
                return false;
            }
            return true;
        });
    }

    public static void registerWorldRender() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context ->
                VersionBootstrap.renderHighlights(context.matrixStack(), context.camera()));
    }
}
