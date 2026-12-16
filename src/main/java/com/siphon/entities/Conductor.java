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
 * Final boss: the Conductor, Helix's director. Born without a spark like Wren, he wears a harness of four stolen ones and
 * fights with one element at a time. Each phase is broken with the matching power (fireballs, a flung crate, an ice shot,
 * a decoy); then he staggers and Wren holds the drain key next to him to siphon that spark off the harness.
 */
public class Conductor extends Boss {
    /** Pattern states. */
    private enum State {
        /** Fights with the current element. */
        ATTACK,
        /** Telegraphs a Static blink. */
        BLINK,
        /** Broken: Wren can drain the spark. */
        STAGGER,
        /** Swaps to the next spark. */
        SHIFT
    }

    /** Seconds the drain window lasts. */
    private static final float STAGGER_TIME = 5f;
    /** Seconds of holding the drain key to take one spark. */
    private static final float DRAIN_TIME = 1.4f;
    /** Fireballs needed to break the Ember phase. */
    private static final int EMBER_HITS = 3;
    /** Current state. */
    private State state = State.SHIFT;
    /** Element of the current phase. */
    private Power phase = Power.EMBER;
    /** Fireballs landed in the Ember phase. */
    private int cracks;
    /** Seconds until the next attack. */
    private float attackTimer = 1.5f;
    /** Alternates between the two attacks of a phase. */
    private boolean altAttack;
    /** Seconds of Magnet pull left. */
    private float pullTime;
    /** Drain progress from 0 to 1. */
    private float drained;
    /** Where a Static blink lands. */
    private float blinkX;

    /**
     * Creates the Conductor.
     *
     * @param tx    column
     * @param ty    row
     * @param theme theme
     */
    public Conductor(int tx, int ty, Theme theme) {
        super(tx, ty, 44, 90, theme, "THE CONDUCTOR", "Director of Helix Power", 4);
        updateHint();
    }

    @Override
    protected String intro() {
        return "\"I was born empty too. The difference is, I took what I needed.\"";
    }

    @Override
    protected void resetPattern(Level level) {
        phase = Power.EMBER;
        cracks = 0;
        drained = 0;
        pullTime = 0;
        enter(State.SHIFT);
        updateHint();
    }

    @Override
    public Color auraColor() {
        return phase.color;
    }

    /** Sets the hint for the current phase. */
    private void updateHint() {
        switch (phase) {
            case EMBER:
                hint = "Ember: " + EMBER_HITS + " fireballs, then hold E on him.";
                break;
            case MAGNET:
                hint = "Magnet: fling the crate, then hold E on him.";
                break;
            case FROST:
                hint = "Frost: ice shot, then hold E on him.";
                break;
            default:
                hint = "Static: drop a decoy, then hold E on him.";
                break;
        }
    }

    @Override
    protected void behave(float dt, Level level) {
        Wren wren = level.getPlayer();
        applyGravity(dt, level);
        if (pullTime > 0) {
            pullTime -= dt;
            wren.pull(level, (centerX() > wren.centerX() ? 1 : -1) * 170f * dt);
        }
        switch (state) {
            case SHIFT:
                if (stateTime > 1.2f) {
                    enter(State.ATTACK);
                    attackTimer = 1.2f;
                }
                break;
            case ATTACK:
                dir = wren.centerX() > centerX() ? 1 : -1;
                float gap = Math.abs(wren.centerX() - centerX());
                if (gap > 5 * Tuning.TILE) {
                    slide(dir * 90f * dt);
                } else if (gap < 3 * Tuning.TILE) {
                    slide(-dir * 70f * dt);
                }
                if (phase == Power.MAGNET) {
                    crateHits(level);
                }
                if (phase == Power.STATIC && level.decoy != null && level.decoy.isAlive()) {
                    strikeDecoy(level, level.decoy);
                    break;
                }
                attackTimer -= dt;
                if (attackTimer <= 0) {
                    attack(level, wren);
                    altAttack = !altAttack;
                    attackTimer = getHealth() <= 2 ? 1.7f : 2.1f;
                }
                break;
            case BLINK:
                if (stateTime > 0.6f) {
                    x = MathUtils.clamp(blinkX - width / 2f, arenaLeft + 4, arenaRight - width - 4);
                    level.particles.sparkle(centerX(), centerY(), Power.STATIC.color, 14);
                    Audio.sfx("dash");
                    enter(State.ATTACK);
                }
                break;
            case STAGGER:
                if (MathUtils.random() < dt * 18) {
                    level.particles.sparkle(centerX() + MathUtils.random(-20, 20), y + MathUtils.random(20, height), phase.color, 1);
                }
                if (stateTime > STAGGER_TIME) {
                    cracks = 0;
                    level.announce("He shakes it off. Break the " + phase.label + " spark again.");
                    enter(State.ATTACK);
                }
                break;
            default:
                break;
        }
    }

