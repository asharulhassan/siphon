package com.siphon.map;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.siphon.Tuning;
import com.siphon.entities.ArenaLamp;
import com.siphon.entities.AttackEnemy;
import com.siphon.entities.Boss;
import com.siphon.entities.BossScreen;
import com.siphon.entities.BossShot;
import com.siphon.entities.Crate;
import com.siphon.entities.Decor;
import com.siphon.entities.Particles;
import com.siphon.entities.WallTile;
import com.siphon.entities.BorderTile;
import com.siphon.entities.Enemy;
import com.siphon.entities.Exit;
import com.siphon.entities.GameObject;
import com.siphon.entities.GateTile;
import com.siphon.entities.MovingPlatform;
import com.siphon.entities.Pickup;
import com.siphon.entities.Plate;
import com.siphon.entities.Wren;
import com.siphon.entities.Tile;
import com.siphon.entities.Trap;
import com.siphon.entities.PowerSource;
import com.siphon.entities.Fireball;
import com.siphon.ui.Art;
import java.util.ArrayList;
import java.util.List;

/** One loaded level: the tile grid plus every object in it. Built by {@link LevelLoader}. */
public class Level {
    /** Static description of the level. */
    private final LevelInfo info;
    /** Width in tiles. */
    private final int width;
    /** Height in tiles. */
    private final int height;
    /** The tile grid, indexed [column][row] with row 0 at the bottom. */
    private final Tile[][] tiles;
    /** All enemies. */
    public final List<Enemy> enemies = new ArrayList<>();
    /** All traps (including lures). */
    public final List<Trap> traps = new ArrayList<>();
    /** All collectibles. */
    public final List<Pickup> pickups = new ArrayList<>();
    /** All water tiles. */
    public final List<com.siphon.entities.WaterTile> water = new ArrayList<>();
    /** All crates. */
    public final List<Crate> crates = new ArrayList<>();
    /** All pressure plates. */
    public final List<Plate> plates = new ArrayList<>();
    /** True while the gates are open. */
    private boolean gatesOpen;
    /** The Static decoy, or null. */
    public com.siphon.entities.Decoy decoy;
    /** All gates. */
    public final List<GateTile> gates = new ArrayList<>();
    /** Boss arena doors (open on the way in, shut during a fight). */
    public final List<GateTile> arenaDoors = new ArrayList<>();
    /** All bosses (they are also in {@link #enemies}). */
    public final List<Boss> bosses = new ArrayList<>();
    /** Lamp posts in Blackout's arena. */
    public final List<ArenaLamp> lamps = new ArrayList<>();
    /** Giant screens in Anchor's arena. */
    public final List<BossScreen> bossScreens = new ArrayList<>();
    /** Boss projectiles in flight. */
    public final List<BossShot> bossShots = new ArrayList<>();
    /** Screen shake asked for by the level (boss hits), read by the game screen. */
    private float shakeRequest;
    /** All moving platforms. */
    public final List<MovingPlatform> platforms = new ArrayList<>();
    /** All Ember sources. */
    public final List<PowerSource> sources = new ArrayList<>();
    /** Fireballs in flight. */
    public final List<Fireball> fireballs = new ArrayList<>();
    /** Seconds since the level started (drives timed traps). */
    private float clock;
    /** Scenery that only looks nice. */
    public final List<Decor> decor = new ArrayList<>();
    /** Visual effects. */
    public final Particles particles = new Particles();
    /** The exit clam. */
    private Exit exit;
    /** Entrance position in pixels. */
    private float entryX;
    /** Entrance position in pixels. */
    private float entryY;
    /** The player, set by the game screen. */
    private Wren player;
    /** Latest announcement waiting to be shown by the HUD, or null. */
    private String announcement;
    /** Boss beaten this frame whose spark Wren should absorb, or null. */
    private Boss absorbFrom;

    /**
     * Creates an empty level.
     *
     * @param info   level description
     * @param width  width in tiles
     * @param height height in tiles
     */
    public Level(LevelInfo info, int width, int height) {
        this.info = info;
        this.width = width;
        this.height = height;
        this.tiles = new Tile[width][height];
    }

