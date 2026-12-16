package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.siphon.audio.Audio;
import com.siphon.map.Level;
import com.siphon.ui.Art;

/** A small collectible: med patch, overcharge cell, kinetic boots or spark shield. */
public class PowerItem extends Pickup {
    /** What a power item does. */
    public enum Kind {
        /** Restores a heart. */
        MED("item_med", "Med patch: +1 heart"),
        /** Fills the power meters. */
        CELL("item_cell", "Overcharge cell: meters filled"),
        /** Faster running for a while. */
        BOOTS("item_boots", "Kinetic boots: faster for 12 seconds"),
        /** Absorbs one hit. */
        SHIELD("item_shield", "Spark shield: absorbs one hit");

        /** Art key. */
        final String art;
        /** Pick-up message. */
        final String message;

        /**
         * Creates a kind.
         *
         * @param art     art key
         * @param message message shown when collected
         */
        Kind(String art, String message) {
            this.art = art;
            this.message = message;
        }
    }

    /** What this item does. */
    private final Kind kind;

    /**
     * Creates an item.
     *
     * @param tx   column
     * @param ty   row
     * @param kind what it does
     */
    public PowerItem(int tx, int ty, Kind kind) {
        super(tx, ty, 28);
        this.kind = kind;
    }

    @Override
    protected void onCollect(Wren player, Level level) {
        switch (kind) {
            case MED:
                player.heal();
                break;
            case CELL:
                player.recharge(100);
                break;
            case BOOTS:
                player.giveBoots(12f);
                break;
            default:
                player.giveShield();
                break;
        }
        level.announce(kind.message);
        Audio.sfx("pickup");
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        batch.setColor(1f, 1f, 1f, 0.3f);
        batch.draw(art.region("glow"), centerX() - 26, centerY() - 26, 52, 52);
        batch.setColor(1, 1, 1, 1);
        batch.draw(art.region(kind.art), x, y + bob(time), width, height);
    }
}
