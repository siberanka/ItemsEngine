package dev.lone.itemsadder.api.FontImages;

import com.siberanka.itemsengine.ItemsEngineProvider;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.ChatColor;
import org.bukkit.permissions.Permissible;

/** ItemsAdder font-image facade backed by CraftEngine's stable image API. */
@SuppressWarnings({"deprecation", "unused"})
public class FontImageWrapper {
    private static final int MAX_REPLACEMENT_LENGTH = 32_768;

    private final String namespacedId;
    private TextColor color;
    private int offset;

    public FontImageWrapper(String namespacedID) throws IllegalArgumentException {
        if (namespacedID == null || namespacedID.length() > 256 || !namespacedID.contains(":")) {
            throw new IllegalArgumentException("Invalid namespaced image id");
        }
        this.namespacedId = namespacedID;
    }

    public static FontImageWrapper instance(String namespacedID) {
        FontImageWrapper wrapper = new FontImageWrapper(namespacedID);
        return wrapper.exists() ? wrapper : null;
    }

    public static Set<String> getNamespacedIdsInRegistry() {
        return ItemsEngineProvider.bridge().imageIds();
    }

    public static Map<String, String> getNamespacedIdsAndValueInRegistry() {
        LinkedHashMap<String, String> result = new LinkedHashMap<>();
        for (String id : getNamespacedIdsInRegistry()) {
            String value = ItemsEngineProvider.bridge().imageText(id);
            if (value != null) {
                result.put(id, value);
            }
        }
        return Map.copyOf(result);
    }

    public static String replaceFontImages(String string) {
        if (string == null || string.length() > MAX_REPLACEMENT_LENGTH) {
            return string;
        }
        String result = string;
        for (Map.Entry<String, String> entry : getNamespacedIdsAndValueInRegistry().entrySet()) {
            result = result.replace(':' + entry.getKey() + ':', entry.getValue());
            String id = entry.getKey();
            int separator = id.indexOf(':');
            if (separator >= 0) {
                result = result.replace(':' + id.substring(separator + 1) + ':', entry.getValue());
            }
        }
        return result;
    }

    public static Component replaceFontImages(Component adventureComponent) {
        if (adventureComponent == null) {
            return null;
        }
        Component result = adventureComponent;
        for (String id : getNamespacedIdsInRegistry()) {
            Component replacement = ItemsEngineProvider.bridge().imageComponent(id);
            if (replacement == null) {
                continue;
            }
            result = result.replaceText(builder -> builder.matchLiteral(':' + id + ':')
                    .replacement(replacement));
        }
        return result;
    }

    public static String replaceFontImages(Permissible player, String string) {
        return replaceFontImages(string);
    }

    public static Component replaceFontImages(
            Permissible player, Component adventureComponent) {
        return replaceFontImages(adventureComponent);
    }

    public static String applyPixelsOffsetToString(String string, int offset) {
        return string;
    }

    public String getNamespacedID() {
        return namespacedId;
    }

    public boolean exists() {
        return ItemsEngineProvider.bridge().imageIds().contains(namespacedId)
                || ItemsEngineProvider.bridge().imageText(namespacedId) != null;
    }

    public String getString() {
        return ItemsEngineProvider.bridge().imageText(namespacedId);
    }

    public int getWidth() {
        return 0;
    }

    public int getHeight() {
        return 0;
    }

    public String applyPixelsOffset(int pixels) {
        return getString();
    }

    public TextColor getColor() {
        return color;
    }

    public FontImageWrapper setColor(TextColor color) {
        this.color = color;
        return this;
    }

    public FontImageWrapper setColor(ChatColor bukkitChatColor) {
        if (bukkitChatColor != null && bukkitChatColor.isColor()) {
            this.color = TextColor.color(bukkitChatColor.asBungee().getColor().getRGB());
        }
        return this;
    }

    public FontImageWrapper setOffset(int offset) {
        this.offset = offset;
        return this;
    }

    public int getOffset() {
        return offset;
    }

    public String internalGetUnicode() {
        return getString();
    }

    Component asComponent() {
        Component component = ItemsEngineProvider.bridge().imageComponent(namespacedId);
        if (component == null) {
            String text = getString();
            component = text == null ? Component.empty() : Component.text(text);
        }
        return color == null ? component : component.color(color);
    }
}
