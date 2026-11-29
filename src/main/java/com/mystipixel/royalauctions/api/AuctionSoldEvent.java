package com.mystipixel.royalauctions.api;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * A listing sold: a buy-now purchase, or an auction that ended with a bid. Called on the main thread
 * once the sale is committed (the item waits for the buyer, the payout for the seller), in any
 * currency. Informational: it cannot be cancelled. A sale finished by recovery after a crash is
 * reported then; key anything you record on {@link #listingId()}.
 */
public final class AuctionSoldEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final UUID listingId;
    private final UUID sellerId;
    private final String sellerName;
    private final UUID buyerId;
    private final String buyerName;
    private final double price;
    private final String currency;
    private final String itemName;
    private final boolean auction;

    public AuctionSoldEvent(UUID listingId, UUID sellerId, String sellerName, UUID buyerId, String buyerName,
                            double price, String currency, String itemName, boolean auction) {
        this.listingId = listingId; this.sellerId = sellerId; this.sellerName = sellerName;
        this.buyerId = buyerId; this.buyerName = buyerName; this.price = price;
        this.currency = currency; this.itemName = itemName; this.auction = auction;
    }

    public UUID listingId() { return listingId; }
    public UUID sellerId() { return sellerId; }
    public String sellerName() { return sellerName; }
    public UUID buyerId() { return buyerId; }
    public String buyerName() { return buyerName; }
    /** What the buyer paid, before the seller's sale tax, in {@link #currency()}. */
    public double price() { return price; }
    /** The {@link AuctionCurrency#id()} of the listing, {@link AuctionCurrency#MONEY} for Vault money. */
    public String currency() { return currency; }
    /** The listing's item name as shown in the menus, plain text. */
    public String itemName() { return itemName; }
    /** True for an auction won by its top bid, false for a buy-now purchase. */
    public boolean auction() { return auction; }

    @Override
    public @NotNull HandlerList getHandlers() { return HANDLERS; }

    public static @NotNull HandlerList getHandlerList() { return HANDLERS; }
}
