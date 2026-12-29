package dev.lexy.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import java.util.ArrayList;
import java.util.List;

public final class LexyHud {
    private static final int PANEL=0xE6101520, INNER=0xA91C2635, WHITE=0xFFF2F5FA, MUTED=0xFF8795A8;
    private static final int RED=0xFFFF4562, BLUE=0xFF55A5FF;
    public enum Widget { FPS, COORDINATES, PING, KEYSTROKES, ARMOR }
    private LexyHud(){}

    public static void render(MinecraftClient client,DrawContext draw,boolean preview){
        if(!preview&&(!LexyClient.CONFIG.hudEnabled||client.options.hudHidden))return;
        if(client.player==null)return;
        for(Widget w:Widget.values())if(enabled(w))renderOne(client,draw,w,x(w),y(w),preview);
    }
    public static List<Widget> visibleWidgets(){
        List<Widget> result=new ArrayList<>();for(Widget w:Widget.values())if(enabled(w))result.add(w);return result;
    }
    public static boolean enabled(Widget w){return switch(w){
        case FPS->LexyClient.CONFIG.showFps;
        case COORDINATES->LexyClient.CONFIG.showCoordinates||LexyClient.CONFIG.showDirection;
        case PING->LexyClient.CONFIG.showPing;case KEYSTROKES->LexyClient.CONFIG.showKeystrokes;case ARMOR->LexyClient.CONFIG.showArmor;};}
    public static int x(Widget w){return switch(w){case FPS->LexyClient.CONFIG.fpsX;case COORDINATES->LexyClient.CONFIG.coordsX;
        case PING->LexyClient.CONFIG.pingX;case KEYSTROKES->LexyClient.CONFIG.keysX;case ARMOR->LexyClient.CONFIG.armorX;};}
    public static int y(Widget w){return switch(w){case FPS->LexyClient.CONFIG.fpsY;case COORDINATES->LexyClient.CONFIG.coordsY;
        case PING->LexyClient.CONFIG.pingY;case KEYSTROKES->LexyClient.CONFIG.keysY;case ARMOR->LexyClient.CONFIG.armorY;};}
    public static int width(Widget w){return switch(w){case FPS->132;case COORDINATES->166;case PING->122;case KEYSTROKES->112;case ARMOR->166;};}
    public static int height(Widget w){return w==Widget.KEYSTROKES?82:38;}
    public static void move(Widget w,int x,int y){switch(w){
        case FPS->{LexyClient.CONFIG.fpsX=x;LexyClient.CONFIG.fpsY=y;}
        case COORDINATES->{LexyClient.CONFIG.coordsX=x;LexyClient.CONFIG.coordsY=y;}
        case PING->{LexyClient.CONFIG.pingX=x;LexyClient.CONFIG.pingY=y;}
        case KEYSTROKES->{LexyClient.CONFIG.keysX=x;LexyClient.CONFIG.keysY=y;}
        case ARMOR->{LexyClient.CONFIG.armorX=x;LexyClient.CONFIG.armorY=y;}
    }}

