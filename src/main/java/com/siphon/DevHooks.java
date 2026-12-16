package com.siphon;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.siphon.entities.BarricadeTile;
import com.siphon.entities.PowerSource;
import com.siphon.entities.Enemy;
import com.siphon.entities.GrateTile;
import com.siphon.entities.Tile;
import com.siphon.entities.Wren;
import com.siphon.map.Level;
import com.siphon.map.LevelInfo;
import com.siphon.save.Controls;
import com.siphon.save.Settings.Action;
import com.siphon.screens.MainMenuScreen;
import com.siphon.screens.StoryScreen;
import com.siphon.screens.GameScreen;
import com.siphon.screens.HowToScreen;
import com.siphon.screens.LeaderboardScreen;
import com.siphon.screens.LevelSelectScreen;
import com.siphon.screens.SettingsScreen;
import java.util.ArrayList;
import java.util.List;

/**
 * Developer-only switches for automated testing. They do nothing unless passed on the command line:
 * {@code --level N --screen menu|story|levels|settings|board --bot right --shot frame:path[,frame:path] --quit N}.
 */
public final class DevHooks {
    /** Level to start in, or 0. */
    private static int level;
    /** Menu screen to open, or null. */
    private static String screen;
    /** Name of the scripted bot, or null. */
    private static String bot;
    /** Frame to quit on, or -1. */
    private static int quitFrame = -1;
    /** Frames between position logs while keys or the bot drive Wren. */
    private static int logEvery = 30;
    /** Frames at which to take screenshots. */
    private static final List<Integer> SHOT_FRAMES = new ArrayList<>();
    /** File paths for the screenshots. */
    private static final List<String> SHOT_PATHS = new ArrayList<>();
    /** Frames since the game started. */
    private static int frame;
    /** Tile position to teleport to, or null. */
    private static int[] teleportTo;
    /** Frame at which to open the pause menu, or -1. */
    private static int pauseFrame = -1;
    /** Scripted key events: frame, action, mode (d = down, u = up, t = tap). */
    private static final List<String[]> KEYS = new ArrayList<>();
    /** True to keep Wren alive for reachability tests. */
    private static boolean god;
    /** Frame at which the active boss is knocked out at once, or -1. */
    private static int killFrame = -1;
    /** Seconds since the bot's last burst. */
    private static float botTimer;

    /** Not instantiable. */
    private DevHooks() {
    }

