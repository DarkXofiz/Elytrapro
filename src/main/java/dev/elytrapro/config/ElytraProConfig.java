package dev.elytrapro.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.elytrapro.client.ElytraProClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ElytraProConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ElytraProConfig instance;

    private static final int CONFIG_VERSION = 13;

    /** Old config files are reset once so the new defaults take effect. */
    public int configVersion; // 0 when missing in an old file
    public boolean autoFirework = true;
    public boolean autoElytra = true;
    /** Right click (rocket in hand) on the ground: jump, open wings and fire. */
    public boolean launchFromGround = true;
    /** Minimum ticks between two automatic firework uses. */
    public int cooldownTicks = 20;
    /** Do not use another rocket while one launched by the player is still active. */
    public boolean skipIfBoosting = true;
    /** Ticks in the air (jump held) before Elytra opens. */
    public int minAirTicks = 0;
    /** Only try to open wings when moving downwards (older server rule). Off (default) = open instantly. On = only when falling (use if a server rejects instant open). */
    public boolean onlyWhenFalling = false;
    /** If true, Shift does not stop the rocket launch on trigger blocks. */
    public boolean allowWhileSneaking = true;
    /** Right click while standing inside a cobweb launches you (any crosshair target). */
    public boolean launchInsideCobweb = true;
    /** Rocket in hand + right click while looking at another player launches you. */
    public boolean triggerOnPlayer = true;
    /** How far away (blocks) a player may be for the player trigger. Vanilla reach is only about 3. */
    public double playerTriggerRange = 40.0;
    /** Rocket in hand + right click anywhere (air, ground, player) launches you, no target needed. */
    public boolean launchAnywhere = false;
    /** Shows the reason in the action bar when a right click with a rocket does or does not launch. */
    public boolean debug = false;
    /** If false, right click with a block in hand always places the block (vanilla). */
    public boolean triggerWithBlockInHand = false;
    /** Rocket in hand + right click on ANY block launches you (chests and doors included). */
    public boolean triggerOnAnyBlock = true;
    /** Velocity: ignore knockback the server sends to you. Off by default. */
    public boolean noVelocity = false;
    /** Velocity type, Cancel or Grim. Both behave the same, as in the original module. */
    public String noVelocityType = "Cancel";
    /** Velocity: also remove the push from explosions (damage, blocks and sounds stay). */
    public boolean noVelocityExplosions = true;
    /** Velocity: keep knockback working while gliding so rocket boosts are never touched. */
    public boolean noVelocityKeepGliding = true;
    /** PLACED blocks that launch you when you right-click them. */
    public List<String> triggerBlockTags = List.of(
            "minecraft:logs", "minecraft:planks", "minecraft:wooden_slabs", "minecraft:wooden_stairs",
            "minecraft:wooden_fences", "minecraft:base_stone_overworld", "minecraft:dirt", "minecraft:sand",
            "minecraft:leaves");
    public List<String> triggerBlocks = List.of(
            "minecraft:cobweb", "minecraft:bedrock", "minecraft:obsidian", "minecraft:netherrack",
            "minecraft:cobblestone", "minecraft:end_stone");

    private transient Set<Block> resolvedBlocks;
    private transient List<TagKey<Block>> resolvedTags;

    public static ElytraProConfig get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static ElytraProConfig load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("elytrapro.json");
        ElytraProConfig cfg = null;
        if (Files.exists(path)) {
            try (Reader r = Files.newBufferedReader(path)) {
                cfg = GSON.fromJson(r, ElytraProConfig.class);
            } catch (Exception e) {
                ElytraProClient.LOGGER.error("Could not read elytrapro.json, using defaults", e);
            }
        }
        boolean write = false;
        if (cfg == null || cfg.configVersion < CONFIG_VERSION) {
            cfg = new ElytraProConfig();
            cfg.configVersion = CONFIG_VERSION;
            write = true;
        }
        if (write) {
            try (Writer w = Files.newBufferedWriter(path)) {
                GSON.toJson(cfg, w);
            } catch (IOException e) {
                ElytraProClient.LOGGER.error("Could not write elytrapro.json", e);
            }
        }
        cfg.cooldownTicks = Math.max(10, cfg.cooldownTicks);
        cfg.minAirTicks = Math.max(0, cfg.minAirTicks);
        cfg.playerTriggerRange = Math.max(0.0, Math.min(128.0, cfg.playerTriggerRange));
        if (cfg.noVelocityType == null) cfg.noVelocityType = "Cancel";
        if (cfg.triggerBlockTags == null) cfg.triggerBlockTags = List.of();
        if (cfg.triggerBlocks == null) cfg.triggerBlocks = List.of();
        return cfg;
    }

    public void save() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("elytrapro.json");
        try (Writer w = Files.newBufferedWriter(path)) {
            GSON.toJson(this, w);
        } catch (IOException e) {
            ElytraProClient.LOGGER.error("Could not write elytrapro.json", e);
        }
    }

    private void resolve() {
        resolvedBlocks = new HashSet<>();
        resolvedTags = new ArrayList<>();
        for (String s : triggerBlocks) {
            Identifier id = Identifier.tryParse(s);
            if (id != null && Registries.BLOCK.containsId(id)) resolvedBlocks.add(Registries.BLOCK.get(id));
        }
        for (String s : triggerBlockTags) {
            Identifier id = Identifier.tryParse(s);
            if (id != null) resolvedTags.add(TagKey.of(RegistryKeys.BLOCK, id));
        }
    }

    public boolean isTriggerBlock(BlockState state) {
        if (resolvedBlocks == null) resolve();
        if (resolvedBlocks.contains(state.getBlock())) return true;
        // name based fallback: oak_planks, spruce_log, stripped_oak_wood and so on always count
        String path = Registries.BLOCK.getId(state.getBlock()).getPath();
        if (path.endsWith("_planks") || path.endsWith("_log") || path.endsWith("_wood")
                || path.endsWith("_stem") || path.endsWith("_hyphae")) return true;
        for (TagKey<Block> tag : resolvedTags) {
            if (state.isIn(tag)) return true;
        }
        return false;
    }
}
