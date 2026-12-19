package de.autopickup;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class AutoPickupPlugin extends JavaPlugin {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private DataStore data;
    private ItemFactory items;
    private BukkitTask magnetTask;
    private BukkitTask claimTask;
    private final Map<UUID, Long> lastFullWarning = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();

        data = new DataStore(this);
        data.load();
        items = new ItemFactory(this);

        getServer().getPluginManager().registerEvents(new PickupListener(this), this);
        getServer().getPluginManager().registerEvents(new ClaimListener(this), this);
        getServer().getPluginManager().registerEvents(new GuiListener(this), this);

        PluginCommand cmd = getCommand("autopickup");
        if (cmd != null) {
            AutoPickupCommand handler = new AutoPickupCommand(this);
            cmd.setExecutor(handler);
            cmd.setTabCompleter(handler);
        }

        startMagnet();

        // Sicherheitsnetz: alle 1 Sekunde prüfen, ob jemand das Item im Inventar hat
        claimTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                claimItems(player);
            }
        }, 20L, 20L);
    }

    @Override
    public void onDisable() {
        if (magnetTask != null) {
            magnetTask.cancel();
        }
        if (claimTask != null) {
            claimTask.cancel();
        }
        if (data != null) {
            data.save();
        }
    }

    public void reload() {
        reloadConfig();
        startMagnet();
    }

    public DataStore data() {
        return data;
    }

    public ItemFactory items() {
        return items;
    }

    // ---------------------------------------------------------------- Status

    /** Hat der Spieler Auto-Pickup (eingelöst oder per Permission)? */
    public boolean hasPickup(Player player) {
        return data.owns(player.getUniqueId()) || player.hasPermission("autopickup.free");
    }

    /** Ist Auto-Pickup für diesen Spieler gerade aktiv? */
    public boolean isActiveFor(Player player) {
        if (!player.hasPermission("autopickup.use")) {
            return false;
        }
        if (getConfig().getStringList("disabled-worlds").contains(player.getWorld().getName())) {
            return false;
        }
        return hasPickup(player) && !data.isDisabled(player.getUniqueId());
    }

    /** Schaltet Auto-Pickup für den Spieler um (nur wenn freigeschaltet). */
    public void toggleFor(Player player) {
        if (!player.hasPermission("autopickup.use")) {
            bar(player, "no-permission");
            return;
        }
        if (!hasPickup(player)) {
            bar(player, "not-owned");
            return;
        }
        boolean nowOn = data.toggle(player.getUniqueId());
        bar(player, nowOn ? "toggled-on" : "toggled-off");
    }

    // ------------------------------------------------- Item automatisch einlösen

    /**
     * Sucht das Auto-Pickup-Item im Inventar (und auf dem Cursor), entfernt es
     * und schaltet Auto-Pickup dauerhaft frei.
     */
    public void claimItems(Player player) {
        if (player.hasPermission("autopickup.noclaim") || player.isOp()) {
            return;
        }
        PlayerInventory inventory = player.getInventory();
        boolean found = false;

        ItemStack[] contents = inventory.getContents();
        for (int i = 0; i < contents.length; i++) {
            if (items.isPickupItem(contents[i])) {
                inventory.setItem(i, null);
                found = true;
            }
        }
        if (items.isPickupItem(player.getItemOnCursor())) {
            player.setItemOnCursor(new ItemStack(Material.AIR));
            found = true;
        }

        if (found) {
            boolean alreadyOwned = data.owns(player.getUniqueId());
            data.grant(player.getUniqueId());
            bar(player, alreadyOwned ? "already-owned" : "redeemed");
            if (!alreadyOwned) {
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
            }
        }
    }

    // -------------------------------------------------------------- Helfer

    public Component component(String legacyText) {
        return LEGACY.deserialize(legacyText);
    }

    /** Kurze Meldung über der Hotbar (Actionbar). Ersetzungen als Paare: "%key%", "wert". */
    public void bar(Player player, String key, String... replacements) {
        String text = getConfig().getString("messages." + key, key);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace(replacements[i], replacements[i + 1]);
        }
        player.sendActionBar(component(text));
    }

    /** Chat-Nachricht für Admin-Befehle. Ersetzungen als Paare: "%key%", "wert". */
    public void send(CommandSender to, String key, String... replacements) {
        String text = getConfig().getString("messages." + key, "&cFehlende Nachricht: " + key);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace(replacements[i], replacements[i + 1]);
        }
        String prefix = getConfig().getString("messages.prefix", "");
        for (String line : text.split("\n")) {
            to.sendMessage(component(prefix + line));
        }
    }

    /** Gibt dem Spieler das Item; was nicht ins Inventar passt, wird vor seine Füße gelegt. */
    public void giveItem(Player player, int amount) {
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(items.create(amount));
        for (ItemStack stack : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), stack);
        }
    }

    /** Warnt höchstens alle 3 Sekunden vor vollem Inventar (Actionbar). */
    public void warnInventoryFull(Player player) {
        long now = System.currentTimeMillis();
        Long last = lastFullWarning.get(player.getUniqueId());
        if (last != null && now - last < 3000) {
            return;
        }
        lastFullWarning.put(player.getUniqueId(), now);
        bar(player, "inventory-full");
    }

    // -------------------------------------------------- Magnet (Generator-Drops)

    private void startMagnet() {
        if (magnetTask != null) {
            magnetTask.cancel();
            magnetTask = null;
        }
        final double radius = getConfig().getDouble("pickup.magnet-radius", 0.0);
        if (radius <= 0) {
            return;
        }
        long interval = Math.max(1L, getConfig().getLong("pickup.magnet-interval-ticks", 10L));

        magnetTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!isActiveFor(player)) {
                    continue;
                }
                for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
                    if (!(entity instanceof Item item)) {
                        continue;
                    }
                    // Items mit Pickup-Verzögerung (frisch gedroppt / von Gen-Plugin gesperrt) auslassen
                    if (item.getPickupDelay() > 0) {
                        continue;
                    }
                    // Von Spielern weggeworfene Items nicht einsaugen
                    if (item.getThrower() != null) {
                        continue;
                    }
                    ItemStack stack = item.getItemStack();
                    Map<Integer, ItemStack> leftover = player.getInventory().addItem(stack.clone());
                    if (leftover.isEmpty()) {
                        item.remove();
                    } else {
                        item.setItemStack(leftover.values().iterator().next());
                        warnInventoryFull(player);
                    }
                }
            }
        }, interval, interval);
    }
}
