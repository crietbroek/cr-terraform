// created by Caine Rietbroek on 2026-12-02 at 01:48
// 905263
package nl.cainerietbroek.terraform;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.Biome;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class TerraFormPlugin extends JavaPlugin {
    private BiomeWandItem wands;
    private Registry<Biome> biomes;

    @Override
    public void onEnable() {
        biomes = RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME);
        wands = new BiomeWandItem(this);

        getServer()
                .getPluginManager()
                .registerEvents(new TerraWandListener(wands, new TerraPainter(), biomes), this);

        PluginCommand command =
                Objects.requireNonNull(
                        getCommand("terrawand"), "Terrawand is missing from plugin.yml");
        command.setExecutor(this);
        command.setTabCompleter(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("terraform.wand")) {
            sender.sendMessage(Component.text("Permission denied.", NamedTextColor.RED));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Run this command as a player."));
            return true;
        }
        if (args.length > 1) {
            return false;
        }

        String name = args.length == 0 ? "plains" : args[0].toLowerCase(Locale.ROOT);
        NamespacedKey target = NamespacedKey.fromString(name);

        if (target == null || biomes.get(target) == null) {
            player.sendMessage(
                    Component.text("Unknown biome. try /terrawand desert", NamedTextColor.RED));
            return true;
        }
        if (!player.getInventory().addItem(wands.create(target)).isEmpty()) {
            player.sendMessage(
                    Component.text(
                            "Your inventory is full. Make room and try again.",
                            NamedTextColor.RED));
            return true;
        }

        player.sendMessage(
                Component.text(
                        "Wand resceived. Right-click the ground to apply " + target + ".",
                        NamedTextColor.GREEN));
        return true;
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("terraform.wand") || args.length != 1) {
            return List.of();
        }

        String prefix = args[0].toLowerCase(Locale.ROOT);
        return biomes.keyStream()
                .map(NamespacedKey::toString)
                .filter(key -> key.startsWith(prefix) || key.startsWith("minecraft:" + prefix))
                .sorted()
                .toList();
    }
}
