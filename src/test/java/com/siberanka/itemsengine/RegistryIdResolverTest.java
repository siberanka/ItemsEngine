package com.siberanka.itemsengine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Set;
import org.junit.jupiter.api.Test;

class RegistryIdResolverTest {
    @Test
    void resolvesExactAndUniqueBareIds() {
        Set<String> registry = Set.of("demo:ruby", "demo:wand");

        assertEquals("demo:ruby", RegistryIdResolver.resolve(registry, "demo:ruby"));
        assertEquals("demo:ruby", RegistryIdResolver.resolve(registry, "ruby"));
        assertNull(RegistryIdResolver.resolve(registry, "missing"));
    }

    @Test
    void ambiguousBareIdsFailClosed() {
        Set<String> registry = Set.of("first:ruby", "second:ruby");

        assertNull(RegistryIdResolver.resolve(registry, "ruby"));
        assertEquals("second:ruby", RegistryIdResolver.resolve(registry, "second:ruby"));
    }

    @Test
    void malformedAndOversizedIdsFailClosed() {
        Set<String> registry = Set.of("demo:ruby");

        assertNull(RegistryIdResolver.resolve(registry, null));
        assertNull(RegistryIdResolver.resolve(registry, ""));
        assertNull(RegistryIdResolver.resolve(registry, "x".repeat(257)));
        assertNull(RegistryIdResolver.resolve(registry, "missing:ruby"));
    }
}
