package com.itmecasey.controlf.fabric;

import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.network.ControlFPayloads;
import com.itmecasey.controlf.platform.VersionBridge;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.InteractionResult;

public final class ControlFFabricClient implements ClientModInitializer {

    private static KeyMapping searchKey;

    @Override
    public void onInitializeClient() {
        searchKey = FabricHooks.registerKeyMapping(VersionBridge.Holder.get().createSearchKeyMapping());

        ClientPlayNetworking.registerGlobalReceiver(ControlFPayloads.SearchResultPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ControlFClient.onSearchResultsReceived(payload.entries(), payload.queryLabel())));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ControlFClient.onClientTick();
            if (VersionBridge.Holder.get().getScreen(client) == null && searchKey.consumeClick() && VersionBridge.Holder.get().isCtrlDown(client)) {
                ControlFClient.onCtrlFPressed(null, 0, 0);
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof AbstractContainerScreen<?> acs) {
                ControlFClient.onContainerScreenOpened(acs);
                ScreenEvents.remove(screen).register(s -> ControlFClient.onContainerScreenClosed(acs));
            }
            FabricHooks.registerScreenKeyHook(client, screen);
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClientSide()) {
                ControlFClient.recordLastRightClickedBlock(hitResult.getBlockPos());
            }
            return InteractionResult.PASS;
        });

        FabricHooks.registerWorldRender();
    }
}
