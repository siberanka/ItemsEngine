package com.siberanka.itemsengine.bridge;

/** Immutable public image properties available through CraftEngine's stable font model. */
public record ImageMetadata(
        int codepoint,
        int height,
        int ascent,
        int rows,
        int columns,
        String font,
        String file) {}
