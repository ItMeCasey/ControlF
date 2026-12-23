package com.itmecasey.controlf.v26_2;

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

public final class VersionBridge262 implements VersionBridge {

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
        return ClientScreens262.searchModal(parent);
    }

    @Override
    public void showActionBar(LocalPlayer player, Component message) {
        Minecraft.getInstance().gui.hud.setOverlayMessage(message, false);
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
                InputConstants.getKey("key.keyboard.f").getValue(),
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ControlFConstants.MOD_ID, "main"))
        );
    }

    @Override
    public boolean isCtrlDown(Minecraft mc) {
        int lctrl = InputConstants.getKey("key.keyboard.left.control").getValue();
        int rctrl = InputConstants.getKey("key.keyboard.right.control").getValue();
        try {
            // 26.3+: InputConstants.isKeyDown(int)
            java.lang.reflect.Method m = InputConstants.class.getMethod("isKeyDown", int.class);
            return (boolean) m.invoke(null, lctrl) || (boolean) m.invoke(null, rctrl);
        } catch (Throwable ignored) {
            try {
                // 26.2: InputConstants.isKeyDown(Window, int)
                Object win = mc.getWindow();
                java.lang.reflect.Method m = InputConstants.class.getMethod("isKeyDown", win.getClass(), int.class);
                return (boolean) m.invoke(null, win, lctrl) || (boolean) m.invoke(null, win, rctrl);
            } catch (Throwable ignored2) {
                return false;
            }
        }
    }

    @Override
    public Screen getScreen(Minecraft mc) {
        return mc.gui.screen();
    }

    @Override
    public void setScreen(Minecraft mc, Screen screen) {
        mc.setScreenAndShow(screen);
    }

    @Override
    public Camera getMainCamera(Minecraft mc) {
        return mc.gameRenderer.mainCamera();
    }
}
