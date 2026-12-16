package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.map.Theme;
import com.siphon.ui.Art;

/** Base class of every enemy. Subclasses supply the behaviour; the theme supplies the look. */
public abstract class Enemy extends MovingBody {
    /** Visual theme (crab, lobster or plastic bag, and so on). */
    protected final Theme theme;
    /** Facing and walking direction: 1 right, -1 left. */
    protected int dir = -1;
    /** Seconds the enemy is knocked out. */
    private float stun;
    /** True once destroyed. */
    private boolean removed;
    /** Seconds the enemy stays frozen in ice (a platform Wren can stand on). */
    private float frozen;

    /**
     * Creates an enemy in grid coordinates.
     *
     * @param tx     column
     * @param ty     row
     * @param width  hitbox width
     * @param height hitbox height
     * @param theme  visual theme
     */
    protected Enemy(int tx, int ty, float width, float height, Theme theme) {
        super(tx * Tuning.TILE + (Tuning.TILE - width) / 2f, ty * Tuning.TILE, width, height);
        this.theme = theme;
    }

    /**
     * Behaviour for one frame while the enemy is awake.
     *
     * @param dt    seconds
     * @param level the level
     */
    protected abstract void behave(float dt, Level level);

    /** @return the prefix of this enemy's sprite key */
    protected abstract String spriteKind();

    @Override
    public void update(float dt, Level level) {
        frozen = Math.max(0, frozen - dt);
        if (stun > 0) {
            stun -= dt;
            vx = 0;
            applyGravity(dt, level);
            return;
        }
        behave(dt, level);
    }

    /**
     * Lets the enemy fall.
     *
     * @param dt    seconds
     * @param level the level
     */
    protected void applyGravity(float dt, Level level) {
        vy = Math.max(vy - Tuning.GRAVITY * dt, -Tuning.MAX_FALL);
        moveY(level, vy * dt);
    }

    /**
     * Checks whether there is floor just ahead of the enemy's feet.
     *
     * @param level the level
     * @return true if it can keep walking without falling
     */
    protected boolean groundAhead(Level level) {
        float probeX = dir > 0 ? x + width + 4 : x - 4;
        return level.isStandable((int) Math.floor(probeX / Tuning.TILE), (int) Math.floor((y - 4) / Tuning.TILE));
    }

    /**
     * Reacts to a fireball: by default the enemy is stunned.
     *
     * @param level   the level
     * @param seconds stun duration
     */
    public void hitByFire(Level level, float seconds) {
        knockOut(seconds);
    }

    /**
     * Wren landed on top of this enemy: it is wrecked and leaves residue behind.
     *
     * @param level the level
     * @param wren  the player
     */
    public void stomp(Level level, Wren wren) {
        remove();
        wren.addResidue();
        level.particles.debris(centerX(), y + height);
        level.particles.sparkle(centerX(), y + height, com.badlogic.gdx.graphics.Color.CYAN, 10);
        com.siphon.audio.Audio.sfx("break");
    }

    /** Marks the enemy as destroyed so the level drops it. */
    public void remove() {
        removed = true;
    }

    /** @return true once destroyed */
    public boolean isRemoved() {
        return removed;
    }

    /**
     * Frost: freezes the enemy into a block of ice. It cannot move or hurt, and Wren can stand on it.
     *
     * @param level   the level, for the effect
     * @param seconds how long the ice lasts
     */
    public void freeze(Level level, float seconds) {
        knockOut(seconds);
        frozen = seconds;
        level.particles.sparkle(centerX(), centerY(), com.badlogic.gdx.graphics.Color.WHITE, 10);
    }

    /** @return the top of the ice block around a frozen enemy (at least one tile tall) */
    public float iceTop() {
        return y + Math.max(height + 12, Tuning.TILE);
    }

    /** Melts the ice at once. */
    protected void unfreeze() {
        frozen = 0;
    }

    /** @return true while frozen solid */
    public boolean isFrozen() {
        return frozen > 0;
    }

    /**
     * Draws the ice block around a frozen enemy.
     *
     * @param batch sprite batch
     * @param art   textures
     * @param time  seconds, for the cracking blink
     */
    protected void drawIce(SpriteBatch batch, Art art, float time) {
        if (frozen <= 0) {
            return;
        }
        float a = frozen < 1.5f && ((int) (time * 8)) % 2 == 0 ? 0.45f : 0.75f;
        batch.setColor(0.75f, 0.95f, 1f, a);
        batch.draw(art.region("ice_top"), x - 6, y, width + 12, iceTop() - y);
        batch.setColor(1, 1, 1, 1);
    }

    /**
     * Stuns the enemy: it stops moving and cannot hurt Wren for a while.
     *
     * @param seconds how long it stays stunned
     */
    public void knockOut(float seconds) {
        stun = seconds;
    }

    /** @return true if the enemy is awake and can hurt the player */
    public boolean isHarmful() {
        return stun <= 0;
    }

    /**
     * Called when an awake enemy touches the player.
     *
     * @param player the player
     */
    public void onPlayerContact(Wren player) {
        player.hurt();
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        TextureRegion[] frames = art.frames(spriteKind() + "_" + theme.name());
        TextureRegion frame = frames[(int) (time * 4f + x * 0.01f) % frames.length];
        float drawW = Math.max(width + 8, 40);
        float drawH = height + 6;
        if (frozen > 0) {
            batch.setColor(0.6f, 0.85f, 1f, 1f);
        } else if (stun > 0) {
            batch.setColor(0.6f, 0.6f, 0.9f, 0.6f + 0.4f * (float) Math.sin(time * 20));
        }
        batch.draw(frame, dir > 0 ? centerX() + drawW / 2f : centerX() - drawW / 2f, y, dir > 0 ? -drawW : drawW, drawH);
        batch.setColor(1, 1, 1, 1);
        drawIce(batch, art, time);
    }
}
