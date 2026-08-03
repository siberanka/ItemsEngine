package com.siberanka.itemsengine.bridge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ReflectionSupportTest {
    @Test
    void selectsCompatibleOverloadsAndPrimitiveParameters() {
        assertEquals("integer", ReflectionSupport.invokeStatic(Fixture.class, "kind", 4));
        assertEquals("text", ReflectionSupport.invokeStatic(Fixture.class, "kind", "value"));
        assertEquals(7, ReflectionSupport.invokeInstance(new Fixture(), "increment", 6));
    }

    @Test
    void knownAlternativeNamesFailClosed() {
        assertEquals("fallback", ReflectionSupport.invokeFirst(new Fixture(), "missing", "fallback"));
        assertThrows(ReflectionSupport.BridgeAccessException.class,
                () -> ReflectionSupport.invokeStatic(Fixture.class, "kind", new Object()));
        assertTrue(ReflectionSupport.hasMethod(Fixture.class, "increment", 1));
    }

    public static final class Fixture {
        public static String kind(Integer value) { return "integer"; }
        public static String kind(String value) { return "text"; }
        public int increment(int value) { return value + 1; }
        public String fallback() { return "fallback"; }
    }
}
