package com.siberanka.itemsengine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.lone.itemsadder.api.Events.ItemsAdderFirstLoadEvent;
import dev.lone.itemsadder.api.Events.ItemsAdderLoadDataEvent;
import org.junit.jupiter.api.Test;

class EventsCompatibilityTest {
    @Test
    void loadFlagsAndHandlerListsAreStable() {
        ItemsAdderLoadDataEvent first = new ItemsAdderLoadDataEvent(false, false);
        ItemsAdderLoadDataEvent reload = new ItemsAdderLoadDataEvent(true, false);

        assertFalse(first.isReload());
        assertTrue(reload.isReload());
        assertSame(ItemsAdderLoadDataEvent.getHandlerList(), first.getHandlers());
        assertSame(ItemsAdderFirstLoadEvent.getHandlerList(), new ItemsAdderFirstLoadEvent().getHandlers());
    }
}
