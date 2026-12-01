package com.example.ysmbody.network;

import com.example.ysmbody.YsmBodyMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record RequestShopStatePayload() implements CustomPacketPayload {
    public static final Type<RequestShopStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(YsmBodyMod.MODID, "request_shop_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestShopStatePayload> STREAM_CODEC =
            StreamCodec.unit(new RequestShopStatePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
