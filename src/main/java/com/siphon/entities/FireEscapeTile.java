package com.siphon.entities;

import com.siphon.map.Theme;

/** A fire escape or awning: Wren can jump up through it, stand on it and drop through it with Down. */
public class FireEscapeTile extends Tile {
    /**
     * Creates a fire escape tile.
     *
     * @param tx    column
     * @param ty    row
     * @param theme visual theme
     */
    public FireEscapeTile(int tx, int ty, Theme theme) {
        super(tx, ty, theme);
    }

    @Override
    public boolean isSemiSolid() {
        return true;
    }

    @Override
    protected String textureKey() {
        return "escape";
    }
}
