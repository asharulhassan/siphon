package com.siphon.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.audio.Audio;
import com.siphon.map.Level;
import com.siphon.map.Theme;
import com.siphon.ui.Art;

/**
 * Mid-boss of Helix Tower. Anchor, the network's TV presenter, lives inside the giant screens of his studio and fires a
 * broadcast beam across the room from whichever screen he is on (cloak to slip through it). He only leaves the screens to
 * attack a spark, so a Static decoy pulls him out; while he is out, fire and stomps hurt him.
 */
public class Anchor extends Boss {
    /** Pattern states. */
    private enum State {
        /** On a screen: warning, then the beam. */
        ON_AIR,
        /** Switching to another screen. */
        HOP,
        /** Out of the screen, running at the decoy. */
        OUT,
        /** Hit the decoy and gloats. */
        STRIKE,
        /** Diving back into a screen. */
        RETURN
    }

    /** Colour of his broadcast. */
    private static final Color BROADCAST = new Color(1f, 0.24f, 0.78f, 1f);
    /** Seconds of warning before the beam. */
    private static final float WARN = 0.9f;
    /** Seconds the beam lasts. */
    private static final float BEAM = 1.1f;
    /** Current state. */
    private State state = State.HOP;
    /** Screen he is on, or null when out. */
    private BossScreen screen;

    /**
     * Creates Anchor.
     *
     * @param tx    column
     * @param ty    row
     * @param theme theme
     */
    public Anchor(int tx, int ty, Theme theme) {
        super(tx, ty, 34, 70, theme, "ANCHOR", "Helix's face on every screen", 5);
        hint = "Drop a decoy to bait him out, then hit him.";
    }

    @Override
    protected String intro() {
        return "\"Good evening, city. Tonight: a girl with no spark, live.\"";
    }

    @Override
    protected void resetPattern(Level level) {
        leaveScreen();
        enter(State.HOP);
    }

    @Override
    public Color auraColor() {
        return BROADCAST;
    }

    @Override
    protected void behave(float dt, Level level) {
        Decoy decoy = level.decoy != null && level.decoy.isAlive() ? level.decoy : null;
        if (decoy != null && (state == State.ON_AIR || state == State.HOP) && stateTime > 0.2f) {
            BossScreen from = nearest(level, decoy.centerX(), decoy.centerY());
            leaveScreen();
            if (from != null) {
                x = from.centerX() - width / 2f;
                y = from.getY() + 4;
            }
            vy = 380f;
            enter(State.OUT);
            level.announce("He leaps out of the screen for the decoy! Hit him now!");
            Audio.sfx("dash");
            return;
        }
        switch (state) {
            case HOP:
                if (stateTime > 0.45f) {
                    BossScreen next = pick(level);
                    if (next != null) {
                        enterScreen(next);
                        enter(State.ON_AIR);
                    }
                }
                break;
            case ON_AIR:
                float warn = getHealth() <= 2 ? WARN * 0.65f : WARN;
                if (stateTime > warn && stateTime - dt <= warn) {
                    Audio.sfx("burst");
                }
                if (stateTime > warn && stateTime < warn + BEAM) {
                    Wren wren = level.getPlayer();
                    if (!wren.isCloaked() && inBeam(wren)) {
                        wren.hurt();
                    }
                }
                if (stateTime > warn + BEAM + 0.3f) {
                    leaveScreen();
                    enter(State.HOP);
                }
                break;
            case OUT:
                applyGravity(dt, level);
                if (decoy == null) {
                    enter(State.STRIKE);
                    break;
                }
                dir = decoy.centerX() > centerX() ? 1 : -1;
                slide(dir * 300f * dt);
                if (Math.abs(decoy.centerX() - centerX()) < 22f && Math.abs(decoy.centerY() - centerY()) < 60f) {
                    decoy.kill();
                    level.particles.sparkle(decoy.centerX(), decoy.centerY(), BROADCAST, 16);
                    Audio.sfx("hit");
                    enter(State.STRIKE);
                }
                break;
            case STRIKE:
                applyGravity(dt, level);
                if (stateTime > 1.8f) {
                    enter(State.RETURN);
                }
                break;
            case RETURN:
                if (stateTime > 0.35f) {
                    BossScreen back = nearest(level, centerX(), centerY());
                    if (back != null) {
                        enterScreen(back);
                    }
                    enter(State.ON_AIR);
                    stateTime = -0.6f;
                }
                break;
            default:
                break;
        }
    }

