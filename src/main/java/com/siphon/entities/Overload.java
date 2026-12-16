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
 * Boss of the Power Yards. Overload is an insulated walker: fire and stomps do nothing to him. He slams the floor and
 * electrifies it in waves, so Wren has to get off the floor (cling to the steel columns or the steel ceiling). Later he
 * also charges across the arena. A steel crate flung into him with Magnet shorts him out: he staggers, and a stomp
 * while he staggers hurts him too.
 */
public class Overload extends Boss {
    /** Pattern states. */
    private enum State {
        /** Walks towards Wren. */
        WALK,
        /** Raises his fists: the floor crackles. */
        WINDUP,
        /** The floor is live. */
        SURGE,
        /** Lowers his head before a charge. */
        AIM,
        /** Charges across the arena. */
        CHARGE,
        /** Shorted out by a crate: harmless and open to a stomp. */
        STAGGER
    }

    /** Colour of his electricity. */
    private static final Color ARC = new Color(1f, 0.9f, 0.3f, 1f);
    /** Seconds the floor stays live. */
    private static final float SURGE_TIME = 2.2f;
    /** Current state. */
    private State state = State.WALK;
    /** Number of surges since the last charge. */
    private int surges;

    /**
     * Creates Overload.
     *
     * @param tx    column
     * @param ty    row
     * @param theme theme
     */
    public Overload(int tx, int ty, Theme theme) {
        super(tx, ty, 60, 84, theme, "OVERLOAD", "Lineman of the Power Yards", 4);
        String push = com.siphon.save.Settings.get().keyName(com.siphon.save.Settings.Action.DASH).toUpperCase();
        hint = "Push a crate into him: Magnet + " + push + ", then stomp.";
    }

    @Override
    public Power grants() {
        return Power.FROST;
    }

    @Override
    protected String intro() {
        return "\"Feel that hum? That is the whole grid, kid.\"";
    }

    @Override
    protected String howTo() {
        String swap = com.siphon.save.Settings.get().keyName(com.siphon.save.Settings.Action.POWER).toUpperCase();
        String push = com.siphon.save.Settings.get().keyName(com.siphon.save.Settings.Action.DASH).toUpperCase();
        return "Switch to Magnet (" + swap + "). Stand so a crate is between you and him, face it and press " + push
                + " to push it into him. Then jump on his head while he staggers. Jump when the floor sparks.";
    }

    @Override
    protected void resetPattern(Level level) {
        state = State.WALK;
        surges = 0;
    }

    @Override
    public Color auraColor() {
        return ARC;
    }

    @Override
    protected void behave(float dt, Level level) {
        Wren wren = level.getPlayer();
        applyGravity(dt, level);
        int toWren = wren.centerX() > centerX() ? 1 : -1;
        hitByCrates(level);
        switch (state) {
            case WALK:
                dir = toWren;
                if (Math.abs(wren.centerX() - centerX()) > Tuning.TILE) {
                    slide(dir * 80f * dt);
                }
                if (stateTime > 2.4f) {
                    boolean charge = getHealth() <= 2 && surges >= 1;
                    enter(charge ? State.AIM : State.WINDUP);
                }
                break;
            case WINDUP:
                if (MathUtils.random() < dt * 30) {
                    level.particles.sparkle(MathUtils.random(arenaLeft, arenaRight), floorY + 4, ARC, 1);
                }
                if (stateTime > 1.1f) {
                    enter(State.SURGE);
                    level.shake(0.3f);
                    Audio.sfx("hit");
                }
                break;
            case SURGE:
                if (floorIsLive() && wren.isOnGround() && wren.getY() <= floorY + 4 && inArena(wren.centerX())) {
                    wren.hurt();
                }
                if (MathUtils.random() < dt * 40) {
                    level.particles.sparkle(MathUtils.random(arenaLeft, arenaRight), floorY + MathUtils.random(2, 14), ARC, 1);
                }
                if (stateTime > SURGE_TIME) {
                    surges++;
                    enter(State.WALK);
                }
                break;
            case AIM:
                dir = toWren;
                if (stateTime > 0.6f) {
                    enter(State.CHARGE);
                    Audio.sfx("dash");
                }
                break;
            case CHARGE:
                if (slide(dir * 430f * dt)) {
                    level.shake(0.35f);
                    surges = 0;
                    enter(State.WALK);
                }
                break;
            case STAGGER:
                if (MathUtils.random() < dt * 20) {
                    level.particles.sparkle(centerX() + MathUtils.random(-26, 26), y + MathUtils.random(10, height), Color.WHITE, 1);
                }
                if (stateTime > 2.6f) {
                    enter(State.WALK);
                }
                break;
            default:
                break;
        }
    }

    /**
     * Checks for a crate flying into him.
     *
     * @param level the level
     */
    private void hitByCrates(Level level) {
        for (Crate c : level.crates) {
            if (!c.isLocked() && overlaps(c) && Math.abs(c.getVx()) > 70f) {
                c.sendHome(level);
                if (damage(level, 1)) {
                    enter(State.STAGGER);
                    level.announce("The crate shorts him out! Jump on his head while he staggers.");
                }
            }
        }
    }

    /** @return true while the floor is electrified */
    private boolean floorIsLive() {
        return state == State.SURGE;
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
    public void stomp(Level level, Wren wren) {
        if (state == State.STAGGER) {
            if (damage(level, 1)) {
                enter(State.WALK);
            }
        } else {
            tell(level, "His armour is insulated. " + hint);
        }
    }

    @Override
    public void hitByFire(Level level, float seconds) {
        tell(level, "Fire splashes off his insulated armour. " + hint);
    }

    @Override
    public boolean isHarmful() {
        return super.isHarmful() && state != State.STAGGER;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        if (state == State.WINDUP || state == State.SURGE) {
            drawFloor(batch, art, time);
        }
        String key = state == State.STAGGER ? "boss_overload_hurt" : state == State.WINDUP || state == State.AIM ? "boss_overload_slam" : "boss_overload";
        float bob = state == State.WALK ? Math.abs(MathUtils.sin(time * 6f)) * 3f : 0f;
        y += bob;
        drawBody(batch, art, key, time, 96, 100, Color.WHITE);
        y -= bob;
    }

    /**
     * Draws the crackling floor during a surge.
     *
     * @param batch sprite batch
     * @param art   textures
     * @param time  seconds
     */
    private void drawFloor(SpriteBatch batch, Art art, float time) {
        boolean live = state == State.SURGE;
        float a = live ? 0.85f : 0.25f + 0.25f * MathUtils.sin(time * 20f);
        batch.setColor(ARC.r, ARC.g, ARC.b, a * 0.35f);
        batch.draw(art.region("white"), arenaLeft, floorY, arenaRight - arenaLeft, live ? 10 : 4);
        batch.setColor(ARC.r, ARC.g, ARC.b, a);
        float px = arenaLeft;
        float py = floorY + 4;
        for (float sx = arenaLeft + 16; sx <= arenaRight; sx += 16) {
            float sy = floorY + 4 + (live ? MathUtils.random(0, 16) : MathUtils.random(0, 5));
            float len = (float) Math.sqrt((sx - px) * (sx - px) + (sy - py) * (sy - py));
            float ang = MathUtils.atan2(sy - py, sx - px) * MathUtils.radiansToDegrees;
            batch.draw(art.region("white"), px, py, 0, 1, len, 2, 1, 1, ang);
            px = sx;
            py = sy;
        }
        batch.setColor(1, 1, 1, 1);
    }
}
