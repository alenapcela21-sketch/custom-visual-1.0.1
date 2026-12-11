package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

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
                        world.addParticle(ParticleTypes.CRIT, entity.getX(), entity.getY() + 1.0, entity.getZ(), (RANDOM.nextDouble() - 0.5) * 0.3, 0.2, (RANDOM.nextDouble() - 0.5) * 0.3);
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
            if (sprint != null && sprint.enabled && client.options.keyUp.isDown() && !client.player.isShiftKeyDown() && !client.player.horizontalCollision && client.player.getFoodData().getFoodLevel() != 0) {
                client.player.setSprinting(true);
            }            VisualSystem.VisualModule fb = VisualSystem.getModule("FullBright");
            if (fb != null && fb.enabled) {
                client.options.gamma().set(16.0);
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
                CustomVisualClickGui.roundRect(ctx, 8, 8, w, 18, 6, 0xD0131722);
                CustomVisualClickGui.roundRect(ctx, 8, 8, 3, 18, 1, wm.color);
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
                CustomVisualClickGui.roundRect(ctx, tx, ty, 120, 34, 8, 0xD8131722);
                ctx.drawString(client.font, VisualSystem.lastTarget.getName().getString(), tx + 8, ty + 6, 0xFFFFFFFF, true);
                float hpRatio = Math.max(0f, Math.min(1f, VisualSystem.lastTarget.getHealth() / VisualSystem.lastTarget.getMaxHealth()));
                CustomVisualClickGui.roundRect(ctx, tx + 8, ty + 20, 104, 6, 3, 0xFF252B3B);
                CustomVisualClickGui.roundRect(ctx, tx + 8, ty + 20, (int) (104 * hpRatio), 6, 3, th.color);
            }            // ArrayList (список включенных функций справа сверху)
            VisualSystem.VisualModule al = VisualSystem.getModule("ArrayList");
            if (al != null && al.enabled) {
                int screenW = client.getWindow().getGuiScaledWidth();
                int ay = 8;
                for (VisualSystem.VisualModule m : VisualSystem.MODULES.values()) {
                    if (!m.enabled) continue;
                    int tw = client.font.width(m.name);
                    int ax = screenW - tw - 16;
                    CustomVisualClickGui.roundRect(ctx, ax, ay, tw + 10, 14, 4, 0xC8131722);
                    CustomVisualClickGui.roundRect(ctx, screenW - 8, ay, 2, 14, 1, al.color);
                    ctx.drawString(client.font, m.name, ax + 4, ay + 3, 0xFFFFFFFF, true);
                    ay += 16;
                }
            }

            // Crosshair (динамический прицел по центру экрана)
            VisualSystem.VisualModule ch = VisualSystem.getModule("Crosshair");
            if (ch != null && ch.enabled) {
                int cx = client.getWindow().getGuiScaledWidth() / 2;
                int cy = client.getWindow().getGuiScaledHeight() / 2;
                int gap = (System.currentTimeMillis() - VisualSystem.lastAttackTime < 250) ? 7 : 4;
                int len = 5;
                ctx.fill(cx - gap - len, cy, cx - gap, cy + 1, ch.color);
                ctx.fill(cx + gap + 1, cy, cx + gap + len + 1, cy + 1, ch.color);
                ctx.fill(cx, cy - gap - len, cx + 1, cy - gap, ch.color);
                ctx.fill(cx, cy + gap + 1, cx + 1, cy + gap + len + 1, ch.color);
                ctx.fill(cx, cy, cx + 1, cy + 1, 0xFFFFFFFF);
            }

        });
    }

    private static void drawKeyBox(GuiGraphics ctx, Minecraft client, String label, int x, int y, int w, int h, boolean pressed, int color) {
        CustomVisualClickGui.roundRect(ctx, x, y, w, h, 5, pressed ? color : 0xB0131722);
        ctx.drawString(client.font, label, x + (w - client.font.width(label)) / 2, y + (h - 8) / 2, 0xFFFFFFFF, true);
    }
}
