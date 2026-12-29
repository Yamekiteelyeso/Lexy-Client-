package dev.lexy.client;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
public final class LexyScreen extends Screen {
    private int left,top;
    public LexyScreen(){super(Text.literal("Lexy Client"));}
    @Override protected void init(){
        left=(width-360)/2;top=(height-340)/2;int bx=left+194,by=top+64;
        addDrawableChild(ButtonWidget.builder(Text.literal("Open HUD Studio"),b->client.setScreen(new LexyHudEditorScreen()))
            .dimensions(bx,by,146,22).build());
        toggle(bx,by+28,"HUD overlay",()->LexyClient.CONFIG.hudEnabled,v->LexyClient.CONFIG.hudEnabled=v);
        toggle(bx,by+52,"FPS widget",()->LexyClient.CONFIG.showFps,v->LexyClient.CONFIG.showFps=v);
        toggle(bx,by+76,"Coordinates",()->LexyClient.CONFIG.showCoordinates,v->LexyClient.CONFIG.showCoordinates=v);
        toggle(bx,by+100,"Direction",()->LexyClient.CONFIG.showDirection,v->LexyClient.CONFIG.showDirection=v);
        toggle(bx,by+124,"Ping",()->LexyClient.CONFIG.showPing,v->LexyClient.CONFIG.showPing=v);
        toggle(bx,by+148,"Keystrokes",()->LexyClient.CONFIG.showKeystrokes,v->LexyClient.CONFIG.showKeystrokes=v);
        toggle(bx,by+172,"Armor status",()->LexyClient.CONFIG.showArmor,v->LexyClient.CONFIG.showArmor=v);
        toggle(bx,by+196,"CPS",()->LexyClient.CONFIG.showCps,v->LexyClient.CONFIG.showCps=v);
        toggle(bx,by+220,"BoxPvP supplies",()->LexyClient.CONFIG.showSupplies,v->LexyClient.CONFIG.showSupplies=v);
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"),b->close()).dimensions(bx,by+246,146,22).build());
    }
    private void toggle(int x,int y,String name,java.util.function.BooleanSupplier get,java.util.function.Consumer<Boolean> set){
        addDrawableChild(ButtonWidget.builder(label(name,get.getAsBoolean()),b->{
            set.accept(!get.getAsBoolean());LexyClient.CONFIG.save();b.setMessage(label(name,get.getAsBoolean()));
        }).dimensions(x,y,146,20).build());
    }
    private static Text label(String name,boolean on){return Text.literal(name+"   "+(on?"ON":"OFF"));}
    @Override public void render(DrawContext c,int mx,int my,float d){
        renderBackground(c);
        c.fillGradient(left,top,left+360,top+340,0xF00A0F18,0xF0141D2B);
        c.fill(left,top,left+360,top+3,0xFFFF4562);c.fill(left+180,top,left+360,top+3,0xFF55A5FF);
        c.drawText(textRenderer,"LEXY",left+20,top+19,0xFFFFFFFF,false);
        c.drawText(textRenderer,"CLIENT",left+53,top+19,0xFFFF526A,false);
        c.drawText(textRenderer,"BOX PVP  /  VISUAL CUSTOMIZATION",left+20,top+36,0xFF8FAED3,false);
        c.fill(left+18,top+61,left+174,top+318,0xAA0B121E);c.fill(left+18,top+61,left+20,top+318,0xFFFF4562);
        c.drawText(textRenderer,"HUD CONTROL",left+30,top+77,0xFFFF526A,false);
        c.drawText(textRenderer,"A cleaner view.",left+30,top+101,0xFFE5EBF3,false);
        c.drawText(textRenderer,"Your layout,",left+30,top+117,0xFF9AA9BD,false);
        c.drawText(textRenderer,"your style.",left+30,top+129,0xFF9AA9BD,false);
        c.drawText(textRenderer,"RIGHT SHIFT",left+30,top+245,0xFF55A5FF,false);
        c.drawText(textRenderer,"to open this menu",left+30,top+259,0xFF9AA9BD,false);
        super.render(c,mx,my,d);
    }
    @Override public boolean shouldPause(){return false;}
}