package com.siphon.map;

/** Static description of each district: file, theme, story text and the "par" time for the score. */
public enum LevelInfo {
    /** District 1. */
    OLD_TOWN("Old Town", "level1.properties", Theme.OLD_TOWN, "Gas", "Ember", 220f, "music_level1",
            "Find the key canister, then reach the exit door. Watch for the floating cards: they show which power to use.",
            "Blackout swallowed the lights. Rook is somewhere above the rooftops."),
    /** District 2. */
    POWER_YARDS("Power Yards", "level2.properties", Theme.POWER_YARDS, "Electricity", "Magnet", 240f, "music_level2",
            "Magnet (press 2, Q cycles): Cling to steel, F pulls and Shift pushes crates and drones, drain pylons to kill the fences.",
            "Steel and static. Overload keeps the yard humming."),
    /** District 3. */
    WATERWORKS("Waterworks", "level3.properties", Theme.WATERWORKS, "Water", "Frost", 250f, "music_level3",
            "Frost (press 3, Q cycles): Shift freezes the water ahead into a bridge, F throws ice at water or robots. Drain tanks.",
            "Every pipe in Kestrel runs through here."),
    /** District 4. */
    HELIX_TOWER("Helix Tower", "level4.properties", Theme.HELIX_TOWER, "Network", "Static", 330f, "music_level3",
            "Static (press 4, Q cycles): Shift blinks 4 tiles (even through walls), F drops a decoy, hold Down to cloak past lasers.",
            "The tower runs on people. Rook is at the top.");

    /** Display name. */
    public final String title;
    /** Level file inside assets/levels. */
    public final String file;
    /** Visual theme. */
    public final Theme theme;
    /** Utility Helix controls here. */
    public final String utility;
    /** Power Wren gains from this district's station. */
    public final String reward;
    /** Par time in seconds for the score. */
    public final float parTime;
    /** Music track name. */
    public final String music;
    /** Tutorial hint shown at the start. */
    public final String hint;
    /** One-line story teaser for the map. */
    public final String teaser;

    /**
     * Creates a district description.
     *
     * @param title   display name
     * @param file    file name
     * @param theme   visual theme
     * @param utility utility Helix controls
     * @param reward  power gained
     * @param parTime par time in seconds
     * @param music   music track
     * @param hint    tutorial hint
     * @param teaser  story teaser
     */
    LevelInfo(String title, String file, Theme theme, String utility, String reward, float parTime, String music,
              String hint, String teaser) {
        this.title = title;
        this.file = file;
        this.theme = theme;
        this.utility = utility;
        this.reward = reward;
        this.parTime = parTime;
        this.music = music;
        this.hint = hint;
        this.teaser = teaser;
    }

    /**
     * Returns the district after this one.
     *
     * @return the next district or null after the last
     */
    public LevelInfo next() {
        int n = ordinal() + 1;
        return n < values().length ? values()[n] : null;
    }
}
