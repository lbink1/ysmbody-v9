package com.example.ysmbody.network;

import com.example.ysmbody.YsmBodyMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record DetachBodyPayload() implements CustomPacketPayload {
    public static final Type<DetachBodyPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(YsmBodyMod.MODID, "detach_body"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DetachBodyPayload> STREAM_CODEC =
            StreamCodec.unit(new DetachBodyPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
