package com.example.ysmbody.network;

import com.example.ysmbody.YsmBodyMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record PurchaseBodyPayload(String modelId, String textureId, String modelDisplayName) implements CustomPacketPayload {
    public static final Type<PurchaseBodyPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(YsmBodyMod.MODID, "purchase_body"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PurchaseBodyPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, PurchaseBodyPayload::modelId,
            ByteBufCodecs.STRING_UTF8, PurchaseBodyPayload::textureId,
            ByteBufCodecs.STRING_UTF8, PurchaseBodyPayload::modelDisplayName,
            PurchaseBodyPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
