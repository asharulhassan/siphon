package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.map.Theme;
import com.siphon.ui.Art;

/**
 * A tall chain-link fence that pulses with current. It blocks Wren like a wall; she can only pass by smoke-dashing
 * through it. Touching it while the current runs hurts.
 */
public class LiveFence extends Trap {
    /** Seconds per full on/off cycle. */
    private static final float CYCLE = 3.2f;
    /** Offset so neighbouring fences are out of step. */
    private final float offset;
    /** True while the current is on. */
    private boolean on;
    /** True once the pylon feeding it was drained: the fence is dead and can be walked through. */
    private boolean cut;

    /**
     * Creates a fence.
     *
     * @param tx    column
     * @param ty    row
     * @param theme district
     */
    public LiveFence(int tx, int ty, Theme theme) {
        super(tx, ty, theme);
        this.x = tx * Tuning.TILE + 12;
        this.y = ty * Tuning.TILE;
        this.width = 24;
        this.height = 168;
        this.offset = (tx % 4) * 0.8f;
    }

    /**
     * Kills the fence for good: its mesh drops and Wren can walk through.
     *
     * @param level the level, for the spark effect
     */
    public void cut(Level level) {
        if (!cut) {
            cut = true;
            on = false;
            level.particles.sparkle(centerX(), y + height - 20, com.badlogic.gdx.graphics.Color.CYAN, 14);
        }
    }

    /** @return true once the fence is dead */
    public boolean isCut() {
        return cut;
    }

    @Override
    public void update(float dt, Level level) {
        if (cut) {
            return;
        }
        on = (level.getClock() + offset) % CYCLE < CYCLE * 0.55f;
    }

    @Override
    public boolean isHarmful() {
        return on;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        if (cut) {
            batch.setColor(0.45f, 0.45f, 0.55f, 1f);
            batch.draw(art.region("fence_off"), x - 12, y, 48, 36);
            batch.setColor(1, 1, 1, 1);
            return;
        }
        batch.draw(art.region(on ? "fence_on" : "fence_off"), x - 12, y, 48, 168);
        if (on) {
            batch.setColor(0.24f, 0.95f, 1f, 0.3f + 0.15f * com.badlogic.gdx.math.MathUtils.sin(time * 30f));
            batch.draw(art.region("glow"), x - 36, y + 10, 96, 150);
            batch.setColor(1, 1, 1, 1);
        }
    }
}
