package dev.lexy.client;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class LexyConfig {
    public boolean hudEnabled = true;
    public boolean showFps = true, showCoordinates = true, showDirection = true;
    public boolean showPing = true, showKeystrokes = true, showArmor = true, showCps = true, showSupplies = true;
    public int fpsX=10, fpsY=10, coordsX=10, coordsY=52, pingX=10, pingY=94;
    public int keysX=10, keysY=136, armorX=10, armorY=230, cpsX=10, cpsY=276, suppliesX=10, suppliesY=318;
    public float hudScale=1.0f;
    private Path file() { return FabricLoader.getInstance().getConfigDir().resolve("lexy-client.properties"); }
    public void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) {
            p.load(r);
            hudEnabled=b(p,"hud.enabled",true); showFps=b(p,"hud.fps",true);
            showCoordinates=b(p,"hud.coordinates",true); showDirection=b(p,"hud.direction",true);
            showPing=b(p,"hud.ping",true); showKeystrokes=b(p,"hud.keystrokes",true);
            showArmor=b(p,"hud.armor",true); showCps=b(p,"hud.cps",true); showSupplies=b(p,"hud.supplies",true);
            fpsX=i(p,"widget.fps.x",10); fpsY=i(p,"widget.fps.y",10);
            coordsX=i(p,"widget.coordinates.x",10); coordsY=i(p,"widget.coordinates.y",52);
            pingX=i(p,"widget.ping.x",10); pingY=i(p,"widget.ping.y",94);
            keysX=i(p,"widget.keys.x",10); keysY=i(p,"widget.keys.y",136);
            armorX=i(p,"widget.armor.x",10); armorY=i(p,"widget.armor.y",230);
            cpsX=i(p,"widget.cps.x",10); cpsY=i(p,"widget.cps.y",276);
            suppliesX=i(p,"widget.supplies.x",10); suppliesY=i(p,"widget.supplies.y",318);
            hudScale=Math.max(.75f,Math.min(1.35f,f(p,"hud.scale",1f)));
        } catch (NoSuchFileException e) { save(); }
        catch (Exception e) { System.err.println("[Lexy Client] Settings could not be loaded: "+e.getMessage()); }
    }
    private static boolean b(Properties p,String k,boolean d){return Boolean.parseBoolean(p.getProperty(k,Boolean.toString(d)));}
    private static int i(Properties p,String k,int d){try{return Integer.parseInt(p.getProperty(k,Integer.toString(d)));}catch(Exception e){return d;}}
    private static float f(Properties p,String k,float d){try{return Float.parseFloat(p.getProperty(k,Float.toString(d)));}catch(Exception e){return d;}}
    public void save() {
        Properties p=new Properties();
        p.setProperty("hud.enabled",Boolean.toString(hudEnabled)); p.setProperty("hud.fps",Boolean.toString(showFps));
        p.setProperty("hud.coordinates",Boolean.toString(showCoordinates)); p.setProperty("hud.direction",Boolean.toString(showDirection));
        p.setProperty("hud.ping",Boolean.toString(showPing)); p.setProperty("hud.keystrokes",Boolean.toString(showKeystrokes));
        p.setProperty("hud.armor",Boolean.toString(showArmor)); p.setProperty("hud.cps",Boolean.toString(showCps));
        p.setProperty("hud.supplies",Boolean.toString(showSupplies));
        p.setProperty("widget.fps.x",Integer.toString(fpsX)); p.setProperty("widget.fps.y",Integer.toString(fpsY));
        p.setProperty("widget.coordinates.x",Integer.toString(coordsX)); p.setProperty("widget.coordinates.y",Integer.toString(coordsY));
        p.setProperty("widget.ping.x",Integer.toString(pingX)); p.setProperty("widget.ping.y",Integer.toString(pingY));
        p.setProperty("widget.keys.x",Integer.toString(keysX)); p.setProperty("widget.keys.y",Integer.toString(keysY));
        p.setProperty("widget.armor.x",Integer.toString(armorX)); p.setProperty("widget.armor.y",Integer.toString(armorY));
        p.setProperty("widget.cps.x",Integer.toString(cpsX)); p.setProperty("widget.cps.y",Integer.toString(cpsY));
        p.setProperty("widget.supplies.x",Integer.toString(suppliesX)); p.setProperty("widget.supplies.y",Integer.toString(suppliesY));
        p.setProperty("hud.scale",Float.toString(hudScale));
        try {
            Files.createDirectories(file().getParent());
            Path tmp=file().resolveSibling("lexy-client.properties.tmp");
            try(Writer w=Files.newBufferedWriter(tmp)){p.store(w,"Lexy Client settings");}
            try{Files.move(tmp,file(),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException e){Files.move(tmp,file(),StandardCopyOption.REPLACE_EXISTING);}
        } catch(IOException e){System.err.println("[Lexy Client] Settings could not be saved: "+e.getMessage());}
    }
    public void resetLayout() {
        fpsX=10;fpsY=10;coordsX=10;coordsY=52;pingX=10;pingY=94;keysX=10;keysY=136;
        armorX=10;armorY=230;cpsX=10;cpsY=276;suppliesX=10;suppliesY=318;hudScale=1f;save();
    }
}