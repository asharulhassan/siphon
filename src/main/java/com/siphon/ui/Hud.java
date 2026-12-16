package com.siphon.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.siphon.Tuning;
import com.siphon.entities.Power;
import com.siphon.entities.Wren;
import com.siphon.map.Level;
import com.siphon.save.SaveData;
import com.siphon.save.Settings;

/**
 * The heads-up display: hearts, deaths, sparks, timer, key, the power wheel with its charge meter, a prompt when a
 * source can be drained, an arrow towards the exit, and banner and toast messages.
 */
public class Hud {
    /** Neon cyan used for accents. */
    private static final Color CYAN = new Color(0.24f, 0.95f, 1f, 1f);
    /** Dark panel colour. */
    private static final Color PANEL = new Color(0.04f, 0.05f, 0.16f, 0.78f);
    /** Ember orange. */
    private static final Color EMBER = new Color(1f, 0.55f, 0.2f, 1f);
    /** Danger red. */
    private static final Color DANGER = new Color(1f, 0.24f, 0.35f, 1f);
    /** Grey-blue label colour. */
    private static final Color DIM = new Color(0.54f, 0.58f, 0.77f, 1f);

    /** Art for icons. */
    private final Art art;
    /** HUD coordinate system, independent of the camera zoom. */
    private final Viewport viewport = new ExtendViewport(Tuning.VIEW_W, Tuning.VIEW_H);
    /** For measuring text. */
    private final GlyphLayout layout = new GlyphLayout();
    /** Gap between the HUD plates and the screen edges. */
    private static final float EDGE = 12;
    /** Inner padding of every plate. */
    private static final float PAD = 14;
    /** Left edge of the content in plates that touch the left screen edge (after the accent stripe). */
    private static final float CONTENT_X = 18;
    /** Height of the three top plates. */
    private static final float TOP_H = 60;
    /** Height of the two bottom plates. */
    private static final float BOTTOM_H = 92;
    /** Width of the two bottom plates (gauge and boss bar), so they mirror each other. */
    private static final float BOTTOM_W = 430;
    /** First text row: distance from a plate's top to the top of the text. */
    private static final float ROW1 = 12;
    /** Second text row of a top plate. */
    private static final float ROW2 = 38;
    /** Bottom of the charge and health bars. */
    private static final float BAR_Y = EDGE + 38;
    /** Height of the charge and health bars. */
    private static final float BAR_H = 14;
    /** Top of the text on the last row of a bottom plate. */
    private static final float ROW3_Y = EDGE + 26;
    /** Height of a key chip. */
    private static final float CHIP_H = 20;
    /** Space between two move chips. */
    private static final float CHIP_GAP = 12;
    /** Big message text. */
    private String banner = "";
    /** Small line above the big message. */
    private String bannerKicker = "";
    /** Small line under the big message. */
    private String bannerLine = "";
    /** Accent colour of the big message band. */
    private Color bannerColor = CYAN;
    /** Toast waiting to be shown once the intro card is gone. */
    private String pendingToast;
    /** Seconds before the pending toast shows. */
    private float pendingDelay;
    /** Seconds the banner stays. */
    private float bannerTime;
    /** Total length of the banner. */
    private float bannerTotal = 1;
    /** Small message text. */
    private String toast = "";
    /** How long the pending toast stays. */
    private float toastLength;
    /** Seconds the toast stays. */
    private float toastTime;
    /** Total deaths over the whole game, shown next to this level's count. */
    private int totalDeaths;
    /** Sparks freed over the whole game for the counter. */
    private int totalFreed;
    /** Seconds since the HUD was created, for pulses. */
    private float clock;
    /** Canisters in the level, for the "n / total" counter. */
    private int sparkTotal;

    /**
     * Creates the HUD.
     *
     * @param art textures
     */
    public Hud(Art art) {
        this.art = art;
    }

    /**
     * Sets the numbers that come from outside the level.
     *
     * @param save       save data with totals
     * @param sparkTotal bottled sparks in the level
     */
    public void configure(SaveData save, int sparkTotal) {
        this.totalDeaths = save.deaths;
        this.totalFreed = save.freed;
        this.sparkTotal = sparkTotal;
    }

