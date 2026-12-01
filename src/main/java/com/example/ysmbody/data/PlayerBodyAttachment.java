package com.example.ysmbody.data;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.INBTSerializable;

public class PlayerBodyAttachment implements INBTSerializable<CompoundTag> {
    private ItemStack equippedBody = ItemStack.EMPTY;
    private BlockPos lastSafePos = BlockPos.ZERO;
    private String lastSafeDim = "minecraft:overworld";

    public ItemStack getEquippedBody() {
        return equippedBody;
    }

    public void setEquippedBody(ItemStack stack) {
        this.equippedBody = (stack == null || stack.isEmpty()) ? ItemStack.EMPTY : stack;
    }

    public boolean hasBody() {
        return !equippedBody.isEmpty();
    }

    public BlockPos getLastSafePos() {
        return lastSafePos;
    }

    public String getLastSafeDim() {
        return lastSafeDim;
    }

    public void updateSafePos(BlockPos pos, String dim) {
        this.lastSafePos = pos;
        this.lastSafeDim = dim;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        if (!equippedBody.isEmpty()) {
            tag.put("EquippedBody", equippedBody.save(provider));
        }
        tag.putLong("LastSafePos", lastSafePos.asLong());
        tag.putString("LastSafeDim", lastSafeDim);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        if (tag.contains("EquippedBody")) {
            this.equippedBody = ItemStack.parseOptional(provider, tag.getCompound("EquippedBody"));
        } else {
            this.equippedBody = ItemStack.EMPTY;
        }
        if (tag.contains("LastSafePos")) {
            this.lastSafePos = BlockPos.of(tag.getLong("LastSafePos"));
        }
        if (tag.contains("LastSafeDim")) {
            this.lastSafeDim = tag.getString("LastSafeDim");
        }
    }
}