    /**
     * Returns the tile at a grid position.
     *
     * @param tx column
     * @param ty row
     * @return the tile, or null if empty or outside the grid
     */
    public Tile tile(int tx, int ty) {
        if (tx < 0 || ty < 0 || tx >= width || ty >= height) {
            return null;
        }
        return tiles[tx][ty];
    }

    /**
     * Stores a tile.
     *
     * @param tx   column
     * @param ty   row
     * @param tile the tile
     */
    public void setTile(int tx, int ty, Tile tile) {
        tiles[tx][ty] = tile;
    }

    /**
     * Tells whether a cell can be walked on: a solid tile, a kelp ledge or a crate.
     *
     * @param tx column
     * @param ty row
     * @return true if standable
     */
    public boolean isStandable(int tx, int ty) {
        Tile t = tile(tx, ty);
        return t != null && (t.isSolid() || t.isSemiSolid());
    }

    /**
     * Removes a breakable tile and plays the crumble effect.
     *
     * @param tx column
     * @param ty row
     */
    public void breakTile(int tx, int ty) {
        tiles[tx][ty] = null;
        particles.debris(tx * Tuning.TILE + Tuning.TILE / 2f, ty * Tuning.TILE + Tuning.TILE / 2f);
        com.siphon.audio.Audio.sfx("break");
        refreshEdges();
    }

    /**
     * Freezes the water in a cell, if there is any.
     *
     * @param tx      column
     * @param ty      row
     * @param seconds how long the ice lasts
     * @return true if water was frozen
     */
    public boolean freezeAt(int tx, int ty, float seconds) {
        Tile t = tile(tx, ty);
        if (t instanceof com.siphon.entities.WaterTile) {
            ((com.siphon.entities.WaterTile) t).freeze(seconds);
            particles.sparkle(tx * Tuning.TILE + 24f, ty * Tuning.TILE + 40f, com.badlogic.gdx.graphics.Color.WHITE, 3);
            return true;
        }
        return false;
    }

    /**
     * Finds the top water cell in a column at or below a row.
     *
     * @param tx   column
     * @param from row to search down from
     * @return the row of the surface, or -1 if the column holds no water there
     */
    public int waterSurface(int tx, int from) {
        for (int ty = Math.min(from, height - 1); ty >= 0; ty--) {
            Tile t = tile(tx, ty);
            if (t instanceof com.siphon.entities.WaterTile) {
                return ty;
            }
            if (t != null && t.isSolid()) {
                return -1;
            }
        }
        return -1;
    }

    /**
     * Lowers the water around a drained tank: the top rows of every water column in range dry up.
     *
     * @param centerX centre of the tank in pixels
     * @param range   reach in pixels
     * @param rows    how many rows the water drops
     */
    public void lowerWater(float centerX, float range, int rows) {
        int x0 = Math.max(0, (int) ((centerX - range) / Tuning.TILE));
        int x1 = Math.min(width - 1, (int) ((centerX + range) / Tuning.TILE));
        for (int tx = x0; tx <= x1; tx++) {
            for (int i = 0; i < rows; i++) {
                int top = -1;
                for (int ty = height - 1; ty >= 0; ty--) {
                    if (tiles[tx][ty] instanceof com.siphon.entities.WaterTile) {
                        top = ty;
                        break;
                    }
                }
                if (top < 0) {
                    break;
                }
                water.remove(tiles[tx][top]);
                tiles[tx][top] = null;
                particles.sparkle(tx * Tuning.TILE + 24f, top * Tuning.TILE + 30f, com.badlogic.gdx.graphics.Color.CYAN, 2);
            }
        }
        refreshEdges();
    }

    /**
     * Opens the gates while any plate is weighed down and closes them again when none is,
     * unless something stands in a gate's way.
     */
    private void updateGates() {
        if (gates.isEmpty() || plates.isEmpty()) {
            return;
        }
        boolean pressed = false;
        for (Plate p : plates) {
            pressed |= p.isPressed();
        }
        if (pressed == gatesOpen) {
            return;
        }
        if (!pressed) {
            for (GateTile g : gates) {
                if (player != null && g.overlaps(player)) {
                    return;
                }
            }
        }
        gatesOpen = pressed;
        for (GateTile g : gates) {
            g.setOpen(pressed);
        }
        announce(pressed ? "A gate slides open." : "The gate slams shut. Something has to hold the plate down.");
        com.siphon.audio.Audio.sfx(pressed ? "key" : "locked");
    }

