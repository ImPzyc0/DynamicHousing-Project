package com.plugin.dynamichousing;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.*;
import org.bukkit.permissions.PermissionAttachmentInfo;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class HousingListener implements Listener {

    private final DynamicHousing mainInstance;
    private final HousingManager manager;

    private static final HashMap<UUID, Integer> playerAfterQuit = new HashMap<>();

    public HousingListener(DynamicHousing mainInstance) {
        this.mainInstance = mainInstance;
        this.manager = mainInstance.getManager();
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent e){
        Player player = e.getPlayer();
        checkClaimableRegion(player);
        checkEnteringPlot(player);
    }

    private void checkClaimableRegion(Player player){
        boolean inRegionYet = false;
        boolean inRegion = manager.getPlayerInRegion().containsKey(player.getUniqueId());
        for(Cuboid cuboid : manager.getClaimableRegions()){
            if((!inRegion && cuboid.contains(player.getLocation())) || (inRegion && cuboid.contains(player.getLocation()) && !manager.getPlayerInRegion().get(player.getUniqueId()).equals(cuboid))){
                manager.getPlayerInRegion().put(player.getUniqueId(), cuboid);
                player.sendMessage(Messages.ENTEREDCLAIMABLEREGION.toString());
                return;
            }if(inRegion && !inRegionYet && cuboid.contains(player.getLocation())){
                inRegionYet = true;
            }
        }
        if(!inRegionYet && inRegion){
            manager.getPlayerInRegion().remove(player.getUniqueId());
            player.sendMessage(Messages.LEFTCLAIMABLEREGION.toString());
        }
    }

    private void checkEnteringPlot(Player player){
        if(manager.getPlayerInRegion().containsKey(player.getUniqueId())){
            boolean found = false;
            for(PlayerPlot plot : manager.getRegionPlot().get(manager.getPlayerInRegion().get(player.getUniqueId()))){
                boolean contains = plot.getPlotArea().contains(player.getLocation());
                if(contains && (!player.getUniqueId().equals(plot.getOwner()) && !plot.getGuests().contains(player.getUniqueId()) && !plot.getMembers().contains(player.getUniqueId()) && !plot.getHeadsOfHouse().contains(player.getUniqueId())) && !player.isOp()){
                    plot.TeleportOutside(player);
                    player.sendMessage(Messages.NOTALLOWEDTOENTERPLOT.toString().replace("%player%", Bukkit.getOfflinePlayer(plot.getOwner()).getName()));
                }else if(contains && player.getUniqueId().equals(plot.getOwner()) && !manager.getPlayersInPlots().contains(player.getUniqueId())){
                    player.sendMessage(Messages.ENTEREDOWNPLOT.toString());
                    manager.getPlayersInPlots().add(player.getUniqueId());
                    found = true;
                } else if(contains && !manager.getPlayersInPlots().contains(player.getUniqueId())){
                    player.sendMessage(Messages.ENTEREDPLOTOF.toString().replace("%player%", Bukkit.getOfflinePlayer(plot.getOwner()).getName()));
                    manager.getPlayersInPlots().add(player.getUniqueId());
                    found = true;
                } else if(contains){
                    found = true;
                }
            }
            if(manager.getPlayersInPlots().contains(player.getUniqueId()) && !found && manager.getPlayersInPlots().contains(player.getUniqueId())){
                manager.getPlayersInPlots().remove(player.getUniqueId());
                player.sendMessage(Messages.LEFTPLOT.toString());
            }
        }
    }

    @EventHandler
    public void OnPlayerInteract(PlayerInteractEntityEvent e){
        checkAllowed(e.getPlayer(), e, new String[]{"head", "member"}, Messages.NOTALLOWED, e.getPlayer().getLocation(), e.getRightClicked().getLocation());
    }
    @EventHandler
    public void OnPlayerInteract(PlayerInteractEvent e){
        if(e.getClickedBlock() != null){
            if(e.getClickedBlock().getType().toString().contains("DOOR")){
                checkAllowed(e.getPlayer(), e, new String[]{"head", "member", "guest"}, Messages.NOTALLOWED, e.getPlayer().getLocation(), e.getClickedBlock().getLocation());
            }else {
                checkAllowed(e.getPlayer(), e, new String[]{"head", "member"}, Messages.NOTALLOWED, e.getPlayer().getLocation(), e.getClickedBlock().getLocation());
            }
        }
    }
    @EventHandler
    public void OnPlayerInteract(PlayerInteractAtEntityEvent e){
        checkAllowed(e.getPlayer(), e, new String[]{"head", "member"}, Messages.NOTALLOWED, e.getPlayer().getLocation(), e.getRightClicked().getLocation());
    }
    @EventHandler
    public void OnPlayerDamage(EntityDamageByEntityEvent e){
        if(e.getDamager().getType() == EntityType.PLAYER){
            checkAllowed((Player) e.getDamager(), e, new String[]{"head"}, Messages.NOTALLOWED, e.getDamager().getLocation(), e.getEntity().getLocation());
        }
    }
    @EventHandler
    public void OnBlockDestroy(BlockBreakEvent e){
        checkAllowed(e.getPlayer(), e, new String[]{"head"}, Messages.NOTALLOWED, e.getPlayer().getLocation(), e.getBlock().getLocation());
    }
    @EventHandler
    public void OnBlockPlace(BlockPlaceEvent e){
        checkAllowed(e.getPlayer(), e, new String[]{"head"}, Messages.NOTALLOWED, e.getPlayer().getLocation(),e.getBlock().getLocation());
    }

    private void checkAllowed(Player player, Cancellable c, String[] mustBeIn, Messages message, Location... l){
        for(PlayerPlot plot : manager.getActivePlayerPlots()){
            for(Location loc : l){
                if (plot.getPlotArea().contains(loc)) {
                    boolean allowed = false;
                    if(plot.getOwner().equals(player.getUniqueId())) allowed = true;
                    for(String idList : mustBeIn){
                        List<UUID> realList = null;
                        if(idList.equalsIgnoreCase("guest")){
                            realList = plot.getGuests();
                        }if(idList.equalsIgnoreCase("member")){
                            realList = plot.getMembers();
                        }
                        if(idList.equalsIgnoreCase("head")){
                            realList = plot.getHeadsOfHouse();
                        }
                        assert realList != null;
                        if(realList.contains(player.getUniqueId())){
                            allowed = true;
                            break;
                        }
                    }
                    if(player.isOp()) allowed = true;
                    if(!allowed) {
                        c.setCancelled(true);
                        player.sendMessage(message.toString().replace("%player%", Bukkit.getOfflinePlayer(plot.getOwner()).getName()));
                        return;
                    }                }
            }
        }
    }

    @EventHandler
    public void OnPlayerLeave(PlayerQuitEvent e){
        if(manager.getPlayerPlotHashMap().containsKey(e.getPlayer().getUniqueId()) && manager.getActivePlayerPlots().contains(manager.getPlayerPlotHashMap().get(e.getPlayer().getUniqueId()))){

            int multiplyier = 0;

            for (PermissionAttachmentInfo perm : e.getPlayer().getEffectivePermissions()){
                for(String perm2 : mainInstance.getManager().getStayPerms().keySet()){
                    if(perm.getPermission().equalsIgnoreCase(perm2)){
                        multiplyier=mainInstance.getManager().getStayPerms().get(perm2)*20*60*60;
                    }
                }
            }

            playerAfterQuit.put(e.getPlayer().getUniqueId(), Bukkit.getScheduler().scheduleSyncDelayedTask(mainInstance, new Runnable() {
                @Override
                public void run() {
                    manager.getPlayerPlotHashMap().get(e.getPlayer().getUniqueId()).makeInactive();
                    playerAfterQuit.remove(e.getPlayer().getUniqueId());
                }
            }, mainInstance.getConfig().getInt("plot-settings.remove-after-ticks")+multiplyier));
        }

        manager.getPlayersInPlots().remove(e.getPlayer().getUniqueId());
    }
    @EventHandler
    public void OnPlayerKick(PlayerKickEvent e){
        if(manager.getPlayerPlotHashMap().containsKey(e.getPlayer().getUniqueId()) && manager.getActivePlayerPlots().contains(manager.getPlayerPlotHashMap().get(e.getPlayer().getUniqueId()))){

            int multiplyier = 0;

            for (PermissionAttachmentInfo perm : e.getPlayer().getEffectivePermissions()){
                for(String perm2 : mainInstance.getManager().getStayPerms().keySet()){
                    if(perm.getPermission().equalsIgnoreCase(perm2)){
                        multiplyier=mainInstance.getManager().getStayPerms().get(perm2)*20*60*60;
                    }
                }
            }

            playerAfterQuit.put(e.getPlayer().getUniqueId(), Bukkit.getScheduler().scheduleSyncDelayedTask(mainInstance, new Runnable() {
                @Override
                public void run() {
                    manager.getPlayerPlotHashMap().get(e.getPlayer().getUniqueId()).makeInactive();
                    playerAfterQuit.remove(e.getPlayer().getUniqueId());
                }
            }, mainInstance.getConfig().getInt("plot-settings.remove-after-ticks")+multiplyier));
        }

        manager.getPlayersInPlots().remove(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void OnPlayerJoin(PlayerJoinEvent e){
        if(playerAfterQuit.containsKey(e.getPlayer().getUniqueId())){
            Bukkit.getScheduler().cancelTask(playerAfterQuit.get(e.getPlayer().getUniqueId()));
            playerAfterQuit.remove(e.getPlayer().getUniqueId());
        }

        if(mainInstance.getManager().getPlayersWithStayPerms().containsKey(e.getPlayer().getUniqueId())){
            e.getPlayer().addAttachment(mainInstance, mainInstance.getManager().getPlayersWithStayPerms().get(e.getPlayer().getUniqueId()), true);
        }
    }
}
