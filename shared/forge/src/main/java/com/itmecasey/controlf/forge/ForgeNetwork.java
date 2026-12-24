package com.itmecasey.controlf.forge;

import com.itmecasey.controlf.client.ControlFClient;
import com.itmecasey.controlf.core.search.SearchQuery;
import com.itmecasey.controlf.core.search.SearchResultEntry;
import com.itmecasey.controlf.network.ControlFPayloads.SearchRequestPayload;
import com.itmecasey.controlf.network.ControlFPayloads.SearchResultPayload;
import com.itmecasey.controlf.search.OutwardBlockScanner;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

import java.util.List;

/** Carries searches to a server and the results back. Either side may lack the mod. */
final class ForgeNetwork {
    private static final SimpleChannel CHANNEL = ChannelBuilder.named("controlf:main")
            .networkProtocolVersion(1)
            .optional()
            .simpleChannel()
            .play()
            .serverbound()
            .addMain(SearchRequestPayload.class, SearchRequestPayload.CODEC.cast(), (msg, ctx) -> answer(msg, ctx.getSender()))
            .clientbound()
            .addMain(SearchResultPayload.class, SearchResultPayload.CODEC.cast(), (msg, ctx) ->
                    ControlFClient.onSearchResultsReceived(msg.entries(), msg.queryLabel()))
            .build();

    private ForgeNetwork() {}

    static void init() {}

    private static void answer(SearchRequestPayload msg, ServerPlayer player) {
        if (player == null) return;
        SearchQuery q = SearchQuery.of(msg.exactItemId(), msg.textQuery());
        sendResults(player, OutwardBlockScanner.scanAroundPlayer(player, q, msg.radius()), q.displayLabel());
    }

    static void request(Connection server, SearchRequestPayload msg) {
        if (CHANNEL.isRemotePresent(server)) CHANNEL.send(msg, server);
    }

    static void sendResults(ServerPlayer player, List<SearchResultEntry> results, String label) {
        CHANNEL.send(new SearchResultPayload(label, results), PacketDistributor.PLAYER.with(player));
    }
}
