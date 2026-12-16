package com.siphon.ui;

import com.badlogic.gdx.graphics.Pixmap;

/**
 * A tiny pixel-art canvas: every pixel is set explicitly, with no anti-aliasing, so generated sprites and tiles
 * have the crisp, banded look of hand-drawn pixel art. Colours are packed 0xAARRGGBB ints; 0 means transparent.
 */
final class Pix {
    /** Decides the colour of one pixel inside a filled shape. */
    interface Shader {
        /**
         * Returns the colour for a pixel.
         *
         * @param x  pixel column
         * @param y  pixel row
         * @param nx horizontal position inside the shape, -1 (left) to 1 (right)
         * @param ny vertical position inside the shape, -1 (top) to 1 (bottom)
         * @return packed colour, or 0 to leave the pixel alone
         */
        int at(int x, int y, float nx, float ny);
    }

    /** Width in pixels. */
    final int w;
    /** Height in pixels. */
    final int h;
    /** Packed pixels, row by row from the top. */
    final int[] p;

    /**
     * Creates a transparent canvas.
     *
     * @param w width
     * @param h height
     */
    Pix(int w, int h) {
        this.w = w;
        this.h = h;
        this.p = new int[w * h];
    }

    /**
     * Packs an opaque colour.
     *
     * @param rgb 0xRRGGBB
     * @return 0xFFRRGGBB
     */
    static int rgb(int rgb) {
        return 0xFF000000 | rgb;
    }

