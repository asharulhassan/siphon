package com.siphon.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.ui.Art;
import java.util.ArrayList;
import java.util.List;

/** Small visual effects: bubbles, sparkles, debris and speed puffs. Purely cosmetic. */
public class Particles {
    /** One particle. */
    private static final class P {
        /** Position. */
        float x;
        /** Position. */
        float y;
        /** Velocity. */
        float vx;
        /** Velocity. */
        float vy;
        /** Seconds left. */
        float life;
        /** Total lifetime. */
        float maxLife;
        /** Start size. */
        float size;
        /** Upward acceleration (positive floats up, negative sinks). */
        float lift;
        /** Texture key. */
        String image;
        /** Tint. */
        Color color;
        /** True to wobble sideways like a bubble. */
        boolean wobble;
    }

    /** Hard cap so effects can never slow the game down. */
    private static final int MAX = 600;
    /** Live particles. */
    private final List<P> list = new ArrayList<>();

    /**
     * Adds a particle.
     *
     * @param x      x
     * @param y      y
     * @param vx     x speed
     * @param vy     y speed
     * @param life   seconds
     * @param size   size in pixels
     * @param lift   upward acceleration
     * @param image  texture key
     * @param color  tint
     * @param wobble bubble wobble
     */
    private void add(float x, float y, float vx, float vy, float life, float size, float lift, String image, Color color,
                     boolean wobble) {
        if (list.size() >= MAX) {
            return;
        }
        P p = new P();
        p.x = x;
        p.y = y;
        p.vx = vx;
        p.vy = vy;
        p.life = life;
        p.maxLife = life;
        p.size = size;
        p.lift = lift;
        p.image = image;
        p.color = color;
        p.wobble = wobble;
        list.add(p);
    }

    /**
     * A few rising embers.
     *
     * @param x     x
     * @param y     y
     * @param count how many
     */
    public void embers(float x, float y, int count) {
        for (int i = 0; i < count; i++) {
            add(x + MathUtils.random(-5, 5), y, MathUtils.random(-18, 18), MathUtils.random(30, 90), MathUtils.random(0.5f, 1.0f),
                    MathUtils.random(5, 9), 20, "ember", new Color(1f, MathUtils.random(0.4f, 0.8f), 0.15f, 1f), true);
        }
    }

    /**
     * Spawns a stream of fire flowing from a source to Wren's hand.
     *
     * @param sx source x
     * @param sy source y
     * @param tx target x
     * @param ty target y
     */
    public void drain(float sx, float sy, float tx, float ty) {
        float t = MathUtils.random();
        add(sx + (tx - sx) * t, sy + (ty - sy) * t + MathUtils.random(-6, 6), (tx - sx) * 1.2f, (ty - sy) * 1.2f, 0.4f,
                MathUtils.random(6, 11), 0, "ember", new Color(1f, 0.7f, 0.2f, 1f), false);
    }

    /**
     * Spawns a puff of dark smoke for the dash trail.
     *
     * @param x x
     * @param y y
     */
    public void smoke(float x, float y) {
        add(x, y, MathUtils.random(-14, 14), MathUtils.random(-6, 18), 0.5f, MathUtils.random(22, 36), 0, "glow",
                new Color(0.45f, 0.4f, 0.55f, 0.6f), false);
    }

    /**
     * Spawns steam.
     *
     * @param x     x
     * @param y     y
     * @param blast true for a full blast
     */
    public void steam(float x, float y, boolean blast) {
        add(x + MathUtils.random(-8, 8), y, MathUtils.random(-14, 14), blast ? MathUtils.random(160, 260) : MathUtils.random(30, 70),
                blast ? 0.5f : 0.4f, MathUtils.random(12, 22), -40, "glow", new Color(0.9f, 0.95f, 1f, blast ? 0.6f : 0.25f), false);
    }

    /**
     * Spawns bubbles (kept as a general rising puff).
     *
     * @param x     x
     * @param y     y
     * @param count count
     */
    public void bubbles(float x, float y, int count) {
        for (int i = 0; i < count; i++) {
            add(x + MathUtils.random(-6, 6), y + MathUtils.random(-4, 4), MathUtils.random(-20, 20), MathUtils.random(-10, 30),
                    MathUtils.random(0.7f, 1.4f), MathUtils.random(5, 11), 70, "spark", Color.WHITE, true);
        }
    }

    /**
     * A ring of sparkles in a colour.
     *
     * @param x     x
     * @param y     y
     * @param color tint
     * @param count how many
     */
    public void sparkle(float x, float y, Color color, int count) {
        for (int i = 0; i < count; i++) {
            float a = MathUtils.random(MathUtils.PI2);
            float s = MathUtils.random(40, 150);
            add(x, y, MathUtils.cos(a) * s, MathUtils.sin(a) * s, MathUtils.random(0.35f, 0.7f), MathUtils.random(8, 16), 10,
                    "spark", color, false);
        }
    }

    /**
     * Red sparks when the fish is hurt.
     *
     * @param x x
     * @param y y
     */
    public void hurt(float x, float y) {
        sparkle(x, y, new Color(1f, 0.25f, 0.2f, 1f), 14);
        bubbles(x, y, 6);
    }

    /**
     * Falling chunks when coral breaks.
     *
     * @param x x
     * @param y y
     */
    public void debris(float x, float y) {
        for (int i = 0; i < 12; i++) {
            add(x + MathUtils.random(-14, 14), y + MathUtils.random(-14, 14), MathUtils.random(-90, 90), MathUtils.random(20, 140),
                    MathUtils.random(0.6f, 1.1f), MathUtils.random(5, 10), -260, "white", new Color(0.9f, 0.45f, 0.62f, 1f), false);
        }
    }

    /**
     * A soft puff behind a dashing fish.
     *
     * @param x x
     * @param y y
     */
    public void puff(float x, float y) {
        add(x, y, MathUtils.random(-10, 10), MathUtils.random(-10, 10), 0.35f, MathUtils.random(18, 30), 0, "glow",
                new Color(0.8f, 0.95f, 1f, 0.7f), false);
    }

    /**
     * Moves and ages every particle.
     *
     * @param dt seconds
     */
    public void update(float dt) {
        for (int i = list.size() - 1; i >= 0; i--) {
            P p = list.get(i);
            p.life -= dt;
            if (p.life <= 0) {
                list.remove(i);
                continue;
            }
            p.vy += p.lift * dt;
            p.vx *= 1f - 1.5f * dt;
            p.x += (p.vx + (p.wobble ? MathUtils.sin(p.life * 9f + p.y * 0.05f) * 14f : 0)) * dt;
            p.y += p.vy * dt;
        }
    }

    /**
     * Draws all particles.
     *
     * @param batch batch that is already begun
     * @param art   textures
     */
    public void render(SpriteBatch batch, Art art) {
        for (P p : list) {
            float t = p.life / p.maxLife;
            float size = p.size * (p.image.equals("glow") ? 2f - t : 0.4f + 0.6f * t);
            batch.setColor(p.color.r, p.color.g, p.color.b, p.color.a * Math.min(1f, t * 2f));
            batch.draw(art.region(p.image), p.x - size / 2f, p.y - size / 2f, size, size);
        }
        batch.setColor(1, 1, 1, 1);
    }
}