    /** Works out which tile sides face open water, then scatters decorations on exposed tops. */
    public void finish() {
        for (Boss b : bosses) {
            setUpArena(b);
        }
        refreshEdges();
        for (int tx = 2; tx < width - 2; tx++) {
            for (int ty = 0; ty < height - 1; ty++) {
                Tile t = tiles[tx][ty];
                if (t instanceof WallTile && !(t instanceof BorderTile) && t.isSolid() && tile(tx, ty + 1) == null) {
                    int h = (tx * 73856093) ^ (ty * 19349663);
                    h = (h ^ (h >>> 13)) & 0xffff;
                    if (h % 100 < 34 && !occupied(tx, ty + 1)) {
                        decor.add(new Decor(tx, ty, info.theme, h % com.siphon.ui.Art.DECOR_KINDS, 0.75f + (h % 5) * 0.12f));
                    }
                }
            }
        }
    }

    /**
     * Finds the doors on both sides of a boss, opens the way in, and makes the sources inside refill themselves.
     *
     * @param b the boss
     */
    private void setUpArena(Boss b) {
        int bx = (int) (b.centerX() / Tuning.TILE);
        int left = 0;
        int right = width - 1;
        for (GateTile d : arenaDoors) {
            int dx = (int) (d.getX() / Tuning.TILE);
            if (dx < bx && dx > left) {
                left = dx;
            }
            if (dx > bx && dx < right) {
                right = dx;
            }
        }
        for (GateTile d : arenaDoors) {
            if ((int) (d.getX() / Tuning.TILE) == left) {
                d.setOpen(true);
            }
        }
        b.setArena((left + 1) * Tuning.TILE, right * Tuning.TILE, b.getY());
        for (PowerSource src : sources) {
            if (b.inArena(src.centerX())) {
                src.setRenewable();
            }
        }
    }

    /** Starts a boss fight when Wren walks into its arena, and shuts the door behind her. */
    private void updateArenas() {
        if (player == null) {
            return;
        }
        for (Boss b : bosses) {
            if (!b.isAwake() && !b.isDefeated() && player.getX() > b.getArenaLeft() + Tuning.TILE * 1.5f
                    && player.getX() + player.getWidth() < b.getArenaRight()) {
                setDoors(b, true, false);
                b.wake(this);
                shake(0.3f);
            }
        }
    }

    /**
     * Opens or shuts the doors of a boss's arena.
     *
     * @param b       the boss
     * @param left    true to act on the left door, false for the right one
     * @param open    true to open
     */
    private void setDoors(Boss b, boolean left, boolean open) {
        float edge = left ? b.getArenaLeft() - Tuning.TILE : b.getArenaRight();
        for (GateTile d : arenaDoors) {
            if (Math.abs(d.getX() - edge) < 1f) {
                d.setOpen(open);
            }
        }
        refreshEdges();
    }

    /**
     * Called by a boss when it is beaten: the doors open and its shots vanish.
     *
     * @param b the boss
     */
    public void bossDefeated(Boss b) {
        absorbFrom = b;
        setDoors(b, true, true);
        setDoors(b, false, true);
        bossShots.clear();
        for (Crate c : crates) {
            if (b.inArena(c.centerX()) && !c.isLocked()) {
                c.sendHome(this);
            }
        }
        for (ArenaLamp l : lamps) {
            if (b.inArena(l.centerX())) {
                l.ignite(this);
            }
        }
    }

    /**
     * Returns the boss just beaten, once, so the screen can play the absorb cutscene.
     *
     * @return the boss, or null
     */
    public Boss takeAbsorb() {
        Boss b = absorbFrom;
        absorbFrom = null;
        return b;
    }

    /** @return the boss being fought right now, or null */
    public Boss activeBoss() {
        for (Boss b : bosses) {
            if (b.isAwake() && !b.isDefeated()) {
                return b;
            }
        }
        return null;
    }

