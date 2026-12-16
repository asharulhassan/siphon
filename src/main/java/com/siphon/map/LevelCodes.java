package com.siphon.map;

/** Numeric codes used in the level .properties files. Codes 0-6 come from the course spec, ours start at 7. */
public final class LevelCodes {
    /** Solid wall or floor. */
    public static final int WALL = 0;
    /** World border. */
    public static final int BORDER = 1;
    /** Where Wren enters. */
    public static final int ENTRY = 2;
    /** The district gate Wren must reach. */
    public static final int EXIT = 3;
    /** Broken glass (static obstacle). */
    public static final int TRAP = 4;
    /** Sweeper drone (patrol enemy). */
    public static final int PATROL = 5;
    /** The station key canister. */
    public static final int KEY = 6;
    /** Fire escape: semi-solid, drop through with Down. */
    public static final int ESCAPE = 7;
    /** Bottled spark: free it or drain it. */
    public static final int CANISTER = 8;
    /** Warden (attack enemy). */
    public static final int ATTACK = 9;
    /** Hopper bot (jump enemy). */
    public static final int JUMP = 10;
    /** Siphon drone (the creative obstacle). */
    public static final int SIPHON_DRONE = 11;
    /** Med patch: +1 heart. */
    public static final int MED_PATCH = 12;
    /** Overcharge cell: refills the charge. */
    public static final int OVERCHARGE = 13;
    /** Kinetic boots: faster running for a while. */
    public static final int BOOTS = 14;
    /** Spark shield: absorbs one hit. */
    public static final int SHIELD = 15;
    /** Wooden barricade: burn it with fire. */
    public static final int BARRICADE = 16;
    /** Gate that opens when a plate is pressed. */
    public static final int GATE = 17;
    /** Pushable crate. */
    public static final int CRATE = 18;
    /** Pressure plate. */
    public static final int PLATE = 19;
    /** Moving rail platform. */
    public static final int RAIL = 20;
    /** Burning chimney: a source of Ember with a flame above it. */
    public static final int CHIMNEY = 21;
    /** Fire barrel: a small source of Ember. */
    public static final int BARREL = 22;
    /** Gas lamp: a source of Ember that goes dark when drained. */
    public static final int LAMP = 23;
    /** Grate: solid, but smoke can pass through while dashing. */
    public static final int GRATE = 24;
    /** Steam vent: bursts on a timer. */
    public static final int STEAM = 25;
    /** Live fence: electrified in pulses. */
    public static final int FENCE = 26;
    /** Steel plating: decorative solid wall. */
    public static final int STEEL = 27;
    /** Hacked terminal where upgrades are bought. */
    public static final int TERMINAL = 28;
    /** Power pylon: big Magnet source; draining it kills the live fences nearby. */
    public static final int PYLON = 29;
    /** Transformer box: medium Magnet source. */
    public static final int TRANSFORMER = 30;
    /** Deep water: Frost freezes it, a drained tank lowers it. */
    public static final int WATER = 31;
    /** Water tank: big Frost source; draining it lowers the water nearby. */
    public static final int TANK = 32;
    /** Burst pipe: medium Frost source. */
    public static final int PIPE = 33;
    /** Helix security laser: burns unless Wren is cloaked; a drained screen shuts it down. */
    public static final int LASER = 34;
    /** Helix screen: Static source; draining it shuts down the lasers nearby. */
    public static final int SCREEN = 35;
    /** Satellite dish: big Static source; draining it blinds the drones nearby. */
    public static final int DISH = 36;
    /** Server rack: Static source. */
    public static final int RACK = 37;
    /** Boss arena door: the left one is open until the fight starts, the right one opens when the boss is beaten. */
    public static final int ARENA_DOOR = 40;
    /** Boss of Old Town. */
    public static final int BLACKOUT = 41;
    /** Boss of the Power Yards. */
    public static final int OVERLOAD = 42;
    /** Boss of the Waterworks. */
    public static final int UNDERTOW = 43;
    /** Mid-boss of Helix Tower. */
    public static final int ANCHOR = 44;
    /** Final boss. */
    public static final int CONDUCTOR = 45;
    /** Dead gas lamp in Blackout's arena; a fireball lights it. */
    public static final int LAMP_POST = 46;
    /** Giant screen in Anchor's arena. */
    public static final int BIG_SCREEN = 47;

    /** Not instantiable. */
    private LevelCodes() {
    }
}
