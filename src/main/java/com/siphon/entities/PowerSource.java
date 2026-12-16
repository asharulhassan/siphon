package com.siphon.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.ui.Art;

/**
 * Something that holds power: Wren drains it to recharge the matching meter, and draining it changes the level
 * (a chimney stops blocking its alley, a pylon switches off the live fences around it).
 */
public class PowerSource extends GameObject {
    /** The kinds of source, with how much they hold, which power they feed and their size. */
    public enum Kind {
        /** Burning chimney: big Ember source that blocks its alley while it burns. */
        CHIMNEY(100f, "chimney", 48, 96, Power.EMBER),
        /** Fire barrel: medium Ember source. */
        BARREL(60f, "barrel", 40, 44, Power.EMBER),
        /** Gas lamp: small Ember source. */
        LAMP(40f, "lamp", 28, 96, Power.EMBER),
        /** Power pylon: big Magnet source; draining it kills the live fences nearby. */
        PYLON(100f, "pylon", 44, 144, Power.MAGNET),
        /** Transformer box: medium Magnet source. */
        TRANSFORMER(60f, "transformer", 44, 48, Power.MAGNET),
        /** Water tank: big Frost source; draining it lowers the water nearby. */
        TANK(100f, "tank", 72, 120, Power.FROST),
        /** Burst pipe: medium Frost source. */
        PIPE(60f, "pipe", 40, 56, Power.FROST),
        /** Helix screen: medium Static source; draining it shuts down the lasers nearby. */
        SCREEN(60f, "screen", 64, 56, Power.STATIC),
        /** Satellite dish: big Static source; draining it blinds the drones nearby. */
        DISH(100f, "dish", 64, 88, Power.STATIC),
        /** Server rack: medium Static source. */
        RACK(60f, "rack", 40, 80, Power.STATIC);

        /** Charge it holds. */
        final float capacity;
        /** Art key suffix. */
        final String art;
        /** Width in pixels. */
        final float w;
        /** Height in pixels. */
        final float h;
        /** Power it feeds. */
        final Power power;

        /**
         * Creates a kind.
         *
         * @param capacity charge held
         * @param art      art key suffix
         * @param w        width
         * @param h        height
         * @param power    power it feeds
         */
        Kind(float capacity, String art, float w, float h, Power power) {
            this.capacity = capacity;
            this.art = art;
            this.w = w;
            this.h = h;
            this.power = power;
        }
    }

    /** How far away Wren may stand and still drain it. */
    private static final float REACH = 96f;
    /** Tiles around a drained pylon in which live fences die. */
    private static final float PYLON_RANGE = 14 * Tuning.TILE;
    /** Kind of source. */
    private final Kind kind;
    /** Charge left. */
    private float remaining;
    /** True for sources in a boss arena: they fill up again after a while. */
    private boolean renewable;
    /** Seconds a renewable source has been empty. */
    private float empty;

    /**
     * Creates a source standing on the cell above tile (tx, ty - 1).
     *
     * @param tx   tile column
     * @param ty   tile row
     * @param kind kind of source
     */
    public PowerSource(int tx, int ty, Kind kind) {
        super(tx * Tuning.TILE + (Tuning.TILE - kind.w) / 2f, ty * Tuning.TILE, kind.w, kind.h);
        this.kind = kind;
        this.remaining = kind.capacity;
    }

    /**
     * Takes charge out of the source.
     *
     * @param amount charge wanted
     * @param level  the level, changed when the source runs dry
     * @return charge actually taken
     */
    public float drain(float amount, Level level) {
        boolean was = isActive();
        float given = Math.min(amount, remaining);
        remaining -= given;
        if (was && !isActive() && kind == Kind.PYLON) {
            int cut = 0;
            for (Trap t : level.traps) {
                if (t instanceof LiveFence && Math.abs(t.centerX() - centerX()) < PYLON_RANGE) {
                    ((LiveFence) t).cut(level);
                    cut++;
                }
            }
            if (cut > 0) {
                level.announce("Pylon drained. The live fences around it are dead.");
            }
        }
        if (was && !isActive() && kind == Kind.SCREEN) {
            int off = 0;
            for (Trap t : level.traps) {
                if (t instanceof LaserGrid && Math.abs(t.centerX() - centerX()) < PYLON_RANGE) {
                    ((LaserGrid) t).shutDown(level);
                    off++;
                }
            }
            if (off > 0) {
                level.announce("Screen drained. The lasers it ran are dead.");
            }
        }
        if (was && !isActive() && kind == Kind.DISH) {
            for (Enemy e : level.enemies) {
                if (e instanceof SiphonDrone && Math.abs(e.centerX() - centerX()) < 18 * Tuning.TILE) {
                    ((SiphonDrone) e).blind();
                }
            }
            level.announce("Dish drained. The drones it guided have lost you.");
        }
        if (was && !isActive() && kind == Kind.TANK) {
            level.lowerWater(centerX(), 20 * Tuning.TILE, 3);
            level.announce("Tank drained. The water level drops.");
        }
        return given;
    }

