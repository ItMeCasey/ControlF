package com.itmecasey.controlf.forge;

import com.itmecasey.controlf.ControlFConstants;
import com.itmecasey.controlf.ControlFMod;
import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.core.search.SearchQuery;
import com.itmecasey.controlf.core.search.SearchResultEntry;
import com.itmecasey.controlf.platform.PlatformBridge;
import com.itmecasey.controlf.search.ItemMatchingHelper;
import com.itmecasey.controlf.search.OutwardBlockScanner;
import com.itmecasey.controlf.version.VersionBootstrap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.items.IItemHandler;

import java.nio.file.Path;
import java.util.List;

@Mod(ControlFConstants.MOD_ID)
public final class ControlFForge implements PlatformBridge {

    public ControlFForge(FMLJavaModLoadingContext context) {
        VersionBootstrap.init();
        PlatformBridge.Holder.set(this);
        ControlFMod.init(getConfigDir());
        ForgeNetwork.init();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ForgeHooks.registerClient(context);
        }
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ForgeHooks.isModLoaded(modId);
    }

    @Override
    public void sendSearchRequestToServer(String exactItemId, String textQuery, int radius) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null && mc.player != null) {
            mc.getSingleplayerServer().execute(() -> {
                ServerPlayer sp = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
                if (sp != null) {
                    SearchQuery q = SearchQuery.of(exactItemId, textQuery);
                    List<SearchResultEntry> results = OutwardBlockScanner.scanAroundPlayer(sp, q, radius);
                    mc.execute(() -> ControlFClient.onSearchResultsReceived(results, q.displayLabel()));
                }
            });
        } else if (mc.getConnection() != null) {
            ForgeNetwork.request(mc.getConnection().getConnection(),
                    new com.itmecasey.controlf.network.ControlFPayloads.SearchRequestPayload(exactItemId, textQuery, radius));
        }
    }

    @Override
    public void sendSearchResultsToPlayer(ServerPlayer player, List<SearchResultEntry> results, String queryLabel) {
        ForgeNetwork.sendResults(player, results, queryLabel);
    }

    @Override
    public int countMatchingInLoaderInventory(ServerLevel level, BlockPos pos, SearchQuery query) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) return 0;
        boolean nested = ControlFMod.config().searchNestedShulkers();
        IItemHandler handler = be.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
        if (handler == null) {
            for (Direction dir : Direction.values()) {
                handler = be.getCapability(ForgeCapabilities.ITEM_HANDLER, dir).orElse(null);
                if (handler != null) break;
            }
        }
        if (handler == null) return 0;
        int total = 0;
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            total += ItemMatchingHelper.countMatching(stack, query, nested);
        }
        return total;
    }
}
