package com.plugin.dynamichousing;

import it.unimi.dsi.fastutil.Hash;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.*;

public class PlotCommand implements CommandExecutor, TabCompleter {

    private DynamicHousing mainInstance;

    public PlotCommand(DynamicHousing mainInstance) {
       this.mainInstance = mainInstance;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(!(sender instanceof  Player)) return false;
        Player player = (Player) sender;
        if(args.length == 1 && sender.isOp() && (args[0].equalsIgnoreCase("smallplotprice") || args[0].equalsIgnoreCase("mediumplotprice") || args[0].equalsIgnoreCase("largeplotprice"))){
            setItemStacksInConfig((Player) sender, args[0]);
        }else if(args.length >= 2 && args[0].equalsIgnoreCase("create")){
            createPlot(player, args[1]);
            return false;
        }else if(args.length == 1 && args[0].equalsIgnoreCase("create")){
            player.sendMessage(Messages.PLOTCREATESIZENOTSPECIFIED.toString());
            return false;
        }else if(args.length >= 3 && args[0].equalsIgnoreCase("add") && (args[1].equalsIgnoreCase("guest") || args[1].equalsIgnoreCase("head") || args[1].equalsIgnoreCase("member"))){
            addPlayerToPlotGroup(player, args[1], args[2]);
            return false;
        }else if(args.length == 1 && args[0].equalsIgnoreCase("add")){
            player.sendMessage(Messages.SPECIFYRANK.toString());
            return false;
        }else if(args.length == 2 && args[0].equalsIgnoreCase("add") && (args[1].equalsIgnoreCase("guest") || args[1].equalsIgnoreCase("head") || args[1].equalsIgnoreCase("member"))){
            player.sendMessage(Messages.PLAYERNOSPECIFIED.toString());
            return false;
        }else if(args.length == 1 && args[0].equalsIgnoreCase("removerole")){
            player.sendMessage(Messages.PLAYERNOSPECIFIED.toString());
            return false;
        }else if(args.length >= 2 && args[0].equalsIgnoreCase("removerole")){
            removePlayerFromPlotGroup(player, args[1]);
            return false;
        }else if(args.length == 1 && args[0].equalsIgnoreCase("deleteplot")){
            deletePlot(player);
            return false;
        }else if(args.length == 1 && args[0].equalsIgnoreCase("buystaytime")){
            player.sendMessage(Messages.INVALIDPRICENUMBER.toString());
            return false;
        }else if(args.length == 2 && args[0].equalsIgnoreCase("buystaytime")){
            try{
                int number = Integer.parseInt(args[1]);
                if(number > 12 || number < 1){
                    player.sendMessage(Messages.INVALIDPRICENUMBER.toString());
                    return false;
                }
                buyStayPrice(number, player);
                return false;
            }catch(Exception x){
                player.sendMessage(Messages.INVALIDPRICENUMBER.toString());
                x.printStackTrace();
                return false;
            }
        }else if(args.length > 0 && args[0].equalsIgnoreCase("tpbuildingsworld") && player.isOp()){
            player.teleport(new Location(Bukkit.getWorld(mainInstance.getConfig().getString("buildings-world-name")), 0, 100, 0));
            return false;
        } else if(args.length > 0 && args[0].equalsIgnoreCase("tpback") && player.isOp()){
            player.teleport(new Location(Bukkit.getWorld("world"), 0, 100, 0));
            return false;
        }else if(args.length == 2 && args[0].equalsIgnoreCase("stayprice") && player.isOp()){
            try{
                int number = Integer.parseInt(args[1]);
                if(number >12 || number < 1){
                    player.sendMessage(Messages.INVALIDPRICENUMBER.toString());
                    return false;
                }
                setStayPrice(number, player.getInventory().getItemInMainHand());
                player.sendMessage(Messages.SETSTAYPRICE.toString());
                return false;
            }catch(Exception x){
                player.sendMessage(Messages.INVALIDPRICENUMBER.toString());
                return false;
            }
        }else if(args.length == 1 && args[0].equalsIgnoreCase("help")){
            player.sendMessage(Messages.HELPCOMMAND.toString());
            return false;
        }else if(args.length >= 2 && args[0].equalsIgnoreCase("help") && args[1].equalsIgnoreCase("create")){
            player.sendMessage(Messages.CREATEHELPCOMMAND.toString());
            return false;
        }else{
            player.sendMessage(Messages.UNKOWNCOMMAND.toString());
            return false;
        }



        return false;
    }

