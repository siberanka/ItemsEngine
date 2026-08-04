package com.siberanka.itemsengine.bridge;

/** A bounded CraftEngine image reference with an optional sprite-sheet cell. */
record ImageReference(String imageId, int row, int column) {
    private static final int MAX_REFERENCE_LENGTH = 256;
    private static final int MAX_COORDINATE = 4_096;

    static ImageReference parse(String value) {
        if (value == null || value.isEmpty() || value.length() > MAX_REFERENCE_LENGTH) {
            return null;
        }
        String[] parts = value.split(":", -1);
        if (parts.length < 2 || parts.length > 4 || parts[0].isEmpty() || parts[1].isEmpty()) {
            return null;
        }
        int row = parts.length >= 3 ? coordinate(parts[2]) : 0;
        int column = parts.length == 4 ? coordinate(parts[3]) : 0;
        if (row < 0 || column < 0) {
            return null;
        }
        return new ImageReference(parts[0] + ':' + parts[1], row, column);
    }

    private static int coordinate(String value) {
        try {
            int parsed = Integer.parseInt(value);
            return parsed >= 0 && parsed <= MAX_COORDINATE ? parsed : -1;
        } catch (NumberFormatException exception) {
            return -1;
        }
    }
}
