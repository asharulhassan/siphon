package com.siphon.ui;

/**
 * Draws the five bosses, their arena props and their projectiles as pixel art. Every boss faces left, like the other
 * enemies; the game mirrors them when they turn.
 */
final class BossArt {
    /** Outline colour. */
    private static final int INK = Pix.rgb(0x0b0c1c);

    /** Not instantiable. */
    private BossArt() {
    }

    /**
     * Blackout: a hunched shape of living shadow in a ragged cloak, eyes only showing in the dark.
     *
     * @param exposed true for the lit, flinching version (his real face shows)
     * @return 36x42 canvas
     */
    static Pix blackout(boolean exposed) {
        Pix p = new Pix(36, 42);
        int[] cloak = exposed ? Pix.ramp(0x2a2040, 0x463a6a, 0x6a5a98, 0x9a8ac4) : Pix.ramp(0x08060f, 0x120d22, 0x1e1636, 0x2c2250);
        p.poly(new float[] {8, 10, 26, 8, 33, 40, 27, 36, 22, 41, 16, 36, 10, 41, 4, 36}, (x, y, nx, ny) -> Pix.lit(cloak, nx * 0.7f, ny));
        p.ball(17, 10, 9, 8, cloak);
        p.poly(new float[] {6, 14, 0, 26, 3, 27, 9, 20}, cloak[1]);
        p.poly(new float[] {28, 16, 34, 22, 31, 24, 26, 20}, cloak[1]);
        if (exposed) {
            p.ellipse(14, 11, 5, 5, Pix.rgb(0x8a8494));
            p.rect(10, 10, 3, 2, Pix.rgb(0xffffff));
            p.rect(15, 10, 3, 2, Pix.rgb(0xffffff));
            p.rect(12, 14, 4, 1, Pix.rgb(0x2a2040));
            for (int i = 0; i < 6; i++) {
                p.set(6 + i * 4, 30 + (i % 2) * 3, Pix.rgb(0xd8c8ff));
            }
        } else {
            p.rect(10, 10, 3, 1, Pix.rgb(0x6a4ab8));
            p.rect(15, 10, 3, 1, Pix.rgb(0x6a4ab8));
        }
        for (int i = 0; i < 5; i++) {
            p.line(18 + i * 2, 18 + i * 3, 20 + i * 3, 24 + i * 3, 1, cloak[2]);
        }
        return p.outline(INK);
    }

    /**
     * Overload: a bulky lineman in an insulated suit with a hard hat and coils on his back.
     *
     * @param pose 0 walking, 1 fists raised for a slam, 2 shorted out
     * @return 48x50 canvas
     */
    static Pix overload(int pose) {
        Pix p = new Pix(48, 50);
        int[] suit = pose == 2 ? Pix.ramp(0x1c1a20, 0x2c2a34, 0x3c3a48, 0x504c5e) : Pix.ramp(0x1c2a3a, 0x2f4458, 0x4a6680, 0x6c8aa8);
        int[] coil = Pix.ramp(0x6a4a10, 0xa07a1a, 0xe0b030, 0xffe14a);
        p.rect(30, 12, 8, 22, Pix.rgb(0x2a3240));
        for (int i = 0; i < 5; i++) {
            p.rect(31, 13 + i * 4, 6, 2, coil[pose == 2 ? 0 : 2 + (i % 2)]);
        }
        p.rect(14, 38, 8, 11, suit[0]);
        p.rect(26, 38, 8, 11, suit[0]);
        p.rect(12, 46, 11, 4, Pix.rgb(0x14161e));
        p.rect(25, 46, 11, 4, Pix.rgb(0x14161e));
        p.ball(24, 27, 15, 14, suit);
        for (int i = 0; i < 5; i++) {
            p.line(12 + i * 5, 36, 16 + i * 5, 31, 2, i % 2 == 0 ? Pix.rgb(0xffe14a) : Pix.rgb(0x1c1c24));
        }
        p.ball(21, 10, 8, 7, Pix.ramp(0x5a4a3a, 0x7a6450, 0x9a806a, 0xb89a82));
        p.rect(13, 10, 6, 3, Pix.rgb(0x1a2028));
        p.rect(14, 11, 4, 1, pose == 2 ? Pix.rgb(0x3a3a3a) : Pix.rgb(0xffe14a));
        p.ellipse(21, 5, 10, 4, Pix.rgb(0xe0b030));
        p.rect(11, 6, 20, 2, Pix.rgb(0xffe14a));
        int fistY = pose == 1 ? 6 : 30;
        int[] glove = Pix.ramp(0x3a2a10, 0x5a4218, 0x7a5a20, 0x9a7428);
        p.rect(4, pose == 1 ? 10 : 22, 6, pose == 1 ? 14 : 10, suit[1]);
        p.ball(7, fistY, 6, 5, glove);
        p.ball(40, pose == 1 ? 6 : 32, 5, 5, glove);
        if (pose != 2) {
            p.set(6, fistY - 3, Pix.rgb(0xffffff));
            p.line(3, fistY - 5, 0, fistY - 10, 1, Pix.rgb(0xffe14a));
        } else {
            p.rect(18, 2, 2, 2, Pix.rgb(0x8a8a8a));
            p.rect(26, 0, 2, 3, Pix.rgb(0x8a8a8a));
        }
        return p.outline(INK);
    }

