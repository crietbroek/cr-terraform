// created by Caine Rietbroek on 2026-12-02 at 01:25
// 905263
package nl.cainerietbroek.terraform;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TerraWandListener implements Listener {
    private static final long COOLDOWN_NANOS = 1_000_000_000L;

    private final TerraWandItem wands;
    private final TerraPainter painter;
    private final Registry<Biome> biomes;
    private final Map<UUID, Long> lastUses = new HashMap<>();

    public TerraWandListener(TerraWandItem wands, TerraPainter painter, Registry<Biome> biomes) {
        this.wands = wands;
        this.painter = painter;
        this.biomes = biomes;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK
                || event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        NamespacedKey targetKey = wands.targetOf(event.getItem());
        if (targetKey == null) {
            return;
        }

        Block clicked = event.getClickedBlock();
        if (clicked == null
                || event.getBlockFace() != BlockFace.UP
                || !clicked.getType().isSolid()) {
            return;
        }

        // Stop normal block interaction
        event.setUseInteractedBlock(Event.Result.DENY);
        event.setUseItemInHand(Event.Result.DENY);

        Player player = event.getPlayer();
        if (!player.hasPermission("terraform.use")) {
            player.sendMessage(
                    Component.text(
                            "You do not have permission to wiggle the wand", NamedTextColor.RED));
            return;
        }

        long now = System.nanoTime();
        Long previous = lastUses.get(player.getUniqueId());
        if (previous != null && now - previous < COOLDOWN_NANOS) {
            return;
        }

        Biome target = biomes.get(targetKey);
        if (target == null) {
            player.sendMessage(
                    Component.text("This wands biome is no longer available", NamedTextColor.RED));
            return;
        }

        try {
            int changed = painter.paint(player.getLocation(), target);
            lastUses.put(player.getUniqueId(), now);

            String message =
                    changed == 0
                            ? "This area already has the selected biome"
                            : "Changed the nearby biome to " + targetKey + ".";

            player.sendMessage(Component.text(message, NamedTextColor.GREEN));
        } catch (IllegalStateException exception) {
            player.sendMessage(Component.text(exception.getMessage(), NamedTextColor.RED));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastUses.remove(event.getPlayer().getUniqueId());
    }
}
