package com.siphon.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.Tuning;
import com.siphon.audio.Audio;
import com.siphon.map.Level;
import com.siphon.map.Theme;
import com.siphon.ui.Art;

/**
 * Base class of the five bosses. A boss sleeps until Wren walks into its arena, then runs a small state machine of
 * attack patterns. Each boss is only hurt by one trick, which the HUD hint names. When its health runs out it drops its
 * bottled spark (free or drain) and the arena doors open.
 */
public abstract class Boss extends Enemy {
    /** Seconds of invulnerability after a hit, so one attack cannot land twice. */
    private static final float HIT_GRACE = 0.6f;
    /** Name shown on the health bar. */
    private final String name;
    /** Short title under the name. */
    private final String title;
    /** Hits it takes. */
    private final int maxHealth;
    /** Hits left. */
    private int health;
    /** Seconds of hit protection left. */
    private float grace;
    /** Seconds of the white hit flash left. */
    protected float flash;
    /** True once Wren walked into the arena. */
    private boolean awake;
    /** True once beaten. */
    private boolean defeated;
    /** Seconds since defeat, for the collapse effect. */
    protected float deathTime;
    /** Spawn position. */
    protected final float homeX;
    /** Spawn position. */
    protected final float homeY;
    /** Inner left edge of the arena in pixels. */
    protected float arenaLeft;
    /** Inner right edge of the arena in pixels. */
    protected float arenaRight;
    /** Height of the arena floor in pixels. */
    protected float floorY;
    /** Seconds spent in the current pattern state. */
    protected float stateTime;
    /** Seconds until the next "that did nothing" message may show. */
    private float hintCooldown;
    /** Hint shown under the health bar. */
    protected String hint = "";

    /**
     * Creates a boss.
     *
     * @param tx        spawn column
     * @param ty        spawn row
     * @param width     hitbox width
     * @param height    hitbox height
     * @param theme     district theme
     * @param name      name on the health bar
     * @param title     title under the name
     * @param maxHealth hits it takes
     */
    protected Boss(int tx, int ty, float width, float height, Theme theme, String name, String title, int maxHealth) {
        super(tx, ty, width, height, theme);
        this.name = name;
        this.title = title;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.homeX = x;
        this.homeY = y;
        this.floorY = y;
    }

    /**
     * Sets the arena the boss fights in.
     *
     * @param left  inner left edge in pixels
     * @param right inner right edge in pixels
     * @param floor floor height in pixels
     */
    public void setArena(float left, float right, float floor) {
        arenaLeft = left;
        arenaRight = right;
        floorY = floor;
    }

    /**
     * Tells whether a point lies inside the arena.
     *
     * @param px x in pixels
     * @return true if between the doors
     */
    public boolean inArena(float px) {
        return px > arenaLeft && px < arenaRight;
    }

    /** @return floor height of the arena in pixels */
    public float getFloorY() {
        return floorY;
    }

    /** @return inner left edge in pixels */
    public float getArenaLeft() {
        return arenaLeft;
    }

    /** @return inner right edge in pixels */
    public float getArenaRight() {
        return arenaRight;
    }

    /**
     * Starts the fight.
     *
     * @param level the level
     */
    public void wake(Level level) {
        awake = true;
        stateTime = 0;
        level.announce(name + ": " + intro() + "\nHOW TO WIN: " + howTo());
        Audio.sfx("locked");
    }

    /**
     * Puts the boss back to full health after Wren was knocked out in its arena.
     *
     * @param level the level
     */
    public void reset(Level level) {
        health = maxHealth;
        x = homeX;
        y = homeY;
        vx = 0;
        vy = 0;
        grace = 2f;
        stateTime = 0;
        resetPattern(level);
    }

    /**
     * Restores the pattern state machine and anything the boss changed in its arena.
     *
     * @param level the level
     */
    protected abstract void resetPattern(Level level);

    /** @return the line it says when the fight starts */
    protected abstract String intro();

    /**
     * The stolen spark this boss carries, which Wren absorbs after beating it.
     *
     * @return the power, or null if beating it gives none
     */
    public Power grants() {
        return null;
    }

    /**
     * Full instructions shown when the fight starts. Defaults to the short hint on the boss bar.
     *
     * @return how to beat this boss
     */
    protected String howTo() {
        return hint;
    }

    @Override
    public void update(float dt, Level level) {
        flash = Math.max(0, flash - dt);
        if (defeated) {
            deathTime += dt;
            if (deathTime < 1.6f && MathUtils.random() < dt * 20) {
                level.particles.sparkle(centerX() + MathUtils.random(-width / 2, width / 2), y + MathUtils.random(0, height), auraColor(), 2);
            }
            return;
        }
        if (!awake) {
            return;
        }
        grace = Math.max(0, grace - dt);
        hintCooldown = Math.max(0, hintCooldown - dt);
        stateTime += dt;
        super.update(dt, level);
    }

    /**
     * Deals damage if the boss can be hit right now.
     *
     * @param level  the level
     * @param amount hits
     * @return true if it landed
     */
    public boolean damage(Level level, int amount) {
        if (grace > 0 || defeated || !awake) {
            return false;
        }
        health = Math.max(0, health - amount);
        grace = HIT_GRACE;
        flash = 0.25f;
        level.shake(0.25f);
        level.particles.sparkle(centerX(), centerY(), Color.WHITE, 14);
        Audio.sfx("hit");
        if (health <= 0) {
            defeat(level);
        } else {
            onHurt(level);
        }
        return true;
    }

