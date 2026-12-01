package com.example.ysmbody.network;

import com.example.ysmbody.YsmBodyMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record RestoreEquippedBodyPayload() implements CustomPacketPayload {
    public static final Type<RestoreEquippedBodyPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(YsmBodyMod.MODID, "restore_equipped_body"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RestoreEquippedBodyPayload> STREAM_CODEC =
            StreamCodec.unit(new RestoreEquippedBodyPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
