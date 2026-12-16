package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.siphon.Tuning;
import com.siphon.map.Theme;
import com.siphon.ui.Art;

/** A stationary hazard. The art changes with the level theme (urchin, fire coral, fishing hook). */
public class Trap extends GameObject {
    /** Theme that picks the sprite. */
    protected final Theme theme;

    /**
     * Creates a trap in grid coordinates with a hitbox slightly smaller than its tile.
     *
     * @param tx    column
     * @param ty    row
     * @param theme visual theme
     */
    public Trap(int tx, int ty, Theme theme) {
        super(tx * Tuning.TILE + 8, ty * Tuning.TILE + 2, Tuning.TILE - 16, Tuning.TILE - 10);
        this.theme = theme;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        batch.draw(art.region("trap_" + theme.name()), x - 8, y - 2, Tuning.TILE, Tuning.TILE);
    }

    /** @return true while this trap can hurt (timed traps override this) */
    public boolean isHarmful() {
        return true;
    }
}
