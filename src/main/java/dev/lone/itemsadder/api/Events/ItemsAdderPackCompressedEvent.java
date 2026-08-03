package dev.lone.itemsadder.api.Events;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** ABI-compatible pack event. ItemsEngine does not emit it because CraftEngine owns pack generation. */
@SuppressWarnings("unused")
public class ItemsAdderPackCompressedEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Map<String, PackEntry> entries;

    public ItemsAdderPackCompressedEvent() { this(Map.of()); }
    public ItemsAdderPackCompressedEvent(Map<String, PackEntry> entries) {
        this.entries = new LinkedHashMap<>();
        if (entries != null) {
            this.entries.putAll(entries);
        }
    }
    public Map<String, PackEntry> getEntries() { return Map.copyOf(entries); }
    public PackEntry getEntry(String path) { return entries.get(path); }
    public void setEntry(String path, byte[] bytes) { entries.put(path, PackEntry.bytes(path, bytes)); }
    public void setTextEntry(String path, String text) {
        entries.put(path, PackEntry.bytes(path, text.getBytes(StandardCharsets.UTF_8)));
    }
    public void removeEntry(String path) { entries.remove(path); }
    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }

    @FunctionalInterface
    public interface EntryWriter { void writeTo(OutputStream output) throws IOException; }

    @FunctionalInterface
    public interface InputStreamSupplier { InputStream openStream() throws IOException; }

    public static class PackEntry {
        private String path;
        private InputStreamSupplier supplier;
        private boolean removed;

        public PackEntry() {}
        public static PackEntry stream(String path, InputStreamSupplier supplier) {
            PackEntry entry = new PackEntry();
            entry.path = path;
            entry.supplier = supplier;
            return entry;
        }
        public static PackEntry writer(String path, EntryWriter writer) {
            return stream(path, () -> {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                writer.writeTo(output);
                return new ByteArrayInputStream(output.toByteArray());
            });
        }
        public static PackEntry bytes(String path, byte[] bytes) {
            byte[] copy = bytes == null ? new byte[0] : bytes.clone();
            return stream(path, () -> new ByteArrayInputStream(copy));
        }
        public String getPath() { return path; }
        public InputStream openStream() throws IOException {
            return removed || supplier == null ? InputStream.nullInputStream() : supplier.openStream();
        }
        public byte[] getBytes() throws IOException {
            try (InputStream input = openStream()) {
                return input.readAllBytes();
            }
        }
        public String getText() throws IOException { return new String(getBytes(), StandardCharsets.UTF_8); }
        public void setBytes(byte[] bytes) {
            byte[] copy = bytes == null ? new byte[0] : bytes.clone();
            supplier = () -> new ByteArrayInputStream(copy);
            removed = false;
        }
        public void setText(String text) { setBytes(text.getBytes(StandardCharsets.UTF_8)); }
        public boolean isRemoved() { return removed; }
        public void remove() { removed = true; }
    }
}
