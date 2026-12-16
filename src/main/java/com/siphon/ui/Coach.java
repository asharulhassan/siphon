package com.siphon.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.Tuning;
import com.siphon.entities.BarricadeTile;
import com.siphon.entities.Canister;
import com.siphon.entities.PowerSource;
import com.siphon.entities.Enemy;
import com.siphon.entities.GameObject;
import com.siphon.entities.GrateTile;
import com.siphon.entities.LiveFence;
import com.siphon.entities.Pickup;
import com.siphon.entities.Power;
import com.siphon.entities.SiphonDrone;
import com.siphon.entities.SteamVent;
import com.siphon.entities.Tile;
import com.siphon.entities.Trap;
import com.siphon.entities.Wren;
import com.siphon.map.Level;
import com.siphon.save.Settings;
import com.siphon.save.Settings.Action;

/**
 * Teaches the game where it happens: when Wren comes near something that needs a power, a small card floats above it
 * with the key to press and why ("F · FIREBALL – burns the barricade"). Only the most relevant card is shown.
 */
public class Coach {
    /** How far ahead (in pixels) Wren looks for things to explain. */
    private static final float RANGE = 5.5f * Tuning.TILE;
    /** Accent colours. */
    private static final Color CYAN = new Color(0.24f, 0.95f, 1f, 1f);
    /** Ember colour. */
    private static final Color EMBER = new Color(1f, 0.55f, 0.2f, 1f);
    /** Pale blue for Frost. */
    private static final Color FROST = new Color(0.6f, 0.91f, 1f, 1f);
    /** Pink for Static. */
    private static final Color STATIC = new Color(1f, 0.4f, 0.85f, 1f);
    /** Colour for danger cards. */
    private static final Color DANGER = new Color(1f, 0.3f, 0.4f, 1f);

    /** Textures. */
    private final Art art;
    /** Text measuring. */
    private final GlyphLayout layout = new GlyphLayout();
    /** Card currently shown. */
    private String key;
    /** Card title. */
    private String title;
    /** Card explanation. */
    private String line;
    /** Card colour. */
    private Color color;
    /** World point the card hangs above. */
    private float ax;
    /** World point the card hangs above. */
    private float ay;
    /** Fade in and out, 0..1. */
    private float alpha;
    /** Identity of the card, so it fades in again when it changes. */
    private String shownId = "";

    /**
     * Creates the coach.
     *
     * @param art textures
     */
    public Coach(Art art) {
        this.art = art;
    }

    /**
     * Picks the card for this frame.
     *
     * @param wren  the player
     * @param level the level
     * @param dt    seconds since last frame
     */
    public void update(Wren wren, Level level, float dt) {
        String id = choose(wren, level);
        if (id == null) {
            alpha = Math.max(0, alpha - dt * 4f);
            return;
        }
        if (!id.equals(shownId)) {
            shownId = id;
            alpha = 0;
        }
        alpha = Math.min(1, alpha + dt * 5f);
    }

