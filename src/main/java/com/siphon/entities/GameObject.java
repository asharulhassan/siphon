package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.siphon.map.Level;
import com.siphon.ui.Art;

/** Root of the class hierarchy: every tile, entity and item has a position, a size and can draw itself. */
public abstract class GameObject {
    /** Left edge in world pixels. */
    protected float x;
    /** Bottom edge in world pixels (y points up, 0 = bottom of the level). */
    protected float y;
    /** Width in pixels. */
    protected float width;
    /** Height in pixels. */
    protected float height;
    /** Shared rectangle returned by {@link #bounds()}. */
    private final Rectangle rect = new Rectangle();

    /**
     * Creates an object.
     *
     * @param x      left edge
     * @param y      bottom edge
     * @param width  width
     * @param height height
     */
    protected GameObject(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Advances the object by one frame. Does nothing by default.
     *
     * @param dt    seconds since the last frame
     * @param level the level this object lives in
     */
    public void update(float dt, Level level) {
    }

    /**
     * Draws the object.
     *
     * @param batch sprite batch that is already begun
     * @param art   texture provider
     * @param time  seconds since the level started (for animations)
     */
    public abstract void render(SpriteBatch batch, Art art, float time);

    /**
     * Returns the bounding box (the same instance every call, do not keep it).
     *
     * @return bounds in world pixels
     */
    public Rectangle bounds() {
        return rect.set(x, y, width, height);
    }

    /**
     * Tests whether two objects overlap.
     *
     * @param other the other object
     * @return true if their boxes overlap
     */
    public boolean overlaps(GameObject other) {
        return x < other.x + other.width && x + width > other.x && y < other.y + other.height && y + height > other.y;
    }

    /** @return left edge */
    public float getX() {
        return x;
    }

    /** @return bottom edge */
    public float getY() {
        return y;
    }

    /** @return width */
    public float getWidth() {
        return width;
    }

    /** @return height */
    public float getHeight() {
        return height;
    }

    /** @return horizontal centre */
    public float centerX() {
        return x + width / 2f;
    }

    /** @return vertical centre */
    public float centerY() {
        return y + height / 2f;
    }
}