    /**
     * Undertow standing: a tall figure of flowing water with a crest of spray.
     *
     * @return 32x48 canvas
     */
    static Pix undertow() {
        Pix p = new Pix(32, 48);
        int[] water = Pix.ramp(0x0a3a5a, 0x16608a, 0x2a90c0, 0x6ad0f0, 0xc8f4ff);
        p.poly(new float[] {10, 12, 22, 12, 26, 44, 30, 48, 2, 48, 6, 44}, (x, y, nx, ny) -> Pix.lit(water, nx, ny * 0.6f));
        p.ball(16, 10, 8, 8, water);
        p.poly(new float[] {9, 6, 12, 0, 15, 4, 18, 0, 21, 4, 24, 1, 23, 8}, water[3]);
        p.poly(new float[] {10, 16, 2, 30, 5, 31, 12, 22}, water[2]);
        p.poly(new float[] {22, 16, 30, 26, 27, 28, 20, 22}, water[1]);
        p.rect(10, 10, 3, 2, Pix.rgb(0xffffff));
        p.rect(15, 10, 3, 2, Pix.rgb(0xffffff));
        for (int i = 0; i < 6; i++) {
            p.line(9 + i * 2, 20 + i * 4, 12 + i * 2, 22 + i * 4, 1, water[4]);
        }
        return p.outline(INK);
    }

    /**
     * Undertow as a rolling wave.
     *
     * @return 48x32 canvas
     */
    static Pix undertowWave() {
        Pix p = new Pix(48, 32);
        int[] water = Pix.ramp(0x0a3a5a, 0x16608a, 0x2a90c0, 0x6ad0f0, 0xc8f4ff);
        p.poly(new float[] {0, 32, 4, 14, 12, 4, 24, 0, 34, 6, 30, 12, 38, 14, 46, 24, 48, 32}, (x, y, nx, ny) -> Pix.lit(water, nx, ny));
        p.poly(new float[] {12, 4, 24, 0, 34, 6, 28, 8, 20, 4}, water[4]);
        p.rect(14, 10, 3, 2, Pix.rgb(0xffffff));
        p.rect(19, 10, 3, 2, Pix.rgb(0xffffff));
        for (int i = 0; i < 8; i++) {
            p.set(4 + i * 5, 26 + (i % 2) * 2, water[4]);
        }
        return p.outline(INK);
    }

