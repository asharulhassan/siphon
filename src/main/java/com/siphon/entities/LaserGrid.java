package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.map.Theme;
import com.siphon.ui.Art;

/**
 * Helix security laser: a beam three tiles tall that flicks on and off. It burns Wren unless she is cloaked by Static.
 * Draining a screen nearby shuts it down for good.
 */
public class LaserGrid extends Trap {
    /** Length of one on/off cycle in seconds. */
    private static final float CYCLE = 2.4f;
    /** Height of the beam. */
    private static final float BEAM = 3 * Tuning.TILE;
    /** Offset into the cycle, so neighbouring lasers do not switch together. */
    private final float offset;
    /** True while the beam is on. */
    private boolean on;
    /** True once shut down. */
    private boolean dead;

    /**
     * Creates a laser standing on the cell above tile (tx, ty - 1).
     *
     * @param tx    column
     * @param ty    row
     * @param theme district look
     */
    public LaserGrid(int tx, int ty, Theme theme) {
        super(tx, ty, theme);
        this.x = tx * Tuning.TILE + 18;
        this.y = ty * Tuning.TILE;
        this.width = 12;
        this.height = BEAM;
        this.offset = (tx % 3) * 0.8f;
    }

    /**
     * Shuts the laser down for good.
     *
     * @param level the level, for the effect
     */
    public void shutDown(Level level) {
        if (!dead) {
            dead = true;
            on = false;
            level.particles.sparkle(centerX(), y + height - 10, Power.STATIC.color, 10);
        }
    }

    /** @return true once shut down */
    public boolean isDead() {
        return dead;
    }

    @Override
    public void update(float dt, Level level) {
        if (!dead) {
            on = (level.getClock() + offset) % CYCLE < CYCLE * 0.6f;
        }
    }

    @Override
    public boolean isHarmful() {
        return on;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        batch.draw(art.region("laser_emitter"), x - 12, y, 36, 16);
        batch.draw(art.region("laser_emitter"), x - 12, y + height, 36, -16);
        if (!on) {
            if (!dead) {
                batch.setColor(1f, 0.2f, 0.3f, 0.25f);
                batch.draw(art.region("white"), centerX() - 1, y + 16, 2, height - 32);
                batch.setColor(1, 1, 1, 1);
            }
            return;
        }
        float w = 4 + 2 * MathUtils.sin(time * 40f);
        batch.setColor(1f, 0.15f, 0.25f, 0.35f);
        batch.draw(art.region("glow"), centerX() - 26, y, 52, height);
        batch.setColor(1f, 0.25f, 0.35f, 1f);
        batch.draw(art.region("white"), centerX() - w / 2f, y + 14, w, height - 28);
        batch.setColor(1f, 0.9f, 0.9f, 1f);
        batch.draw(art.region("white"), centerX() - 1, y + 14, 2, height - 28);
        batch.setColor(1, 1, 1, 1);
    }
}
