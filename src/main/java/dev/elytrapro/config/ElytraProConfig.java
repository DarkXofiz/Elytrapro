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
    /** Minimum ticks between two rockets on normal triggers (cobweb, player, other blocks). */
    public int cooldownTicks = 20;
    /** Normal triggers: wait until the current rocket has burned out (its normal duration). */
    public boolean skipIfBoosting = true;
    /**
     * FAST MODE, only on fastTriggerBlocks / fastTriggerBlockTags (all wood and bedrock): minimum ticks
     * between two rockets. 0 = every click, even several per tick. Rockets never wait for the previous
     * one and every rocket still burns for its own normal duration.
     */
    public int fastCooldownTicks = 2;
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
    /** Rocket in hand + right click on ANY block launches you (wood and bedrock stay in fast mode). */
    public boolean triggerOnAnyBlock = true;
    /** Shows the reason in the action bar when a right click with a rocket does or does not launch. */
    public boolean debug = true;
    /** If false, right click with a block in hand always places the block (vanilla). */
    public boolean triggerWithBlockInHand = false;
    /** FAST MODE blocks: all wood and bedrock. Right-click them with a rocket for rapid-fire rockets. */
    public List<String> fastTriggerBlockTags = List.of(
            "minecraft:logs", "minecraft:logs_that_burn", "minecraft:bamboo_blocks", "minecraft:planks",
            "minecraft:wooden_slabs", "minecraft:wooden_stairs", "minecraft:wooden_fences",
            "minecraft:fence_gates", "minecraft:wooden_doors", "minecraft:wooden_trapdoors",
            "minecraft:wooden_buttons", "minecraft:wooden_pressure_plates", "minecraft:standing_signs",
            "minecraft:wall_signs", "minecraft:all_signs", "minecraft:all_hanging_signs",
            "minecraft:ceiling_hanging_signs", "minecraft:wall_hanging_signs");
    public List<String> fastTriggerBlocks = List.of(
            "minecraft:bedrock", "minecraft:crafting_table", "minecraft:chest", "minecraft:trapped_chest",
            "minecraft:barrel", "minecraft:bookshelf", "minecraft:chiseled_bookshelf", "minecraft:note_block",
            "minecraft:jukebox", "minecraft:composter", "minecraft:lectern", "minecraft:loom",
            "minecraft:cartography_table", "minecraft:fletching_table", "minecraft:smithing_table",
            "minecraft:daylight_detector", "minecraft:mangrove_roots", "minecraft:muddy_mangrove_roots");
    /** NORMAL mode blocks: they launch you, but one rocket at a time (waits for burn out). */
    public List<String> triggerBlockTags = List.of(
            "minecraft:base_stone_overworld", "minecraft:dirt", "minecraft:sand", "minecraft:leaves");
    public List<String> triggerBlocks = List.of(
            "minecraft:cobweb", "minecraft:obsidian", "minecraft:netherrack",
            "minecraft:cobblestone", "minecraft:end_stone");

    private transient Set<Block> resolvedBlocks;
    private transient List<TagKey<Block>> resolvedTags;
    private transient Set<Block> resolvedFastBlocks;
    private transient List<TagKey<Block>> resolvedFastTags;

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
        cfg.cooldownTicks = Math.max(0, cfg.cooldownTicks);
        cfg.minAirTicks = Math.max(0, cfg.minAirTicks);
        cfg.fastCooldownTicks = Math.max(0, cfg.fastCooldownTicks);
        if (cfg.fastTriggerBlockTags == null) cfg.fastTriggerBlockTags = List.of();
        if (cfg.fastTriggerBlocks == null) cfg.fastTriggerBlocks = List.of();
        cfg.playerTriggerRange = Math.max(0.0, Math.min(128.0, cfg.playerTriggerRange));
        if (cfg.triggerBlockTags == null) cfg.triggerBlockTags = List.of();
        if (cfg.triggerBlocks == null) cfg.triggerBlocks = List.of();
        return cfg;
    }

    private static void resolveInto(List<String> blocks, List<String> tags, Set<Block> outBlocks, List<TagKey<Block>> outTags) {
        for (String s : blocks) {
            Identifier id = Identifier.tryParse(s);
            if (id != null && Registries.BLOCK.containsId(id)) outBlocks.add(Registries.BLOCK.get(id));
        }
        for (String s : tags) {
            Identifier id = Identifier.tryParse(s);
            if (id != null) outTags.add(TagKey.of(RegistryKeys.BLOCK, id));
        }
    }

    private void resolve() {
        resolvedBlocks = new HashSet<>();
        resolvedTags = new ArrayList<>();
        resolveInto(triggerBlocks, triggerBlockTags, resolvedBlocks, resolvedTags);
        resolvedFastBlocks = new HashSet<>();
        resolvedFastTags = new ArrayList<>();
        resolveInto(fastTriggerBlocks, fastTriggerBlockTags, resolvedFastBlocks, resolvedFastTags);
    }

    private static boolean matches(BlockState state, Set<Block> blocks, List<TagKey<Block>> tags) {
        if (blocks.contains(state.getBlock())) return true;
        for (TagKey<Block> tag : tags) {
            if (state.isIn(tag)) return true;
        }
        return false;
    }

    /** Wood and bedrock: rapid-fire rockets. */
    public boolean isFastBlock(BlockState state) {
        if (resolvedFastBlocks == null) resolve();
        return matches(state, resolvedFastBlocks, resolvedFastTags);
    }

    /** Any block that launches you (fast blocks included). */
    public boolean isTriggerBlock(BlockState state) {
        if (resolvedBlocks == null) resolve();
        return isFastBlock(state) || matches(state, resolvedBlocks, resolvedTags);
    }
}
