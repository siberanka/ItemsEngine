package com.siberanka.itemsengine.placeholder;

import com.siberanka.itemsengine.RegistryIdResolver;
import com.siberanka.itemsengine.bridge.CraftEngineBridge;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

/** ItemsAdder-compatible image and pixel-offset text token resolver. */
public final class ItemsAdderText {
    private static final int MAX_INPUT_LENGTH = 32_768;
    private static final Pattern INLINE_TOKEN = Pattern.compile(
            ":([a-z0-9_.-]+(?::[a-z0-9_./-]+){0,3}):", Pattern.CASE_INSENSITIVE);
    private static final Pattern EFFECT_TOKEN = Pattern.compile(
            "<(noshadow|rw|rj|r|w|j|b) ([^<>]{1,4096})>", Pattern.CASE_INSENSITIVE);
    private static final String OFFSET_PREFIX = "offset_";
    private static final int MAX_NETWORK_REPLACEMENTS = 256;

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

    /**
     * Finds bounded ItemsAdder inline tokens and maps them to CraftEngine packet tags.
     * Unknown and ambiguous tokens are deliberately omitted so foreign text stays untouched.
     */
    public static Map<String, String> networkReplacements(
            CraftEngineBridge bridge, String input) {
        Objects.requireNonNull(bridge, "bridge");
        if (input == null || input.length() > MAX_INPUT_LENGTH) {
            return Map.of();
        }
        Map<String, String> replacements = new LinkedHashMap<>();
        Matcher effectMatcher = EFFECT_TOKEN.matcher(input);
        while (effectMatcher.find() && replacements.size() < MAX_NETWORK_REPLACEMENTS) {
            String color = effectColor(effectMatcher.group(1));
            String content = networkEffectContent(bridge, effectMatcher.group(2));
            replacements.putIfAbsent(
                    effectMatcher.group(), "<#" + color + '>' + content + "</#" + color + '>');
        }
        Matcher matcher = INLINE_TOKEN.matcher(input);
        while (matcher.find() && replacements.size() < MAX_NETWORK_REPLACEMENTS) {
            String token = matcher.group(1);
            String replacement;
            if (token.startsWith(OFFSET_PREFIX)) {
                Integer offset = parseInteger(token.substring(OFFSET_PREFIX.length()));
                replacement = offset == null ? null : networkOffset(offset);
            } else {
                String id = resolveImageId(bridge, token);
                replacement = id == null ? null : bridge.imageNetworkTag(id);
            }
            if (replacement != null) {
                replacements.putIfAbsent(matcher.group(), replacement);
            }
        }
        return Collections.unmodifiableMap(replacements);
    }

    public static String resolveImageId(CraftEngineBridge bridge, String requested) {
        Objects.requireNonNull(bridge, "bridge");
        String registered = RegistryIdResolver.resolve(bridge.imageIds(), requested);
        if (registered != null) {
            return registered;
        }
        // Sprite cells are addressable but are not expanded into an unbounded registry.
        return requested != null && requested.indexOf(':') > 0 && bridge.imageText(requested) != null
                ? requested
                : null;
    }

    private static Integer parseInteger(String value) {
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static String networkOffset(int pixels) {
        if (pixels < -8_192 || pixels > 8_192) {
            return null;
        }
        StringBuilder result = new StringBuilder();
        int remaining = pixels;
        while (remaining != 0) {
            int part = Math.max(-256, Math.min(256, remaining));
            result.append("<shift:").append(part).append('>');
            remaining -= part;
        }
        return result.toString();
    }

    private static String networkEffectContent(CraftEngineBridge bridge, String content) {
        Matcher matcher = INLINE_TOKEN.matcher(content);
        StringBuilder result = new StringBuilder(content.length());
        int previous = 0;
        while (matcher.find()) {
            result.append(escapeMiniMessage(content.substring(previous, matcher.start())));
            String replacement = networkReplacements(bridge, matcher.group()).get(matcher.group());
            result.append(replacement == null
                    ? escapeMiniMessage(matcher.group())
                    : replacement);
            previous = matcher.end();
        }
        return result.append(escapeMiniMessage(content.substring(previous))).toString();
    }

    private static String escapeMiniMessage(String input) {
        return input.replace("\\", "\\\\").replace("<", "\\<");
    }

    private static String effectColor(String effect) {
        return switch (effect.toLowerCase(java.util.Locale.ROOT)) {
            case "noshadow" -> "4e5c24";
            case "r" -> "e6fffe";
            case "w" -> "e6fffa";
            case "rw" -> "e6fbfe";
            case "j" -> "e6fbfa";
            case "rj" -> "e6f7fe";
            case "b" -> "e6f7fa";
            default -> throw new IllegalArgumentException("Unknown ItemsAdder text effect");
        };
    }
}