    /**
     * Multiplies the brightness of a colour.
     *
     * @param c packed colour
     * @param f factor
     * @return new colour, alpha unchanged
     */
    static int mul(int c, float f) {
        int r = Math.min(255, Math.round(((c >> 16) & 255) * f));
        int g = Math.min(255, Math.round(((c >> 8) & 255) * f));
        int b = Math.min(255, Math.round((c & 255) * f));
        return (c & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    /**
     * Blends two colours.
     *
     * @param a first colour
     * @param b second colour
     * @param t 0 gives a, 1 gives b
     * @return mixed opaque colour
     */
    static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = Math.round(((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = Math.round((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /**
     * Builds a colour ramp from dark to light.
     *
     * @param rgbs colours as 0xRRGGBB
     * @return packed colours
     */
    static int[] ramp(int... rgbs) {
        int[] out = new int[rgbs.length];
        for (int i = 0; i < rgbs.length; i++) {
            out[i] = rgb(rgbs[i]);
        }
        return out;
    }

    /**
     * Picks from a ramp with a value from 0 to 1.
     *
     * @param ramp colours dark to light
     * @param v    position, clamped to 0..1
     * @return the colour
     */
    static int pick(int[] ramp, float v) {
        int i = (int) (v * ramp.length);
        return ramp[Math.max(0, Math.min(ramp.length - 1, i))];
    }

    /**
     * Shades a rounded body lit from the upper left, in hard bands.
     *
     * @param ramp colours dark to light
     * @param nx   horizontal position -1..1
     * @param ny   vertical position -1..1
     * @return the colour
     */
    static int lit(int[] ramp, float nx, float ny) {
        float rim = nx * nx + ny * ny;
        float v = 0.55f - 0.30f * nx - 0.38f * ny - 0.22f * rim + 0.12f;
        return pick(ramp, v);
    }

    /**
     * Deterministic hash noise.
     *
     * @param x    column
     * @param y    row
     * @param seed seed
     * @return a value in 0..1
     */
    static float hash(int x, int y, int seed) {
        int n = x * 374761393 + y * 668265263 + seed * 1274126177;
        n = (n ^ (n >>> 13)) * 1274126177;
        n ^= n >>> 16;
        return (n & 0xFFFFFF) / (float) 0x1000000;
    }

    /**
     * Smooth value noise that repeats horizontally.
     *
     * @param x      x in lattice units
     * @param y      y in lattice units
     * @param seed   seed
     * @param period horizontal repeat length in lattice units (0 for none)
     * @return a value in 0..1
     */
    static float noise(float x, float y, int seed, int period) {
        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);
        float fx = x - x0;
        float fy = y - y0;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        int xa = period > 0 ? Math.floorMod(x0, period) : x0;
        int xb = period > 0 ? Math.floorMod(x0 + 1, period) : x0 + 1;
        float a = hash(xa, y0, seed);
        float b = hash(xb, y0, seed);
        float c = hash(xa, y0 + 1, seed);
        float d = hash(xb, y0 + 1, seed);
        return (a + (b - a) * fx) + ((c + (d - c) * fx) - (a + (b - a) * fx)) * fy;
    }

    /**
     * Fractal noise (three octaves) that repeats horizontally.
     *
     * @param x      x in pixels
     * @param y      y in pixels
     * @param cell   size in pixels of the biggest feature (must divide the width)
     * @param width  repeat width in pixels
     * @param seed   seed
     * @return a value in 0..1
     */
    static float fbm(float x, float y, float cell, int width, int seed) {
        float total = 0;
        float amp = 0.55f;
        float norm = 0;
        float c = cell;
        for (int o = 0; o < 3; o++) {
            int period = Math.max(1, Math.round(width / c));
            total += noise(x / c, y / c, seed + o * 17, period) * amp;
            norm += amp;
            amp *= 0.5f;
            c /= 2f;
        }
        return total / norm;
    }

    /**
     * Sets one pixel (ignored outside the canvas).
     *
     * @param x     column
     * @param y     row
     * @param color packed colour
     */
    void set(int x, int y, int color) {
        if (x >= 0 && y >= 0 && x < w && y < h) {
            p[y * w + x] = color;
        }
    }

    /**
     * Reads one pixel.
     *
     * @param x column
     * @param y row
     * @return packed colour, or 0 outside the canvas
     */
    int get(int x, int y) {
        if (x < 0 || y < 0 || x >= w || y >= h) {
            return 0;
        }
        return p[y * w + x];
    }

    /**
     * Fills a rectangle.
     *
     * @param x     left
     * @param y     top
     * @param rw    width
     * @param rh    height
     * @param color colour
     */
    void rect(int x, int y, int rw, int rh, int color) {
        for (int j = y; j < y + rh; j++) {
            for (int i = x; i < x + rw; i++) {
                set(i, j, color);
            }
        }
    }

    /**
     * Fills an ellipse using a shader.
     *
     * @param cx centre x
     * @param cy centre y
     * @param rx radius x
     * @param ry radius y
     * @param s  shader
     */
    void ellipse(float cx, float cy, float rx, float ry, Shader s) {
        for (int y = (int) Math.floor(cy - ry); y <= (int) Math.ceil(cy + ry); y++) {
            for (int x = (int) Math.floor(cx - rx); x <= (int) Math.ceil(cx + rx); x++) {
                float nx = (x + 0.5f - cx) / rx;
                float ny = (y + 0.5f - cy) / ry;
                if (nx * nx + ny * ny <= 1f) {
                    int c = s.at(x, y, nx, ny);
                    if (c != 0) {
                        set(x, y, c);
                    }
                }
            }
        }
    }

    /**
     * Fills an ellipse with one colour.
     *
     * @param cx    centre x
     * @param cy    centre y
     * @param rx    radius x
     * @param ry    radius y
     * @param color colour
     */
    void ellipse(float cx, float cy, float rx, float ry, int color) {
        ellipse(cx, cy, rx, ry, (x, y, nx, ny) -> color);
    }

    /**
     * Fills an ellipse shaded as a lit ball.
     *
     * @param cx   centre x
     * @param cy   centre y
     * @param rx   radius x
     * @param ry   radius y
     * @param ramp colours dark to light
     */
    void ball(float cx, float cy, float rx, float ry, int[] ramp) {
        ellipse(cx, cy, rx, ry, (x, y, nx, ny) -> lit(ramp, nx, ny));
    }

    /**
     * Fills a polygon using a shader.
     *
     * @param pts x,y pairs
     * @param s   shader (nx, ny run across the polygon's bounding box)
     */
    void poly(float[] pts, Shader s) {
        float minX = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;
        for (int i = 0; i < pts.length; i += 2) {
            minX = Math.min(minX, pts[i]);
            maxX = Math.max(maxX, pts[i]);
            minY = Math.min(minY, pts[i + 1]);
            maxY = Math.max(maxY, pts[i + 1]);
        }
        for (int y = (int) Math.floor(minY); y <= (int) Math.ceil(maxY); y++) {
            for (int x = (int) Math.floor(minX); x <= (int) Math.ceil(maxX); x++) {
                if (inside(pts, x + 0.5f, y + 0.5f)) {
                    float nx = (x + 0.5f - minX) / Math.max(1e-3f, maxX - minX) * 2 - 1;
                    float ny = (y + 0.5f - minY) / Math.max(1e-3f, maxY - minY) * 2 - 1;
                    int c = s.at(x, y, nx, ny);
                    if (c != 0) {
                        set(x, y, c);
                    }
                }
            }
        }
    }

    /**
     * Fills a polygon with a single colour.
     *
     * @param pts   x,y pairs
     * @param color colour
     */
    void poly(float[] pts, int color) {
        poly(pts, (x, y, nx, ny) -> color);
    }

    /**
     * Even-odd point in polygon test.
     *
     * @param pts x,y pairs
     * @param px  point x
     * @param py  point y
     * @return true if inside
     */
    private static boolean inside(float[] pts, float px, float py) {
        boolean in = false;
        int n = pts.length / 2;
        for (int i = 0, j = n - 1; i < n; j = i++) {
            float xi = pts[i * 2];
            float yi = pts[i * 2 + 1];
            float xj = pts[j * 2];
            float yj = pts[j * 2 + 1];
            if ((yi > py) != (yj > py) && px < (xj - xi) * (py - yi) / (yj - yi) + xi) {
                in = !in;
            }
        }
        return in;
    }

    /**
     * Draws a hard-edged line of a given thickness.
     *
     * @param x0    start x
     * @param y0    start y
     * @param x1    end x
     * @param y1    end y
     * @param thick thickness in pixels
     * @param color colour
     */
    void line(float x0, float y0, float x1, float y1, float thick, int color) {
        int steps = (int) Math.ceil(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) * 2) + 1;
        for (int i = 0; i <= steps; i++) {
            float t = i / (float) steps;
            float x = x0 + (x1 - x0) * t;
            float y = y0 + (y1 - y0) * t;
            int r = Math.max(0, Math.round(thick - 1) / 2);
            if (thick <= 1.5f) {
                set((int) Math.floor(x), (int) Math.floor(y), color);
            } else {
                for (int dy = -r; dy <= r + (thick >= 2 ? 0 : 0); dy++) {
                    for (int dx = -r; dx <= r + (((int) thick) % 2 == 0 ? 1 : 0); dx++) {
                        set((int) Math.floor(x) + dx, (int) Math.floor(y) + dy, color);
                    }
                }
            }
        }
    }

    /**
     * Adds a one-pixel outline around everything drawn so far.
     *
     * @param fixed outline colour, or 0 to darken the neighbouring pixel's own colour instead
     * @return this canvas
     */
    Pix outline(int fixed) {
        int[] out = p.clone();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (p[y * w + x] != 0) {
                    continue;
                }
                int best = 0;
                int[] ns = {get(x - 1, y), get(x + 1, y), get(x, y - 1), get(x, y + 1)};
                for (int n : ns) {
                    if (n != 0) {
                        best = n;
                        break;
                    }
                }
                if (best != 0) {
                    out[y * w + x] = fixed != 0 ? fixed : mul(0xFF000000 | best, 0.28f) | 0xFF000000;
                }
            }
        }
        System.arraycopy(out, 0, p, 0, p.length);
        return this;
    }

    /**
     * Adds a light edge to the top and left of every shape, which makes flat sprites pop.
     *
     * @param amount brightness factor for the highlighted pixels
     * @return this canvas
     */
    Pix rimLight(float amount) {
        int[] out = p.clone();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = p[y * w + x];
                if (c != 0 && (get(x, y - 1) == 0 || get(x - 1, y) == 0)) {
                    out[y * w + x] = mul(c, amount);
                }
            }
        }
        System.arraycopy(out, 0, p, 0, p.length);
        return this;
    }

    /**
     * Converts to a pixmap with each pixel enlarged into a square.
     *
     * @param scale enlargement factor
     * @return the pixmap
     */
    Pixmap toPixmap(int scale) {
        Pixmap pm = new Pixmap(w * scale, h * scale, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = p[y * w + x];
                int a = (c >>> 24) & 255;
                int rgba = ((c & 0xFFFFFF) << 8) | a;
                pm.setColor(rgba);
                pm.fillRectangle(x * scale, y * scale, scale, scale);
            }
        }
        return pm;
    }
}
