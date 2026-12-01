package com.example.ysmbody.network;

import com.example.ysmbody.YsmBodyMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record SyncBodyStatePayload(int entityId, ItemStack bodyStack) implements CustomPacketPayload {
    public static final Type<SyncBodyStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(YsmBodyMod.MODID, "sync_body_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncBodyStatePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, SyncBodyStatePayload::entityId,
            ItemStack.OPTIONAL_STREAM_CODEC, SyncBodyStatePayload::bodyStack,
            SyncBodyStatePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
