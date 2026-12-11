package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.math.Axis;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ExampleModClient implements ClientModInitializer {
    private static KeyMapping openGuiKey;
    private static final Random RANDOM = new Random();

    @Override
    public void onInitializeClient() {
        VisualSystem.loadConfig("default");
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.customvisual.gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.customvisual"));

        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            String msg = message.trim();
            if (msg.startsWith(".cfg") || msg.startsWith(".config")) {
                String[] args = msg.split("\\s+");
                if (args.length >= 2) {
                    String act = args[1].toLowerCase();
                    String cfg = args.length >= 3 ? args[2] : "default";
                    if (act.equals("save")) {
                        VisualSystem.sendChatFeedback(VisualSystem.saveConfig(cfg) ? "Конфиг §a" + cfg + " §fсохранен!" : "§cОшибка сохранения.");
                        return false;
                    } else if (act.equals("load")) {
                        VisualSystem.sendChatFeedback(VisualSystem.loadConfig(cfg) ? "Конфиг §a" + cfg + " §fзагружен!" : "§cКонфиг не найден.");
                        return false;
                    } else if (act.equals("list")) {
                        List<String> cfgs = VisualSystem.getConfigList();
                        VisualSystem.sendChatFeedback("Конфиги: §e" + (cfgs.isEmpty() ? "пусто" : String.join(", ", cfgs)));
                        return false;
                    }
                }
                VisualSystem.sendChatFeedback("Используй: §e.cfg save имя §fили §e.cfg load имя");
                return false;
            }
            return true;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide && entity instanceof LivingEntity living) {
                VisualSystem.lastTarget = living;
                VisualSystem.lastAttackTime = System.currentTimeMillis();
                VisualSystem.VisualModule hit = VisualSystem.getModule("HitParticles");
                if (hit != null && hit.enabled) {
                    for (int i = 0; i != 12; i++) {
                        double vx = (RANDOM.nextDouble() - 0.5) * 0.3;
                        double vy = RANDOM.nextDouble() * 0.25;
                        double vz = (RANDOM.nextDouble() - 0.5) * 0.3;
                        world.addParticle(ParticleTypes.CRIT, entity.getX(), entity.getY() + 1.0, entity.getZ(), vx, vy, vz);
                    }
                }
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                client.setScreen(new CustomVisualClickGui());
            }
            if (client.player == null || client.level == null) return;

            VisualSystem.VisualModule sprint = VisualSystem.getModule("AutoSprint");
            if (sprint != null && sprint.enabled) {
                if (client.options.keyUp.isDown() && !client.player.isShiftKeyDown() && !client.player.horizontalCollision && client.player.getFoodData().getFoodLevel() != 0) {
                    client.player.setSprinting(true);
                }
            }

            VisualSystem.VisualModule jumpMod = VisualSystem.getModule("JumpCircles");
            if (jumpMod != null && jumpMod.enabled) {
                boolean g = client.player.onGround();
                if (VisualSystem.wasOnGround && !g && client.player.getDeltaMovement().y != 0) {
                    for (int i = 0; i != 24; i++) {
                        double ang = (2 * Math.PI * i) / 24.0;
                        client.level.addParticle(ParticleTypes.END_ROD, client.player.getX() + Math.cos(ang) * 0.7, client.player.getY() + 0.05, client.player.getZ() + Math.sin(ang) * 0.7, Math.cos(ang) * 0.04, 0, Math.sin(ang) * 0.04);
                    }
                }
                VisualSystem.wasOnGround = g;
            }

            VisualSystem.VisualModule worldMod = VisualSystem.getModule("WorldVisuals");
            if (worldMod != null && worldMod.enabled) {
                VisualSystem.trailPoints.add(client.player.position());
                if (VisualSystem.trailPoints.size() == 26) VisualSystem.trailPoints.remove(0);
                for (int i = 0; i != VisualSystem.trailPoints.size(); i++) {
                    if (i % 3 == 0) {
                        Vec3 p = VisualSystem.trailPoints.get(i);
                        client.level.addParticle(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.1, p.z, 0, 0, 0);
                    }
                }
            } else {
                VisualSystem.trailPoints.clear();
            }

            VisualSystem.VisualModule cw = VisualSystem.getModule("Custom World");
            if (cw != null && cw.enabled && cw.extraToggle) {
                ParticleOptions pt = switch (cw.getCurrentMode()) {
                    case "Снежинки" -> ParticleTypes.SNOWFLAKE;
                    case "Искры" -> ParticleTypes.FLAME;
                    default -> ParticleTypes.END_ROD;
                };
                for (int i = 0; i != 3; i++) {
                    client.level.addParticle(pt, client.player.getX() + (RANDOM.nextDouble() - 0.5) * 16.0, client.player.getY() + RANDOM.nextDouble() * 8.0, client.player.getZ() + (RANDOM.nextDouble() - 0.5) * 16.0, 0, -0.02, 0);
                }
            }
        });

        HudRenderCallback.EVENT.register((ctx, tickDelta) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.player == null || client.options.hideGui) return;

            VisualSystem.VisualModule wm = VisualSystem.getModule("Watermark");
            if (wm != null && wm.enabled) {
                String text = "♛ custom visual  |  " + client.getUser().getName() + "  |  " + client.getFps() + " FPS";
                int w = client.font.width(text) + 14;
                roundRect(ctx, 8, 8, w, 18, 6, 0xD0131722);
                roundRect(ctx, 8, 8, 3, 18, 1, wm.color);
                ctx.drawString(client.font, text, 15, 13, 0xFFFFFFFF, true);
            }

            VisualSystem.VisualModule ks = VisualSystem.getModule("Keystrokes");
            if (ks != null && ks.enabled) {
                int kx = 8, ky = 34;
                drawKeyBox(ctx, client, "W", kx + 22, ky, 20, 20, client.options.keyUp.isDown(), ks.color);
                drawKeyBox(ctx, client, "A", kx, ky + 22, 20, 20, client.options.keyLeft.isDown(), ks.color);
                drawKeyBox(ctx, client, "S", kx + 22, ky + 22, 20, 20, client.options.keyDown.isDown(), ks.color);
                drawKeyBox(ctx, client, "D", kx + 44, ky + 22, 20, 20, client.options.keyRight.isDown(), ks.color);
                drawKeyBox(ctx, client, "SPACE", kx, ky + 44, 64, 16, client.options.keyJump.isDown(), ks.color);
            }

            VisualSystem.VisualModule th = VisualSystem.getModule("TargetHUD");
            if (th != null && th.enabled && VisualSystem.lastTarget != null && VisualSystem.lastTarget.isAlive() && (System.currentTimeMillis() - VisualSystem.lastAttackTime != 4000)) {
                int tx = client.getWindow().getGuiScaledWidth() / 2 + 15, ty = client.getWindow().getGuiScaledHeight() / 2 + 15;
                roundRect(ctx, tx, ty, 120, 34, 8, 0xD8131722);
                ctx.drawString(client.font, VisualSystem.lastTarget.getName().getString(), tx + 8, ty + 6, 0xFFFFFFFF, true);
                float hpRatio = Math.max(0f, Math.min(1f, VisualSystem.lastTarget.getHealth() / VisualSystem.lastTarget.getMaxHealth()));
                roundRect(ctx, tx + 8, ty + 20, 104, 6, 3, 0xFF252B3B);
                roundRect(ctx, tx + 8, ty + 20, (int) (104 * hpRatio), 6, 3, th.color);
            }
        });
    }

    private static void drawKeyBox(GuiGraphics ctx, Minecraft client, String label, int x, int y, int w, int h, boolean pressed, int color) {
        roundRect(ctx, x, y, w, h, 5, pressed ? color : 0xB0131722);
        ctx.drawString(client.font, label, x + (w - client.font.width(label)) / 2, y + (h - 8) / 2, 0xFFFFFFFF, true);
    }

    public static class CustomVisualClickGui extends Screen {
        private String selectedCategory = "Visual", expandedModule = null, searchQuery = "", configInput = "", statusMessage = "";
        private boolean searching = false, typingConfig = false;
        private final long openTime = System.currentTimeMillis();
        private long tabChangeTime = System.currentTimeMillis();
        private final int[] accents = {0xFF5B8DEF, 0xFFF5A623, 0xFF2ECC71, 0xFFFF6B6B, 0xFF9B59B6, 0xFFD2B4DE};
        private final String[] categories = {"Combat", "Movement", "Player", "Visual", "Configs"};

        public CustomVisualClickGui() {
            super(Component.literal("custom visual"));
        }

        private float getAnimProgress(long startTime) {
            VisualSystem.VisualModule anim = VisualSystem.getModule("Animations");
            if (anim == null || !anim.enabled) return 1.0f;
            float t = Math.min(1.0f, (System.currentTimeMillis() - startTime) / 260.0f);
            return 1.0f - (float) Math.pow(1.0f - t, 3.0f);
        }

        private void applyShardTransform(GuiGraphics ctx, int centerX, int centerY, float progress, int index) {
            VisualSystem.VisualModule anim = VisualSystem.getModule("Animations");
            if (anim == null || !anim.enabled || progress >= 1.0f) return;
            float inv = 1.0f - progress;
            if (anim.getCurrentMode().equals("Разбивания")) {
                float dirX = ((index % 3) - 1) * 45.0f * inv;
                float dirY = (((index / 2) % 3) - 1) * 35.0f * inv;
                float angle = ((index % 2 == 0) ? 14.0f : -14.0f) * inv;
                ctx.pose().translate(centerX + dirX, centerY + dirY, 0);
                ctx.pose().mulPose(Axis.ZP.rotationDegrees(angle));
                ctx.pose().scale(0.8f + 0.2f * progress, 0.8f + 0.2f * progress, 1.0f);
                ctx.pose().translate(-centerX, -centerY, 0);
            } else {
                float scale = 0.90f + 0.10f * progress;
                ctx.pose().translate(centerX, centerY, 0);
                ctx.pose().scale(scale, scale, 1.0f);
                ctx.pose().translate(-centerX, -centerY, 0);
            }
        }

        @Override
        public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
            ctx.fill(0, 0, this.width, this.height, 0x88080B12);
            int totalW = 560, totalH = 340, startX = (this.width - totalW) / 2, startY = (this.height - totalH) / 2 + 12;
            float openProg = getAnimProgress(openTime);
            float tabProg = getAnimProgress(tabChangeTime);

            ctx.pose().pushPose();
            applyShardTransform(ctx, this.width / 2, startY - 20, openProg, 1);
            int paletteX = (this.width - 148) / 2, paletteY = startY - 32;
            roundRect(ctx, paletteX, paletteY, 148, 24, 11, 0xEE131722);
            for (int i = 0; i != accents.length; i++) {
                int cx = paletteX + 18 + i * 22, cy = paletteY + 12;
                if (VisualSystem.accentColor == accents[i]) circle(ctx, cx, cy, 8, 0xFFFFFFFF);
                circle(ctx, cx, cy, 6, accents[i]);
            }
            ctx.pose().popPose();

            int sideW = 155;
            ctx.pose().pushPose();
            applyShardTransform(ctx, startX + sideW / 2, startY + totalH / 2, openProg, 0);
            roundRect(ctx, startX, startY, sideW, totalH, 12, 0xF2131722);
            roundRect(ctx, startX + 10, startY + 10, 96, 22, 6, 0xFF1B2030);
            ctx.drawString(this.font, "♛ custom visual", startX + 15, startY + 17, VisualSystem.accentColor, true);
            roundRect(ctx, startX + 110, startY + 10, 35, 22, 6, 0xFF1B2030);
            ctx.drawString(this.font, "1.21.4", startX + 113, startY + 17, 0xFF9AA5B8, true);
            ctx.drawString(this.font, "CATEGORIES", startX + 14, startY + 42, 0xFF5A657D, true);

            int catY = startY + 56;
            for (String cat : categories) {
                boolean active = cat.equals(selectedCategory);
                if (active) {
                    roundRect(ctx, startX + 8, catY, sideW - 16, 22, 7, 0xFF1E2536);
                    roundRect(ctx, startX + 10, catY + 4, 3, 14, 1, VisualSystem.accentColor);
                }
                ctx.drawString(this.font, cat, startX + 20, catY + 7, active ? 0xFFFFFFFF : 0xFF8C96AA, true);
                catY += 26;
            }

            int searchY = startY + totalH - 72;
            roundRect(ctx, startX + 10, searchY, sideW - 20, 22, 7, 0xFF1B2030);
            ctx.drawString(this.font, searchQuery.isEmpty() ? "Search..." : searchQuery, startX + 17, searchY + 7, searchQuery.isEmpty() ? 0xFF5A657D : 0xFFFFFFFF, true);

            int profY = startY + totalH - 42;
            roundRect(ctx, startX + 10, profY, sideW - 20, 32, 8, 0xFF181D2B);
            ctx.drawString(this.font, this.minecraft != null ? this.minecraft.getUser().getName() : "Player", startX + 16, profY + 5, 0xFFFFFFFF, true);
            ctx.drawString(this.font, "Custom Visual Free", startX + 16, profY + 16, 0xFF7B869C, true);
            roundRect(ctx, startX + 16, profY + 26, sideW - 32, 2, 1, VisualSystem.accentColor);
            ctx.pose().popPose();

            int mainX = startX + sideW + 8, mainW = totalW - sideW - 8;
            ctx.pose().pushPose();
            applyShardTransform(ctx, mainX + mainW / 2, startY + totalH / 2, openProg, 2);
            roundRect(ctx, mainX, startY, mainW, totalH, 12, 0xF2131722);
            ctx.drawString(this.font, "♛ custom visual  /  Categories  /  " + selectedCategory, mainX + 14, startY + 14, 0xFF8C96AA, true);
            ctx.pose().popPose();

            if (selectedCategory.equals("Configs")) {
                ctx.pose().pushPose();
                applyShardTransform(ctx, mainX + mainW / 2, startY + totalH / 2, tabProg, 3);
                int boxX = mainX + 14, boxY = startY + 38, inputW = mainW - 95;
                roundRect(ctx, boxX, boxY, inputW, 24, 7, 0xFF1B2030);
                ctx.drawString(this.font, configInput.isEmpty() ? (typingConfig ? "|" : "Введите имя конфига...") : configInput, boxX + 10, boxY + 8, configInput.isEmpty() ? 0xFF6B768C : 0xFFFFFFFF, true);
                roundRect(ctx, boxX + inputW + 8, boxY, 60, 24, 7, VisualSystem.accentColor);
                ctx.drawString(this.font, "Save", boxX + inputW + 26, boxY + 8, 0xFFFFFFFF, true);
                ctx.drawString(this.font, statusMessage.isEmpty() ? "Чат: .cfg save имя | .cfg load имя" : statusMessage, boxX, boxY + 30, 0xFF8C96AA, true);

                int listY = boxY + 48;
                for (String cfg : VisualSystem.getConfigList()) {
                    roundRect(ctx, boxX, listY, mainW - 28, 26, 7, 0xFF1B2030);
                    ctx.drawString(this.font, cfg + ".cfg", boxX + 10, listY + 9, 0xFFFFFFFF, true);
                    roundRect(ctx, mainX + mainW - 104, listY + 4, 42, 18, 5, 0xFF283655);
                    ctx.drawString(this.font, "Load", mainX + mainW - 94, listY + 9, VisualSystem.accentColor, true);
                    roundRect(ctx, mainX + mainW - 56, listY + 4, 34, 18, 5, 0xFF3B2228);
                    ctx.drawString(this.font, "Del", mainX + mainW - 47, listY + 9, 0xFFFF6B6B, true);
                    listY += 32;
                }
                ctx.pose().popPose();
                return;
            }

            List<VisualSystem.VisualModule> visible = new ArrayList<>();
            for (VisualSystem.VisualModule mod : VisualSystem.MODULES.values()) {
                if ((searchQuery.isEmpty() ? mod.category.equalsIgnoreCase(selectedCategory) : true) && (searchQuery.isEmpty() || mod.name.toLowerCase().contains(searchQuery.toLowerCase()))) visible.add(mod);
            }

            int colW = (mainW - 36) / 2;
            int[] colHeights = {startY + 38, startY + 38};
            for (int i = 0; i != visible.size(); i++) {
                VisualSystem.VisualModule mod = visible.get(i);
                int col = i % 2, cardX = mainX + 14 + col * (colW + 8), cardY = colHeights[col];
                boolean isExpanded = mod.name.equals(expandedModule);
                int cardH = isExpanded ? (56 + (mod.extraName != null ? 20 : 0) + (mod.modes != null && mod.modes.length != 0 ? 20 : 0)) : 28;

                ctx.pose().pushPose();
                applyShardTransform(ctx, cardX + colW / 2, cardY + cardH / 2, tabProg, i + 4);
                roundRect(ctx, cardX, cardY, colW, cardH, 8, 0xFF1B2030);
                ctx.drawString(this.font, mod.name, cardX + 10, cardY + 10, mod.enabled ? mod.color : 0xFFD0D7E5, true);
                int swX = cardX + colW - 44, swY = cardY + 8;
                roundRect(ctx, swX, swY, 24, 12, 6, mod.enabled ? 0xFF283655 : 0xFF252B3B);
                circle(ctx, mod.enabled ? swX + 18 : swX + 6, swY + 6, 4, mod.enabled ? mod.color : 0xFF6B768C);
                ctx.drawString(this.font, isExpanded ? "⌃" : "⌄", cardX + colW - 13, cardY + 9, 0xFF7B869C, true);

                if (isExpanded) {
                    int optY = cardY + 34;
                    ctx.drawString(this.font, "Цвет:", cardX + 10, optY, 0xFF8C96AA, true);
                    for (int c = 0; c != accents.length; c++) {
                        if (mod.color == accents[c]) circle(ctx, cardX + 46 + c * 18, optY + 4, 6, 0xFFFFFFFF);
                        circle(ctx, cardX + 46 + c * 18, optY + 4, 4, accents[c]);
                    }
                    if (mod.extraName != null) {
                        optY += 20;
package com.example.client.mixin;

import com.example.client.VisualSystem;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerTabOverlay.class)
public class TabListMixin {
    @Unique private long tabOpenTime = 0;
    @Unique private boolean wasVisible = false;

    @Inject(method = "render", at = @At("HEAD"))
    private void onTabRenderHead(GuiGraphics ctx, int width, Scoreboard scoreboard, Objective objective, CallbackInfo ci) {
        boolean isDown = Minecraft.getInstance().options.keyPlayerList.isDown();
        if (isDown && !wasVisible) {
            tabOpenTime = System.currentTimeMillis();
        }
        wasVisible = isDown;

        VisualSystem.VisualModule anim = VisualSystem.getModule("Animations");
        if (anim == null || !anim.enabled) return;

        float t = Math.min(1.0f, (System.currentTimeMillis() - tabOpenTime) / 260.0f);
        float prog = 1.0f - (float) Math.pow(1.0f - t, 3.0f);
        float inv = 1.0f - prog;

        ctx.pose().pushPose();
        if (anim.getCurrentMode().equals("Разбивания")) {
            ctx.pose().translate(width / 2.0f, 30.0f - 45.0f * inv, 0);
            ctx.pose().mulPose(Axis.ZP.rotationDegrees(10.0f * inv));
            ctx.pose().scale(0.82f + 0.18f * prog, 0.82f + 0.18f * prog, 1.0f);
            ctx.pose().translate(-width / 2.0f, -30.0f, 0);
        } else {
            ctx.pose().translate(width / 2.0f, 10.0f, 0);
            ctx.pose().scale(0.88f + 0.12f * prog, 0.88f + 0.12f * prog, 1.0f);
            ctx.pose().translate(-width / 2.0f, -10.0f, 0);
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void onTabRenderReturn(GuiGraphics ctx, int width, Scoreboard scoreboard, Objective objective, CallbackInfo ci) {
        VisualSystem.VisualModule anim = VisualSystem.getModule("Animations");
        if (anim != null && anim.enabled) {
            ctx.pose().popPose();
        }
    }
}
