package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.Tuning;
import com.siphon.audio.Audio;
import com.siphon.map.Level;
import com.siphon.map.Theme;
import com.siphon.ui.Art;

/**
 * Helix's siphon drone, the third creative obstacle: a flying drone whose beam drains Wren's active power while she
 * stays in it. Destroying it with fireballs returns everything it stole.
 */
public class SiphonDrone extends Enemy {
    /** Distance at which it notices Wren, in pixels. */
    private static final float SIGHT = 7 * Tuning.TILE;
    /** Beam length in pixels. */
    private static final float BEAM = 4 * Tuning.TILE;
    /** Charge drained per second. */
    private static final float DRAIN = 20f;
    /** Hits left. */
    private int hp = 2;
    /** Height it hovers around. */
    private final float homeY;
    /** Time offset so drones do not bob in step. */
    private final float phase;
    /** True while its beam is on Wren. */
    private boolean beaming;
    /** True once its dish was drained: it no longer sees Wren. */
    private boolean blind;
    /** Speed it is being flung at by Magnet, or 0. */
    private float flungX;
    /** Seconds the fling lasts. */
    private float flungTime;

    /**
     * Creates a drone.
     *
     * @param tx    column
     * @param ty    row
     * @param theme district
     */
    public SiphonDrone(int tx, int ty, Theme theme) {
        super(tx, ty, 34, 24, theme);
        this.homeY = ty * Tuning.TILE + 12;
        this.phase = tx * 0.7f;
    }

    @Override
    protected String spriteKind() {
        return "drone";
    }

    @Override
    protected void behave(float dt, Level level) {
        if (flungTime > 0) {
            flungTime -= dt;
            x += flungX * dt;
            beaming = false;
            int tx = (int) Math.floor((flungX > 0 ? x + width : x) / Tuning.TILE);
            int ty = (int) Math.floor(centerY() / Tuning.TILE);
            com.siphon.entities.Tile t = level.tile(tx, ty);
            if (t != null && t.isSolid()) {
                wreck(level, "Slammed into the wall. Charge returned.");
            }
            return;
        }
        Wren w = level.getPlayer();
        GameObject target = w;
        if (level.decoy != null && Math.abs(level.decoy.centerX() - centerX()) < SIGHT) {
            target = level.decoy;
        }
        float dx = target.centerX() - centerX();
        float dy = target.centerY() - centerY();
        boolean sees = !blind && (target != w || !w.isCloaked());
        boolean near = sees && Math.abs(dx) < SIGHT && Math.abs(dy) < SIGHT;
        float targetX = near ? target.centerX() : centerX();
        float targetY = near ? target.centerY() + 70 : homeY + MathUtils.sin(phase + level.getClock() * 1.6f) * 14;
        dir = dx >= 0 ? 1 : -1;
        vx = MathUtils.clamp((targetX - centerX()) * 1.4f, -90, 90);
        vy = MathUtils.clamp((targetY - centerY()) * 2f, -90, 90);
        x += vx * dt;
        y += vy * dt;
        beaming = near && target == w && Math.hypot(dx, dy) < BEAM && !w.isDashing();
        if (beaming) {
            w.stealCharge(DRAIN * dt);
        }
    }

    @Override
    public boolean isHarmful() {
        return super.isHarmful();
    }

    @Override
    public void hitByFire(Level level, float seconds) {
        hp--;
        level.particles.sparkle(centerX(), centerY(), com.badlogic.gdx.graphics.Color.ORANGE, 8);
        if (hp <= 0) {
            wreck(level, "Drone destroyed. Charge returned.");
        } else {
            knockOut(0.6f);
        }
    }

    /**
     * Destroys the drone, returns the stolen charge and drops a part.
     *
     * @param level   the level
     * @param message what to announce
     */
    private void wreck(Level level, String message) {
        level.getPlayer().refund();
        level.getPlayer().addResidue();
        level.particles.debris(centerX(), centerY());
        level.announce(message);
        Audio.sfx("break");
        remove();
    }

    /** Its dish is gone: it drifts home and stops hunting. */
    public void blind() {
        blind = true;
    }

    /**
     * Magnet grabs the drone's steel shell and flings it; if it hits a wall it is wrecked.
     *
     * @param speed horizontal speed, negative to the left
     */
    public void fling(float speed) {
        flungX = speed;
        flungTime = 0.9f;
    }

    @Override
    public void stomp(Level level, Wren wren) {
        wren.refund();
        level.announce("Drone crushed. Charge returned.");
        super.stomp(level, wren);
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        if (beaming) {
            batch.setColor(1f, 0.25f, 0.35f, 0.45f);
            batch.draw(art.region("glow"), centerX() - 24, y - 40, 48, 60);
            batch.setColor(1, 1, 1, 1);
        }
        TextureRegion[] frames = art.frames("drone_" + theme.name());
        TextureRegion f = frames[beaming ? 1 : (int) (time * 3) % 2];
        batch.draw(f, centerX() - 20, y - 4, 40, 32);
        drawIce(batch, art, time);
    }
}
