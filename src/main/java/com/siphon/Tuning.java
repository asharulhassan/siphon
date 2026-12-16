package com.siphon;

/** Gameplay constants in one place so the whole team can tune the feel without hunting through classes. */
public final class Tuning {
    /** Size of one tile in world pixels. */
    public static final int TILE = 48;
    /** Width of the virtual screen in world pixels. */
    public static final float VIEW_W = 960f;
    /** Height of the virtual screen in world pixels. */
    public static final float VIEW_H = 540f;
    /** Downward acceleration in pixels per second squared. */
    public static final float GRAVITY = 1800f;
    /** Fastest falling speed. */
    public static final float MAX_FALL = 900f;
    /** Upward speed at the start of a jump. */
    public static final float JUMP_SPEED = 770f;
    /** Fraction of upward speed kept when the jump key is released early. */
    public static final float JUMP_CUT = 0.45f;
    /** Time after leaving a ledge during which a jump still works. */
    public static final float COYOTE_TIME = 0.1f;
    /** Time a jump press is remembered before landing. */
    public static final float JUMP_BUFFER = 0.12f;
    /** Running speed. */
    public static final float RUN_SPEED = 235f;
    /** Ground acceleration. */
    public static final float GROUND_ACCEL = 2600f;
    /** Air acceleration. */
    public static final float AIR_ACCEL = 1700f;
    /** Smoke dash speed. */
    public static final float DASH_SPEED = 640f;
    /** Smoke dash duration. */
    public static final float DASH_TIME = 0.2f;
    /** Time before another dash is possible. */
    public static final float DASH_COOLDOWN = 0.45f;
    /** Ember charge a dash costs. */
    public static final float DASH_COST = 25f;
    /** Ember charge a fireball costs. */
    public static final float FIREBALL_COST = 15f;
    /** Fireball flying speed. */
    public static final float FIREBALL_SPEED = 520f;
    /** Charge gained per second while draining a source. */
    public static final float DRAIN_RATE = 45f;
    /** Maximum charge of every power. */
    public static final float CHARGE_MAX = 100f;
    /** Seconds of invincibility after a hit. */
    public static final float INVINCIBLE_TIME = 1.4f;
    /** Seconds a drop-through lasts. */
    public static final float DROP_THROUGH_TIME = 0.25f;
    /** Patrol enemy walking speed. */
    public static final float PATROL_SPEED = 60f;
    /** Distance in tiles at which attackers notice Wren. */
    public static final float ATTACK_RANGE_TILES = 5f;

    /** Not instantiable. */
    private Tuning() {
    }
}
