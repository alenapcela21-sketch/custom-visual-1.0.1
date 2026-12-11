package com.example.client;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.User;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

public class CustomTitleScreen extends Screen {
    private boolean accountModal = false;
    private String nickInput = "";

    public CustomTitleScreen() {
        super(Component.literal("Custom Visual"));
    }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, this.width, this.height, 0xFF0F1B29, 0xFF0A0D13);

        int cx = this.width / 2;
        int cy = this.height / 2 - 48;

        drawCrown(ctx, cx, cy - 36, 0xFF569CD6);

        ctx.pose().pushPose();
        ctx.pose().scale(1.85f, 1.85f, 1.0f);
        ctx.drawCenteredString(this.font, "Custom Visual", (int) (cx / 1.85f), (int) ((cy - 10) / 1.85f), 0xFFFFFFFF);
        ctx.pose().popPose();

        ctx.fill(cx - 16, cy + 12, cx + 16, cy + 13, 0xFF2B3545);

        int bw = 196, bh = 24, bx = cx - bw / 2;
        int halfW = (bw - 6) / 2;

        drawK3dBtn(ctx, bx, cy + 28, bw, bh, "Одиночная игра", 0, mx, my);
        drawK3dBtn(ctx, bx, cy + 58, bw, bh, "Сетевая игра", 1, mx, my);
        drawK3dBtn(ctx, bx, cy + 88, bw, bh, "Аккаунты", 2, mx, my);
        drawK3dBtn(ctx, bx, cy + 118, halfW, bh, "Настройки", -1, mx, my);
        drawK3dBtn(ctx, bx + halfW + 6, cy + 118, halfW, bh, "Выход", -1, mx, my);

        ctx.drawString(this.font, "Custom Visual · 1.21.4", 12, this.height - 16, 0xFF5D6675, false);
        String user = this.minecraft != null ? this.minecraft.getUser().getName() : "Player";
        ctx.drawString(this.font, user, this.width - this.font.width(user) - 12, this.height - 16, 0xFFB8C0CC, false);

        if (accountModal) {
            ctx.fill(0, 0, this.width, this.height, 0xAA05070A);
            int mw = 210, mh = 86, mx0 = cx - mw / 2, my0 = this.height / 2 - mh / 2;
            GuiHelper.roundRect(ctx, mx0, my0, mw, mh, 8, 0xFF141A24);
            ctx.drawCenteredString(this.font, "Смена никнейма", cx, my0 + 10, 0xFFFFFFFF);
            GuiHelper.roundRect(ctx, mx0 + 14, my0 + 28, mw - 28, 20, 5, 0xFF1C2432);
            ctx.drawString(this.font, nickInput.isEmpty() ? "Введите новый ник..." : nickInput + "|", mx0 + 20, my0 + 34, nickInput.isEmpty() ? 0xFF6B768C : 0xFFFFFFFF, false);
            GuiHelper.roundRect(ctx, mx0 + 14, my0 + 55, 86, 20, 5, 0xFF569CD6);
            ctx.drawCenteredString(this.font, "Применить", mx0 + 57, my0 + 61, 0xFFFFFFFF);
            GuiHelper.roundRect(ctx, mx0 + mw - 100, my0 + 55, 86, 20, 5, 0xFF232B3A);
            ctx.drawCenteredString(this.font, "Отмена", mx0 + mw - 57, my0 + 61, 0xFFB8C0CC);
        }
    }

    private void drawK3dBtn(GuiGraphics ctx, int x, int y, int w, int h, String label, int iconType, int mx, int my) {
        boolean hov = !accountModal && mx >= x && mx < x + w && my >= y && my < y + h;
        GuiHelper.roundRect(ctx, x, y, w, h, 6, hov ? 0xFF1E2634 : 0xFF151B26);
        if (iconType != -1) drawBtnIcon(ctx, x + 12, y + 8, iconType, 0xFF569CD6);
        ctx.drawCenteredString(this.font, label, x + w / 2, y + (h - 8) / 2, hov ? 0xFFFFFFFF : 0xFFD5DCE6);
    }

    private void drawBtnIcon(GuiGraphics ctx, int x, int y, int type, int c) {
        if (type == 0) {
            ctx.fill(x + 2, y, x + 6, y + 1, c);
            ctx.fill(x, y + 2, x + 1, y + 6, c);
            ctx.fill(x + 7, y + 2, x + 8, y + 6, c);
            ctx.fill(x + 2, y + 7, x + 6, y + 8, c);
            ctx.fill(x + 3, y + 3, x + 5, y + 5, c);
        } else if (type == 1) {
            ctx.fill(x + 1, y + 1, x + 7, y + 2, c);
            ctx.fill(x + 2, y + 3, x + 6, y + 4, c);
            ctx.fill(x + 3, y + 5, x + 5, y + 7, c);
        } else if (type == 2) {
            ctx.fill(x + 2, y, x + 6, y + 3, c);
            ctx.fill(x + 1, y + 5, x + 7, y + 8, c);
        }
    }

    private void drawCrown(GuiGraphics ctx, int cx, int y, int c) {
        ctx.fill(cx - 11, y, cx - 9, y + 2, c);
        ctx.fill(cx - 1, y - 2, cx + 1, y, c);
        ctx.fill(cx + 9, y, cx + 11, y + 2, c);
        ctx.fill(cx - 10, y + 4, cx - 8, y + 13, c);
        ctx.fill(cx - 1, y + 2, cx + 1, y + 13, c);
        ctx.fill(cx + 8, y + 4, cx + 10, y + 13, c);
        ctx.fill(cx - 8, y + 7, cx - 6, y + 13, c);
        ctx.fill(cx - 6, y + 9, cx - 1, y + 13, c);
        ctx.fill(cx + 1, y + 9, cx + 6, y + 13, c);
        ctx.fill(cx + 6, y + 7, cx + 8, y + 13, c);
        ctx.fill(cx - 10, y + 14, cx + 10, y + 16, c);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (btn != 0) return false;
        int cx = this.width / 2;
        if (accountModal) {
            int mw = 210, mh = 86, mx0 = cx - mw / 2, my0 = this.height / 2 - mh / 2;
            if (hit(mx, my, mx0 + 14, my0 + 55, 86, 20)) { applyNewNick(); accountModal = false; return true; }
            if (hit(mx, my, mx0 + mw - 100, my0 + 55, 86, 20)) { accountModal = false; return true; }
            return true;
        }
        int cy = this.height / 2 - 48;
        int bw = 196, bh = 24, bx = cx - bw / 2, halfW = (bw - 6) / 2;
        if (hit(mx, my, bx, cy + 28, bw, bh)) { this.minecraft.setScreen(new SelectWorldScreen(this)); return true; }
        if (hit(mx, my, bx, cy + 58, bw, bh)) { this.minecraft.setScreen(new JoinMultiplayerScreen(this)); return true; }
        if (hit(mx, my, bx, cy + 88, bw, bh)) { accountModal = true; nickInput = ""; return true; }
        if (hit(mx, my, bx, cy + 118, halfW, bh)) { this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options)); return true; }
        if (hit(mx, my, bx + halfW + 6, cy + 118, halfW, bh)) { this.minecraft.stop(); return true; }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean charTyped(char chr, int mod) {
        if (accountModal && nickInput.length() != 16 && (Character.isLetterOrDigit(chr) || chr == '_')) {
            nickInput += chr;
            return true;
        }
        return super.charTyped(chr, mod);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mod) {
        if (accountModal) {
            if (key == GLFW.GLFW_KEY_BACKSPACE && !nickInput.isEmpty()) { nickInput = nickInput.substring(0, nickInput.length() - 1); return true; }
            if (key == GLFW.GLFW_KEY_ENTER) { applyNewNick(); accountModal = false; return true; }
            if (key == GLFW.GLFW_KEY_ESCAPE) { accountModal = false; return true; }
        }
        return super.keyPressed(key, scan, mod);
    }

    private void applyNewNick() {
        String clean = nickInput.trim();
        if (clean.length() != 0 && this.minecraft != null) {
            try {
                UUID offlineUuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + clean).getBytes(StandardCharsets.UTF_8));
                User newUser = new User(clean, offlineUuid, "", Optional.empty(), Optional.empty(), User.Type.LEGACY);
                for (Field f : this.minecraft.getClass().getDeclaredFields()) {
                    if (f.getType() == User.class) {
                        f.setAccessible(true);
                        f.set(this.minecraft, newUser);
                        break;
                    }
                }
            } catch (Exception ignored) {}
        }
    }

    private boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
