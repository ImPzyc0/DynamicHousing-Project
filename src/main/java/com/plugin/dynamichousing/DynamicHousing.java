package com.plugin.dynamichousing;

import org.bukkit.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class DynamicHousing extends JavaPlugin {

    public HousingManager getManager() {
        return manager;
    }

    private HousingManager manager;

    public BuildingsManager getBuildingsManager() {
        return buildingsManager;
    }

    private BuildingsManager buildingsManager;

    @Override
    public void onEnable() {
        // Plugin startup logic

        getConfig().options().copyDefaults();
        saveDefaultConfig();

        if(Bukkit.getWorld(getConfig().getString("buildings-world-name")) == null){
            Bukkit.createWorld(new WorldCreator(getConfig().getString("buildings-world-name"))
                    .type(WorldType.FLAT)
                    .generateStructures(false));
        }
        Bukkit.getWorld(getConfig().getString("buildings-world-name")).setAnimalSpawnLimit(0);
        Bukkit.getWorld(getConfig().getString("buildings-world-name")).setMonsterSpawnLimit(0);

        this.buildingsManager = new BuildingsManager(this);

        try {
            manager = new HousingManager(this);
        } catch (IOException e) {
            e.printStackTrace();
        }

        buildingsManager.setManager(manager);

        getCommand("plot").setExecutor(new PlotCommand(this));
        getCommand("plot").setTabCompleter(new PlotCommand(this));
        Bukkit.getPluginManager().registerEvents(new HousingListener(this), this);
        System.out.println(Messages.SERVERSTART);

        Bukkit.getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
            @Override
            public void run() {
                manager.deleteCurrentInactivePlots();
            }
        }, 200, getConfig().getLong("ticks-between-saves"));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        List<PlayerPlot> k = new ArrayList<>(manager.getActivePlayerPlots());
        for(PlayerPlot plot : k){
            plot.makeInactive();
        }

        manager.saveData();
    }
}
