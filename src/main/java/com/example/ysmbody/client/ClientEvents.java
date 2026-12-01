package com.example.ysmbody.client;

import com.example.ysmbody.YsmBodyMod;
import com.example.ysmbody.data.BodyContents;
import com.example.ysmbody.data.PlayerBodyAttachment;
import com.example.ysmbody.logic.YsmBridge;
import com.example.ysmbody.network.PurchaseBodyPayload;
import com.example.ysmbody.network.RequestShopStatePayload;
import com.example.ysmbody.network.RestoreEquippedBodyPayload;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.Optional;

@EventBusSubscriber(modid = YsmBodyMod.MODID, value = Dist.CLIENT)
public class ClientEvents {
    private static final ResourceLocation SLIME_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/slime/slime.png");
    private static SlimeModel<Slime> slimeOuterModel;
    private static SlimeModel<Slime> slimeInnerModel;

    private static Button ysmShopActionButton;
    private static Button invBodyButton;
    private static Button invShopButton;

    private static String selectedModelId = "";
    private static String selectedTextureId = "-";
    private static String selectedDisplayName = "";

    public static final KeyMapping KEY_BODY_MENU = new KeyMapping(
            "key.ysmbody.open_body_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "key.categories.ysmbody"
    );

    @EventBusSubscriber(modid = YsmBodyMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(YsmBodyMod.BODY_ENTITY.get(), BodyEntityRenderer::new);
        }

        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(KEY_BODY_MENU);
        }
    }

    private static boolean isYsmScreen(Screen screen) {
        if (screen == null) return false;
        String name = screen.getClass().getName();
        return name.equals("com.elfmcys.yesstevemodel.O0o0Oo0Oo0Ooo0oO000o0OOO")
                || name.equals("com.elfmcys.yesstevemodel.OoO0O0O00OO00oooO0OOOoOO")
                || (name.startsWith("com.elfmcys.yesstevemodel.") && !name.contains("ysmbody"));
    }

    private static void openNativeYsmScreen() {
        try {
            Class<?> cls = Class.forName("com.elfmcys.yesstevemodel.O0o0Oo0Oo0Ooo0oO000o0OOO");
            Screen ysmScreen = (Screen) cls.getDeclaredConstructor().newInstance();
            Minecraft.getInstance().setScreen(ysmScreen);
        } catch (Throwable ignored) {
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (KEY_BODY_MENU.consumeClick()) {
            Minecraft.getInstance().setScreen(new BodyStatusScreen());
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            // Lock client player's own YSM model to their actually possessed body (prevents free model switching in YSM GUI)
            PlayerBodyAttachment att = mc.player.getData(YsmBodyMod.PLAYER_BODY);
            if (att.hasBody()) {
                BodyContents worn = att.getEquippedBody().get(YsmBodyMod.BODY_CONTENTS.get());
                if (worn != null) {
                    YsmBridge.enforceClientPlayerYsm(mc.player, worn.modelId(), worn.textureId());
                }
            } else {
                YsmBridge.enforceClientPlayerYsm(mc.player, "default", "-");
            }
        }

        if (mc.player != null && isYsmScreen(mc.screen)) {
            YsmBridge.SelectedModelInfo subInfo = YsmBridge.extractFromPreviewSubScreen(mc.screen);
            if (subInfo != null) {
                selectedModelId = subInfo.modelId();
                selectedTextureId = subInfo.textureId();
                if (selectedDisplayName.isEmpty() || selectedDisplayName.equals(selectedModelId)) {
                    selectedDisplayName = formatModelName(subInfo.modelId());
                }
            } else {
                boolean stillVisible = false;
                YsmBridge.SelectedModelInfo firstVisible = null;
                for (GuiEventListener child : mc.screen.children()) {
                    YsmBridge.SelectedModelInfo info = YsmBridge.extractFromModelCardWidget(child);
                    if (info != null) {
                        if (firstVisible == null) firstVisible = info;
                        if (info.modelId().equals(selectedModelId)) {
                            stillVisible = true;
                            break;
                        }
                    }
                }
                if (!stillVisible && firstVisible != null) {
                    selectedModelId = firstVisible.modelId();
                    selectedTextureId = firstVisible.textureId();
                    selectedDisplayName = firstVisible.displayName();
                }
            }
            updateYsmOverlayButton();
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && !mc.player.getData(YsmBodyMod.PLAYER_BODY).hasBody()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderArm(RenderArmEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && !mc.player.getData(YsmBodyMod.PLAYER_BODY).hasBody()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        PlayerBodyAttachment att = player.getData(YsmBodyMod.PLAYER_BODY);
        if (!att.hasBody()) {
            event.setCanceled(true);
            Minecraft mc = Minecraft.getInstance();
            if (slimeOuterModel == null) {
                slimeOuterModel = new SlimeModel<>(mc.getEntityModels().bakeLayer(ModelLayers.SLIME_OUTER));
                slimeInnerModel = new SlimeModel<>(mc.getEntityModels().bakeLayer(ModelLayers.SLIME));
            }

            PoseStack poseStack = event.getPoseStack();
            poseStack.pushPose();
            float yaw = player.yBodyRot;
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
            poseStack.scale(-0.45F, -0.45F, 0.45F);
            poseStack.translate(0.0, -1.501, 0.0);

            VertexConsumer innerVc = event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(SLIME_TEXTURE));
            slimeInnerModel.renderToBuffer(poseStack, innerVc, event.getPackedLight(), OverlayTexture.NO_OVERLAY);

            VertexConsumer outerVc = event.getMultiBufferSource().getBuffer(RenderType.entityTranslucent(SLIME_TEXTURE));
            slimeOuterModel.renderToBuffer(poseStack, outerVc, event.getPackedLight(), OverlayTexture.NO_OVERLAY);

            poseStack.popPose();
        }
    }

    // Requirement 2: Body on ArmorStand is completely STATIC (freezeAnimation = true) + supports all 10 poses!
    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
        if (event.getEntity() instanceof ArmorStand stand) {
            ClientPacketHandler.StandRenderInfo info = ClientPacketHandler.armorStandData.get(stand.getId());
            if (info != null && !info.bodyStack().isEmpty()) {
                BodyContents contents = info.bodyStack().get(YsmBodyMod.BODY_CONTENTS.get());
                if (contents != null) {
                    event.setCanceled(true);
                    int poseIdx = info.poseIndex();
                    String extraAnim = switch (poseIdx) {
                        case 1 -> "extra0";
                        case 2 -> "extra1";
                        case 3 -> "extra2";
                        case 4 -> "extra3";
                        case 5 -> "extra4";
                        case 6 -> "extra5";
                        case 7 -> "extra6";
                        default -> "";
                    };
                    boolean crouch = (poseIdx == 8);
                    float headYaw = stand.getHeadPose().getY();
                    float headPitch = stand.getHeadPose().getX();

                    YsmDummyRenderer.renderYsmModel(
                            "stand_" + stand.getId(),
                            contents,
                            stand.getYRot(),
                            headYaw,
                            headPitch,
                            crouch,
                            extraAnim,
                            true,
                            0.0F,
                            event.getPoseStack(),
                            event.getMultiBufferSource(),
                            event.getPackedLight()
                    );
                }
            }
        }
    }

    private static void triggerPurchaseAction() {
        if (selectedModelId != null && !selectedModelId.isEmpty()
                && !ClientPacketHandler.clientPurchasedOwners.containsKey(selectedModelId)) {
            String nameToUse = selectedDisplayName.isEmpty() ? formatModelName(selectedModelId) : selectedDisplayName;
            PacketDistributor.sendToServer(new PurchaseBodyPayload(selectedModelId, selectedTextureId, nameToUse));
        }
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        invBodyButton = null;
        invShopButton = null;
        ysmShopActionButton = null;

        if (screen instanceof InventoryScreen invScreen) {
            int left = invScreen.getGuiLeft();
            int top = invScreen.getGuiTop();
            invBodyButton = Button.builder(Component.literal("身体"), b ->
                    Minecraft.getInstance().setScreen(new BodyStatusScreen())
            ).bounds(left + 76, top + 61, 28, 16).build();

            invShopButton = Button.builder(Component.literal("商店"), b ->
                    openNativeYsmScreen()
            ).bounds(left + 106, top + 61, 28, 16).build();

            event.addListener(invBodyButton);
            event.addListener(invShopButton);
        } else if (isYsmScreen(screen)) {
            PacketDistributor.sendToServer(new RequestShopStatePayload());

            for (GuiEventListener child : screen.children()) {
                YsmBridge.SelectedModelInfo info = YsmBridge.extractFromModelCardWidget(child);
                if (info != null) {
                    if (selectedModelId.isEmpty()) {
                        selectedModelId = info.modelId();
                        selectedTextureId = info.textureId();
                        selectedDisplayName = info.displayName();
                    }
                    break;
                }
            }

            int btnW = 152;
            int btnX = screen.width - btnW - 8;
            int btnY = 6;
            ysmShopActionButton = Button.builder(Component.literal("§b§l★ 免费领取此身体"), b -> triggerPurchaseAction())
                    .bounds(btnX, btnY, btnW, 20)
                    .build();
            event.addListener(ysmShopActionButton);
            updateYsmOverlayButton();
        }
    }

    @SubscribeEvent
    public static void onScreenClose(ScreenEvent.Closing event) {
        if (isYsmScreen(event.getScreen())) {
            ysmShopActionButton = null;
            PacketDistributor.sendToServer(new RestoreEquippedBodyPayload());
        }
    }

    private static String formatModelName(String rawId) {
        if (rawId == null || rawId.isEmpty()) return "未选择模型";
        int idx = rawId.lastIndexOf('/');
        if (idx < 0) idx = rawId.lastIndexOf(':');
        return idx >= 0 ? rawId.substring(idx + 1) : rawId;
    }

    private static void updateYsmOverlayButton() {
        if (ysmShopActionButton == null) return;
        if (selectedModelId == null || selectedModelId.isEmpty()) {
            ysmShopActionButton.setMessage(Component.literal("§7请点击左侧模型卡片"));
            ysmShopActionButton.active = false;
            return;
        }
        String owner = ClientPacketHandler.clientPurchasedOwners.get(selectedModelId);
        if (owner != null && !owner.isEmpty()) {
            ysmShopActionButton.setMessage(Component.literal("§c" + owner + " 已购买此身体"));
            ysmShopActionButton.active = false;
        } else if (ClientPacketHandler.clientHasFreeQuota) {
            ysmShopActionButton.setMessage(Component.literal("§b§l★ 免费领取此身体 (首具免费)"));
            ysmShopActionButton.active = true;
        } else {
            ysmShopActionButton.setMessage(Component.literal("§a§l购买此身体 (" + ClientPacketHandler.clientCurrentPrice + " 绿宝石)"));
            ysmShopActionButton.active = true;
        }
    }

    @SubscribeEvent
    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        Screen screen = event.getScreen();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        GuiGraphics graphics = event.getGuiGraphics();

        if (isYsmScreen(screen)) {
            int barW = 240;
            int barX = screen.width - barW - 166;
            if (barX < 4) barX = 4;
            graphics.fill(barX, 6, barX + barW, 26, 0xDD121622);
            graphics.renderOutline(barX, 6, barW, 20, 0xFF55AAFF);

            String modelLabel = selectedDisplayName.isEmpty() ? formatModelName(selectedModelId) : selectedDisplayName;
            String priceText = ClientPacketHandler.clientHasFreeQuota
                    ? "§b首具免费"
                    : ("§a" + ClientPacketHandler.clientCurrentPrice + "绿宝石");
            graphics.drawString(mc.font, "§f选中: §e" + modelLabel + " §7| " + priceText, barX + 6, 12, 0xFFFFFF);

            if (ysmShopActionButton != null) {
                ysmShopActionButton.render(graphics, event.getMouseX(), event.getMouseY(), event.getPartialTick());
            }
        } else if (screen instanceof InventoryScreen invScreen) {
            if (invBodyButton != null) {
                invBodyButton.render(graphics, event.getMouseX(), event.getMouseY(), event.getPartialTick());
            }
            if (invShopButton != null) {
                invShopButton.render(graphics, event.getMouseX(), event.getMouseY(), event.getPartialTick());
            }

            PlayerBodyAttachment att = mc.player.getData(YsmBodyMod.PLAYER_BODY);
            if (!att.hasBody()) {
                int left = invScreen.getGuiLeft();
                int top = invScreen.getGuiTop();

                for (Slot slot : invScreen.getMenu().slots) {
                    if (slot.container == mc.player.getInventory()) {
                        int slotIdx = slot.getContainerSlot();
                        if (slotIdx >= 9) {
                            int sx = left + slot.x;
                            int sy = top + slot.y;
                            graphics.fill(sx, sy, sx + 16, sy + 16, 0xCC3A1010);
                            graphics.drawCenteredString(mc.font, "§c×", sx + 8, sy + 4, 0xFF5555);
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMouseClick(ScreenEvent.MouseButtonPressed.Pre event) {
        Screen screen = event.getScreen();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        if (isYsmScreen(screen) && event.getButton() == 0) {
            double mx = event.getMouseX();
            double my = event.getMouseY();

            if (ysmShopActionButton != null && ysmShopActionButton.active
                    && mx >= ysmShopActionButton.getX() && mx <= ysmShopActionButton.getX() + ysmShopActionButton.getWidth()
                    && my >= ysmShopActionButton.getY() && my <= ysmShopActionButton.getY() + ysmShopActionButton.getHeight()) {
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                triggerPurchaseAction();
                event.setCanceled(true);
                return;
            }

            Optional<GuiEventListener> clickedChild = screen.getChildAt(mx, my);
            if (clickedChild.isPresent()) {
                YsmBridge.SelectedModelInfo info = YsmBridge.extractFromModelCardWidget(clickedChild.get());
                if (info != null) {
                    selectedModelId = info.modelId();
                    selectedTextureId = info.textureId();
                    selectedDisplayName = info.displayName();
                    updateYsmOverlayButton();
                }
            }
        } else if (screen instanceof AbstractContainerScreen<?> containerScreen) {
            PlayerBodyAttachment att = mc.player.getData(YsmBodyMod.PLAYER_BODY);
            if (!att.hasBody()) {
                Slot hovered = containerScreen.getSlotUnderMouse();
                if (hovered != null && hovered.container == mc.player.getInventory() && hovered.getContainerSlot() >= 9) {
                    event.setCanceled(true);
                }
            }
        }
    }
}
