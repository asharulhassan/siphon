package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.ui.Art;

/**
 * Spark sensor plate. Helix tuned it to sparks and steel, so Wren (born without a spark) does not register on it.
 * The gates stay open while a Static decoy stands on it; a steel crate dropped onto it locks in place and keeps them open.
 */
public class Plate extends GameObject {
    /** True while something registers on it this frame. */
    private boolean pressed;
    /** True once a crate is locked on it. */
    private boolean crate;

    /**
     * Creates a plate in grid coordinates.
     *
     * @param tx column
     * @param ty row
     */
    public Plate(int tx, int ty) {
        super(tx * Tuning.TILE, ty * Tuning.TILE, Tuning.TILE, 10);
    }

    @Override
    public void update(float dt, Level level) {
        if (!crate) {
            for (Crate c : level.crates) {
                if (c.centerX() > x && c.centerX() < x + width && c.getY() < y + height + 4) {
                    c.lock(centerX());
                    crate = true;
                }
            }
        }
        pressed = crate || (level.decoy != null && level.decoy.isAlive() && standsOn(level.decoy));
    }

    /**
     * Tells whether an object stands on the plate.
     *
     * @param o the object
     * @return true if its feet are on the plate
     */
    private boolean standsOn(GameObject o) {
        return o != null && o.centerX() > x - 4 && o.centerX() < x + width + 4 && o.getY() < y + height + 6 && o.getY() >= y - 4;
    }

    /** @return true while weighed down */
    public boolean isPressed() {
        return pressed;
    }

    /** @return true if a crate holds it down for good */
    public boolean hasCrate() {
        return crate;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        batch.draw(art.region(pressed ? "plate_down" : "plate"), x, y, width, height);
    }
}