    /**
     * Shows a big message in the middle of the screen.
     *
     * @param text    message
     * @param seconds how long
     */
    public void banner(String text, float seconds) {
        intro("", text, "", CYAN, seconds);
    }

    /**
     * Shows the district card across the middle of the screen: a small line, the big title and a coloured line.
     *
     * @param kicker  small line above
     * @param title   big title
     * @param line    small line below
     * @param accent  colour of the band edges and the lower line
     * @param seconds how long
     */
    public void intro(String kicker, String title, String line, Color accent, float seconds) {
        bannerKicker = kicker;
        banner = title;
        bannerLine = line;
        bannerColor = new Color(accent);
        bannerTime = seconds;
        bannerTotal = seconds;
    }

    /**
     * Shows a toast after a delay (used for the level hint, after the district card).
     *
     * @param text    message
     * @param delay   seconds to wait
     * @param seconds how long it stays
     */
    public void toastLater(String text, float delay, float seconds) {
        pendingToast = text;
        pendingDelay = delay;
        toastTime = 0;
        toastLength = seconds;
    }

    /**
     * Shows a small message near the bottom.
     *
     * @param text    message
     * @param seconds how long
     */
    public void toast(String text, float seconds) {
        pendingToast = null;
        toast = text;
        toastTime = seconds;
    }

    /**
     * Counts message timers down.
     *
     * @param dt seconds
     */
    public void update(float dt) {
        bannerTime = Math.max(0, bannerTime - dt);
        toastTime = Math.max(0, toastTime - dt);
        if (pendingToast != null) {
            pendingDelay -= dt;
            if (pendingDelay <= 0) {
                toast(pendingToast, toastLength);
                pendingToast = null;
            }
        }
    }

    /**
     * Tells whether a banner or toast is on screen, so world hints can wait.
     *
     * @return true while a message is shown
     */
    public boolean isBusy() {
        return bannerTime > 0 || toastTime > 0;
    }

    /** @return the HUD viewport */
    public Viewport getViewport() {
        return viewport;
    }

    /**
     * Resizes the HUD.
     *
     * @param w window width
     * @param h window height
     */
    public void resize(int w, int h) {
        viewport.update(w, h, true);
    }

    /**
     * Draws the HUD on top of the world.
     *
     * @param batch   sprite batch (not begun)
     * @param wren    the player
     * @param level   the level
     * @param time    seconds of play time
     * @param camX    camera centre x
     * @param camY    camera centre y
     * @param camZoom camera zoom
     */
    public void render(SpriteBatch batch, Wren wren, Level level, float time, float camX, float camY, float camZoom) {
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        float w = viewport.getWorldWidth();
        float h = viewport.getWorldHeight();
        clock += Gdx.graphics.getDeltaTime();
        vitals(batch, wren, h);
        district(batch, wren, level, time, w, h);
        sparks(batch, wren, w, h);
        gauge(batch, wren);
        bossBar(batch, level, w);
        exitArrow(batch, wren, level, w, h, camX, camY, camZoom);
        messages(batch, w, h);
        batch.setColor(1, 1, 1, 1);
        batch.end();
    }

    /**
     * Draws an angled glass plate: a dark body, a neon top line and slanted ends.
     *
     * @param batch     batch
     * @param x         left
     * @param y         bottom
     * @param w         width without the slants
     * @param h         height
     * @param leftCut   slant on the left end
     * @param rightCut  slant on the right end
     * @param accent    neon colour
     */
    private void plate(SpriteBatch batch, float x, float y, float w, float h, boolean leftCut, boolean rightCut, Color accent) {
        TextureRegion white = art.region("white");
        TextureRegion slant = art.region("slant");
        batch.setColor(PANEL);
        batch.draw(white, x, y, w, h);
        if (rightCut) {
            batch.draw(slant, x + w, y + h, h * 0.6f, -h);
        }
        if (leftCut) {
            batch.draw(slant, x, y + h, -h * 0.6f, -h);
        }
        batch.setColor(accent.r, accent.g, accent.b, 0.9f);
        batch.draw(white, x, y + h - 2, w, 2);
        batch.setColor(1, 1, 1, 1);
    }