    /** @return true while it still holds charge */
    public boolean isActive() {
        return remaining > 0.01f;
    }

    /** @return its kind */
    public Kind getKind() {
        return kind;
    }

    /** @return the power it feeds */
    public Power getPower() {
        return kind.power;
    }

    /**
     * Tells whether Wren is close enough to drain it.
     *
     * @param wren the player
     * @return true when in reach
     */
    public boolean inReach(Wren wren) {
        return Math.abs(wren.centerX() - centerX()) < REACH && wren.getY() < y + height && wren.getY() + wren.getHeight() > y - 24;
    }

    /**
     * Tells whether a burning chimney's fire touches something: the whole column above it burns.
     *
     * @param o the object
     * @return true if it is burnt
     */
    public boolean burns(GameObject o) {
        if (kind != Kind.CHIMNEY || !isActive()) {
            return false;
        }
        float fx = centerX() - 14;
        return o.getX() < fx + 28 && o.getX() + o.getWidth() > fx && o.getY() < y + height + 92 && o.getY() + o.getHeight() > y;
    }

    /** Makes the source fill up again some seconds after it was drained (boss arenas). */
    public void setRenewable() {
        renewable = true;
    }

    @Override
    public void update(float dt, Level level) {
        if (!isActive()) {
            if (renewable) {
                empty += dt;
                if (empty > 8f) {
                    empty = 0;
                    remaining = kind.capacity;
                    level.particles.sparkle(centerX(), centerY(), kind.power.color, 12);
                }
            }
            return;
        }
        if (kind.power == Power.EMBER && MathUtils.random() < dt * (kind == Kind.LAMP ? 2f : 7f)) {
            level.particles.embers(centerX() + MathUtils.random(-8, 8), y + height - 6, 1);
        } else if (kind.power == Power.FROST && MathUtils.random() < dt * 4f) {
            level.particles.sparkle(centerX() + MathUtils.random(-16, 16), y + height - MathUtils.random(4, 20), Power.FROST.color, 1);
        } else if (kind.power == Power.STATIC && MathUtils.random() < dt * 4f) {
            level.particles.sparkle(centerX() + MathUtils.random(-20, 20), y + height - MathUtils.random(4, 30), Power.STATIC.color, 1);
        } else if (kind.power == Power.MAGNET && MathUtils.random() < dt * 5f) {
            level.particles.sparkle(centerX() + MathUtils.random(-14, 14), y + height - MathUtils.random(4, 30), Power.MAGNET.color, 1);
        }
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        String suffix = isActive() ? "" : "_out";
        float flicker = isActive() && kind.power == Power.EMBER ? 1f + 0.04f * MathUtils.sin(time * 14f + x) : 1f;
        if (isActive()) {
            Color c = kind.power.color;
            float gy = kind == Kind.PYLON ? y + height - 40 : y + height - 70 * (kind.h / 96f);
            batch.setColor(c.r, c.g, c.b, 0.3f + 0.1f * MathUtils.sin(time * 9f + x));
            batch.draw(art.region("glow"), centerX() - 70, gy - 70 + 40, 140, 140);
            batch.setColor(1, 1, 1, 1);
        }
        batch.draw(art.region("source_" + kind.art + suffix), x, y, width * flicker, height);
        if (kind == Kind.CHIMNEY && isActive()) {
            TextureRegionHolder.flame(batch, art, centerX(), y + height - 8, time);
        }
        if (kind == Kind.PYLON && isActive() && ((int) (time * 7 + x)) % 5 == 0) {
            batch.setColor(Power.MAGNET.color);
            batch.draw(art.region("spark"), centerX() - 20 + MathUtils.random(-6, 6), y + height - 30, 40, 40);
            batch.setColor(1, 1, 1, 1);
        }
    }
}
