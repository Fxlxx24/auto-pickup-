package de.autopickup;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

/** Baut das Auto-Pickup-Item und erkennt es wieder (über einen versteckten Marker im Item). */
public final class ItemFactory {

    private final AutoPickupPlugin plugin;
    private final NamespacedKey key;

    public ItemFactory(AutoPickupPlugin plugin) {
        this.plugin = plugin;
        this.key = new NamespacedKey(plugin, "autopickup_item");
    }

    public ItemStack create(int amount) {
        FileConfiguration config = plugin.getConfig();

        Material material = Material.matchMaterial(config.getString("item.material", "NETHER_STAR"));
        if (material == null || !material.isItem()) {
            material = Material.NETHER_STAR;
        }

        ItemStack stack = new ItemStack(material, Math.max(1, amount));
        ItemMeta meta = stack.getItemMeta();

        meta.displayName(noItalic(plugin.component(config.getString("item.name", "&6&lAuto-Pickup"))));

        List<Component> lore = new ArrayList<>();
        for (String line : config.getStringList("item.lore")) {
            lore.add(noItalic(plugin.component(line)));
        }
        meta.lore(lore);

        if (config.getBoolean("item.glow", true)) {
            meta.setEnchantmentGlintOverride(true);
        }

        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        stack.setItemMeta(meta);
        return stack;
    }

    public boolean isPickupItem(ItemStack stack) {
        if (stack == null || !stack.hasItemMeta()) {
            return false;
        }
        return stack.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    private Component noItalic(Component component) {
        return component.decoration(TextDecoration.ITALIC, false);
    }
}
