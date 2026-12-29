package dev.lexy.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class LexyScreen extends Screen {
    private int left, top;
    public LexyScreen() { super(Text.literal("Lexy Client")); }

    @Override protected void init() {
        left = (width - 340) / 2; top = (height - 250) / 2;
        int bx = left + 190, by = top + 66;
        addToggle(bx, by, "HUD", () -> LexyClient.CONFIG.hudEnabled, v -> LexyClient.CONFIG.hudEnabled = v);
        addToggle(bx, by + 25, "Coordinates", () -> LexyClient.CONFIG.showCoordinates, v -> LexyClient.CONFIG.showCoordinates = v);
        addToggle(bx, by + 50, "Direction", () -> LexyClient.CONFIG.showDirection, v -> LexyClient.CONFIG.showDirection = v);
        addToggle(bx, by + 75, "Ping", () -> LexyClient.CONFIG.showPing, v -> LexyClient.CONFIG.showPing = v);
        addToggle(bx, by + 100, "Keystrokes", () -> LexyClient.CONFIG.showKeystrokes, v -> LexyClient.CONFIG.showKeystrokes = v);
        addToggle(bx, by + 125, "Armor status", () -> LexyClient.CONFIG.showArmor, v -> LexyClient.CONFIG.showArmor = v);
        addDrawableChild(ButtonWidget.builder(Text.literal("Move HUD"), b -> {
            LexyClient.CONFIG.hudX = (LexyClient.CONFIG.hudX + 20) % Math.max(1, width - 160);
            LexyClient.CONFIG.save();
        }).dimensions(bx, by + 155, 132, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset HUD"), b -> {
            LexyClient.CONFIG.hudX = 8; LexyClient.CONFIG.hudY = 8; LexyClient.CONFIG.save();
        }).dimensions(bx, by + 180, 132, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(bx, by + 205, 132, 20).build());
    }

    private void addToggle(int x, int y, String name, java.util.function.BooleanSupplier getter,
                           java.util.function.Consumer<Boolean> setter) {
        ButtonWidget button = ButtonWidget.builder(label(name, getter.getAsBoolean()), b -> {
            setter.accept(!getter.getAsBoolean());
            LexyClient.CONFIG.save();
            b.setMessage(label(name, getter.getAsBoolean()));
        }).dimensions(x, y, 132, 20).build();
        addDrawableChild(button);
    }
    private static Text label(String name, boolean enabled) {
        return Text.literal(name + "  " + (enabled ? "ON" : "OFF"));
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.fillGradient(left, top, left + 340, top + 250, 0xF20A0D14, 0xF20D1421);
        context.fill(left, top, left + 340, top + 3, 0xFFFF4058);
        context.fill(left + 170, top, left + 340, top + 3, 0xFF4B9BFF);
        context.drawText(textRenderer, "LEXY CLIENT", left + 18, top + 18, 0xFFFFFFFF, false);
        context.drawText(textRenderer, "PVP UTILITY  /  HUD SETTINGS", left + 18, top + 34, 0xFF7EAFFF, false);
        context.fill(left + 18, top + 65, left + 165, top + 220, 0xB9161C29);
        context.drawText(textRenderer, "HUD MODULES", left + 29, top + 79, 0xFFFF5268, false);
        context.drawText(textRenderer, "Live session data", left + 29, top + 104, 0xFFE2E8F2, false);
        context.drawText(textRenderer, "Right Shift  /  Menu", left + 29, top + 121, 0xFF9BA8BB, false);
        context.drawText(textRenderer, "Settings save automatically", left + 29, top + 158, 0xFF9BA8BB, false);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override public boolean shouldPause() { return false; }
}
