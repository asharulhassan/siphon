package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.Tuning;
import com.siphon.audio.Audio;
import com.siphon.map.Level;
import com.siphon.ui.Art;

/**
 * A dead gas lamp in Blackout's arena. A fireball lights it for a few seconds; its light is the only place where
 * Blackout can be hurt. Blackout swallows the light again when he is caught in it.
 */
public class ArenaLamp extends GameObject {
    /** Seconds a lamp burns. */
    public static final float BURN_TIME = 8f;
    /** Radius of its light in pixels. */
    public static final float RADIUS = 150f;
    /** Seconds of light left. */
    private float lit;

    /**
     * Creates a lamp post standing on row ty.
     *
     * @param tx column
     * @param ty row
     */
    public ArenaLamp(int tx, int ty) {
        super(tx * Tuning.TILE + 14, ty * Tuning.TILE, 20, 132);
    }

    @Override
    public void update(float dt, Level level) {
        lit = Math.max(0, lit - dt);
        if (lit > 0 && MathUtils.random() < dt * 6) {
            level.particles.embers(centerX() + MathUtils.random(-6, 6), y + height - 14, 1);
        }
    }

    /**
     * Lights the lamp.
     *
     * @param level the level
     */
    public void ignite(Level level) {
        if (lit <= 0) {
            Audio.sfx("burst");
        }
        lit = BURN_TIME;
        level.particles.embers(centerX(), y + height - 14, 10);
    }

    /**
     * Puts the lamp out.
     *
     * @param level the level
     */
    public void snuff(Level level) {
        lit = 0;
        level.particles.puff(centerX(), y + height - 14);
    }

    /** @return true while burning */
    public boolean isLit() {
        return lit > 0;
    }

    /** @return seconds of light left */
    public float getLit() {
        return lit;
    }

    /** @return centre of the flame */
    public float lightY() {
        return y + height - 14;
    }

    /**
     * Tells whether a point is inside the pool of light.
     *
     * @param px x
     * @param py y
     * @return true if lit
     */
    public boolean lights(float px, float py) {
        float dx = px - centerX();
        float dy = py - lightY();
        return lit > 0 && dx * dx + dy * dy < RADIUS * RADIUS;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        if (lit > 0) {
            float blink = lit < 2f && ((int) (time * 8)) % 2 == 0 ? 0.5f : 1f;
            batch.setColor(1f, 0.62f, 0.25f, 0.45f * blink);
            batch.draw(art.region("glow"), centerX() - RADIUS, lightY() - RADIUS, RADIUS * 2, RADIUS * 2);
            batch.setColor(1, 1, 1, 1);
        }
        batch.draw(art.region(lit > 0 ? "lamppost_lit" : "lamppost"), centerX() - 18, y, 36, height);
        if (lit > 0) {
            TextureRegionHolder.flame(batch, art, centerX(), lightY() - 6, time);
        }
    }
}
