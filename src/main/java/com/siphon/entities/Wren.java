package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.siphon.Tuning;
import com.siphon.audio.Audio;
import com.siphon.map.Level;
import com.siphon.save.Controls;
import com.siphon.save.Settings.Action;
import com.siphon.ui.Art;

/**
 * Wren, the player: a girl born without a spark who can drain power from anything that holds it.
 * Handles running, jumping, the smoke dash, fireballs, draining sources, damage and all per-level stats.
 */
public class Wren extends MovingBody {
    /** Most hearts she can hold. */
    public static final int HEART_CAP = 9;
    /** Hearts she starts a level with. */
    public static final int START_HEARTS = 5;
    /** Ember slowly rekindles up to this level on its own, so Wren can never be stuck without a dash. */
    private static final float PILOT_LIGHT = 30f;
    /** How far a source may be and still be drained. */
    private static final float DRAIN_REACH = 96f;
    /** Magnet charge used per second while clinging to steel. */
    private static final float CLING_COST = 7f;
    /** Magnet charge for one pull or push. */
    public static final float MAGNET_COST = 12f;
    /** How far Magnet reaches for crates and drones. */
    private static final float MAGNET_REACH = 7 * Tuning.TILE;
    /** Frost charge for an ice bridge. */
    public static final float BRIDGE_COST = 20f;
    /** Frost charge for an ice shot. */
    public static final float ICE_SHOT_COST = 15f;
    /** Static charge for a blink. */
    public static final float BLINK_COST = 25f;
    /** Static charge for a decoy. */
    public static final float DECOY_COST = 20f;
    /** Static charge used per second while cloaked. */
    private static final float CLOAK_COST = 12f;
    /** How far a blink reaches, in tiles. */
    private static final int BLINK_TILES = 4;
    /** How many tiles ahead an ice bridge reaches. */
    private static final int BRIDGE_LENGTH = 8;
    /** Speed of a pulled or pushed object. */
    private static final float MAGNET_FORCE = 560f;
    /** Climbing speed on a steel wall. */
    private static final float CLIMB_SPEED = 170f;

    /** Current hearts. */
    private int hearts = START_HEARTS;
    /** Charge meter of each power. */
    private final float[] charge = new float[Power.values().length];
    /** Bitmask of owned powers. */
    private int owned = Power.EMBER.bit();
    /** True while the absorb cutscene holds her in the drain pose. */
    private boolean absorbing;
    /** Currently selected power. */
    private Power active = Power.EMBER;
    /** Upgrade tier of Ember, 0 to 3. */
    private int emberTier;
    /** Direction she faces, -1 or 1. */
    private int facing = 1;
    /** True while the key canister is held. */
    private boolean key;
    /** True while a spark shield will absorb one hit. */
    private boolean shield;
    /** Seconds of kinetic boots left. */
    private float boots;
    /** Seconds of invincibility left. */
    private float invincible;
    /** Seconds the red damage flash lasts. */
    private float flash;
    /** Seconds left in the current dash. */
    private float dashTimer;
    /** Seconds until the next dash is allowed. */
    private float dashCooldown;
    /** Seconds until the next fireball is allowed. */
    private float fireCooldown;
    /** Seconds the drop-through lasts. */
    private float dropTimer;
    /** Seconds left in which a jump may still start after leaving a ledge. */
    private float coyote;
    /** Seconds left in which an early jump press is remembered. */
    private float jumpBuffer;
    /** True while draining. */
    private boolean draining;
    /** True once all hearts are gone. */
    private boolean dead;
    /** Deaths (hearts lost) this level. */
    private int livesLost;
    /** Wrecked drone parts collected this level. */
    private int residue;
    /** Sparks freed this level. */
    private int freed;
    /** Sparks drained this level. */
    private int drained;
    /** The level she is in. */
    private Level level;
    /** Spawn point for respawning after a fall. */
    private float spawnX;
    /** Spawn point for respawning after a fall. */
    private float spawnY;
    /** Footstep dust timer. */
    private float dust;
    /** True after a stomp bounce until she lands, so releasing jump does not cut the bounce short. */
    private boolean bounced;
    /** Total ember used this level, for the rating. */
    private float spent;
    /** 0 when free, -1 or 1 when clinging to a steel wall on that side, 2 when hanging from a steel ceiling. */
    private int cling;
    /** Seconds before she may cling again after letting go. */
    private float clingLock;
    /** Seconds the magnet beam stays drawn. */
    private float beamTime;
    /** End of the magnet beam. */
    private float beamX;
    /** End of the magnet beam. */
    private float beamY;
    /** Last safe ground she stood on, where a fall into a gap or water returns her. */
    private float safeX;
    /** Last safe ground she stood on. */
    private float safeY;
    /** True while standing on ice. */
    private boolean onIce;
    /** True while cloaked by Static. */
    private boolean cloaked;
    /** Seconds of the blink after-image left. */
    private float blinkFx;
    /** Where the blink started, for the after-image. */
    private float blinkFromX;
    /** Charge each siphon drone has taken, per power, returned when one is destroyed. */
    private final float[] stolenBy = new float[Power.values().length];

