package dev.lexy.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public final class LexyClient implements ClientModInitializer {
    public static final String MOD_ID = "lexyclient";
    public static final LexyConfig CONFIG = new LexyConfig();
    private static KeyBinding openMenu;

    @Override public void onInitializeClient() {
        CONFIG.load();
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lexyclient.open_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.lexyclient"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new LexyScreen());
            }
        });
        HudRenderCallback.EVENT.register((draw, tickDelta) -> renderHud(MinecraftClient.getInstance(), draw));
    }

    private static void renderHud(MinecraftClient client, net.minecraft.client.gui.DrawContext draw) {
        if (!CONFIG.hudEnabled || client.options.hudHidden || client.player == null) return;
        int x = CONFIG.hudX, y = CONFIG.hudY;
        String[] lines = new String[8];
        int count = 0;
        lines[count++] = "LEXY  /  HUD";
        lines[count++] = "FPS  " + client.getCurrentFps();
        if (CONFIG.showCoordinates) {
            var p = client.player.getPos();
            lines[count++] = String.format(java.util.Locale.ROOT, "XYZ  %.1f  %.1f  %.1f", p.x, p.y, p.z);
        }
        if (CONFIG.showDirection) lines[count++] = "FACING  " + direction(client.player.getYaw());
        if (CONFIG.showPing && client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) lines[count++] = "PING  " + entry.getLatency() + " ms";
        }
        if (CONFIG.showKeystrokes) {
            var o = client.options;
            lines[count++] = "KEYS  " + key(o.forwardKey) + key(o.leftKey) + key(o.backKey) + key(o.rightKey)
                    + (o.jumpKey.isPressed() ? "  SPACE" : "");
        }
        if (CONFIG.showArmor) {
            StringBuilder armor = new StringBuilder("ARMOR  ");
            for (ItemStack stack : client.player.getArmorItems()) {
                if (stack.isEmpty()) armor.append("--  ");
                else if (stack.isDamageable()) armor.append(Math.max(0, stack.getMaxDamage() - stack.getDamage())).append("  ");
                else armor.append("OK  ");
            }
            lines[count++] = armor.toString();
        }
        int width = 0;
        for (int i = 0; i < count; i++) width = Math.max(width, client.textRenderer.getWidth(lines[i]));
        int height = count * 12 + 8;
        draw.fill(x - 5, y - 4, x + width + 5, y + height, 0xB90A0D14);
        draw.fill(x - 5, y - 4, x + width + 5, y - 2, 0xFFFF4058);
        for (int i = 0; i < count; i++) {
            int color = i == 0 ? 0xFFFFFFFF : (i == 1 ? 0xFF65A9FF : 0xFFE0E7F2);
            draw.drawText(client.textRenderer, lines[i], x, y + i * 12, color, false);
        }
    }

    private static String key(KeyBinding binding) { return binding.isPressed() ? "■" : "·"; }
    private static String direction(float yaw) {
        String[] dirs = {"S", "SO", "O", "NO", "N", "NE", "E", "SE"};
        return dirs[Math.floorMod(Math.round(yaw / 45.0f), 8)];
    }
}
