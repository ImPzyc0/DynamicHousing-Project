package com.plugin.dynamichousing;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;

public class BuildingsManager {

    private HousingManager manager;
    private final DynamicHousing mainInstance;
    private final World world;

    public List<Location> getBuildingLocations() {
        return buildingLocations;
    }

    public void setManager(HousingManager manager){
        this.manager = manager;
    }

    private final List<Location> buildingLocations;

    public BuildingsManager(DynamicHousing mainInstance){
        this.mainInstance = mainInstance;
        this.buildingLocations = new ArrayList<>();

        world = Bukkit.getWorld(mainInstance.getConfig().getString("buildings-world-name"));

    }

    //Save, load and set the buildings in plots
    public Location getNewEmptyLocation(){
        Location loc = new Location(world, 0, 100, 0);
        loc.setX(buildingLocations.size() % 2 == 0 ? buildingLocations.size()/2*manager.getLargex() : -((buildingLocations.size()+1)/2*manager.getLargex()));
        buildingLocations.add(loc);
        return loc;
    }
}
