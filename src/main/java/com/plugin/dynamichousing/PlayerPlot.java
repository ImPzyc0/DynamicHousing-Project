package com.plugin.dynamichousing;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.entity.Entity;
import com.sk89q.worldedit.function.operation.ForwardExtentCopy;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.world.block.BlockTypes;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class PlayerPlot {

    private DynamicHousing mainInstance;

    private Cuboid plotArea;
    private final UUID owner;

    public void setRegionIn(Cuboid regionIn) {
        this.regionIn = regionIn;
    }

    private Cuboid regionIn;
    private List<Location> portLocations;
    private final List<UUID> headsOfHouse;
    private final List<UUID> members;
    private final List<UUID> guests;

    private Location placeInBuildingsWorldHouse;

    public Location getPlaceInBuildingsWorldHouse() {
        return placeInBuildingsWorldHouse;
    }

    public Location getPlaceInBuildingsWorldSpace() {
        return placeInBuildingsWorldSpace;
    }

    private Location placeInBuildingsWorldSpace;

    private boolean hasAlreadySavedBefore = false;

    private String size;

    public PlayerPlot(UUID owner, Cuboid plotArea, Cuboid regionIn, String size, DynamicHousing mainInstance){
        this.owner = owner;
        this.plotArea = plotArea;
        this.regionIn = regionIn;
        this.size = size;
        this.mainInstance = mainInstance;
        this.members = new ArrayList<>();
        this.headsOfHouse = new ArrayList<>();
        this.guests = new ArrayList<>();

        portLocations = new ArrayList<>();

        placeInBuildingsWorldHouse = mainInstance.getBuildingsManager().getNewEmptyLocation();
        placeInBuildingsWorldSpace = mainInstance.getBuildingsManager().getNewEmptyLocation();

        calculatePortLocs();
    }

    public PlayerPlot(UUID owner, String size, DynamicHousing mainInstance, Location space, Location housing, List<UUID> guests, List<UUID> members, List<UUID> heads){
        this.owner = owner;
        this.size = size;
        this.mainInstance = mainInstance;
        this.placeInBuildingsWorldSpace = space;
        this.placeInBuildingsWorldHouse = housing;
        this.guests = guests;
        this.members = members;
        this.headsOfHouse = heads;
        hasAlreadySavedBefore = true;
        this.portLocations = new ArrayList<>();

        mainInstance.getBuildingsManager().getBuildingLocations().add(space);
        mainInstance.getBuildingsManager().getBuildingLocations().add(housing);
    }

    public String getSize(){return size;}
    public UUID getOwner() {
        return owner;
    }
    public List<UUID> getHeadsOfHouse() {
        return headsOfHouse;
    }
    public List<UUID> getMembers() {
        return members;
    }
    public List<UUID> getGuests() {
        return guests;
    }
    public void setSize(String size) {
        this.size = size;
    }
    public Cuboid getRegionIn() {
        return regionIn;
    }
    public Cuboid getPlotArea() {
        return plotArea;
    }
    public void setPlotArea(Cuboid plotArea) {
        this.plotArea = plotArea;
    }


    public void TeleportOutside(Player player){
         Location portLocation = player.getLocation();
         double smallestDistance = -5;
         for(Location loc : portLocations){
             if(smallestDistance == -5){
                 smallestDistance = loc.distance(player.getLocation());
                 portLocation = loc;
             }else{
                 if(smallestDistance > loc.distance(player.getLocation())){
                     smallestDistance = loc.distance(player.getLocation());
                     portLocation = loc;
                 }
             }
         }
         Block portLocY = new Location(player.getWorld(), portLocation.getBlockX(), player.getLocation().getBlockY(), portLocation.getBlockZ()).getBlock();
         player.teleport(new Location(portLocation.getWorld(), portLocation.getBlockX(),
                 (portLocY.getRelative(0, 1, 0).getType() == Material.AIR || portLocY.getRelative(0, 1, 0).getType() == Material.CAVE_AIR) && (portLocY.getType() == Material.AIR || portLocY.getType() == Material.CAVE_AIR)? player.getLocation().getY() : portLocation.getWorld().getHighestBlockAt(portLocation).getLocation().getY()+ 1,
                 portLocation.getBlockZ(), player.getLocation().getYaw(), player.getLocation().getPitch()));
        }

    public void makeInactive(){
        mainInstance.getManager().getActivePlayerPlots().remove(this);
        mainInstance.getManager().getInactivePlayerPlots().add(this);
        mainInstance.getManager().getRegionPlot().get(regionIn).remove(this);

        //Save the stuff in the plot if existent
        //Kack rausnehmen, in die andere Welt teleportieren und den anderen kack wieder reintuhen, tiere teleportieren

        BlockVector3 one = BukkitAdapter.asBlockVector(plotArea.getMinMinLocation());
        BlockVector3 two = BukkitAdapter.asBlockVector(plotArea.getMaxMaxLocation());

        BlockVector3 to = BukkitAdapter.asBlockVector(placeInBuildingsWorldHouse);

        CuboidRegion region = new CuboidRegion(one, two);

        com.sk89q.worldedit.world.World clipboard = BukkitAdapter.adapt(plotArea.getWorld());

        com.sk89q.worldedit.world.World toWorld = BukkitAdapter.adapt(placeInBuildingsWorldHouse.getWorld());

        try (EditSession editSession = WorldEdit.getInstance().newEditSession(clipboard)) {
            ForwardExtentCopy forwardExtentCopy = new ForwardExtentCopy(
                    editSession, region, toWorld, to
            );
            forwardExtentCopy.setCopyingBiomes(false);
            forwardExtentCopy.setCopyingBiomes(false);
            forwardExtentCopy.setRemovingEntities(false);
            Operations.complete(forwardExtentCopy);
        }

        clipboard.setBlocks((Region)region, BlockTypes.AIR);

        //Vorherigen stuff reintuhen

        one = BukkitAdapter.asBlockVector(placeInBuildingsWorldSpace);

        int x = 0;
        int z = 0;
        int y = 0;

        if(size.equalsIgnoreCase("large")){
            x = mainInstance.getManager().getLargex()-1;
            z = mainInstance.getManager().getLargez()-1;
            y = mainInstance.getManager().getLargey()-1;
        }else if(size.equalsIgnoreCase("medium")){
            x = mainInstance.getManager().getMediumx()-1;
            z = mainInstance.getManager().getMediumz()-1;
            y = mainInstance.getManager().getMediumy()-1;
        }else if(size.equalsIgnoreCase("small")){
            x = mainInstance.getManager().getSmallx()-1;
            z = mainInstance.getManager().getSmallz()-1;
            y = mainInstance.getManager().getSmally()-1;
        }

        two = BlockVector3.at(one.getBlockX()+x, one.getBlockY()+y, one.getBlockZ()+z);

        to = BukkitAdapter.asBlockVector(plotArea.getMinMinLocation());

        region = new CuboidRegion(one, two);
        toWorld = BukkitAdapter.adapt(plotArea.getWorld());
        clipboard = BukkitAdapter.adapt(placeInBuildingsWorldHouse.getWorld());

        try (EditSession editSession = WorldEdit.getInstance().newEditSession(clipboard)) {
            ForwardExtentCopy forwardExtentCopy = new ForwardExtentCopy(
                    editSession, region, toWorld, to
            );
            forwardExtentCopy.setCopyingBiomes(false);
            forwardExtentCopy.setCopyingBiomes(false);
            forwardExtentCopy.setRemovingEntities(false);
            Operations.complete(forwardExtentCopy);
        }

        clipboard.setBlocks((Region)region, BlockTypes.AIR);

        //Tiere teleportieren

        hasAlreadySavedBefore = true;

        BlockVector3 one2 = BukkitAdapter.asBlockVector(plotArea.getMinMinLocation());
        BlockVector3 two2 = BukkitAdapter.asBlockVector(plotArea.getMaxMaxLocation());

        CuboidRegion region2 = new CuboidRegion(one2, two2);
        com.sk89q.worldedit.world.World toWorld2 = BukkitAdapter.adapt(plotArea.getWorld());
        for(Entity ent : toWorld2.getEntities(region2)){
            Location loc = BukkitAdapter.adapt(ent.getLocation());
            Location loc1 = plotArea.getWorld().getHighestBlockAt(loc).getLocation();
            loc1.add(0, 1, 0);
            com.sk89q.worldedit.util.Location loc2 = BukkitAdapter.adapt(loc1);
            ent.setLocation(loc2);
        }

    }

    public void calculatePortLocs(){
        portLocations.clear();

        for(int i = 0; i<plotArea.getMaxMaxLocation().getBlockZ()-plotArea.getMaxMinLocation().getBlockZ(); i++){
            portLocations.add(new Location(plotArea.getWorld(), plotArea.getMaxMaxLocation().getBlockX()+2, 0, plotArea.getMinMinLocation().getBlockZ()+i ));
        }
        for(int i = 0; i<plotArea.getMaxMaxLocation().getBlockX()-plotArea.getMinMaxLocation().getBlockX(); i++){
            portLocations.add(new Location(plotArea.getWorld(), plotArea.getMinMinLocation().getBlockX()+i, 0, plotArea.getMaxMaxLocation().getBlockZ()+2));
        }
        for(int i = 0; i<plotArea.getMinMaxLocation().getBlockZ()-plotArea.getMinMinLocation().getBlockZ(); i++){
            portLocations.add(new Location(plotArea.getWorld(), plotArea.getMinMinLocation().getBlockX()-2, 0, plotArea.getMinMinLocation().getBlockZ()+i ));
        }
        for(int i = 0; i<plotArea.getMaxMinLocation().getBlockX()-plotArea.getMinMinLocation().getBlockX(); i++){
            portLocations.add(new Location(plotArea.getWorld(), plotArea.getMinMinLocation().getBlockX()+i, 0, plotArea.getMinMinLocation().getBlockZ()-2));
        }
    }

    public void loadBuildings(){
        //Placeholder for loading the buildings

        if(hasAlreadySavedBefore){

            //bisherigen kack in die Andere welt verschieben, clearen, neuen kack reintuhen, Tiere teleportieren

            BlockVector3 one = BukkitAdapter.asBlockVector(plotArea.getMinMinLocation());
            BlockVector3 two = BukkitAdapter.asBlockVector(plotArea.getMaxMaxLocation());

            BlockVector3 to = BukkitAdapter.asBlockVector(placeInBuildingsWorldSpace);

            CuboidRegion region = new CuboidRegion(one, two);

            com.sk89q.worldedit.world.World clipboard = BukkitAdapter.adapt(plotArea.getWorld());

            com.sk89q.worldedit.world.World toWorld = BukkitAdapter.adapt(placeInBuildingsWorldHouse.getWorld());

            try (EditSession editSession = WorldEdit.getInstance().newEditSession(clipboard)) {
                ForwardExtentCopy forwardExtentCopy = new ForwardExtentCopy(
                        editSession, region, toWorld, to
                );
                forwardExtentCopy.setCopyingBiomes(false);
                forwardExtentCopy.setCopyingBiomes(false);
                forwardExtentCopy.setRemovingEntities(false);
                Operations.complete(forwardExtentCopy);
            }

            clipboard.setBlocks((Region)region, BlockTypes.AIR);




            one = BukkitAdapter.asBlockVector(placeInBuildingsWorldHouse);

            int x = 0;
            int z = 0;
            int y = 0;

            if(size.equalsIgnoreCase("large")){
                x = mainInstance.getManager().getLargex()-1;
                z = mainInstance.getManager().getLargez()-1;
                y = mainInstance.getManager().getLargey()-1;
            }else if(size.equalsIgnoreCase("medium")){
                x = mainInstance.getManager().getMediumx()-1;
                z = mainInstance.getManager().getMediumz()-1;
                y = mainInstance.getManager().getMediumy()-1;
            }else if(size.equalsIgnoreCase("small")){
                x = mainInstance.getManager().getSmallx()-1;
                z = mainInstance.getManager().getSmallz()-1;
                y = mainInstance.getManager().getSmally()-1;
            }

            two = BlockVector3.at(one.getBlockX()+x, one.getBlockY()+y, one.getBlockZ()+z);

            to = BukkitAdapter.asBlockVector(plotArea.getMinMinLocation());

            region = new CuboidRegion(one, two);
            toWorld = BukkitAdapter.adapt(plotArea.getWorld());
            clipboard = BukkitAdapter.adapt(placeInBuildingsWorldHouse.getWorld());

            try (EditSession editSession = WorldEdit.getInstance().newEditSession(clipboard)) {
                ForwardExtentCopy forwardExtentCopy = new ForwardExtentCopy(
                        editSession, region, toWorld, to
                );
                forwardExtentCopy.setCopyingBiomes(false);
                forwardExtentCopy.setCopyingBiomes(false);
                forwardExtentCopy.setRemovingEntities(false);
                Operations.complete(forwardExtentCopy);
            }

            clipboard.setBlocks((Region)region, BlockTypes.AIR);


            //Tiere teleportiern
        }else{
            //bisherigen kack in die Andere welt verschieben, clearen, Tiere teleportieren

            BlockVector3 one = BukkitAdapter.asBlockVector(plotArea.getMinMinLocation());
            BlockVector3 two = BukkitAdapter.asBlockVector(plotArea.getMaxMaxLocation());

            BlockVector3 to = BukkitAdapter.asBlockVector(placeInBuildingsWorldSpace);


            CuboidRegion region = new CuboidRegion(one, two);

            com.sk89q.worldedit.world.World clipboard = BukkitAdapter.adapt(plotArea.getWorld());

            com.sk89q.worldedit.world.World toWorld = BukkitAdapter.adapt(placeInBuildingsWorldSpace.getWorld());

            try (EditSession editSession = WorldEdit.getInstance().newEditSession(clipboard)) {
                ForwardExtentCopy forwardExtentCopy = new ForwardExtentCopy(
                        editSession, region, toWorld, to
                );
                forwardExtentCopy.setCopyingBiomes(false);
                forwardExtentCopy.setCopyingBiomes(false);
                forwardExtentCopy.setRemovingEntities(false);
                Operations.complete(forwardExtentCopy);
            }

            clipboard.setBlocks((Region)region, BlockTypes.AIR);

            //Tiere teleportieren

        }

        BlockVector3 one = BukkitAdapter.asBlockVector(plotArea.getMinMinLocation());
        BlockVector3 two = BukkitAdapter.asBlockVector(plotArea.getMaxMaxLocation());

        CuboidRegion region = new CuboidRegion(one, two);
        com.sk89q.worldedit.world.World toWorld = BukkitAdapter.adapt(plotArea.getWorld());
        for(Entity ent : toWorld.getEntities(region)){
            Location loc = BukkitAdapter.adapt(ent.getLocation());
            Location loc1 = plotArea.getWorld().getHighestBlockAt(loc).getLocation();
            loc1.add(0, 1, 0);
            com.sk89q.worldedit.util.Location loc2 = BukkitAdapter.adapt(loc1);
            ent.setLocation(loc2);
        }
    }
}
