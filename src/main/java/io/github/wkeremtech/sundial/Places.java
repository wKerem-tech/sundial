package io.github.wkeremtech.sundial;

import java.nio.file.Path;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.world.level.storage.LevelResource;

/** Names the world or server the player is in, so each one keeps its own data. */
public final class Places {
    private Places() {
    }

    /** "" when the player is not in a world. */
    public static String world() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return "";
        if (mc.getSingleplayerServer() != null) {
            Path root = mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
            return "world:" + root.getFileName();
        }
        ServerData server = mc.getCurrentServer();
        return "server:" + (server == null ? "unknown" : server.ip.toLowerCase(Locale.ROOT));
    }

    public static String dimension() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? "" : mc.level.dimension().identifier().toString();
    }

    public static Path config(String file) {
        return FabricLoader.getInstance().getConfigDir().resolve("sundial").resolve(file);
    }
}
