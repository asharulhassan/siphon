package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.ui.Art;

/**
 * A steel crate. Wren can shove it by walking into it, or pull and push it from afar with Magnet.
 * Dropped onto a pressure plate it locks in place and opens the gates. A crate lost down a gap returns to where it started.
 */
public class Crate extends MovingBody {
    /** How quickly a sliding crate stops on the ground, per second. */
    private static final float FRICTION = 3.5f;
    /** True once the crate sits on the plate. */
    private boolean locked;
    /** Starting position. */
    private final float homeX;
    /** Starting position. */
    private final float homeY;
    /** Seconds of the magnet highlight left. */
    private float glow;
    /** Seconds the magnet keeps driving the crate, even if it scrapes a wall on the way up. */
    private float drive;

    /**
     * Creates a crate in grid coordinates.
     *
     * @param tx column
     * @param ty row
     */
    public Crate(int tx, int ty) {
        super(tx * Tuning.TILE + 1, ty * Tuning.TILE, Tuning.TILE - 2, Tuning.TILE - 2);
        homeX = x;
        homeY = y;
    }

    @Override
    public void update(float dt, Level level) {
        glow = Math.max(0, glow - dt);
        drive = Math.max(0, drive - dt);
        if (locked) {
            return;
        }
        if (vx != 0 && moveX(level, vx * dt) && drive <= 0) {
            vx = 0;
        }
        if (onGround && drive <= 0) {
            vx *= Math.max(0, 1f - FRICTION * dt);
            if (Math.abs(vx) < 8) {
                vx = 0;
            }
        }
        vy = Math.max(vy - Tuning.GRAVITY * dt, -Tuning.MAX_FALL);
        moveY(level, vy * dt);
        if (y + height < 0) {
            x = homeX;
            y = homeY;
            vx = 0;
            vy = 0;
            level.announce("The crate fell. It is back where it started.");
        }
    }

    /**
     * Magnet force: sets the crate sliding.
     *
     * @param speed horizontal speed, negative to the left
     */
    public void magnetise(float speed) {
        if (locked) {
            return;
        }
        vx = speed;
        vy = Math.max(vy, 500f);
        drive = 0.3f;
        glow = 0.4f;
    }

    /**
     * Sends the crate back to where it started (after it smashed into a boss).
     *
     * @param level the level, for the effect
     */
    public void sendHome(Level level) {
        level.particles.debris(centerX(), centerY());
        x = homeX;
        y = homeY;
        vx = 0;
        vy = 0;
        drive = 0;
        level.particles.sparkle(centerX(), centerY(), com.badlogic.gdx.graphics.Color.CYAN, 10);
    }

    /**
     * Locks the crate on a plate.
     *
     * @param centerX centre of the plate
     */
    public void lock(float centerX) {
        locked = true;
        vx = 0;
        x = centerX - width / 2f;
    }

    /** @return true once it sits on the plate */
    public boolean isLocked() {
        return locked;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        if (glow > 0) {
            batch.setColor(0.24f, 0.95f, 1f, glow * 1.5f);
            batch.draw(art.region("glow"), centerX() - 50, centerY() - 50, 100, 100);
            batch.setColor(1, 1, 1, 1);
        }
        batch.draw(art.region("crate"), x, y, width, height);
        if (locked) {
            batch.setColor(0.24f, 0.95f, 1f, 0.5f + 0.2f * MathUtils.sin(time * 5));
            batch.draw(art.region("white"), x + 6, y + height - 6, width - 12, 3);
            batch.setColor(1, 1, 1, 1);
        }
    }
}
