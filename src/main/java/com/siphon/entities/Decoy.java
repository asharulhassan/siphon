package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.ui.Art;

/**
 * Static decoy: a flickering copy of Wren made of electricity. Drones and wardens chase it instead of her,
 * and spark sensor plates register it. It fades after a few seconds.
 */
public class Decoy extends MovingBody {
    /** Seconds a decoy lasts. */
    public static final float LIFE = 6f;
    /** Seconds left. */
    private float life = LIFE;
    /** Direction it faces. */
    private final int facing;

    /**
     * Creates a decoy where Wren stands.
     *
     * @param x      left edge
     * @param y      bottom edge
     * @param facing direction, -1 or 1
     */
    public Decoy(float x, float y, int facing) {
        super(x, y, 24, 40);
        this.facing = facing;
    }

    @Override
    public void update(float dt, Level level) {
        life -= dt;
        vy = Math.max(vy - Tuning.GRAVITY * dt, -Tuning.MAX_FALL);
        moveY(level, vy * dt);
        if (MathUtils.random() < dt * 8) {
            level.particles.sparkle(centerX() + MathUtils.random(-10, 10), y + MathUtils.random(0, 40), Power.STATIC.color, 1);
        }
        if (y + height < 0) {
            life = 0;
        }
    }

    /** Destroys the decoy at once (a boss struck it). */
    public void kill() {
        life = 0;
    }

    /** @return true until it fades */
    public boolean isAlive() {
        return life > 0;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        float a = Math.min(1f, life) * (0.55f + 0.25f * MathUtils.sin(time * 30f));
        TextureRegion f = art.frames("wren_idle")[0];
        float dx = MathUtils.random() < 0.08f ? MathUtils.random(-4, 4) : 0;
        batch.setColor(1f, 0.24f, 0.78f, a * 0.5f);
        batch.draw(art.region("glow"), centerX() - 34, centerY() - 34, 68, 68);
        batch.setColor(1f, 0.5f, 0.9f, a);
        float drawX = centerX() - 16 + dx;
        batch.draw(f, facing > 0 ? drawX : drawX + 32, y - 2, facing > 0 ? 32 : -32, 44);
        batch.setColor(1f, 1f, 1f, a * 0.4f);
        for (float sy = y; sy < y + 42; sy += 4) {
            batch.draw(art.region("white"), drawX + 4, sy, 24, 1);
        }
        batch.setColor(1, 1, 1, 1);
    }
}
