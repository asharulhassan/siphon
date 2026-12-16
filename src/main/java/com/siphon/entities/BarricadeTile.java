package com.siphon.entities;

import com.siphon.map.Theme;

/** A wooden barricade that blocks the way until fire burns it down. */
public class BarricadeTile extends WallTile {
    /**
     * Creates a barricade.
     *
     * @param tx    column
     * @param ty    row
     * @param theme visual theme
     */
    public BarricadeTile(int tx, int ty, Theme theme) {
        super(tx, ty, theme);
    }

    @Override
    protected String textureKey() {
        return "barricade";
    }
}
