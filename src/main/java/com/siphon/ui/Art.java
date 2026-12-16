package com.siphon.ui;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.siphon.map.Theme;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/**
 * Draws every texture of the game in code at start-up (no image files): night-city tiles, Wren, enemies, props,
 * parallax skylines and the menu skin. Pixel art is drawn small and enlarged 2x with nearest-neighbour filtering.
 */
public class Art implements Disposable {
    /** Number of look-alike variants per tile. */
    public static final int VARIANTS = 4;
    /** Number of rooftop decoration kinds. */
    public static final int DECOR_KINDS = 4;
    /** Native tile size in pixels (drawn at 2x = 48). */
    private static final int T = 24;
    /** Enlargement of pixel art. */
    private static final int S = 2;
    /** Outline colour used on sprites. */
    private static final int INK = Pix.rgb(0x0b0c1c);

    /** Single regions by key. */
    private final Map<String, TextureRegion> regions = new HashMap<>();
    /** Animation frames by key. */
    private final Map<String, TextureRegion[]> animations = new HashMap<>();
    /** Every texture, for disposal. */
    private final List<Texture> textures = new ArrayList<>();

    /** Builds all textures. Needs an OpenGL context. */
    public Art() {
        basics();
        for (Theme theme : Theme.values()) {
            tiles(theme);
            props(theme);
            enemies(theme);
            backdrop(theme);
        }
        wren();
        bosses();
        story();
        shared();
        skin();
        overrides();
    }

    /**
     * Swaps in hand-made art: a file assets/art/KEY.png replaces the texture KEY, and assets/art/KEY_N.png replaces
     * frame N of the animation KEY. Anything without a file keeps the art drawn in code. The game draws every texture at
     * a fixed size, so a replacement may have any resolution as long as it keeps the shape (aspect ratio).
     */
    private void overrides() {
        for (Map.Entry<String, TextureRegion[]> e : animations.entrySet()) {
            TextureRegion[] frames = e.getValue();
            for (int i = 0; i < frames.length; i++) {
                TextureRegion r = load("art/" + e.getKey() + "_" + i + ".png");
                if (r != null) {
                    frames[i] = r;
                }
            }
            regions.put(e.getKey(), frames[0]);
        }
        for (String key : new ArrayList<>(regions.keySet())) {
            TextureRegion r = load("art/" + key + ".png");
            if (r != null) {
                regions.put(key, r);
            }
        }
    }

    /**
     * Loads a PNG from the assets folder if it exists.
     *
     * @param path internal path
     * @return the region, or null if there is no such file
     */
    private TextureRegion load(String path) {
        com.badlogic.gdx.files.FileHandle f = com.badlogic.gdx.Gdx.files.internal(path);
        if (!f.exists()) {
            return null;
        }
        Texture tex = new Texture(f);
        boolean smooth = path.contains("/sky_") || path.contains("/bg_") || path.contains("/glow");
        Texture.TextureFilter filter = smooth ? Texture.TextureFilter.Linear : Texture.TextureFilter.Nearest;
        tex.setFilter(filter, filter);
        textures.add(tex);
        return new TextureRegion(tex);
    }

    /** @return every animation key, sorted (used to export the frames as reference images) */
    public List<String> animationKeys() {
        List<String> out = new ArrayList<>(animations.keySet());
        java.util.Collections.sort(out);
        return out;
    }

    /** @return every texture key, sorted (used to export the art as reference images) */
    public List<String> keys() {
        List<String> out = new ArrayList<>(regions.keySet());
        java.util.Collections.sort(out);
        return out;
    }

    /**
     * Returns a texture region.
     *
     * @param key the key
     * @return the region
     */
    public TextureRegion region(String key) {
        TextureRegion r = regions.get(key);
        if (r == null) {
            throw new IllegalArgumentException("No texture " + key);
        }
        return r;
    }

    /**
     * Returns animation frames.
     *
     * @param key the key
     * @return the frames
     */
    public TextureRegion[] frames(String key) {
        TextureRegion[] f = animations.get(key);
        if (f == null) {
            throw new IllegalArgumentException("No frames " + key);
        }
        return f;
    }

    @Override
    public void dispose() {
        for (Texture t : textures) {
            t.dispose();
        }
    }

    /**
     * Uploads a canvas as a pixel-art texture.
     *
     * @param key key
     * @param pix canvas
     */
    private void put(String key, Pix pix) {
        regions.put(key, upload(pix.toPixmap(S), true));
    }

    /**
     * Uploads canvases as an animation.
     *
     * @param key  key
     * @param pixs frames
     */
    private void putFrames(String key, Pix... pixs) {
        TextureRegion[] out = new TextureRegion[pixs.length];
        for (int i = 0; i < pixs.length; i++) {
            out[i] = upload(pixs[i].toPixmap(S), true);
        }
        animations.put(key, out);
        regions.put(key, out[0]);
    }

    /**
     * Turns a pixmap into a region.
     *
     * @param pm     pixmap (disposed afterwards)
     * @param nearest true for crisp pixels
     * @return region
     */
    private TextureRegion upload(Pixmap pm, boolean nearest) {
        Texture tex = new Texture(pm);
        pm.dispose();
        Texture.TextureFilter f = nearest ? Texture.TextureFilter.Nearest : Texture.TextureFilter.Linear;
        tex.setFilter(f, f);
        textures.add(tex);
        return new TextureRegion(tex);
    }

    /** Draws white, glow, spark and shadow textures. */
    private void basics() {
        Pixmap white = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        white.setColor(1, 1, 1, 1);
        white.fill();
        regions.put("white", upload(white, true));
        regions.put("glow", upload(radial(64, 1f), false));

        regions.put("spark", upload(radial(16, 2.2f), false));
        regions.put("ember", upload(radial(12, 1.4f), false));
        Pixmap shadow = new Pixmap(4, 16, Pixmap.Format.RGBA8888);
        for (int y = 0; y < 16; y++) {
            shadow.setColor(1, 1, 1, 0.45f * (1f - y / 15f));
            shadow.fillRectangle(0, y, 4, 1);
        }
        regions.put("edge_shadow", upload(shadow, false));
        Pixmap slant = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
        slant.setColor(1, 1, 1, 1);
        slant.fillTriangle(0, 0, 0, 32, 32, 32);
        regions.put("slant", upload(slant, true));
        Pix arrow = new Pix(12, 12);
        arrow.poly(new float[] {0, 1, 12, 6, 0, 11, 3, 6}, 0xFFffffff);
        put("arrow", arrow);
        Pix lock = new Pix(8, 9);
        lock.rect(0, 4, 8, 5, 0xFFffffff);
        lock.rect(1, 0, 1, 4, 0xFFffffff);
        lock.rect(6, 0, 1, 4, 0xFFffffff);
        lock.rect(1, 0, 6, 1, 0xFFffffff);
        lock.set(3, 6, 0);
        lock.set(4, 6, 0);
        put("lock", lock);
        Pix diamond = new Pix(9, 9);
        diamond.poly(new float[] {4.5f, 0, 9, 4.5f, 4.5f, 9, 0, 4.5f}, 0xFFffffff);
        put("diamond", diamond);
    }

