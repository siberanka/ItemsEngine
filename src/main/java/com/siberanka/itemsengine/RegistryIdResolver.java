package com.siberanka.itemsengine;

import java.util.Objects;
import java.util.Set;

/** Resolves an exact namespaced ID or a unique bare registry ID. */
public final class RegistryIdResolver {
    private static final int MAX_ID_LENGTH = 256;

    private RegistryIdResolver() {}

    public static String resolve(Set<String> registry, String requested) {
        Objects.requireNonNull(registry, "registry");
        if (requested == null || requested.isEmpty() || requested.length() > MAX_ID_LENGTH) {
            return null;
        }
        if (registry.contains(requested)) {
            return requested;
        }
        if (requested.indexOf(':') >= 0) {
            return null;
        }

        String match = null;
        String suffix = ':' + requested;
        for (String candidate : registry) {
            if (!candidate.endsWith(suffix)) {
                continue;
            }
            if (match != null) {
                return null;
            }
            match = candidate;
        }
        return match;
    }
}
