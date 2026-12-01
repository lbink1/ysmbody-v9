package com.example.ysmbody.network;

import com.example.ysmbody.YsmBodyMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public record SyncShopStatePayload(int currentPrice, boolean hasFreeQuota, Map<String, String> purchasedOwners) implements CustomPacketPayload {
    public static final Type<SyncShopStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(YsmBodyMod.MODID, "sync_shop_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncShopStatePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, SyncShopStatePayload::currentPrice,
            ByteBufCodecs.BOOL, SyncShopStatePayload::hasFreeQuota,
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.STRING_UTF8), SyncShopStatePayload::purchasedOwners,
            SyncShopStatePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
