package net.horzin.essentials.managers;

import net.horzin.essentials.HorzinEssentials;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TpaManager {

    public record TpaRequest(UUID from, UUID to, boolean here, BukkitTask expireTask) {}

    private final HorzinEssentials plugin;
    // key = target uuid (the one who must accept)
    private final Map<UUID, TpaRequest> pending = new HashMap<>();

    public TpaManager(HorzinEssentials plugin) {
        this.plugin = plugin;
    }

    /** here=false → requester wants to go TO target. here=true → requester wants target to come HERE */
    public void createRequest(UUID from, UUID to, boolean here) {
        // cancel any existing request this target has pending
        cancel(to);

        int expireTicks = plugin.getConfig().getInt("tpa-expire-seconds", 30) * 20;
        BukkitTask task = plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            pending.remove(to);
            var fromPlayer = plugin.getServer().getPlayer(from);
            var toPlayer   = plugin.getServer().getPlayer(to);
            if (fromPlayer != null) fromPlayer.sendMessage(C.PREFIX + C.GRAY + "Your TPA request to " + C.NAME + (toPlayer != null ? toPlayer.getName() : "that player") + C.GRAY + " expired.");
            if (toPlayer   != null) toPlayer.sendMessage(C.PREFIX + C.GRAY + "TPA request from " + C.NAME + (fromPlayer != null ? fromPlayer.getName() : "that player") + C.GRAY + " expired.");
        }, expireTicks);

        pending.put(to, new TpaRequest(from, to, here, task));
    }

    public TpaRequest getPending(UUID target) {
        return pending.get(target);
    }

    public void cancel(UUID target) {
        TpaRequest req = pending.remove(target);
        if (req != null) req.expireTask().cancel();
    }
}
