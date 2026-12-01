package com.example.ysmbody.client;

import com.example.ysmbody.YsmBodyMod;
import com.example.ysmbody.data.BodyContents;
import com.example.ysmbody.data.PlayerBodyAttachment;
import com.example.ysmbody.network.DetachBodyPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class BodyStatusScreen extends Screen {
    private Button detachBtn;

    public BodyStatusScreen() {
        super(Component.translatable("gui.ysmbody.body_menu_title"));
    }

    @Override
    protected void init() {
        super.init();
        int panelW = 240;
        int panelH = 114;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        detachBtn = Button.builder(Component.literal("脱离身体 (留在原地)"), b -> {
            PacketDistributor.sendToServer(new DetachBodyPayload());
            this.onClose();
        }).bounds(left + 20, top + 78, 200, 20).build();
        this.addRenderableWidget(detachBtn);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        int panelW = 240;
        int panelH = 114;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        graphics.fill(left, top, left + panelW, top + panelH, 0xEE181C26);
        graphics.renderOutline(left, top, panelW, panelH, 0xFF6B7BA4);
        graphics.drawCenteredString(this.font, "§b§l当前身体状态", this.width / 2, top + 10, 0xFFFFFF);

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            PlayerBodyAttachment att = mc.player.getData(YsmBodyMod.PLAYER_BODY);
            ItemStack body = att.getEquippedBody();
            int slotX = left + 20;
            int slotY = top + 34;
            graphics.fill(slotX, slotY, slotX + 20, slotY + 20, 0xFF2D3548);
            graphics.renderOutline(slotX, slotY, 20, 20, 0xFF99B2E6);

            if (!body.isEmpty()) {
                graphics.renderItem(body, slotX + 2, slotY + 2);
                BodyContents contents = body.get(YsmBodyMod.BODY_CONTENTS.get());
                if (contents != null) {
                    graphics.drawString(this.font, "§f模型: §e" + contents.modelDisplayName(), slotX + 28, slotY + 2, 0xFFFFFF);
                    graphics.drawString(this.font, "§f署名: §6" + contents.getEffectiveOverheadName(), slotX + 28, slotY + 13, 0xFFFFFF);

                    if (contents.bindingCursed()) {
                        detachBtn.setMessage(Component.literal("§c此身体已被诅咒，无法脱离附身"));
                        detachBtn.active = false;
                    } else {
                        detachBtn.setMessage(Component.literal("脱离身体 (留在原地)"));
                        detachBtn.active = true;
                    }
                }
            } else {
                graphics.drawString(this.font, "§7当前状态: §a史莱姆灵魂形态", slotX + 28, slotY + 2, 0xAAAAAA);
                graphics.drawString(this.font, "§7右键地上的身体或盔甲架进入", slotX + 28, slotY + 13, 0x888888);
                detachBtn.setMessage(Component.literal("当前未穿戴身体"));
                detachBtn.active = false;
            }
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
