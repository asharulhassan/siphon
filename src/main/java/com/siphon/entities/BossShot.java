package com.siphon.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.map.Level;
import com.siphon.ui.Art;

/**
 * A projectile thrown by a boss: shadow bolts, water globs, floor waves, ice shards and the like.
 * It flies with constant speed (plus optional gravity) and hurts Wren on contact. Some shots can be frozen by an ice shot.
 */
public class BossShot extends GameObject {
    /** Horizontal speed. */
    private final float vx;
    /** Vertical speed. */
    private float vy;
    /** Gravity in pixels per second squared (0 = straight line). */
    private final float gravity;
    /** Seconds left. */
    private float life;
    /** Colour of the glow and the tint. */
    private final Color color;
    /** Texture key. */
    private final String art;
    /** True if walls stop it. */
    private boolean solidStops = true;
    /** False once it hit something. */
    private boolean alive = true;

    /**
     * Creates a shot.
     *
     * @param cx      centre x
     * @param cy      centre y
     * @param size    width and height
     * @param vx      horizontal speed
     * @param vy      vertical speed
     * @param gravity downward pull
     * @param life    seconds before it fades
     * @param color   glow colour
     * @param art     texture key
     */
    public BossShot(float cx, float cy, float size, float vx, float vy, float gravity, float life, Color color, String art) {
        this(cx, cy, size, size, vx, vy, gravity, life, color, art);
    }

    /**
     * Creates a shot with its own width and height (floor waves).
     *
     * @param cx      centre x
     * @param cy      bottom y + height / 2
     * @param w       width
     * @param h       height
     * @param vx      horizontal speed
     * @param vy      vertical speed
     * @param gravity downward pull
     * @param life    seconds before it fades
     * @param color   glow colour
     * @param art     texture key
     */
    public BossShot(float cx, float cy, float w, float h, float vx, float vy, float gravity, float life, Color color, String art) {
        super(cx - w / 2f, cy - h / 2f, w, h);
        this.vx = vx;
        this.vy = vy;
        this.gravity = gravity;
        this.life = life;
        this.color = new Color(color);
        this.art = art;
    }

    /**
     * Lets the shot pass through walls (floor waves that run along the ground).
     *
     * @return this shot
     */
    public BossShot ghost() {
        solidStops = false;
        return this;
    }

    @Override
    public void update(float dt, Level level) {
        vy -= gravity * dt;
        x += vx * dt;
        y += vy * dt;
        life -= dt;
        if (life <= 0) {
            alive = false;
        }
        if (solidStops) {
            Tile t = level.tile((int) Math.floor(centerX() / com.siphon.Tuning.TILE), (int) Math.floor(centerY() / com.siphon.Tuning.TILE));
            if (t != null && t.isSolid()) {
                alive = false;
                level.particles.sparkle(centerX(), centerY(), color, 6);
            }
        }
        if (MathUtils.random() < dt * 12) {
            level.particles.sparkle(centerX() + MathUtils.random(-width / 3, width / 3), centerY(), color, 1);
        }
    }

    /** Ends the shot (it hit Wren). */
    public void pop() {
        alive = false;
    }

    /** @return true while flying */
    public boolean isAlive() {
        return alive;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        float a = Math.min(1f, life * 3f);
        batch.setColor(color.r, color.g, color.b, 0.45f * a);
        batch.draw(art.region("glow"), centerX() - width, centerY() - height, width * 2, height * 2);
        batch.setColor(1, 1, 1, a);
        float wobble = 1f + 0.08f * MathUtils.sin(time * 18f + x);
        batch.draw(art.region(this.art), vx < 0 ? x + width : x, y, vx < 0 ? -width : width, height * wobble);
        batch.setColor(1, 1, 1, 1);
    }
}
