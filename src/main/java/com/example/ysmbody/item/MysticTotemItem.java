package com.example.ysmbody.item;

import com.example.ysmbody.YsmBodyMod;
import com.example.ysmbody.data.BodyContents;
import com.example.ysmbody.data.PlayerBodyAttachment;
import com.example.ysmbody.data.TotemBindingData;
import com.example.ysmbody.logic.BodyLogicHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MysticTotemItem extends Item {
    public MysticTotemItem(Properties properties) {
        super(properties);
    }

    public static ItemStack tryToggleCurseOnBodyStack(ServerPlayer user, ItemStack totemStack, ItemStack bodyStack, BlockPos soundPos) {
        if (bodyStack == null || bodyStack.isEmpty()) return null;
        BodyContents contents = bodyStack.get(YsmBodyMod.BODY_CONTENTS.get());
        if (contents == null) return null;

        String bodyUuid = contents.ensureUuid();
        TotemBindingData totemData = totemStack.get(YsmBodyMod.TOTEM_BINDING.get());
        boolean totemIsBound = totemData != null && totemData.isBound();

        if (!totemIsBound) {
            if (contents.bindingCursed()) {
                return null;
            }
            String bodyLabel = contents.getEffectiveOverheadName() + " - " + contents.modelDisplayName();
            ItemStack updatedBody = bodyStack.copy();
            updatedBody.set(YsmBodyMod.BODY_CONTENTS.get(), contents.withBindingCursed(true));

            totemStack.set(YsmBodyMod.TOTEM_BINDING.get(), new TotemBindingData(bodyUuid, bodyLabel));
            totemStack.set(DataComponents.CUSTOM_NAME,
                    Component.literal("神秘图腾 [绑定: " + bodyLabel + "]").withStyle(ChatFormatting.DARK_PURPLE));

            playEerieSounds(user.level(), soundPos);
            return updatedBody;
        } else {
            if (!totemData.boundBodyUuid().equals(bodyUuid)) {
                return null;
            }
            ItemStack updatedBody = bodyStack.copy();
            updatedBody.set(YsmBodyMod.BODY_CONTENTS.get(), contents.withBindingCursed(false));

            totemStack.remove(YsmBodyMod.TOTEM_BINDING.get());
            totemStack.remove(DataComponents.CUSTOM_NAME);

            playEerieSounds(user.level(), soundPos);
            return updatedBody;
        }
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof ServerPlayer targetPlayer && player instanceof ServerPlayer serverUser) {
            PlayerBodyAttachment att = targetPlayer.getData(YsmBodyMod.PLAYER_BODY);
            if (att.hasBody()) {
                ItemStack updated = tryToggleCurseOnBodyStack(serverUser, stack, att.getEquippedBody(), targetPlayer.blockPosition());
                if (updated != null) {
                    att.setEquippedBody(updated);
                    BodyLogicHandler.syncPlayerState(targetPlayer);
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return super.interactLivingEntity(stack, player, target, hand);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide && player instanceof ServerPlayer serverUser) {
                PlayerBodyAttachment att = serverUser.getData(YsmBodyMod.PLAYER_BODY);
                if (att.hasBody()) {
                    ItemStack updated = tryToggleCurseOnBodyStack(serverUser, stack, att.getEquippedBody(), serverUser.blockPosition());
                    if (updated != null) {
                        att.setEquippedBody(updated);
                        BodyLogicHandler.syncPlayerState(serverUser);
                    }
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    public static void playEerieSounds(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.AMBIENT_CAVE.value(), SoundSource.HOSTILE, 1.3F, 0.55F);
        level.playSound(null, pos, SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 0.75F, 0.5F);
    }
}
