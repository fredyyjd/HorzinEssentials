package net.horzin.essentials.commands;

import net.horzin.essentials.C;
import net.horzin.essentials.HorzinEssentials;
import net.horzin.essentials.managers.HomeManager;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.StringJoiner;

public class HomeCommand implements CommandExecutor {

    private final HorzinEssentials plugin;
    private final HomeManager mgr;

    public HomeCommand(HorzinEssentials plugin) {
        this.plugin = plugin;
        this.mgr    = plugin.getHomeManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage(C.PREFIX + C.RED + "Players only.");
            return true;
        }

        return switch (cmd.getName().toLowerCase()) {
            case "sethome" -> doSetHome(p, args);
            case "delhome" -> doDelHome(p, args);
            case "homes"   -> doListHomes(p);
            default        -> doHome(p, args);     // "home"
        };
    }

    // ── /home [name] ─────────────────────────────────────────
    private boolean doHome(Player p, String[] args) {
        String name = args.length > 0 ? args[0] : "home";

        mgr.getHome(p.getUniqueId(), name).ifPresentOrElse(
            loc -> warmupTeleport(p, loc, name),
            ()  -> p.sendMessage(C.PREFIX + C.RED + "No home named " + C.NAME + name + C.RED + ".")
        );
        return true;
    }

    // ── /sethome <name> ───────────────────────────────────────
    private boolean doSetHome(Player p, String[] args) {
        if (!p.hasPermission("horzin.home")) {
            p.sendMessage(C.PREFIX + C.RED + "No permission.");
            return true;
        }

        String name = args.length > 0 ? args[0] : "home";
        if (!name.matches("[a-zA-Z0-9_]{1,16}")) {
            p.sendMessage(C.PREFIX + C.RED + "Home name must be 1-16 alphanumeric characters.");
            return true;
        }

        int max = p.isOp() ? Integer.MAX_VALUE
                : p.hasPermission("horzin.home.multiple")
                    ? plugin.getConfig().getInt("max-homes-vip", 5)
                    : plugin.getConfig().getInt("max-homes-default", 1);

        boolean exists = mgr.getHome(p.getUniqueId(), name).isPresent();
        if (!exists && mgr.homeCount(p.getUniqueId()) >= max) {
            p.sendMessage(C.PREFIX + C.RED + "You've reached your home limit (" + max + ").");
            return true;
        }

        mgr.setHome(p.getUniqueId(), name, p.getLocation());
        p.sendMessage(C.PREFIX + C.GREEN + "Home " + C.NAME + name + C.GREEN + " set.");
        return true;
    }

    // ── /delhome <name> ───────────────────────────────────────
    private boolean doDelHome(Player p, String[] args) {
        if (args.length == 0) {
            p.sendMessage(C.PREFIX + C.RED + "Usage: /delhome <name>");
            return true;
        }
        boolean deleted = mgr.deleteHome(p.getUniqueId(), args[0]);
        if (deleted) p.sendMessage(C.PREFIX + C.GREEN + "Home " + C.NAME + args[0] + C.GREEN + " deleted.");
        else         p.sendMessage(C.PREFIX + C.RED + "No home named " + C.NAME + args[0] + C.RED + ".");
        return true;
    }

    // ── /homes ────────────────────────────────────────────────
    private boolean doListHomes(Player p) {
        Map<String, Location> all = mgr.getHomes(p.getUniqueId());
        if (all.isEmpty()) {
            p.sendMessage(C.PREFIX + C.GRAY + "You have no homes. Use " + C.AQUA + "/sethome <name>");
            return true;
        }
        StringJoiner sj = new StringJoiner(C.GRAY + ", " + C.NAME);
        all.keySet().stream().sorted().forEach(sj::add);
        p.sendMessage(C.PREFIX + C.GRAY + "Homes (" + all.size() + "): " + C.NAME + sj);
        return true;
    }

    // ── warmup teleport ───────────────────────────────────────
    private void warmupTeleport(Player p, Location loc, String name) {
        int warmup = plugin.getConfig().getInt("home-warmup-seconds", 3);
        if (warmup <= 0) {
            p.teleport(loc);
            p.sendMessage(C.PREFIX + C.GREEN + "Teleported to " + C.NAME + name + C.GREEN + ".");
            return;
        }
        p.sendMessage(C.PREFIX + C.GRAY + "Teleporting in " + C.AQUA + warmup + "s" + C.GRAY + ". Don't move.");
        Location startLoc = p.getLocation().clone();
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!p.isOnline()) return;
            // movement check
            if (p.getLocation().distanceSquared(startLoc) > 0.5) {
                p.sendMessage(C.PREFIX + C.RED + "Teleport cancelled — you moved.");
                return;
            }
            p.teleport(loc);
            p.sendMessage(C.PREFIX + C.GREEN + "Teleported to " + C.NAME + name + C.GREEN + ".");
        }, warmup * 20L);
    }
}