    /**
     * Draws hearts and the death counters in the top-left plate.
     *
     * @param batch batch
     * @param wren  player
     * @param h     HUD height
     */
    private void vitals(SpriteBatch batch, Wren wren, float h) {
        int slots = Math.max(wren.getHearts(), Wren.START_HEARTS);
        float top = h - EDGE;
        float pw = Math.max(236, CONTENT_X + slots * 27 + PAD);
        plate(batch, 0, top - TOP_H, pw, TOP_H, false, true, DANGER);
        stripe(batch, 0, top - TOP_H, TOP_H, DANGER);
        for (int i = 0; i < slots; i++) {
            boolean full = i < wren.getHearts();
            float pulse = full && wren.getHearts() == 1 ? 1f + 0.12f * MathUtils.sin(clock * 10f) : 1f;
            batch.draw(art.region(full ? "heart" : "heart_empty"), CONTENT_X + i * 27, top - ROW1 - 17, 24 * pulse, 21 * pulse);
        }
        Fonts.small.setColor(DIM);
        Fonts.small.draw(batch, "DEATHS " + wren.getLivesLost() + "   ·   TOTAL " + (totalDeaths + wren.getLivesLost()), CONTENT_X, top - ROW2);
        Fonts.small.setColor(Color.WHITE);
    }

    /**
     * Draws the district name, the timer, the current objective and the key slot in the top-centre plate.
     *
     * @param batch batch
     * @param wren  player
     * @param level level
     * @param time  play time
     * @param w     HUD width
     * @param h     HUD height
     */
    private void district(SpriteBatch batch, Wren wren, Level level, float time, float w, float h) {
        String name = level.getInfo().title.toUpperCase();
        String clockText = String.format("%d:%02d", (int) time / 60, (int) time % 60);
        com.siphon.entities.Boss boss = level.activeBoss();
        boolean key = wren.hasKey();
        String goal = boss != null ? "BOSS FIGHT · " + boss.getName() : key ? "KEY FOUND · REACH THE EXIT" : "FIND THE KEY CANISTER";
        layout.setText(Fonts.hud, name + "   " + clockText);
        float row1 = layout.width;
        layout.setText(Fonts.small, goal);
        float pw = Math.max(row1, layout.width) + PAD * 2 + 34;
        float x = (w - pw) / 2f;
        float top = h - EDGE;
        plate(batch, x, top - TOP_H, pw, TOP_H, true, true, CYAN);
        Fonts.hud.setColor(Color.WHITE);
        Fonts.hud.draw(batch, name, x + PAD, top - ROW1);
        layout.setText(Fonts.hud, name + "   ");
        Fonts.hud.setColor(CYAN);
        Fonts.hud.draw(batch, clockText, x + PAD + layout.width, top - ROW1);
        Fonts.small.setColor(boss != null ? boss.auraColor() : key ? CYAN : DIM);
        Fonts.small.draw(batch, goal, x + PAD, top - ROW2);
        Fonts.small.setColor(Color.WHITE);
        Fonts.hud.setColor(Color.WHITE);
        float kx = x + pw - PAD - 20;
        float ky = top - TOP_H / 2f - 15;
        if (key) {
            batch.setColor(CYAN.r, CYAN.g, CYAN.b, 0.5f + 0.2f * MathUtils.sin(clock * 5));
            batch.draw(art.region("glow"), kx - 14, ky - 7, 44, 44);
            batch.setColor(1, 1, 1, 1);
        }
        batch.draw(art.region(key ? "canister_key" : "canister_empty"), kx, ky, 16, 30);
        if (!key) {
            batch.setColor(DIM);
            batch.draw(art.region("lock"), kx + 10, ky, 10, 11);
            batch.setColor(1, 1, 1, 1);
        }
    }

