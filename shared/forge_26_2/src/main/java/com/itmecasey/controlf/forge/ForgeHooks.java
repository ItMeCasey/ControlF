package com.itmecasey.controlf.forge;

import com.mojang.blaze3d.platform.InputConstants;
import com.itmecasey.controlf.ControlFConstants;
import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.platform.VersionBridge;
import com.itmecasey.controlf.version.VersionBootstrap;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod.EventBusSubscriber(modid = ControlFConstants.MOD_ID, value = Dist.CLIENT)
public final class ForgeHooks {

    private static KeyMapping searchKey;

    private ForgeHooks() {}

    public static boolean isModLoaded(String modId) {
        return ModList.isLoaded(modId);
    }

    public static void registerClient(FMLJavaModLoadingContext context) {
        RegisterKeyMappingsEvent.BUS.addListener(ForgeHooks::onRegisterKeys);
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        searchKey = new KeyMapping(
                "key.controlf.search",
                KeyConflictContext.UNIVERSAL,
                KeyModifier.CONTROL,
                InputConstants.getKey("key.keyboard.f"),
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ControlFConstants.MOD_ID, "main")),
                0
        );
        event.register(searchKey);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        ControlFClient.onClientTick();
        Minecraft mc = Minecraft.getInstance();
        if (VersionBridge.Holder.get().getScreen(mc) == null && searchKey != null && searchKey.consumeClick()) {
            ControlFClient.onCtrlFPressed(null, 0, 0);
        }
    }

    @SubscribeEvent
    public static boolean onScreenKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (event.getInfo().key() == InputConstants.getKey("key.keyboard.f").getValue() && event.getInfo().hasControlDown()) {
            Minecraft mc = Minecraft.getInstance();
            double mx = mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / Math.max(1, mc.getWindow().getScreenWidth());
            double my = mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / Math.max(1, mc.getWindow().getScreenHeight());
            ControlFClient.onCtrlFPressed(event.getScreen(), mx, my);
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> acs) {
            ControlFClient.onContainerScreenOpened(acs);
        }
    }

    @SubscribeEvent
    public static void onScreenClosing(ScreenEvent.Closing event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> acs) {
            ControlFClient.onContainerScreenClosed(acs);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide()) {
            ControlFClient.recordLastRightClickedBlock(event.getPos());
        }
    }

    // One of these two fires every frame. Setting a custom renderer here would replace the game's own block outline.
    @SubscribeEvent
    public static boolean onRenderHighlight(RenderHighlightEvent.Block event) {
        VersionBootstrap.renderHighlights(new PoseStack(), event.getCamera());
        return false;
    }

    @SubscribeEvent
    public static boolean onRenderHighlight(RenderHighlightEvent.Entity event) {
        VersionBootstrap.renderHighlights(new PoseStack(), event.getCamera());
        return false;
    }
}
