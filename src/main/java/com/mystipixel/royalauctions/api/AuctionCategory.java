package com.mystipixel.royalauctions.api;

import org.bukkit.Material;

/** A browse category from {@code categories/}, in the configured order. */
public interface AuctionCategory {

    String id();

    /** The configured name, with {@code &} colour codes. */
    String displayName();

    Material icon();
}
