package com.siphon.entities;

import com.siphon.map.Level;

/** An item lying in the level that the player collects by touching it. */
public abstract class Pickup extends GameObject {
    /** True once collected. */
    private boolean collected;

    /**
     * Creates a pickup centred in a grid cell.
     *
     * @param tx   column
     * @param ty   row
     * @param size size in pixels
     */
    protected Pickup(int tx, int ty, float size) {
        super(tx * 48 + (48 - size) / 2f, ty * 48 + (48 - size) / 2f, size, size);
    }

    /**
     * Collects the pickup once and applies its effect.
     *
     * @param player the collecting player
     * @param level  the level
     */
    public void collect(Wren player, Level level) {
        if (!collected) {
            collected = true;
            level.particles.sparkle(centerX(), centerY(), new com.badlogic.gdx.graphics.Color(1f, 0.95f, 0.6f, 1f), 8);
            onCollect(player, level);
        }
    }

    /**
     * Applies the effect of the pickup.
     *
     * @param player the collecting player
     * @param level  the level
     */
    protected abstract void onCollect(Wren player, Level level);

    /** @return true once collected */
    public boolean isCollected() {
        return collected;
    }

    /**
     * Vertical bobbing offset used when drawing.
     *
     * @param time seconds
     * @return offset in pixels
     */
    protected float bob(float time) {
        return (float) Math.sin(time * 3f + x * 0.05f) * 3f;
    }
}