    /**
     * Anchor: a slick TV presenter in a magenta suit holding a microphone.
     *
     * @param strike true for the lunging pose
     * @return 30x42 canvas
     */
    static Pix anchor(boolean strike) {
        Pix p = new Pix(30, 42);
        int[] suit = Pix.ramp(0x3a0f38, 0x6a1a62, 0xa02a90, 0xd04ab8);
        p.rect(9, 30, 5, 11, Pix.rgb(0x1c1830));
        p.rect(16, 30, 5, 11, Pix.rgb(0x1c1830));
        p.rect(7, 39, 8, 3, Pix.rgb(0x0e0c18));
        p.rect(15, 39, 8, 3, Pix.rgb(0x0e0c18));
        p.poly(new float[] {7, 14, 23, 14, 24, 32, 6, 32}, (x, y, nx, ny) -> Pix.lit(suit, nx, ny * 0.5f));
        p.poly(new float[] {13, 14, 17, 14, 15, 24}, Pix.rgb(0xf0e8ff));
        p.rect(14, 15, 2, 8, Pix.rgb(0xff3dc8));
        p.ball(15, 8, 6, 6, Pix.ramp(0x7a5040, 0xa06a52, 0xc48a6a, 0xe0aa88));
        p.poly(new float[] {8, 6, 12, 1, 20, 1, 22, 6, 18, 4, 12, 5}, Pix.rgb(0x1a1424));
        p.rect(10, 8, 2, 1, Pix.rgb(0x1a1424));
        p.rect(14, 8, 2, 1, Pix.rgb(0x1a1424));
        p.rect(10, 11, 6, 1, Pix.rgb(0xffffff));
        if (strike) {
            p.line(7, 18, 0, 12, 3, suit[2]);
            p.rect(0, 9, 3, 4, Pix.rgb(0x2a2a3a));
            p.ball(1, 8, 2, 2, Pix.ramp(0x5a5a6a, 0x9a9aaa, 0xe0e0f0));
            p.line(23, 18, 29, 22, 3, suit[1]);
        } else {
            p.line(7, 18, 4, 26, 3, suit[2]);
            p.rect(3, 22, 3, 4, Pix.rgb(0x2a2a3a));
            p.ball(4, 21, 2, 2, Pix.ramp(0x5a5a6a, 0x9a9aaa, 0xe0e0f0));
            p.line(23, 18, 25, 28, 3, suit[1]);
        }
        return p.outline(INK);
    }

    /**
     * The Conductor: a tall man in a long grey coat with a harness of four spark cells across his chest.
     *
     * @param hurt true for the staggered pose
     * @return 36x52 canvas
     */
    static Pix conductor(boolean hurt) {
        Pix p = new Pix(36, 52);
        int[] coat = Pix.ramp(0x1a1c2a, 0x2c3044, 0x444a64, 0x646c8a);
        int lean = hurt ? 2 : 0;
        p.rect(12, 38, 5, 13, Pix.rgb(0x14141e));
        p.rect(20, 38, 5, 13, Pix.rgb(0x14141e));
        p.rect(10, 49, 8, 3, Pix.rgb(0x0a0a10));
        p.rect(19, 49, 8, 3, Pix.rgb(0x0a0a10));
        p.poly(new float[] {10 + lean, 14, 27 + lean, 14, 31, 44, 6, 44}, (x, y, nx, ny) -> Pix.lit(coat, nx, ny * 0.5f));
        p.rect(17 + lean, 16, 2, 26, coat[0]);
        p.rect(9 + lean, 22, 20, 6, Pix.rgb(0x2a2a30));
        int[] cells = {0xff6a2a, 0x3df2ff, 0x9ae8ff, 0xff3dc8};
        for (int i = 0; i < 4; i++) {
            p.rect(10 + lean + i * 5, 23, 4, 4, Pix.rgb(cells[i]));
            p.set(10 + lean + i * 5, 23, Pix.rgb(0xffffff));
        }
        p.ball(18 + lean, 8 + lean, 6, 7, Pix.ramp(0x6a5248, 0x8a6a5a, 0xaa8a74, 0xcaa890));
        p.rect(12 + lean, 2 + lean, 12, 3, Pix.rgb(0xc0c4d0));
        p.rect(13 + lean, 8 + lean, 3, 1, Pix.rgb(0x101018));
        p.rect(19 + lean, 8 + lean, 3, 1, Pix.rgb(0x101018));
        p.rect(14 + lean, 12 + lean, 6, 1, Pix.rgb(0x3a2a2a));
        if (hurt) {
            p.line(10, 18, 6, 30, 3, coat[2]);
            p.line(27, 18, 31, 30, 3, coat[1]);
        } else {
            p.line(10, 18, 2, 14, 3, coat[2]);
            p.line(2, 14, 0, 4, 1, Pix.rgb(0xe0e0f0));
            p.line(27, 18, 30, 32, 3, coat[1]);
        }
        return p.outline(INK);
    }

