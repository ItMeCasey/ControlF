package com.itmecasey.controlf.platform;

import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Minecraft-version-specific compatibility bridge implemented in {@code shared/v1_21_1} and {@code shared/v26_x}.
 */
public interface VersionBridge {

    String getItemId(Item item);

    Item getItemById(String id);

    List<String> getItemTags(ItemStack stack);

    String getDimensionId(Level level);

    void playSpatialDing(ClientLevel level, double x, double y, double z, float volume, float pitch);

    Screen createSearchModal(Screen parent);

    void showActionBar(LocalPlayer player, Component message);

    Iterable<ItemStack> getNestedContainerItems(ItemContainerContents contents);

    KeyMapping createSearchKeyMapping();

    boolean isCtrlDown(Minecraft mc);

    Screen getScreen(Minecraft mc);

    void setScreen(Minecraft mc, Screen screen);

    Camera getMainCamera(Minecraft mc);

    final class Holder {
        private static VersionBridge instance;

        private Holder() {}

        public static void set(VersionBridge bridge) {
            instance = bridge;
        }

        public static VersionBridge get() {
            if (instance == null) {
                throw new IllegalStateException("VersionBridge has not been initialized");
            }
            return instance;
        }
    }
}
