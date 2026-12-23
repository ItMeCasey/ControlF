package com.itmecasey.controlf.v26_x;

import com.itmecasey.controlf.ControlFConstants;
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
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public final class VersionBridge26x implements VersionBridge {

    @Override
    public String getItemId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    @Override
    public Item getItemById(String id) {
        Identifier rl = Identifier.tryParse(id);
        return rl != null ? BuiltInRegistries.ITEM.getValue(rl) : null;
    }

    @Override
    public List<String> getItemTags(ItemStack stack) {
        return stack.tags().map(tag -> tag.location().toString()).toList();
    }

    @Override
    public String getDimensionId(Level level) {
        return level.dimension().identifier().toString();
    }

    @Override
    public void playSpatialDing(ClientLevel level, double x, double y, double z, float volume, float pitch) {
        level.playLocalSound(x, y, z, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, volume, pitch, false);
    }

    @Override
    public Screen createSearchModal(Screen parent) {
        return ClientScreens26x.searchModal(parent);
    }

    @Override
    public void showActionBar(LocalPlayer player, Component message) {
        Minecraft.getInstance().gui.setOverlayMessage(message, false);
    }

    @Override
    public Iterable<ItemStack> getNestedContainerItems(ItemContainerContents contents) {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStackTemplate tpl : contents.nonEmptyItems()) {
            out.add(tpl.create());
        }
        return out;
    }

    @Override
    public KeyMapping createSearchKeyMapping() {
        return new KeyMapping(
                "key.controlf.search",
                InputConstants.Type.KEYSYM,
                ControlFConstants.KEY_F,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ControlFConstants.MOD_ID, "main"))
        );
    }

    @Override
    public boolean isCtrlDown(Minecraft mc) {
        return InputConstants.isKeyDown(mc.getWindow(), ControlFConstants.KEY_LCONTROL)
                || InputConstants.isKeyDown(mc.getWindow(), ControlFConstants.KEY_RCONTROL);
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
