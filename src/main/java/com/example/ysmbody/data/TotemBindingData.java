package com.example.ysmbody.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record TotemBindingData(
        String boundBodyUuid,
        String boundBodyLabel
) {
    public static final Codec<TotemBindingData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("bound_body_uuid").forGetter(TotemBindingData::boundBodyUuid),
            Codec.STRING.fieldOf("bound_body_label").forGetter(TotemBindingData::boundBodyLabel)
    ).apply(instance, TotemBindingData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TotemBindingData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, TotemBindingData::boundBodyUuid,
            ByteBufCodecs.STRING_UTF8, TotemBindingData::boundBodyLabel,
            TotemBindingData::new
    );

    public boolean isBound() {
        return boundBodyUuid != null && !boundBodyUuid.isBlank();
    }
}
