// created by Caine Rietbroek on 2026-12-02 at 01:25
// 905263
package nl.cainerietbroek.terraform;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import nl.cainerietbroek.terraform.Helpers.GenerationWorlds;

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
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.EquipmentSlot;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TerraWandListener implements Listener {
    private static final long COOLDOWN_NANOS = 1_000_000_000L;

    private final TerraWandItem wands;
    private final TerrainRegenerator terrain;
    private final Registry<Biome> biomes;
    private final Map<UUID, Long> lastUses = new HashMap<>();

    public TerraWandListener(
            TerraWandItem wands, TerrainRegenerator terrain, Registry<Biome> biomes) {
        this.wands = wands;
        this.terrain = terrain;
        this.biomes = biomes;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        Block clicked = event.getClickedBlock();
        if (clicked != null && terrain.isReserved(clicked.getLocation())) {
            event.setUseInteractedBlock(Event.Result.DENY);
            event.setUseItemInHand(Event.Result.DENY);
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK
                || event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        NamespacedKey targetKey = wands.targetOf(event.getItem());
        if (targetKey == null
                || clicked == null
                || event.getBlockFace() != BlockFace.UP
                || !clicked.getType().isSolid()) {
            return;
        }

        event.setUseInteractedBlock(Event.Result.DENY);
        event.setUseItemInHand(Event.Result.DENY);
        Player player = event.getPlayer();
        if (!player.hasPermission("terraform.use")) {
            player.sendMessage(Component.text("Permission denied.", NamedTextColor.RED));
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
                    Component.text("This wand's biome is unavailable", NamedTextColor.RED));
            return;
        }

        try {
            var future = terrain.regenerate(player, target);
            lastUses.put(player.getUniqueId(), now);
            player.sendMessage(
                    Component.text("Generating terrain...", NamedTextColor.LIGHT_PURPLE));
            future.whenComplete((result, error) -> {
                if (!player.isOnline()) {
                    return;
                }
                if (error != null) {
                    player.sendMessage(
                            Component.text(
                                    "Terrain generation failed: "
                                            + error.getMessage()
                                            + "Check the server log for rollback status",
                                    NamedTextColor.RED));
                } else {
                    player.sendMessage(
                            Component.text(
                                    "Generated"
                                            + targetKey
                                            + ": "
                                            + result.changedBlocks()
                                            + " blocks changed, "
                                            + result.preservedBlocks()
                                            + " positions preserved, and "
                                            + result.changedBiomeCells()
                                            + " biome cells changed.",
                                    NamedTextColor.GREEN));
                }
            });
        } catch (RuntimeException exception) {
            player.sendMessage(
                    Component.text(
                            "Cannot start terrain generation: " + exception.getMessage(),
                            NamedTextColor.RED));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (terrain.isReserved(event.getTo())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        if (terrain.isReserved(event.getTo())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (terrain.isReserved(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onQuit(PlayerQuitEvent event) {
        lastUses.remove(event.getPlayer().getUniqueId());
    }
}
