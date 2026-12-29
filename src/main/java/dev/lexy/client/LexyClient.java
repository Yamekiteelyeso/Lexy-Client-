package dev.lexy.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class LexyClient implements ClientModInitializer {
    public static final String MOD_ID="lexyclient";
    public static final LexyConfig CONFIG=new LexyConfig();
    private static KeyBinding openMenu;

    @Override public void onInitializeClient() {
        CONFIG.load();
        openMenu=KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lexyclient.open_menu",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_RIGHT_SHIFT,"category.lexyclient"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while(openMenu.wasPressed()) if(client.currentScreen==null) client.setScreen(new LexyScreen());
        });
        HudRenderCallback.EVENT.register((draw,tickDelta)->LexyHud.render(
                net.minecraft.client.MinecraftClient.getInstance(),draw,false));
    }
}
