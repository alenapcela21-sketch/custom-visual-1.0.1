package com.example.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ExampleModClient implements ClientModInitializer {
    public static boolean autoSprintEnabled = true;
    public static int accentColor = 0xFF5B8DEF;
    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.k3d.gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.k3d"
        ));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                client.setScreen(new K3dTitleScreen());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                client.setScreen(new K3dClickGui());
            }
            if (autoSprintEnabled && client.player != null) {
                if (client.options.forwardKey.isPressed()
                        && !client.player.isSneaking()
                        && !client.player.horizontalCollision
                        && client.player.getHungerManager().getFoodLevel() > 6) {
                    client.player.setSprinting(true);
                }
            }
        });
    }

    public static class K3dClickGui extends Screen {
        private String selectedCategory = "Movement";
        private String searchQuery = "";
        private boolean searching = false;
        private final int[] accents = {0xFF5B8DEF, 0xFFF5A623, 0xFF2ECC71, 0xFFFF6B6B, 0xFF9B59B6, 0xFFD2B4DE};
        private final String[] categories = {"Combat", "Movement", "Player", "Render", "Misc"};

        public K3dClickGui() {
            super(Text.literal("k3d"));
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            ctx.fill(0, 0, this.width, this.height, 0x88080B12);

            int totalW = 540, totalH = 330;
            int startX = (this.width - totalW) / 2;
            int startY = (this.height - totalH) / 2 + 12;

            int paletteW = 136, paletteH = 22;
            int paletteX = (this.width - paletteW) / 2;
            int paletteY = startY - 30;
            ctx.fill(paletteX, paletteY, paletteX + paletteW, paletteY + paletteH, 0xEE131722);
            drawBorder(ctx, paletteX, paletteY, paletteW, paletteH, 0xFF232A3B);

            for (int i = 0; i < accents.length; i++) {
                int cx = paletteX + 10 + i * 20;
                int cy = paletteY + 5;
                if (accentColor == accents[i]) {
                    ctx.fill(cx - 2, cy - 2, cx + 14, cy + 14, 0xFFFFFFFF);
                }
                ctx.fill(cx, cy, cx + 12, cy + 12, accents[i]);
            }

            int sideW = 145;
            ctx.fill(startX, startY, startX + sideW, startY + totalH, 0xF2131722);
            drawBorder(ctx, startX, startY, sideW, totalH, 0xFF232A3B);

            ctx.fill(startX + 10, startY + 10, startX + 95, startY + 28, 0xFF1B2030);
            ctx.drawTextWithShadow(textRenderer, "♛ k3d", startX + 16, startY + 15, accentColor);
            ctx.fill(startX + 100, startY + 10, startX + 135, startY + 28, 0xFF1B2030);
            ctx.drawTextWithShadow(textRenderer, "1.21.4", startX + 104, startY + 15, 0xFF9AA5B8);

            ctx.drawTextWithShadow(textRenderer, "VISUALS", startX + 12, startY + 40, 0xFF5A657D);

            int catY = startY + 55;
            for (String cat : categories) {
                boolean active = cat.equals(selectedCategory);
                if (active) {
                    ctx.fill(startX + 8, catY, startX + sideW - 8, catY + 22, 0xFF1E2536);
                    ctx.fill(startX + 4, catY + 3, startX + 6, catY + 19, accentColor);
                }
                ctx.drawTextWithShadow(textRenderer, cat, startX + 18, catY + 7, active ? 0xFFFFFFFF : 0xFF8C96AA);
                catY += 26;
            }

            int searchY = startY + totalH - 68;
            ctx.fill(startX + 10, searchY, startX + sideW - 10, searchY + 20, 0xFF1B2030);
            drawBorder(ctx, startX + 10, searchY, sideW - 20, 20, searching ? accentColor : 0xFF262E42);
            ctx.drawTextWithShadow(textRenderer, searchQuery.isEmpty() ? "Search" : searchQuery, startX + 16, searchY + 6, searchQuery.isEmpty() ? 0xFF5A657D : 0xFFFFFFFF);

            int profY = startY + totalH - 40;
            ctx.fill(startX + 10, profY, startX + sideW - 10, profY + 30, 0xFF181D2B);
            String username = client != null && client.getSession() != null ? client.getSession().getUsername() : "Player";
            ctx.drawTextWithShadow(textRenderer, username, startX + 16, profY + 5, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, "Subscription Free", startX + 16, profY + 16, 0xFF7B869C);
            ctx.fill(startX + 16, profY + 26, startX + sideW - 16, profY + 28, accentColor);

            int mainX = startX + sideW + 8;
            int mainW = totalW - sideW - 8;
            ctx.fill(mainX, startY, mainX + mainW, startY + totalH, 0xF2131722);
            drawBorder(ctx, mainX, startY, mainW, totalH, 0xFF232A3B);

            ctx.drawTextWithShadow(textRenderer, "♛ k3d  /  Categories  /  " + selectedCategory, mainX + 14, startY + 14, 0xFF8C96AA);

            if (selectedCategory.equals("Movement") && "autosprint".contains(searchQuery.toLowerCase())) {
                int cardX = mainX + 14, cardY = startY + 36;
                int cardW = (mainW - 36) / 2, cardH = 26;

                ctx.fill(cardX, cardY, cardX + cardW, cardY + cardH, 0xFF1B2030);
                drawBorder(ctx, cardX, cardY, cardW, cardH, 0xFF262E42);
                ctx.drawTextWithShadow(textRenderer, "AutoSprint", cardX + 10, cardY + 9, autoSprintEnabled ? accentColor : 0xFFD0D7E5);

                int swW = 22, swH = 10;
                int swX = cardX + cardW - swW - 10, swY = cardY + 8;
                ctx.fill(swX, swY, swX + swW, swY + swH, autoSprintEnabled ? 0xFF283655 : 0xFF252B3B);
                int knobX = autoSprintEnabled ? swX + swW - 9 : swX + 1;
                ctx.fill(knobX, swY + 1, knobX + 8, swY + 9, autoSprintEnabled ? accentColor : 0xFF6B768C);
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int totalW = 540, totalH = 330;
            int startX = (this.width - totalW) / 2;
            int startY = (this.height - totalH) / 2 + 12;

            int paletteX = (this.width - 136) / 2;
            int paletteY = startY - 30;
            for (int i = 0; i < accents.length; i++) {
                int cx = paletteX + 10 + i * 20, cy = paletteY + 5;
                if (mouseX >= cx && mouseX <= cx + 12 && mouseY >= cy && mouseY <= cy + 12) {
                    accentColor = accents[i];
                    return true;
                }
            }

            int sideW = 145, catY = startY + 55;
            for (String cat : categories) {
                if (mouseX >= startX + 8 && mouseX <= startX + sideW - 8 && mouseY >= catY && mouseY <= catY + 22) {
                    selectedCategory = cat;
                    return true;
                }
                catY += 26;
            }

            int searchY = startY + totalH - 68;
            searching = (mouseX >= startX + 10 && mouseX <= startX + sideW - 10 && mouseY >= searchY && mouseY <= searchY + 20);

            int mainX = startX + sideW + 8, mainW = totalW - sideW - 8;
            int cardX = mainX + 14, cardY = startY + 36, cardW = (mainW - 36) / 2;
            if (selectedCategory.equals("Movement") && mouseX >= cardX && mouseX <= cardX + cardW && mouseY >= cardY && mouseY <= cardY + 26) {
                autoSprintEnabled = !autoSprintEnabled;
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean charTyped(char chr, int modifiers) {
            if (searching) {
                searchQuery += chr;
                return true;
            }
            return super.charTyped(chr, modifiers);
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (searching && keyCode == 259 && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        private void drawBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
            ctx.fill(x, y, x + w, y + 1, color);
            ctx.fill(x, y + h - 1, x + w, y + h, color);
            ctx.fill(x, y, x + 1, y + h, color);
            ctx.fill(x + w - 1, y, x + w, y + h, color);
        }

        @Override        private boolean over(double mx, double my, int x, int y, int w, int h) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }
    }
}

        public boolean shouldPause() {
            return false;
        }
    }

    public static class K3dTitleScreen extends Screen {
        public K3dTitleScreen() {
            super(Text.literal("K3D Visuals"));
        }

        @Override
