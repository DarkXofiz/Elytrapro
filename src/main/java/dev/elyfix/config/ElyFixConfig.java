package dev.elyfix.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.elyfix.client.ElyFixClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ElyFixConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ElyFixConfig instance;

    private static final int CONFIG_VERSION = 13;

    /** Old config files are reset once so the new defaults take effect. */
    public int configVersion; // 0 when missing in an old file
    public boolean autoFirework = true;
    public boolean autoElytra = true;
    /** Right click (rocket in hand) on the ground: jump, open wings and fire. */
    public boolean launchFromGround = true;
    /** Minimum ticks between two automatic firework uses. */
    public int cooldownTicks = 0;
    /** Do not use another rocket while one launched by the player is still active. */
    public boolean skipIfBoosting = false;
    /** Ticks in the air (jump held) before Elytra opens. */
    public int minAirTicks = 0;
    /** Only try to open wings when moving downwards (older server rule). Off (default) = open instantly. On = only when falling (use if a server rejects instant open). */
    public boolean onlyWhenFalling = false;
    /** If true, Shift does not stop the rocket launch on trigger blocks. */
    public boolean allowWhileSneaking = true;
    /** Right click while standing inside a cobweb launches you (any crosshair target). */
    public boolean launchInsideCobweb = false;
    /** Rocket in hand + right click while looking at another player launches you. */
    public boolean triggerOnPlayer = true;
    /** How far away (blocks) a player may be for the player trigger. Vanilla reach is only about 3. */
    public double playerTriggerRange = 40.0;
    /** While stuck in a cobweb, quick repeated right clicks fire more rockets: webMinRockets up to webMaxRockets. */
    public int webMinRockets = 2;
    public int webMaxRockets = 6;
    /** Shows the reason in the action bar when a right click with a rocket does or does not launch. */
    public boolean debug = false;
    /** If false, right click with a block in hand always places the block (vanilla). */
    public boolean triggerWithBlockInHand = false;
    /** Velocity: ignore knockback the server sends to you. Off by default. */
    public boolean noVelocity = false;
    /** Velocity type, Cancel or Grim. Both behave the same, as in the original module. */
    public String noVelocityType = "Cancel";
    /** Velocity: also remove the push from explosions (damage, blocks and sounds stay). */
    public boolean noVelocityExplosions = true;
    /** Velocity: keep knockback working while gliding so rocket boosts are never touched. */
    public boolean noVelocityKeepGliding = true;
    /** PLACED blocks that launch you when you right-click them (rocket in hand). Only these. */
    public List<String> triggerBlocks = List.of("minecraft:oak_planks", "minecraft:bedrock");

    private transient Set<Block> resolvedBlocks;

    public static ElyFixConfig get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static ElyFixConfig load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("elyfix.json");
        ElyFixConfig cfg = null;
        if (Files.exists(path)) {
            try (Reader r = Files.newBufferedReader(path)) {
                cfg = GSON.fromJson(r, ElyFixConfig.class);
            } catch (Exception e) {
                ElyFixClient.LOGGER.error("Could not read elyfix.json, using defaults", e);
            }
        }
        boolean write = false;
        if (cfg == null || cfg.configVersion < CONFIG_VERSION) {
            cfg = new ElyFixConfig();
            cfg.configVersion = CONFIG_VERSION;
            write = true;
        }
        if (write) {
            try (Writer w = Files.newBufferedWriter(path)) {
                GSON.toJson(cfg, w);
            } catch (IOException e) {
                ElyFixClient.LOGGER.error("Could not write elyfix.json", e);
            }
        }
        cfg.cooldownTicks = Math.max(0, cfg.cooldownTicks);
        cfg.minAirTicks = Math.max(0, cfg.minAirTicks);
        cfg.webMinRockets = Math.max(1, Math.min(6, cfg.webMinRockets));
        cfg.webMaxRockets = Math.max(cfg.webMinRockets, Math.min(6, cfg.webMaxRockets));
        cfg.playerTriggerRange = Math.max(0.0, Math.min(128.0, cfg.playerTriggerRange));
        if (cfg.noVelocityType == null) cfg.noVelocityType = "Cancel";
        if (cfg.triggerBlocks == null) cfg.triggerBlocks = List.of();
        return cfg;
    }

    public void save() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("elyfix.json");
        try (Writer w = Files.newBufferedWriter(path)) {
            GSON.toJson(this, w);
        } catch (IOException e) {
            ElyFixClient.LOGGER.error("Could not write elyfix.json", e);
        }
    }

    private void resolve() {
        resolvedBlocks = new HashSet<>();
        for (String s : triggerBlocks) {
            Identifier id = Identifier.tryParse(s);
            if (id != null && Registries.BLOCK.containsId(id)) resolvedBlocks.add(Registries.BLOCK.get(id));
        }
    }

    public boolean isTriggerBlock(BlockState state) {
        if (resolvedBlocks == null) resolve();
        return resolvedBlocks.contains(state.getBlock());
    }
}
