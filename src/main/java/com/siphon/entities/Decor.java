package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.siphon.Tuning;
import com.siphon.map.Theme;
import com.siphon.ui.Art;

/** Purely visual scenery (kelp, coral, bones, chains) that sways gently on top of terrain. */
public class Decor extends GameObject {
    /** Theme that picks the sprite. */
    private final Theme theme;
    /** Which of the theme's decoration images to use. */
    private final int kind;
    /** Draw scale. */
    private final float scale;
    /** True if it sways in the current. */
    private final boolean sways;

    /**
     * Creates a decoration standing on top of a tile.
     *
     * @param tx    column of the tile it stands on
     * @param ty    row of the tile it stands on
     * @param theme visual theme
     * @param kind  variation
     * @param scale size factor
     */
    public Decor(int tx, int ty, Theme theme, int kind, float scale) {
        super(tx * Tuning.TILE, (ty + 1) * Tuning.TILE - 4, 48 * scale, 56 * scale);
        this.theme = theme;
        this.kind = kind;
        this.scale = scale;
        this.sways = false;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        float angle = sways ? (float) Math.sin(time * 1.6f + x * 0.05f) * 4f : 0f;
        batch.draw(art.region("decor_" + theme.name() + "_" + kind), x, y, width / 2f, 0, width, height, 1, 1, angle);
    }
}
