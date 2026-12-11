package com.example.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public class CustomVisualClickGui extends Screen {
    private String selCat = "Visual", expMod = null, search = "", cfgIn = "", status = "";
    private boolean typingSearch = false, typingCfg = false;
    private final long openTime = System.currentTimeMillis();
    private long tabTime = System.currentTimeMillis();
    private final int[] accents = {0xFF5B8DEF, 0xFFF5A623, 0xFF2ECC71, 0xFFFF6B6B, 0xFF9B59B6, 0xFFD2B4DE};
    private final String[] cats = {"Combat", "Movement", "Player", "Visual", "Configs"};

    public CustomVisualClickGui() { super(Component.literal("custom visual")); }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x88080B12);
        int w = 560, h = 340, sx = (width - w) / 2, sy = (height - h) / 2 + 12;
        float op = GuiHelper.animProg(openTime), tp = GuiHelper.animProg(tabTime);

        ctx.pose().pushPose();
        GuiHelper.applyAnim(ctx, width / 2, sy - 20, op, 1);
        int px = (width - 148) / 2, py = sy - 32;
        GuiHelper.roundRect(ctx, px, py, 148, 24, 11, 0xEE131722);
        for (int i = 0; i != accents.length; i++) {
            if (VisualSystem.accentColor == accents[i]) GuiHelper.circle(ctx, px + 18 + i * 22, py + 12, 8, 0xFFFFFFFF);
            GuiHelper.circle(ctx, px + 18 + i * 22, py + 12, 6, accents[i]);
        }
        ctx.pose().popPose();

        int sw = 155;
        ctx.pose().pushPose();
        GuiHelper.applyAnim(ctx, sx + sw / 2, sy + h / 2, op, 0);
        GuiHelper.roundRect(ctx, sx, sy, sw, h, 12, 0xF2131722);
        GuiHelper.roundRect(ctx, sx + 10, sy + 10, 96, 22, 6, 0xFF1B2030);
        ctx.drawString(font, "♛ custom visual", sx + 15, sy + 17, VisualSystem.accentColor, true);
        GuiHelper.roundRect(ctx, sx + 110, sy + 10, 35, 22, 6, 0xFF1B2030);
        ctx.drawString(font, "1.21.4", sx + 113, sy + 17, 0xFF9AA5B8, true);
        ctx.drawString(font, "CATEGORIES", sx + 14, sy + 42, 0xFF5A657D, true);

        int cy = sy + 56;
        for (String c : cats) {
            boolean act = c.equals(selCat);
            if (act) {
                GuiHelper.roundRect(ctx, sx + 8, cy, sw - 16, 22, 7, 0xFF1E2536);
                GuiHelper.roundRect(ctx, sx + 10, cy + 4, 3, 14, 1, VisualSystem.accentColor);
            }
            ctx.drawString(font, c, sx + 20, cy + 7, act ? 0xFFFFFFFF : 0xFF8C96AA, true);
            cy += 26;
        }
        GuiHelper.roundRect(ctx, sx + 10, sy + h - 72, sw - 20, 22, 7, 0xFF1B2030);
        ctx.drawString(font, search.isEmpty() ? "Search..." : search, sx + 17, sy + h - 65, search.isEmpty() ? 0xFF5A657D : 0xFFFFFFFF, true);
        GuiHelper.roundRect(ctx, sx + 10, sy + h - 42, sw - 20, 32, 8, 0xFF181D2B);
        ctx.drawString(font, minecraft != null ? minecraft.getUser().getName() : "Player", sx + 16, sy + h - 37, 0xFFFFFFFF, true);
        ctx.drawString(font, "Custom Visual Free", sx + 16, sy + h - 26, 0xFF7B869C, true);
        GuiHelper.roundRect(ctx, sx + 16, sy + h - 16, sw - 32, 2, 1, VisualSystem.accentColor);
        ctx.pose().popPose();

        int mxX = sx + sw + 8, mw = w - sw - 8;
        ctx.pose().pushPose();
        GuiHelper.applyAnim(ctx, mxX + mw / 2, sy + h / 2, op, 2);
        GuiHelper.roundRect(ctx, mxX, sy, mw, h, 12, 0xF2131722);
        ctx.drawString(font, "♛ custom visual / Categories / " + selCat, mxX + 14, sy + 14, 0xFF8C96AA, true);
        ctx.pose().popPose();

        if (selCat.equals("Configs")) {
            ctx.pose().pushPose();
            GuiHelper.applyAnim(ctx, mxX + mw / 2, sy + h / 2, tp, 3);
            int bx = mxX + 14, by = sy + 38, iw = mw - 95;
            GuiHelper.roundRect(ctx, bx, by, iw, 24, 7, 0xFF1B2030);
            ctx.drawString(font, cfgIn.isEmpty() ? (typingCfg ? "|" : "Имя конфига...") : cfgIn, bx + 10, by + 8, cfgIn.isEmpty() ? 0xFF6B768C : 0xFFFFFFFF, true);
            GuiHelper.roundRect(ctx, bx + iw + 8, by, 60, 24, 7, VisualSystem.accentColor);
            ctx.drawString(font, "Save", bx + iw + 26, by + 8, 0xFFFFFFFF, true);
            ctx.drawString(font, status.isEmpty() ? "Чат: .cfg save имя | .cfg load имя" : status, bx, by + 30, 0xFF8C96AA, true);
            int ly = by + 48;
            for (String cfg : VisualSystem.getConfigList()) {
                GuiHelper.roundRect(ctx, bx, ly, mw - 28, 26, 7, 0xFF1B2030);
                ctx.drawString(font, cfg + ".cfg", bx + 10, ly + 9, 0xFFFFFFFF, true);
                GuiHelper.roundRect(ctx, mxX + mw - 104, ly + 4, 42, 18, 5, 0xFF283655);
                ctx.drawString(font, "Load", mxX + mw - 94, ly + 9, VisualSystem.accentColor, true);
                GuiHelper.roundRect(ctx, mxX + mw - 56, ly + 4, 34, 18, 5, 0xFF3B2228);
                ctx.drawString(font, "Del", mxX + mw - 47, ly + 9, 0xFFFF6B6B, true);
                ly += 32;
            }
            ctx.pose().popPose();
            return;
        }

        List<VisualSystem.VisualModule> vis = new ArrayList<>();
        for (VisualSystem.VisualModule m : VisualSystem.MODULES.values()) {
            if ((search.isEmpty() ? m.category.equalsIgnoreCase(selCat) : true) && (search.isEmpty() || m.name.toLowerCase().contains(search.toLowerCase()))) vis.add(m);
        }

        int cw = (mw - 36) / 2, y0 = sy + 38, y1 = sy + 38;
        for (int i = 0; i != vis.size(); i++) {
            VisualSystem.VisualModule m = vis.get(i);
            int col = i % 2, cx = mxX + 14 + col * (cw + 8), cardY = (col == 0) ? y0 : y1;
            boolean exp = m.name.equals(expMod);
            int ch = exp ? (56 + (m.extraName != null ? 20 : 0) + (m.modes != null && m.modes.length != 0 ? 20 : 0)) : 28;

            ctx.pose().pushPose();
            GuiHelper.applyAnim(ctx, cx + cw / 2, cardY + ch / 2, tp, i + 4);
            GuiHelper.roundRect(ctx, cx, cardY, cw, ch, 8, 0xFF1B2030);
            ctx.drawString(font, m.name, cx + 10, cardY + 10, m.enabled ? m.color : 0xFFD0D7E5, true);
            GuiHelper.roundRect(ctx, cx + cw - 44, cardY + 8, 24, 12, 6, m.enabled ? 0xFF283655 : 0xFF252B3B);
            GuiHelper.circle(ctx, m.enabled ? cx + cw - 26 : cx + cw - 38, cardY + 14, 4, m.enabled ? m.color : 0xFF6B768C);
            ctx.drawString(font, exp ? "⌃" : "⌄", cx + cw - 13, cardY + 9, 0xFF7B869C, true);

            if (exp) {
                int oy = cardY + 34;
                ctx.drawString(font, "Цвет:", cx + 10, oy, 0xFF8C96AA, true);
                for (int c = 0; c != accents.length; c++) {
                    if (m.color == accents[c]) GuiHelper.circle(ctx, cx + 46 + c * 18, oy + 4, 6, 0xFFFFFFFF);
                    GuiHelper.circle(ctx, cx + 46 + c * 18, oy + 4, 4, accents[c]);
                }
                if (m.extraName != null) {
                    oy += 20;
                    ctx.drawString(font, m.extraName, cx + 10, oy, 0xFFBCC5D6, true);
                    GuiHelper.roundRect(ctx, cx + cw - 30, oy - 1, 20, 10, 5, m.extraToggle ? m.color : 0xFF252B3B);
                    GuiHelper.circle(ctx, m.extraToggle ? cx + cw - 15 : cx + cw - 25, oy + 4, 3, 0xFFFFFFFF);
                }
                if (m.modes != null && m.modes.length != 0) {
                    oy += 20;
                    ctx.drawString(font, "Тип:", cx + 10, oy, 0xFFBCC5D6, true);
                    String mt = m.getCurrentMode();
                    int tw = font.width(mt);
                    GuiHelper.roundRect(ctx, cx + cw - tw - 18, oy - 2, tw + 10, 13, 4, 0xFF252B3B);
                    ctx.drawString(font, mt, cx + cw - tw - 13, oy, m.color, true);
                }
            }
            ctx.pose().popPose();
            if (col == 0) y0 += ch + 6; else y1 += ch + 6;
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        int w = 560, h = 340, sx = (width - w) / 2, sy = (height - h) / 2 + 12;
        int px = (width - 148) / 2, py = sy - 32;
        for (int i = 0; i != accents.length; i++) {
            if (Math.hypot(mx - (px + 18 + i * 22), my - (py + 12)) < 9) { VisualSystem.accentColor = accents[i]; return true; }
        }
        int sw = 155, cy = sy + 56;
        for (String c : cats) {
            if (mx >= sx + 8 && mx < sx + sw - 7 && my >= cy && my < cy + 23) { selCat = c; expMod = null; typingCfg = false; tabTime = System.currentTimeMillis(); return true; }
            cy += 26;
        }
        typingSearch = (mx >= sx + 10 && mx < sx + sw - 9 && my >= sy + h - 72 && my < sy + h - 49);
        if (typingSearch) typingCfg = false;

        int mxX = sx + sw + 8, mw = w - sw - 8;
        if (selCat.equals("Configs")) {
            int bx = mxX + 14, by = sy + 38, iw = mw - 95;
            typingCfg = (mx >= bx && mx < bx + iw + 1 && my >= by && my < by + 25);
            if (typingCfg) typingSearch = false;
            if (mx >= bx + iw + 8 && mx < bx + iw + 69 && my >= by && my < by + 25) {
                String n = cfgIn.isEmpty() ? "default" : cfgIn;
                if (VisualSystem.saveConfig(n)) { status = "Сохранено: " + n; cfgIn = ""; }
                return true;
            }
            int ly = by + 48;
            for (String cfg : VisualSystem.getConfigList()) {
                if (my >= ly + 4 && my < ly + 23) {
                    if (mx >= mxX + mw - 104 && mx < mxX + mw - 61) { if (VisualSystem.loadConfig(cfg)) status = "Загружен: " + cfg; return true; }
                    if (mx >= mxX + mw - 56 && mx < mxX + mw - 21) { if (VisualSystem.deleteConfig(cfg)) status = "Удален: " + cfg; return true; }
                }
                ly += 32;
            }
            return super.mouseClicked(mx, my, btn);
        }

        List<VisualSystem.VisualModule> vis = new ArrayList<>();
        for (VisualSystem.VisualModule m : VisualSystem.MODULES.values()) {
            if ((search.isEmpty() ? m.category.equalsIgnoreCase(selCat) : true) && (search.isEmpty() || m.name.toLowerCase().contains(search.toLowerCase()))) vis.add(m);
        }
        int cw = (mw - 36) / 2, y0 = sy + 38, y1 = sy + 38;
        for (int i = 0; i != vis.size(); i++) {
            VisualSystem.VisualModule m = vis.get(i);
            int col = i % 2, cx = mxX + 14 + col * (cw + 8), cardY = (col == 0) ? y0 : y1;
            boolean exp = m.name.equals(expMod);
            int ch = exp ? (56 + (m.extraName != null ? 20 : 0) + (m.modes != null && m.modes.length != 0 ? 20 : 0)) : 28;
            if (mx >= cx && mx < cx + cw + 1 && my >= cardY && my < cardY + ch + 1) {
                if (my < cardY + 29) {
                    if (mx >= cx + cw - 44 && mx < cx + cw - 15) m.enabled = !m.enabled;
                    else if (btn == 0) expMod = exp ? null : m.name;
                } else if (exp) {
                    int oy = cardY + 34;
                    for (int c = 0; c != accents.length; c++) {
                        if (Math.hypot(mx - (cx + 46 + c * 18), my - (oy + 4)) < 8) { m.color = accents[c]; return true; }
                    }
                    if (m.extraName != null) { oy += 20; if (my >= oy - 4 && my < oy + 13) { m.extraToggle = !m.extraToggle; return true; } }
                    if (m.modes != null && m.modes.length != 0) { oy += 20; if (my >= oy - 4 && my < oy + 13) { m.nextMode(); return true; } }
                }
                return true;
            }
            if (col == 0) y0 += ch + 6; else y1 += ch + 6;
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean charTyped(char chr, int mod) {
        if (typingSearch) { search += chr; return true; }
        if (typingCfg && (Character.isLetterOrDigit(chr) || chr == '_' || chr == '-')) { cfgIn += chr; return true; }
        return super.charTyped(chr, mod);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mod) {
        if (typingSearch && key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) { search = search.substring(0, search.length() - 1); return true; }
        if (typingCfg && key == GLFW.GLFW_KEY_BACKSPACE && !cfgIn.isEmpty()) { cfgIn = cfgIn.substring(0, cfgIn.length() - 1); return true; }
        return super.keyPressed(key, scan, mod);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    public static void roundRect(GuiGraphics ctx, int x, int y, int w, int h, int r, int c) { GuiHelper.roundRect(ctx, x, y, w, h, r, c); }
    public static void circle(GuiGraphics ctx, int cx, int cy, int r, int c) { GuiHelper.circle(ctx, cx, cy, r, c); }
}
