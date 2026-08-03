package dev.lone.itemsadder.api.FontImages;

@SuppressWarnings("unused")
public class PlayerQuantityHudWrapper extends PlayerHudWrapper {
    private float value;

    public PlayerQuantityHudWrapper(PlayerHudsHolderWrapper holder, String namespacedID) {
        super(holder, namespacedID);
    }

    public void setFloatValue(float value) {
        this.value = Float.isFinite(value) ? value : 0.0F;
    }

    public float getFloatValue() {
        return value;
    }
}
