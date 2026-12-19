package de.autopickup;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Speichert, wer Auto-Pickup dauerhaft besitzt und wer es gerade ausgeschaltet hat. */
public final class DataStore {

    private final AutoPickupPlugin plugin;
    private final File file;
    private final Set<UUID> owners = new HashSet<>();
    private final Set<UUID> disabled = new HashSet<>();

    public DataStore(AutoPickupPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data.yml");
    }

    public void load() {
        owners.clear();
        disabled.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        readInto(yaml.getStringList("owners"), owners);
        readInto(yaml.getStringList("disabled"), disabled);
    }

    private void readInto(List<String> raw, Set<UUID> target) {
        for (String entry : raw) {
            try {
                target.add(UUID.fromString(entry));
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Ungültige UUID in data.yml: " + entry);
            }
        }
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("owners", owners.stream().map(UUID::toString).toList());
        yaml.set("disabled", disabled.stream().map(UUID::toString).toList());
        try {
            plugin.getDataFolder().mkdirs();
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("data.yml konnte nicht gespeichert werden: " + e.getMessage());
        }
    }

    public boolean owns(UUID uuid) {
        return owners.contains(uuid);
    }

    public boolean isDisabled(UUID uuid) {
        return disabled.contains(uuid);
    }

    public void grant(UUID uuid) {
        if (owners.add(uuid)) {
            save();
        }
    }

    public void revoke(UUID uuid) {
        boolean changed = owners.remove(uuid);
        changed |= disabled.remove(uuid);
        if (changed) {
            save();
        }
    }

    /** Schaltet um und gibt zurück, ob Auto-Pickup danach AN ist. */
    public boolean toggle(UUID uuid) {
        boolean nowOn;
        if (disabled.remove(uuid)) {
            nowOn = true;
        } else {
            disabled.add(uuid);
            nowOn = false;
        }
        save();
        return nowOn;
    }
}
