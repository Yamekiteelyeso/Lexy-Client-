package dev.lexy.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class LexyScreen extends Screen {
    private int left, top, panelW, panelH;
    private int page;

    public LexyScreen() { super(Text.literal("Lexy Client")); }

    @Override protected void init() {
        panelW=Math.min(416,width-24); panelH=Math.min(276,height-24);
        left=(width-panelW)/2; top=(height-panelH)/2;
        int sideW=104, contentX=left+sideW+22, contentW=panelW-sideW-38;
        int navY=top+66;
        nav("Home",0,navY); nav("HUD",1,navY+25);
        addDrawableChild(ButtonWidget.builder(Text.literal("Performance"),b->client.setScreen(new LexyOptimizationScreen()))
            .dimensions(left+12,navY+50,sideW-4,19).build());
        if(page==0){
            smallButton("HUD Studio",contentX,top+88,contentW,20,()->client.setScreen(new LexyHudEditorScreen()));
            smallButton("Performance settings",contentX,top+115,contentW,20,()->client.setScreen(new LexyOptimizationScreen()));
            smallButton(LexyClient.CONFIG.hudEnabled?"Disable overlay":"Enable overlay",contentX,top+142,contentW,20,()->{
                LexyClient.CONFIG.hudEnabled=!LexyClient.CONFIG.hudEnabled;LexyClient.CONFIG.save();clearAndInit();
            });
        }else{
            smallButton("Edit HUD layout",contentX,top+82,contentW,19,()->client.setScreen(new LexyHudEditorScreen()));
            int y=top+110, gap=5, col=(contentW-gap)/2;
            toggle(contentX,y,col,"FPS",()->LexyClient.CONFIG.showFps,v->LexyClient.CONFIG.showFps=v);
            toggle(contentX+col+gap,y,col,"Coordinates",()->LexyClient.CONFIG.showCoordinates,v->LexyClient.CONFIG.showCoordinates=v);
            toggle(contentX,y+25,col,"Direction",()->LexyClient.CONFIG.showDirection,v->LexyClient.CONFIG.showDirection=v);
            toggle(contentX+col+gap,y+25,col,"Ping",()->LexyClient.CONFIG.showPing,v->LexyClient.CONFIG.showPing=v);
            toggle(contentX,y+50,col,"Keystrokes",()->LexyClient.CONFIG.showKeystrokes,v->LexyClient.CONFIG.showKeystrokes=v);
            toggle(contentX+col+gap,y+50,col,"Armor",()->LexyClient.CONFIG.showArmor,v->LexyClient.CONFIG.showArmor=v);
            toggle(contentX,y+75,col,"CPS",()->LexyClient.CONFIG.showCps,v->LexyClient.CONFIG.showCps=v);
            toggle(contentX+col+gap,y+75,col,"Supplies",()->LexyClient.CONFIG.showSupplies,v->LexyClient.CONFIG.showSupplies=v);
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("×"),b->close())
            .dimensions(left+panelW-27,top+8,19,18).build());
    }
    private void nav(String name,int value,int y){
        addDrawableChild(ButtonWidget.builder(Text.literal(name),b->{page=value;clearAndInit();})
            .dimensions(left+12,y,100,19).build());
    }
    private void smallButton(String name,int x,int y,int w,int h,Runnable action){
        addDrawableChild(ButtonWidget.builder(Text.literal(name),b->action.run()).dimensions(x,y,w,h).build());
    }
    private void toggle(int x,int y,int w,String name,java.util.function.BooleanSupplier get,java.util.function.Consumer<Boolean> set){
        addDrawableChild(ButtonWidget.builder(label(name,get.getAsBoolean()),b->{
            set.accept(!get.getAsBoolean());LexyClient.CONFIG.save();b.setMessage(label(name,get.getAsBoolean()));
        }).dimensions(x,y,w,19).build());
    }
    private static Text label(String name,boolean on){return Text.literal((on?"● ":"○ ")+name);}
    @Override public void render(DrawContext d,int mx,int my,float delta){
        renderBackground(d,mx,my,delta);
        d.fillGradient(left,top,left+panelW,top+panelH,0xF00B1019,0xF0131C29);
        d.fill(left,top,left+panelW,top+2,0xFFFF526A);
        d.fill(left+panelW/2,top,left+panelW,top+2,0xFF59A9FF);
        d.fill(left+12,top+40,left+panelW-12,top+41,0x334A5D75);
        d.fill(left+12,top+49,left+112,top+panelH-30,0x66101724);
        d.fill(left+12,top+49,left+14,top+panelH-30,0xFFFF526A);
        d.fill(left+122,top+49,left+panelW-12,top+panelH-30,0x441D2A3B);
        d.drawText(textRenderer,"LEXY",left+15,top+13,0xFFFFFFFF,false);
        d.drawText(textRenderer,"CLIENT",left+48,top+13,0xFFFF526A,false);
        d.drawText(textRenderer,"1.21  /  FABRIC",left+15,top+27,0xFF8393A8,false);
        d.drawText(textRenderer,page==0?"OVERVIEW":"HUD COMPONENTS",left+134,top+60,0xFF9DB0C7,false);
        if(page==0){
            d.drawText(textRenderer,"Your client, your layout.",left+134,top+79,0xFFF0F4FA,false);
            d.drawText(textRenderer,"Minimal tools for focused PvP.",left+134,top+99,0xFF8E9EB2,false);
            d.drawText(textRenderer,"OVERLAY",left+134,top+187,0xFF59A9FF,false);
            d.drawText(textRenderer,LexyClient.CONFIG.hudEnabled?"ACTIVE":"HIDDEN",left+134,top+203,
                LexyClient.CONFIG.hudEnabled?0xFF65D6A3:0xFFFF7184,false);
        }else{
            d.drawText(textRenderer,"Choose only the information you need.",left+134,top+60,0xFF8E9EB2,false);
        }
        d.drawText(textRenderer,"LEXY CLIENT",left+15,top+panelH-19,0xFF62758C,false);
        super.render(d,mx,my,delta);
    }
    @Override public boolean shouldPause(){return false;}
}