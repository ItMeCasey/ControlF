package com.itmecasey.controlf.forge;

import com.itmecasey.controlf.ControlFConstants;
import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.platform.VersionBridge;
import com.itmecasey.controlf.version.VersionBootstrap;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public final class ForgeHooks {

    private static KeyMapping searchKey;

    private ForgeHooks() {}

    public static boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    public static void registerClient(FMLJavaModLoadingContext context) {
        context.getModEventBus().addListener(ForgeHooks::onRegisterKeys);
        MinecraftForge.EVENT_BUS.register(ForgeHooks.class);
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        searchKey = VersionBridge.Holder.get().createSearchKeyMapping();
        event.register(searchKey);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        ControlFClient.onClientTick();
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null && searchKey != null && searchKey.consumeClick()
                && VersionBridge.Holder.get().isCtrlDown(mc)) {
            ControlFClient.onCtrlFPressed(null, 0, 0);
        }
    }

    @SubscribeEvent
    public static void onScreenKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (event.getKeyCode() == GLFW.GLFW_KEY_F && (event.getModifiers() & GLFW.GLFW_MOD_CONTROL) != 0) {
            Minecraft mc = Minecraft.getInstance();
            double mx = mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / Math.max(1, mc.getWindow().getScreenWidth());
            double my = mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / Math.max(1, mc.getWindow().getScreenHeight());
            ControlFClient.onCtrlFPressed(event.getScreen(), mx, my);
            event.setCanceled(true);
        }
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

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            Object raw = event.getPoseStack();
            PoseStack ps;
            if (raw instanceof PoseStack stack) {
                ps = stack;
            } else if (raw instanceof Matrix4f mat) {
                ps = new PoseStack();
                ps.mulPose(mat);
            } else {
                ps = new PoseStack();
            }
            VersionBootstrap.renderHighlights(ps, event.getCamera());
        }
    }
}
