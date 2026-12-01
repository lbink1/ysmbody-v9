package com.example.ysmbody.network;

import com.example.ysmbody.YsmBodyMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record SyncArmorStandPayload(int entityId, ItemStack bodyStack, int poseIndex) implements CustomPacketPayload {
    public static final Type<SyncArmorStandPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(YsmBodyMod.MODID, "sync_armor_stand"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncArmorStandPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, SyncArmorStandPayload::entityId,
            ItemStack.OPTIONAL_STREAM_CODEC, SyncArmorStandPayload::bodyStack,
            ByteBufCodecs.INT, SyncArmorStandPayload::poseIndex,
            SyncArmorStandPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