    /**
     * Draws the freed and drained sparks counter in the top-right plate.
     *
     * @param batch batch
     * @param wren  player
     * @param w     HUD width
     * @param h     HUD height
     */
    private void sparks(SpriteBatch batch, Wren wren, float w, float h) {
        float pw = 236;
        float top = h - EDGE;
        plate(batch, w - pw, top - TOP_H, pw, TOP_H, true, false, EMBER);
        stripe(batch, w - 4, top - TOP_H, TOP_H, EMBER);
        float x = w - pw + PAD;
        batch.draw(art.region("canister_full"), x, top - TOP_H / 2f - 16, 18, 32);
        Fonts.hud.setColor(CYAN);
        Fonts.hud.draw(batch, "FREED " + wren.getFreed() + " / " + sparkTotal, x + 30, top - ROW1);
        Fonts.small.setColor(EMBER);
        Fonts.small.draw(batch, "DRAINED " + wren.getDrained() + "   ·   PARTS " + wren.getResidue(), x + 30, top - ROW2);
        Fonts.small.setColor(Color.WHITE);
        Fonts.hud.setColor(Color.WHITE);
    }

    /**
     * Draws the power gauge in the bottom-left plate: owned powers and the swap key on the first row, the segmented
     * charge bar (with the two move costs marked) in the middle, and the moves of the active power on the last row.
     *
     * @param batch batch
     * @param wren  player
     */
    private void gauge(SpriteBatch batch, Wren wren) {
        TextureRegion white = art.region("white");
        Power active = wren.getActive();
        Color pc = active.color;
        float top = EDGE + BOTTOM_H;
        plate(batch, 0, EDGE, BOTTOM_W, BOTTOM_H, false, true, pc);
        stripe(batch, 0, EDGE, BOTTOM_H, pc);
        Power[] all = Power.values();
        for (int i = 0; i < all.length; i++) {
            boolean has = (wren.getOwned() & all[i].bit()) != 0;
            Color c = has ? all[i].color : new Color(0.25f, 0.27f, 0.4f, 1f);
            float size = all[i] == active ? 18 : 12;
            batch.setColor(c.r, c.g, c.b, all[i] == active ? 1f : 0.55f);
            batch.draw(art.region("diamond"), CONTENT_X + i * 22 + (18 - size) / 2f, top - ROW1 - 16 + (18 - size) / 2f, size, size);
        }
        batch.setColor(1, 1, 1, 1);
        float lx = CONTENT_X + 4 * 22 + 8;
        Fonts.hud.setColor(pc);
        Fonts.hud.draw(batch, active.label, lx, top - ROW1);
        layout.setText(Fonts.hud, active.label + "  ");
        float charge = wren.getCharge(active);
        Fonts.hud.setColor(Color.WHITE);
        Fonts.hud.draw(batch, Math.round(charge) + "", lx + layout.width, top - ROW1);
        if (Integer.bitCount(wren.getOwned()) > 1) {
            String k = Settings.get().keyName(Settings.Action.POWER).toUpperCase();
            layout.setText(Fonts.small, "SWAP");
            float sw = layout.width;
            layout.setText(Fonts.small, k);
            chip(batch, k, "SWAP", true, BOTTOM_W - PAD - sw - layout.width - 16, top - ROW1 - 15);
        }
        String extra = (wren.hasShield() ? "SHIELD  " : "") + (wren.getBoots() > 0 ? "BOOTS " + (int) Math.ceil(wren.getBoots()) + "  " : "")
                + (wren.getEmberTier() > 0 ? "TIER " + wren.getEmberTier() : "");
        if (!extra.isEmpty()) {
            layout.setText(Fonts.hud, active.label + "  " + Math.round(charge) + "    ");
            Fonts.small.setColor(new Color(1f, 0.85f, 0.42f, 1f));
            Fonts.small.draw(batch, extra, lx + layout.width, top - ROW1 - 2);
        }
        int segs = 20;
        float bw = BOTTOM_W - CONTENT_X - PAD;
        float sw = bw / segs;
        boolean magnet = active == Power.MAGNET;
        boolean frost = active == Power.FROST;
        boolean stat = active == Power.STATIC;
        float cheap = magnet ? Wren.MAGNET_COST : frost ? Wren.ICE_SHOT_COST : stat ? Wren.DECOY_COST : Tuning.FIREBALL_COST;
        float dear = magnet ? Wren.MAGNET_COST : frost ? Wren.BRIDGE_COST : stat ? Wren.BLINK_COST : Tuning.DASH_COST;
        boolean low = charge < dear;
        for (int i = 0; i < segs; i++) {
            float lo = i * Tuning.CHARGE_MAX / segs;
            float fill = MathUtils.clamp((charge - lo) / (Tuning.CHARGE_MAX / segs), 0f, 1f);
            batch.setColor(0.08f, 0.1f, 0.22f, 1f);
            batch.draw(white, CONTENT_X + i * sw, BAR_Y, sw - 2, BAR_H);
            if (fill > 0) {
                float a = low ? 0.6f + 0.4f * MathUtils.sin(clock * 9f) : 1f;
                batch.setColor(pc.r, pc.g, pc.b, a);
                batch.draw(white, CONTENT_X + i * sw, BAR_Y, (sw - 2) * fill, BAR_H);
                batch.setColor(1f, 1f, 1f, 0.35f * a);
                batch.draw(white, CONTENT_X + i * sw, BAR_Y + BAR_H - 4, (sw - 2) * fill, 3);
            }
        }
        batch.setColor(1, 1, 1, 0.8f);
        batch.draw(white, CONTENT_X + bw * cheap / Tuning.CHARGE_MAX - 1, BAR_Y - 4, 2, BAR_H + 8);
        batch.draw(white, CONTENT_X + bw * dear / Tuning.CHARGE_MAX - 1, BAR_Y - 4, 2, BAR_H + 8);
        batch.setColor(1, 1, 1, 1);
        float mx = CONTENT_X;
        if (stat) {
            mx = move(batch, Settings.Action.DASH, "BLINK 25", charge >= dear, mx);
            mx = move(batch, Settings.Action.FIRE, "DECOY 20", charge >= cheap, mx + CHIP_GAP);
            move(batch, Settings.Action.DOWN, wren.isCloaked() ? "CLOAKED" : "CLOAK", charge > 0, mx + CHIP_GAP);
        } else if (frost) {
            mx = move(batch, Settings.Action.DASH, "BRIDGE 20", charge >= dear, mx);
            mx = move(batch, Settings.Action.FIRE, "ICE 15", charge >= cheap, mx + CHIP_GAP);
            move(batch, Settings.Action.DRAIN, "DRAIN", true, mx + CHIP_GAP);
        } else if (magnet) {
            mx = move(batch, Settings.Action.DASH, "PUSH 12", charge >= dear, mx);
            mx = move(batch, Settings.Action.FIRE, "PULL 12", charge >= cheap, mx + CHIP_GAP);
            move(batch, Settings.Action.JUMP, wren.getCling() != 0 ? "KICK OFF" : "CLING", charge > 0, mx + CHIP_GAP);
        } else {
            mx = move(batch, Settings.Action.DASH, "DASH 25", charge >= dear, mx);
            mx = move(batch, Settings.Action.FIRE, "FIRE 15", charge >= cheap, mx + CHIP_GAP);
            move(batch, Settings.Action.DRAIN, "DRAIN", true, mx + CHIP_GAP);
        }
        Fonts.hud.setColor(Color.WHITE);
        Fonts.small.setColor(Color.WHITE);
    }