    /**
     * Asks the game screen to shake the camera.
     *
     * @param amount seconds of shake
     */
    public void shake(float amount) {
        shakeRequest = Math.max(shakeRequest, amount);
    }

    /**
     * Returns and clears the requested shake.
     *
     * @return seconds of shake
     */
    public float takeShake() {
        float v = shakeRequest;
        shakeRequest = 0;
        return v;
    }

    /**
     * Tells whether a gameplay object already sits in a cell (decorations keep clear of them).
     *
     * @param tx column
     * @param ty row
     * @return true if something else is there
     */
    private boolean occupied(int tx, int ty) {
        float cx = tx * Tuning.TILE + Tuning.TILE / 2f;
        float cy = ty * Tuning.TILE + Tuning.TILE / 2f;
        List<com.siphon.entities.GameObject> all = new ArrayList<>();
        all.addAll(traps);
        all.addAll(pickups);
        all.addAll(enemies);
        all.addAll(crates);
        all.addAll(plates);
        all.addAll(sources);
        all.addAll(lamps);
        all.addAll(bossScreens);
        if (exit != null) {
            all.add(exit);
        }
        for (com.siphon.entities.GameObject o : all) {
            if (Math.abs(o.centerX() - cx) < Tuning.TILE * 0.9f && Math.abs(o.centerY() - cy) < Tuning.TILE * 1.2f) {
                return true;
            }
        }
        return entryX > 0 && Math.abs(entryX + 16 - cx) < Tuning.TILE && Math.abs(entryY - cy) < Tuning.TILE * 1.5f;
    }

    /** Marks which wall tiles face open water on each side so edges and caps can be drawn. */
    private void refreshEdges() {
        for (int tx = 0; tx < width; tx++) {
            for (int ty = 0; ty < height; ty++) {
                Tile t = tiles[tx][ty];
                if (t instanceof com.siphon.entities.WaterTile) {
                    ((com.siphon.entities.WaterTile) t).setDeep(tile(tx, ty + 1) instanceof com.siphon.entities.WaterTile);
                }
                if (t != null) {
                    Tile above = tile(tx, ty + 1);
                    t.setExposedTop(above == null || !above.isSolid());
                    t.setOpenSides(isOpen(tx - 1, ty), isOpen(tx + 1, ty), isOpen(tx, ty - 1) && ty > 0);
                    int depth = 0;
                    while (depth < 6 && tile(tx, ty + depth + 1) != null && tile(tx, ty + depth + 1).isSolid()) {
                        depth++;
                    }
                    t.setDepth(depth);
                }
            }
        }
    }

    /**
     * Tells whether a cell is open air (no solid tile).
     *
     * @param tx column
     * @param ty row
     * @return true if open
     */
    private boolean isOpen(int tx, int ty) {
        Tile t = tile(tx, ty);
        return tx >= 0 && tx < width && (t == null || !t.isSolid());
    }

    /**
     * Updates every moving object. The player is updated separately by the game screen.
     *
     * @param dt seconds since the last frame
     */
    public void update(float dt) {
        for (MovingPlatform p : platforms) {
            p.update(dt, this);
        }
        for (Crate c : crates) {
            c.update(dt, this);
        }
        for (Plate p : plates) {
            p.update(dt, this);
        }
        updateGates();
        updateArenas();
        for (ArenaLamp l : lamps) {
            l.update(dt, this);
        }
        for (BossShot b : bossShots) {
            b.update(dt, this);
        }
        bossShots.removeIf(b -> !b.isAlive());
        if (decoy != null) {
            decoy.update(dt, this);
            if (!decoy.isAlive()) {
                decoy = null;
            }
        }
        for (Enemy e : enemies) {
            e.update(dt, this);
        }
        clock += dt;
        for (com.siphon.entities.WaterTile w : water) {
            w.tick(dt, this);
        }
        for (PowerSource src : sources) {
            src.update(dt, this);
        }
        for (Trap t : traps) {
            t.update(dt, this);
        }
        enemies.removeIf(Enemy::isRemoved);
        for (Fireball f : fireballs) {
            f.update(dt, this);
        }
        fireballs.removeIf(f -> !f.isAlive());
        exit.update(dt, this);
        particles.update(dt);
    }