    /**
     * Creates Wren at the entrance.
     *
     * @param spawnX spawn x in pixels
     * @param spawnY spawn y in pixels
     */
    public Wren(float spawnX, float spawnY) {
        super(spawnX, spawnY, 24, 40);
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.safeX = spawnX;
        this.safeY = spawnY;
        charge[Power.EMBER.ordinal()] = Tuning.CHARGE_MAX * 0.6f;
    }

    /**
     * Moves Wren (used by the developer hooks).
     *
     * @param nx new left edge
     * @param ny new bottom edge
     */
    public void teleport(float nx, float ny) {
        x = nx;
        y = ny;
        vx = 0;
        vy = 0;
    }

    /**
     * Gets her back on her feet at the arena door after a boss knocked her out: full hearts, some charge in every power.
     *
     * @param nx left edge
     * @param ny bottom edge
     */
    public void revive(float nx, float ny) {
        teleport(nx, ny);
        safeX = nx;
        safeY = ny;
        hearts = START_HEARTS;
        dead = false;
        cling = 0;
        dashTimer = 0;
        invincible = 2f;
        for (Power p : Power.values()) {
            if ((owned & p.bit()) != 0) {
                charge[p.ordinal()] = Math.max(charge[p.ordinal()], Tuning.CHARGE_MAX * 0.6f);
            }
        }
    }

    /**
     * Drags her sideways (the Conductor's Magnet pull). Walls still stop her.
     *
     * @param lvl    the level
     * @param amount pixels this frame
     */
    public void pull(Level lvl, float amount) {
        if (cling == 0) {
            moveX(lvl, amount);
        }
    }

    /**
     * Applies progress saved from earlier levels.
     *
     * @param ownedMask owned powers
     * @param tier      Ember tier
     */
    public void restore(int ownedMask, int tier) {
        this.owned = ownedMask | Power.EMBER.bit();
        this.emberTier = tier;
        for (Power p : Power.values()) {
            if (p != Power.EMBER && (owned & p.bit()) != 0) {
                charge[p.ordinal()] = Tuning.CHARGE_MAX * 0.6f;
            }
        }
    }

    @Override
    protected boolean canPush() {
        return true;
    }

    @Override
    protected boolean canPhase() {
        return dashTimer > 0;
    }

    @Override
    public void update(float dt, Level lvl) {
        this.level = lvl;
        tick(dt);
        boolean left = Controls.down(Action.LEFT);
        boolean right = Controls.down(Action.RIGHT);
        int dir = (right ? 1 : 0) - (left ? 1 : 0);
        draining = false;
        boolean rooted = tryDrain(dt);
        if (dir != 0 && !rooted) {
            facing = dir;
        }
        if (Controls.pressed(Action.DOWN) && onGround) {
            dropTimer = Tuning.DROP_THROUGH_TIME;
        }
        dropping = dropTimer > 0;
        if (Controls.pressed(Action.JUMP)) {
            jumpBuffer = Tuning.JUMP_BUFFER;
        }
        if (Controls.pressed(Action.POWER)) {
            cyclePower();
        }
        Action[] slots = {Action.POWER_1, Action.POWER_2, Action.POWER_3, Action.POWER_4};
        for (int i = 0; i < slots.length; i++) {
            if (Controls.pressed(slots[i])) {
                select(Power.values()[i]);
            }
        }
        if (Controls.pressed(Action.DASH)) {
            if (active == Power.MAGNET) {
                magnet(-1);
            } else if (active == Power.FROST) {
                iceBridge();
            } else if (active == Power.STATIC) {
                blink();
            } else {
                tryDash();
            }
        }
        if (Controls.pressed(Action.FIRE)) {
            if (active == Power.MAGNET) {
                magnet(1);
            } else if (active == Power.FROST) {
                iceShot();
            } else if (active == Power.STATIC) {
                decoy();
            } else {
                tryFire();
            }
        }
        boolean dashing = dashTimer > 0;
        updateCloak(dt);
        updateCling(dt, dir);
        if (cling != 0) {
            moveX(lvl, vx * dt);
            moveY(lvl, vy * dt);
            onGround = false;
            effects(dt, false);
            return;
        }
        if (dashing) {
            vx = facing * Tuning.DASH_SPEED;
            vy = 0;
            burnAhead();
        } else {
            move(dt, rooted ? 0 : dir);
            if (cloaked) {
                vx = MathUtils.clamp(vx, -Tuning.RUN_SPEED * 0.55f, Tuning.RUN_SPEED * 0.55f);
            }
            jump();
            vy = Math.max(vy - Tuning.GRAVITY * dt, -Tuning.MAX_FALL);
        }
        moveX(lvl, vx * dt);
        if (!dashing) {
            blockByFences(lvl);
        }
        moveY(lvl, vy * dt);
        if (riding != null) {
            moveX(lvl, riding.getDx());
        }
        if (onGround) {
            coyote = Tuning.COYOTE_TIME;
            bounced = false;
        }
        effects(dt, dashing);
        int ember = Power.EMBER.ordinal();
        if (charge[ember] < PILOT_LIGHT) {
            charge[ember] = Math.min(PILOT_LIGHT, charge[ember] + 5f * dt);
        }
        if (y + height < 0 || inWater(lvl)) {
            fellInGap();
        }
        rememberSafeGround(lvl);
    }

