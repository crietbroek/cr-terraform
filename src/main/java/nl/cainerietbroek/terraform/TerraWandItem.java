// created by Caine Rietbroek on 2026-12-02 at 00:31
// 905263
package nl.cainerietbroek.terraform;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class TerraWandItem {
    private final NamespacedKey wandKey;
    private final NamespacedKey biomeKey;

    public TerraWandItem(JavaPlugin plugin) {
        wandKey = new NamespacedKey(plugin, "terra_wand");
        biomeKey = new NamespacedKey(plugin, "target_biome");
    }

    public ItemStack create(NamespacedKey target) {
        ItemStack item = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(
                Component.text("Terrawand", NamedTextColor.BLACK)
                        .decoration(TextDecoration.ITALIC, false));
        meta.lore(
                List.of(
                        Component.text("Biome: " + target, NamedTextColor.GRAY)
                                .decoration(TextDecoration.ITALIC, false),
                        Component.text(
                                        "Right-click the ground. Radius: "
                                                + TerraformSettings.RADIUS
                                                + " blocks.",
                                        NamedTextColor.GRAY)
                                .decoration(TextDecoration.ITALIC, false)));

        meta.getPersistentDataContainer().set(wandKey, PersistentDataType.BYTE, (byte) 1);
        meta.getPersistentDataContainer()
                .set(biomeKey, PersistentDataType.STRING, target.toString());

        item.setItemMeta(meta);
        return item;
    }

    public NamespacedKey targetOf(ItemStack item) {
        if (item == null || item.getType() != Material.BLACK_DYE || !item.hasItemMeta()) {
            return null;
        }

        ItemMeta meta = item.getItemMeta();
        Byte marker = meta.getPersistentDataContainer().get(wandKey, PersistentDataType.BYTE);
        if (marker == null || marker != (byte) 1) {
            return null;
        }

        String target = meta.getPersistentDataContainer().get(biomeKey, PersistentDataType.STRING);

        return target == null ? null : NamespacedKey.fromString(target);
    }
}