    /**
     * Uses one of the two attacks of the current element.
     *
     * @param level the level
     * @param wren  the player
     */
    private void attack(Level level, Wren wren) {
        float cy = centerY() + 14;
        Color c = phase.color;
        Audio.sfx("burst");
        switch (phase) {
            case EMBER:
                if (altAttack) {
                    shoot(level, new BossShot(centerX(), floorY + 17, 40, 34, dir * 320f, 0f, 0f, 3.5f, c, "shot_flame").ghost());
                } else {
                    for (int i = -1; i <= 1; i++) {
                        float flight = 0.9f + i * 0.15f;
                        float vx = (wren.centerX() + i * 50f - centerX()) / flight;
                        float vy = (wren.centerY() - cy) / flight + 450f * flight;
                        shoot(level, new BossShot(centerX(), cy, 22, vx, vy, 900f, 2.5f, c, "shot_fire"));
                    }
                }
                break;
            case MAGNET:
                if (altAttack) {
                    pullTime = 1.5f;
                    level.announce("He drags you in with Magnet! Run against it.");
                } else {
                    for (int i = 0; i < 2; i++) {
                        shoot(level, new BossShot(centerX(), cy + i * 26 - 13, 22, dir * (380f + i * 60f), 0f, 0f, 3f, c, "shot_steel"));
                    }
                }
                break;
            case FROST:
                if (altAttack) {
                    shoot(level, new BossShot(centerX(), floorY + 17, 40, 34, dir * 300f, 0f, 0f, 3.5f, c, "shot_ice_wave").ghost());
                } else {
                    float top = floorY + 7.5f * Tuning.TILE;
                    for (int i = 0; i < 4; i++) {
                        float sx = MathUtils.clamp(wren.centerX() + (i - 1.5f) * 70f, arenaLeft + 20, arenaRight - 20);
                        shoot(level, new BossShot(sx, top + i * 40, 20, 0f, 0f, 1100f, 3f, c, "shot_ice").ghost());
                    }
                }
                break;
            default:
                if (altAttack) {
                    blinkX = wren.centerX() - wren.getFacing() * 70f;
                    enter(State.BLINK);
                } else {
                    for (int i = -1; i <= 1; i++) {
                        shoot(level, new BossShot(centerX(), cy, 18, dir * 360f, i * 120f, 0f, 2.5f, c, "shot_static"));
                    }
                }
                break;
        }
    }

    /**
     * Static phase: he blinks onto the decoy and strikes it, and the decoy's spark shorts his harness.
     *
     * @param level the level
     * @param decoy the decoy
     */
    private void strikeDecoy(Level level, Decoy decoy) {
        x = MathUtils.clamp(decoy.centerX() - width / 2f, arenaLeft + 4, arenaRight - width - 4);
        decoy.kill();
        level.particles.sparkle(centerX(), centerY(), Power.STATIC.color, 20);
        stagger(level, "He blinks onto the decoy and it shorts out his harness!");
    }

    /**
     * Magnet phase: a crate flung into him breaks the spark.
     *
     * @param level the level
     */
    private void crateHits(Level level) {
        for (Crate c : level.crates) {
            if (!c.isLocked() && overlaps(c) && Math.abs(c.getVx()) > 70f) {
                c.sendHome(level);
                stagger(level, "Steel to the harness! The Magnet spark flickers.");
            }
        }
    }

