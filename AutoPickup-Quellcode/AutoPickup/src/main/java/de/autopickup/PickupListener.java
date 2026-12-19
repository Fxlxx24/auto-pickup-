package de.autopickup;

import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Steckt Block-Drops, Mob-Drops und XP direkt ins Inventar. */
public final class PickupListener implements Listener {

    private final AutoPickupPlugin plugin;

    public PickupListener(AutoPickupPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockDrop(BlockDropItemEvent event) {
        if (!plugin.getConfig().getBoolean("pickup.blocks", true)) {
            return;
        }
        Player player = event.getPlayer();
        if (!plugin.isActiveFor(player)) {
            return;
        }

        boolean full = false;
        Iterator<Item> iterator = event.getItems().iterator();
        while (iterator.hasNext()) {
            Item item = iterator.next();
            Map<Integer, ItemStack> leftover = player.getInventory().addItem(item.getItemStack().clone());
            if (leftover.isEmpty()) {
                iterator.remove();
            } else {
                // Rest bleibt als normaler Drop liegen
                item.setItemStack(leftover.values().iterator().next());
                full = true;
            }
        }
        if (full) {
            plugin.warnInventoryFull(player);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreakXp(BlockBreakEvent event) {
        if (!plugin.getConfig().getBoolean("pickup.xp", true)) {
            return;
        }
        Player player = event.getPlayer();
        if (!plugin.isActiveFor(player)) {
            return;
        }
        int xp = event.getExpToDrop();
        if (xp > 0) {
            player.giveExp(xp);
            event.setExpToDrop(0);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMobDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Player) {
            return;
        }
        Player killer = event.getEntity().getKiller();
        if (killer == null || !plugin.isActiveFor(killer)) {
            return;
        }

        if (plugin.getConfig().getBoolean("pickup.mobs", true)) {
            List<ItemStack> leftovers = new ArrayList<>();
            for (ItemStack drop : event.getDrops()) {
                leftovers.addAll(killer.getInventory().addItem(drop.clone()).values());
            }
            event.getDrops().clear();
            event.getDrops().addAll(leftovers);
            if (!leftovers.isEmpty()) {
                plugin.warnInventoryFull(killer);
            }
        }

        if (plugin.getConfig().getBoolean("pickup.xp", true)) {
            int xp = event.getDroppedExp();
            if (xp > 0) {
                killer.giveExp(xp);
                event.setDroppedExp(0);
            }
        }
    }
}