    /**
     * Tells whether Wren is inside the beam.
     *
     * @param wren the player
     * @return true if hit
     */
    private boolean inBeam(Wren wren) {
        if (screen == null) {
            return false;
        }
        float by = screen.beamY();
        if (wren.getY() > by + 12 || wren.getY() + wren.getHeight() < by - 12) {
            return false;
        }
        int bd = beamDir();
        float wx = wren.centerX();
        boolean right = wx > screen.centerX();
        return bd == 0 || (bd > 0) == right;
    }

    /** @return beam direction: -1 left, 1 right, 0 both ways (second half of the fight) */
    private int beamDir() {
        if (getHealth() <= 2) {
            return 0;
        }
        return screen.centerX() < (arenaLeft + arenaRight) / 2f ? 1 : -1;
    }

    /**
     * Picks a different screen at random.
     *
     * @param level the level
     * @return the screen
     */
    private BossScreen pick(Level level) {
        if (level.bossScreens.isEmpty()) {
            return null;
        }
        BossScreen s;
        int tries = 0;
        do {
            s = level.bossScreens.get(MathUtils.random(level.bossScreens.size() - 1));
            tries++;
        } while (s == screen && tries < 8);
        return s;
    }

    /**
     * Finds the screen closest to a point.
     *
     * @param level the level
     * @param px    x
     * @param py    y
     * @return the screen, or null
     */
    private BossScreen nearest(Level level, float px, float py) {
        BossScreen best = null;
        float bd = Float.MAX_VALUE;
        for (BossScreen s : level.bossScreens) {
            float d = Math.abs(s.centerX() - px) + Math.abs(s.centerY() - py) * 0.5f;
            if (d < bd) {
                bd = d;
                best = s;
            }
        }
        return best;
    }

    /**
     * Moves him into a screen.
     *
     * @param s the screen
     */
    private void enterScreen(BossScreen s) {
        leaveScreen();
        screen = s;
        s.setOnAir(true);
        x = s.centerX() - width / 2f;
        y = s.getY() + 4;
        vy = 0;
    }

    /** Leaves the current screen. */
    private void leaveScreen() {
        if (screen != null) {
            screen.setOnAir(false);
        }
        screen = null;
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

    /** @return true while he is out of the screens and can be hurt */
    private boolean isOut() {
        return state == State.OUT || state == State.STRIKE;
    }

    @Override
    public void hitByFire(Level level, float seconds) {
        if (isOut()) {
            damage(level, 1);
        } else {
            tell(level, "He is safe inside the screen. Bait him out with a decoy (Static: F).");
        }
    }

    @Override
    public void stomp(Level level, Wren wren) {
        if (isOut()) {
            damage(level, 1);
        } else {
            super.stomp(level, wren);
        }
    }

    @Override
    public boolean isHarmful() {
        return super.isHarmful() && state == State.OUT;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        if (state == State.ON_AIR && screen != null) {
            drawBeam(batch, art, time);
        }
        if (isOut() || state == State.RETURN) {
            float a = state == State.RETURN ? Math.max(0f, 1f - stateTime * 3f) : 1f;
            String key = state == State.STRIKE ? "boss_anchor_hit" : "boss_anchor";
            drawBody(batch, art, key, time, 60, 84, new Color(1f, 1f, 1f, a));
        }
    }

    /**
     * Draws the warning line, then the beam.
     *
     * @param batch sprite batch
     * @param art   textures
     * @param time  seconds
     */
    private void drawBeam(SpriteBatch batch, Art art, float time) {
        float warn = getHealth() <= 2 ? WARN * 0.65f : WARN;
        if (stateTime < 0) {
            return;
        }
        boolean firing = stateTime > warn && stateTime < warn + BEAM;
        int bd = beamDir();
        float by = screen.beamY();
        float from = bd < 0 ? arenaLeft : screen.centerX();
        float to = bd > 0 ? arenaRight : screen.centerX();
        if (bd == 0) {
            from = arenaLeft;
            to = arenaRight;
        }
        if (firing) {
            batch.setColor(BROADCAST.r, BROADCAST.g, BROADCAST.b, 0.45f);
            batch.draw(art.region("white"), from, by - 14, to - from, 28);
            batch.setColor(1f, 0.85f, 0.97f, 0.9f + 0.1f * MathUtils.sin(time * 60f));
            batch.draw(art.region("white"), from, by - 5, to - from, 10);
        } else if (stateTime < warn && ((int) (stateTime * 14)) % 2 == 0) {
            batch.setColor(BROADCAST.r, BROADCAST.g, BROADCAST.b, 0.6f);
            batch.draw(art.region("white"), from, by - 1, to - from, 2);
        }
        batch.setColor(1, 1, 1, 1);
    }

    /** @return the screen he is on (null when out), for tests */
    public BossScreen getScreen() {
        return screen;
    }

    /** @return true while out of the screens */
    public boolean isExposed() {
        return isOut();
    }
}