    /**
     * Tells whether she has fallen into liquid water.
     *
     * @param lvl the level
     * @return true if her middle is under water
     */
    private boolean inWater(Level lvl) {
        Tile t = lvl.tile((int) Math.floor(centerX() / Tuning.TILE), (int) Math.floor((y + 14) / Tuning.TILE));
        return t instanceof WaterTile && !t.isSolid();
    }

    /**
     * Remembers where she last stood on firm ground (not ice, not a platform), with ground under both feet.
     *
     * @param lvl the level
     */
    private void rememberSafeGround(Level lvl) {
        int below = (int) Math.floor((y - 4) / Tuning.TILE);
        Tile l = lvl.tile((int) Math.floor((x - 6) / Tuning.TILE), below);
        Tile r = lvl.tile((int) Math.floor((x + width + 6) / Tuning.TILE), below);
        onIce = onGround && (l instanceof WaterTile || r instanceof WaterTile);
        boolean firm = l != null && r != null && l.isSolid() && r.isSolid() && !(l instanceof WaterTile) && !(r instanceof WaterTile);
        if (onGround && riding == null && firm && invincible <= 0) {
            safeX = x;
            safeY = y;
        }
    }

    /** Frost: freezes the water surface ahead of her feet into a short bridge. */
    private void iceBridge() {
        int feet = (int) Math.floor((y + 4) / Tuning.TILE);
        int tx0 = (int) Math.floor(centerX() / Tuning.TILE);
        boolean any = false;
        for (int i = 0; i <= BRIDGE_LENGTH; i++) {
            int tx = tx0 + facing * i;
            int sy = level.waterSurface(tx, feet);
            if (sy >= feet - 3 && sy >= 0 && sy < feet) {
                any = true;
            }
        }
        if (!any) {
            level.announce("No water ahead to freeze. Frost bridges need water at your feet.");
            Audio.sfx("locked");
            return;
        }
        if (!spend(Power.FROST, BRIDGE_COST)) {
            return;
        }
        for (int i = 0; i <= BRIDGE_LENGTH; i++) {
            int tx = tx0 + facing * i;
            int sy = level.waterSurface(tx, feet);
            if (sy >= feet - 3 && sy >= 0 && sy < feet) {
                level.freezeAt(tx, sy, WaterTile.FREEZE_TIME);
            }
        }
        Audio.sfx("dash");
        beamTime = 0.2f;
        beamX = centerX() + facing * BRIDGE_LENGTH * Tuning.TILE;
        beamY = y;
    }

    /**
     * Static: while the drop key is held on the ground she turns to static. Lasers, drones and wardens ignore her,
     * but she walks slowly and it drains the meter.
     *
     * @param dt seconds
     */
    private void updateCloak(float dt) {
        int st = Power.STATIC.ordinal();
        boolean want = active == Power.STATIC && Controls.down(Action.DOWN) && onGround && charge[st] > 0;
        if (want && !cloaked) {
            Audio.sfx("dash");
        }
        cloaked = want;
        if (cloaked) {
            charge[st] = Math.max(0, charge[st] - CLOAK_COST * dt);
            if (MathUtils.random() < dt * 10) {
                level.particles.sparkle(centerX() + MathUtils.random(-12, 12), y + MathUtils.random(0, 40), Power.STATIC.color, 1);
            }
        }
    }

    /** Static: teleports up to four tiles forward, through walls, fences and lasers, to the furthest free spot. */
    private void blink() {
        float target = Float.NaN;
        for (int d = BLINK_TILES * 4; d >= 2; d--) {
            float nx = x + facing * d * Tuning.TILE / 4f;
            if (nx < Tuning.TILE || nx + width > level.pixelWidth() - Tuning.TILE) {
                continue;
            }
            if (free(nx, y)) {
                target = nx;
                break;
            }
        }
        if (Float.isNaN(target)) {
            level.announce("No room to blink into. Blink needs open space ahead.");
            Audio.sfx("locked");
            return;
        }
        if (!spend(Power.STATIC, BLINK_COST)) {
            return;
        }
        blinkFromX = x;
        blinkFx = 0.35f;
        level.particles.sparkle(centerX(), centerY(), Power.STATIC.color, 12);
        x = target;
        vx = facing * 120f;
        invincible = Math.max(invincible, 0.25f);
        level.particles.sparkle(centerX(), centerY(), Power.STATIC.color, 12);
        Audio.sfx("dash");
    }

