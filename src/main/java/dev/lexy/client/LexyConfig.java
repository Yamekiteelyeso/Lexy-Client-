package dev.lexy.client;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class LexyConfig {
    public boolean hudEnabled = true;
    public int hudX = 8, hudY = 8;
    private Path file() { return FabricLoader.getInstance().getConfigDir().resolve("lexy-client.properties"); }
    public void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) {
            p.load(r);
            hudEnabled = Boolean.parseBoolean(p.getProperty("hud.enabled", "true"));
            hudX = Integer.parseInt(p.getProperty("hud.x", "8"));
            hudY = Integer.parseInt(p.getProperty("hud.y", "8"));
        } catch (NoSuchFileException ignored) { save(); }
        catch (Exception ignored) { hudEnabled = true; hudX = 8; hudY = 8; }
    }
    public void save() {
        Properties p = new Properties();
        p.setProperty("hud.enabled", Boolean.toString(hudEnabled));
        p.setProperty("hud.x", Integer.toString(hudX));
        p.setProperty("hud.y", Integer.toString(hudY));
        try { Files.createDirectories(file().getParent()); Path temp = file().resolveSibling("lexy-client.properties.tmp");
            try (Writer w = Files.newBufferedWriter(temp)) { p.store(w, "Lexy Client settings"); }
            try { Files.move(temp, file(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException e) { Files.move(temp, file(), StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException e) { System.err.println("[Lexy Client] Could not save settings: " + e.getMessage()); }
    }
}
