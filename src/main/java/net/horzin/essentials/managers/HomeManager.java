package net.horzin.essentials.managers;

import net.horzin.essentials.HorzinEssentials;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class HomeManager {

    private final HorzinEssentials plugin;
    private File dataFile;
    private FileConfiguration data;

    // uuid -> name -> location
    private final Map<UUID, Map<String, Location>> homes = new HashMap<>();

    public HomeManager(HorzinEssentials plugin) {
        this.plugin = plugin;
    }

    public void load() {
        dataFile = new File(plugin.getDataFolder(), "homes.yml");
        if (!dataFile.exists()) {
            try { dataFile.createNewFile(); } catch (IOException e) { e.printStackTrace(); }
        }
        data = YamlConfiguration.loadConfiguration(dataFile);

        for (String uuidStr : data.getKeys(false)) {
            UUID uuid = UUID.fromString(uuidStr);
            Map<String, Location> playerHomes = new HashMap<>();
            var section = data.getConfigurationSection(uuidStr);
            if (section == null) continue;
            for (String homeName : section.getKeys(false)) {
                var loc = section.getConfigurationSection(homeName);
                if (loc == null) continue;
                World world = Bukkit.getWorld(loc.getString("world", "world"));
                if (world == null) continue;
                playerHomes.put(homeName.toLowerCase(), new Location(
                        world,
                        loc.getDouble("x"),
                        loc.getDouble("y"),
                        loc.getDouble("z"),
                        (float) loc.getDouble("yaw"),
                        (float) loc.getDouble("pitch")
                ));
            }
            homes.put(uuid, playerHomes);
        }
    }

    public void save() {
        data = new YamlConfiguration();
        homes.forEach((uuid, map) -> map.forEach((name, loc) -> {
            String path = uuid + "." + name;
            data.set(path + ".world", loc.getWorld().getName());
            data.set(path + ".x", loc.getX());
            data.set(path + ".y", loc.getY());
            data.set(path + ".z", loc.getZ());
            data.set(path + ".yaw", loc.getYaw());
            data.set(path + ".pitch", loc.getPitch());
        }));
        try { data.save(dataFile); } catch (IOException e) { e.printStackTrace(); }
    }

    public Map<String, Location> getHomes(UUID uuid) {
        return homes.getOrDefault(uuid, Collections.emptyMap());
    }

    public Optional<Location> getHome(UUID uuid, String name) {
        return Optional.ofNullable(homes.getOrDefault(uuid, Collections.emptyMap()).get(name.toLowerCase()));
    }

    public boolean setHome(UUID uuid, String name, Location loc) {
        homes.computeIfAbsent(uuid, k -> new HashMap<>()).put(name.toLowerCase(), loc);
        save();
        return true;
    }

    public boolean deleteHome(UUID uuid, String name) {
        Map<String, Location> map = homes.get(uuid);
        if (map == null || !map.containsKey(name.toLowerCase())) return false;
        map.remove(name.toLowerCase());
        save();
        return true;
    }

    public int homeCount(UUID uuid) {
        return homes.getOrDefault(uuid, Collections.emptyMap()).size();
    }
}