    /**
     * Draws the health bar of the boss being fought in the bottom-right plate, on the same rows as the power gauge:
     * name and title, one segment per hit, and the hint that says how to hurt it.
     *
     * @param batch batch
     * @param level level
     * @param w     HUD width
     */
    private void bossBar(SpriteBatch batch, Level level, float w) {
        com.siphon.entities.Boss boss = level.activeBoss();
        if (boss == null) {
            return;
        }
        Color accent = boss.auraColor();
        float x = w - BOTTOM_W;
        float top = EDGE + BOTTOM_H;
        plate(batch, x, EDGE, BOTTOM_W, BOTTOM_H, true, false, accent);
        stripe(batch, w - 4, EDGE, BOTTOM_H, accent);
        float left = x + PAD;
        float right = w - CONTENT_X;
        Fonts.hud.setColor(accent);
        Fonts.hud.draw(batch, boss.getName(), left, top - ROW1);
        Fonts.small.setColor(DIM);
        Fonts.small.draw(batch, boss.getTitle(), left, top - ROW1, right - left, Align.right, false);
        int max = boss.getMaxHealth();
        float gap = 4;
        float bw = (right - left - gap * (max - 1)) / max;
        TextureRegion white = art.region("white");
        for (int i = 0; i < max; i++) {
            boolean full = i < boss.getHealth();
            float bx = left + i * (bw + gap);
            batch.setColor(0.08f, 0.1f, 0.22f, 1f);
            batch.draw(white, bx, BAR_Y, bw, BAR_H);
            if (full) {
                batch.setColor(accent.r, accent.g, accent.b, 0.95f);
                batch.draw(white, bx, BAR_Y, bw, BAR_H);
                batch.setColor(1f, 1f, 1f, 0.35f);
                batch.draw(white, bx, BAR_Y + BAR_H - 4, bw, 3);
            }
        }
        if (boss instanceof com.siphon.entities.Conductor) {
            float p = ((com.siphon.entities.Conductor) boss).getDrainProgress();
            if (p > 0) {
                batch.setColor(1f, 1f, 1f, 0.9f);
                batch.draw(white, left, BAR_Y - 6, (right - left) * p, 3);
            }
        }
        batch.setColor(1, 1, 1, 1);
        Fonts.small.setColor(Color.WHITE);
        Fonts.small.draw(batch, boss.getHint(), left, ROW3_Y, 0, boss.getHint().length(), right - left, Align.left, false, "...");
        Fonts.hud.setColor(Color.WHITE);
    }

