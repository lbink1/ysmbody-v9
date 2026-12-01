package com.example.ysmbody.client;

import com.example.ysmbody.data.BodyContents;
import com.example.ysmbody.logic.YsmBridge;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class YsmDummyRenderer {
    private static final Map<String, RemotePlayer> DUMMY_PLAYERS = new HashMap<>();
    private static int nextDummyEntityId = -20000;
    private static Method getYsmRendererMethod;
    private static Method renderYsmPlayerMethod;
    private static boolean initDone = false;

    private static void init() {
        if (initDone) return;
        initDone = true;
        try {
            Class<?> mgrClass = Class.forName("com.elfmcys.yesstevemodel.oooO0Ooo0oOOOOooOoo00Oo0");
            getYsmRendererMethod = mgrClass.getMethod("oOo0OO0O0o000OO0O000oo0o");
            Class<?> rendererClass = Class.forName("com.elfmcys.yesstevemodel.Oo00o00OOooooO0OooooOooO");
            renderYsmPlayerMethod = rendererClass.getMethod(
                    "oOo0OO0O0o000OO0O000oo0o",
                    Player.class, float.class, float.class, PoseStack.class, MultiBufferSource.class, int.class
            );
        } catch (Throwable ignored) {
        }
    }

    public static boolean renderYsmModel(
            String instanceKey,
            BodyContents contents,
            float yaw,
            float headYawOffset,
            float headPitch,
            boolean crouching,
            String extraAnim,
            boolean freezeAnimation,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        init();
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || getYsmRendererMethod == null || renderYsmPlayerMethod == null) {
            return false;
        }
        try {
            String fullKey = instanceKey + "|" + contents.modelId() + "|" + contents.textureId();
            RemotePlayer dummy = DUMMY_PLAYERS.get(fullKey);
            if (dummy == null || dummy.level() != mc.level) {
                GameProfile gp = new GameProfile(UUID.nameUUIDFromBytes(fullKey.getBytes()), "");
                dummy = new RemotePlayer((ClientLevel) mc.level, gp) {
                    @Override
                    public boolean shouldShowName() {
                        return false;
                    }
                };
                dummy.setId(nextDummyEntityId--);
                DUMMY_PLAYERS.put(fullKey, dummy);
            }

            dummy.setInvisible(false);
            dummy.setOnGround(true);
            dummy.setDeltaMovement(Vec3.ZERO);
            dummy.walkAnimation.setSpeed(0.0F);
            dummy.bob = 0.0F;
            dummy.oBob = 0.0F;

            // Both ground bodies and ArmorStand bodies stay completely still when freezeAnimation = true
            if (freezeAnimation) {
                dummy.tickCount = 0;
            } else {
                dummy.tickCount = mc.player != null ? mc.player.tickCount : 0;
            }

            dummy.setPose(crouching ? Pose.CROUCHING : Pose.STANDING);
            dummy.setShiftKeyDown(crouching);

            dummy.setYRot(yaw);
            dummy.yRotO = yaw;
            dummy.yBodyRot = yaw;
            dummy.yBodyRotO = yaw;
            dummy.yHeadRot = yaw + headYawOffset;
            dummy.yHeadRotO = yaw + headYawOffset;
            dummy.setXRot(headPitch);
            dummy.xRotO = headPitch;

            YsmBridge.updateClientPlayerYsm(dummy, contents.modelId(), contents.textureId(), extraAnim, partialTick, freezeAnimation);

            Object renderer = getYsmRendererMethod.invoke(null);
            if (renderer != null) {
                renderYsmPlayerMethod.invoke(renderer, dummy, yaw, freezeAnimation ? 0.0F : partialTick, poseStack, buffer, packedLight);
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}