    /**
     * Finds the most relevant thing to explain.
     *
     * @param wren  the player
     * @param level the level
     * @return an id for the chosen card, or null for none
     */
    private String choose(Wren wren, Level level) {
        float best = RANGE;
        String id = null;
        boolean hasMagnet = (wren.getOwned() & Power.MAGNET.bit()) != 0;
        boolean magnetOn = wren.getActive() == Power.MAGNET;
        for (PowerSource s : level.sources) {
            float d = distance(wren, s);
            boolean big = s.getKind() == PowerSource.Kind.CHIMNEY || s.getKind() == PowerSource.Kind.PYLON;
            boolean wanted = big || wren.getCharge(s.getPower()) < 70;
            if (s.isActive() && wanted && d < best && (wren.getOwned() & s.getPower().bit()) != 0) {
                best = d;
                id = "src" + s.hashCode();
                Color c = s.getPower() == Power.EMBER ? EMBER : CYAN;
                String drain = "HOLD " + name(Action.DRAIN) + " · DRAIN";
                if (s.getKind() == PowerSource.Kind.CHIMNEY) {
                    set(Action.DRAIN, drain + " IT", "The fire blocks the alley. Draining it opens the way and refills Ember.", c, s);
                } else if (s.getKind() == PowerSource.Kind.SCREEN) {
                    set(Action.DRAIN, drain + " THE SCREEN", "Fills Static and shuts down the lasers it runs.", c, s);
                } else if (s.getKind() == PowerSource.Kind.DISH) {
                    set(Action.DRAIN, drain + " THE DISH", "Fills Static. The drones it guides lose track of you.", c, s);
                } else if (s.getKind() == PowerSource.Kind.TANK) {
                    set(Action.DRAIN, drain + " THE TANK", "Fills Frost and drops the water level around it.", c, s);
                } else if (s.getKind() == PowerSource.Kind.PYLON) {
                    set(Action.DRAIN, drain + " THE PYLON", "Kills every live fence around it and fills Magnet.", c, s);
                } else {
                    set(Action.DRAIN, drain, "Refills your " + s.getPower().label.charAt(0) + s.getPower().label.substring(1).toLowerCase() + " meter.", c, s);
                }
            }
        }
        if ((wren.getOwned() & Power.FROST.bit()) != 0) {
            boolean frostOn = wren.getActive() == Power.FROST;
            int fx0 = (int) (wren.centerX() / Tuning.TILE);
            int feet = (int) ((wren.getY() + 4) / Tuning.TILE);
            for (int tx = fx0; tx <= fx0 + 4; tx++) {
                int sy = level.waterSurface(tx, feet);
                float d = Math.abs(tx * Tuning.TILE + 24 - wren.centerX());
                if (sy >= 0 && sy >= feet - 3 && sy < feet && !level.tile(tx, sy).isSolid() && d < best) {
                    best = d;
                    id = "water" + tx;
                    float cx = tx * Tuning.TILE + 24f;
                    float cy = wren.getY() + 150f;
                    if (!frostOn) {
                        set(Action.POWER, name(Action.POWER) + " · SWITCH TO FROST", "Deep water. Frost freezes it so you can walk on it.", FROST, cx, cy);
                    } else {
                        set(Action.DASH, name(Action.DASH) + " · ICE BRIDGE", "Freezes the water ahead for a few seconds. Cross before it melts.", FROST, cx, cy);
                    }
                }
            }
        }
        if ((wren.getOwned() & Power.STATIC.bit()) != 0) {
            boolean staticOn = wren.getActive() == Power.STATIC;
            for (com.siphon.entities.Plate p : level.plates) {
                float d = distance(wren, p);
                if (!p.hasCrate() && level.crates.isEmpty() && !p.isPressed() && d < best) {
                    best = d;
                    id = "plate" + p.hashCode();
                    set(staticOn ? Action.FIRE : Action.POWER, staticOn ? "STAND ON IT · " + name(Action.FIRE) + " DECOY" : name(Action.POWER) + " · SWITCH TO STATIC",
                            "The plate senses sparks, not you. A decoy holds it while you run.", STATIC, p);
                }
            }
            int bx0 = (int) (wren.centerX() / Tuning.TILE);
            int by0 = (int) ((wren.getY() + 4) / Tuning.TILE);
            for (int tx = bx0 + 1; tx <= bx0 + 2; tx++) {
                Tile a = level.tile(tx, by0);
                Tile b = level.tile(tx, by0 + 3);
                float d = Math.abs(tx * Tuning.TILE - wren.centerX());
                boolean wall = a != null && a.isSolid() && b != null && b.isSolid() && !(a instanceof GrateTile)
                        && !(a instanceof BarricadeTile) && !(a instanceof com.siphon.entities.SteelTile);
                boolean room = false;
                for (int k = tx + 1; k <= bx0 + 4; k++) {
                    Tile f0 = level.tile(k, by0);
                    Tile f1 = level.tile(k, by0 + 1);
                    room |= (f0 == null || !f0.isSolid()) && (f1 == null || !f1.isSolid());
                }
                if (wall && room && d < best && level.tile(tx, by0 - 1) != null) {
                    best = d;
                    id = "blink" + tx;
                    set(staticOn ? Action.DASH : Action.POWER, staticOn ? name(Action.DASH) + " · BLINK THROUGH" : name(Action.POWER) + " · SWITCH TO STATIC",
                            "Blink jumps up to 4 tiles ahead, even through a wall.", STATIC, tx * Tuning.TILE + 24f, wren.getY() + 150f);
                }
            }
        }
        if (hasMagnet && wren.getCling() == 0) {
            int sx0 = (int) (wren.centerX() / Tuning.TILE);
            int sy0 = (int) (wren.getY() / Tuning.TILE);
            for (int tx = sx0 - 1; tx <= sx0 + 4; tx++) {
                for (int ty = sy0; ty <= sy0 + 4; ty++) {
                    float d = Math.abs(tx * Tuning.TILE + 24 - wren.centerX());
                    boolean ceiling = ty > sy0 + 1 && level.tile(tx, ty - 1) == null;
                    boolean face = level.tile(tx - 1, ty) == null || level.tile(tx + 1, ty) == null;
                    if (level.tile(tx, ty) instanceof com.siphon.entities.SteelTile && d < best && (ceiling || face)) {
                        best = d;
                        id = "steel" + tx;
                        float cx = tx * Tuning.TILE + 24f;
                        float cy = wren.getY() + 150f;
                        if (!magnetOn) {
                            set(Action.POWER, name(Action.POWER) + " · SWITCH TO MAGNET", "Steel ahead. Magnet lets you cling to it.", CYAN, cx, cy);
                        } else if (ceiling) {
                            set(Action.JUMP, "JUMP UP · HANG ON", "Jump into the steel ceiling, then move along it. " + name(Action.DOWN) + " lets go.", CYAN, cx, cy);
                        } else {
                            set(Action.JUMP, "JUMP AT IT · CLIMB", "Hold towards the steel to climb. Jump to kick off the wall.", CYAN, cx, cy);
                        }
                    }
                }
            }
            for (com.siphon.entities.Crate c : level.crates) {
                float d = distance(wren, c);
                if (!c.isLocked() && d < best) {
                    best = d;
                    id = "crate" + c.hashCode();
                    if (!magnetOn) {
                        set(Action.POWER, name(Action.POWER) + " · SWITCH TO MAGNET", "Steel crate. Magnet can pull and push it.", CYAN, c);
                    } else {
                        set(Action.FIRE, name(Action.FIRE) + " PULL · " + name(Action.DASH) + " PUSH", "Slide the crate onto the plate to open the gate.", CYAN, c);
                    }
                }
            }
        }
        int tx0 = (int) (wren.centerX() / Tuning.TILE);
        int ty0 = (int) (wren.getY() / Tuning.TILE);
        for (int tx = tx0; tx <= tx0 + 5; tx++) {
            for (int ty = ty0; ty <= ty0 + 2; ty++) {
                Tile t = level.tile(tx, ty);
                float d = Math.abs(tx * Tuning.TILE - wren.centerX());
                if (t instanceof GrateTile && d < best) {
                    best = d;
                    id = "grate" + tx;
                    set(Action.DASH, name(Action.DASH) + " · SMOKE DASH", "Turn to smoke and pass through the grate. Costs 25 Ember.", CYAN,
                            tx * Tuning.TILE + 24f, ty0 * Tuning.TILE + 150f);
                } else if (t instanceof BarricadeTile && d < best) {
                    best = d;
                    id = "bar" + tx;
                    set(Action.FIRE, name(Action.FIRE) + " · FIREBALL", "Fire burns the wooden barricade. Costs 15 Ember.", EMBER,
                            tx * Tuning.TILE + 24f, ty0 * Tuning.TILE + 150f);
                }
            }
        }
        for (Enemy e : level.enemies) {
            float d = distance(wren, e);
            if (!e.isRemoved() && d < best) {
                best = d;
                id = "enemy" + e.hashCode();
                if (e.isFrozen()) {
                    set(Action.JUMP, "FROZEN · STAND ON IT", "A frozen robot is a block of ice. Use it as a step.", FROST, e);
                } else if (e instanceof SiphonDrone && hasMagnet) {
                    set(magnetOn ? Action.DASH : Action.POWER, magnetOn ? name(Action.DASH) + " · SLAM IT" : "STOMP IT  or  MAGNET",
                            "Magnet push throws it into a wall. Its beam drains your power.", DANGER, e);
                } else if (e instanceof SiphonDrone) {
                    set(Action.FIRE, "STOMP IT  or  " + name(Action.FIRE) + " x2", "Its red beam drains your Ember. Wreck it to get the charge back.", DANGER, e);
                } else {
                    set(Action.JUMP, "JUMP ON IT", "Land on top to wreck it, or " + name(Action.FIRE) + " to stun it.", DANGER, e);
                }
            }
        }
        for (Trap t : level.traps) {
            float d = distance(wren, t);
            boolean dead = t instanceof LiveFence && ((LiveFence) t).isCut();
            boolean laser = t instanceof com.siphon.entities.LaserGrid && !((com.siphon.entities.LaserGrid) t).isDead();
            if (laser && d < best) {
                best = d;
                id = "laser" + t.hashCode();
                if (wren.getActive() == Power.STATIC) {
                    set(Action.DOWN, "HOLD " + name(Action.DOWN) + " · CLOAK", "Cloaked, the laser cannot see you. Or blink past it.", STATIC, t);
                } else if ((wren.getOwned() & Power.STATIC.bit()) != 0) {
                    set(Action.POWER, name(Action.POWER) + " · SWITCH TO STATIC", "Lasers ignore you while you are cloaked.", STATIC, t);
                } else {
                    set(null, "WAIT · TIME IT", "Walk through while the beam is off.", DANGER, t);
                }
                continue;
            }
            if (d < best && !dead && (t instanceof LiveFence || t instanceof SteamVent)) {
                best = d;
                id = "trap" + t.hashCode();
                boolean pylon = false;
                for (PowerSource s : level.sources) {
                    pylon |= s.getKind() == PowerSource.Kind.PYLON && s.isActive() && Math.abs(s.centerX() - t.centerX()) < 14 * Tuning.TILE;
                }
                if (t instanceof LiveFence && pylon && hasMagnet) {
                    set(Action.DRAIN, "DRAIN THE PYLON", "A pylon powers this fence. Drain it and the fence dies.", CYAN, t);
                } else if (t instanceof LiveFence) {
                    set(Action.DASH, name(Action.DASH) + " \u00b7 SMOKE THROUGH", "Too tall to jump. Turn to smoke and pass through the mesh (25 Ember).", CYAN, t);
                } else {
                    set(null, "WAIT \u00b7 TIME IT", "Pass between bursts of steam, or smoke-dash through.", DANGER, t);
                }
            }
        }
        for (Pickup p : level.pickups) {
            if (p instanceof Canister && !p.isCollected() && distance(wren, p) < best) {
                best = distance(wren, p);
                id = "can" + p.hashCode();
                if (((Canister) p).isKey()) {
                    set(null, "KEY CANISTER", "Grab it to unlock the exit door.", CYAN, p);
                } else {
                    set(null, "A BOTTLED SPARK", "Touch it: free the person, or drain their spark.", EMBER, p);
                }
            }
        }
        return id;
    }

