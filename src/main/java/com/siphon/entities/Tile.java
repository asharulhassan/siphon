package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.siphon.Tuning;
import com.siphon.map.Theme;
import com.siphon.ui.Art;

/** A single square of the level grid. Subclasses decide whether it blocks movement. */
public abstract class Tile extends GameObject {
    /** Visual theme used to pick the texture. */
    protected final Theme theme;
    /** True when nothing solid sits directly above (draws a grassy cap). */
    protected boolean exposedTop;
    /** True when the tile below is open water (draws a shadow under the overhang). */
    protected boolean openBottom;
    /** How many solid tiles lie above this one, used to shade deeper masonry darker. */
    private int depth;
    /** True when the tile to the left is open water. */
    protected boolean openLeft;
    /** True when the tile to the right is open water. */
    protected boolean openRight;

    /**
     * Creates a tile in grid coordinates.
     *
     * @param tx    column
     * @param ty    row (0 = bottom)
     * @param theme visual theme
     */
    protected Tile(int tx, int ty, Theme theme) {
        super(tx * Tuning.TILE, ty * Tuning.TILE, Tuning.TILE, Tuning.TILE);
        this.theme = theme;
    }

    /** @return true if nothing can pass through this tile */
    public boolean isSolid() {
        return false;
    }

    /** @return true if the tile can be stood on from above but passed from below */
    public boolean isSemiSolid() {
        return false;
    }

    /**
     * Records whether the tile above is empty so the surface can be drawn.
     *
     * @param exposed true if the tile above is not solid
     */
    public void setExposedTop(boolean exposed) {
        this.exposedTop = exposed;
    }

    /**
     * Name of the texture to draw.
     *
     * @return texture key understood by {@link Art#region(String)}
     */
    protected abstract String textureKey();

    /**
     * Records which sides face open water so the edges can be shaded.
     *
     * @param left   true if open on the left
     * @param right  true if open on the right
     * @param bottom true if open below
     */
    public void setOpenSides(boolean left, boolean right, boolean bottom) {
        openLeft = left;
        openRight = right;
        openBottom = bottom;
    }

    /**
     * Records how many solid tiles are stacked above this one.
     *
     * @param depth number of solid tiles above
     */
    public void setDepth(int depth) {
        this.depth = depth;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        int variant = (((int) (x / Tuning.TILE) * 7) + ((int) (y / Tuning.TILE) * 13)) & (Art.VARIANTS - 1);
        float shade = this instanceof BorderTile ? 1f : 1f - Math.min(depth, 5) * 0.1f;
        batch.setColor(shade, shade, shade * 1.04f, 1f);
        batch.draw(art.region(textureKey() + "_" + theme.name() + "_" + variant), x, y, width, height);
        batch.setColor(1, 1, 1, 1);
        if (isSolid() && !(this instanceof BorderTile)) {
            drawEdges(batch, art);
        }
    }

    /**
     * Draws soft shadows on the sides that face open water.
     *
     * @param batch batch
     * @param art   textures
     */
    private void drawEdges(SpriteBatch batch, Art art) {
        batch.setColor(0.01f, 0.01f, 0.05f, 1f);
        if (openBottom) {
            batch.draw(art.region("edge_shadow"), x, y - 12, width, 12, 0, 0, 1, 1, 0);
        }
        if (openLeft) {
            batch.draw(art.region("edge_shadow"), x - 12, y + height, 0, 0, height, 12, 1, 1, -90);
        }
        if (openRight) {
            batch.draw(art.region("edge_shadow"), x + width + 12, y, 0, 0, height, 12, 1, 1, 90);
        }
        batch.setColor(1, 1, 1, 1);
    }
}
