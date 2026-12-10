package com.mystipixel.royalauctions.config;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BundleMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UntradeableKeysTest {
    static final Logger LOG = Logger.getLogger("test");
    static final NamespacedKey JOIN = new NamespacedKey("royaljoin", "item-id");

    static ItemStack tagged(NamespacedKey... keys) {
        ItemStack stack = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        PersistentDataContainer pdc = mock(PersistentDataContainer.class);
        for (NamespacedKey key : keys) {
            when(pdc.has(key)).thenReturn(true);
        }
        when(pdc.getKeys()).thenReturn(Set.of(keys));
        when(meta.getPersistentDataContainer()).thenReturn(pdc);
        when(stack.hasItemMeta()).thenReturn(true);
        when(stack.getItemMeta()).thenReturn(meta);
        return stack;
    }

    @Test void theDefaultRefusesRoyalJoinItems() {
        UntradeableKeys keys = UntradeableKeys.parse(UntradeableKeys.DEFAULTS, LOG);
        assertTrue(keys.refuses(tagged(JOIN)));
        assertFalse(keys.refuses(tagged(new NamespacedKey("other", "item-id"))));
        assertFalse(keys.refuses(tagged()));
        assertFalse(keys.refuses(mock(ItemStack.class)));   // no meta
        assertFalse(keys.refuses(null));
    }
    @Test void aWildcardCoversTheWholeNamespace() {
        UntradeableKeys keys = UntradeableKeys.parse(List.of("RoyalJoin:*"), LOG);
        assertTrue(keys.refuses(tagged(new NamespacedKey("royaljoin", "anything"))));
        assertFalse(keys.refuses(tagged(new NamespacedKey("ecoitems", "item"))));
    }
    @Test void anEmptyListTurnsTheCheckOff() {
        assertTrue(UntradeableKeys.parse(List.of(), LOG).isEmpty());
        assertFalse(UntradeableKeys.parse(List.of(), LOG).refuses(tagged(JOIN)));
    }
    @Test void badEntriesAreSkipped() {
        UntradeableKeys keys = UntradeableKeys.parse(java.util.Arrays.asList("no-colon", "Bad Key:x", "", null,
                "royaljoin:item-id"), LOG);
        assertTrue(keys.refuses(tagged(JOIN)));
    }
    @Test void aTaggedItemInsideABundleIsRefused() {
        UntradeableKeys keys = UntradeableKeys.parse(UntradeableKeys.DEFAULTS, LOG);
        ItemStack inside = tagged(JOIN);
        assertTrue(keys.refuses(bundleHolding(bundleHolding(inside))));
        assertFalse(keys.refuses(bundleHolding(tagged())));
    }
    @Test void nestingIsBounded() {
        UntradeableKeys keys = UntradeableKeys.parse(UntradeableKeys.DEFAULTS, LOG);
        ItemStack deep = tagged(JOIN);
        for (int i = 0; i < 20; i++) {
            deep = bundleHolding(deep);
        }
        assertFalse(keys.refuses(deep));
    }
    static ItemStack bundleHolding(ItemStack inside) {
        ItemStack bundle = mock(ItemStack.class);
        BundleMeta meta = mock(BundleMeta.class);
        when(meta.getItems()).thenReturn(List.of(inside));
        when(meta.getPersistentDataContainer()).thenReturn(mock(PersistentDataContainer.class));
        when(bundle.hasItemMeta()).thenReturn(true);
        when(bundle.getItemMeta()).thenReturn(meta);
        return bundle;
    }
}