    /**
     * Returns a key's display name.
     *
     * @param a the action
     * @return the name in capitals
     */
    private static String name(Action a) {
        return Settings.get().keyName(a).toUpperCase();
    }

    /**
     * Horizontal-first distance from Wren to an object.
     *
     * @param wren the player
     * @param o    the object
     * @return distance in pixels, or a large number when it is behind her
     */
    private static float distance(Wren wren, GameObject o) {
        float dx = o.centerX() - wren.centerX();
        if (dx < -Tuning.TILE * 1.5f || Math.abs(o.centerY() - wren.centerY()) > Tuning.TILE * 4) {
            return Float.MAX_VALUE;
        }
        return Math.abs(dx);
    }

    /**
     * Fills the card, anchored above an object.
     *
     * @param a      key action or null
     * @param t      title
     * @param l      explanation
     * @param c      colour
     * @param anchor object to hang above
     */
    private void set(Action a, String t, String l, Color c, GameObject anchor) {
        set(a, t, l, c, anchor.centerX(), anchor.getY() + anchor.getHeight() + 46);
    }

    /**
     * Fills the card.
     *
     * @param a  key action or null
     * @param t  title
     * @param l  explanation
     * @param c  colour
     * @param x  anchor x
     * @param y  anchor y
     */
    private void set(Action a, String t, String l, Color c, float x, float y) {
        key = a == null ? null : name(a);
        title = t;
        line = l;
        color = c;
        ax = x;
        ay = y;
    }

