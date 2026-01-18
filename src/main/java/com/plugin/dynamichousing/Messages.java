package com.plugin.dynamichousing;

import org.bukkit.ChatColor;

public enum Messages {

    SERVERSTART("Housing Plugin enabled!"),
    PRICESNOTSET("The Plot prices haven't been set yet"),
    PRICECHANGED("The Plot prices were changed"),
    ENTEREDCLAIMABLEREGION(ChatColor.AQUA+"You entered a Region in which you can claim Plots!"),
    LEFTCLAIMABLEREGION(ChatColor.AQUA+"You left a Region in which you can claim Plots!"),
    PLOTCREATESIZENOTSPECIFIED(ChatColor.RED+"You didnt specify the plot size (small, medium, large)!"),
    NOTENOUGHCURRENCY(ChatColor.RED+"You don't have enough money to buy this!"),
    ALREADYACTIVEPLOT(ChatColor.RED+"You already have an active Plot!"),
    NOTINCLAIMABLEPLOT(ChatColor.RED+"You are not in a region with claimable Plots!"),
    CANTMAKEANEWPLOTHERE(ChatColor.RED+"You can't make a new Plot here!"),
    PLOTCREATED(ChatColor.GREEN+"Plot was created!"),
    PLOTMADEBIGGER(ChatColor.GREEN+"Plot was set!"),
    NOTALLOWEDTOENTERPLOT(ChatColor.RED+"You are not allowed to enter the plot of %player%!"),
    ENTEREDOWNPLOT(ChatColor.GREEN+"You entered your own plot!"),
    NOTALLOWED(ChatColor.RED+"You don't have the right to perform this action in the plot of %player%!"),
    SPECIFYRANK(ChatColor.RED+"You need to specify which role you want to give the Player! Guest, member or head"),
    PLAYERNOSPECIFIED(ChatColor.RED+"You need to specify the Player!"),
    ADDPLAYERNOTFOUND(ChatColor.RED+"Couldn't find the specified Player! Are they online?"),
    PLAYERDOESNOTHAVEAPLOT(ChatColor.RED+"You need to have created a plot to use this command!"),
    TOOMANYPLAYERSWITHRANK(ChatColor.RED +"You have too many people with a rank in the Plot!"),
    ADDEDGUEST(ChatColor.GREEN+"Added %addedplayer% as a Guest!"),
    ADDEDMEMBER(ChatColor.GREEN+"Added %addedplayer% as a Member!"),
    ADDEDHEAD(ChatColor.GREEN+"Added %addedplayer% as a Head of the House!"),
    CANTADDYOURSELF(ChatColor.RED+"You can't add yourself!"),
    PLAYERALREADYHASROLE(ChatColor.RED+"%addedplayer% already has the role!"),
    REMOVEPLAYERNOTFOUND(ChatColor.RED+"Couldn't find the specified Player! Do they have a rank?"),
    REMOVEDPLAYERFROMGROUP(ChatColor.GREEN+"Removed %player%'s role!"),
    LEFTPLOT("You left the plot!"),
    ENTEREDPLOTOF(ChatColor.GREEN+"You entered the plot of %player%"),
    CANNOTBUYSMALLERPLOT(ChatColor.RED+"You can only buy a new plot that has the same size or bigger than your plot!"),
    NEEDTOHAVEAPLOTTODELETE(ChatColor.RED+"You need to have bought a plot to delete it!"),
    DELETEDPLOT(ChatColor.GREEN+"You deleted your plot!"),
    PLOTCANTBEACTIVEWHENDELETE(ChatColor.RED+"You can't have your plot active and delete it!"),
    INVALIDPRICENUMBER(ChatColor.RED+"You need to specify a number between 1 and 12!"),
    SETSTAYPRICE("Stayprice was set!"),
    SETHOURS(ChatColor.GREEN+"Set the amount of hours the plot will stay after logging off to %hours%!"),
    ALREADYHASHIGHERSTAYHOURS(ChatColor.GREEN+"You have already bought a permission that lets your plot stay longer!"),
    HELPCOMMAND("All commands: \n" +
            "/plot create <size(small, medium, large)> - Buy a plot with the specified size\n" +
            "/plot add <role(guest, member, head)> <playername> - Give an online player a role in your plot\n" +
            "/plot removerole <playername> - Remove the role from a player\n" +
            "/plot deleteplot - Delete your inactive plot to remove the buildings, aswell as the size of it\n" +
            "/plot buystaytime  <time(1-12)> - Buy hours, that your Plot will stay after going offline\n" +
            "/plot help - help command\n" +
            "/plot help create - help command for creating plots, aswell as how they work\n"),
    UNKOWNCOMMAND(ChatColor.RED+"Unknown command! Run /plot help for more info!"),
    CREATEHELPCOMMAND("To create a plot:\n" +
            "/plot create <size(small, medium, big)>\n" +
            "You pay and then the plot gets created\n" +
            "You can add and remove roles from players with /plot add <player> and /plot removrole <player>\n" +
            "Everything that you build inside your plot will be saved\n" +
            "And when you go offline, what you built inside your plot will be saved, and the old terrain put into the plot again\n" +
            "When you buy another plot, that is the same size or bigger, what you built before will be pasted into the new plot\n" +
            "To delete what you've built before, aswell as other data\n" +
            "/plot deleteplot - delete your inactive plot to remove the buildings and other data");

    public void setMessage(String message) {
        this.message = message;
    }

    private String message;

    Messages(String message) {
        this.message = message;
    }

    @Override
    public String toString(){
        return message;
    }

}
