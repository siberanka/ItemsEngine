package com.siberanka.itemsengine.placeholder;

import com.siberanka.itemsengine.bridge.CraftEngineBridge;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

/** ItemsAdder-compatible image and pixel-offset text token resolver. */
public final class ItemsAdderText {
    private static final int MAX_INPUT_LENGTH = 32_768;
    private static final Pattern INLINE_TOKEN = Pattern.compile(
            ":([a-z0-9_.-]+(?::[a-z0-9_./-]+)?):", Pattern.CASE_INSENSITIVE);
    private static final String OFFSET_PREFIX = "offset_";

    private ItemsAdderText() {}

    public static String imagePlaceholder(CraftEngineBridge bridge, String parameters) {
        Objects.requireNonNull(bridge, "bridge");
        if (parameters == null || parameters.isEmpty() || parameters.length() > 256) {
            return null;
        }
        if (parameters.startsWith(OFFSET_PREFIX)) {
            Integer offset = parseInteger(parameters.substring(OFFSET_PREFIX.length()));
            return offset == null ? null : bridge.pixelOffset(offset);
        }
        String id = resolveImageId(bridge, parameters);
        return id == null ? null : bridge.imageText(id);
    }

    public static String replaceInline(CraftEngineBridge bridge, String input) {
        Objects.requireNonNull(bridge, "bridge");
        if (input == null || input.length() > MAX_INPUT_LENGTH) {
            return input;
        }
        Matcher matcher = INLINE_TOKEN.matcher(input);
        StringBuffer result = new StringBuffer(input.length());
        while (matcher.find()) {
            String replacement = imagePlaceholder(bridge, matcher.group(1));
            matcher.appendReplacement(
                    result, Matcher.quoteReplacement(replacement == null ? matcher.group() : replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    public static Component replaceInline(CraftEngineBridge bridge, Component input) {
        Objects.requireNonNull(bridge, "bridge");
        if (input == null) {
            return null;
        }
        if (PlainTextComponentSerializer.plainText().serialize(input).length() > MAX_INPUT_LENGTH) {
            return input;
        }
        return input.replaceText(builder -> builder.match(INLINE_TOKEN).replacement((match, original) -> {
            String token = match.group(1);
            if (token.startsWith(OFFSET_PREFIX)) {
                Integer offset = parseInteger(token.substring(OFFSET_PREFIX.length()));
                String raw = offset == null ? null : bridge.pixelOffset(offset);
                return raw == null ? original.build() : Component.text(raw);
            }
            String id = resolveImageId(bridge, token);
            if (id == null) {
                return original.build();
            }
            Component component = bridge.imageComponent(id);
            if (component != null) {
                return component;
            }
            String raw = bridge.imageText(id);
            return raw == null ? original.build() : Component.text(raw);
        }));
    }

    public static String resolveImageId(CraftEngineBridge bridge, String requested) {
        Objects.requireNonNull(bridge, "bridge");
        if (requested == null || requested.isEmpty() || requested.length() > 256) {
            return null;
        }
        if (requested.indexOf(':') >= 0) {
            return bridge.imageIds().contains(requested) || bridge.imageText(requested) != null
                    ? requested
                    : null;
        }
        List<String> matches = new ArrayList<>(2);
        String suffix = ':' + requested;
        for (String id : bridge.imageIds()) {
            if (id.endsWith(suffix)) {
                matches.add(id);
                if (matches.size() > 1) {
                    return null;
                }
            }
        }
        return matches.size() == 1 ? matches.getFirst() : null;
    }

    private static Integer parseInteger(String value) {
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
