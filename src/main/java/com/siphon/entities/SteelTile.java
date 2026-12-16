package com.siphon.entities;

import com.siphon.map.Theme;

/** Plated wall of a factory or rooftop shed: solid like a wall but drawn as riveted steel. */
public class SteelTile extends WallTile {
    /**
     * Creates a steel tile.
     *
     * @param tx    column
     * @param ty    row
     * @param theme visual theme
     */
    public SteelTile(int tx, int ty, Theme theme) {
        super(tx, ty, theme);
    }

    @Override
    protected String textureKey() {
        return exposedTop ? "steelcap" : "steel";
    }
}
