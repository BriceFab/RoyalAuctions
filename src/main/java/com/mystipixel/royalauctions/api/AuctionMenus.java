package com.mystipixel.royalauctions.api;

import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Menus another plugin draws instead of the chest menus, for the players it chooses. Register one
 * implementation with Bukkit's {@code ServicesManager}; RoyalAuctions asks it each time a command or a
 * link opens a menu, and opens its chest menu when the answer is {@code false}. Build the menus with
 * {@link AuctionHouse}. Called on the main thread.
 */
public interface AuctionMenus {

    /** The landing menu ({@code /ah}). */
    boolean hub(Player player);

    /** Listings for sale, filtered by a category id and a search when not null. */
    boolean browse(Player player, String category, String search);

    /** Active auctions the player bid on. */
    boolean bids(Player player);

    /** The player's own active listings. */
    boolean listings(Player player);

    /** Items and sale earnings waiting for the player. */
    boolean collection(Player player);

    /** Another player's active listings. */
    boolean seller(Player player, UUID seller, String sellerName);

    /** Putting an item up for sale. */
    boolean sell(Player player);
}
