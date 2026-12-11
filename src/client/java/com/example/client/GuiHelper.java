package com.example.client;

import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;

public class GuiHelper {
    public static float animProg(long st) {
        VisualSystem.VisualModule a = VisualSystem.getModule("Animations");
        if (a == null || !a.enabled) return 1.0f;
        float t = Math.min(1.0f, (System.currentTimeMillis() - st) / 260.0f);
        return 1.0f - (float) Math.pow(1.0f - t, 3.0f);
    }

    public static void applyAnim(GuiGraphics ctx, int cx, int cy, float p, int idx) {
        VisualSystem.VisualModule a = VisualSystem.getModule("Animations");
        if (a == null || !a.enabled || p >= 1.0f) return;
        float inv = 1.0f - p;
        if (a.getCurrentMode().equals("Разбивания")) {
            ctx.pose().translate(cx + ((idx % 3) - 1) * 45.0f * inv, cy + (((idx / 2) % 3) - 1) * 35.0f * inv, 0);
            ctx.pose().mulPose(Axis.ZP.rotationDegrees(((idx % 2 == 0) ? 14.0f : -14.0f) * inv));
            ctx.pose().scale(0.8f + 0.2f * p, 0.8f + 0.2f * p, 1.0f);
            ctx.pose().translate(-cx, -cy, 0);
        } else {
            ctx.pose().translate(cx, cy, 0);
            ctx.pose().scale(0.9f + 0.1f * p, 0.9f + 0.1f * p, 1.0f);
            ctx.pose().translate(-cx, -cy, 0);
        }
    }

    public static void roundRect(GuiGraphics ctx, int x, int y, int w, int h, int r, int c) {
        r = Math.min(r, Math.min(w / 2, h / 2));
        ctx.fill(x + r, y, x + w - r, y + h, c);
        ctx.fill(x, y + r, x + r, y + h - r, c);
        ctx.fill(x + w - r, y + r, x + w, y + h - r, c);
        qCircle(ctx, x + r, y + r, r, 0, c);
        qCircle(ctx, x + w - r - 1, y + r, r, 1, c);
        qCircle(ctx, x + r, y + h - r - 1, r, 2, c);
        qCircle(ctx, x + w - r - 1, y + h - r - 1, r, 3, c);
    }

    private static void qCircle(GuiGraphics ctx, int cx, int cy, int r, int q, int c) {
        for (int dy = 0; dy != r + 1; dy++) {
            int dx = (int) Math.round(Math.sqrt(r * r - dy * dy));
            if (q == 0) ctx.fill(cx - dx, cy - dy, cx + 1, cy - dy + 1, c);
            if (q == 1) ctx.fill(cx, cy - dy, cx + dx + 1, cy - dy + 1, c);
            if (q == 2) ctx.fill(cx - dx, cy + dy, cx + 1, cy + dy + 1, c);
            if (q == 3) ctx.fill(cx, cy + dy, cx + dx + 1, cy + dy + 1, c);
        }
    }

    public static void circle(GuiGraphics ctx, int cx, int cy, int r, int c) {
        for (int dy = -r; dy != r + 1; dy++) {
            int dx = (int) Math.round(Math.sqrt(r * r - dy * dy));
            ctx.fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, c);
        }
    }
}
