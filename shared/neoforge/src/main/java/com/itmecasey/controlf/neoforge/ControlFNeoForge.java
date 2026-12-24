package com.itmecasey.controlf.neoforge;

import com.itmecasey.controlf.ControlFConstants;
import com.itmecasey.controlf.ControlFMod;
import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.core.search.SearchQuery;
import com.itmecasey.controlf.core.search.SearchResultEntry;
import com.itmecasey.controlf.network.ControlFPayloads;
import com.itmecasey.controlf.platform.PlatformBridge;
import com.itmecasey.controlf.platform.VersionBridge;
import com.itmecasey.controlf.search.ItemMatchingHelper;
import com.itmecasey.controlf.version.VersionBootstrap;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.List;

@Mod(ControlFConstants.MOD_ID)
public final class ControlFNeoForge implements PlatformBridge {

    private static KeyMapping searchKey;

    public ControlFNeoForge(IEventBus modBus) {
        VersionBootstrap.init();
        PlatformBridge.Holder.set(this);
        ControlFMod.init(getConfigDir());

        modBus.addListener(this::onRegisterPayloads);

        if (NeoForgeHooks.isClient()) {
            modBus.addListener(this::onRegisterKeys);
            NeoForge.EVENT_BUS.addListener(this::onClientTick);
            NeoForge.EVENT_BUS.addListener(this::onScreenKeyPressed);
            NeoForge.EVENT_BUS.addListener(this::onScreenInit);
            NeoForge.EVENT_BUS.addListener(this::onScreenClosing);
            NeoForge.EVENT_BUS.addListener(this::onRightClickBlock);
            NeoForgeHooks.registerRenderHook();
        }
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                ControlFPayloads.SearchRequestPayload.TYPE,
                ControlFPayloads.SearchRequestPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sp) {
                        SearchQuery q = SearchQuery.of(payload.exactItemId(), payload.textQuery());
                        List<SearchResultEntry> results = com.itmecasey.controlf.search.OutwardBlockScanner
                                .scanAroundPlayer(sp, q, payload.radius());
                        sendSearchResultsToPlayer(sp, results, q.displayLabel());
                    }
                })
        );
        registrar.playToClient(
                ControlFPayloads.SearchResultPayload.TYPE,
                ControlFPayloads.SearchResultPayload.CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        ControlFClient.onSearchResultsReceived(payload.entries(), payload.queryLabel()))
        );
    }

    private void onRegisterKeys(RegisterKeyMappingsEvent event) {
        searchKey = VersionBridge.Holder.get().createSearchKeyMapping();
        NeoForgeHooks.registerKeyMapping(event, searchKey);
    }

    private void onClientTick(ClientTickEvent.Post event) {
        ControlFClient.onClientTick();
        VersionBootstrap.onDevTick();
        Minecraft mc = Minecraft.getInstance();
        if (VersionBridge.Holder.get().getScreen(mc) == null && searchKey != null && searchKey.consumeClick()
                && VersionBridge.Holder.get().isCtrlDown(mc)) {
            ControlFClient.onCtrlFPressed(null, 0, 0);
        }
    }

    private void onScreenKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        int keyCode = extractKeyCode(event);
        int expectedF = resolveKeyF();
        boolean ctrlDown = isCtrlModifier(event);
        if (keyCode == expectedF && ctrlDown) {
            Minecraft mc = Minecraft.getInstance();
            double mx = mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / Math.max(1, mc.getWindow().getScreenWidth());
            double my = mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / Math.max(1, mc.getWindow().getScreenHeight());
            ControlFClient.onCtrlFPressed(event.getScreen(), mx, my);
            event.setCanceled(true);
        }
    }

    private void onScreenInit(ScreenEvent.Init.Post event) {
        VersionBootstrap.onDevScreen(event.getScreen());
        if (event.getScreen() instanceof AbstractContainerScreen<?> acs) {
            ControlFClient.onContainerScreenOpened(acs);
        }
    }

    private void onScreenClosing(ScreenEvent.Closing event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> acs) {
            ControlFClient.onContainerScreenClosed(acs);
        }
    }

    private void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide()) {
            ControlFClient.recordLastRightClickedBlock(event.getPos());
        }
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public void sendSearchRequestToServer(String exactItemId, String textQuery, int radius) {
        try {
            NeoForgeHooks.sendToServer(new ControlFPayloads.SearchRequestPayload(exactItemId, textQuery, radius));
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void sendSearchResultsToPlayer(ServerPlayer player, List<SearchResultEntry> results, String queryLabel) {
        try {
            PacketDistributor.sendToPlayer(player, new ControlFPayloads.SearchResultPayload(queryLabel, results));
        } catch (Throwable ignored) {
        }
    }

    @Override
    public int countMatchingInLoaderInventory(ServerLevel level, BlockPos pos, SearchQuery query) {
        boolean nested = ControlFMod.config().searchNestedShulkers();
        // Reflection-based check supports both 1.21.1 Capabilities.ItemHandler.BLOCK and 26.x Capabilities.Item.BLOCK
        try {
            Class<?> capsClass = Class.forName("net.neoforged.neoforge.capabilities.Capabilities");
            Object cap = null;
            for (String inner : new String[]{"ItemHandler", "Item"}) {
                try {
                    Class<?> innerCls = Class.forName("net.neoforged.neoforge.capabilities.Capabilities$" + inner);
                    Field f = innerCls.getField("BLOCK");
                    cap = f.get(null);
                    break;
                } catch (Throwable ignored) {}
            }
            if (cap == null) return 0;

            Method getCap = level.getClass().getMethod("getCapability", cap.getClass(), BlockPos.class, Object.class);
            Object handler = getCap.invoke(level, cap, pos, null);
            if (handler == null) {
                for (Direction dir : Direction.values()) {
                    handler = getCap.invoke(level, cap, pos, dir);
                    if (handler != null) break;
                }
            }
            if (handler == null) return 0;

            // IItemHandler (1.21.1)
            try {
                Method getSlots = handler.getClass().getMethod("getSlots");
                Method getStackInSlot = handler.getClass().getMethod("getStackInSlot", int.class);
                int slots = (int) getSlots.invoke(handler);
                int total = 0;
                for (int i = 0; i < slots; i++) {
                    ItemStack stack = (ItemStack) getStackInSlot.invoke(handler, i);
                    total += ItemMatchingHelper.countMatching(stack, query, nested);
                }
                return total;
            } catch (NoSuchMethodException ignored) {
            }

            // ResourceHandler<ItemResource> (26.x)
            try {
                Method sizeMethod = handler.getClass().getMethod("size");
                Method getResource = handler.getClass().getMethod("getResource", int.class);
                Method getAmount = handler.getClass().getMethod("getAmountAsInt", int.class);
                int size = (int) sizeMethod.invoke(handler);
                int total = 0;
                for (int i = 0; i < size; i++) {
                    Object res = getResource.invoke(handler, i);
                    int amt = (int) getAmount.invoke(handler, i);
                    if (amt > 0 && res != null) {
                        ItemStack stack = (ItemStack) res.getClass().getMethod("toStack", int.class).invoke(res, amt);
                        total += ItemMatchingHelper.countMatching(stack, query, nested);
                    }
                }
                return total;
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static int extractKeyCode(ScreenEvent.KeyPressed.Pre event) {
        try {
            return (int) event.getClass().getMethod("getKeyCode").invoke(event);
        } catch (Throwable ignored) {
            try {
                Object keyEvent = event.getClass().getMethod("getKeyEvent").invoke(event);
                return (int) keyEvent.getClass().getMethod("key").invoke(keyEvent);
            } catch (Throwable ignored2) {
                return -1;
            }
        }
    }

    private static int resolveKeyF() {
        try {
            Class<?> ic = Class.forName("com.mojang.blaze3d.platform.InputConstants");
            Object key = ic.getMethod("getKey", String.class).invoke(null, "key.keyboard.f");
            return (int) key.getClass().getMethod("getValue").invoke(key);
        } catch (Throwable ignored) {
            return ControlFConstants.KEY_F;
        }
    }

    private static boolean isCtrlModifier(ScreenEvent.KeyPressed.Pre event) {
        try {
            Object keyEvent = event.getClass().getMethod("getKeyEvent").invoke(event);
            return (boolean) keyEvent.getClass().getMethod("hasControlDown").invoke(keyEvent);
        } catch (Throwable ignored) {
            return (extractModifiers(event) & ControlFConstants.MOD_CONTROL) != 0;
        }
    }

    private static int extractModifiers(ScreenEvent.KeyPressed.Pre event) {
        try {
            return (int) event.getClass().getMethod("getModifiers").invoke(event);
        } catch (Throwable ignored) {
            try {
                Object keyEvent = event.getClass().getMethod("getKeyEvent").invoke(event);
                return (int) keyEvent.getClass().getMethod("modifiers").invoke(keyEvent);
            } catch (Throwable ignored2) {
                return 0;
            }
        }
    }
}