    /**
     * Tells whether her hitbox would fit at a spot without touching solid tiles.
     *
     * @param nx left edge
     * @param ny bottom edge
     * @return true if free
     */
    private boolean free(float nx, float ny) {
        int x0 = (int) Math.floor(nx / Tuning.TILE);
        int x1 = (int) Math.floor((nx + width - 0.01f) / Tuning.TILE);
        int y0 = (int) Math.floor(ny / Tuning.TILE);
        int y1 = (int) Math.floor((ny + height - 0.01f) / Tuning.TILE);
        for (int tx = x0; tx <= x1; tx++) {
            for (int ty = y0; ty <= y1; ty++) {
                Tile t = level.tile(tx, ty);
                if (t != null && (t.isSolid() || t instanceof WaterTile)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Static: leaves a decoy of herself that drones chase and spark sensor plates register. */
    private void decoy() {
        if (!spend(Power.STATIC, DECOY_COST)) {
            return;
        }
        level.decoy = new Decoy(x, y, facing);
        Audio.sfx("burst");
        level.particles.sparkle(centerX(), centerY(), Power.STATIC.color, 14);
    }

    /** Frost: throws an ice shot that arcs down, freezes water where it lands and freezes enemies. */
    private void iceShot() {
        if (fireCooldown > 0 || !spend(Power.FROST, ICE_SHOT_COST)) {
            return;
        }
        fireCooldown = 0.35f;
        level.fireballs.add(new Fireball(centerX() + facing * 16, centerY() + 2, facing, true));
        Audio.sfx("burst");
    }

    /**
     * Fences are solid unless Wren is smoke: push her back out of any fence she walked into.
     *
     * @param lvl the level
     */
    private void blockByFences(Level lvl) {
        for (Trap t : lvl.traps) {
            if (t instanceof LiveFence && !((LiveFence) t).isCut() && overlaps(t)) {
                if (centerX() < t.centerX()) {
                    x = t.getX() - width;
                } else {
                    x = t.getX() + t.getWidth();
                }
                vx = 0;
                if (t.isHarmful()) {
                    hurt();
                }
            }
        }
    }

    /**
     * Counts every timer down.
     *
     * @param dt seconds
     */
    private void tick(float dt) {
        invincible = Math.max(0, invincible - dt);
        flash = Math.max(0, flash - dt);
        dashTimer = Math.max(0, dashTimer - dt);
        dashCooldown = Math.max(0, dashCooldown - dt);
        fireCooldown = Math.max(0, fireCooldown - dt);
        dropTimer = Math.max(0, dropTimer - dt);
        coyote = Math.max(0, coyote - dt);
        jumpBuffer = Math.max(0, jumpBuffer - dt);
        boots = Math.max(0, boots - dt);
        clingLock = Math.max(0, clingLock - dt);
        blinkFx = Math.max(0, blinkFx - dt);
        beamTime = Math.max(0, beamTime - dt);
    }

    /**
     * Magnet: sticks to steel walls and ceilings while airborne, climbs them and kicks off with a jump.
     *
     * @param dt  seconds
     * @param dir held direction
     */
    private void updateCling(float dt, int dir) {
        int mag = Power.MAGNET.ordinal();
        if (active != Power.MAGNET || charge[mag] <= 0 || clingLock > 0 || dashTimer > 0) {
            cling = 0;
            return;
        }
        if (cling == 0 && !onGround) {
            if (steelAt(x + width + 2, centerY()) || steelAt(x + width + 2, y + 4)) {
                cling = 1;
            } else if (steelAt(x - 2, centerY()) || steelAt(x - 2, y + 4)) {
                cling = -1;
            } else if (vy >= 0 && (steelAt(x + 3, y + height + 6) || steelAt(x + width - 3, y + height + 6))) {
                cling = 2;
            }
            if (cling == 2) {
                y = (float) Math.floor((y + height + 6) / Tuning.TILE) * Tuning.TILE - height;
            }
            if (cling != 0) {
                Audio.sfx("click");
                level.particles.sparkle(centerX(), cling == 2 ? y + height : centerY(), Power.MAGNET.color, 6);
            }
        }
        if (cling == 0) {
            return;
        }
        charge[mag] = Math.max(0, charge[mag] - CLING_COST * dt);
        boolean jump = Controls.pressed(Action.JUMP) || jumpBuffer > 0;
        if (cling == 2) {
            vx = dir * Tuning.RUN_SPEED * 0.8f;
            vy = 0;
            if (dir != 0) {
                facing = dir;
            }
            boolean stillUnder = steelAt(x + 3, y + height + 6) || steelAt(x + width - 3, y + height + 6);
            if (Controls.pressed(Action.DOWN) || jump || !stillUnder || charge[mag] <= 0) {
                letGo(0, 0);
            }
            return;
        }
        facing = cling;
        vx = cling * 20f;
        boolean climbing = dir == cling || Controls.down(Action.JUMP) && !jump;
        vy = Controls.down(Action.DOWN) ? -CLIMB_SPEED : climbing ? CLIMB_SPEED : 0;
        boolean stillOn = steelAt(cling > 0 ? x + width + 2 : x - 2, centerY()) || steelAt(cling > 0 ? x + width + 2 : x - 2, y + 4);
        if (!stillOn && vy > 0) {
            letGo(cling * 120f, Tuning.JUMP_SPEED * 0.6f);
        } else if (jump) {
            letGo(-cling * 330f, Tuning.JUMP_SPEED * 0.92f);
            Audio.sfx("burst");
        } else if (!stillOn || charge[mag] <= 0) {
            letGo(0, 0);
        }
    }

    /**
     * Stops clinging.
     *
     * @param kickX horizontal speed to leave with
     * @param kickY vertical speed to leave with
     */
    private void letGo(float kickX, float kickY) {
        cling = 0;
        clingLock = 0.22f;
        jumpBuffer = 0;
        vx = kickX;
        vy = kickY;
        if (kickX != 0) {
            facing = kickX > 0 ? 1 : -1;
        }
    }

    /**
     * Tells whether the point is inside a steel tile.
     *
     * @param px x in pixels
     * @param py y in pixels
     * @return true over steel
     */
    private boolean steelAt(float px, float py) {
        return level.tile((int) Math.floor(px / Tuning.TILE), (int) Math.floor(py / Tuning.TILE)) instanceof SteelTile;
    }

    /**
     * Magnet: pulls (sign 1) or pushes (sign -1) the nearest crate or drone in front of her.
     *
     * @param sign 1 to pull towards her, -1 to push away
     */
    private void magnet(int sign) {
        GameObject target = null;
        float best = MAGNET_REACH;
        for (Crate c : level.crates) {
            float d = (c.centerX() - centerX()) * facing;
            if (!c.isLocked() && d > 0 && d < best && Math.abs(c.centerY() - centerY()) < Tuning.TILE * 1.6f) {
                best = d;
                target = c;
            }
        }
        for (Enemy e : level.enemies) {
            float d = (e.centerX() - centerX()) * facing;
            if (e instanceof SiphonDrone && !e.isRemoved() && d > -Tuning.TILE * 0.75f && d < best && Math.abs(e.centerY() - centerY()) < Tuning.TILE * 4.5f) {
                best = d;
                target = e;
            }
        }
        if (target == null) {
            level.announce("Nothing steel in front of you. Magnet grabs crates and drones.");
            Audio.sfx("locked");
            return;
        }
        if (!spend(Power.MAGNET, MAGNET_COST)) {
            return;
        }
        float speed = -sign * facing * MAGNET_FORCE;
        if (target instanceof Crate) {
            ((Crate) target).magnetise(sign > 0 ? speed * Math.min(1f, best / (4f * Tuning.TILE)) : speed);
        } else {
            ((SiphonDrone) target).fling(speed);
        }
        beamTime = 0.25f;
        beamX = target.centerX();
        beamY = target.centerY();
        Audio.sfx("dash");
        level.particles.sparkle(target.centerX(), target.centerY(), Power.MAGNET.color, 8);
    }

    /**
     * Accelerates towards the wanted horizontal speed.
     *
     * @param dt  seconds
     * @param dir -1, 0 or 1
     */
    private void move(float dt, int dir) {
        float top = Tuning.RUN_SPEED * (boots > 0 ? 1.4f : 1f) * (onIce ? 1.3f : 1f);
        float accel = onGround ? Tuning.GROUND_ACCEL * (onIce ? 0.18f : 1f) : Tuning.AIR_ACCEL;
        vx = MathUtils.clamp(dir * top, vx - accel * dt, vx + accel * dt);
    }

    /** Starts a jump when one is buffered and she can still jump, and cuts it short on release. */
    private void jump() {
        if (jumpBuffer > 0 && coyote > 0) {
            vy = Tuning.JUMP_SPEED;
            jumpBuffer = 0;
            coyote = 0;
            onGround = false;
            level.particles.puff(centerX(), y);
            Audio.sfx("burst");
        }
        if (!Controls.down(Action.JUMP) && !bounced && vy > Tuning.JUMP_SPEED * 0.4f) {
            vy *= Tuning.JUMP_CUT;
        }
    }

    /** Starts the smoke dash if Ember is selected and has charge. */
    private void tryDash() {
        if (active != Power.EMBER || dashCooldown > 0 || dashTimer > 0 || !spend(Power.EMBER, Tuning.DASH_COST)) {
            return;
        }
        dashTimer = Tuning.DASH_TIME * (emberTier >= 1 ? 1.5f : 1f);
        dashCooldown = Tuning.DASH_COOLDOWN + dashTimer;
        Audio.sfx("dash");
    }

    /** Shoots a fireball if Ember is selected and has charge. */
    private void tryFire() {
        if (active != Power.EMBER || fireCooldown > 0 || !spend(Power.EMBER, Tuning.FIREBALL_COST)) {
            return;
        }
        fireCooldown = 0.35f;
        level.fireballs.add(new Fireball(centerX() + facing * 16, centerY() + 2, facing));
        Audio.sfx("burst");
    }

    /** With the third Ember upgrade the dash burns any barricade in front. */
    private void burnAhead() {
        if (emberTier < 3) {
            return;
        }
        int tx = (int) Math.floor((facing > 0 ? x + width + 6 : x - 6) / Tuning.TILE);
        int ty = (int) Math.floor(centerY() / Tuning.TILE);
        if (level.tile(tx, ty) instanceof BarricadeTile) {
            level.breakTile(tx, ty);
        }
    }

    /**
     * Drains the nearest source while the drain key is held.
     *
     * @param dt seconds
     * @return true if she is draining and therefore rooted to the spot
     */
    private boolean tryDrain(float dt) {
        if (!Controls.down(Action.DRAIN) || !onGround) {
            return false;
        }
        for (PowerSource s : level.sources) {
            if (s.isActive() && (owned & s.getPower().bit()) != 0
                    && Math.abs(centerX() - s.centerX()) < DRAIN_REACH && y < s.getY() + s.getHeight() && y + height > s.getY() - 24) {
                if (active != s.getPower()) {
                    active = s.getPower();
                    level.announce("Switched to " + active.label + " to drain it.");
                }
                int i = s.getPower().ordinal();
                float got = s.drain(Tuning.DRAIN_RATE * dt, level);
                charge[i] = Math.min(Tuning.CHARGE_MAX, charge[i] + got);
                draining = true;
                vx = 0;
                facing = s.centerX() >= centerX() ? 1 : -1;
                level.particles.drain(s.centerX(), s.centerY() + 10, centerX() + facing * 14, centerY());
                if (!s.isActive() && s.getPower() == Power.EMBER) {
                    level.announce("Drained! The fire is out.");
                    Audio.sfx("key");
                } else if (!s.isActive()) {
                    Audio.sfx("key");
                }
                return true;
            }
        }
        for (Enemy e : level.enemies) {
            if (e instanceof Boss && ((Boss) e).drainable() && Math.abs(centerX() - e.centerX()) < 2.4f * Tuning.TILE
                    && y < e.getY() + e.getHeight() && y + height > e.getY() - 24) {
                ((Boss) e).drainBy(dt, level, this);
                draining = true;
                vx = 0;
                facing = e.centerX() >= centerX() ? 1 : -1;
                return true;
            }
        }
        return false;
    }

    /**
     * Switches straight to one power if she owns it.
     *
     * @param p the power
     */
    private void select(Power p) {
        if ((owned & p.bit()) == 0) {
            Audio.sfx("locked");
            level.announce(p.label + " is not yours yet.");
            return;
        }
        if (p != active) {
            active = p;
            Audio.sfx("click");
        }
    }

    /**
     * Gives her a power absorbed from a defeated boss: owned, full meter, and made active.
     *
     * @param p the power
     */
    public void absorb(Power p) {
        owned |= p.bit();
        charge[p.ordinal()] = Tuning.CHARGE_MAX;
        active = p;
    }

    /**
     * Holds her in the drain pose during the absorb cutscene.
     *
     * @param on true while the cutscene runs
     */
    public void setAbsorbing(boolean on) {
        absorbing = on;
        if (on) {
            vx = 0;
        }
    }

    /** Switches to the next owned power. */
    private void cyclePower() {
        Power[] all = Power.values();
        for (int i = 1; i <= all.length; i++) {
            Power next = all[(active.ordinal() + i) % all.length];
            if ((owned & next.bit()) != 0) {
                active = next;
                Audio.sfx("click");
                return;
            }
        }
    }

    /**
     * Takes charge out of a meter if there is enough.
     *
     * @param p      the power
     * @param amount amount wanted
     * @return true if it was paid
     */
    private boolean spend(Power p, float amount) {
        if (charge[p.ordinal()] < amount) {
            Audio.sfx("locked");
            level.announce("Not enough " + p.label + ". Hold " + com.siphon.save.Settings.get().keyName(Action.DRAIN).toUpperCase()
                    + " beside " + (p == Power.MAGNET ? "a pylon or transformer" : p == Power.FROST ? "a water tank or burst pipe" : p == Power.STATIC ? "a screen, dish or server rack" : "a chimney, barrel or lamp") + " to refill.");
            return false;
        }
        charge[p.ordinal()] -= amount;
        spent += amount;
        return true;
    }

    /**
     * Spawns the running dust and the dash trail.
     *
     * @param dt      seconds
     * @param dashing true while dashing
     */
    private void effects(float dt, boolean dashing) {
        dust -= dt;
        if (dashing) {
            level.particles.smoke(centerX() - facing * 10, centerY());
        } else if (onGround && Math.abs(vx) > 80 && dust <= 0) {
            dust = 0.12f;
            level.particles.puff(centerX() - facing * 8, y + 3);
        }
        if (hasShieldGlow() && MathUtils.random() < dt * 6) {
            level.particles.sparkle(centerX(), centerY(), com.badlogic.gdx.graphics.Color.PINK, 1);
        }
    }

    /** @return true while a spark shield is held */
    private boolean hasShieldGlow() {
        return shield;
    }

    /**
     * Takes a hit.
     *
     * @return true if a heart was lost
     */
    public boolean hurt() {
        if (invincible > 0 || dashTimer > 0 || dead) {
            return false;
        }
        if (shield) {
            shield = false;
            invincible = 0.8f;
            Audio.sfx("break");
            return false;
        }
        loseHeart();
        vy = 300f;
        Audio.sfx("hit");
        level.particles.hurt(centerX(), centerY());
        return true;
    }

    /** Removes a heart and starts the invincibility and flash. */
    private void loseHeart() {
        hearts--;
        livesLost++;
        invincible = Tuning.INVINCIBLE_TIME;
        flash = 0.35f;
        if (hearts <= 0) {
            dead = true;
        }
    }

    /** Falling into a gap costs a heart and returns her to the entrance. */
    public void fellInGap() {
        loseHeart();
        Audio.sfx("lifelost");
        charge[Power.EMBER.ordinal()] = Math.max(charge[Power.EMBER.ordinal()], 50f);
        for (Power p : Power.values()) {
            if (p != Power.EMBER && (owned & p.bit()) != 0) {
                charge[p.ordinal()] = Math.max(charge[p.ordinal()], 40f);
            }
        }
        cling = 0;
        x = safeX;
        y = safeY;
        vx = 0;
        vy = 0;
        invincible = 1.5f;
    }

    /**
     * Lets a siphon drone drain her active power.
     *
     * @param amount charge wanted
     */
    public void stealCharge(float amount) {
        float have = charge[active.ordinal()];
        float taken = Math.min(have, amount);
        charge[active.ordinal()] = have - taken;
        stolenBy[active.ordinal()] += taken;
    }

    /** Returns the stolen charge after a drone is destroyed. */
    public void refund() {
        for (int i = 0; i < charge.length; i++) {
            charge[i] = Math.min(Tuning.CHARGE_MAX, charge[i] + stolenBy[i]);
            stolenBy[i] = 0;
        }
    }

    /**
     * Fills all owned meters.
     *
     * @param amount amount added to each
     */
    public void recharge(float amount) {
        for (int i = 0; i < charge.length; i++) {
            charge[i] = Math.min(Tuning.CHARGE_MAX, charge[i] + amount);
        }
    }

    /** Gives one heart if there is room. */
    public void heal() {
        hearts = Math.min(HEART_CAP, hearts + 1);
    }

    /** Gives a spark shield. */
    public void giveShield() {
        shield = true;
    }

    /**
     * Gives kinetic boots.
     *
     * @param seconds duration
     */
    public void giveBoots(float seconds) {
        boots = seconds;
    }

    /** Records that she freed a bottled spark: the person is grateful and heals her. */
    public void freeSpark() {
        freed++;
        heal();
        hearts = Math.min(HEART_CAP, hearts + 1);
    }

    /** Records that she drained a bottled spark: an instant Ember upgrade and a full meter. */
    public void drainSpark() {
        drained++;
        emberTier = Math.min(3, emberTier + 1);
        charge[Power.EMBER.ordinal()] = Tuning.CHARGE_MAX;
    }

    /**
     * Bounces off an enemy she stomped.
     *
     * @param held true if jump is held, for a higher bounce
     */
    public void bounce(boolean held) {
        vy = held ? 640f : 460f;
        bounced = true;
        onGround = false;
        coyote = 0;
        Audio.sfx("bounce");
    }

    /** Adds one piece of drone residue. */
    public void addResidue() {
        residue++;
    }

    /** @return true if the spark canister key is held */
    public boolean hasKey() {
        return key;
    }

    /** Takes the key canister. */
    public void takeKey() {
        key = true;
    }

    /** @return current hearts */
    public int getHearts() {
        return hearts;
    }

    /** @return true when all hearts are gone */
    public boolean isDead() {
        return dead;
    }

    /** @return hearts lost this level */
    public int getLivesLost() {
        return livesLost;
    }

    /** @return the active power */
    public Power getActive() {
        return active;
    }

    /**
     * Returns a power's charge.
     *
     * @param p the power
     * @return charge from 0 to {@link Tuning#CHARGE_MAX}
     */
    public float getCharge(Power p) {
        return charge[p.ordinal()];
    }

    /** @return bitmask of owned powers */
    public int getOwned() {
        return owned;
    }

    /** @return Ember upgrade tier */
    public int getEmberTier() {
        return emberTier;
    }

    /** @return true while a spark shield is held */
    public boolean hasShield() {
        return shield;
    }

    /** @return seconds of boots left */
    public float getBoots() {
        return boots;
    }

    /** @return drone residue collected */
    public int getResidue() {
        return residue;
    }

    /** @return sparks freed this level */
    public int getFreed() {
        return freed;
    }

    /** @return sparks drained this level */
    public int getDrained() {
        return drained;
    }

    /** @return total ember used */
    public float getSpent() {
        return spent;
    }

    /** @return true while hurt-flashing or invincible and dashing, so enemies ignore her */
    public boolean isDashing() {
        return dashTimer > 0;
    }

    /** @return true while a dash may stun enemies */
    public boolean stunsOnDash() {
        return dashTimer > 0 && emberTier >= 2;
    }

    /** @return the direction she faces */
    public int getFacing() {
        return facing;
    }

    /**
     * Draws the magnet beam from her hand to what she pulled or pushed.
     *
     * @param batch sprite batch
     * @param art   textures
     * @param time  seconds, for the wobble
     */
    private void drawBeam(SpriteBatch batch, Art art, float time) {
        float hx = centerX() + facing * 12;
        float hy = centerY() + 2;
        float len = (float) Math.hypot(beamX - hx, beamY - hy);
        float ang = MathUtils.atan2(beamY - hy, beamX - hx) * MathUtils.radiansToDegrees;
        TextureRegion white = art.region("white");
        com.badlogic.gdx.graphics.Color bc = active.color;
        batch.setColor(bc.r, bc.g, bc.b, beamTime * 3f);
        batch.draw(white, hx, hy - 2, 0, 2, len, 4, 1, 1, ang);
        batch.setColor(1f, 1f, 1f, beamTime * 3f);
        batch.draw(white, hx, hy - 1, 0, 1, len, 2, 1, 1, ang + MathUtils.sin(time * 60f) * 1.5f);
        batch.setColor(1, 1, 1, 1);
    }

    /**
     * Lands her on top of something that is not a tile (a frozen enemy).
     *
     * @param top the surface y
     */
    public void landOn(float top) {
        y = top;
        vy = 0;
        onGround = true;
        coyote = Tuning.COYOTE_TIME;
        bounced = false;
    }

    /** @return true while cloaked by Static */
    public boolean isCloaked() {
        return cloaked;
    }

    /** @return 0 when free, -1 or 1 on a steel wall, 2 under a steel ceiling */
    public int getCling() {
        return cling;
    }

    /** @return true if she is draining right now */
    public boolean isDraining() {
        return draining;
    }

    @Override
    public void render(SpriteBatch batch, Art art, float time) {
        String pose;
        if (cling == 2) {
            pose = "wren_hang";
        } else if (cling != 0) {
            pose = "wren_cling";
        } else if (dashTimer > 0) {
            pose = "wren_dash";
        } else if (draining || absorbing) {
            pose = "wren_drain";
        } else if (!onGround) {
            pose = vy > 0 ? "wren_jump" : "wren_fall";
        } else if (Math.abs(vx) > 30) {
            pose = "wren_run";
        } else {
            pose = "wren_idle";
        }
        TextureRegion[] frames = art.frames(pose);
        float rate = pose.equals("wren_run") ? 12f : 3f;
        TextureRegion frame = frames[(int) (time * rate) % frames.length];
        float dw = 32;
        float dh = 44;
        boolean blink = invincible > 0 && flash <= 0 && ((int) (time * 18)) % 2 == 0;
        float drawX = centerX() - dw / 2f;
        com.badlogic.gdx.graphics.Color pc = active.color;
        batch.setColor(pc.r, pc.g, pc.b, 0.22f + 0.05f * MathUtils.sin(time * 9f));
        batch.draw(art.region("glow"), centerX() + facing * 12 - 26, centerY() - 22, 52, 52);
        if (beamTime > 0) {
            drawBeam(batch, art, time);
        }
        if (blinkFx > 0) {
            batch.setColor(1f, 0.4f, 0.85f, blinkFx * 2f);
            float ax = blinkFromX + width / 2f - dw / 2f;
            batch.draw(frame, facing > 0 ? ax : ax + dw, y - 2, facing > 0 ? dw : -dw, dh);
        }
        if (flash > 0) {
            batch.setColor(1f, 0.3f, 0.3f, 1f);
        } else if (cloaked) {
            batch.setColor(1f, 0.6f, 0.95f, 0.25f + 0.15f * MathUtils.sin(time * 25f));
        } else if (blink) {
            batch.setColor(1f, 1f, 1f, 0.45f);
        } else {
            batch.setColor(1, 1, 1, 1);
        }
        batch.draw(frame, facing > 0 ? drawX : drawX + dw, y - 2, facing > 0 ? dw : -dw, dh);
        batch.setColor(1, 1, 1, 1);
        if (shield) {
            batch.setColor(1f, 0.4f, 0.8f, 0.35f + 0.1f * MathUtils.sin(time * 8));
            batch.draw(art.region("glow"), centerX() - 34, centerY() - 34, 68, 68);
            batch.setColor(1, 1, 1, 1);
        }
        if (cling != 0) {
            batch.setColor(pc.r, pc.g, pc.b, 0.35f + 0.15f * MathUtils.sin(time * 20f));
            float gx = cling == 2 ? centerX() : (cling > 0 ? x + width : x);
            float gy = cling == 2 ? y + height : centerY();
            batch.draw(art.region("glow"), gx - 22, gy - 22, 44, 44);
            batch.setColor(1, 1, 1, 1);
        }
        if (draining || dashTimer > 0) {
            batch.setColor(pc.r, pc.g, pc.b, 0.5f);
            batch.draw(art.region("glow"), centerX() + facing * 12 - 28, centerY() - 22, 56, 56);
            batch.setColor(1, 1, 1, 1);
        }
    }
}
