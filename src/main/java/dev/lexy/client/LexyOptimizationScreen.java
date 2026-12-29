package dev.lexy.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.text.Text;

public final class LexyOptimizationScreen extends Screen {
    private int left,top,w,h;
    public LexyOptimizationScreen(){super(Text.literal("Lexy - Performance"));}
    @Override protected void init(){
        w=Math.min(400,width-24);h=Math.min(270,height-24);left=(width-w)/2;top=(height-h)/2;
        int x=left+150,y=top+72,cw=w-170;
        button("Performance",x,y,cw,19,()->{apply(true);clearAndInit();});
        button("Balanced",x,y+24,cw,19,()->{apply(false);clearAndInit();});
        button("Render distance  −",x,y+58,(cw-5)/2,19,()->{changeRender(-2);clearAndInit();});
        button("Render distance  +",x+(cw+5)/2,y+58,(cw-5)/2,19,()->{changeRender(2);clearAndInit();});
        button("Simulation  −",x,y+82,(cw-5)/2,19,()->{changeSimulation(-1);clearAndInit();});
        button("Simulation  +",x+(cw+5)/2,y+82,(cw-5)/2,19,()->{changeSimulation(1);clearAndInit();});
        button("Particles: "+particleLabel(),x,y+116,cw,19,()->{
            var p=client.options.getParticles();p.setValue(p.getValue()==ParticlesMode.MINIMAL?ParticlesMode.ALL:ParticlesMode.MINIMAL);client.options.write();clearAndInit();
        });
        button("Entity shadows: "+(client.options.getEntityShadows().getValue()?"ON":"OFF"),x,y+140,cw,19,()->{
            var s=client.options.getEntityShadows();s.setValue(!s.getValue());client.options.write();clearAndInit();
        });
        button("Back",left+w-72,top+h-27,60,18,()->client.setScreen(new LexyScreen()));
    }
    private void button(String s,int x,int y,int w,int h,Runnable r){addDrawableChild(ButtonWidget.builder(Text.literal(s),b->r.run()).dimensions(x,y,w,h).build());}
    private String particleLabel(){return client.options.getParticles().getValue()==ParticlesMode.MINIMAL?"MINIMAL":"ALL";}
    private void apply(boolean fast){var o=client.options;o.getViewDistance().setValue(fast?8:12);o.getSimulationDistance().setValue(fast?5:8);
        o.getParticles().setValue(fast?ParticlesMode.MINIMAL:ParticlesMode.ALL);o.getEntityShadows().setValue(!fast);o.write();}
    private void changeRender(int v){var o=client.options;o.getViewDistance().setValue(Math.max(2,Math.min(32,o.getViewDistance().getValue()+v)));o.write();}
    private void changeSimulation(int v){var o=client.options;o.getSimulationDistance().setValue(Math.max(5,Math.min(32,o.getSimulationDistance().getValue()+v)));o.write();}
    @Override public void render(DrawContext d,int mx,int my,float delta){
        renderBackground(d,mx,my,delta);d.fillGradient(left,top,left+w,top+h,0xF00B1019,0xF0131C29);
        d.fill(left,top,left+w,top+2,0xFFFF526A);d.fill(left+w/2,top,left+w,top+2,0xFF59A9FF);
        d.fill(left+12,top+48,left+w-12,top+h-38,0x441D2A3B);
        d.drawText(textRenderer,"LEXY  /  PERFORMANCE",left+16,top+15,0xFFF2F5FA,false);
        d.drawText(textRenderer,"LOWER VISUAL LOAD, KEEP CONTROL.",left+16,top+30,0xFF8496AC,false);
        d.drawText(textRenderer,"PRESETS",left+20,top+62,0xFFFF526A,false);
        d.drawText(textRenderer,"Render  "+client.options.getViewDistance().getValue()+" chunks",left+20,top+190,0xFFEAF0F7,false);
        d.drawText(textRenderer,"Simulation  "+client.options.getSimulationDistance().getValue()+" chunks",left+20,top+204,0xFF9EADC0,false);
        super.render(d,mx,my,delta);
    }
    @Override public boolean shouldPause(){return false;}
}