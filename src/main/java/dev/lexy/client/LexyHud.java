package dev.lexy.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import java.util.ArrayList;
import java.util.List;

public final class LexyHud {
    private static final int BG=0xD90A0E16, SURFACE=0xB9161D2A, LINE=0x443B4B62;
    private static final int WHITE=0xFFF4F6FA, MUTED=0xFF8996A9, SOFT=0xFFB8C3D2;
    private static final int RED=0xFFFF526B, BLUE=0xFF65AFFF, GREEN=0xFF65D6A3, AMBER=0xFFFFC36B;
    public enum Widget { FPS,COORDINATES,PING,KEYSTROKES,ARMOR,CPS,SUPPLIES }
    private LexyHud(){}
    public static void render(MinecraftClient client,DrawContext draw,boolean preview){
        if(!preview&&(!LexyClient.CONFIG.hudEnabled||client.options.hudHidden))return;
        if(client.player==null)return;
        for(Widget w:Widget.values())if(enabled(w))renderOne(client,draw,w,x(w),y(w),preview);
    }
    public static List<Widget> visibleWidgets(){List<Widget> r=new ArrayList<>();for(Widget w:Widget.values())if(enabled(w))r.add(w);return r;}
    public static boolean enabled(Widget w){return switch(w){
        case FPS->LexyClient.CONFIG.showFps;case COORDINATES->LexyClient.CONFIG.showCoordinates||LexyClient.CONFIG.showDirection;
        case PING->LexyClient.CONFIG.showPing;case KEYSTROKES->LexyClient.CONFIG.showKeystrokes;
        case ARMOR->LexyClient.CONFIG.showArmor;case CPS->LexyClient.CONFIG.showCps;case SUPPLIES->LexyClient.CONFIG.showSupplies;};}
    public static int x(Widget w){return switch(w){case FPS->LexyClient.CONFIG.fpsX;case COORDINATES->LexyClient.CONFIG.coordsX;
        case PING->LexyClient.CONFIG.pingX;case KEYSTROKES->LexyClient.CONFIG.keysX;case ARMOR->LexyClient.CONFIG.armorX;
        case CPS->LexyClient.CONFIG.cpsX;case SUPPLIES->LexyClient.CONFIG.suppliesX;};}
    public static int y(Widget w){return switch(w){case FPS->LexyClient.CONFIG.fpsY;case COORDINATES->LexyClient.CONFIG.coordsY;
        case PING->LexyClient.CONFIG.pingY;case KEYSTROKES->LexyClient.CONFIG.keysY;case ARMOR->LexyClient.CONFIG.armorY;
        case CPS->LexyClient.CONFIG.cpsY;case SUPPLIES->LexyClient.CONFIG.suppliesY;};}
    public static int width(Widget w){return switch(w){case FPS->126;case COORDINATES->174;case PING->118;
        case KEYSTROKES->108;case ARMOR->164;case CPS->126;case SUPPLIES->244;};}
    public static int height(Widget w){return switch(w){case KEYSTROKES->78;case SUPPLIES->48;default->38;};}
    public static void move(Widget w,int x,int y){switch(w){
        case FPS->{LexyClient.CONFIG.fpsX=x;LexyClient.CONFIG.fpsY=y;}
        case COORDINATES->{LexyClient.CONFIG.coordsX=x;LexyClient.CONFIG.coordsY=y;}
        case PING->{LexyClient.CONFIG.pingX=x;LexyClient.CONFIG.pingY=y;}
        case KEYSTROKES->{LexyClient.CONFIG.keysX=x;LexyClient.CONFIG.keysY=y;}
        case ARMOR->{LexyClient.CONFIG.armorX=x;LexyClient.CONFIG.armorY=y;}
        case CPS->{LexyClient.CONFIG.cpsX=x;LexyClient.CONFIG.cpsY=y;}
        case SUPPLIES->{LexyClient.CONFIG.suppliesX=x;LexyClient.CONFIG.suppliesY=y;}
    }}
    private static void renderOne(MinecraftClient mc,DrawContext d,Widget w,int x,int y,boolean preview){
        var m=d.getMatrices();m.push();m.translate(x,y,0);m.scale(LexyClient.CONFIG.hudScale,LexyClient.CONFIG.hudScale,1f);
        int width=width(w),height=height(w);int accent=(w==Widget.PING||w==Widget.CPS)?BLUE:RED;
        d.fill(2,3,width+2,height+3,0x55000000);
        d.fill(0,0,width,height,BG);d.fill(1,1,width-1,height-1,SURFACE);
        d.fill(0,0,width,2,accent);d.fill(0,2,1,height-2,0x665D718B);
        d.fill(1,height-1,width-1,height,LINE);
        switch(w){case FPS->fps(mc,d,width,preview);case COORDINATES->coordinates(mc,d,width,preview);
            case PING->ping(mc,d,width,preview);case KEYSTROKES->keys(mc,d,preview);
            case ARMOR->armor(mc,d,preview);case CPS->cps(mc,d,preview);case SUPPLIES->supplies(mc,d,preview);}
        m.pop();
    }
    private static void title(MinecraftClient mc,DrawContext d,String t,int x,int y){d.drawText(mc.textRenderer,t,x,y,MUTED,false);}
    private static void value(MinecraftClient mc,DrawContext d,String t,int x,int y,int color){d.drawText(mc.textRenderer,t,x,y,color,false);}
    private static void fps(MinecraftClient mc,DrawContext d,int w,boolean preview){
        int v=preview?240:mc.getCurrentFps();title(mc,d,"FRAME RATE",9,7);
        value(mc,d,Integer.toString(v),9,19,WHITE);value(mc,d,"FPS",34,21,BLUE);
        String quality=v>=120?"SMOOTH":v>=60?"STABLE":"LOW";
        value(mc,d,quality,w-mc.textRenderer.getWidth(quality)-9,21,v>=120?GREEN:v>=60?AMBER:RED);
        d.fill(9,31,w-9,34,0xFF293344);int bar=Math.min(w-18,Math.max(1,v*(w-18)/240));
        d.fill(9,31,9+bar,34,BLUE);
    }
    private static void coordinates(MinecraftClient mc,DrawContext d,int w,boolean preview){
        title(mc,d,"LOCATION",9,7);
        if(LexyClient.CONFIG.showCoordinates){String xyz=preview?"X 124.5   Y 64.0   Z -82.3":
            String.format(java.util.Locale.ROOT,"X %.1f   Y %.1f   Z %.1f",mc.player.getX(),mc.player.getY(),mc.player.getZ());
            value(mc,d,xyz,9,21,WHITE);}
        if(LexyClient.CONFIG.showDirection){String dir=preview?"NORTH":facing(mc.player.getYaw());
            int dx=w-mc.textRenderer.getWidth(dir)-9;d.fill(dx-6,7,dx-3,15,BLUE);value(mc,d,dir,dx,7,BLUE);}
    }
    private static void ping(MinecraftClient mc,DrawContext d,int w,boolean preview){
        int v=32;if(!preview&&mc.getNetworkHandler()!=null){var e=mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());if(e!=null)v=e.getLatency();}
        title(mc,d,"CONNECTION",9,7);value(mc,d,(preview?32:v)+" ms",9,19,WHITE);
        String state=v<70?"GOOD":v<140?"FAIR":"HIGH";int c=v<70?GREEN:v<140?AMBER:RED;
        value(mc,d,state,w-mc.textRenderer.getWidth(state)-9,21,c);
        d.fill(9,31,w-9,34,0xFF293344);d.fill(9,31,9+Math.max(1,(w-18)*MathHelper.clamp(180-v,8,180)/180),34,c);
    }
    private static void keys(MinecraftClient mc,DrawContext d,boolean preview){
        GameOptions o=mc.options;title(mc,d,"KEYSTROKES",9,7);
        key(mc,d,"W",45,19,preview||o.forwardKey.isPressed(),18);
        key(mc,d,"A",24,39,preview||o.leftKey.isPressed(),18);key(mc,d,"S",45,39,preview||o.backKey.isPressed(),18);
        key(mc,d,"D",66,39,preview||o.rightKey.isPressed(),18);key(mc,d,"SPACE",24,59,preview||o.jumpKey.isPressed(),60);
    }
    private static void key(MinecraftClient mc,DrawContext d,String t,int x,int y,boolean on,int w){
        d.fill(x,y,x+w,y+15,on?0xFF263F60:0xFF202A39);d.fill(x,y,x+w,y+1,on?BLUE:0xFF344256);
        d.drawText(mc.textRenderer,t,x+(w-mc.textRenderer.getWidth(t))/2,y+4,on?WHITE:SOFT,false);
    }
    private static void armor(MinecraftClient mc,DrawContext d,boolean preview){
        title(mc,d,"ARMOR",9,7);int n=0;
        for(ItemStack s:mc.player.getArmorItems()){int x=9+n*38;
            d.fill(x,18,x+32,34,0xFF202A39);
            if(preview){d.fill(x+2,31,x+30,33,BLUE);value(mc,d,"100%",x+4,21,WHITE);}
            else if(s.isEmpty()){value(mc,d,"--",x+11,22,MUTED);}
            else if(s.isDamageable()){int pct=Math.max(0,(s.getMaxDamage()-s.getDamage())*100/s.getMaxDamage());
                int col=pct>60?BLUE:pct>25?AMBER:RED;d.fill(x+2,31,x+2+28*pct/100,33,col);
                String v=pct+"%";value(mc,d,v,x+(32-mc.textRenderer.getWidth(v))/2,21,WHITE);}
            else value(mc,d,"OK",x+10,21,GREEN);n++;}
    }
    private static void cps(MinecraftClient mc,DrawContext d,boolean preview){
        title(mc,d,"CLICK RATE",9,7);int l=preview?8:LexyCpsTracker.leftCps(),r=preview?2:LexyCpsTracker.rightCps();
        value(mc,d,"LMB",9,21,BLUE);value(mc,d,Integer.toString(l),34,19,WHITE);
        value(mc,d,"RMB",68,21,RED);value(mc,d,Integer.toString(r),94,19,WHITE);
        d.fill(9,31,117,34,0xFF293344);d.fill(9,31,9+Math.min(108,l*7),34,BLUE);
    }
    private static void supplies(MinecraftClient mc,DrawContext d,boolean preview){
        title(mc,d,"BOX PVP",9,7);value(mc,d,"INVENTORY",wText(mc,d,"BOX PVP")+15,7,0xFF66758A);
        supply(mc,d,Items.ENDER_PEARL,"PEARL",preview?16:count(mc,Items.ENDER_PEARL),9);
        supply(mc,d,Items.GOLDEN_APPLE,"GAPPLE",preview?4:count(mc,Items.GOLDEN_APPLE),69);
        supply(mc,d,Items.OBSIDIAN,"OBS",preview?32:count(mc,Items.OBSIDIAN),129);
        supply(mc,d,Items.TOTEM_OF_UNDYING,"TOTEM",preview?2:count(mc,Items.TOTEM_OF_UNDYING),189);
    }
    private static int wText(MinecraftClient mc,DrawContext d,String s){return mc.textRenderer.getWidth(s);}
    private static void supply(MinecraftClient mc,DrawContext d,Item item,String label,int count,int x){
        d.fill(x,19,x+53,43,0xFF202A39);d.drawItem(new ItemStack(item),x+2,22);
        d.drawText(mc.textRenderer,label,x+21,21,MUTED,false);
        d.drawText(mc.textRenderer,Integer.toString(count),x+21,32,WHITE,false);
    }
    private static int count(MinecraftClient mc,Item item){int total=0;
        for(int i=0;i<36;i++){ItemStack s=mc.player.getInventory().getStack(i);if(s.isOf(item))total+=s.getCount();}return total;}
    private static String facing(float yaw){String[] dirs={"S","SO","O","NO","N","NE","E","SE"};
        return dirs[Math.floorMod(Math.round(yaw/45f),8)];}
}