    /**
     * Draws the card in world space (the batch uses the world camera).
     *
     * @param batch batch, begun
     * @param time  seconds, for the bob
     */
    public void render(SpriteBatch batch, float time) {
        if (alpha <= 0.01f || title == null) {
            return;
        }
        float bob = MathUtils.sin(time * 3f) * 3f;
        layout.setText(Fonts.small, line, Color.WHITE, 230, 1, true);
        float lineH = layout.height;
        layout.setText(Fonts.hud, title);
        float w = Math.max(layout.width + 28, 250);
        float h = lineH + 46;
        float x = ax - w / 2f;
        float y = ay + bob;
        TextureRegion white = art.region("white");
        batch.setColor(0.03f, 0.04f, 0.14f, 0.88f * alpha);
        batch.draw(white, x, y, w, h);
        batch.setColor(color.r, color.g, color.b, alpha);
        batch.draw(white, x, y + h - 3, w, 3);
        batch.draw(white, ax - 6, y - 6, 12, 6);
        batch.setColor(1, 1, 1, 1);
        Fonts.hud.setColor(color.r, color.g, color.b, alpha);
        Fonts.hud.draw(batch, title, x, y + h - 10, w, 1, false);
        Fonts.small.setColor(0.93f, 0.95f, 1f, alpha);
        Fonts.small.draw(batch, line, x + (w - 230) / 2f, y + h - 34, 230, 1, true);
        Fonts.hud.setColor(Color.WHITE);
        Fonts.small.setColor(Color.WHITE);
    }
}
