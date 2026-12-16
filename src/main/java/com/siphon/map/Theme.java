package com.siphon.map;

import com.badlogic.gdx.graphics.Color;

/** The look of a district: night sky colours, brick colours and the accent colour of its utility. */
public enum Theme {
    /** District 1: rooftops and chimneys, lit by gas. */
    OLD_TOWN(0x0a0d26, 0x26204a, 0x3df2ff, 0xff6a2a, 0x2a2f5c, 0x4a5290),
    /** District 2: pylons and steel, humming with electricity. */
    POWER_YARDS(0x0a1424, 0x1f2c3a, 0xffe14a, 0xffe14a, 0x2f3b4a, 0x6a7f94),
    /** District 3: tanks and pipes. */
    WATERWORKS(0x061a26, 0x103a46, 0x6ae0ff, 0x6ae0ff, 0x1f4452, 0x4a8aa0),
    /** District 4: the glass tower with its screens. */
    HELIX_TOWER(0x0c0a1e, 0x241a3c, 0xff3dc8, 0xff3dc8, 0x2c2748, 0x6a5aa0);

    /** Sky colour at the top of the screen. */
    public final Color skyTop;
    /** Sky colour at the bottom of the screen. */
    public final Color skyBottom;
    /** Neon accent colour. */
    public final Color neon;
    /** Colour of this district's utility power. */
    public final Color power;
    /** Base brick colour. */
    public final int brick;
    /** Light edge colour of brick tops. */
    public final int edge;

    /**
     * Creates a theme.
     *
     * @param top    sky top 0xRRGGBB
     * @param bottom sky bottom 0xRRGGBB
     * @param neon   neon 0xRRGGBB
     * @param power  power colour 0xRRGGBB
     * @param brick  brick colour 0xRRGGBB
     * @param edge   edge colour 0xRRGGBB
     */
    Theme(int top, int bottom, int neon, int power, int brick, int edge) {
        this.skyTop = new Color((top << 8) | 0xff);
        this.skyBottom = new Color((bottom << 8) | 0xff);
        this.neon = new Color((neon << 8) | 0xff);
        this.power = new Color((power << 8) | 0xff);
        this.brick = brick;
        this.edge = edge;
    }
}
