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
 * Boss of Old Town. Blackout swallows light: his arena is pitch dark and in the dark nothing hurts him.
 * He hunts Wren and lunges at her, but he will not walk into a burning lamp. Light a lamp (fireball) while he is next to it
 * and he is caught in the open: then fireballs and stomps hurt him. He swallows that lamp's light before he escapes.
 */
public class Blackout extends Boss {
    /** Pattern states. */
    private enum State {
        /** Drifts towards Wren. */
        STALK,
        /** Eyes flare before a lunge. */
        WINDUP,
        /** Fast lunge. */
        LUNGE,
        /** Catches his breath. */
        RECOVER,
        /** Caught in lamplight: can be hurt. */
        EXPOSED,
        /** Melts away and reappears elsewhere. */
        VANISH
    }

    /** Colour of his shadow bolts. */
    private static final Color SHADOW = new Color(0.55f, 0.3f, 1f, 1f);
    /** Current state. */
    private State state = State.STALK;
    /** Lamp that exposed him. */
    private ArenaLamp caughtBy;
    /** Seconds until the next shadow bolt (second half of the fight). */
    private float boltTimer = 3f;
    /** Hover height above the floor. */
    private float hover;

    /**
     * Creates Blackout.
     *
     * @param tx    column
     * @param ty    row
     * @param theme theme
     */
    public Blackout(int tx, int ty, Theme theme) {
        super(tx, ty, 40, 70, theme, "BLACKOUT", "He swallows the light", 6);
        hint = "Light a lamp beside him, then burn him.";
    }

    @Override
    public Power grants() {
        return Power.MAGNET;
    }

    @Override
    protected String intro() {
        return "\"No light, no sparks, no little heroes.\" The lights die.";
    }

    @Override
    protected void resetPattern(Level level) {
        state = State.STALK;
        caughtBy = null;
        boltTimer = 3f;
        for (ArenaLamp l : level.lamps) {
            l.snuff(level);
        }
    }

    @Override
    public boolean lightsOut() {
        return !isDefeated();
    }

    @Override
    public Color auraColor() {
        return SHADOW;
    }

    @Override
    protected void behave(float dt, Level level) {
        Wren wren = level.getPlayer();
        hover += dt;
        float targetY = floorY + 10 + MathUtils.sin(hover * 2.4f) * 8f;
        y += (targetY - y) * Math.min(1f, dt * 4f);
        int toWren = wren.centerX() > centerX() ? 1 : -1;
        if (state != State.EXPOSED && state != State.VANISH && !inGrace()) {
            for (ArenaLamp l : level.lamps) {
                if (l.lights(centerX(), centerY())) {
                    expose(level, l);
                    return;
                }
            }
        }
        switch (state) {
            case STALK:
                dir = toWren;
                float speed = getHealth() <= 3 ? 150f : 115f;
                float step = dir * speed * dt;
                if (!litAhead(level, centerX() + dir * (width / 2f + 30f))) {
                    slide(step);
                }
                if (getHealth() <= 3) {
                    boltTimer -= dt;
                    if (boltTimer <= 0) {
                        boltTimer = 2.8f;
                        float dx = wren.centerX() - centerX();
                        float dy = wren.centerY() - centerY();
                        float len = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
                        shoot(level, new BossShot(centerX(), centerY() + 10, 26, dx / len * 280f, dy / len * 280f, 0f, 3f, SHADOW, "shot_shadow"));
                        Audio.sfx("dash");
                    }
                }
                if (Math.abs(wren.centerX() - centerX()) < 4.5f * Tuning.TILE && stateTime > 1.2f) {
                    enter(State.WINDUP);
                }
                break;
            case WINDUP:
                if (stateTime > 0.55f) {
                    dir = toWren;
                    enter(State.LUNGE);
                    Audio.sfx("dash");
                }
                break;
            case LUNGE:
                if (slide(dir * 520f * dt) || stateTime > 0.5f || litAhead(level, centerX() + dir * (width / 2f + 10f))) {
                    enter(State.RECOVER);
                }
                break;
            case RECOVER:
                if (stateTime > 0.8f) {
                    enter(State.STALK);
                }
                break;
            case EXPOSED:
                if (MathUtils.random() < dt * 14) {
                    level.particles.sparkle(centerX() + MathUtils.random(-20, 20), y + MathUtils.random(0, height), SHADOW, 1);
                }
                if (stateTime > 2.6f) {
                    if (caughtBy != null) {
                        caughtBy.snuff(level);
                    }
                    level.announce("Blackout swallows the lamp's light and melts into the dark.");
                    enter(State.VANISH);
                }
                break;
            case VANISH:
                if (stateTime > 0.9f) {
                    float side = wren.centerX() < (arenaLeft + arenaRight) / 2f ? arenaRight - 3 * Tuning.TILE : arenaLeft + 2 * Tuning.TILE;
                    x = side;
                    enter(State.STALK);
                }
                break;
            default:
                break;
        }
    }

    /**
     * Tells whether a lamp's light covers a point at his height.
     *
     * @param level the level
     * @param px    x
     * @return true if lit
     */
    private boolean litAhead(Level level, float px) {
        for (ArenaLamp l : level.lamps) {
            if (l.lights(px, centerY())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Caught in the light.
     *
     * @param level the level
     * @param lamp  the lamp
     */
    private void expose(Level level, ArenaLamp lamp) {
        caughtBy = lamp;
        enter(State.EXPOSED);
        level.announce("Caught in the light! Burn him or stomp him, quick!");
        Audio.sfx("key");
    }

    /**
     * Switches state.
     *
     * @param next the new state
     */
    private void enter(State next) {
        state = next;
        stateTime = 0;
    }

    @Override
    public void hitByFire(Level level, float seconds) {
        if (state == State.EXPOSED) {
            damage(level, 1);
        } else {
            tell(level, "The fire sinks into his shadow. Catch him in lamplight first.");
        }
    }

    @Override
    public void stomp(Level level, Wren wren) {
        if (state == State.EXPOSED) {
            damage(level, 1);
        } else {
            super.stomp(level, wren);
        }
    }

    @Override
    public boolean isHarmful() {
        return super.isHarmful() && state != State.EXPOSED && state != State.VANISH;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        float a = state == State.VANISH ? Math.max(0f, 1f - stateTime * 1.4f) : 1f;
        if (state == State.EXPOSED) {
            float jitter = MathUtils.sin(time * 40f) * 2f;
            x += jitter;
            drawBody(batch, art, "boss_blackout_hurt", time, 72, 84, new Color(1f, 1f, 1f, 1f));
            x -= jitter;
        } else {
            drawBody(batch, art, "boss_blackout", time, 72, 84, new Color(1f, 1f, 1f, a * 0.9f));
        }
    }

    @Override
    public void renderOverlay(SpriteBatch batch, Art art, float time) {
        if (isDefeated() || state == State.VANISH) {
            return;
        }
        float glow = state == State.WINDUP ? 1f : 0.65f;
        float ex = centerX() + dir * 6f;
        float ey = y + height - 22;
        batch.setColor(0.75f, 0.55f, 1f, 0.5f * glow);
        batch.draw(art.region("glow"), ex - 30, ey - 20, 60, 40);
        batch.setColor(0.9f, 0.85f, 1f, glow);
        batch.draw(art.region("white"), ex - 9, ey, 6, 3);
        batch.draw(art.region("white"), ex + 3, ey, 6, 3);
        batch.setColor(1, 1, 1, 1);
    }
}
