package de.autopickup;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

/** Klicks im Toggle-Menü: nichts darf rausgenommen werden, der Knopf schaltet um. */
public final class GuiListener implements Listener {

    private final AutoPickupPlugin plugin;

    public GuiListener(AutoPickupPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof ToggleGui gui)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        if (event.getSlot() != ToggleGui.BUTTON_SLOT) {
            return;
        }

        plugin.toggleFor(player);
        gui.render(player);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.0f);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof ToggleGui) {
            event.setCancelled(true);
        }
    }
}
