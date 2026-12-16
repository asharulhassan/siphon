package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.ui.Art;

/**
 * A glass spark canister. A key canister is simply collected and opens the district gate. A bottled canister holds
 * a person's spark: Wren must choose to free it (a heart and an ally) or drain it (an Ember upgrade).
 */
public class Canister extends Pickup {
    /** True for the canister that works as the level key. */
    private final boolean keyCanister;
    /** True once the player has decided what to do with it. */
    private boolean resolved;

    /**
     * Creates a canister.
     *
     * @param tx          column
     * @param ty          row
     * @param keyCanister true for the key canister
     */
    public Canister(int tx, int ty, boolean keyCanister) {
        super(tx, ty, 30);
        this.keyCanister = keyCanister;
        this.height = 44;
        this.y -= 6;
    }

    /** @return true if this canister is the level key */
    public boolean isKey() {
        return keyCanister;
    }

    /** @return true once freed or drained */
    public boolean isResolved() {
        return resolved;
    }

    /**
     * Frees the bottled spark.
     *
     * @param wren  the player
     * @param level the level
     */
    public void free(Wren wren, Level level) {
        resolved = true;
        wren.freeSpark();
        level.particles.sparkle(centerX(), centerY(), com.badlogic.gdx.graphics.Color.CYAN, 22);
        level.announce("Freed! They thank you and press a heart into your hands.");
    }

    /**
     * Drains the bottled spark.
     *
     * @param wren  the player
     * @param level the level
     */
    public void drain(Wren wren, Level level) {
        resolved = true;
        wren.drainSpark();
        level.particles.sparkle(centerX(), centerY(), com.badlogic.gdx.graphics.Color.ORANGE, 22);
        level.announce("Drained. Ember grows stronger, but the canister goes dark.");
    }

    @Override
    protected void onCollect(Wren player, Level level) {
        if (keyCanister) {
            player.takeKey();
            level.announce("Key canister taken. The gate will open.");
            com.siphon.audio.Audio.sfx("key");
        }
    }

    @Override
    public void collect(Wren player, Level level) {
        if (keyCanister) {
            super.collect(player, level);
        }
    }

    @Override
    public boolean isCollected() {
        return keyCanister ? super.isCollected() : resolved;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        String key = keyCanister ? "canister_key" : "canister_full";
        float pulse = 0.35f + 0.15f * MathUtils.sin(time * 4f + x);
        if (keyCanister) {
            batch.setColor(0.24f, 0.95f, 1f, pulse);
        } else {
            batch.setColor(1f, 0.42f, 0.16f, pulse);
        }
        batch.draw(art.region("glow"), centerX() - 40, centerY() - 40, 80, 80);
        batch.setColor(1, 1, 1, 1);
        batch.draw(art.region(key), x, y + bob(time) * 0.4f, 28, 44);
    }
}
