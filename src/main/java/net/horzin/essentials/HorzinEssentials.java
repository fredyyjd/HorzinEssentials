// HorzinEssentials | Paper 1.21.1 | Java 21
package net.horzin.essentials;

import net.horzin.essentials.commands.*;
import net.horzin.essentials.managers.HomeManager;
import net.horzin.essentials.managers.TpaManager;
import org.bukkit.plugin.java.JavaPlugin;

public class HorzinEssentials extends JavaPlugin {

    private HomeManager homeManager;
    private TpaManager tpaManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        homeManager = new HomeManager(this);
        tpaManager  = new TpaManager(this);

        homeManager.load();

        registerCommands();

        getLogger().info("HorzinEssentials enabled.");
    }

    @Override
    public void onDisable() {
        homeManager.save();
        getLogger().info("HorzinEssentials disabled.");
    }

    private void registerCommands() {
        HomeCommand homeCmd = new HomeCommand(this);
        getCommand("home").setExecutor(homeCmd);
        getCommand("sethome").setExecutor(homeCmd);
        getCommand("delhome").setExecutor(homeCmd);
        getCommand("homes").setExecutor(homeCmd);

        TpaCommand tpaCmd = new TpaCommand(this);
        getCommand("tpa").setExecutor(tpaCmd);
        getCommand("tpahere").setExecutor(tpaCmd);
        getCommand("tpaccept").setExecutor(tpaCmd);
        getCommand("tpdeny").setExecutor(tpaCmd);
    }

    public HomeManager getHomeManager() { return homeManager; }
    public TpaManager  getTpaManager()  { return tpaManager;  }
}