    /**
     * Draws every tile in view and every object.
     *
     * @param batch sprite batch that is already begun
     * @param art   textures
     * @param time  seconds since the level started
     * @param view  visible area in world pixels
     */
    public void render(SpriteBatch batch, Art art, float time, Rectangle view) {
        int x0 = Math.max(0, (int) (view.x / Tuning.TILE) - 1);
        int x1 = Math.min(width - 1, (int) ((view.x + view.width) / Tuning.TILE) + 1);
        int y0 = Math.max(0, (int) (view.y / Tuning.TILE) - 1);
        int y1 = Math.min(height - 1, (int) ((view.y + view.height) / Tuning.TILE) + 1);
        for (int tx = x0; tx <= x1; tx++) {
            for (int ty = y0; ty <= y1; ty++) {
                Tile t = tiles[tx][ty];
                if (t != null) {
                    t.render(batch, art, time);
                }
            }
        }
        for (Decor d : decor) {
            if (d.getX() + 80 > view.x && d.getX() - 80 < view.x + view.width) {
                d.render(batch, art, time);
            }
        }
        List<GameObject> all = new ArrayList<>();
        all.addAll(lamps);
        all.addAll(bossScreens);
        all.addAll(sources);
        all.addAll(plates);
        all.addAll(traps);
        all.addAll(pickups);
        all.addAll(platforms);
        all.addAll(crates);
        all.addAll(enemies);
        all.add(exit);
        all.addAll(fireballs);
        if (decoy != null) {
            all.add(decoy);
        }
        all.addAll(bossShots);
        for (GameObject o : all) {
            if (o.getX() + o.getWidth() + 80 > view.x && o.getX() - 80 < view.x + view.width) {
                o.render(batch, art, time);
            }
        }
    }

    /**
     * Counts the bottled sparks (canisters that are not the key).
     *
     * @return number of bottled sparks
     */
    public int countBottled() {
        int n = 0;
        for (Pickup p : pickups) {
            if (p instanceof com.siphon.entities.Canister && !((com.siphon.entities.Canister) p).isKey()) {
                n++;
            }
        }
        return n;
    }

    /** @return seconds since the level started */
    public float getClock() {
        return clock;
    }

    /**
     * Posts a short message for the HUD to show.
     *
     * @param text message
     */
    public void announce(String text) {
        announcement = text;
    }

    /**
     * Returns and clears the pending announcement.
     *
     * @return message or null
     */
    public String takeAnnouncement() {
        String a = announcement;
        announcement = null;
        return a;
    }

    /**
     * Sets the entrance.
     *
     * @param x entrance x in pixels
     * @param y entrance y in pixels
     */
    public void setEntry(float x, float y) {
        entryX = x;
        entryY = y;
    }

    /** @return entrance x */
    public float getEntryX() {
        return entryX;
    }

    /** @return entrance y */
    public float getEntryY() {
        return entryY;
    }

    /**
     * Sets the exit.
     *
     * @param exit the exit clam
     */
    public void setExit(Exit exit) {
        this.exit = exit;
    }

    /** @return the exit */
    public Exit getExit() {
        return exit;
    }

    /**
     * Attaches the player so enemies can find them.
     *
     * @param player the player
     */
    public void setPlayer(Wren player) {
        this.player = player;
    }

    /** @return the player */
    public Wren getPlayer() {
        return player;
    }

    /** @return static level description */
    public LevelInfo getInfo() {
        return info;
    }

    /** @return level width in pixels */
    public float pixelWidth() {
        return width * Tuning.TILE;
    }

    /** @return level height in pixels */
    public float pixelHeight() {
        return height * Tuning.TILE;
    }

    /**
     * Counts the enemies that are attack enemies (used by tests and the README stats).
     *
     * @return number of attack enemies
     */
    public int countAttackEnemies() {
        int n = 0;
        for (Enemy e : enemies) {
            if (e instanceof AttackEnemy) {
                n++;
            }
        }
        return n;
    }
}
