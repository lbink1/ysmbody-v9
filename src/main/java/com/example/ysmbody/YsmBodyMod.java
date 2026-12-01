package com.example.ysmbody;

import com.example.ysmbody.data.BodyContents;
import com.example.ysmbody.data.PlayerBodyAttachment;
import com.example.ysmbody.data.TotemBindingData;
import com.example.ysmbody.entity.BodyEntity;
import com.example.ysmbody.item.BodyShellItem;
import com.example.ysmbody.item.MysticTotemItem;
import com.example.ysmbody.item.SoulSalvageItem;
import com.example.ysmbody.network.NetworkHandler;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(YsmBodyMod.MODID)
public class YsmBodyMod {
    public static final String MODID = "ysmbody";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BodyContents>> BODY_CONTENTS =
            DATA_COMPONENTS.registerComponentType("body_contents", builder -> builder
                    .persistent(BodyContents.CODEC)
                    .networkSynchronized(BodyContents.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TotemBindingData>> TOTEM_BINDING =
            DATA_COMPONENTS.registerComponentType("totem_binding", builder -> builder
                    .persistent(TotemBindingData.CODEC)
                    .networkSynchronized(TotemBindingData.STREAM_CODEC));

    public static final DeferredItem<BodyShellItem> BODY_SHELL =
            ITEMS.register("body_shell", () -> new BodyShellItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final DeferredItem<MysticTotemItem> MYSTIC_TOTEM =
            ITEMS.register("mystic_totem", () -> new MysticTotemItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<SoulSalvageItem> SOUL_SALVAGE =
            ITEMS.register("soul_salvage", () -> new SoulSalvageItem(new Item.Properties().stacksTo(16)));

    public static final DeferredHolder<EntityType<?>, EntityType<BodyEntity>> BODY_ENTITY =
            ENTITIES.register("body_entity", () -> EntityType.Builder.<BodyEntity>of(BodyEntity::new, MobCategory.MISC)
                    .sized(1.4F, 0.55F)
                    .fireImmune()
                    .clientTrackingRange(24)
                    .build("body_entity"));

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PlayerBodyAttachment>> PLAYER_BODY =
            ATTACHMENTS.register("player_body", () -> AttachmentType.serializable(PlayerBodyAttachment::new).copyOnDeath().build());

    public YsmBodyMod(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        ENTITIES.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
        ATTACHMENTS.register(modEventBus);

        modEventBus.addListener(NetworkHandler::register);
        modEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(SOUL_SALVAGE);
        }
    }
}