    /**
     * A dead iron gas lamp post, lit or not.
     *
     * @param lit true when burning
     * @return 18x66 canvas
     */
    static Pix lampPost(boolean lit) {
        Pix p = new Pix(18, 66);
        int iron = Pix.rgb(0x2a2c3a);
        int ironLit = Pix.rgb(0x4a4c62);
        p.rect(7, 14, 4, 48, iron);
        p.rect(7, 14, 1, 48, ironLit);
        p.rect(4, 58, 10, 8, iron);
        p.rect(4, 58, 10, 1, ironLit);
        p.rect(3, 12, 12, 3, iron);
        p.poly(new float[] {4, 12, 14, 12, 12, 3, 6, 3}, lit ? Pix.rgb(0xffc86a) : Pix.rgb(0x1a1c26));
        if (lit) {
            p.rect(7, 5, 4, 5, Pix.rgb(0xffffff));
        } else {
            p.rect(6, 6, 2, 3, Pix.rgb(0x3a3c50));
        }
        p.rect(5, 1, 8, 2, iron);
        p.rect(8, 0, 2, 1, iron);
        return p.outline(INK);
    }

    /**
     * A giant broadcast screen on a stand, blank or showing Anchor's face.
     *
     * @param face true when Anchor is on it
     * @return 44x40 canvas
     */
    static Pix bigScreen(boolean face) {
        Pix p = new Pix(44, 40);
        p.rect(0, 0, 44, 32, Pix.rgb(0x2a2f50));
        p.rect(2, 2, 40, 28, face ? Pix.rgb(0x3a0f38) : Pix.rgb(0x0c0e1c));
        for (int y = 3; y < 30; y += 2) {
            p.rect(2, y, 40, 1, face ? Pix.rgb(0x4a1448) : Pix.rgb(0x121428));
        }
        if (face) {
            p.ball(22, 16, 8, 9, Pix.ramp(0x7a5040, 0xa06a52, 0xc48a6a, 0xe0aa88));
            p.poly(new float[] {13, 12, 17, 6, 27, 6, 31, 12, 26, 9, 18, 10}, Pix.rgb(0x1a1424));
            p.rect(17, 15, 3, 1, Pix.rgb(0x1a1424));
            p.rect(24, 15, 3, 1, Pix.rgb(0x1a1424));
            p.rect(18, 20, 8, 2, Pix.rgb(0xffffff));
            p.rect(4, 26, 36, 3, Pix.rgb(0xff3dc8));
            p.rect(5, 27, 10, 1, Pix.rgb(0xffffff));
        } else {
            p.rect(4, 4, 6, 2, Pix.rgb(0x3a3f6a));
        }
        p.rect(20, 32, 4, 6, Pix.rgb(0x2a2f50));
        p.rect(12, 38, 20, 2, Pix.rgb(0x3a4268));
        return p.outline(INK);
    }

    /**
     * A round glowing projectile.
     *
     * @param core  bright core colour (0xRRGGBB)
     * @param edge  outer colour (0xRRGGBB)
     * @return 12x12 canvas
     */
    static Pix orb(int core, int edge) {
        Pix p = new Pix(12, 12);
        p.ball(6, 6, 5, 5, Pix.ramp(edge, edge, core, core, 0xffffff));
        return p;
    }

    /**
     * A steel rivet bolt.
     *
     * @return 12x12 canvas
     */
    static Pix steelBolt() {
        Pix p = new Pix(12, 12);
        p.rect(1, 4, 10, 4, Pix.rgb(0x6c8aa8));
        p.rect(1, 4, 10, 1, Pix.rgb(0xc0d8f0));
        p.rect(0, 3, 3, 6, Pix.rgb(0x3df2ff));
        return p.outline(INK);
    }

    /**
     * A floor wave (flame or frost) that runs along the ground.
     *
     * @param frost true for ice, false for fire
     * @return 20x17 canvas
     */
    static Pix floorWave(boolean frost) {
        Pix p = new Pix(20, 17);
        int[] r = frost ? Pix.ramp(0x2a6a9a, 0x6ab8e0, 0x9ae8ff, 0xe8fbff) : Pix.ramp(0x8a1a0a, 0xe04a1a, 0xff8a2a, 0xffe08a);
        p.poly(new float[] {0, 17, 2, 8, 6, 2, 9, 7, 12, 0, 15, 6, 18, 4, 20, 17}, (x, y, nx, ny) -> Pix.pick(r, 0.8f - ny * 0.45f - 0.4f));
        return p;
    }
}
