package de.autopickup;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AutoPickupCommand implements TabExecutor {

    private final AutoPickupPlugin plugin;

    public AutoPickupCommand(AutoPickupPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            openMenu(sender);
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "toggle" -> toggle(sender);
            case "give" -> give(sender, args);
            case "grant" -> grantOrRevoke(sender, args, true);
            case "revoke" -> grantOrRevoke(sender, args, false);
            case "reload" -> reload(sender);
            default -> openMenu(sender);
        }
        return true;
    }

    // ------------------------------------------------------------ Spieler

    /** /autopickup öffnet das Toggle-Menü. */
    private void openMenu(CommandSender sender) {
        if (sender instanceof Player player) {
            new ToggleGui(plugin, player).open(player);
        } else {
            plugin.send(sender, "usage-admin");
        }
    }

    /** /autopickup toggle schaltet direkt um. */
    private void toggle(CommandSender sender) {
        if (sender instanceof Player player) {
            plugin.toggleFor(player);
        } else {
            plugin.send(sender, "usage-admin");
        }
    }

    // -------------------------------------------------------------- Admin

    private void give(CommandSender sender, String[] args) {
        if (!sender.hasPermission("autopickup.admin")) {
            plugin.send(sender, "no-permission");
            return;
        }
        if (args.length < 2) {
            plugin.send(sender, "usage-admin");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            plugin.send(sender, "player-not-found");
            return;
        }
        int amount = 1;
        if (args.length >= 3) {
            try {
                amount = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                plugin.send(sender, "invalid-amount");
                return;
            }
            if (amount < 1 || amount > 64) {
                plugin.send(sender, "invalid-amount");
                return;
            }
        }
        plugin.giveItem(target, amount);
        plugin.send(sender, "given", "%amount%", String.valueOf(amount), "%player%", target.getName());
    }

    private void grantOrRevoke(CommandSender sender, String[] args, boolean grant) {
        if (!sender.hasPermission("autopickup.admin")) {
            plugin.send(sender, "no-permission");
            return;
        }
        if (args.length < 2) {
            plugin.send(sender, "usage-admin");
            return;
        }
        OfflinePlayer target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            target = Bukkit.getOfflinePlayerIfCached(args[1]);
        }
        if (target == null) {
            plugin.send(sender, "player-not-found");
            return;
        }
        String name = target.getName() != null ? target.getName() : args[1];
        if (grant) {
            plugin.data().grant(target.getUniqueId());
            plugin.send(sender, "granted", "%player%", name);
        } else {
            plugin.data().revoke(target.getUniqueId());
            plugin.send(sender, "revoked", "%player%", name);
        }
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission("autopickup.admin")) {
            plugin.send(sender, "no-permission");
            return;
        }
        plugin.reload();
        plugin.send(sender, "reloaded");
    }

    // ------------------------------------------------------------ Tab-Complete

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<>();
        boolean admin = sender.hasPermission("autopickup.admin");

        if (args.length == 1) {
            List<String> options = new ArrayList<>(List.of("toggle"));
            if (admin) {
                options.addAll(List.of("give", "grant", "revoke", "reload"));
            }
            StringUtil.copyPartialMatches(args[0], options, result);
        } else if (args.length == 2 && admin) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            if (sub.equals("give") || sub.equals("grant") || sub.equals("revoke")) {
                List<String> names = new ArrayList<>();
                for (Player online : Bukkit.getOnlinePlayers()) {
                    names.add(online.getName());
                }
                StringUtil.copyPartialMatches(args[1], names, result);
            }
        }
        return result;
    }
}
