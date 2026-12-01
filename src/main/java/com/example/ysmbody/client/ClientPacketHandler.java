package com.example.ysmbody.client;

import com.example.ysmbody.YsmBodyMod;
import com.example.ysmbody.data.BodyContents;
import com.example.ysmbody.data.PlayerBodyAttachment;
import com.example.ysmbody.logic.YsmBridge;
import com.example.ysmbody.network.SyncArmorStandPayload;
import com.example.ysmbody.network.SyncBodyStatePayload;
import com.example.ysmbody.network.SyncShopStatePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;

public class ClientPacketHandler {
    public record StandRenderInfo(ItemStack bodyStack, int poseIndex) {}

    public static int clientCurrentPrice = 16;
    public static boolean clientHasFreeQuota = true;
    public static Map<String, String> clientPurchasedOwners = new HashMap<>();
    public static final Map<Integer, StandRenderInfo> armorStandData = new HashMap<>();

    public static void handleSyncBodyState(SyncBodyStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) {
                Entity entity = mc.level.getEntity(payload.entityId());
                if (entity instanceof Player player) {
                    PlayerBodyAttachment att = player.getData(YsmBodyMod.PLAYER_BODY);
                    att.setEquippedBody(payload.bodyStack());
                    player.refreshDisplayName();
                    if (!payload.bodyStack().isEmpty()) {
                        BodyContents contents = payload.bodyStack().get(YsmBodyMod.BODY_CONTENTS.get());
                        if (contents != null) {
                            YsmBridge.updateClientPlayerYsm(player, contents.modelId(), contents.textureId(), "", 0.0F, false);
                        }
                    }
                }
            }
        });
    }

    public static void handleSyncArmorStand(SyncArmorStandPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (payload.bodyStack().isEmpty()) {
                armorStandData.remove(payload.entityId());
            } else {
                armorStandData.put(payload.entityId(), new StandRenderInfo(payload.bodyStack(), payload.poseIndex()));
            }
        });
    }

    public static void handleSyncShopState(SyncShopStatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            clientCurrentPrice = payload.currentPrice();
            clientHasFreeQuota = payload.hasFreeQuota();
            clientPurchasedOwners = new HashMap<>(payload.purchasedOwners());
        });
    }
}
