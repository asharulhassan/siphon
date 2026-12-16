package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.map.Theme;
import com.siphon.ui.Art;

/**
 * Deep water. Falling in sweeps Wren back to the last safe ground and costs a heart.
 * Frost turns it to ice for a while: then it is solid and slippery. Draining a tank lowers it.
 */
public class WaterTile extends Tile {
    /** Seconds a frozen tile lasts. */
    public static final float FREEZE_TIME = 9f;
    /** Seconds of ice left, or 0 while liquid. */
    private float frozen;
    /** True if the tile below the surface: no waves drawn. */
    private boolean deep;

    /**
     * Creates water in grid coordinates.
     *
     * @param tx    column
     * @param ty    row
     * @param theme district look
     */
    public WaterTile(int tx, int ty, Theme theme) {
        super(tx, ty, theme);
    }

    /**
     * Freezes the tile.
     *
     * @param seconds how long the ice lasts
     */
    public void freeze(float seconds) {
        frozen = Math.max(frozen, seconds);
    }

    /** @return true while frozen */
    public boolean isFrozen() {
        return frozen > 0;
    }

    /**
     * Counts the ice down.
     *
     * @param dt    seconds
     * @param level the level, for the cracking effect
     */
    public void tick(float dt, Level level) {
        if (frozen <= 0) {
            return;
        }
        frozen -= dt;
        if (frozen <= 0) {
            frozen = 0;
            level.particles.sparkle(centerX(), y + height - 6, com.badlogic.gdx.graphics.Color.WHITE, 4);
        }
    }

    /**
     * Records whether more water lies above, so only the surface gets waves.
     *
     * @param value true when covered by more water
     */
    public void setDeep(boolean value) {
        deep = value;
    }

    @Override
    public boolean isSolid() {
        return frozen > 0;
    }

    @Override
    protected String textureKey() {
        return "water";
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        if (frozen > 0) {
            boolean crack = frozen < 2f && ((int) (time * 8)) % 2 == 0;
            batch.setColor(1f, 1f, 1f, crack ? 0.6f : 1f);
            batch.draw(art.region(deep ? "ice" : "ice_top"), x, y, width, height);
            batch.setColor(1, 1, 1, 1);
            return;
        }
        batch.setColor(1f, 1f, 1f, 0.82f);
        batch.draw(art.region("water"), x, y, width, height);
        if (!deep) {
            int frame = (int) (time * 4 + x / Tuning.TILE) % 4;
            batch.setColor(1f, 1f, 1f, 0.95f);
            batch.draw(art.frames("water_top")[frame], x, y + height - 16, width, 16);
            if (MathUtils.random() < 0.004f) {
                batch.setColor(1f, 1f, 1f, 0.6f);
                batch.draw(art.region("spark"), x + MathUtils.random(8, 40), y + height - 10, 6, 6);
            }
        }
        batch.setColor(1, 1, 1, 1);
    }
}
