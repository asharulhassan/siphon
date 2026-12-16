package com.siphon.entities;

import com.siphon.map.Theme;

/** A metal grate: solid for Wren, but smoke can slip through it during a smoke dash. */
public class GrateTile extends WallTile {
    /**
     * Creates a grate.
     *
     * @param tx    column
     * @param ty    row
     * @param theme visual theme
     */
    public GrateTile(int tx, int ty, Theme theme) {
        super(tx, ty, theme);
    }

    @Override
    protected String textureKey() {
        return "grate";
    }
}
