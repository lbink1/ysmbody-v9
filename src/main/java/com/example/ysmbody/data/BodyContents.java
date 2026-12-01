package com.example.ysmbody.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record BodyContents(
        String bodyUuid,
        String modelId,
        String textureId,
        String modelDisplayName,
        String buyerName,
        String customName,
        boolean bindingCursed,
        List<ItemStack> storedSlots // 32 slots: 0..26 = main inv (9..35), 27..30 = armor (36..39), 31 = offhand (40)
) {
    public static final int STORED_SIZE = 32;

    public static final Codec<BodyContents> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("body_uuid", "").forGetter(BodyContents::bodyUuid),
            Codec.STRING.fieldOf("model_id").forGetter(BodyContents::modelId),
            Codec.STRING.optionalFieldOf("texture_id", "-").forGetter(BodyContents::textureId),
            Codec.STRING.fieldOf("model_display_name").forGetter(BodyContents::modelDisplayName),
            Codec.STRING.fieldOf("buyer_name").forGetter(BodyContents::buyerName),
            Codec.STRING.optionalFieldOf("custom_name", "").forGetter(BodyContents::customName),
            Codec.BOOL.optionalFieldOf("binding_cursed", false).forGetter(BodyContents::bindingCursed),
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("stored_slots").forGetter(BodyContents::storedSlots)
    ).apply(instance, BodyContents::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> STACK_LIST_CODEC =
            ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list());

    public static final StreamCodec<RegistryFriendlyByteBuf, BodyContents> STREAM_CODEC = StreamCodec.of(
            (buf, data) -> {
                ByteBufCodecs.STRING_UTF8.encode(buf, data.bodyUuid());
                ByteBufCodecs.STRING_UTF8.encode(buf, data.modelId());
                ByteBufCodecs.STRING_UTF8.encode(buf, data.textureId());
                ByteBufCodecs.STRING_UTF8.encode(buf, data.modelDisplayName());
                ByteBufCodecs.STRING_UTF8.encode(buf, data.buyerName());
                ByteBufCodecs.STRING_UTF8.encode(buf, data.customName());
                buf.writeBoolean(data.bindingCursed());
                STACK_LIST_CODEC.encode(buf, data.storedSlots());
            },
            buf -> new BodyContents(
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    buf.readBoolean(),
                    STACK_LIST_CODEC.decode(buf)
            )
    );

    public static BodyContents createFresh(String modelId, String textureId, String modelDisplayName, String buyerName) {
        List<ItemStack> empty = new ArrayList<>(STORED_SIZE);
        for (int i = 0; i < STORED_SIZE; i++) {
            empty.add(ItemStack.EMPTY);
        }
        String tex = (textureId == null || textureId.isBlank()) ? "-" : textureId;
        return new BodyContents(UUID.randomUUID().toString(), modelId, tex, modelDisplayName, buyerName, "", false, empty);
    }

    public String ensureUuid() {
        return (bodyUuid == null || bodyUuid.isBlank()) ? UUID.randomUUID().toString() : bodyUuid;
    }

    public String getEffectiveOverheadName() {
        if (customName != null && !customName.isBlank()) {
            return customName;
        }
        return buyerName;
    }

    public BodyContents withCustomName(String newCustomName) {
        return new BodyContents(ensureUuid(), modelId, textureId, modelDisplayName, buyerName, newCustomName == null ? "" : newCustomName, bindingCursed, storedSlots);
    }

    public BodyContents withBindingCursed(boolean cursed) {
        return new BodyContents(ensureUuid(), modelId, textureId, modelDisplayName, buyerName, customName, cursed, storedSlots);
    }

    public BodyContents withStoredSlots(List<ItemStack> newSlots) {
        return new BodyContents(ensureUuid(), modelId, textureId, modelDisplayName, buyerName, customName, bindingCursed, newSlots);
    }
}
