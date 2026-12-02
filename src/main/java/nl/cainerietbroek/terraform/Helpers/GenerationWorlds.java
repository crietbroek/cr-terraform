// created by Caine Rietbroek on 2026-12-02 at 23:36
// 905263
package nl.cainerietbroek.terraform.Helpers;

import nl.cainerietbroek.terraform.Helpers.SingleBiomeProvider;

import org.bukkit.Bukkit;
import org.bukkit.GameRules;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.block.Biome;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class GenerationWorlds implements AutoCloseable {
    private static final int MAX_LOADED_TEMPLATES = 8;
    private final JavaPlugin plugin;
    private final Map<String, World> loaded = new HashMap<>();

    public GenerationWorlds(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public World baseline(World original) throws IOException {
        return get(original, null);
    }

    public World target(World original, Biome biome) throws IOException {
        if (!Set.of(
                        "minecraft:plains",
                        "minecraft:desert",
                        "minecraft:forest",
                        "minecraft:badlands",
                        "minecraft:savanna",
                        "minecraft:taiga",
                        "minecraft:snowy_plains")
                .contains(biome.getKey().toString())) {
            throw new IllegalArgumentException(
                    "Supported targets: plains, desert, forest, badlands, savanna, taiga,"
                            + " snowy_plains");
        }
        return get(original, biome);
    }

    // Iddentifies reference data saved on destination chunks
    public static String signature(World original) {
        return "terraform-three-way-v1\n"
                + Bukkit.getVersion()
                + "\n"
                + original.getUID()
                + "\n"
                + original.getSeed()
                + "\n"
                + original.getMinHeight()
                + ":"
                + original.getMaxHeight()
                + "\n"
                + "normal-overworld;structures="
                + original.canGenerateStructures()
                + "\n";
    }

    private World get(World original, Biome biome) throws IOException {
        if (!Bukkit.isPrimaryThread()) {
            throw new IllegalStateException("Create template worlds on the server thread.");
        }
        if (original.getEnvironment() != World.Environment.NORMAL
                || original.getGenerator() != null
                || original.getBiomeProvider() != null
                || !original.getPopulators().isEmpty()
                || original.getName().startsWith("terraform_template")) {
            throw new IllegalArgumentException("Use an ordiary vanilla Overworld test world");
        }
        String identity =
                signature(original)
                        + (biome == null
                                ? "original-biome-source\n"
                                : "fixed-biome=" + biome.getKey() + "/n");
        String name =
                "terraform_template_"
                        + UUID.nameUUIDFromBytes(identity.getBytes(StandardCharsets.UTF_8))
                                .toString()
                                .replace("-", "");
        World cached = loaded.get(name);
        if (cached != null) {
            return cached;
        }
        if (loaded.size() >= MAX_LOADED_TEMPLATES) {
            throw new IllegalStateException(
                    "Eight templates are loaded. Restart before adding another");
        }
        if (Bukkit.getWorld(name) != null) {
            throw new IllegalStateException("Template loaded outside this manager: " + name);
        }

        Path metadata = plugin.getDataFolder().toPath().resolve("templates");
        Files.createDirectories(metadata);
        Path marker = metadata.resolve(name + ".txt");
        Path folder = Bukkit.getWorldContainer().toPath().resolve(name);
        if (Files.exists(folder)) {
            if (!Files.isRegularFile(marker) || !Files.readString(marker).equals(identity)) {
                throw new IllegalStateException("Unrecognised template folder: " + name);
            }
        } else {
            Files.writeString(marker, identity);
        }

        WorldCreator creator =
                new WorldCreator(name)
                        .environment(World.Environment.NORMAL)
                        .type(WorldType.NORMAL)
                        .seed(original.getSeed())
                        .generateStructures(original.canGenerateStructures());
        // Baaseline keeps vanilla's original biome distribution
        if (biome != null) {
            creator.biomeProvider(new SingleBiomeProvider(biome));
        }

        World template = creator.createWorld();
        if (template == null) {
            throw new IllegalStateException("Could not create template " + name);
        }
        loaded.put(name, template);
        if (template.getSeed() != original.getSeed()
                || template.getEnvironment() != World.Environment.NORMAL
                || template.canGenerateStructures() != original.canGenerateStructures()
                || template.getMinHeight() != original.getMinHeight()
                || template.getMaxHeight() != original.getMaxHeight()) {
            throw new IllegalStateException("Template settings do not match the source world");
        }

        template.setGameRule(GameRules.SPAWN_MOBS, false);
        template.setGameRule(GameRules.RANDOM_TICK_SPEED, 0);
        template.setGameRule(GameRules.ADVANCE_TIME, false);
        template.setGameRule(GameRules.ADVANCE_WEATHER, false);

        return template;
    }

    @Override
    public void close() {
        if (!Bukkit.isPrimaryThread()) {
            throw new IllegalStateException("Unload templates on the server thread");
        }
        for (World world : loaded.values()) {
            if (!Bukkit.unloadWorld(world, true)) {
                plugin.getLogger().warning("Could not unload template" + world.getName());
            }
        }
        loaded.clear();
    }
}
