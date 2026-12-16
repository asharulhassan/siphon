package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.map.Theme;
import com.siphon.ui.Art;

/** A floor vent that blasts scalding steam upwards on a timer. */
public class SteamVent extends Trap {
    /** Seconds per cycle. */
    private static final float CYCLE = 3.4f;
    /** Height of the steam column. */
    private static final float JET = 84f;
    /** Offset so vents are out of step. */
    private final float offset;
    /** True while it blasts. */
    private boolean blasting;
    /** True just before it blasts, so players get a warning. */
    private boolean warning;

    /**
     * Creates a vent.
     *
     * @param tx    column
     * @param ty    row
     * @param theme district
     */
    public SteamVent(int tx, int ty, Theme theme) {
        super(tx, ty, theme);
        this.x = tx * Tuning.TILE + 8;
        this.y = ty * Tuning.TILE + 8;
        this.width = 32;
        this.height = JET;
        this.offset = (tx % 3) * 0.9f;
    }

    @Override
    public void update(float dt, Level level) {
        float t = (level.getClock() + offset) % CYCLE;
        blasting = t > CYCLE * 0.6f;
        warning = !blasting && t > CYCLE * 0.45f;
        if ((blasting || warning) && MathUtils.random() < dt * 20) {
            level.particles.steam(centerX(), y, blasting);
        }
    }

    @Override
    public boolean isHarmful() {
        return blasting;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        batch.draw(art.region("steam_vent"), x - 4, y - 8, 40, 12);
    }
}
