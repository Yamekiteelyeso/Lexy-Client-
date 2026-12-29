package dev.lexy.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.text.Text;

public final class LexyOptimizationScreen extends Screen {
    private int left,top;
    public LexyOptimizationScreen(){super(Text.literal("Lexy Client - Optimization"));}
    @Override protected void init(){
        left=(width-480)/2;top=(height-330)/2;
        int x=left+190,y=top+92,w=270;
        addDrawableChild(ButtonWidget.builder(Text.literal("Performance preset"),b->{applyPerformance();clearAndInit();})
            .dimensions(x,y,w,23).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Balanced preset"),b->{applyBalanced();clearAndInit();})
            .dimensions(x,y+29,w,23).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Render distance  −"),b->{changeRender(-2);clearAndInit();})
            .dimensions(x,y+72,132,22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Render distance  +"),b->{changeRender(2);clearAndInit();})
            .dimensions(x+138,y+72,132,22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Simulation  −"),b->{changeSimulation(-1);clearAndInit();})
            .dimensions(x,y+100,132,22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Simulation  +"),b->{changeSimulation(1);clearAndInit();})
            .dimensions(x+138,y+100,132,22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Toggle particles: "+particleLabel()),b->{
            var o=client.options;o.setParticles(o.getParticles()==ParticlesMode.MINIMAL?ParticlesMode.ALL:ParticlesMode.MINIMAL);o.write();clearAndInit();
        }).dimensions(x,y+142,w,22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Entity shadows: "+(client.options.getEntityShadows()?"ON":"OFF")),b->{
            var o=client.options;o.setEntityShadows(!o.getEntityShadows());o.write();clearAndInit();
        }).dimensions(x,y+170,w,22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back to Lexy menu"),b->client.setScreen(new LexyScreen()))
            .dimensions(left+330,top+280,130,22).build());
    }
    private String particleLabel(){return client.options.getParticles()==ParticlesMode.MINIMAL?"MINIMAL":"ALL";}
    private void applyPerformance(){
        var o=client.options;o.setViewDistance(8);o.setSimulationDistance(5);
        o.setParticles(ParticlesMode.MINIMAL);o.setEntityShadows(false);o.write();
    }
    private void applyBalanced(){
        var o=client.options;o.setViewDistance(12);o.setSimulationDistance(8);
        o.setParticles(ParticlesMode.ALL);o.setEntityShadows(true);o.write();
    }
    private void changeRender(int d){var o=client.options;o.setViewDistance(Math.max(2,Math.min(32,o.getViewDistance()+d)));o.write();}
    private void changeSimulation(int d){var o=client.options;o.setSimulationDistance(Math.max(5,Math.min(32,o.getSimulationDistance()+d)));o.write();}
    @Override public void render(DrawContext d,int mx,int my,float delta){
        renderBackground(d);
        d.fillGradient(left,top,left+480,top+330,0xF009101B,0xF0131D2B);
        d.fill(left,top,left+480,top+3,0xFFFF4562);d.fill(left+240,top,left+480,top+3,0xFF55A5FF);
        d.fill(left+16,top+64,left+464,top+260,0x771A2635);
        d.fill(left+16,top+64,left+18,top+260,0xFF55A5FF);
        d.drawText(textRenderer,"LEXY  /  OPTIMIZATION",left+20,top+18,0xFFFFFFFF,false);
        d.drawText(textRenderer,"LIGHTER SETTINGS. MORE ROOM FOR GAMEPLAY.",left+20,top+37,0xFF91A3B9,false);
        d.drawText(textRenderer,"QUICK PRESETS",left+30,top+80,0xFFFF526A,false);
        d.drawText(textRenderer,"Performance lowers visual load. Balanced restores",left+30,top+193,0xFF9EADC0,false);
        d.drawText(textRenderer,"higher visual settings. Changes save to Minecraft.",left+30,top+206,0xFF9EADC0,false);
        d.drawText(textRenderer,"CURRENT SETTINGS",left+30,top+230,0xFF55A5FF,false);
        d.drawText(textRenderer,"Render "+client.options.getViewDistance()+" chunks  ·  Simulation "+client.options.getSimulationDistance(),
            left+30,top+245,0xFFEAF0F7,false);
        super.render(d,mx,my,delta);
    }
    @Override public boolean shouldPause(){return false;}
}