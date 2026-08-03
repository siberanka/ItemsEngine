package dev.lone.itemsadder.api.FontImages;

/** In-memory compatibility state for an unsupported ItemsAdder HUD. */
@SuppressWarnings("unused")
public class PlayerHudWrapper {
    protected final PlayerHudsHolderWrapper holder;
    protected final String namespacedId;
    private int offsetX;
    private boolean visible;

    public PlayerHudWrapper(PlayerHudsHolderWrapper holder, String namespacedID) {
        this.holder = holder;
        this.namespacedId = namespacedID;
    }

    public boolean exists() { return false; }
    public String getNamespacedID() { return namespacedId; }
    public int getInitialOffsetX() { return 0; }
    public int getOffsetX() { return offsetX; }
    public void setOffsetX(int offsetX) { this.offsetX = offsetX; }
    public void setVisible(boolean visible) { this.visible = visible; }
    public boolean isVisible() { return visible; }
}
