package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.ui.Art;

/** A fireball Wren throws: stuns enemies, wrecks siphon drones and burns barricades. */
public class Fireball extends GameObject {
    /** Seconds an enemy stays stunned. */
    private static final float STUN = 2.5f;
    /** Direction of travel. */
    private final int dir;
    /** Seconds before it fizzles out. */
    private float life = 1.4f;
    /** False once it has hit something. */
    private boolean alive = true;
    /** True for a Frost ice shot instead of fire. */
    private final boolean frost;
    /** Vertical speed: ice shots arc down towards water. */
    private float vy;

    /**
     * Creates a fireball.
     *
     * @param cx  centre x
     * @param cy  centre y
     * @param dir -1 or 1
     */
    public Fireball(float cx, float cy, int dir) {
        this(cx, cy, dir, false);
    }

    /**
     * Creates a fireball or a Frost ice shot.
     *
     * @param cx    start centre x
     * @param cy    start centre y
     * @param dir   -1 or 1
     * @param frost true for an ice shot
     */
    public Fireball(float cx, float cy, int dir, boolean frost) {
        super(cx - 8, cy - 8, 16, 16);
        this.dir = dir;
        this.frost = frost;
        this.vy = frost ? 160f : 0f;
    }

    /** @return true while flying */
    public boolean isAlive() {
        return alive;
    }

    @Override
    public void update(float dt, Level level) {
        x += dir * Tuning.FIREBALL_SPEED * (frost ? 0.85f : 1f) * dt;
        if (frost) {
            vy -= 900f * dt;
            y += vy * dt;
            level.particles.sparkle(centerX(), centerY(), Power.FROST.color, 1);
        } else {
            level.particles.embers(centerX(), centerY(), 1);
        }
        life -= dt;
        int tx = (int) Math.floor(centerX() / Tuning.TILE);
        int ty = (int) Math.floor(centerY() / Tuning.TILE);
        Tile t = level.tile(tx, ty);
        if (frost && t instanceof WaterTile && !t.isSolid()) {
            for (int i = -1; i <= 1; i++) {
                int sy = level.waterSurface(tx + i, ty + 1);
                if (sy >= 0) {
                    level.freezeAt(tx + i, sy, WaterTile.FREEZE_TIME);
                }
            }
            com.siphon.audio.Audio.sfx("break");
            alive = false;
        } else if (!frost && t instanceof BarricadeTile) {
            level.breakTile(tx, ty);
            alive = false;
        } else if (t != null && t.isSolid()) {
            alive = false;
        }
        for (ArenaLamp lamp : level.lamps) {
            if (alive && !frost && !lamp.isLit() && overlaps(lamp)) {
                lamp.ignite(level);
                alive = false;
            }
        }
        for (Enemy e : level.enemies) {
            if (alive && overlaps(e)) {
                if (frost) {
                    e.freeze(level, 5f);
                } else {
                    e.hitByFire(level, STUN);
                }
                alive = false;
            }
        }
        if (life <= 0) {
            alive = false;
        }
        if (!alive) {
            level.particles.sparkle(centerX(), centerY(), frost ? Power.FROST.color : new com.badlogic.gdx.graphics.Color(1f, 0.6f, 0.2f, 1f), 8);
        }
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        if (frost) {
            batch.setColor(0.6f, 0.9f, 1f, 0.6f);
            batch.draw(art.region("glow"), x - 20, y - 20, 56, 56);
            batch.setColor(1, 1, 1, 1);
            batch.draw(art.region("iceshot"), x, y, width, height);
            return;
        }
        batch.setColor(1f, 0.6f, 0.2f, 0.6f);
        batch.draw(art.region("glow"), x - 20, y - 20, 56, 56);
        batch.setColor(1, 1, 1, 1);
        batch.draw(art.region("fireball"), x, y, width, height);
    }
}
