package com.example;

import com.example.proto.Message;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record MessagePayload(byte[] body) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("test-mod", "message");

    public static final CustomPacketPayload.Type<MessagePayload> TYPE = new CustomPacketPayload.Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, MessagePayload> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeByteArray(payload.body()),
            MessagePayload::new
    );

    public MessagePayload(FriendlyByteBuf buf) {
        this(buf.readByteArray());
    }

    public static void registerType() {
        PayloadTypeRegistry.playC2S().register(TYPE, CODEC);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public Message toProto() throws Exception {
        return Message.parseFrom(body());
    }
}
