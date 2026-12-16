package com.siphon.entities;

import com.siphon.map.Theme;

/** A gate that blocks the way until the pressure plate is pressed. */
public class GateTile extends WallTile {
    /** True once the plate has been pressed. */
    private boolean open;

    /**
     * Creates a closed gate.
     *
     * @param tx    column
     * @param ty    row
     * @param theme visual theme
     */
    public GateTile(int tx, int ty, Theme theme) {
        super(tx, ty, theme);
    }

    /** Opens the gate for good. */
    public void open() {
        open = true;
    }

    /**
     * Opens or closes the gate.
     *
     * @param value true to open
     */
    public void setOpen(boolean value) {
        open = value;
    }

    @Override
    public boolean isSolid() {
        return !open;
    }

    @Override
    protected String textureKey() {
        return open ? "gate_open" : "gate";
    }
}
