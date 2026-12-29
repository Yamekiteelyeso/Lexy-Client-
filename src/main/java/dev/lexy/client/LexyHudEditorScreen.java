package dev.lexy.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class LexyHudEditorScreen extends Screen {
    private LexyHud.Widget dragging;
    private double grabX,grabY;
    private int panelTop;
    public LexyHudEditorScreen(){super(Text.literal("Lexy HUD Studio"));}

    @Override protected void init(){
        panelTop=height-42;int c=width/2;
        addDrawableChild(ButtonWidget.builder(Text.literal("−"),b->scale(-.05f)).dimensions(c-156,panelTop+10,24,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Scale "+String.format(java.util.Locale.ROOT,"%.2f",LexyClient.CONFIG.hudScale)),
                b->{}).dimensions(c-128,panelTop+10,78,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+"),b->scale(.05f)).dimensions(c-48,panelTop+10,24,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset"),b->{LexyClient.CONFIG.resetLayout();client.setScreen(new LexyHudEditorScreen());})
                .dimensions(c-18,panelTop+10,62,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"),b->close()).dimensions(c+48,panelTop+10,58,20).build());
    }
    private void scale(float delta){LexyClient.CONFIG.hudScale=Math.max(.75f,Math.min(1.35f,LexyClient.CONFIG.hudScale+delta));
        LexyClient.CONFIG.save();client.setScreen(new LexyHudEditorScreen());}

    @Override public void render(DrawContext d,int mx,int my,float delta){
        renderBackground(d);d.fill(0,0,width,3,0xFFFF4562);d.fill(width/2,0,width,3,0xFF55A5FF);
        d.drawText(textRenderer,"LEXY HUD STUDIO",14,14,0xFFFFFFFF,false);
        d.drawText(textRenderer,"DRAG WIDGETS TO MOVE THEM  /  SETTINGS SAVE AUTOMATICALLY",14,28,0xFF9BAAC0,false);
        LexyHud.render(client,d,true);
        if(dragging!=null){int x=LexyHud.x(dragging),y=LexyHud.y(dragging);
            int w=Math.round(LexyHud.width(dragging)*LexyClient.CONFIG.hudScale);
            int h=Math.round(LexyHud.height(dragging)*LexyClient.CONFIG.hudScale);
            d.fill(x-2,y-2,x+w+2,y,0xFFFF4562);d.fill(x-2,y+h,x+w+2,y+h+2,0xFFFF4562);
            d.fill(x-2,y,x,y+h,0xFFFF4562);d.fill(x+w,y,x+w+2,y+h,0xFFFF4562);}
        d.fill(0,panelTop,width,height,0xEE0A0F18);d.fill(0,panelTop,width,panelTop+1,0x553E536D);
        d.drawText(textRenderer,"LAYOUT",14,panelTop+16,0xFFFF526A,false);
        super.render(d,mx,my,delta);
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button==0){float s=LexyClient.CONFIG.hudScale;
            for(LexyHud.Widget w:LexyHud.visibleWidgets()){int x=LexyHud.x(w),y=LexyHud.y(w);
                int width=Math.round(LexyHud.width(w)*s),height=Math.round(LexyHud.height(w)*s);
                if(mx>=x&&mx<=x+width&&my>=y&&my<=y+height){dragging=w;grabX=mx-x;grabY=my-y;return true;}}}
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean mouseDragged(double mx,double my,int button,double dx,double dy){
        if(dragging!=null&&button==0){float s=LexyClient.CONFIG.hudScale;
            int maxX=Math.max(0,width-Math.round(LexyHud.width(dragging)*s));
            int maxY=Math.max(42,panelTop-Math.round(LexyHud.height(dragging)*s)-4);
            LexyHud.move(dragging,Math.max(0,Math.min(maxX,(int)(mx-grabX))),
                    Math.max(42,Math.min(maxY,(int)(my-grabY))));return true;}
        return super.mouseDragged(mx,my,button,dx,dy);
    }
    @Override public boolean mouseReleased(double mx,double my,int button){
        if(button==0&&dragging!=null){dragging=null;LexyClient.CONFIG.save();return true;}
        return super.mouseReleased(mx,my,button);
    }
    @Override public boolean shouldPause(){return false;}
}
