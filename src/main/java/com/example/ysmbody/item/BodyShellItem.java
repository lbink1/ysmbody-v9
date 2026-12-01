package com.example.ysmbody.item;

import com.example.ysmbody.YsmBodyMod;
import com.example.ysmbody.data.BodyContents;
import com.example.ysmbody.entity.BodyEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class BodyShellItem extends Item {
    public BodyShellItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        if (!level.isClientSide && level instanceof ServerLevel serverLevel && context.getPlayer() instanceof ServerPlayer player) {
            BlockPos targetPos = context.getClickedPos().relative(context.getClickedFace());
            spawnBodyEntityAt(serverLevel, player, stack, Vec3.atBottomCenterOf(targetPos));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            spawnBodyEntityAt(serverLevel, serverPlayer, stack, serverPlayer.position());
            if (!serverPlayer.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void spawnBodyEntityAt(ServerLevel level, ServerPlayer spawner, ItemStack stack, Vec3 pos) {
        BodyEntity entity = new BodyEntity(YsmBodyMod.BODY_ENTITY.get(), level);
        entity.moveTo(pos.x, pos.y, pos.z, spawner.getYRot(), 0.0F);
        entity.setBodyStack(stack.copyWithCount(1));
        entity.setOwnerUUID(spawner.getUUID());
        level.addFreshEntity(entity);
        level.playSound(null, BlockPos.containing(pos), SoundEvents.ARMOR_STAND_PLACE, SoundSource.PLAYERS, 1.0F, 0.9F);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BodyContents contents = stack.get(YsmBodyMod.BODY_CONTENTS.get());
        if (contents != null) {
            tooltip.add(Component.translatable("tooltip.ysmbody.model", contents.modelDisplayName()).withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltip.add(Component.translatable("tooltip.ysmbody.buyer", contents.buyerName()).withStyle(ChatFormatting.GOLD));
            if (!contents.customName().isBlank()) {
                tooltip.add(Component.translatable("tooltip.ysmbody.custom_name", contents.customName()).withStyle(ChatFormatting.AQUA));
            }
            if (contents.bindingCursed()) {
                tooltip.add(Component.literal("§c绑定诅咒"));
            }
            long itemCount = contents.storedSlots().stream().filter(s -> !s.isEmpty()).count();
            tooltip.add(Component.translatable("tooltip.ysmbody.stored_count", itemCount).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.ysmbody.consume_spawn_hint").withStyle(ChatFormatting.GREEN));
        }
    }
}