    /**
     * Parses the command line.
     *
     * @param args program arguments
     */
    public static void parse(String[] args) {
        for (int i = 0; i + 1 < args.length; i += 2) {
            String v = args[i + 1];
            switch (args[i]) {
                case "--level":
                    level = Integer.parseInt(v);
                    break;
                case "--screen":
                    screen = v;
                    break;
                case "--at":
                    String[] xy = v.split(",");
                    teleportTo = new int[] {Integer.parseInt(xy[0]), Integer.parseInt(xy[1])};
                    break;
                case "--pause":
                    pauseFrame = Integer.parseInt(v);
                    break;
                case "--bot":
                    bot = v;
                    break;
                case "--keys":
                    for (String k : v.split(",")) {
                        KEYS.add(k.split(":"));
                    }
                    break;
                case "--log":
                    logEvery = Math.max(1, Integer.parseInt(v));
                    break;
                case "--killboss":
                    killFrame = Integer.parseInt(v);
                    break;
                case "--god":
                    god = true;
                    break;
                case "--quit":
                    quitFrame = Integer.parseInt(v);
                    break;
                case "--shot":
                    for (String s : v.split(",")) {
                        String[] p = s.split(":", 2);
                        SHOT_FRAMES.add(Integer.parseInt(p[0]));
                        SHOT_PATHS.add(p[1]);
                    }
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * Applies the start-up switches once the game exists.
     *
     * @param game the game
     */
    public static void start(SiphonGame game) {
        if (level > 0) {
            game.save.unlocked = 4;
            game.setScreen(new GameScreen(game, LevelInfo.values()[level - 1]));
        } else if ("story".equals(screen)) {
            game.setScreen(new StoryScreen(game));
        } else if ("menu".equals(screen)) {
            game.setScreen(new MainMenuScreen(game));
        } else if ("levels".equals(screen)) {
            game.setScreen(new LevelSelectScreen(game));
        } else if ("settings".equals(screen)) {
            game.setScreen(new SettingsScreen(game, game.getScreen()));
        } else if ("howto".equals(screen) || "magnet".equals(screen) || "frost".equals(screen)
                || "static".equals(screen)) {
            int page = "magnet".equals(screen) ? 1 : "frost".equals(screen) ? 2 : "static".equals(screen) ? 3 : 0;
            game.setScreen(new HowToScreen(game, new MainMenuScreen(game)).startOn(page));
        } else if ("board".equals(screen)) {
            game.setScreen(new LeaderboardScreen(game));
        } else if ("dumpart".equals(screen)) {
            dumpArt(game);
            Gdx.app.exit();
        }
    }

    /**
     * Saves every texture as a PNG in art-reference/ (the file names are the keys that assets/art/ overrides use).
     *
     * @param game the game
     */
    private static void dumpArt(SiphonGame game) {
        com.badlogic.gdx.graphics.g2d.SpriteBatch batch = new com.badlogic.gdx.graphics.g2d.SpriteBatch();
        java.util.Map<String, com.badlogic.gdx.graphics.g2d.TextureRegion> all = new java.util.TreeMap<>();
        for (String key : game.art.keys()) {
            all.put(key, game.art.region(key));
        }
        for (String key : game.art.animationKeys()) {
            all.remove(key);
            com.badlogic.gdx.graphics.g2d.TextureRegion[] frames = game.art.frames(key);
            for (int i = 0; i < frames.length; i++) {
                all.put(key + "_" + i, frames[i]);
            }
        }
        for (java.util.Map.Entry<String, com.badlogic.gdx.graphics.g2d.TextureRegion> e : all.entrySet()) {
            String key = e.getKey();
            com.badlogic.gdx.graphics.g2d.TextureRegion r = e.getValue();
            int w = r.getRegionWidth();
            int h = r.getRegionHeight();
            com.badlogic.gdx.graphics.glutils.FrameBuffer fbo = new com.badlogic.gdx.graphics.glutils.FrameBuffer(
                    com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888, w, h, false);
            fbo.begin();
            Gdx.gl.glClearColor(0, 0, 0, 0);
            Gdx.gl.glClear(com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT);
            batch.getProjectionMatrix().setToOrtho2D(0, 0, w, h);
            batch.begin();
            batch.disableBlending();
            batch.draw(r, 0, 0, w, h);
            batch.end();
            com.badlogic.gdx.graphics.Pixmap pm = com.badlogic.gdx.graphics.Pixmap.createFromFrameBuffer(0, 0, w, h);
            fbo.end();
            com.badlogic.gdx.graphics.Pixmap flipped = new com.badlogic.gdx.graphics.Pixmap(w, h, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
            for (int y = 0; y < h; y++) {
                flipped.drawPixmap(pm, 0, y, 0, h - 1 - y, w, 1);
            }
            com.badlogic.gdx.graphics.PixmapIO.writePNG(Gdx.files.local("art-reference/" + key + ".png"), flipped);
            pm.dispose();
            flipped.dispose();
            fbo.dispose();
        }
        batch.dispose();
    }

    /**
     * Runs after every frame: drives the bot, takes screenshots and quits when asked.
     *
     * @param game the game
     */
    public static void afterFrame(SiphonGame game) {
        frame++;
        if (teleportTo != null && frame == 2 && game.getScreen() instanceof GameScreen) {
            ((GameScreen) game.getScreen()).getPlayer().teleport(teleportTo[0] * Tuning.TILE, teleportTo[1] * Tuning.TILE);
        }
        if (frame == pauseFrame && game.getScreen() instanceof GameScreen) {
            ((GameScreen) game.getScreen()).openPauseMenu();
        }
        if (!KEYS.isEmpty() && frame % logEvery == 0 && game.getScreen() instanceof GameScreen) {
            Wren w = ((GameScreen) game.getScreen()).getPlayer();
            com.siphon.entities.Boss boss = ((GameScreen) game.getScreen()).getLevel().activeBoss();
            String fight = boss == null ? "" : String.format(" boss=%s hp=%d bx=%.0f by=%.0f%s", boss.getName(), boss.getHealth(), boss.getX(), boss.getY(), boss.isFrozen() ? " FROZEN" : "");
            Gdx.app.log("DevHooks", String.format("f%d x=%.0f y=%.0f hearts=%d ember=%.0f key=%b%s", frame, w.getX(), w.getY(),
                    w.getHearts(), w.getCharge(com.siphon.entities.Power.EMBER), w.hasKey(), fight));
        }
        if (frame == killFrame && game.getScreen() instanceof GameScreen) {
            GameScreen gs = (GameScreen) game.getScreen();
            com.siphon.entities.Boss b = gs.getLevel().activeBoss();
            if (b != null) {
                b.damage(gs.getLevel(), b.getHealth());
            }
        }
        if (god && game.getScreen() instanceof GameScreen) {
            ((GameScreen) game.getScreen()).getPlayer().heal();
            ((GameScreen) game.getScreen()).autoResolveChoice();
        }
        for (String[] k : KEYS) {
            if (Integer.parseInt(k[0]) == frame) {
                Action a = Action.valueOf(k[1]);
                if ("t".equals(k[2])) {
                    Controls.tap(a);
                } else {
                    Controls.script(a, "d".equals(k[2]));
                }
            }
        }
        if (bot != null && game.getScreen() instanceof GameScreen) {
            runBot((GameScreen) game.getScreen());
        }
        for (int i = 0; i < SHOT_FRAMES.size(); i++) {
            if (SHOT_FRAMES.get(i) == frame) {
                Pixmap pm = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
                PixmapIO.writePNG(Gdx.files.absolute(SHOT_PATHS.get(i)), flipped(pm));
                pm.dispose();
            }
        }
        if (frame == quitFrame) {
            if (game.getScreen() instanceof GameScreen) {
                Wren p = ((GameScreen) game.getScreen()).getPlayer();
                Gdx.app.log("DevHooks", String.format("player at %.0f,%.0f hearts %d ember %.0f key %b",
                        p.getX(), p.getY(), p.getHearts(), p.getCharge(com.siphon.entities.Power.EMBER), p.hasKey()));
            } else {
                Gdx.app.log("DevHooks", "screen " + game.getScreen().getClass().getSimpleName());
            }
            Gdx.app.exit();
        }
    }

    /**
     * Frame buffer reads come out upside down, so flip the rows before saving.
     *
     * @param src the captured pixmap
     * @return a new, upright pixmap
     */
    private static Pixmap flipped(Pixmap src) {
        Pixmap out = new Pixmap(src.getWidth(), src.getHeight(), src.getFormat());
        for (int y = 0; y < src.getHeight(); y++) {
            out.drawPixmap(src, 0, y, 0, src.getHeight() - 1 - y, src.getWidth(), 1);
        }
        for (int y = 0; y < out.getHeight(); y++) {
            for (int x = 0; x < out.getWidth(); x++) {
                out.drawPixel(x, y, out.getPixel(x, y) | 0xFF);
            }
        }
        return out;
    }

    /**
     * Simple scripted player that runs right, jumps gaps and walls, drains blocking chimneys, dashes through grates
     * and burns barricades. Used to check that levels can be finished.
     *
     * @param screen the running game screen
     */
    private static void runBot(GameScreen screen) {
        Wren p = screen.getPlayer();
        Level lvl = screen.getLevel();
        botTimer += Gdx.graphics.getDeltaTime();
        int front = (int) Math.floor((p.getX() + p.getWidth() + 6) / Tuning.TILE);
        int row = (int) Math.floor((p.getY() + 4) / Tuning.TILE);
        boolean draining = false;
        for (PowerSource src : lvl.sources) {
            if (src.isActive() && src.getKind() == PowerSource.Kind.CHIMNEY && src.centerX() > p.centerX()
                    && src.centerX() - p.centerX() < 150) {
                if (src.centerX() - p.centerX() < 88) {
                    draining = true;
                    Controls.script(Action.DRAIN, true);
                }
            }
        }
        if (!draining) {
            Controls.script(Action.DRAIN, false);
        }
        Controls.script(Action.RIGHT, !draining);
        if (draining) {
            return;
        }
        Tile t0 = lvl.tile(front, row);
        Tile t1 = lvl.tile(front, row + 1);
        boolean blockedAhead = (t0 != null && t0.isSolid()) || (t1 != null && t1.isSolid());
        boolean grate = t0 instanceof GrateTile || t1 instanceof GrateTile;
        for (com.siphon.entities.Trap t : lvl.traps) {
            if (t instanceof com.siphon.entities.LiveFence && t.getX() > p.getX() && t.getX() - (p.getX() + p.getWidth()) < 40) {
                grate = true;
            }
        }
        boolean barricade = t0 instanceof BarricadeTile || t1 instanceof BarricadeTile;
        if (grate && botTimer > 0.3f) {
            Controls.tap(Action.DASH);
            botTimer = 0;
        } else if (barricade && botTimer > 0.4f) {
            Controls.tap(Action.FIRE);
            botTimer = 0;
        } else if (p.isOnGround() && !grate && !barricade) {
            boolean gap = !lvl.isStandable(front, row - 1) && !lvl.isStandable(front + 1, row - 1);
            boolean enemy = false;
            for (Enemy e : lvl.enemies) {
                if (e.centerX() > p.centerX() && e.centerX() - p.centerX() < 110 && Math.abs(e.centerY() - p.centerY()) < 80) {
                    enemy = true;
                }
            }
            if (gap || blockedAhead || enemy) {
                Controls.tap(Action.JUMP);
            }
        }
        Controls.script(Action.JUMP, !p.isOnGround());
    }
}
