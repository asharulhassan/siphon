package com.siphon.entities;

import com.siphon.map.Theme;

/** Ordinary solid terrain (rock, sand, mud, pier). */
public class WallTile extends Tile {
    /**
     * Creates a wall.
     *
     * @param tx    column
     * @param ty    row
     * @param theme visual theme
     */
    public WallTile(int tx, int ty, Theme theme) {
        super(tx, ty, theme);
    }

    @Override
    public boolean isSolid() {
        return true;
    }

    @Override
    protected String textureKey() {
        return exposedTop ? "cap" : "wall";
    }
}