    private void setItemStacksInConfig(Player player, String arg){
        mainInstance.getManager().getdataFile().set(arg.toLowerCase(), player.getInventory().getItemInMainHand());
        if(arg.equalsIgnoreCase("smallplotprice")){
            mainInstance.getManager().setSmallPlotPrice(player.getInventory().getItemInMainHand());
        }
        if(arg.equalsIgnoreCase("mediumplotprice")){
            mainInstance.getManager().setMediumPlotPrice(player.getInventory().getItemInMainHand());
        }
        if(arg.equalsIgnoreCase("largeplotprice")){
            mainInstance.getManager().setLargePlotPrice(player.getInventory().getItemInMainHand());
        }

        try {
            mainInstance.getManager().getdataFile().save(mainInstance.getManager().getDataFile());
        } catch (IOException e) {
            e.printStackTrace();
        }
        player.sendMessage(Messages.PRICECHANGED.toString());;
    }

    private void createPlot(Player player, String arg){
        if(!(arg.equalsIgnoreCase("small") || arg.equalsIgnoreCase("large") || arg.equalsIgnoreCase("medium"))){
            player.sendMessage(Messages.PLOTCREATESIZENOTSPECIFIED.toString());
        }else{
            //pay
            if(arg.equalsIgnoreCase("small")){
                if(!mainInstance.getManager().getPlayerInRegion().containsKey(player.getUniqueId())){
                    player.sendMessage(Messages.NOTINCLAIMABLEPLOT.toString());
                    return;
                }
                for(PlayerPlot plot : mainInstance.getManager().getActivePlayerPlots()){
                    if(plot.getOwner().equals(player.getUniqueId())){
                        player.sendMessage(Messages.ALREADYACTIVEPLOT.toString());
                        return;
                    }
                }
                boolean biggerBuy = false;
                if(mainInstance.getManager().getPlayerPlotHashMap().containsKey(player.getUniqueId())){
                    biggerBuy = true;
                }

                if(!biggerBuy && mainInstance.getManager().getdataFile().getConfigurationSection("player-plots."+player.getUniqueId().toString()) != null){

                    PlayerPlot loadedPlot = mainInstance.getManager().getPlotFromDatafile(player.getUniqueId());
                    mainInstance.getManager().getPlayerPlotHashMap().put(player.getUniqueId(), loadedPlot);
                    mainInstance.getManager().getInactivePlayerPlots().add(loadedPlot);

                    biggerBuy = true;

                }

                Location minLocation = new Location(player.getWorld(), player.getLocation().getBlockX()-mainInstance.getManager().getSmallx()/2+1, player.getLocation().getBlockY()-mainInstance.getConfig().getInt("under-player"), player.getLocation().getBlockZ()-mainInstance.getManager().getSmallz()/2+1);
                Location maxLocation = new Location(player.getWorld(), player.getLocation().getBlockX()+mainInstance.getManager().getSmallx()/2, player.getLocation().getBlockY()+mainInstance.getManager().getSmally()-mainInstance.getConfig().getInt("under-player"), player.getLocation().getBlockZ()+mainInstance.getManager().getSmallz()/2);
                Cuboid cuboid = new Cuboid(minLocation, maxLocation);
                if(checkPlot(cuboid, player)){
                    player.sendMessage(Messages.CANTMAKEANEWPLOTHERE.toString());
                    return;
                }

                if(biggerBuy && !mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).getSize().equalsIgnoreCase("small")){
                    player.sendMessage(Messages.CANNOTBUYSMALLERPLOT.toString());
                    return;
                }

                if(player.getInventory().containsAtLeast(mainInstance.getManager().getSmallPlotPrice(), mainInstance.getManager().getSmallPlotPrice().getAmount())){
                    for(int i = 0; i<player.getInventory().getSize(); i++){
                        if(player.getInventory().getItem(i) != null &&player.getInventory().getItem(i).isSimilar(mainInstance.getManager().getSmallPlotPrice())){
                            player.getInventory().getItem(i).setAmount(player.getInventory().getItem(i).getAmount()- mainInstance.getManager().getSmallPlotPrice().getAmount());
                            break;
                        }
                    }
                }else{
                    player.sendMessage(Messages.NOTENOUGHCURRENCY.toString());
                    return;
                }


                if(biggerBuy){
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).setSize("small");
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).setPlotArea(cuboid);
                    mainInstance.getManager().getInactivePlayerPlots().remove(mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()));
                    mainInstance.getManager().getActivePlayerPlots().add(mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()));
                    mainInstance.getManager().getRegionPlot().get(mainInstance.getManager().getPlayerInRegion().get(player.getUniqueId())).add(mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()));
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).calculatePortLocs();
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).loadBuildings();
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).setRegionIn(mainInstance.getManager().getPlayerInRegion().get(player.getUniqueId()));
                    player.sendMessage(Messages.PLOTMADEBIGGER.toString());
                }else{
                    PlayerPlot plot = new PlayerPlot(player.getUniqueId(), cuboid, mainInstance.getManager().getPlayerInRegion().get(player.getUniqueId()), "small", mainInstance);

                    mainInstance.getManager().getRegionPlot().get(mainInstance.getManager().getPlayerInRegion().get(player.getUniqueId())).add(plot);
                    mainInstance.getManager().getActivePlayerPlots().add(plot);
                    mainInstance.getManager().getPlayerPlotHashMap().put(player.getUniqueId(), plot);
                    plot.loadBuildings();
                    player.sendMessage(Messages.PLOTCREATED.toString());
                }


            }else if(arg.equalsIgnoreCase("medium")){
                if(!mainInstance.getManager().getPlayerInRegion().containsKey(player.getUniqueId())){
                    player.sendMessage(Messages.NOTINCLAIMABLEPLOT.toString());
                    return;
                }
                for(PlayerPlot plot : mainInstance.getManager().getActivePlayerPlots()){
                    if(plot.getOwner().equals(player.getUniqueId())){
                        player.sendMessage(Messages.ALREADYACTIVEPLOT.toString());
                        return;
                    }
                }
                boolean biggerBuy = false;
                if(mainInstance.getManager().getPlayerPlotHashMap().containsKey(player.getUniqueId())){
                    biggerBuy = true;
                }

                if(!biggerBuy && mainInstance.getManager().getdataFile().getConfigurationSection("player-plots."+player.getUniqueId()) != null){

                    PlayerPlot loadedPlot = mainInstance.getManager().getPlotFromDatafile(player.getUniqueId());
                    mainInstance.getManager().getPlayerPlotHashMap().put(player.getUniqueId(), loadedPlot);
                    mainInstance.getManager().getInactivePlayerPlots().add(loadedPlot);

                    biggerBuy = true;

                }

                Location minLocation = new Location(player.getWorld(), player.getLocation().getBlockX()-mainInstance.getManager().getMediumx()/2+1, player.getLocation().getBlockY()-mainInstance.getConfig().getInt("under-player"), player.getLocation().getBlockZ()-mainInstance.getManager().getMediumz()/2+1);
                Location maxLocation = new Location(player.getWorld(), player.getLocation().getBlockX()+mainInstance.getManager().getMediumx()/2, player.getLocation().getBlockY()+mainInstance.getManager().getMediumy()-mainInstance.getConfig().getInt("under-player"), player.getLocation().getBlockZ()+mainInstance.getManager().getMediumz()/2);
                Cuboid cuboid = new Cuboid(minLocation, maxLocation);
                if(checkPlot(cuboid, player)){
                    player.sendMessage(Messages.CANTMAKEANEWPLOTHERE.toString());
                    return;
                }

                if(biggerBuy && mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).getSize().equalsIgnoreCase("large")){
                    player.sendMessage(Messages.CANNOTBUYSMALLERPLOT.toString());
                    return;
                }

                if(player.getInventory().containsAtLeast(mainInstance.getManager().getMediumPlotPrice(), mainInstance.getManager().getMediumPlotPrice().getAmount())){
                    for(int i = 0; i<player.getInventory().getSize(); i++){
                        if(player.getInventory().getItem(i) != null &&player.getInventory().getItem(i).isSimilar(mainInstance.getManager().getMediumPlotPrice())){
                            player.getInventory().getItem(i).setAmount(player.getInventory().getItem(i).getAmount()- mainInstance.getManager().getMediumPlotPrice().getAmount());
                            break;
                        }
                    }
                }else{
                    player.sendMessage(Messages.NOTENOUGHCURRENCY.toString());
                    return;
                }

                if(biggerBuy){
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).setSize("medium");
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).setPlotArea(cuboid);
                    mainInstance.getManager().getInactivePlayerPlots().remove(mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()));
                    mainInstance.getManager().getActivePlayerPlots().add(mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()));
                    mainInstance.getManager().getRegionPlot().get(mainInstance.getManager().getPlayerInRegion().get(player.getUniqueId())).add(mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()));
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).calculatePortLocs();
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).loadBuildings();
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).setRegionIn(mainInstance.getManager().getPlayerInRegion().get(player.getUniqueId()));
                    player.sendMessage(Messages.PLOTMADEBIGGER.toString());
                }else{
                    PlayerPlot plot = new PlayerPlot(player.getUniqueId(), cuboid, mainInstance.getManager().getPlayerInRegion().get(player.getUniqueId()), "medium", mainInstance);

                    mainInstance.getManager().getRegionPlot().get(mainInstance.getManager().getPlayerInRegion().get(player.getUniqueId())).add(plot);
                    mainInstance.getManager().getActivePlayerPlots().add(plot);
                    mainInstance.getManager().getPlayerPlotHashMap().put(player.getUniqueId(), plot);
                    plot.loadBuildings();
                    player.sendMessage(Messages.PLOTCREATED.toString());
                }

            }else if(arg.equalsIgnoreCase("large")){
                if(!mainInstance.getManager().getPlayerInRegion().containsKey(player.getUniqueId())){
                    player.sendMessage(Messages.NOTINCLAIMABLEPLOT.toString());
                    return;
                }

                for(PlayerPlot plot : mainInstance.getManager().getActivePlayerPlots()){
                    if(plot.getOwner().equals(player.getUniqueId())){
                        player.sendMessage(Messages.ALREADYACTIVEPLOT.toString());
                        return;
                    }
                }
                boolean biggerBuy = false;
                if(mainInstance.getManager().getPlayerPlotHashMap().containsKey(player.getUniqueId())){
                    biggerBuy = true;
                }

                if(!biggerBuy && mainInstance.getManager().getdataFile().getConfigurationSection("player-plots."+player.getUniqueId()) != null){

                    PlayerPlot loadedPlot = mainInstance.getManager().getPlotFromDatafile(player.getUniqueId());
                    mainInstance.getManager().getPlayerPlotHashMap().put(player.getUniqueId(), loadedPlot);
                    mainInstance.getManager().getInactivePlayerPlots().add(loadedPlot);

                    biggerBuy = true;

                }

                Location minLocation = new Location(player.getWorld(), player.getLocation().getBlockX()-mainInstance.getManager().getLargex()/2+1, player.getLocation().getBlockY()-mainInstance.getConfig().getInt("under-player"), player.getLocation().getBlockZ()-mainInstance.getManager().getLargez()/2+1);
                Location maxLocation = new Location(player.getWorld(), player.getLocation().getBlockX()+mainInstance.getManager().getLargex()/2, player.getLocation().getBlockY()+mainInstance.getManager().getLargey()-mainInstance.getConfig().getInt("under-player"), player.getLocation().getBlockZ()+mainInstance.getManager().getLargez()/2);
                Cuboid cuboid = new Cuboid(minLocation, maxLocation);
                if(checkPlot(cuboid, player)){
                    player.sendMessage(Messages.CANTMAKEANEWPLOTHERE.toString());
                    return;
                }

                if(player.getInventory().containsAtLeast(mainInstance.getManager().getLargePlotPrice(), mainInstance.getManager().getLargePlotPrice().getAmount())){
                    for(int i = 0; i<player.getInventory().getSize(); i++){
                        if(player.getInventory().getItem(i) != null && player.getInventory().getItem(i).isSimilar(mainInstance.getManager().getLargePlotPrice())){
                            player.getInventory().getItem(i).setAmount(player.getInventory().getItem(i).getAmount()- mainInstance.getManager().getLargePlotPrice().getAmount());
                            break;
                        }
                    }
                }else {
                    player.sendMessage(Messages.NOTENOUGHCURRENCY.toString());
                    return;
                }

                if(biggerBuy){
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).setSize("large");
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).setPlotArea(cuboid);
                    mainInstance.getManager().getInactivePlayerPlots().remove(mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()));
                    mainInstance.getManager().getActivePlayerPlots().add(mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()));
                    mainInstance.getManager().getRegionPlot().get(mainInstance.getManager().getPlayerInRegion().get(player.getUniqueId())).add(mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()));
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).calculatePortLocs();
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).loadBuildings();
                    mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).setRegionIn(mainInstance.getManager().getPlayerInRegion().get(player.getUniqueId()));
                    player.sendMessage(Messages.PLOTMADEBIGGER.toString());
                }else{
                    PlayerPlot plot = new PlayerPlot(player.getUniqueId(), cuboid, mainInstance.getManager().getPlayerInRegion().get(player.getUniqueId()), "large", mainInstance);

                    mainInstance.getManager().getRegionPlot().get(mainInstance.getManager().getPlayerInRegion().get(player.getUniqueId())).add(plot);
                    mainInstance.getManager().getActivePlayerPlots().add(plot);
                    mainInstance.getManager().getPlayerPlotHashMap().put(player.getUniqueId(), plot);
                    plot.loadBuildings();
                    player.sendMessage(Messages.PLOTCREATED.toString());
                }
            }
        }
    }

    private boolean checkPlot(Cuboid cuboid, Player player){
        for(PlayerPlot plot : mainInstance.getManager().getRegionPlot().get(mainInstance.getManager().getPlayerInRegion().get(player.getUniqueId()))){
            for(Location l: plot.getPlotArea().getCorners()){
                if(cuboid.getEnlargedCuboid((mainInstance.getConfig().getInt("plot-distance"))).contains(l)){
                    return true;
                }
            }
            for(Location l: cuboid.getCorners()){
                if(plot.getPlotArea().getEnlargedCuboid((mainInstance.getConfig().getInt("plot-distance"))).contains(l)){
                    return true;
                }
            }
        }


        return false;
    }

    private void addPlayerToPlotGroup(Player player, String arg1, String playerarg){
        if(!mainInstance.getManager().getPlayerPlotHashMap().containsKey(player.getUniqueId())){
            player.sendMessage(Messages.PLAYERDOESNOTHAVEAPLOT.toString());
            return;
        }
        if(Bukkit.getPlayer(playerarg) == null){
            player.sendMessage(Messages.ADDPLAYERNOTFOUND.toString());
            return;
        }
        Player addPlayer = Bukkit.getPlayer(playerarg);
        if(player.equals(addPlayer) && !player.getName().equals("ImPzyc0")){
            player.sendMessage(Messages.CANTADDYOURSELF.toString());
            return;
        }
        if(mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).getGuests().size()+mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).getMembers().size()+mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()).getHeadsOfHouse().size() > mainInstance.getConfig().getInt("player-plot-role-amount")){
            player.sendMessage(Messages.TOOMANYPLAYERSWITHRANK.toString());
            return;
        }
        PlayerPlot plot = mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId());
        if(arg1.equalsIgnoreCase("guest")){
            if(plot.getGuests().contains(player.getUniqueId())){
                player.sendMessage(Messages.PLAYERALREADYHASROLE.toString().replace("%addedplayer%", addPlayer.getName()));
                return;
            }
            plot.getHeadsOfHouse().remove(addPlayer.getUniqueId());
            plot.getMembers().remove(addPlayer.getUniqueId());
            plot.getGuests().add(addPlayer.getUniqueId());
            player.sendMessage(Messages.ADDEDGUEST.toString().replace("%addedplayer%", addPlayer.getName()));
        }else if(arg1.equalsIgnoreCase("member")){
            if(plot.getMembers().contains(player.getUniqueId())){
                player.sendMessage(Messages.PLAYERALREADYHASROLE.toString().replace("%addedplayer%", addPlayer.getName()));
                return;
            }
            plot.getGuests().remove(addPlayer.getUniqueId());
            plot.getHeadsOfHouse().remove(addPlayer.getUniqueId());
            plot.getMembers().add(addPlayer.getUniqueId());
            player.sendMessage(Messages.ADDEDMEMBER.toString().replace("%addedplayer%", addPlayer.getName()));
        }else if(arg1.equalsIgnoreCase("head")){
            if(plot.getHeadsOfHouse().contains(player.getUniqueId())){
                player.sendMessage(Messages.PLAYERALREADYHASROLE.toString().replace("%addedplayer%", addPlayer.getName()));
                return;
            }
            plot.getGuests().remove(addPlayer.getUniqueId());
            plot.getMembers().remove(addPlayer.getUniqueId());
            plot.getHeadsOfHouse().add(addPlayer.getUniqueId());
            player.sendMessage(Messages.ADDEDHEAD.toString().replace("%addedplayer%", addPlayer.getName()));
        }
    }

    private void removePlayerFromPlotGroup(Player player, String playerarg){
        if(!mainInstance.getManager().getPlayerPlotHashMap().containsKey(player.getUniqueId())){
            player.sendMessage(Messages.PLAYERDOESNOTHAVEAPLOT.toString());
            return;
        }
        PlayerPlot plot = mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId());

        boolean found = false;
        UUID addPlayerID = null;

        for(UUID id : plot.getMembers()){
            if(Bukkit.getOfflinePlayer(id).getName().equals(playerarg)){
                found = true;
                addPlayerID = id;
            }
        }
        for(UUID id : plot.getGuests()){
            if(Bukkit.getOfflinePlayer(id).getName().equals(playerarg)){
                found = true;
                addPlayerID = id;
            }
        }
        for(UUID id : plot.getHeadsOfHouse()){
            if(Bukkit.getOfflinePlayer(id).getName().equals(playerarg)){
                found = true;
                addPlayerID = id;
            }
        }

        if(!found){
            player.sendMessage(Messages.REMOVEPLAYERNOTFOUND.toString());
            return;
        }

        Player addPlayer = Bukkit.getPlayer(playerarg);
        if(addPlayer != null && player.equals(addPlayer) && !player.getName().equals("ImPzyc0")){
            player.sendMessage(Messages.CANTADDYOURSELF.toString());
            return;
        }

        plot.getMembers().remove(addPlayerID);
        plot.getGuests().remove(addPlayerID);
        plot.getHeadsOfHouse().remove(addPlayerID);
        player.sendMessage(Messages.REMOVEDPLAYERFROMGROUP.toString().replace("%player%", addPlayer.getName()));
    }

    private void deletePlot(Player player) {

        if(!mainInstance.getManager().getPlayerPlotHashMap().containsKey(player.getUniqueId())){
            player.sendMessage(Messages.NEEDTOHAVEAPLOTTODELETE.toString());
            return;
        }

        if(mainInstance.getManager().getActivePlayerPlots().contains(mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId()))){
            player.sendMessage(Messages.PLOTCANTBEACTIVEWHENDELETE.toString());
            return;
        }

        //löschen
        PlayerPlot plot = mainInstance.getManager().getPlayerPlotHashMap().get(player.getUniqueId());

        mainInstance.getManager().getInactivePlayerPlots().remove(plot);
        mainInstance.getManager().getRegionPlot().get(plot.getRegionIn()).remove(plot);
        mainInstance.getManager().getPlayerPlotHashMap().remove(player.getUniqueId());

        player.sendMessage(Messages.DELETEDPLOT.toString());


    }

    private void setStayPrice(int number, ItemStack stack){
        mainInstance.getManager().getdataFile().set("stayprice."+number, stack);
        mainInstance.getManager().getStayPrices().put(number, stack);

        try {
            mainInstance.getManager().getdataFile().save(mainInstance.getManager().getDataFile());
        } catch (IOException e) {
            e.printStackTrace();
        }


    }

    private void buyStayPrice(int number, Player player){

        if(player.getInventory().containsAtLeast(mainInstance.getManager().getStayPrices().get(number), mainInstance.getManager().getStayPrices().get(number).getAmount())){
            for(int i = 0; i<player.getInventory().getSize(); i++){
                if(player.getInventory().getItem(i) != null &&player.getInventory().getItem(i).isSimilar(mainInstance.getManager().getStayPrices().get(number))){
                    player.getInventory().getItem(i).setAmount(player.getInventory().getItem(i).getAmount()- mainInstance.getManager().getStayPrices().get(number).getAmount());
                    break;
                }
            }
        }else{
            player.sendMessage(Messages.NOTENOUGHCURRENCY.toString());
            return;
        }
        boolean found = false;
        String permissionOnPlayer = "";
        PermissionAttachmentInfo info = null;
        for (PermissionAttachmentInfo perm:player.getEffectivePermissions()){
            if(mainInstance.getManager().getStayPerms().containsKey(perm.getPermission())){
                found = true;
                permissionOnPlayer = perm.getPermission();
                info = perm;
            }
        }

        if(found){
            if(mainInstance.getManager().getStayPerms().get(permissionOnPlayer) > number){
                player.sendMessage(Messages.ALREADYHASHIGHERSTAYHOURS.toString());
                return;
            }
        }

        if(found){
            player.removeAttachment(info.getAttachment());
            return;
        }

        player.addAttachment(mainInstance, mainInstance.getConfig().getString("buildings-stay-permissions."+number), true);
        mainInstance.getManager().getPlayersWithStayPerms().put(player.getUniqueId(), mainInstance.getConfig().getString("buildings-stay-permissions."+number));
        player.sendMessage(Messages.SETHOURS.toString().replace("%hours%", String.valueOf(number)));
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if(args.length == 1 && !sender.isOp()){
            return StringUtil.copyPartialMatches(args[0], Arrays.asList("add", "create", "removerole", "deleteplot", "buystaytime"), new ArrayList<>());
        }
        if(args.length == 1 && sender.isOp()){
            return StringUtil.copyPartialMatches(args[0], Arrays.asList("stayprice","buystaytime","tpbuildingsworld", "tpback","create", "smallplotprice", "mediumplotprice", "largeplotprice", "add", "removerole", "deleteplot"), new ArrayList<>());
        }
        if(args.length == 2 && args[0].equalsIgnoreCase("create")){
            return StringUtil.copyPartialMatches(args[1], Arrays.asList("small", "medium", "large"), new ArrayList<>());
        }if(args.length == 2 && args[0].equalsIgnoreCase("add")){
            return StringUtil.copyPartialMatches(args[1], Arrays.asList("head", "member", "guest"), new ArrayList<>());
        }
        if(args.length == 2 && args[0].equalsIgnoreCase("buystaytime")){
            return StringUtil.copyPartialMatches(args[1], Arrays.asList("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"), new ArrayList<>());
        }
        if(args.length == 2 && args[0].equalsIgnoreCase("stayprice") && sender.isOp()){
            return StringUtil.copyPartialMatches(args[1], Arrays.asList("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"), new ArrayList<>());
        }
        return null;
    }
}
