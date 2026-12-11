package com.itmecasey.controlf.network;

import com.itmecasey.controlf.core.search.SearchResultEntry;
import com.itmecasey.controlf.version.VersionBootstrap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared C2S and S2C network payloads for Control+F.
 */
public final class ControlFPayloads {

    private ControlFPayloads() {}

    public record SearchRequestPayload(String exactItemId, String textQuery, int radius) implements CustomPacketPayload {
        public static final Type<SearchRequestPayload> TYPE = VersionBootstrap.payloadType("search_request");

        public static final StreamCodec<FriendlyByteBuf, SearchRequestPayload> CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeUtf(p.exactItemId() == null ? "" : p.exactItemId());
                    buf.writeUtf(p.textQuery() == null ? "" : p.textQuery());
                    buf.writeVarInt(p.radius());
                },
                buf -> new SearchRequestPayload(buf.readUtf(), buf.readUtf(), buf.readVarInt())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SearchResultPayload(String queryLabel, List<SearchResultEntry> entries) implements CustomPacketPayload {
        public static final Type<SearchResultPayload> TYPE = VersionBootstrap.payloadType("search_result");

        public static final StreamCodec<FriendlyByteBuf, SearchResultPayload> CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeUtf(p.queryLabel() == null ? "" : p.queryLabel());
                    buf.writeVarInt(p.entries().size());
                    for (SearchResultEntry e : p.entries()) {
                        buf.writeVarInt(e.x());
                        buf.writeVarInt(e.y());
                        buf.writeVarInt(e.z());
                        buf.writeVarInt(e.count());
                        buf.writeUtf(e.sourceType() == null ? "" : e.sourceType());
                        buf.writeDouble(e.distanceSq());
                    }
                },
                buf -> {
                    String label = buf.readUtf();
                    int size = buf.readVarInt();
                    List<SearchResultEntry> list = new ArrayList<>(size);
                    for (int i = 0; i < size; i++) {
                        list.add(new SearchResultEntry(
                                buf.readVarInt(),
                                buf.readVarInt(),
                                buf.readVarInt(),
                                buf.readVarInt(),
                                buf.readUtf(),
                                buf.readDouble()
                        ));
                    }
                    return new SearchResultPayload(label, list);
                }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