    /**
     * Draws the thin accent stripe on the outer edge of a plate.
     *
     * @param batch  batch
     * @param x      left
     * @param y      bottom
     * @param height height
     * @param c      colour
     */
    private void stripe(SpriteBatch batch, float x, float y, float height, Color c) {
        batch.setColor(c);
        batch.draw(art.region("white"), x, y, 4, height);
        batch.setColor(1, 1, 1, 1);
    }

    /**
     * Draws a key chip with a label after it.
     *
     * @param batch batch
     * @param key   key name
     * @param text  label
     * @param ok    true if the move can be used now
     * @param x     left edge
     * @param y     bottom of the chip
     * @return x after the label
     */
    private float chip(SpriteBatch batch, String key, String text, boolean ok, float x, float y) {
        layout.setText(Fonts.small, key);
        TextureRegion white = art.region("white");
        batch.setColor(ok ? 0.24f : 0.3f, ok ? 0.95f : 0.32f, ok ? 1f : 0.45f, 1f);
        batch.draw(white, x, y, layout.width + 10, CHIP_H);
        batch.setColor(1, 1, 1, 1);
        Fonts.small.setColor(0.03f, 0.04f, 0.12f, 1f);
        Fonts.small.draw(batch, key, x + 5, y + CHIP_H - 3);
        Fonts.small.setColor(ok ? Color.WHITE : DIM);
        float textX = x + layout.width + 16;
        layout.setText(Fonts.small, text);
        Fonts.small.draw(batch, text, textX, y + CHIP_H - 3);
        return textX + layout.width;
    }

    /**
     * Draws one move chip on the gauge's last row.
     *
     * @param batch batch
     * @param a     action
     * @param text  label
     * @param ok    true if affordable
     * @param x     left edge
     * @return x after the chip
     */
    private float move(SpriteBatch batch, Settings.Action a, String text, boolean ok, float x) {
        return chip(batch, Settings.get().keyName(a).toUpperCase(), text, ok, x, ROW3_Y - CHIP_H + 3);
    }

