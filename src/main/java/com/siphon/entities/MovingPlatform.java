package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.ui.Art;

/** A turtle that swims back and forth; bodies can stand on it and are carried along. */
public class MovingPlatform extends GameObject {
    /** Travel speed in px/s. */
    private static final float SPEED = 70f;
    /** Leftmost position. */
    private final float minX;
    /** Rightmost position. */
    private final float maxX;
    /** Direction: 1 right, -1 left. */
    private int dir = 1;
    /** Distance moved in the last frame. */
    private float dx;

    /**
     * Creates a turtle that swims between two positions.
     *
     * @param tx column where it starts
     * @param ty row
     */
    public MovingPlatform(int tx, int ty) {
        super(tx * Tuning.TILE, ty * Tuning.TILE + 12, Tuning.TILE * 3, 20);
        minX = x - 2 * Tuning.TILE;
        maxX = x + 8 * Tuning.TILE;
    }

    @Override
    public void update(float dt, Level level) {
        float before = x;
        x += dir * SPEED * dt;
        if (x > maxX) {
            x = maxX;
            dir = -1;
        } else if (x < minX) {
            x = minX;
            dir = 1;
        }
        dx = x - before;
    }

    /** @return how far the platform moved during the last frame */
    public float getDx() {
        return dx;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        batch.draw(art.region("steelcap_OLD_TOWN_1"), x, y - 4, width, 28);
    }
}