    /**
     * Draws a soft round glow.
     *
     * @param size  pixels
     * @param power falloff exponent
     * @return pixmap
     */
    private Pixmap radial(int size, float power) {
        Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float dx = (x + 0.5f - size / 2f) / (size / 2f);
                float dy = (y + 0.5f - size / 2f) / (size / 2f);
                float d = Math.min(1f, (float) Math.sqrt(dx * dx + dy * dy));
                float a = (float) Math.pow(1f - d, power);
                pm.setColor(1, 1, 1, a);
                pm.drawPixel(x, y);
            }
        }
        return pm;
    }

    /**
     * Draws brick-like noise into a tile canvas.
     *
     * @param p     canvas
     * @param base  base colour
     * @param seed  variant seed
     * @param brick true for a brick pattern
     */
    private void masonry(Pix p, int base, int seed, boolean brick) {
        for (int y = 0; y < T; y++) {
            for (int x = 0; x < T; x++) {
                float n = Pix.fbm(x, y, 8, T, seed);
                int row = y / 6;
                int off = brick ? (row % 2) * 6 : 0;
                boolean mortar = brick && (y % 6 == 5 || (x + off) % 12 == 11);
                float f = 0.82f + n * 0.4f;
                if (mortar) {
                    f = 0.6f;
                }
                if (brick && !mortar && (y % 6 == 0)) {
                    f += 0.1f;
                }
                p.set(x, y, Pix.mul(Pix.rgb(base), f) | 0xFF000000);
            }
        }
    }

    /**
     * Draws all tile textures of one district.
     *
     * @param th district
     */
    private void tiles(Theme th) {
        int neon = Pix.rgb(colorInt(th.neon));
        int edge = Pix.rgb(th.edge);
        for (int v = 0; v < VARIANTS; v++) {
            String sfx = "_" + th.name() + "_" + v;
            Pix wall = new Pix(T, T);
            masonry(wall, th.brick, v * 11 + 3, true);
            if (v == 1 || v == 3) {
                boolean lit = v == 1;
                wall.rect(6, 5, 12, 13, 0xFF14162e);
                wall.rect(7, 6, 10, 11, lit ? 0xFFffc870 : 0xFF1c2348);
                if (lit) {
                    wall.rect(7, 6, 10, 3, 0xFFffe2a0);
                    wall.rect(12, 6, 1, 11, 0xFF14162e);
                    wall.rect(7, 11, 10, 1, 0xFF14162e);
                    wall.rect(8, 13, 3, 4, 0xFFd89848);
                } else {
                    for (int yy = 7; yy < 17; yy += 2) {
                        wall.rect(7, yy, 10, 1, Pix.mul(neon, 0.35f));
                    }
                }
                wall.rect(5, 18, 14, 2, Pix.mul(Pix.rgb(th.edge), 0.8f));
            } else if (v == 2) {
                wall.rect(7, 8, 9, 6, 0xFF14162e);
                for (int xx = 8; xx < 15; xx += 2) {
                    wall.rect(xx, 9, 1, 4, Pix.mul(neon, 0.6f));
                }
            }
            put("wall" + sfx, wall);

            Pix cap = new Pix(T, T);
            masonry(cap, th.brick, v * 11 + 5, true);
            cap.rect(0, 0, T, 5, Pix.mul(edge, 0.95f));
            cap.rect(0, 0, T, 2, Pix.mix(edge, 0xFFFFFFFF, 0.25f));
            cap.rect(0, 5, T, 1, Pix.mul(edge, 0.45f));
            for (int x = v; x < T; x += 5) {
                cap.set(x, 2, Pix.mul(edge, 1.25f));
            }
            put("cap" + sfx, cap);

            Pix steel = steelPlate(T, v, false);
            put("steel" + sfx, steel);
            Pix steelcap = steelPlate(T, v, true);
            put("steelcap" + sfx, steelcap);

            Pix border = new Pix(T, T);
            masonry(border, 0x11132e, v * 5 + 9, false);
            border.rect(0, 0, T, 1, 0xFF1d2150);
            for (int x = 0; x < T; x += 6) {
                border.line(x, 0, x + 6, T, 1, 0xFF191c42);
            }
            put("border" + sfx, border);

            Pix escape = new Pix(T, T);
            escape.rect(0, 0, T, 3, 0xFF9aa5d6);
            escape.rect(0, 3, T, 1, 0xFF2a3256);
            for (int x = 2; x < T; x += 5) {
                escape.rect(x, 4, 1, 4, 0xFF5a6496);
            }
            escape.rect(0, 8, T, 1, 0xFF2a3256);
            put("escape" + sfx, escape.outline(0));

            Pix grate = new Pix(T, T);
            grate.rect(0, 0, T, T, 0xFF14162e);
            for (int x = 1; x < T; x += 4) {
                grate.rect(x, 0, 2, T, 0xFF6a73a8);
            }
            for (int y = 2; y < T; y += 6) {
                grate.rect(0, y, T, 1, 0xFF8a93c4);
            }
            put("grate" + sfx, grate);

            Pix bar = new Pix(T, T);
            masonry(bar, 0x6a3a22, v * 3 + 2, false);
            for (int i = 0; i < 3; i++) {
                bar.rect(0, 3 + i * 8, T, 3, 0xFF8a5030);
                bar.rect(0, 3 + i * 8, T, 1, 0xFFb06a3a);
            }
            bar.rect(2, 0, 3, T, 0xFF4a2814);
            bar.rect(T - 5, 0, 3, T, 0xFF4a2814);
            bar.line(0, 0, T, T, 2, 0xFFff6a2a);
            bar.line(T, 0, 0, T, 1, 0xFFffa04a);
            put("barricade" + sfx, bar.outline(0));

            Pix gate = new Pix(T, T);
            masonry(gate, 0x2a1a3a, v * 3 + 4, false);
            gate.rect(0, 0, T, T, Pix.mul(neon, 0.18f));
            for (int x = 2; x < T; x += 6) {
                gate.rect(x, 0, 2, T, Pix.mul(neon, 0.9f));
            }
            gate.rect(0, 10, T, 3, Pix.mul(neon, 0.6f));
            put("gate" + sfx, gate);
            Pix gateOpen = new Pix(T, T);
            gateOpen.rect(0, 0, 3, T, Pix.mul(neon, 0.5f));
            gateOpen.rect(T - 3, 0, 3, T, Pix.mul(neon, 0.5f));
            put("gate_open" + sfx, gateOpen);
        }
    }

    /**
     * Converts a libGDX colour to 0xRRGGBB.
     *
     * @param c colour
     * @return packed rgb
     */
    private static int colorInt(com.badlogic.gdx.graphics.Color c) {
        return ((int) (c.r * 255) << 16) | ((int) (c.g * 255) << 8) | (int) (c.b * 255);
    }

    /**
     * Draws props that depend on the district: traps, sources, canisters and rooftop decorations.
     *
     * @param th district
     */
    private void props(Theme th) {
        int neon = Pix.rgb(colorInt(th.neon));
        String n = "_" + th.name();
        Pix glass = new Pix(T, T);
        for (int i = 0; i < 5; i++) {
            int bx = 2 + i * 4;
            int h = 7 + (i * 5) % 6;
            glass.poly(new float[] {bx, T, bx + 2, T - h, bx + 4, T}, (x, y, nx, ny) -> ny < -0.2f ? 0xFFe8f6ff : 0xFF7ac8e8);
        }
        glass.rect(0, T - 2, T, 2, 0xFF3a5a7a);
        put("trap" + n, glass.outline(INK));

        Pix door = new Pix(T, 2 * T);
        door.rect(1, 1, T - 2, 2 * T - 1, 0xFF14162e);
        door.rect(1, 1, T - 2, 2, Pix.mul(neon, 0.8f));
        door.rect(1, 1, 2, 2 * T - 1, Pix.mul(neon, 0.8f));
        door.rect(T - 3, 1, 2, 2 * T - 1, Pix.mul(neon, 0.8f));
        door.rect(5, 6, T - 10, 2 * T - 6, 0xFF2a1a3a);
        door.rect(T - 9, 28, 3, 3, 0xFFff3d5a);
        put("door_closed" + n, door.outline(INK));
        Pix open = new Pix(T, 2 * T);
        open.rect(1, 1, T - 2, 2 * T - 1, Pix.mul(neon, 0.25f));
        open.rect(1, 1, T - 2, 2, neon);
        open.rect(1, 1, 2, 2 * T - 1, neon);
        open.rect(T - 3, 1, 2, 2 * T - 1, neon);
        open.rect(5, 6, T - 10, 2 * T - 6, Pix.mix(neon, 0xFFFFFFFF, 0.55f));
        open.rect(T - 9, 28, 3, 3, 0xFF3dff8a);
        put("door_open" + n, open.outline(INK));

        for (int k = 0; k < DECOR_KINDS; k++) {
            Pix d = new Pix(T, 2 * T);
            if (k == 0) {
                d.rect(11, 8, 2, 40, 0xFF4a5290);
                d.rect(4, 14, 16, 2, 0xFF4a5290);
                d.rect(6, 22, 12, 2, 0xFF4a5290);
                d.set(12, 6, neon);
                d.set(12, 7, neon);
            } else if (k == 1) {
                d.rect(3, 22, 18, 24, 0xFF3a4268);
                d.rect(3, 22, 18, 3, 0xFF6a73a8);
                d.rect(5, 46, 2, 2, 0xFF2a3256);
                d.rect(17, 46, 2, 2, 0xFF2a3256);
                d.rect(3, 30, 18, 1, 0xFF1c2240);
                d.rect(3, 38, 18, 1, 0xFF1c2240);
            } else if (k == 2) {
                d.rect(2, 20, 20, 12, Pix.mul(neon, 0.35f));
                d.rect(2, 20, 20, 1, neon);
                d.rect(2, 31, 20, 1, neon);
                d.rect(2, 20, 1, 12, neon);
                d.rect(21, 20, 1, 12, neon);
                d.rect(5, 24, 14, 2, neon);
                d.rect(5, 28, 8, 2, Pix.mul(neon, 0.8f));
                d.rect(4, 32, 2, 16, 0xFF2a3256);
                d.rect(18, 32, 2, 16, 0xFF2a3256);
            } else {
                d.rect(8, 28, 8, 20, 0xFF4a5290);
                d.ellipse(12, 26, 9, 6, 0xFF6a73a8);
                d.rect(6, 36, 12, 1, 0xFF2a3256);
                d.rect(6, 42, 12, 1, 0xFF2a3256);
            }
            put("decor" + n + "_" + k, d.outline(INK));
        }
    }

    /**
     * Draws the enemies of a district, tinted with its neon colour.
     *
     * @param th district
     */
    private void enemies(Theme th) {
        int neon = Pix.rgb(colorInt(th.neon));
        String n = "_" + th.name();
        Pix[] sweeper = new Pix[2];
        Pix[] warden = new Pix[2];
        Pix[] hopper = new Pix[2];
        Pix[] drone = new Pix[2];
        for (int f = 0; f < 2; f++) {
            Pix s = new Pix(16, 14);
            s.rect(1, 5, 14, 7, 0xFF5a6496);
            s.rect(1, 5, 14, 2, 0xFF8a93c4);
            s.rect(11, 2, 3, 3, neon);
            s.rect(12, 7, 3, 2, 0xFFff3d5a);
            s.ellipse(4 + f, 12, 2.5f, 2, 0xFF1c2240);
            s.ellipse(11 - f, 12, 2.5f, 2, 0xFF1c2240);
            s.rect(0, 11, 3, 2, 0xFFffd86a);
            sweeper[f] = s.outline(INK);

            Pix w = new Pix(16, 22);
            w.rect(4, 7, 8, 9, 0xFF3a4268);
            w.rect(4, 7, 8, 2, 0xFF6a73a8);
            w.ellipse(8, 5, 4, 4, 0xFF4a5290);
            w.rect(8, 4, 5, 2, 0xFFff3d5a);
            w.rect(5 + f, 16, 3, 5, 0xFF2a3256);
            w.rect(9 - f, 16, 3, 5, 0xFF2a3256);
            w.rect(12, 8, 3, 2, 0xFF6a73a8);
            w.rect(13, 10, 1, 8, neon);
            warden[f] = w.outline(INK);

            Pix h = new Pix(16, 16);
            h.ellipse(8, 7 - f, 6, 5, 0xFF5a6496);
            h.rect(4, 4 - f, 8, 2, 0xFF8a93c4);
            h.rect(9, 5 - f, 3, 2, 0xFFff3d5a);
            for (int i = 0; i < 4; i++) {
                int yy = 12 + (i % 2);
                h.rect(5 + (i % 2) * 5 - (f == 1 ? 1 : 0), yy - f * 2, 2, 2 + f * 2, 0xFFb6bfe6);
            }
            h.rect(5, 13 + f, 6, 2, 0xFF2a3256);
            hopper[f] = h.outline(INK);

            Pix d = new Pix(18, 14);
            d.ellipse(9, 6, 8, 4, 0xFF4a5290);
            d.ellipse(9, 4, 8, 2, 0xFF8a93c4);
            d.ellipse(9, 7, 3, 3, f == 0 ? 0xFFff3d5a : 0xFFffb0b8);
            d.rect(1, 1 + f, 3, 2, neon);
            d.rect(14, 1 + f, 3, 2, neon);
            d.rect(8, 10, 2, 3, neon);
            drone[f] = d.outline(INK);
        }
        putFrames("sweeper" + n, sweeper);
        putFrames("warden" + n, warden);
        putFrames("hopper" + n, hopper);
        putFrames("drone" + n, drone);
    }

    /** Draws the five bosses, their arena props and their projectiles (see {@link BossArt}). */
    private void bosses() {
        put("boss_blackout", BossArt.blackout(false));
        put("boss_blackout_hurt", BossArt.blackout(true));
        put("boss_overload", BossArt.overload(0));
        put("boss_overload_slam", BossArt.overload(1));
        put("boss_overload_hurt", BossArt.overload(2));
        put("boss_undertow", BossArt.undertow());
        put("boss_undertow_wave", BossArt.undertowWave());
        put("boss_anchor", BossArt.anchor(false));
        put("boss_anchor_hit", BossArt.anchor(true));
        put("boss_conductor", BossArt.conductor(false));
        put("boss_conductor_hurt", BossArt.conductor(true));
        put("lamppost", BossArt.lampPost(false));
        put("lamppost_lit", BossArt.lampPost(true));
        put("bigscreen", BossArt.bigScreen(false));
        put("bigscreen_anchor", BossArt.bigScreen(true));
        put("shot_shadow", BossArt.orb(0xb08aff, 0x2a1050));
        put("shot_water", BossArt.orb(0xc8f4ff, 0x1a6a9a));
        put("shot_fire", BossArt.orb(0xffe08a, 0xe04a1a));
        put("shot_static", BossArt.orb(0xffc8f0, 0xa0208a));
        put("shot_ice", BossArt.orb(0xffffff, 0x6ab8e0));
        put("shot_steel", BossArt.steelBolt());
        put("shot_flame", BossArt.floorWave(false));
        put("shot_ice_wave", BossArt.floorWave(true));
    }

    /** Draws the characters only seen in the story: Rook, citizens and glass shards. */
    private void story() {
        putFrames("rook", rookPose(0, false), rookPose(1, false));
        putFrames("rook_lit", rookPose(0, true), rookPose(1, true));
        Pix citizen = new Pix(10, 20);
        citizen.ellipse(5, 4, 3.2f, 3.5f, 0xFF161a3c);
        citizen.rect(2, 7, 6, 8, 0xFF161a3c);
        citizen.rect(2, 15, 2, 5, 0xFF161a3c);
        citizen.rect(6, 15, 2, 5, 0xFF161a3c);
        citizen.rect(8, 8, 2, 4, 0xFF161a3c);
        put("citizen", citizen);
        Pix shard = new Pix(6, 6);
        shard.poly(new float[] {0, 6, 3, 0, 6, 5}, 0xFFbfeaff);
        shard.set(3, 2, 0xFFffffff);
        put("shard", shard);
    }

    /**
     * Draws Rook: taller than Wren, no hood, spiky hair, orange scarf.
     *
     * @param bob breathing offset
     * @param lit true if his hand is burning
     * @return canvas 16x24 facing right
     */
    private Pix rookPose(int bob, boolean lit) {
        Pix p = new Pix(16, 24);
        int jacket = 0xFF6a3a5a;
        p.rect(5, 18, 3, 6, 0xFF1c2040);
        p.rect(9, 18, 3, 6, 0xFF14162e);
        p.rect(4, 9 + bob, 9, 10 - bob, jacket);
        p.rect(4, 9 + bob, 9, 2, 0xFFff6a2a);
        p.ellipse(8.5f, 5 + bob, 4, 4.3f, 0xFF7a5a48);
        p.rect(4, 0 + bob, 9, 3, 0xFF1c1c2a);
        p.set(5, 0 + bob, 0);
        p.set(8, 0 + bob, 0);
        p.set(11, 0 + bob, 0);
        p.rect(4, 3 + bob, 2, 3, 0xFF1c1c2a);
        p.rect(10, 5 + bob, 1, 2, 0xFF1c1c2a);
        p.rect(12, 9 + bob, 3, 2, jacket);
        p.rect(13, 7 + bob, 2, 3, 0xFF7a5a48);
        if (lit) {
            p.ellipse(14, 4 + bob, 2.2f, 3.2f, 0xFFff6a2a);
            p.ellipse(14, 5 + bob, 1.2f, 1.8f, 0xFFffd86a);
        }
        return p.outline(INK);
    }

    /** Draws Wren in all her poses: hooded, dark hair, ember hand. */
    private void wren() {
        putFrames("wren_idle", wrenPose(0, 0, 0xFFff6a2a), wrenPose(0, 1, 0xFFffd86a));
        putFrames("wren_run", wrenPose(1, 0, 0xFFff6a2a), wrenPose(2, 0, 0xFFff6a2a), wrenPose(3, 0, 0xFFff6a2a),
                wrenPose(4, 0, 0xFFff6a2a));
        putFrames("wren_jump", wrenPose(5, 0, 0xFFff6a2a));
        putFrames("wren_fall", wrenPose(6, 0, 0xFFff6a2a));
        putFrames("wren_dash", wrenPose(7, 0, 0xFFffd86a));
        putFrames("wren_drain", wrenPose(8, 0, 0xFFffd86a), wrenPose(8, 1, 0xFFff6a2a));
        putFrames("wren_cling", wrenPose(9, 0, 0xFF3df2ff), wrenPose(9, 1, 0xFFb8fbff));
        putFrames("wren_hang", wrenPose(10, 0, 0xFF3df2ff), wrenPose(10, 1, 0xFFb8fbff));
    }

    /**
     * Draws one Wren pose.
     *
     * @param pose 0 idle, 1-4 run phases, 5 jump, 6 fall, 7 dash, 8 drain, 9 cling to a wall, 10 hang from a ceiling
     * @param bob  idle breathing offset, or the swing phase for clinging
     * @param glow colour of the ember in her hand
     * @return the canvas (16x22, facing right)
     */
    private Pix wrenPose(int pose, int bob, int glow) {
        Pix p = new Pix(16, 22);
        int hood = 0xFF4a5fb0;
        int hoodLit = 0xFF7a90e8;
        int skin = 0xFF7a5a48;
        int hair = 0xFF1c1c2a;
        int by = bob;
        int legA = 0;
        int legB = 0;
        if (pose >= 1 && pose <= 4) {
            int[] sa = {0, 2, 0, -2};
            legA = sa[pose - 1];
            legB = -legA;
            by = (pose % 2 == 0) ? 1 : 0;
        }
        if (pose == 10) {
            legA = bob == 0 ? 1 : -1;
            legB = -legA;
        }
        if (pose >= 9) {
            by = pose == 10 ? 1 : 0;
        }
        int tuck = pose == 5 || pose == 9 ? 2 : 0;
        p.rect(5 + legA, 16 + tuck, 3, 5 - tuck, 0xFF1c2040);
        p.rect(8 + legB, 16 + tuck, 3, 5 - tuck, 0xFF14162e);
        p.rect(4 + legA, 20 - tuck / 2, 4, 2, 0xFF3a3a5a);
        p.rect(8 + legB, 20 - tuck / 2, 4, 2, 0xFF3a3a5a);
        p.rect(4, 8 + by, 8, 9, hood);
        p.rect(4, 8 + by, 8, 2, hoodLit);
        p.rect(4, 15 + by, 8, 1, 0xFF1c2040);
        p.rect(2, 10 + by, 3, 6, hair);
        p.ellipse(8, 5 + by, 5, 5, hood);
        p.ellipse(9.5f, 6 + by, 3, 3.3f, skin);
        p.rect(10, 5 + by, 1, 2, 0xFF1c1c2a);
        p.rect(5, 2 + by, 6, 2, hoodLit);
        int handY = pose == 8 ? 6 : (pose == 7 ? 11 : 10);
        int handX = pose == 8 ? 12 : 11;
        if (pose == 9) {
            handY = 4 + bob;
            handX = 12;
            p.rect(11, 12 - bob, 3, 2, hood);
            p.rect(13, 11 - bob, 2, 3, glow);
        } else if (pose == 10) {
            p.rect(4, 0, 2, 9, hood);
            p.rect(3, -1 + 1, 3, 2, glow);
            handY = 1;
            handX = 10;
            p.rect(handX, handY, 2, 8, hood);
            p.rect(handX - 1, 0, 3, 2, glow);
            p.set(handX, 0, 0xFFffffff);
            return p.outline(INK);
        }
        p.rect(handX - 1, handY + by, 4, 2, hood);
        p.rect(handX + 2, handY - 1 + by, 3, 3, glow);
        p.set(handX + 3, handY - 2 + by, 0xFFffffff);
        if (pose == 7) {
            p.rect(0, 9, 3, 1, 0xFFff6a2a);
            p.rect(0, 13, 4, 1, 0xFFff6a2a);
        }
        return p.outline(INK);
    }

    /** Draws the Static sources (screen, dish, server rack) and the laser emitter. */
    private void statics() {
        int pink = 0xFFff3dc8;
        for (int live = 0; live < 2; live++) {
            Pix sc = new Pix(32, 28);
            sc.rect(0, 0, 32, 22, 0xFF2a3050);
            sc.rect(2, 2, 28, 18, live == 1 ? 0xFF3a0f38 : 0xFF0c0e1c);
            if (live == 1) {
                for (int y = 3; y < 20; y += 2) {
                    sc.rect(2, y, 28, 1, 0xFF4a1448);
                }
                sc.rect(7, 6, 18, 3, pink);
                sc.rect(14, 6, 4, 10, pink);
                sc.rect(5, 15, 22, 2, 0xFFffb8ee);
                sc.set(4, 3, 0xFFffffff);
            }
            sc.rect(14, 22, 4, 4, 0xFF2a3050);
            sc.rect(9, 26, 14, 2, 0xFF3a4268);
            put(live == 1 ? "source_screen" : "source_screen_out", sc.outline(INK));

            Pix dish = new Pix(32, 44);
            dish.ellipse(16, 12, 14, 10, 0xFF8a96c8);
            dish.ellipse(17, 13, 11, 7, 0xFF5a6496);
            dish.line(16, 12, 26, 4, 1, 0xFF3a4268);
            dish.rect(25, 2, 3, 3, live == 1 ? pink : 0xFF3a4268);
            dish.rect(14, 20, 4, 18, 0xFF3a4268);
            dish.rect(8, 38, 16, 6, 0xFF2a3256);
            dish.rect(8, 38, 16, 1, 0xFF5a6496);
            if (live == 1) {
                dish.set(26, 1, 0xFFffffff);
                dish.rect(11, 40, 2, 2, pink);
            }
            put(live == 1 ? "source_dish" : "source_dish_out", dish.outline(INK));

            Pix rack = new Pix(20, 40);
            rack.rect(0, 0, 20, 40, 0xFF1c2038);
            rack.rect(0, 0, 20, 2, 0xFF3a4268);
            for (int y = 4; y < 38; y += 5) {
                rack.rect(2, y, 16, 4, 0xFF2a3050);
                rack.rect(3, y + 1, 8, 1, 0xFF121528);
                if (live == 1) {
                    rack.set(14, y + 1, (y / 5) % 2 == 0 ? pink : 0xFF3dff8a);
                    rack.set(16, y + 2, (y / 5) % 3 == 0 ? 0xFF3df2ff : pink);
                }
            }
            put(live == 1 ? "source_rack" : "source_rack_out", rack.outline(INK));
        }
        Pix emitter = new Pix(18, 8);
        emitter.rect(0, 0, 18, 8, 0xFF2a3050);
        emitter.rect(0, 0, 18, 1, 0xFF5a6496);
        emitter.rect(6, 5, 6, 3, 0xFFff3d5a);
        emitter.set(8, 6, 0xFFffffff);
        put("laser_emitter", emitter.outline(INK));
    }

    /** Draws water, ice and the Frost sources (tank and burst pipe). */
    private void frost() {
        Pix water = new Pix(24, 24);
        water.rect(0, 0, 24, 24, 0xFF1a4a7a);
        for (int y = 0; y < 24; y += 6) {
            water.rect((y * 7) % 18, y + 2, 6, 1, 0xFF235a8e);
        }
        put("water", water);
        Pix[] waves = new Pix[4];
        for (int f = 0; f < 4; f++) {
            Pix w = new Pix(24, 8);
            w.rect(0, 3, 24, 5, 0xFF2a6aa6);
            for (int x = 0; x < 24; x++) {
                int crest = (int) Math.round(1.5 + 1.5 * Math.sin((x + f * 3) * Math.PI / 6));
                w.rect(x, crest, 1, 3 - crest + 1, 0xFF4aa0d8);
                w.set(x, crest, 0xFFb8ecff);
            }
            waves[f] = w;
        }
        putFrames("water_top", waves);
        Pix ice = new Pix(24, 24);
        ice.rect(0, 0, 24, 24, 0xFF8ad0f0);
        ice.line(2, 20, 10, 4, 1, 0xFFc8f0ff);
        ice.line(14, 22, 20, 10, 1, 0xFFc8f0ff);
        ice.rect(0, 23, 24, 1, 0xFF5a9ac0);
        ice.rect(23, 0, 1, 24, 0xFF5a9ac0);
        put("ice", ice);
        Pix iceTop = new Pix(24, 24);
        System.arraycopy(ice.p, 0, iceTop.p, 0, ice.p.length);
        iceTop.rect(0, 0, 24, 3, 0xFFeafaff);
        iceTop.rect(0, 3, 24, 1, 0xFF5a9ac0);
        iceTop.set(4, 1, 0xFFffffff);
        iceTop.set(16, 1, 0xFFffffff);
        put("ice_top", iceTop);
        Pix shot = new Pix(8, 8);
        shot.rect(3, 0, 2, 8, 0xFFc8f0ff);
        shot.rect(0, 3, 8, 2, 0xFFc8f0ff);
        shot.rect(2, 2, 4, 4, 0xFF9ae8ff);
        shot.set(3, 3, 0xFFffffff);
        put("iceshot", shot.outline(INK));
        for (int full = 0; full < 2; full++) {
            Pix tank = new Pix(36, 60);
            tank.rect(4, 8, 28, 46, 0xFF3a4870);
            tank.ellipse(18, 9, 14, 4, 0xFF5a6a9c);
            tank.rect(4, 52, 28, 2, 0xFF2a3256);
            for (int x = 6; x < 32; x += 6) {
                tank.rect(x, 10, 1, 42, 0xFF2e3a60);
            }
            tank.rect(6, 54, 3, 6, 0xFF2a3256);
            tank.rect(27, 54, 3, 6, 0xFF2a3256);
            tank.rect(14, 18, 8, 32, 0xFF101830);
            int level = full == 1 ? 22 : 44;
            tank.rect(15, level, 6, 49 - level, 0xFF3aa8e0);
            if (full == 1) {
                tank.rect(15, level, 6, 1, 0xFFb8ecff);
            }
            tank.rect(9, 26, 2, 2, 0xFF9ae8ff);
            put(full == 1 ? "source_tank" : "source_tank_out", tank.outline(INK));
            Pix pipe = new Pix(20, 28);
            pipe.rect(0, 8, 20, 6, 0xFF4a5478);
            pipe.rect(0, 8, 20, 1, 0xFF7a8ac0);
            pipe.rect(6, 14, 8, 14, 0xFF4a5478);
            pipe.rect(4, 6, 3, 10, 0xFF2a3256);
            pipe.rect(13, 6, 3, 10, 0xFF2a3256);
            if (full == 1) {
                pipe.rect(8, 0, 4, 8, 0xFF9ae8ff);
                pipe.set(9, 1, 0xFFffffff);
                pipe.rect(7, 3, 1, 3, 0xFF4aa0d8);
                pipe.rect(12, 2, 1, 3, 0xFF4aa0d8);
            }
            put(full == 1 ? "source_pipe" : "source_pipe_out", pipe.outline(INK));
        }
    }

    /**
     * Draws a riveted magnetic steel plate: brushed metal with a cyan strip, so players learn that cyan steel holds Magnet.
     *
     * @param t       tile size in art pixels
     * @param variant variation index
     * @param cap     true for the top tile of a stack (with a bright lip)
     * @return the canvas
     */
    private Pix steelPlate(int t, int variant, boolean cap) {
        Pix p = new Pix(t, t);
        p.rect(0, 0, t, t, 0xFF3c4a74);
        for (int y = 1; y < t; y += 3) {
            p.rect(0, y, t, 1, (y + variant) % 2 == 0 ? 0xFF43527e : 0xFF36436a);
        }
        p.rect(0, 0, t, 1, 0xFF7a8ac0);
        p.rect(0, 0, 1, t, 0xFF5a6a9c);
        p.rect(t - 1, 0, 1, t, 0xFF1c2240);
        p.rect(0, t - 1, t, 1, 0xFF1c2240);
        int[][] rivets = {{3, 3}, {t - 4, 3}, {3, t - 4}, {t - 4, t - 4}};
        for (int[] r : rivets) {
            p.set(r[0], r[1], 0xFFd0d8f4);
            p.set(r[0] + 1, r[1] + 1, 0xFF1c2240);
        }
        int sy = t / 2 - 1;
        p.rect(2, sy, t - 4, 2, 0xFF1a6f86);
        p.rect(3, sy, t - 6, 1, 0xFF3df2ff);
        if (cap) {
            p.rect(0, 0, t, 3, 0xFFb0bce8);
            p.rect(0, 3, t, 1, 0xFF1c2240);
        }
        return p;
    }

    /**
     * Draws the sprites shared by all districts: fire sources, pickups, canisters and crates.
     */
    private void shared() {
        Pix chim = new Pix(24, 48);
        chim.rect(4, 8, 16, 40, 0xFF4a3a4a);
        for (int y = 8; y < 48; y += 5) {
            chim.rect(4, y, 16, 1, 0xFF2a2030);
            chim.rect(10 + (y / 5 % 2) * 4, y + 1, 1, 4, 0xFF2a2030);
        }
        chim.rect(2, 4, 20, 5, 0xFF6a5a6a);
        chim.rect(2, 4, 20, 1, 0xFF8a7a8a);
        Pix out = new Pix(24, 48);
        System.arraycopy(chim.p, 0, out.p, 0, chim.p.length);
        put("source_chimney_out", out.outline(INK));
        chim.rect(5, 5, 14, 2, 0xFFffd86a);
        put("source_chimney", chim.outline(INK));

        Pix barrel = new Pix(20, 22);
        barrel.rect(2, 4, 16, 18, 0xFF5a4030);
        barrel.rect(2, 9, 16, 2, 0xFF2a2030);
        barrel.rect(2, 16, 16, 2, 0xFF2a2030);
        barrel.rect(2, 4, 16, 2, 0xFF7a5a40);
        Pix barrelOut = new Pix(20, 22);
        System.arraycopy(barrel.p, 0, barrelOut.p, 0, barrel.p.length);
        put("source_barrel_out", barrelOut.outline(INK));
        barrel.rect(5, 2, 10, 3, 0xFFff6a2a);
        barrel.rect(7, 1, 6, 2, 0xFFffd86a);
        put("source_barrel", barrel.outline(INK));

        Pix lamp = new Pix(14, 48);
        lamp.rect(6, 12, 2, 36, 0xFF3a4268);
        lamp.rect(3, 46, 8, 2, 0xFF3a4268);
        lamp.rect(3, 5, 8, 8, 0xFF2a3256);
        Pix lampOut = new Pix(14, 48);
        System.arraycopy(lamp.p, 0, lampOut.p, 0, lamp.p.length);
        put("source_lamp_out", lampOut.outline(INK));
        lamp.rect(4, 6, 6, 6, 0xFFffd86a);
        lamp.rect(5, 7, 4, 4, 0xFFfff2b0);
        put("source_lamp", lamp.outline(INK));

        for (int lit = 0; lit < 2; lit++) {
            Pix py = new Pix(22, 72);
            int steel = 0xFF4a5478;
            int dark = 0xFF2a3050;
            for (int y = 10; y < 72; y++) {
                int spread = 2 + (y - 10) * 7 / 62;
                py.rect(10 - spread, y, 2, 1, steel);
                py.rect(10 + spread, y, 2, 1, steel);
                if ((y - 10) % 9 == 0) {
                    py.rect(10 - spread, y, spread * 2 + 2, 1, dark);
                }
                if ((y - 10) % 9 < 9 && (y / 3) % 3 == 0) {
                    int k = ((y - 10) % 9) * spread / 5;
                    py.set(Math.min(11 + spread, 10 - spread + k), y, dark);
                }
            }
            py.rect(2, 10, 18, 2, steel);
            py.rect(4, 18, 14, 2, steel);
            int ins = lit == 1 ? 0xFF3df2ff : 0xFF3a4268;
            for (int i : new int[] {2, 18}) {
                py.rect(i, 5, 2, 5, ins);
                py.rect(i - 1, 6, 4, 1, 0xFFc8d0f0);
                py.rect(i - 1, 8, 4, 1, 0xFFc8d0f0);
            }
            py.rect(9, 0, 4, 10, lit == 1 ? 0xFF3df2ff : 0xFF2a3256);
            py.rect(8, 2, 6, 1, 0xFFc8d0f0);
            py.rect(8, 5, 6, 1, 0xFFc8d0f0);
            if (lit == 1) {
                py.set(10, 1, 0xFFffffff);
                py.set(11, 4, 0xFFffffff);
                py.rect(15, 40, 5, 6, 0xFFffd23d);
                py.rect(17, 41, 1, 3, INK);
                py.set(17, 45, INK);
            }
            put(lit == 1 ? "source_pylon" : "source_pylon_out", py.outline(INK));

            Pix tr = new Pix(22, 24);
            tr.rect(2, 6, 18, 18, 0xFF3a4468);
            tr.rect(2, 6, 18, 2, 0xFF5a6690);
            for (int x = 4; x < 19; x += 3) {
                tr.rect(x, 10, 1, 12, 0xFF2a3050);
            }
            tr.rect(5, 1, 3, 5, 0xFF5a6690);
            tr.rect(14, 1, 3, 5, 0xFF5a6690);
            tr.rect(4, 2, 5, 1, 0xFFc8d0f0);
            tr.rect(13, 2, 5, 1, 0xFFc8d0f0);
            tr.rect(8, 12, 6, 5, lit == 1 ? 0xFFffd23d : 0xFF4a4a5a);
            tr.rect(10, 13, 1, 2, INK);
            tr.set(10, 16, INK);
            if (lit == 1) {
                tr.rect(6, 0, 1, 1, 0xFF3df2ff);
                tr.rect(15, 0, 1, 1, 0xFF3df2ff);
                tr.rect(4, 20, 14, 1, 0xFF3df2ff);
            }
            put(lit == 1 ? "source_transformer" : "source_transformer_out", tr.outline(INK));
        }

        frost();
        statics();

        put("canister_full", canister(0xFFff6a2a, true));
        put("canister_key", canister(0xFF3df2ff, true));
        put("canister_empty", canister(0xFF3a4268, false));

        Pix med = new Pix(12, 12);
        med.rect(1, 1, 10, 10, 0xFFeef1ff);
        med.rect(5, 2, 2, 8, 0xFFff3d5a);
        med.rect(2, 5, 8, 2, 0xFFff3d5a);
        put("item_med", med.outline(INK));
        Pix cell = new Pix(10, 14);
        cell.rect(1, 2, 8, 11, 0xFF3a4268);
        cell.rect(3, 0, 4, 2, 0xFF8a93c4);
        cell.rect(2, 4, 6, 7, 0xFF3df2ff);
        cell.rect(4, 5, 2, 5, 0xFFffffff);
        put("item_cell", cell.outline(INK));
        Pix boots = new Pix(14, 10);
        boots.rect(1, 1, 5, 6, 0xFFffd86a);
        boots.rect(1, 6, 12, 3, 0xFFff6a2a);
        boots.rect(9, 6, 4, 1, 0xFFffffff);
        put("item_boots", boots.outline(INK));
        Pix shield = new Pix(12, 14);
        shield.ball(6, 7, 5.5f, 6.5f, Pix.ramp(0xff3dc8, 0xff6ad8, 0xffa0e8, 0xffffff));
        shield.rect(5, 4, 2, 6, 0xFFffffff);
        put("item_shield", shield.outline(INK));

        Pix crate = new Pix(24, 24);
        crate.rect(0, 0, 24, 24, 0xFF4a5478);
        crate.rect(2, 2, 20, 20, 0xFF3a4468);
        crate.line(3, 3, 20, 20, 2, 0xFF55628c);
        crate.line(20, 3, 3, 20, 2, 0xFF55628c);
        crate.rect(0, 0, 24, 2, 0xFF8a96c8);
        crate.rect(0, 22, 24, 2, 0xFF1c2240);
        crate.rect(22, 0, 2, 24, 0xFF2a3256);
        crate.rect(0, 0, 2, 24, 0xFF6a78a8);
        for (int[] r : new int[][] {{3, 3}, {20, 3}, {3, 20}, {20, 20}}) {
            crate.set(r[0], r[1], 0xFFd0d8f4);
        }
        crate.rect(8, 10, 8, 4, 0xFF1a6f86);
        crate.rect(9, 11, 6, 2, 0xFF3df2ff);
        put("crate", crate.outline(INK));
        Pix plate = new Pix(24, 6);
        plate.rect(0, 2, 24, 4, 0xFF5a6496);
        plate.rect(4, 0, 16, 2, 0xFFffd86a);
        put("plate", plate);
        Pix plateDown = new Pix(24, 6);
        plateDown.rect(0, 4, 24, 2, 0xFF5a6496);
        plateDown.rect(4, 3, 16, 1, 0xFF3dff8a);
        put("plate_down", plateDown);

        Pix fence = new Pix(24, 84);
        for (int y = 8; y < 84; y += 4) {
            for (int x = 4; x < 20; x++) {
                if ((x + y / 4) % 4 == 0 || (x - y / 4 + 40) % 4 == 0) {
                    fence.set(x, y + (x % 2), 0xFF3a4268);
                }
            }
        }
        fence.rect(1, 6, 3, 78, 0xFF5a6496);
        fence.rect(20, 6, 3, 78, 0xFF5a6496);
        fence.rect(1, 6, 1, 78, 0xFF8a93c4);
        fence.rect(0, 80, 24, 4, 0xFF2a3256);
        for (int x = 0; x < 24; x += 4) {
            fence.ellipse(x + 2, 4, 2.2f, 2.2f, 0xFF8a93c4);
        }
        for (int y = 14; y < 80; y += 22) {
            fence.rect(0, y, 5, 3, 0xFFc8d0f0);
            fence.rect(19, y, 5, 3, 0xFFc8d0f0);
        }
        fence.rect(8, 40, 8, 7, 0xFFffd86a);
        fence.rect(11, 41, 2, 3, 0xFF14162e);
        fence.set(11, 45, 0xFF14162e);
        put("fence_off", fence.outline(INK));
        Pix fenceOn = new Pix(24, 84);
        System.arraycopy(fence.p, 0, fenceOn.p, 0, fence.p.length);
        for (int y = 10; y < 78; y += 9) {
            float jx = (y * 7) % 5;
            fenceOn.line(4, y, 9 + jx, y + 4, 1, 0xFF3df2ff);
            fenceOn.line(9 + jx, y + 4, 14, y + 1, 1, 0xFFffffff);
            fenceOn.line(14, y + 1, 20, y + 5, 1, 0xFF3df2ff);
        }
        put("fence_on", fenceOn);
        Pix vent = new Pix(24, 8);
        vent.rect(2, 3, 20, 5, 0xFF5a6496);
        vent.rect(5, 4, 14, 1, 0xFF14162e);
        vent.rect(5, 6, 14, 1, 0xFF14162e);
        put("steam_vent", vent.outline(INK));

        Pix[] flame = new Pix[4];
        for (int f = 0; f < 4; f++) {
            Pix fl = new Pix(24, 48);
            for (int i = 0; i < 3; i++) {
                float cx = 12 + (i - 1) * 4 + (f % 2 == 0 ? 1 : -1) * (i == 1 ? 1 : 0);
                float h = 28 + i * -5 + (f * 5 % 8);
                fl.ellipse(cx, 46 - h / 2, 5 - i, h / 2, (x, y, nx, ny) -> ny > 0.3f ? 0xFFffd86a : (ny > -0.3f ? 0xFFff9a2a : 0xFFff4a1a));
            }
            fl.ellipse(12, 40, 3, 6, 0xFFfff8c0);
            flame[f] = fl;
        }
        putFrames("flame", flame);
        Pix ball = new Pix(10, 10);
        ball.ellipse(5, 5, 4.5f, 4.5f, 0xFFff6a2a);
        ball.ellipse(5, 5, 3, 3, 0xFFffd86a);
        ball.ellipse(5, 5, 1.5f, 1.5f, 0xFFffffff);
        put("fireball", ball);
        Pix heart = new Pix(9, 8);
        heart.ellipse(2.5f, 2.5f, 2.6f, 2.6f, 0xFFff3d5a);
        heart.ellipse(6.5f, 2.5f, 2.6f, 2.6f, 0xFFff3d5a);
        heart.poly(new float[] {0, 3, 9, 3, 4.5f, 8}, 0xFFff3d5a);
        heart.set(2, 1, 0xFFffb0b8);
        put("heart", heart.outline(INK));
        Pix heartEmpty = new Pix(9, 8);
        heartEmpty.ellipse(2.5f, 2.5f, 2.6f, 2.6f, 0xFF3a4268);
        heartEmpty.ellipse(6.5f, 2.5f, 2.6f, 2.6f, 0xFF3a4268);
        heartEmpty.poly(new float[] {0, 3, 9, 3, 4.5f, 8}, 0xFF3a4268);
        put("heart_empty", heartEmpty.outline(INK));
    }

    /**
     * Draws a spark canister: a glass tube with a glowing spark inside.
     *
     * @param color spark colour
     * @param lit   true if the spark is still inside
     * @return canvas
     */
    private Pix canister(int color, boolean lit) {
        Pix c = new Pix(14, 24);
        c.rect(2, 3, 10, 19, 0xFF8ac8e8);
        c.rect(3, 4, 8, 17, 0xFF0f1630);
        c.rect(1, 0, 12, 4, 0xFF5a6496);
        c.rect(1, 21, 12, 3, 0xFF5a6496);
        c.rect(3, 4, 1, 15, 0xFFc8f0ff);
        if (lit) {
            c.ellipse(7, 12, 3.5f, 5.5f, color);
            c.ellipse(7, 12, 2, 3.5f, 0xFFffffff);
        }
        return c.outline(INK);
    }

    /**
     * Draws the night-sky layers of one district: a sky gradient strip, far and near skylines.
     *
     * @param th district
     */
    private void backdrop(Theme th) {
        int h = 64;
        Pixmap sky = new Pixmap(4, h, Pixmap.Format.RGBA8888);
        for (int y = 0; y < h; y++) {
            float t = y / (float) (h - 1);
            sky.setColor(th.skyTop.r + (th.skyBottom.r - th.skyTop.r) * t, th.skyTop.g + (th.skyBottom.g - th.skyTop.g) * t,
                    th.skyTop.b + (th.skyBottom.b - th.skyTop.b) * t, 1f);
            sky.fillRectangle(0, y, 4, 1);
        }
        regions.put("sky_" + th.name(), upload(sky, false));
        regions.put("bg_far_" + th.name(), upload(skyline(th, 0xFF1b2050, 0.5f, 11, 160, 90, true).toPixmap(2), true));
        regions.put("bg_near_" + th.name(), upload(skyline(th, 0xFF232b62, 0.7f, 29, 120, 70, false).toPixmap(2), true));
        Pix mid = skyline(th, 0xFF161a3e, 0.9f, 47, 200, 110, false);
        signs(mid, th, 47);
        regions.put("bg_mid_" + th.name(), upload(mid.toPixmap(2), true));
    }

    /**
     * Draws a tileable skyline strip with lit windows.
     *
     * @param th    district
     * @param base  silhouette colour
     * @param lamp  window density
     * @param seed  random seed
     * @param width native width (the strip tiles at this width)
     * @param max   tallest building
     * @param stars true to scatter stars above the buildings
     * @return canvas
     */
    private Pix skyline(Theme th, int base, float lamp, int seed, int width, int max, boolean stars) {
        int hh = 120;
        Pix p = new Pix(width * 2, hh);
        int w = width * 2;
        int neon = Pix.rgb(colorInt(th.neon));
        if (stars) {
            for (int i = 0; i < 46; i++) {
                int sx = (int) (Pix.hash(i, 1, seed) * w);
                int sy = (int) (Pix.hash(i, 2, seed) * 56);
                p.set(sx, sy, Pix.hash(i, 3, seed) > 0.8f ? 0xFFffffff : 0xFF8a93c4);
            }
            p.ellipse(w * 0.72f, 24, 9, 9, 0xFFe8e4ff);
            p.ellipse(w * 0.72f + 3, 22, 7, 7, 0xFFc8c4f0);
        }
        int x = 0;
        int i = 0;
        while (x < w) {
            int bw = 14 + (int) (Pix.hash(i, 5, seed) * 18);
            if (x + bw > w || w - (x + bw) < 12) {
                bw = w - x;
            }
            int bh = 24 + (int) (Pix.hash(i, 7, seed) * (max - 24));
            p.rect(x, hh - bh, bw, bh, base);
            p.rect(x, hh - bh, bw, 1, Pix.mul(base, 1.5f) | 0xFF000000);
            if (Pix.hash(i, 9, seed) > 0.55f) {
                p.rect(x + bw / 2, hh - bh - 8, 1, 8, base);
                p.set(x + bw / 2, hh - bh - 9, 0xFFff3d5a);
            }
            for (int wy = hh - bh + 4; wy < hh - 4; wy += 6) {
                for (int wx = x + 3; wx < x + bw - 3; wx += 5) {
                    float r = Pix.hash(wx, wy, seed + 3);
                    if (r < lamp * 0.45f) {
                        int c = r < lamp * 0.12f ? neon : (r < lamp * 0.3f ? 0xFFffd86a : 0xFFb0a070);
                        p.rect(wx, wy, 2, 3, Pix.mul(c, 0.8f) | 0xFF000000);
                    }
                }
            }
            x += bw;
            i++;
        }
        return p;
    }

    /**
     * Hangs glowing neon signs and water tanks on a skyline strip.
     *
     * @param p    the strip
     * @param th   district
     * @param seed random seed
     */
    private void signs(Pix p, Theme th, int seed) {
        int[] colors = {Pix.rgb(colorInt(th.neon)), 0xFFff3dc8, 0xFFff6a2a, 0xFF3df2ff};
        for (int i = 0; i < 7; i++) {
            int sx = 20 + (int) (Pix.hash(i, 11, seed) * (p.w - 50));
            int sy = 30 + (int) (Pix.hash(i, 13, seed) * 40);
            int c = colors[i % colors.length];
            if (i % 2 == 0) {
                p.rect(sx, sy, 6, 22, 0xFF0e1030);
                p.rect(sx, sy, 6, 1, c);
                p.rect(sx, sy + 21, 6, 1, c);
                p.rect(sx, sy, 1, 22, c);
                p.rect(sx + 5, sy, 1, 22, c);
                for (int k = 0; k < 4; k++) {
                    p.rect(sx + 2, sy + 3 + k * 5, 2, 3, Pix.mix(c, 0xFFFFFFFF, 0.3f));
                }
            } else {
                p.rect(sx, sy, 18, 7, 0xFF0e1030);
                p.rect(sx, sy, 18, 1, c);
                p.rect(sx, sy + 6, 18, 1, c);
                p.rect(sx + 2, sy + 3, 14, 1, Pix.mix(c, 0xFFFFFFFF, 0.3f));
            }
        }
        for (int i = 0; i < 3; i++) {
            int tx = 30 + (int) (Pix.hash(i, 17, seed) * (p.w - 60));
            int ground = p.h - 1;
            while (ground > 0 && p.get(tx, ground - 1) != 0) {
                ground--;
            }
            p.rect(tx - 6, ground - 12, 12, 9, 0xFF1e2350);
            p.rect(tx - 6, ground - 12, 12, 1, 0xFF2e3570);
            p.rect(tx - 5, ground - 3, 1, 3, 0xFF1e2350);
            p.rect(tx + 4, ground - 3, 1, 3, 0xFF1e2350);
        }
    }

    /** Draws the nine-patch panels and buttons used by the menus. */
    private void skin() {
        regions.put("panel9", ninePatch(0xE6101438, 0xFF3df2ff, 0xFF1a2060));
        regions.put("button9_up", ninePatch(0xFF1a2060, 0xFF3a4aa0, 0xFF12163e));
        regions.put("button9_over", ninePatch(0xFF2a3490, 0xFF3df2ff, 0xFF1a2060));
        regions.put("button9_down", ninePatch(0xFF0f1440, 0xFFff6a2a, 0xFF0a0d26));
        regions.put("button9_dis", ninePatch(0xFF141830, 0xFF2a3256, 0xFF0f1228));
    }

    /**
     * Draws a small bordered rectangle that scales as a nine-patch.
     *
     * @param fill   fill colour
     * @param border border colour
     * @param inner  inner shade colour
     * @return region
     */
    private TextureRegion ninePatch(int fill, int border, int inner) {
        int s = 16;
        Pix p = new Pix(s * 2 + 2, s * 2 + 2);
        int w = p.w;
        p.rect(2, 2, w - 4, w - 4, fill);
        p.rect(2, w - 6, w - 4, 4, inner);
        for (int i = 0; i < w; i++) {
            p.set(i, 1, border);
            p.set(i, w - 2, border);
            p.set(1, i, border);
            p.set(w - 2, i, border);
        }
        for (int[] c : new int[][] {{0, 0}, {w - 1, 0}, {0, w - 1}, {w - 1, w - 1}, {1, 1}, {w - 2, 1}, {1, w - 2}, {w - 2, w - 2}}) {
            p.set(c[0], c[1], 0);
        }
        Pixmap pm = p.toPixmap(1);
        Pixmap big = new Pixmap(w * 2, w * 2, Pixmap.Format.RGBA8888);
        big.setBlending(Pixmap.Blending.None);
        big.drawPixmap(pm, 0, 0, w, w, 0, 0, w * 2, w * 2);
        pm.dispose();
        return upload(big, true);
    }
}