    /**
     * Breaks the current spark: he staggers and can be drained.
     *
     * @param level the level
     * @param text  announcement
     */
    private void stagger(Level level, String text) {
        enter(State.STAGGER);
        pullTime = 0;
        level.announce(text + " Hold E next to him to drain it!");
        level.shake(0.3f);
        Audio.sfx("key");
    }

    /**
     * Switches state.
     *
     * @param next new state
     */
    private void enter(State next) {
        state = next;
        stateTime = 0;
    }

    @Override
    public void hitByFire(Level level, float seconds) {
        if (state == State.ATTACK && phase == Power.EMBER) {
            cracks++;
            flash = 0.15f;
            level.particles.sparkle(centerX(), centerY(), Power.EMBER.color, 8);
            if (cracks >= EMBER_HITS) {
                stagger(level, "The Ember spark overheats!");
            }
        } else if (state != State.STAGGER) {
            tell(level, "Wrong element. " + hint);
        }
    }

    @Override
    public void freeze(Level level, float seconds) {
        if (state == State.ATTACK && phase == Power.FROST) {
            stagger(level, "Frozen into his own harness!");
        } else if (state != State.STAGGER) {
            tell(level, "Wrong element. " + hint);
        }
    }

    @Override
    public void stomp(Level level, Wren wren) {
        tell(level, "Stomps don't break a spark. " + hint);
    }

    @Override
    public boolean isHarmful() {
        return super.isHarmful() && state != State.STAGGER && state != State.SHIFT;
    }

    @Override
    public boolean drainable() {
        return state == State.STAGGER && !isDefeated();
    }

    @Override
    public void drainBy(float dt, Level level, Wren wren) {
        drained += dt / DRAIN_TIME;
        level.particles.drain(centerX(), centerY() + 20, wren.centerX(), wren.centerY());
        if (drained >= 1f && damage(level, 1)) {
            drained = 0;
            Power taken = phase;
            wren.recharge(50f);
            if (!isDefeated()) {
                phase = Power.values()[Math.min(3, taken.ordinal() + 1)];
                cracks = 0;
                updateHint();
                enter(State.SHIFT);
                int left = getHealth();
                level.announce(taken.label + " spark drained! " + left + (left == 1 ? " spark" : " sparks") + " left on the harness.");
            }
        }
    }

    /** @return drain progress from 0 to 1 for the HUD */
    public float getDrainProgress() {
        return drained;
    }

    /** @return the element of the current phase */
    public Power getPhase() {
        return phase;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        if (state == State.BLINK) {
            float a = ((int) (stateTime * 16)) % 2 == 0 ? 0.6f : 0.2f;
            batch.setColor(1f, 0.24f, 0.78f, a);
            batch.draw(art.region("glow"), blinkX - 40, floorY, 80, 100);
            batch.setColor(1, 1, 1, 1);
        }
        String key = state == State.STAGGER ? "boss_conductor_hurt" : "boss_conductor";
        drawBody(batch, art, key, time, 72, 104, Color.WHITE);
        if (isDefeated()) {
            return;
        }
        for (int i = 0; i < 4; i++) {
            Power p = Power.values()[i];
            boolean still = i >= Power.values().length - getHealth();
            float px = centerX() - 18 + i * 12;
            float py = y + 54;
            batch.setColor(p.color.r, p.color.g, p.color.b, still ? (p == phase ? 0.8f + 0.2f * MathUtils.sin(time * 10f) : 0.55f) : 0.12f);
            batch.draw(art.region("spark"), px - 6, py - 6, 12, 12);
        }
        if (state == State.STAGGER && phase == Power.FROST) {
            batch.setColor(0.75f, 0.95f, 1f, 0.55f);
            batch.draw(art.region("ice_top"), x - 8, y, width + 16, height + 8);
        }
        if (pullTime > 0) {
            batch.setColor(Power.MAGNET.color.r, Power.MAGNET.color.g, Power.MAGNET.color.b, 0.5f);
            batch.draw(art.region("glow"), centerX() - 120, centerY() - 60, 240, 120);
        }
        batch.setColor(1, 1, 1, 1);
    }
}
