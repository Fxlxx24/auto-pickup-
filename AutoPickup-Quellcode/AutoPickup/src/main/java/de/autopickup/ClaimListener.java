package de.autopickup;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Löst das Auto-Pickup-Item sofort ein, sobald ein Spieler es bekommt
 * (Shopkeepers-Kauf, Aufheben, Inventar-Klick, Login).
 * Die Prüfung läuft einen Tick später, damit das Item schon im Inventar liegt.
 */
public final class ClaimListener implements Listener {

    private final AutoPickupPlugin plugin;

    public ClaimListener(AutoPickupPlugin plugin) {
        this.plugin = plugin;
    }

    private void claimNextTick(Player player) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                plugin.claimItems(player);
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        claimNextTick(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            claimNextTick(player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player) {
            claimNextTick(player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player) {
            claimNextTick(player);
        }
    }

    /** Das Item darf nie als Block platziert werden. */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlace(BlockPlaceEvent event) {
        if (plugin.items().isPickupItem(event.getItemInHand())) {
            event.setCancelled(true);
        }
    }
}
