package com.example.ysmbody.entity;

import com.example.ysmbody.YsmBodyMod;
import com.example.ysmbody.data.PlayerBodyAttachment;
import com.example.ysmbody.item.MysticTotemItem;
import com.example.ysmbody.logic.BodyLogicHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.UUID;

public class BodyEntity extends Entity {
    public static final int POSE_COUNT = 8;

    private static final EntityDataAccessor<ItemStack> DATA_BODY_STACK =
            SynchedEntityData.defineId(BodyEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER_UUID =
            SynchedEntityData.defineId(BodyEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> DATA_POSE_VARIANT =
            SynchedEntityData.defineId(BodyEntity.class, EntityDataSerializers.INT);

    public BodyEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.setInvulnerable(true);
        this.setNoGravity(true);
        this.setCustomNameVisible(false);
        if (!level.isClientSide) {
            this.entityData.set(DATA_POSE_VARIANT, level.random.nextInt(POSE_COUNT));
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_BODY_STACK, ItemStack.EMPTY);
        builder.define(DATA_OWNER_UUID, Optional.empty());
        builder.define(DATA_POSE_VARIANT, 0);
    }

    public void setBodyStack(ItemStack stack) {
        ItemStack single = stack.copyWithCount(1);
        this.entityData.set(DATA_BODY_STACK, single);
        this.setCustomName(null);
        this.setCustomNameVisible(false);
    }

    public ItemStack getBodyStack() {
        return this.entityData.get(DATA_BODY_STACK);
    }

    public void setOwnerUUID(UUID uuid) {
        this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(uuid));
    }

    public UUID getOwnerUUID() {
        return this.entityData.get(DATA_OWNER_UUID).orElse(null);
    }

    public int getPoseVariant() {
        return this.entityData.get(DATA_POSE_VARIANT);
    }

    public void setPoseVariant(int variant) {
        this.entityData.set(DATA_POSE_VARIANT, Math.floorMod(variant, POSE_COUNT));
    }

    @Override
    public void tick() {
        super.tick();
        this.setDeltaMovement(0.0, 0.0, 0.0);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        ItemStack stack = getBodyStack();
        if (stack.isEmpty()) return InteractionResult.FAIL;

        if (held.getItem() instanceof MysticTotemItem) {
            if (!this.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
                ItemStack updated = MysticTotemItem.tryToggleCurseOnBodyStack(serverPlayer, held, stack, this.blockPosition());
                if (updated != null) {
                    setBodyStack(updated);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (!this.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            PlayerBodyAttachment att = serverPlayer.getData(YsmBodyMod.PLAYER_BODY);
            if (!att.hasBody()) {
                BodyLogicHandler.enterBody(serverPlayer, stack.copy());
                this.discard();
                return InteractionResult.SUCCESS;
            } else if (serverPlayer.isShiftKeyDown()) {
                // Sneak + right-click cycles through all 8 lying/resting poses!
                setPoseVariant(getPoseVariant() + 1);
                this.playSound(SoundEvents.ARMOR_STAND_PLACE, 0.7F, 1.3F);
                return InteractionResult.SUCCESS;
            } else {
                serverPlayer.getInventory().placeItemBackInInventory(stack.copy());
                this.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
                this.discard();
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("BodyStack")) {
            setBodyStack(ItemStack.parseOptional(this.registryAccess(), tag.getCompound("BodyStack")));
        }
        if (tag.hasUUID("OwnerUUID")) {
            setOwnerUUID(tag.getUUID("OwnerUUID"));
        }
        if (tag.contains("PoseVariant")) {
            setPoseVariant(tag.getInt("PoseVariant"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        ItemStack stack = getBodyStack();
        if (!stack.isEmpty()) {
            tag.put("BodyStack", stack.save(this.registryAccess()));
        }
        UUID owner = getOwnerUUID();
        if (owner != null) {
            tag.putUUID("OwnerUUID", owner);
        }
        tag.putInt("PoseVariant", getPoseVariant());
    }
}
