package com.plugin.dynamichousing;

import it.unimi.dsi.fastutil.Hash;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class HousingManager {

    private ItemStack smallPlotPrice;
    private ItemStack mediumPlotPrice;
    private ItemStack largePlotPrice;

    private DynamicHousing mainInstance;

    private final YamlConfiguration messageFile;
    private final File MessagesFile;

    private final YamlConfiguration dataFile;
    private final File DataFile;

    private final List<Cuboid> claimableRegions = new ArrayList<>();
    private final HashMap<Cuboid, List<PlayerPlot>> regionPlot = new HashMap<>();
    private final HashMap<UUID, PlayerPlot> playerPlotHashMap = new HashMap<>();
    private final HashMap<UUID, Cuboid> playerInRegion = new HashMap<>();
    private final List<PlayerPlot> activePlayerPlots = new ArrayList<>();
    private final List<PlayerPlot> inactivePlayerPlots = new ArrayList<>();
    private final List<UUID> playersInPlots = new ArrayList<>();

    private final HashMap<Integer, ItemStack> stayPrices = new HashMap<>();
    private final HashMap<UUID, String> playersWithStayPerms = new HashMap<>();
    private final HashMap<String, Integer> stayPerms = new HashMap<>();

    private final int smallx;
    private final int smally;
    private final int smallz;
    private final int mediumx;
    private final int mediumy;
    private final int mediumz;
    private final int largex;
    private final int largey;
    private final int largez;

    public ItemStack getSmallPlotPrice() {
        return smallPlotPrice;
    }
    public void setSmallPlotPrice(ItemStack smallPlotPrice) {
        this.smallPlotPrice = smallPlotPrice;
    }
    public ItemStack getMediumPlotPrice() {
        return mediumPlotPrice;
    }
    public void setMediumPlotPrice(ItemStack mediumPlotPrice) {
        this.mediumPlotPrice = mediumPlotPrice;
    }
    public ItemStack getLargePlotPrice() {
        return largePlotPrice;
    }
    public void setLargePlotPrice(ItemStack largePlotPrice) {
        this.largePlotPrice = largePlotPrice;
    }
    public File getMessagesFile() {
        return MessagesFile;
    }
    public YamlConfiguration getMessageFile() {
        return messageFile;
    }
    public YamlConfiguration getdataFile(){ return dataFile;}
    public File getDataFile(){return DataFile;}
    public HashMap<UUID, Cuboid> getPlayerInRegion() {
        return playerInRegion;
    }
    public List<Cuboid> getClaimableRegions() {
        return claimableRegions;
    }
    public List<PlayerPlot> getActivePlayerPlots() {
        return activePlayerPlots;
    }
    public List<PlayerPlot> getInactivePlayerPlots() {
        return inactivePlayerPlots;
    }
    public HashMap<UUID, PlayerPlot> getPlayerPlotHashMap() {
        return playerPlotHashMap;
    }
    public List<UUID> getPlayersInPlots() {
        return playersInPlots;
    }
    public HashMap<Integer, ItemStack> getStayPrices() {
        return stayPrices;
    }
    public HashMap<UUID, String> getPlayersWithStayPerms() {
        return playersWithStayPerms;
    }
    public HashMap<String, Integer> getStayPerms() {
        return stayPerms;
    }
    public int getSmallx() {
        return smallx;
    }
    public int getSmally() {
        return smally;
    }
    public int getSmallz() {
        return smallz;
    }
    public int getMediumx() {
        return mediumx;
    }
    public int getMediumy() {
        return mediumy;
    }
    public int getMediumz() {
        return mediumz;
    }
    public int getLargex() {
        return largex;
    }
    public int getLargey() {
        return largey;
    }
    public int getLargez() {
        return largez;
    }
    public HashMap<Cuboid, List<PlayerPlot>> getRegionPlot() {
        return regionPlot;
    }

    public HousingManager(DynamicHousing mainInstance) throws IOException {
        this.mainInstance = mainInstance;

        MessagesFile = new File(mainInstance.getDataFolder(), "messages.yml");
        if (!MessagesFile.exists()) {
            MessagesFile.createNewFile();
            messageFile = YamlConfiguration.loadConfiguration(MessagesFile);
            //Set all the messages
            setMessages();
        }else{
            messageFile = YamlConfiguration.loadConfiguration(MessagesFile);
            messageFile.save(MessagesFile);
            loadMessages();
        }

        DataFile = new File(mainInstance.getDataFolder(), "data.yml");
        if(!DataFile.exists()){
            DataFile.createNewFile();
        }
        dataFile = YamlConfiguration.loadConfiguration(DataFile);
        for(String s : mainInstance.getConfig().getConfigurationSection("housing-regions").getKeys(false)){
            World world1 = Bukkit.getWorld(mainInstance.getConfig().getString("housing-regions."+s+".locmin.world-name"));
            World world2 = Bukkit.getWorld(mainInstance.getConfig().getString("housing-regions."+s+".locmax.world-name"));

            double xloc1 = mainInstance.getConfig().getDouble("housing-regions."+s+".locmin.x");
            double xloc2 = mainInstance.getConfig().getDouble("housing-regions."+s+".locmax.x");
            double yloc1 = mainInstance.getConfig().getDouble("housing-regions."+s+".locmin.y");
            double yloc2 = mainInstance.getConfig().getDouble("housing-regions."+s+".locmax.y");
            double zloc1 = mainInstance.getConfig().getDouble("housing-regions."+s+".locmin.z");
            double zloc2 = mainInstance.getConfig().getDouble("housing-regions."+s+".locmax.z");

            claimableRegions.add(new Cuboid(new Location(world1, xloc1, yloc1, zloc1), new Location(world2, xloc2, yloc2, zloc2)));
        }
        smallPlotPrice = dataFile.getItemStack("smallplotprice");
        mediumPlotPrice = dataFile.getItemStack("mediumplotprice");
        largePlotPrice = dataFile.getItemStack("largeplotprice");
        if(smallPlotPrice == null || mediumPlotPrice == null || largePlotPrice == null){
            System.out.println(Messages.PRICESNOTSET);
        }

        smallx = mainInstance.getConfig().getInt("plot-settings.small-x-size");
        smally = mainInstance.getConfig().getInt("plot-settings.small-y-size");
        smallz = mainInstance.getConfig().getInt("plot-settings.small-z-size");
        mediumx = mainInstance.getConfig().getInt("plot-settings.medium-x-size");
        mediumy = mainInstance.getConfig().getInt("plot-settings.medium-y-size");
        mediumz = mainInstance.getConfig().getInt("plot-settings.medium-z-size");
        largex = mainInstance.getConfig().getInt("plot-settings.large-x-size");
        largey = mainInstance.getConfig().getInt("plot-settings.large-y-size");
        largez = mainInstance.getConfig().getInt("plot-settings.large-z-size");

        for(Cuboid c : claimableRegions){
            regionPlot.put(c, new ArrayList<>());
        }
        if(dataFile.getConfigurationSection("stayprice") != null){
            for(String str : dataFile.getConfigurationSection("stayprice").getKeys(false)){
                stayPrices.put(Integer.valueOf(str), dataFile.getItemStack("stayprice."+str));
            }
        }

        for(String str : mainInstance.getConfig().getConfigurationSection("buildings-stay-permissions").getKeys(false)){
            stayPerms.put(mainInstance.getConfig().getString("buildings-stay-permissions."+str), Integer.valueOf(str));
        }

        //loadData();

        if(dataFile.getConfigurationSection("stay-perms") != null){
            for(String str : dataFile.getConfigurationSection("stay-perms").getKeys(false)){
                UUID id = UUID.fromString(str);
                String perm = dataFile.getString("stay-perms."+str);
                playersWithStayPerms.put(id, perm);
            }
        }
    }

    private void setMessages() {
        //Set all the messages in the file
        messageFile.options().header("All the messages with their description of what they do.\n"+
                "When using Colorcodes (& for Chatcolor) put '' around the messages, else it'll delete them."+"\n"+
                "When the Message end like this 'The Kingdoms new title is ' there will be a name/title after the 'is ', be aware of this.");
        for(Messages message : Messages.values()){
            messageFile.set(message.name(), message.toString());
        }
        try {
            messageFile.save(MessagesFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadMessages(){
        for(String key : messageFile.getConfigurationSection("").getKeys(false)){
            try{
                Messages.valueOf(key).setMessage(ChatColor.translateAlternateColorCodes('&', messageFile.getString(key)));
            }catch (IllegalArgumentException ignored){

            }
        }
    }
    private void loadData(){

        if(dataFile.getConfigurationSection("player-plots") != null){
            for(String str : dataFile.getConfigurationSection("player-plots").getKeys(false)){
                UUID owner = UUID.fromString(str);
                String path = "player-plots."+str+".";

                String size = dataFile.getString(path+"size");
                Location space = dataFile.getLocation(path+"space");
                Location housing = dataFile.getLocation(path+"housing");

                List<UUID> guests = new ArrayList<>();
                if(dataFile.getConfigurationSection(path+"guests") != null){
                    for(int i = 0; i < dataFile.getConfigurationSection(path+"guests").getKeys(false).size(); i++){
                        guests.add(UUID.fromString(dataFile.getString(path+"guests."+i)));
                    }
                }

                List<UUID> members = new ArrayList<>();
                if(dataFile.getConfigurationSection(path+"members") != null){
                    for(int i = 0; i < dataFile.getConfigurationSection(path+"members").getKeys(false).size(); i++){
                        members.add(UUID.fromString(dataFile.getString(path+"members."+i)));
                    }
                }

                List<UUID> heads = new ArrayList<>();
                if(dataFile.getConfigurationSection(path+"heads") != null){
                    for(int i = 0; i < dataFile.getConfigurationSection(path+"heads").getKeys(false).size(); i++){
                        heads.add(UUID.fromString(dataFile.getString(path+"heads."+i)));
                    }
                }


                PlayerPlot newPlot = new PlayerPlot(owner, size, mainInstance, space, housing, guests, members, heads);

                playerPlotHashMap.put(owner, newPlot);
                inactivePlayerPlots.add(newPlot);
            }
        }

        if(dataFile.getConfigurationSection("stay-perms") != null){
            for(String str : dataFile.getConfigurationSection("stay-perms").getKeys(false)){
                UUID id = UUID.fromString(str);
                String perm = dataFile.getString("stay-perms."+str);
                playersWithStayPerms.put(id, perm);
            }
        }
    }

    public void saveData(){
        for(PlayerPlot plot : inactivePlayerPlots){
            String path = "player-plots."+plot.getOwner().toString()+".";

            String size = plot.getSize();
            Location space = plot.getPlaceInBuildingsWorldSpace();
            Location housing = plot.getPlaceInBuildingsWorldHouse();

            dataFile.set(path+"size", size);
            dataFile.set(path+"space", space);
            dataFile.set(path+"housing", housing);

            for(int i = 0; i < plot.getGuests().size(); i++){
                dataFile.set(path+"guests."+i, plot.getGuests().get(i).toString());
            }
            for(int i = 0; i < plot.getMembers().size(); i++){
                dataFile.set(path+"members."+i, plot.getMembers().get(i).toString());
            }
            for(int i = 0; i < plot.getHeadsOfHouse().size(); i++){
                dataFile.set(path+"heads."+i, plot.getHeadsOfHouse().get(i).toString());
            }
        }

        for(UUID key : playersWithStayPerms.keySet()){
            dataFile.set("stay-perms."+key.toString(), playersWithStayPerms.get(key));
        }

        try {
            dataFile.save(getDataFile());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //Includes save data
    public void deleteCurrentInactivePlots(){

        saveData();

        for(UUID id : playerPlotHashMap.keySet()){
            if(inactivePlayerPlots.contains(playerPlotHashMap.get(id))){
                inactivePlayerPlots.remove(playerPlotHashMap.get(id));
                playerPlotHashMap.remove(id);
            }
        }

    }

    public PlayerPlot getPlotFromDatafile(UUID owner){
        String path = "player-plots."+owner.toString()+".";

        String size = dataFile.getString(path+"size");
        Location space = dataFile.getLocation(path+"space");
        Location housing = dataFile.getLocation(path+"housing");

        List<UUID> guests = new ArrayList<>();
        if(dataFile.getConfigurationSection(path+"guests") != null){
            for(int i = 0; i < dataFile.getConfigurationSection(path+"guests").getKeys(false).size(); i++){
                guests.add(UUID.fromString(dataFile.getString(path+"guests."+i)));
            }
        }

        List<UUID> members = new ArrayList<>();
        if(dataFile.getConfigurationSection(path+"members") != null){
            for(int i = 0; i < dataFile.getConfigurationSection(path+"members").getKeys(false).size(); i++){
                members.add(UUID.fromString(dataFile.getString(path+"members."+i)));
            }
        }

        List<UUID> heads = new ArrayList<>();
        if(dataFile.getConfigurationSection(path+"heads") != null){
            for(int i = 0; i < dataFile.getConfigurationSection(path+"heads").getKeys(false).size(); i++){
                heads.add(UUID.fromString(dataFile.getString(path+"heads."+i)));
            }
        }


        return new PlayerPlot(owner, size, mainInstance, space, housing, guests, members, heads);
    }

}
