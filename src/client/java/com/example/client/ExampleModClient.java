package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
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

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ExampleModClient implements ClientModInitializer {
    public static int accentColor = 0xFF5B8DEF;
    private static KeyMapping openGuiKey;
    private static final Random RANDOM = new Random();

    private static LivingEntity lastTarget = null;
    private static long lastAttackTime = 0;
    private static boolean wasOnGround = true;
    private static final List<Vec3> trailPoints = new ArrayList<>();

    // Папка хранения конфигов: .minecraft/config/customvisual/
    private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir().resolve("customvisual");

    public static class VisualModule {
        public String name;
        public String category;
        public boolean enabled;
        public int color;
        public boolean extraToggle;
        public String extraName;
        public String[] modes;
        public int modeIndex = 0;

        public VisualModule(String name, String category, boolean enabled, int color, String extraName, boolean extraToggle, String... modes) {
            this.name = name;
            this.category = category;
            this.enabled = enabled;
            this.color = color;
            this.extraName = extraName;
            this.extraToggle = extraToggle;
            this.modes = modes;
        }

        public String getCurrentMode() {
            return (modes != null && modes.length > 0) ? modes[modeIndex] : "";
        }

        public void nextMode() {
            if (modes != null && modes.length > 0) {
                modeIndex = (modeIndex + 1) % modes.length;
            }
        }
    }

    public static final Map<String, VisualModule> MODULES = new LinkedHashMap<>();

    static {
        MODULES.put("AutoSprint", new VisualModule("AutoSprint", "Movement", true, 0xFF5B8DEF, null, false));

        MODULES.put("Watermark", new VisualModule("Watermark", "Visual", true, 0xFF5B8DEF, null, false));
        MODULES.put("TargetHUD", new VisualModule("TargetHUD", "Visual", true, 0xFF5B8DEF, null, false));
        MODULES.put("Keystrokes", new VisualModule("Keystrokes", "Visual", true, 0xFF5B8DEF, null, false));
        MODULES.put("JumpCircles", new VisualModule("JumpCircles", "Visual", true, 0xFF5B8DEF, null, false));
        MODULES.put("HitParticles", new VisualModule("HitParticles", "Visual", true, 0xFF5B8DEF, null, false));
        MODULES.put("WorldVisuals", new VisualModule("WorldVisuals", "Visual", true, 0xFF5B8DEF, null, false));
        MODULES.put("Custom World", new VisualModule("Custom World", "Visual", true, 0xFF9B59B6, "Частицы", true, "Звезды", "Снежинки", "Искры"));
    }

    public static VisualModule getModule(String name) {
        return MODULES.get(name);
    }

    // ==========================================
    // СИСТЕМА СОХРАНЕНИЯ И ЗАГРУЗКИ КОНФИГОВ
    // ==========================================
    public static boolean saveConfig(String name) {
        try {
            String cleanName = name.trim().replaceAll("[^a-zA-Z0-9_-]", "");
            if (cleanName.isEmpty()) cleanName = "default";
            Files.createDirectories(CONFIG_DIR);
            Path file = CONFIG_DIR.resolve(cleanName + ".cfg");

            List<String> lines = new ArrayList<>();
            lines.add("accent=" + accentColor);
            for (VisualModule mod : MODULES.values()) {
                lines.add(mod.name + "=" + mod.enabled + ";" + mod.color + ";" + mod.extraToggle + ";" + mod.modeIndex);
            }
            Files.write(file, lines, StandardCharsets.UTF_8);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean loadConfig(String name) {
        try {
            String cleanName = name.trim().replaceAll("[^a-zA-Z0-9_-]", "");
            if (cleanName.isEmpty()) cleanName = "default";
            Path file = CONFIG_DIR.resolve(cleanName + ".cfg");
            if (!Files.exists(file)) return false;

            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (!line.contains("=")) continue;
                String[] parts = line.split("=", 2);
                String key = parts[0];
                String val = parts[1];

                if (key.equals("accent")) {
                    accentColor = Integer.parseInt(val);
                } else if (MODULES.containsKey(key)) {
                    VisualModule mod = MODULES.get(key);
                    String[] data = val.split(";");
                    if (data.length >= 4) {
                        mod.enabled = Boolean.parseBoolean(data[0]);
                        mod.color = Integer.parseInt(data[1]);
                        mod.extraToggle = Boolean.parseBoolean(data[2]);
                        mod.modeIndex = Integer.parseInt(data[3]);
                    }
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean deleteConfig(String name) {
        try {
            Path file = CONFIG_DIR.resolve(name + ".cfg");
            return Files.deleteIfExists(file);
        } catch (Exception e) {
            return false;
        }
    }

    public static List<String> getConfigList() {
        List<String> list = new ArrayList<>();
        try {
            Files.createDirectories(CONFIG_DIR);
            File[] files = CONFIG_DIR.toFile().listFiles((dir, n) -> n.endsWith(".cfg"));
            if (files != null) {
                for (File f : files) {
                    list.add(f.getName().replace(".cfg", ""));
                }
            }
        } catch (Exception ignored) {}
        return list;
    }

    private static void sendChatFeedback(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("§b[custom visual] §f" + text), false);
        }
    }

    @Override
    public void onInitializeClient() {
        // Попытка загрузить default.cfg при запуске
        loadConfig("default");

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.customvisual.gui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.customvisual"
        ));

        // Обработка чат-команд .cfg / .config
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            String msg = message.trim();
            if (msg.startsWith(".cfg") || msg.startsWith(".config")) {
                String[] args = msg.split("\\s+");
                if (args.length >= 2) {
                    String action = args[1].toLowerCase();
                    String cfgName = args.length >= 3 ? args[2] : "default";

                    if (action.equals("save")) {
                        if (saveConfig(cfgName)) {
                            sendChatFeedback("Конфиг §a" + cfgName + " §fуспешно сохранен!");
                        } else {
                            sendChatFeedback("§cОшибка при сохранении конфига.");
                        }
                        return false;
                    } else if (action.equals("load")) {
                        if (loadConfig(cfgName)) {
                            sendChatFeedback("Конфиг §a" + cfgName + " §fзагружен!");
                        } else {
                            sendChatFeedback("§cКонфиг " + cfgName + " не найден.");
                        }
                        return false;
                    } else if (action.equals("list")) {
                        List<String> cfgs = getConfigList();
                        sendChatFeedback("Доступные конфиги: §e" + (cfgs.isEmpty() ? "пусто" : String.join(", ", cfgs)));
                        return false;
                    }
                }
                sendChatFeedback("Использование: §e.cfg save <имя> §fили §e.cfg load <имя>");
                return false; // Блокируем отправку команды на сервер
            }
            return true;
        });

        // Удары (TargetHUD + HitParticles)
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide && entity instanceof LivingEntity living) {
                lastTarget = living;
                lastAttackTime = System.currentTimeMillis();

                VisualModule hitMod = getModule("HitParticles");
                if (hitMod != null && hitMod.enabled) {
                    for (int i = 0; i  {
            while (openGuiKey.consumeClick()) {
