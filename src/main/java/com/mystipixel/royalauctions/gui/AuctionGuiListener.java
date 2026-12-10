package com.mystipixel.royalauctions.gui;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.InventoryHolder;

public final class AuctionGuiListener implements Listener {

    private final GuiManager manager;

    public AuctionGuiListener(GuiManager manager) {
        this.manager = manager;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getView().getTopInventory().getHolder();
        if (!(holder instanceof AuctionGui gui)) {
            return;
        }
        // Another plugin already refused this click (RoyalJoin pins its hotbar items this way): a click
        // in the player's own inventory must not deposit that item. Menu buttons still work.
        boolean refusedElsewhere = event.isCancelled();
        // Cancel everything, but still forward player-inventory clicks so the create screen can take
        // a deposit; each menu decides what to act on via isTopClick().
        event.setCancelled(true);
        if (refusedElsewhere && event.getClickedInventory() != event.getView().getTopInventory()) {
            gui.onRefusedClick(event);
            return;
        }
        gui.onClick(event);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof AuctionGui) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onCloseMenu(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof AuctionGui gui) {
            gui.onClose(event);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        manager.handleQuit(event.getPlayer());
    }
}
