package com.siphon.entities;

import com.siphon.map.Theme;

/** The unbreakable world border around the level. */
public class BorderTile extends WallTile {
    /**
     * Creates a border tile.
     *
     * @param tx    column
     * @param ty    row
     * @param theme visual theme
     */
    public BorderTile(int tx, int ty, Theme theme) {
        super(tx, ty, theme);
    }

    @Override
    protected String textureKey() {
        return "border";
    }
}
