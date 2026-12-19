package de.autopickup;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

/** Kleines Menü mit einem einzigen Knopf: Auto-Pickup an/aus. */
public final class ToggleGui implements InventoryHolder {

    public static final int BUTTON_SLOT = 13;

    private final AutoPickupPlugin plugin;
    private final Inventory inventory;

    public ToggleGui(AutoPickupPlugin plugin, Player player) {
        this.plugin = plugin;
        String title = plugin.getConfig().getString("gui.title", "&6Auto-Pickup");
        this.inventory = Bukkit.createInventory(this, 27, plugin.component(title));
        render(player);
    }

    public void open(Player player) {
        player.openInventory(inventory);
    }

    /** Zeichnet das Menü neu (Füllung + Knopf je nach Status). */
    public void render(Player player) {
        ItemStack filler = named(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            inventory.setItem(slot, filler);
        }

        var config = plugin.getConfig();
        ItemStack button;
        if (!plugin.hasPickup(player)) {
            button = named(Material.BARRIER,
                    config.getString("gui.locked-name", "&c&lNicht freigeschaltet"),
                    List.of(config.getString("gui.locked-lore", "")));
        } else if (plugin.data().isDisabled(player.getUniqueId())) {
            button = named(Material.RED_DYE,
                    config.getString("gui.off-name", "&c&lAuto-Pickup: AUS"),
                    List.of(config.getString("gui.toggle-lore", "")));
        } else {
            button = named(Material.LIME_DYE,
                    config.getString("gui.on-name", "&a&lAuto-Pickup: AN"),
                    List.of(config.getString("gui.toggle-lore", "")));
        }
        inventory.setItem(BUTTON_SLOT, button);
    }

    private ItemStack named(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(noItalic(plugin.component(name)));
        List<Component> lines = lore.stream()
                .filter(line -> !line.isEmpty())
                .map(line -> noItalic(plugin.component(line)))
                .toList();
        meta.lore(lines);
        stack.setItemMeta(meta);
        return stack;
    }

    private Component noItalic(Component component) {
        return component.decoration(TextDecoration.ITALIC, false);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
