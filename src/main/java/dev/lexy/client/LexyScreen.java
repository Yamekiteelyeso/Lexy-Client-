package dev.lexy.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class LexyScreen extends Screen {
    private int left, top;
    public LexyScreen() { super(Text.literal("Lexy Client")); }
    @Override protected void init() {
        left = (width - 310) / 2; top = (height - 210) / 2;
        int bx = left + 174, by = top + 76;
        addDrawableChild(ButtonWidget.builder(Text.literal("HUD  " + (LexyClient.CONFIG.hudEnabled ? "ON" : "OFF")), b -> {
            LexyClient.CONFIG.hudEnabled = !LexyClient.CONFIG.hudEnabled;
            LexyClient.CONFIG.save(); b.setMessage(Text.literal("HUD  " + (LexyClient.CONFIG.hudEnabled ? "ON" : "OFF")));
        }).dimensions(bx, by, 112, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Move HUD"), b -> {
            LexyClient.CONFIG.hudX = (LexyClient.CONFIG.hudX + 20) % Math.max(1, width - 125);
            LexyClient.CONFIG.save();
        }).dimensions(bx, by + 27, 112, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset HUD"), b -> {
            LexyClient.CONFIG.hudX = 8; LexyClient.CONFIG.hudY = 8; LexyClient.CONFIG.save();
        }).dimensions(bx, by + 54, 112, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close()).dimensions(bx, by + 92, 112, 20).build());
    }
    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.fillGradient(left, top, left + 310, top + 210, 0xF20A0D14, 0xF20D1421);
        context.fill(left, top, left + 310, top + 3, 0xFFFF4058);
        context.fill(left + 155, top, left + 310, top + 3, 0xFF4B9BFF);
        context.drawText(textRenderer, "LEXY CLIENT", left + 18, top + 18, 0xFFFFFFFF, false);
        context.drawText(textRenderer, "PVP UTILITY  /  PERSONALIZATION", left + 18, top + 34, 0xFF7EAFFF, false);
        context.fill(left + 18, top + 65, left + 150, top + 180, 0xB9161C29);
        context.drawText(textRenderer, "YOUR SESSION", left + 29, top + 79, 0xFFFF5268, false);
        context.drawText(textRenderer, "Fabric 1.20.1", left + 29, top + 102, 0xFFE2E8F2, false);
        context.drawText(textRenderer, "Right Shift  /  Menu", left + 29, top + 119, 0xFF9BA8BB, false);
        context.drawText(textRenderer, "Functional starter modules", left + 29, top + 150, 0xFF9BA8BB, false);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override public boolean shouldPause() { return false; }
}
