package dev.lone.itemsadder.api.FontImages;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public class PlayerCustomHudWrapper extends PlayerQuantityHudWrapper {
    private static final int MAX_IMAGES = 256;
    private final List<FontImageWrapper> images = new ArrayList<>();

    public PlayerCustomHudWrapper(PlayerHudsHolderWrapper holder, String namespacedID) {
        super(holder, namespacedID);
    }

    public void clearFontImagesAndRefresh() { images.clear(); }

    public void setFontImages(List<FontImageWrapper> values) {
        images.clear();
        if (values != null) {
            images.addAll(values.stream().filter(java.util.Objects::nonNull).limit(MAX_IMAGES).toList());
        }
    }

    public void removeFontImageByIndex(int index) {
        if (index >= 0 && index < images.size()) {
            images.remove(index);
        }
    }

    public void addFontImageToIndex(FontImageWrapper image, int index) {
        if (image != null && images.size() < MAX_IMAGES && index >= 0 && index <= images.size()) {
            images.add(index, image);
        }
    }

    public void addFontImage(FontImageWrapper image) {
        if (image != null && images.size() < MAX_IMAGES) {
            images.add(image);
        }
    }

    public int getFontImagesCount() { return images.size(); }
}
