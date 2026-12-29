package dev.lexy.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class LexyScreen extends Screen {
    private int left, top;
    private int page = 0;

    public LexyScreen() { super(Text.literal("Lexy Client")); }

    @Override protected void init() {
        left=(width-500)/2; top=(height-340)/2;
        int sx=left+14, sy=top+82;
        addDrawableChild(ButtonWidget.builder(Text.literal("Overview"),b->{page=0;clearAndInit();})
            .dimensions(sx,sy,104,24).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("HUD & Widgets"),b->{page=1;clearAndInit();})
            .dimensions(sx,sy+30,104,24).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Optimization"),b->client.setScreen(new LexyOptimizationScreen()))
            .dimensions(sx,sy+60,104,24).build());
        int x=left+145, y=top+82, w=326;
        if(page==0) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Open HUD Studio"),b->client.setScreen(new LexyHudEditorScreen()))
                .dimensions(x,y+4,w,25).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Open Optimization"),b->client.setScreen(new LexyOptimizationScreen()))
                .dimensions(x,y+38,w,25).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Toggle all HUD"),b->{
                LexyClient.CONFIG.hudEnabled=!LexyClient.CONFIG.hudEnabled;
                LexyClient.CONFIG.save();clearAndInit();
            }).dimensions(x,y+72,w,25).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Done"),b->close())
                .dimensions(left+390,top+298,80,22).build());
        } else {
            addDrawableChild(ButtonWidget.builder(Text.literal("Open HUD Studio"),b->client.setScreen(new LexyHudEditorScreen()))
                .dimensions(x,y+4,w,25).build());
            toggle(x,y+38, "FPS",()->LexyClient.CONFIG.showFps,v->LexyClient.CONFIG.showFps=v);
            toggle(x+166,y+38,"Coordinates",()->LexyClient.CONFIG.showCoordinates,v->LexyClient.CONFIG.showCoordinates=v);
            toggle(x,y+68,"Direction",()->LexyClient.CONFIG.showDirection,v->LexyClient.CONFIG.showDirection=v);
            toggle(x+166,y+68,"Ping",()->LexyClient.CONFIG.showPing,v->LexyClient.CONFIG.showPing=v);
            toggle(x,y+98,"Keystrokes",()->LexyClient.CONFIG.showKeystrokes,v->LexyClient.CONFIG.showKeystrokes=v);
            toggle(x+166,y+98,"Armor",()->LexyClient.CONFIG.showArmor,v->LexyClient.CONFIG.showArmor=v);
            toggle(x,y+128,"CPS",()->LexyClient.CONFIG.showCps,v->LexyClient.CONFIG.showCps=v);
            toggle(x+166,y+128,"BoxPvP supplies",()->LexyClient.CONFIG.showSupplies,v->LexyClient.CONFIG.showSupplies=v);
            addDrawableChild(ButtonWidget.builder(Text.literal("Done"),b->close())
                .dimensions(left+390,top+298,80,22).build());
        }
    }

    private void toggle(int x,int y,String name,java.util.function.BooleanSupplier get,java.util.function.Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(label(name,get.getAsBoolean()),b->{
            set.accept(!get.getAsBoolean()); LexyClient.CONFIG.save(); b.setMessage(label(name,get.getAsBoolean()));
        }).dimensions(x,y,160,22).build());
    }
    private static Text label(String n,boolean v){return Text.literal(n+"   "+(v?"ON":"OFF"));}

    @Override public void render(DrawContext d,int mx,int my,float delta) {
        renderBackground(d,mx,my,delta);
        d.fillGradient(left,top,left+500,top+340,0xF009101B,0xF0131D2B);
        d.fill(left,top,left+500,top+3,0xFFFF4562);
        d.fill(left+250,top,left+500,top+3,0xFF55A5FF);
        d.fill(left+12,top+52,left+488,top+53,0x334E6078);
        d.fill(left+12,top+66,left+126,top+286,0xAA0A111C);
        d.fill(left+12,top+66,left+14,top+286,0xFFFF4562);
        d.fill(left+136,top+66,left+488,top+286,0x771A2635);
        d.drawText(textRenderer,"LEXY",left+18,top+17,0xFFFFFFFF,false);
        d.drawText(textRenderer,"CLIENT",left+52,top+17,0xFFFF526A,false);
        d.drawText(textRenderer,"PVP CLIENT  /  1.21",left+18,top+34,0xFF93A4BA,false);
        d.drawText(textRenderer,"WORKSPACE",left+24,top+72,0xFF7F91A8,false);
        d.drawText(textRenderer,page==0?"WELCOME BACK":"HUD & WIDGETS",left+154,top+72,0xFFFF526A,false);
        if(page==0) {
            d.drawText(textRenderer,"Your setup, one clean place.",left+154,top+100,0xFFF2F5FA,false);
            d.drawText(textRenderer,"Customize the on-screen layout or tune Minecraft",left+154,top+130,0xFF9EADC0,false);
            d.drawText(textRenderer,"settings for a smoother experience.",left+154,top+143,0xFF9EADC0,false);
            d.drawText(textRenderer,"QUICK ACCESS",left+154,top+177,0xFF55A5FF,false);
            d.drawText(textRenderer,"HUD Studio  ·  Performance settings",left+154,top+194,0xFFE5EBF3,false);
            d.drawText(textRenderer,"HUD STATUS",left+154,top+239,0xFF7F91A8,false);
            d.drawText(textRenderer,LexyClient.CONFIG.hudEnabled?"OVERLAY ENABLED":"OVERLAY DISABLED",left+154,top+255,
                LexyClient.CONFIG.hudEnabled?0xFF55C99A:0xFFFF647B,false);
        } else {
            d.drawText(textRenderer,"Choose the widgets you want on screen.",left+154,top+100,0xFF9EADC0,false);
            d.drawText(textRenderer,"Drag and arrange them in HUD Studio.",left+154,top+113,0xFF9EADC0,false);
        }
        d.fill(left+12,top+296,left+488,top+297,0x334E6078);
        d.drawText(textRenderer,"LEXY CLIENT  •  RED / BLUE EDITION",left+18,top+309,0xFF74869D,false);
        super.render(d,mx,my,delta);
    }
    @Override public boolean shouldPause(){return false;}
}