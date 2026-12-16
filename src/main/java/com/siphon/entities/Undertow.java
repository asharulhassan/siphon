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
 * Boss of the Waterworks. Undertow stands on the pump pillars and lobs water at Wren, then dives and rolls across the
 * floor as a wave. Solid, nothing hurts him; as a wave, an ice shot freezes him into a block (a step Wren can stand on)
 * and a fireball shatters the block.
 */
public class Undertow extends Boss {
    /** Pattern states. */
    private enum State {
        /** On a pillar, throwing water. */
        PERCH,
        /** Dropping into the floor. */
        DIVE,
        /** Rolling across the floor as a wave. */
        WAVE,
        /** Frozen solid: a fireball shatters him. */
        FROZEN,
        /** Rising onto the other pillar. */
        RISE
    }

    /** Colour of his water. */
    private static final Color WATER = new Color(0.4f, 0.85f, 1f, 1f);
    /** Solid size. */
    private static final float SOLID_W = 40f;
    /** Solid size. */
    private static final float SOLID_H = 80f;
    /** Wave size. */
    private static final float WAVE_W = 76f;
    /** Wave size. */
    private static final float WAVE_H = 54f;
    /** Current state. */
    private State state = State.PERCH;
    /** Globs thrown from this perch. */
    private int thrown;
    /** Side he is perched on: -1 left, 1 right. */
    private int side = 1;

    /**
     * Creates Undertow.
     *
     * @param tx    column
     * @param ty    row
     * @param theme theme
     */
    public Undertow(int tx, int ty, Theme theme) {
        super(tx, ty, SOLID_W, SOLID_H, theme, "UNDERTOW", "The flood that walks", 4);
        hint = "Freeze the wave (Frost), shatter it (Ember).";
    }

    @Override
    public Power grants() {
        return Power.STATIC;
    }

    @Override
    protected String intro() {
        return "\"The river always wins.\" He sinks into the pillar.";
    }

    @Override
    protected void resetPattern(Level level) {
        side = 1;
        becomeSolid();
        perchAt(side);
        enter(State.PERCH);
    }

    @Override
    public void setArena(float left, float right, float floor) {
        super.setArena(left, right, floor);
        perchAt(1);
    }

    @Override
    public Color auraColor() {
        return WATER;
    }

    /**
     * Puts him on top of a pillar.
     *
     * @param s -1 for the left pillar, 1 for the right one
     */
    private void perchAt(int s) {
        side = s;
        float cx = s < 0 ? arenaLeft + Tuning.TILE : arenaRight - Tuning.TILE;
        x = cx - width / 2f;
        y = floorY + 3 * Tuning.TILE;
        dir = -s;
    }

    /** Takes the tall solid shape. */
    private void becomeSolid() {
        float cx = centerX();
        width = SOLID_W;
        height = SOLID_H;
        x = cx - width / 2f;
    }

    /** Takes the low wave shape. */
    private void becomeWave() {
        float cx = centerX();
        width = WAVE_W;
        height = WAVE_H;
        x = cx - width / 2f;
        y = floorY;
    }

    @Override
    protected void behave(float dt, Level level) {
        Wren wren = level.getPlayer();
        boolean angry = getHealth() <= 2;
        switch (state) {
            case PERCH:
                dir = wren.centerX() > centerX() ? 1 : -1;
                float every = angry ? 0.6f : 0.8f;
                if (stateTime > 0.6f + thrown * every && thrown < (angry ? 4 : 3)) {
                    throwGlob(level, wren);
                    thrown++;
                }
                if (stateTime > 0.9f + 4 * every) {
                    enter(State.DIVE);
                }
                break;
            case DIVE:
                if (stateTime > 0.45f) {
                    float cx = side < 0 ? arenaLeft + 3 * Tuning.TILE : arenaRight - 3 * Tuning.TILE;
                    x = cx - width / 2f;
                    becomeWave();
                    dir = -side;
                    enter(State.WAVE);
                    Audio.sfx("burst");
                    level.particles.sparkle(centerX(), y + height, WATER, 12);
                }
                break;
            case WAVE:
                if (isFrozen()) {
                    enter(State.FROZEN);
                    level.announce("Frozen solid! Shatter him with a fireball (switch to Ember).");
                    break;
                }
                x += dir * (angry ? 300f : 240f) * dt;
                if (MathUtils.random() < dt * 30) {
                    level.particles.sparkle(centerX() + MathUtils.random(-30, 30), y + height, WATER, 1);
                }
                float stop = dir > 0 ? arenaRight - 2 * Tuning.TILE - width : arenaLeft + 2 * Tuning.TILE;
                if ((dir > 0 && x >= stop) || (dir < 0 && x <= stop)) {
                    enter(State.RISE);
                }
                break;
            case FROZEN:
                if (!isFrozen()) {
                    enter(State.WAVE);
                }
                break;
            case RISE:
                if (stateTime > 0.5f) {
                    becomeSolid();
                    perchAt(dir > 0 ? 1 : -1);
                    enter(State.PERCH);
                }
                break;
            default:
                break;
        }
    }

    /**
     * Lobs a water glob that lands near Wren.
     *
     * @param level the level
     * @param wren  the player
     */
    private void throwGlob(Level level, Wren wren) {
        float flight = 1.0f;
        float gravity = 900f;
        float spread = MathUtils.random(-40f, 40f);
        float vx = (wren.centerX() + spread - centerX()) / flight;
        float vy = (wren.centerY() - (y + height)) / flight + 0.5f * gravity * flight;
        shoot(level, new BossShot(centerX(), y + height, 24, vx, vy, gravity, 2.2f, WATER, "shot_water"));
        Audio.sfx("dash");
    }

    /**
     * Switches state.
     *
     * @param next new state
     */
    private void enter(State next) {
        state = next;
        stateTime = 0;
        if (next == State.PERCH) {
            thrown = 0;
        }
    }

    @Override
    public void freeze(Level level, float seconds) {
        if (state == State.WAVE) {
            super.freeze(level, 4.5f);
        } else {
            tell(level, "The ice shot splashes through him. Freeze him while he rolls as a wave.");
        }
    }

    @Override
    public void hitByFire(Level level, float seconds) {
        if (state == State.FROZEN) {
            if (damage(level, 1)) {
                level.particles.debris(centerX(), centerY());
                unfreeze();
                becomeSolid();
                perchAt(level.getPlayer().centerX() < (arenaLeft + arenaRight) / 2f ? 1 : -1);
                enter(State.PERCH);
                stateTime = -0.8f;
            }
        } else if (state == State.WAVE) {
            tell(level, "The fire just steams off the wave. Freeze it first (Frost: F).");
        } else {
            tell(level, "The fire fizzles in his water. Wait for him to roll as a wave.");
        }
    }

    @Override
    public void stomp(Level level, Wren wren) {
        tell(level, "Your feet splash straight through him. " + hint);
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        if (state == State.WAVE || state == State.FROZEN) {
            drawBody(batch, art, "boss_undertow_wave", time, 96, 64, Color.WHITE);
            drawIce(batch, art, time);
            return;
        }
        float squash = state == State.DIVE ? 1f - stateTime * 1.6f : state == State.RISE ? stateTime * 2f : 1f;
        float h = 96 * MathUtils.clamp(squash, 0.15f, 1f);
        drawBody(batch, art, "boss_undertow", time, 64, h, Color.WHITE);
    }
}
