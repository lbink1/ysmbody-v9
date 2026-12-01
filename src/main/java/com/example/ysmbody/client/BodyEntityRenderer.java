package com.example.ysmbody.client;

import com.example.ysmbody.YsmBodyMod;
import com.example.ysmbody.data.BodyContents;
import com.example.ysmbody.entity.BodyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public class BodyEntityRenderer extends EntityRenderer<BodyEntity> {
    public BodyEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected boolean shouldShowName(BodyEntity entity) {
        return false;
    }

    @Override
    public void render(BodyEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        ItemStack stack = entity.getBodyStack();
        if (stack.isEmpty()) return;

        BodyContents contents = stack.get(YsmBodyMod.BODY_CONTENTS.get());
        int variant = entity.getPoseVariant();

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entity.getYRot()));

        float headYaw = 0.0F;
        float headPitch = 0.0F;
        boolean crouch = false;
        String extraAnim = "";

        // 8 distinct natural resting / fallen / sitting poses on the ground
        switch (variant) {
            case 0 -> {
                // 0: Prone (face-down) flat on ground, head turned right
                poseStack.translate(0.0, 0.12, -0.82);
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                headYaw = 40.0F;
            }
            case 1 -> {
                // 1: Supine (face-up) flat on ground, head turned left
                poseStack.translate(0.0, 0.12, 0.82);
                poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                headYaw = -32.0F;
            }
            case 2 -> {
                // 2: Left-side flat resting pose
                poseStack.translate(-0.14, 0.16, -0.78);
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                poseStack.mulPose(Axis.ZP.rotationDegrees(85.0F));
                headYaw = 20.0F;
                headPitch = 12.0F;
            }
            case 3 -> {
                // 3: Right-side flat resting pose
                poseStack.translate(0.14, 0.16, -0.78);
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                poseStack.mulPose(Axis.ZP.rotationDegrees(-85.0F));
                headYaw = -20.0F;
                headPitch = 12.0F;
            }
            case 4 -> {
                // 4: Diagonal sprawled face-down pose
                poseStack.mulPose(Axis.YP.rotationDegrees(35.0F));
                poseStack.translate(0.0, 0.12, -0.82);
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                headYaw = -45.0F;
            }
            case 5 -> {
                // 5: Diagonal supine stargazing pose
                poseStack.mulPose(Axis.YP.rotationDegrees(-40.0F));
                poseStack.translate(0.0, 0.12, 0.82);
                poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                headYaw = 30.0F;
            }
            case 6 -> {
                // 6: Crouched / slumped bowed resting pose on ground
                poseStack.translate(0.0, 0.0, 0.0);
                crouch = true;
                headPitch = 38.0F;
                headYaw = 12.0F;
            }
            default -> {
                // 7: YSM extra0 static pose (or relaxed leaning pose)
                poseStack.translate(0.0, 0.0, 0.0);
                extraAnim = "extra0";
                headYaw = -15.0F;
                headPitch = 18.0F;
            }
        }

        boolean renderedYsm = false;
        if (contents != null) {
            renderedYsm = YsmDummyRenderer.renderYsmModel(
                    "ground_" + entity.getId(),
                    contents,
                    0.0F,
                    headYaw,
                    headPitch,
                    crouch,
                    extraAnim,
                    true,
                    0.0F,
                    poseStack,
                    buffer,
                    packedLight
            );
        }
        if (!renderedYsm) {
            poseStack.scale(1.5F, 1.5F, 1.5F);
            Minecraft.getInstance().getItemRenderer().renderStatic(
                    stack, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId()
            );
        }
        poseStack.popPose();

        if (contents != null && this.entityRenderDispatcher.distanceToSqr(entity) < 4096.0) {
            renderSingleNameTag(entity, Component.literal(contents.getEffectiveOverheadName()), poseStack, buffer, packedLight);
        }
    }

    private void renderSingleNameTag(BodyEntity entity, Component text, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0, 0.85, 0.0);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.scale(0.025F, -0.025F, 0.025F);

        Matrix4f matrix4f = poseStack.last().pose();
        float bgOpacity = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
        int bgColor = (int) (bgOpacity * 255.0F) << 24;
        Font font = this.getFont();
        float xOffset = (float) (-font.width(text) / 2);

        font.drawInBatch(text, xOffset, 0.0F, 553648127, false, matrix4f, buffer, Font.DisplayMode.SEE_THROUGH, bgColor, packedLight);
        font.drawInBatch(text, xOffset, 0.0F, -1, false, matrix4f, buffer, Font.DisplayMode.NORMAL, 0, packedLight);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(BodyEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