    private static void renderOne(MinecraftClient mc,DrawContext d,Widget w,int x,int y,boolean preview){
        var matrices=d.getMatrices();matrices.push();matrices.translate(x,y,0);float s=LexyClient.CONFIG.hudScale;matrices.scale(s,s,1f);
        int width=width(w),height=height(w);
        d.fill(1,2,width+1,height+2,0x55000000);d.fill(0,0,width,height,PANEL);
        d.fill(0,0,3,height,w==Widget.PING?BLUE:RED);d.fill(3,0,width,1,0x553D526B);d.fill(3,height-1,width,height,0x553D526B);
        switch(w){case FPS->fps(mc,d,width,preview);case COORDINATES->coordinates(mc,d,width,preview);
            case PING->ping(mc,d,width,preview);case KEYSTROKES->keys(mc,d,preview);case ARMOR->armor(mc,d,preview);}
        matrices.pop();
    }
    private static void fps(MinecraftClient mc,DrawContext d,int w,boolean preview){
        int value=preview?240:mc.getCurrentFps();d.drawText(mc.textRenderer,"PERFORMANCE",10,6,MUTED,false);
        d.drawText(mc.textRenderer,Integer.toString(value),10,18,WHITE,false);d.drawText(mc.textRenderer,"FPS",38,20,BLUE,false);
        int bar=Math.min(90,Math.max(0,value*90/240));d.fill(10,31,w-10,34,INNER);
        d.fill(10,31,10+bar,34,BLUE);d.fill(10,31,10+Math.max(1,bar/3),34,0xFFB5D8FF);
    }
    private static void coordinates(MinecraftClient mc,DrawContext d,int w,boolean preview){
        d.drawText(mc.textRenderer,"POSITION",10,6,MUTED,false);
        String xyz="X 0.0   Y 64.0   Z 0.0";
        if(!preview&&LexyClient.CONFIG.showCoordinates){var p=mc.player.getPos();
            xyz=String.format(java.util.Locale.ROOT,"X %.1f   Y %.1f   Z %.1f",p.x,p.y,p.z);}
        if(LexyClient.CONFIG.showCoordinates)d.drawText(mc.textRenderer,xyz,10,20,WHITE,false);
        if(LexyClient.CONFIG.showDirection){String dir=preview?"NORTH":facing(mc.player.getYaw());
            d.drawText(mc.textRenderer,dir,w-mc.textRenderer.getWidth(dir)-10,6,BLUE,false);}
    }
    private static void ping(MinecraftClient mc,DrawContext d,int w,boolean preview){
        int value=32;if(!preview&&mc.getNetworkHandler()!=null){var entry=mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if(entry!=null)value=entry.getLatency();}
        d.drawText(mc.textRenderer,"NETWORK",10,6,MUTED,false);
        d.drawText(mc.textRenderer,(preview?32:value)+" ms",10,20,WHITE,false);d.drawText(mc.textRenderer,"PING",w-40,20,BLUE,false);
        int q=MathHelper.clamp(100-value/3,12,100);d.fill(w-40,8,w-10,11,INNER);
        d.fill(w-40,8,w-40+q*30/100,11,q>60?BLUE:RED);
    }
    private static void keys(MinecraftClient mc,DrawContext d,boolean preview){
        GameOptions o=mc.options;d.drawText(mc.textRenderer,"MOVEMENT",10,6,MUTED,false);
        key(mc,d,"W",47,20,preview||o.forwardKey.isPressed(),18);key(mc,d,"A",25,39,preview||o.leftKey.isPressed(),18);
        key(mc,d,"S",47,39,preview||o.backKey.isPressed(),18);key(mc,d,"D",69,39,preview||o.rightKey.isPressed(),18);
        key(mc,d,"JUMP",25,59,preview||o.jumpKey.isPressed(),66);
    }
    private static void key(MinecraftClient mc,DrawContext d,String t,int x,int y,boolean on,int w){
        d.fill(x,y,x+w,y+15,on?0xFF263C5A:INNER);d.fill(x,y,x+w,y+1,on?BLUE:0xFF526176);
        d.drawText(mc.textRenderer,t,x+(w-mc.textRenderer.getWidth(t))/2,y+4,on?WHITE:MUTED,false);
    }
    private static void armor(MinecraftClient mc,DrawContext d,boolean preview){
        d.drawText(mc.textRenderer,"ARMOR STATUS",10,6,MUTED,false);int index=0;
        for(ItemStack stack:mc.player.getArmorItems()){
            int x=10+index*36;
            if(preview){d.fill(x,19,x+29,32,INNER);d.fill(x,30,x+29,32,BLUE);d.drawText(mc.textRenderer,"100%",x+3,21,WHITE,false);}
            else if(stack.isEmpty()){d.fill(x,19,x+29,32,INNER);d.drawText(mc.textRenderer,"--",x+9,21,MUTED,false);}
            else if(stack.isDamageable()){
                int pct=Math.max(0,(stack.getMaxDamage()-stack.getDamage())*100/stack.getMaxDamage());
                d.fill(x,19,x+29,32,INNER);int color=pct>60?BLUE:pct>25?0xFFFFB454:RED;
                d.fill(x,30,x+29*pct/100,32,color);String v=pct+"%";
                d.drawText(mc.textRenderer,v,x+(29-mc.textRenderer.getWidth(v))/2,21,WHITE,false);
            }else{d.fill(x,19,x+29,32,INNER);d.drawText(mc.textRenderer,"OK",x+8,21,WHITE,false);}
            index++;
        }
    }
    private static String facing(float yaw){String[] dirs={"S","SO","O","NO","N","NE","E","SE"};
        return dirs[Math.floorMod(Math.round(yaw/45f),8)];}
}
