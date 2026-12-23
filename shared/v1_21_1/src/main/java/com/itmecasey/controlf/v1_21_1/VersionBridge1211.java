package com.itmecasey.controlf.v1_21_1;

import com.itmecasey.controlf.platform.VersionBridge;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class VersionBridge1211 implements VersionBridge {

    @Override
    public String getItemId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    @Override
    public Item getItemById(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        return rl != null ? BuiltInRegistries.ITEM.get(rl) : null;
    }

    @Override
    public List<String> getItemTags(ItemStack stack) {
        return stack.getTags().map(tag -> tag.location().toString()).toList();
    }

    @Override
    public String getDimensionId(Level level) {
        return level.dimension().location().toString();
    }

    @Override
    public void playSpatialDing(ClientLevel level, double x, double y, double z, float volume, float pitch) {
        level.playLocalSound(x, y, z, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, volume, pitch, false);
    }

    @Override
    public Screen createSearchModal(Screen parent) {
        return ClientScreens1211.searchModal(parent);
    }

    @Override
    public void showActionBar(LocalPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }

    @Override
    public Iterable<ItemStack> getNestedContainerItems(ItemContainerContents contents) {
        return contents.nonEmptyItems();
    }

    @Override
    public KeyMapping createSearchKeyMapping() {
        return new KeyMapping("key.controlf.search", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F, "category.controlf");
    }

    @Override
    public boolean isCtrlDown(Minecraft mc) {
        long window = mc.getWindow().getWindow();
        return InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_CONTROL)
                || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_CONTROL);
    }

    @Override
    public Screen getScreen(Minecraft mc) {
        return mc.screen;
    }

    @Override
    public void setScreen(Minecraft mc, Screen screen) {
        mc.setScreen(screen);
    }

    @Override
    public Camera getMainCamera(Minecraft mc) {
        return mc.gameRenderer.getMainCamera();
    }
}
