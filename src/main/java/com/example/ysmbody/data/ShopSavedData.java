package com.example.ysmbody.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ShopSavedData extends SavedData {
    private static final String DATA_NAME = "ysmbody_global_shop_v7";
    public static final int BASE_PRICE = 16;
    public static final int PRICE_INCREMENT = 16;

    private final Map<String, String> purchasedOwners = new HashMap<>();
    private final Set<String> claimedFreePlayers = new HashSet<>();

    public ShopSavedData() {
    }

    public static ShopSavedData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(ShopSavedData::new, ShopSavedData::load, null),
                DATA_NAME
        );
    }

    public static ShopSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        ShopSavedData data = new ShopSavedData();
        CompoundTag mapTag = tag.getCompound("PurchasedOwners");
        for (String key : mapTag.getAllKeys()) {
            data.purchasedOwners.put(key, mapTag.getString(key));
        }
        ListTag freeList = tag.getList("ClaimedFreePlayers", Tag.TAG_STRING);
        for (int i = 0; i < freeList.size(); i++) {
            data.claimedFreePlayers.add(freeList.getString(i));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        CompoundTag mapTag = new CompoundTag();
        for (Map.Entry<String, String> entry : purchasedOwners.entrySet()) {
            mapTag.putString(entry.getKey(), entry.getValue());
        }
        tag.put("PurchasedOwners", mapTag);

        ListTag freeList = new ListTag();
        for (String uuidStr : claimedFreePlayers) {
            freeList.add(StringTag.valueOf(uuidStr));
        }
        tag.put("ClaimedFreePlayers", freeList);
        return tag;
    }

    public boolean isPurchased(String modelId) {
        return purchasedOwners.containsKey(modelId);
    }

    public String getOwner(String modelId) {
        return purchasedOwners.getOrDefault(modelId, "");
    }

    public boolean hasClaimedFree(UUID playerUuid) {
        return claimedFreePlayers.contains(playerUuid.toString());
    }

    public int getPriceForPlayer(UUID playerUuid) {
        if (!hasClaimedFree(playerUuid)) {
            return 0;
        }
        int paidCount = Math.max(0, purchasedOwners.size() - claimedFreePlayers.size());
        return BASE_PRICE + paidCount * PRICE_INCREMENT;
    }

    public boolean tryAcquire(String modelId, UUID playerUuid, String playerName, boolean isFreeClaim) {
        if (purchasedOwners.containsKey(modelId)) {
            return false;
        }
        if (isFreeClaim) {
            if (hasClaimedFree(playerUuid)) {
                return false;
            }
            claimedFreePlayers.add(playerUuid.toString());
        }
        purchasedOwners.put(modelId, playerName);
        setDirty();
        return true;
    }

    public Map<String, String> getPurchasedOwners() {
        return Map.copyOf(purchasedOwners);
    }
}