    /**
     * Draws an arrow at the screen edge pointing at the exit while it is off screen.
     *
     * @param batch   batch
     * @param wren    player
     * @param level   level
     * @param w       HUD width
     * @param h       HUD height
     * @param camX    camera x
     * @param camY    camera y
     * @param camZoom camera zoom
     */
    private void exitArrow(SpriteBatch batch, Wren wren, Level level, float w, float h, float camX, float camY, float camZoom) {
        float dx = level.getExit().centerX() - camX;
        float dy = level.getExit().centerY() - camY;
        if (Math.abs(dx) < w / 2f * camZoom && Math.abs(dy) < h / 2f * camZoom) {
            return;
        }
        float angle = MathUtils.atan2(dy, dx);
        float k = Math.min((w / 2f - 50) / (Math.abs(MathUtils.cos(angle)) + 1e-4f), (h / 2f - 110) / (Math.abs(MathUtils.sin(angle)) + 1e-4f));
        float px = w / 2f + MathUtils.cos(angle) * k;
        float py = h / 2f + MathUtils.sin(angle) * k;
        Color c = wren.hasKey() ? CYAN : DIM;
        float pulse = 1f + 0.15f * MathUtils.sin(clock * 6f);
        batch.setColor(c.r, c.g, c.b, 0.35f);
        batch.draw(art.region("glow"), px - 30, py - 30, 60, 60);
        batch.setColor(c);
        batch.draw(art.region("arrow"), px - 12, py - 12, 12, 12, 24, 24, pulse, pulse, angle * MathUtils.radDeg);
        if (!wren.hasKey()) {
            batch.draw(art.region("lock"), px - 6, py - 34, 12, 13);
        }
        batch.setColor(1, 1, 1, 1);
        Fonts.small.setColor(c);
        layout.setText(Fonts.small, "EXIT");
        Fonts.small.draw(batch, "EXIT", px - layout.width / 2f, py + 30);
        Fonts.small.setColor(Color.WHITE);
    }

    /**
     * Draws the banner and the toast.
     *
     * @param batch batch
     * @param w     HUD width
     * @param h     HUD height
     */
    private void messages(SpriteBatch batch, float w, float h) {
        if (bannerTime > 0) {
            float a = MathUtils.clamp(Math.min(bannerTime, bannerTotal - bannerTime) * 3f, 0f, 1f);
            float bandH = 118;
            float y = h * 0.5f - bandH / 2f + 30;
            batch.setColor(PANEL.r, PANEL.g, PANEL.b, 0.9f * a);
            batch.draw(art.region("white"), 0, y, w, bandH);
            batch.setColor(bannerColor.r, bannerColor.g, bannerColor.b, a);
            batch.draw(art.region("white"), 0, y + bandH - 2, w, 2);
            batch.draw(art.region("white"), 0, y, w, 2);
            float slide = (1f - a) * 30f;
            Fonts.small.setColor(DIM.r, DIM.g, DIM.b, a);
            Fonts.small.draw(batch, bannerKicker, 0, y + bandH - 14, w, Align.center, false);
            Fonts.banner.setColor(1, 1, 1, a);
            Fonts.banner.draw(batch, banner, slide, y + bandH - 38, w, Align.center, false);
            Fonts.small.setColor(bannerColor.r, bannerColor.g, bannerColor.b, a);
            Fonts.small.draw(batch, bannerLine, 0, y + 30, w, Align.center, false);
            Fonts.banner.setColor(Color.WHITE);
            Fonts.small.setColor(Color.WHITE);
            batch.setColor(1, 1, 1, 1);
        }
        if (toastTime > 0) {
            float tw = Math.min(w - 80, 560);
            layout.setText(Fonts.hud, toast, Color.WHITE, tw, Align.center, true);
            float a = MathUtils.clamp(toastTime * 2f, 0f, 1f);
            float top = h - EDGE - TOP_H - EDGE;
            float ph = layout.height + PAD * 2 - 4;
            plate(batch, (w - layout.width) / 2f - PAD, top - ph, layout.width + PAD * 2, ph, true, true, CYAN);
            Fonts.hud.setColor(1, 1, 1, a);
            Fonts.hud.draw(batch, toast, (w - tw) / 2f, top - PAD + 2, tw, Align.center, true);
            Fonts.hud.setColor(Color.WHITE);
        }
    }

    /** Releases resources (none are held, kept for symmetry with screens). */
    public void dispose() {
    }
}
