package com.mystipixel.royalauctions.gui;

import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class AuctionGuiListenerTest {

    private final AuctionGui gui = mock(AuctionGui.class);
    private final Inventory top = mock(Inventory.class);
    private final Inventory bottom = mock(Inventory.class);
    private final AuctionGuiListener listener = new AuctionGuiListener(null);

    private InventoryClickEvent click(Inventory clicked, boolean cancelledBefore) {
        when(top.getHolder()).thenReturn(gui);
        InventoryView view = mock(InventoryView.class);
        when(view.getTopInventory()).thenReturn(top);
        InventoryClickEvent event = mock(InventoryClickEvent.class);
        when(event.getView()).thenReturn(view);
        when(event.getClickedInventory()).thenReturn(clicked);
        when(event.isCancelled()).thenReturn(cancelledBefore);
        return event;
    }

    // RoyalJoin cancels clicks on its pinned items; the create screen must not take one as a deposit
    @Test void aPlayerInventoryClickAnotherPluginCancelledIsNotForwarded() {
        InventoryClickEvent event = click(bottom, true);
        listener.onClick(event);
        verify(event).setCancelled(true);
        verify(gui, never()).onClick(any());
        // still handed to the menu, which may explain why nothing happened
        verify(gui).onRefusedClick(event);
    }
    @Test void menuButtonsStillWorkWhenAnotherPluginCancelled() {
        InventoryClickEvent event = click(top, true);
        listener.onClick(event);
        verify(gui).onClick(event);
    }
    @Test void anOrdinaryPlayerInventoryClickIsForwarded() {
        InventoryClickEvent event = click(bottom, false);
        listener.onClick(event);
        verify(event).setCancelled(true);
        verify(gui).onClick(event);
        verify(gui, never()).onRefusedClick(any());
    }
    @Test void aMenuButtonAnotherPluginCancelledIsNotTreatedAsRefused() {
        InventoryClickEvent event = click(top, true);
        listener.onClick(event);
        verify(gui, never()).onRefusedClick(any());
    }
}
