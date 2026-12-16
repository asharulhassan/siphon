package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.ui.Art;

/** The exit clam. It opens only when the player holds the golden pearl. */
public class Exit extends GameObject {
    /** True when the player has the key. */
    private boolean open;
    /** District look. */
    private final com.siphon.map.Theme theme;

    /**
     * Creates the exit.
     *
     * @param tx column
     * @param ty    row
     * @param theme district look of the door
     */
    public Exit(int tx, int ty, com.siphon.map.Theme theme) {
        super(tx * Tuning.TILE, ty * Tuning.TILE, Tuning.TILE, Tuning.TILE * 2);
        this.theme = theme;
    }

    @Override
    public void update(float dt, Level level) {
        open = level.getPlayer() != null && level.getPlayer().hasKey();
    }

    /** @return true if the clam is open */
    public boolean isOpen() {
        return open;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        batch.draw(art.region((open ? "door_open_" : "door_closed_") + theme.name()), x, y, width, height);
    }
}
