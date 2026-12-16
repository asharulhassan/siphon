package com.siphon.entities;

import com.badlogic.gdx.graphics.Color;

/** The four powers Wren can hold, in the order she gains them. */
public enum Power {
    /** Rook's fire: smoke dash and fireballs. Recharge from chimneys, barrels and gas lamps. */
    EMBER("EMBER", 0xff6a2a, "Chimneys, fire barrels, gas lamps"),
    /** Cling to steel and pull metal. Recharge from pylons and transformers. */
    MAGNET("MAGNET", 0x3df2ff, "Pylons, transformers, cables"),
    /** Freeze water. Recharge from tanks and pipes. */
    FROST("FROST", 0x9ae8ff, "Tanks, pipes, fountains"),
    /** Teleport between screens. Recharge from screens and dishes. */
    STATIC("STATIC", 0xff3dc8, "Screens, dishes, server racks");

    /** Name shown in the HUD. */
    public final String label;
    /** Colour of the power. */
    public final Color color;
    /** Where this power recharges. */
    public final String sources;

    /**
     * Creates a power.
     *
     * @param label   HUD name
     * @param rgb     colour 0xRRGGBB
     * @param sources text describing the recharge sources
     */
    Power(String label, int rgb, String sources) {
        this.label = label;
        this.color = new Color((rgb << 8) | 0xff);
        this.sources = sources;
    }

    /**
     * Returns this power's bit in the owned-powers mask.
     *
     * @return the bit
     */
    public int bit() {
        return 1 << ordinal();
    }
}
