package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.Tuning;
import com.siphon.ui.Art;

/** A giant broadcast screen in Anchor's arena. Anchor hides inside one at a time and fires his beam from it. */
public class BossScreen extends GameObject {
    /** True while Anchor is on this screen. */
    private boolean onAir;

    /**
     * Creates a screen standing on row ty.
     *
     * @param tx column
     * @param ty row
     */
    public BossScreen(int tx, int ty) {
        super(tx * Tuning.TILE - 20, ty * Tuning.TILE, 88, 80);
    }

    /**
     * Marks whether Anchor is on this screen.
     *
     * @param value true while he is in it
     */
    public void setOnAir(boolean value) {
        onAir = value;
    }

    /** @return true while Anchor is on it */
    public boolean isOnAir() {
        return onAir;
    }

    /** @return height of the beam it fires */
    public float beamY() {
        return y + 44;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        if (onAir) {
            batch.setColor(1f, 0.24f, 0.78f, 0.35f + 0.1f * MathUtils.sin(time * 8f));
            batch.draw(art.region("glow"), centerX() - 90, y - 40, 180, 180);
            batch.setColor(1, 1, 1, 1);
        }
        batch.draw(art.region(onAir ? "bigscreen_anchor" : "bigscreen"), x, y, width, height);
        if (!onAir && ((int) (time * 12 + x)) % 7 == 0) {
            batch.setColor(1f, 1f, 1f, 0.15f);
            batch.draw(art.region("white"), x + 8, y + 24 + MathUtils.random(0, 44), width - 16, 2);
            batch.setColor(1, 1, 1, 1);
        }
    }
}
