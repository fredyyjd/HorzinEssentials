package net.horzin.essentials.commands;

import net.horzin.essentials.C;
import net.horzin.essentials.HorzinEssentials;
import net.horzin.essentials.managers.TpaManager;
import net.horzin.essentials.managers.TpaManager.TpaRequest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TpaCommand implements CommandExecutor {

    private final HorzinEssentials plugin;
    private final TpaManager mgr;

    public TpaCommand(HorzinEssentials plugin) {
        this.plugin = plugin;
        this.mgr    = plugin.getTpaManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage(C.PREFIX + C.RED + "Players only.");
            return true;
        }

        return switch (cmd.getName().toLowerCase()) {
            case "tpa"      -> doRequest(p, args, false);
            case "tpahere"  -> doRequest(p, args, true);
            case "tpaccept" -> doAccept(p);
            case "tpdeny"   -> doDeny(p);
            default         -> true;
        };
    }

    // ── /tpa <player> or /tpahere <player> ───────────────────
    private boolean doRequest(Player from, String[] args, boolean here) {
        if (!from.hasPermission("horzin.tpa")) {
            from.sendMessage(C.PREFIX + C.RED + "No permission.");
            return true;
        }
        if (args.length == 0) {
            from.sendMessage(C.PREFIX + C.RED + "Usage: /" + (here ? "tpahere" : "tpa") + " <player>");
            return true;
        }

        Player target = plugin.getServer().getPlayerExact(args[0]);
        if (target == null || !target.isOnline()) {
            from.sendMessage(C.PREFIX + C.RED + "Player " + C.NAME + args[0] + C.RED + " not found.");
            return true;
        }
        if (target.equals(from)) {
            from.sendMessage(C.PREFIX + C.RED + "Can't TPA to yourself.");
            return true;
        }

        int expire = plugin.getConfig().getInt("tpa-expire-seconds", 30);
        mgr.createRequest(from.getUniqueId(), target.getUniqueId(), here);

        if (here) {
            // from wants target to come to them
            from.sendMessage(C.PREFIX + C.GRAY + "Requested " + C.NAME + target.getName() + C.GRAY + " to teleport to you.");
            target.sendMessage(C.PREFIX + C.NAME + from.getName() + C.GRAY + " wants you to teleport to them.");
        } else {
            // from wants to go to target
            from.sendMessage(C.PREFIX + C.GRAY + "Requested to teleport to " + C.NAME + target.getName() + C.GRAY + ".");
            target.sendMessage(C.PREFIX + C.NAME + from.getName() + C.GRAY + " wants to teleport to you.");
        }

        target.sendMessage(C.PREFIX + C.AQUA + "/tpaccept" + C.GRAY + " or " + C.AQUA + "/tpdeny" + C.GRAY + " (" + expire + "s)");
        return true;
    }

    // ── /tpaccept ─────────────────────────────────────────────
    private boolean doAccept(Player target) {
        TpaRequest req = mgr.getPending(target.getUniqueId());
        if (req == null) {
            target.sendMessage(C.PREFIX + C.RED + "No pending TPA request.");
            return true;
        }

        Player from = plugin.getServer().getPlayer(req.from());
        if (from == null || !from.isOnline()) {
            mgr.cancel(target.getUniqueId());
            target.sendMessage(C.PREFIX + C.RED + "That player is no longer online.");
            return true;
        }

        mgr.cancel(target.getUniqueId());

        int warmup = plugin.getConfig().getInt("tpa-warmup-seconds", 3);
        // who actually moves?
        Player mover  = req.here() ? target : from;
        Player dest   = req.here() ? from   : target;

        if (warmup <= 0) {
            executeTp(mover, dest, from, target);
            return true;
        }

        from.sendMessage(C.PREFIX + C.NAME + target.getName() + C.GRAY + " accepted. Teleporting in " + C.AQUA + warmup + "s" + C.GRAY + ".");
        target.sendMessage(C.PREFIX + C.GREEN + "Accepted. Teleporting in " + C.AQUA + warmup + "s" + C.GRAY + ".");

        var startLoc = mover.getLocation().clone();
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!mover.isOnline() || !dest.isOnline()) return;
            if (mover.getLocation().distanceSquared(startLoc) > 0.5) {
                mover.sendMessage(C.PREFIX + C.RED + "Teleport cancelled — you moved.");
                Player other = mover.equals(from) ? target : from;
                other.sendMessage(C.PREFIX + C.RED + "Teleport cancelled — the other player moved.");
                return;
            }
            executeTp(mover, dest, from, target);
        }, warmup * 20L);

        return true;
    }

    private void executeTp(Player mover, Player dest, Player from, Player target) {
        mover.teleport(dest.getLocation());
        from.sendMessage(C.PREFIX + C.GREEN + "Teleported!");
        target.sendMessage(C.PREFIX + C.GREEN + "Teleported!");
    }

    // ── /tpdeny ───────────────────────────────────────────────
    private boolean doDeny(Player target) {
        TpaRequest req = mgr.getPending(target.getUniqueId());
        if (req == null) {
            target.sendMessage(C.PREFIX + C.RED + "No pending TPA request.");
            return true;
        }

        Player from = plugin.getServer().getPlayer(req.from());
        mgr.cancel(target.getUniqueId());

        target.sendMessage(C.PREFIX + C.GRAY + "Request denied.");
        if (from != null && from.isOnline()) {
            from.sendMessage(C.PREFIX + C.NAME + target.getName() + C.GRAY + " denied your TPA request.");
        }
        return true;
    }
}