    /**
     * Called after a hit that did not finish the boss.
     *
     * @param level the level
     */
    protected void onHurt(Level level) {
    }

    /**
     * Ends the fight: drops the boss's spark and opens the arena.
     *
     * @param level the level
     */
    private void defeat(Level level) {
        defeated = true;
        deathTime = 0;
        level.shake(0.6f);
        level.particles.debris(centerX(), centerY());
        level.particles.sparkle(centerX(), centerY(), auraColor(), 30);
        int tx = MathUtils.clamp((int) (centerX() / Tuning.TILE), (int) (arenaLeft / Tuning.TILE) + 1, (int) (arenaRight / Tuning.TILE) - 2);
        level.pickups.add(new Canister(tx, Math.round(floorY / Tuning.TILE), false));
        level.bossDefeated(this);
        level.announce(name + " is down. Their spark is bottled in the canister.");
        Audio.sfx("complete");
    }

    /**
     * Shows a hint line, at most once every few seconds.
     *
     * @param level the level
     * @param text  the hint
     */
    protected void tell(Level level, String text) {
        if (hintCooldown <= 0) {
            level.announce(text);
            hintCooldown = 3.5f;
        }
    }

    /**
     * Moves the boss horizontally while keeping it inside the arena.
     *
     * @param amount pixels
     * @return true if it hit an arena edge
     */
    protected boolean slide(float amount) {
        float nx = x + amount;
        float min = arenaLeft + 4;
        float max = arenaRight - width - 4;
        x = MathUtils.clamp(nx, min, max);
        return nx < min || nx > max;
    }

    /**
     * Fires a projectile.
     *
     * @param level the level
     * @param shot  the projectile
     */
    protected void shoot(Level level, BossShot shot) {
        level.bossShots.add(shot);
    }

    @Override
    protected boolean ignoresCrates() {
        return true;
    }

    @Override
    public void knockOut(float seconds) {
        // Bosses shrug off a dash stun.
    }

    @Override
    public void hitByFire(Level level, float seconds) {
        tell(level, name + " shrugs the fire off. " + hint);
    }

    @Override
    public void stomp(Level level, Wren wren) {
        tell(level, "Stomping does not hurt " + name + " now. " + hint);
    }

    @Override
    public boolean isHarmful() {
        return awake && !defeated;
    }

    /**
     * Lets Wren hold the drain key on the boss. Only the Conductor allows it.
     *
     * @return true while it can be drained
     */
    public boolean drainable() {
        return false;
    }

    /**
     * Wren drains the boss for one frame.
     *
     * @param dt    seconds
     * @param level the level
     * @param wren  the player
     */
    public void drainBy(float dt, Level level, Wren wren) {
    }

    /** @return true if the arena should be dark (Blackout) */
    public boolean lightsOut() {
        return false;
    }

    /** @return colour of the boss's aura and particles */
    public abstract Color auraColor();

    /**
     * Draws what must stay visible above the darkness (glowing eyes and the like).
     *
     * @param batch sprite batch
     * @param art   textures
     * @param time  seconds
     */
    public void renderOverlay(SpriteBatch batch, Art art, float time) {
    }

    /**
     * Draws a glowing body texture with the hit flash and the defeat fade.
     *
     * @param batch sprite batch
     * @param art   textures
     * @param key   texture key
     * @param time  seconds
     * @param drawW width
     * @param drawH height
     * @param tint  colour multiplier
     */
    protected void drawBody(SpriteBatch batch, Art art, String key, float time, float drawW, float drawH, Color tint) {
        float fade = isDefeated() ? Math.max(0, 1f - deathTime / 1.6f) : 1f;
        if (fade <= 0) {
            return;
        }
        Color a = auraColor();
        batch.setColor(a.r, a.g, a.b, (0.3f + 0.1f * MathUtils.sin(time * 5f)) * fade);
        batch.draw(art.region("glow"), centerX() - drawW, centerY() - drawH * 0.8f, drawW * 2, drawH * 1.6f);
        if (flash > 0) {
            batch.setColor(1f, 1f, 1f, fade);
        } else {
            batch.setColor(tint.r, tint.g, tint.b, tint.a * fade);
        }
        float sink = isDefeated() ? deathTime * 18f : 0f;
        float left = centerX() - drawW / 2f;
        batch.draw(art.region(key), dir > 0 ? left + drawW : left, y - sink, dir > 0 ? -drawW : drawW, drawH);
        if (flash > 0) {
            batch.setColor(1f, 1f, 1f, flash * 3f);
            batch.draw(art.region("glow"), centerX() - drawW * 0.7f, centerY() - drawH * 0.5f, drawW * 1.4f, drawH);
        }
        batch.setColor(1, 1, 1, 1);
    }

    /** @return name on the health bar */
    public String getName() {
        return name;
    }

    /** @return title under the name */
    public String getTitle() {
        return title;
    }

    /** @return hint under the health bar */
    public String getHint() {
        return hint;
    }

    /** @return hits left */
    public int getHealth() {
        return health;
    }

    /** @return hits it takes in total */
    public int getMaxHealth() {
        return maxHealth;
    }

    /** @return true once the fight has started */
    public boolean isAwake() {
        return awake;
    }

    /** @return true once beaten */
    public boolean isDefeated() {
        return defeated;
    }

    /** @return true while hits are blocked for a moment */
    protected boolean inGrace() {
        return grace > 0;
    }

    @Override
    protected String spriteKind() {
        return "boss";
    }
}
