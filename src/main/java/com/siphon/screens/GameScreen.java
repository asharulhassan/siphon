package com.siphon.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.siphon.SiphonGame;
import com.siphon.Tuning;
import com.siphon.audio.Audio;
import com.siphon.entities.Boss;
import com.siphon.entities.BossShot;
import com.siphon.entities.Canister;
import com.siphon.entities.PowerSource;
import com.siphon.entities.Enemy;
import com.siphon.entities.Pickup;
import com.siphon.entities.Trap;
import com.siphon.entities.Wren;
import com.siphon.map.Level;
import com.siphon.entities.Power;
import com.siphon.map.LevelInfo;
import com.siphon.map.LevelLoader;
import com.siphon.save.Controls;
import com.siphon.save.Rating;
import com.siphon.save.Settings.Action;
import com.siphon.ui.Hud;
import com.siphon.ui.Ui;

/** Plays one level: updates Wren and the level, handles every collision, draws the world and the HUD. */
public class GameScreen implements Screen {
    /** What the screen is doing. */
    private enum State {
        /** Normal play. */
        PLAYING,
        /** Esc menu open: nothing moves. */
        PAUSED,
        /** Wren is out of hearts. */
        DYING,
        /** Wren reached the open exit. */
        FINISHING,
        /** The free-or-drain choice is open: nothing moves. */
        CHOICE,
        /** Cutscene: Wren absorbs the spark of a beaten boss. */
        ABSORB
    }

    /** One-line guide to each power, shown after it is absorbed. */
    private static final String[] POWER_HELP = {
        "Shift dashes as smoke, F throws fire, hold E to drain flames.",
        "Shift pushes and F pulls crates and drones. Jump onto steel to cling. Drain pylons.",
        "Shift freezes water into a bridge, F throws ice. Drain water tanks.",
        "Shift blinks through walls, F drops a decoy, hold Down to cloak. Drain screens."
    };
    /** Boss whose spark the absorb cutscene is showing. */
    private Boss absorbBoss;
    /** True once the cutscene has handed the power over. */
    private boolean absorbed;
    /** The game. */
    private final SiphonGame game;
    /** Which level. */
    private final LevelInfo info;
    /** The loaded level. */
    private Level level;
    /** The player. */
    private Wren wren;
    /** World camera. */
    private final OrthographicCamera camera = new OrthographicCamera();
    /** World viewport. */
    private final ExtendViewport viewport = new ExtendViewport(Tuning.VIEW_W, Tuning.VIEW_H, camera);
    /** Sprite batch. */
    private final SpriteBatch batch = new SpriteBatch();
    /** HUD. */
    private final Hud hud;
    /** In-world teaching cards. */
    private final com.siphon.ui.Coach coach;
    /** Pause menu. */
    private final Stage pauseStage = new Stage(new ExtendViewport(Tuning.VIEW_W, Tuning.VIEW_H));
    /** Free-or-drain choice. */
    private final Stage choiceStage = new Stage(new ExtendViewport(Tuning.VIEW_W, Tuning.VIEW_H));
    /** Current state. */
    private State state = State.PLAYING;
    /** Play time in seconds (not counting pauses). */
    private float time;
    /** Time spent in the current state. */
    private float stateTime;
    /** Camera zoom. */
    private float zoom = 1f;
    /** Time until the next "locked" message may show. */
    private float lockedCooldown;
    /** Remaining screen shake. */
    private float shake;
    /** Hearts last frame, to detect damage. */
    private int lastHearts;
    /** The canister the choice dialog is about. */
    private Canister choosing;
    /** Height in HUD units of a parallax layer at scale 1 (any image resolution is fitted to it). */
    private static final float LAYER_HEIGHT = 240f;
    /** Visible world area. */
    private final Rectangle view = new Rectangle();
    /** Blackout's darkness. */
    private final com.siphon.ui.Darkness darkness = new com.siphon.ui.Darkness();
    /** How dark the world is, from 0 to 1. */
    private float dark;

    /**
     * Creates the screen and loads the level.
     *
     * @param game the game
     * @param info the level
     */
    public GameScreen(SiphonGame game, LevelInfo info) {
        this.game = game;
        this.info = info;
        this.hud = new Hud(game.art);
        this.coach = new com.siphon.ui.Coach(game.art);
        restart();
    }

    /** Loads the level afresh and puts Wren at the entrance. */
    private void restart() {
        level = LevelLoader.load(info);
        wren = new Wren(level.getEntryX(), level.getEntryY());
        wren.restore(game.save.powers | districtPowers(info), game.save.emberTier);
        level.setPlayer(wren);
        time = 0;
        shake = 0;
        lastHearts = wren.getHearts();
        state = State.PLAYING;
        stateTime = 0;
        camera.position.set(wren.centerX(), wren.centerY(), 0);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        followPlayer(true);
        hud.configure(game.save, level.countBottled() + level.bosses.size());
        dark = 0;
        String boss = level.bosses.isEmpty() ? "" : "BOSS  " + level.bosses.get(level.bosses.size() - 1).getName();
        hud.intro("DISTRICT " + (info.ordinal() + 1), info.title.toUpperCase(), boss,
                info.theme.neon, 2.8f);
        hud.toastLater(info.hint, 2.8f, 6f);
        buildPauseMenu();
    }

    /** Builds the Esc menu. */
    private void buildPauseMenu() {
        pauseStage.clear();
        Table card = card();
        card.add(Ui.label("PAUSED", "title")).padBottom(18).row();
        card.add(Ui.button("Resume", this::closePauseMenu)).width(280).pad(5).row();
        card.add(Ui.button("Restart level", () -> {
            Audio.music(info.music);
            restart();
        })).width(280).pad(5).row();
        card.add(Ui.button("How to play", () -> game.setScreen(new HowToScreen(game, this)))).width(280).pad(5).row();
        card.add(Ui.button("Settings / keys", () -> game.setScreen(new SettingsScreen(game, this)))).width(280).pad(5).row();
        card.add(Ui.button("District map", () -> game.setScreen(new LevelSelectScreen(game)))).width(280).pad(5).row();
        card.add(Ui.button("Main menu", () -> game.setScreen(new MainMenuScreen(game)))).width(280).pad(5).row();
        pauseStage.addActor(centered(card));
    }

    /**
     * Creates a panel card.
     *
     * @return the card
     */
    private Table card() {
        Table card = new Table();
        card.setBackground(Ui.panel());
        card.pad(30, 50, 34, 50);
        return card;
    }

    /**
     * Wraps a card in a dimmed full-screen table.
     *
     * @param card the card
     * @return the wrapper
     */
    private Table centered(Table card) {
        Table t = new Table();
        t.setFillParent(true);
        t.setBackground(new TextureRegionDrawable(game.art.region("white")).tint(new Color(0f, 0.01f, 0.05f, 0.62f)));
        t.add(card);
        return t;
    }

    /**
     * Opens the free-or-drain dialog for a canister.
     *
     * @param c the canister
     */
    private void openChoice(Canister c) {
        choosing = c;
        state = State.CHOICE;
        choiceStage.clear();
        Table card = card();
        card.add(Ui.label("A BOTTLED SPARK", "title")).padBottom(10).row();
        card.add(Ui.paragraph("Someone's spark is trapped in this canister. Free them and they will help you later. "
                + "Drain it and Ember grows stronger now.")).width(520).padBottom(16).row();
        card.add(Ui.button("Free the spark  (+1 heart, karma +1)", () -> resolveChoice(true))).width(420).pad(4).row();
        card.add(Ui.button("Drain it  (Ember tier up, karma -1)", () -> resolveChoice(false))).width(420).pad(4).row();
        choiceStage.addActor(centered(card));
        Gdx.input.setInputProcessor(choiceStage);
    }

    /**
     * Applies the player's choice.
     *
     * @param free true to free the spark, false to drain it
     */
    private void resolveChoice(boolean free) {
        if (free) {
            choosing.free(wren, level);
        } else {
            choosing.drain(wren, level);
        }
        Audio.sfx("pickup");
        choosing = null;
        state = State.PLAYING;
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void show() {
        if (state == State.PAUSED) {
            Gdx.input.setInputProcessor(pauseStage);
        } else {
            Gdx.input.setInputProcessor(state == State.CHOICE ? choiceStage : null);
            Audio.music(info.music);
        }
    }

    /** Closes the Esc menu and resumes. */
    private void closePauseMenu() {
        state = State.PLAYING;
        Gdx.input.setInputProcessor(null);
        Audio.resumeMusic();
    }

    /** Opens the Esc menu and pauses everything, including the music. */
    public void openPauseMenu() {
        state = State.PAUSED;
        Gdx.input.setInputProcessor(pauseStage);
        Audio.pauseMusic();
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 1f / 30f);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (state == State.PLAYING) {
                openPauseMenu();
            } else if (state == State.PAUSED) {
                closePauseMenu();
            }
        }
        if (state == State.PLAYING || state == State.DYING || state == State.FINISHING) {
            update(dt);
        } else if (state == State.ABSORB) {
            updateAbsorb(dt);
        }
        Controls.endFrame();
        draw();
        if (state == State.PAUSED) {
            pauseStage.getViewport().apply();
            pauseStage.act(delta);
            pauseStage.draw();
        } else if (state == State.CHOICE) {
            choiceStage.getViewport().apply();
            choiceStage.act(delta);
            choiceStage.draw();
        }
    }

    /**
     * Advances the simulation.
     *
     * @param dt seconds
     */
    private void update(float dt) {
        hud.update(dt);
        if (state == State.DYING || state == State.FINISHING) {
            stateTime += dt;
            level.update(dt);
            if (state == State.DYING && stateTime > 1.4f) {
                Boss boss = level.activeBoss();
                if (boss != null) {
                    retryArena(boss);
                } else {
                    gameOver();
                }
            } else if (state == State.FINISHING && stateTime > 1.0f) {
                finishLevel();
            }
            return;
        }
        time += dt;
        lockedCooldown -= dt;
        handleZoom(dt);
        level.update(dt);
        wren.update(dt, level);
        collide();
        coach.update(wren, level, dt);
        String msg = level.takeAnnouncement();
        if (msg != null) {
            hud.toast(msg, Math.max(3f, msg.length() / 16f));
        }
        if (wren.isDead()) {
            state = State.DYING;
            stateTime = 0;
            Audio.stopMusic();
            Audio.sfx("lifelost");
        }
        if (wren.getHearts() < lastHearts) {
            shake = 0.35f;
        }
        shake = Math.max(shake, level.takeShake());
        Boss boss = level.activeBoss();
        float wantDark = boss != null && boss.lightsOut() ? 1f : 0f;
        dark += MathUtils.clamp(wantDark - dark, -dt * 0.8f, dt * 1.5f);
        lastHearts = wren.getHearts();
        shake = Math.max(0, shake - dt);
        followPlayer(false);
        Boss beaten = level.takeAbsorb();
        if (beaten != null && beaten.grants() != null && (wren.getOwned() & beaten.grants().bit()) == 0) {
            absorbBoss = beaten;
            state = State.ABSORB;
            stateTime = 0;
            absorbed = false;
            wren.setAbsorbing(true);
            Audio.sfx("drain");
        }
    }

    /**
     * Plays the absorb cutscene: the camera frames Wren and the beaten boss, the boss's stolen spark streams into her,
     * and the new power is announced with its keys. Nothing else moves.
     *
     * @param dt seconds
     */
    private void updateAbsorb(float dt) {
        stateTime += dt;
        hud.update(dt);
        level.particles.update(dt);
        absorbBoss.update(dt, level);
        Power p = absorbBoss.grants();
        float bx = absorbBoss.centerX();
        float by = absorbBoss.getY() + 40;
        float k = Math.min(1f, dt * 3f);
        camera.position.x += ((bx + wren.centerX()) / 2f - camera.position.x) * k;
        camera.position.y += (wren.centerY() + 40 - camera.position.y) * k;
        camera.zoom += (0.8f - camera.zoom) * k;
        if (stateTime > 0.6f && stateTime < 2.6f) {
            level.particles.drain(bx, by, wren.centerX(), wren.centerY());
            if (MathUtils.random() < 0.5f) {
                level.particles.sparkle(bx + MathUtils.random(-20, 20), by + MathUtils.random(-20, 20), p.color, 2);
            }
        }
        if (!absorbed && stateTime > 2.6f) {
            absorbed = true;
            wren.absorb(p);
            level.particles.sparkle(wren.centerX(), wren.centerY(), p.color, 40);
            shake = 0.4f;
            Audio.sfx("key");
            com.siphon.save.Settings s = com.siphon.save.Settings.get();
            String slot = s.keyName(com.siphon.save.Settings.Action.values()[com.siphon.save.Settings.Action.POWER_1.ordinal() + p.ordinal()]).toUpperCase();
            hud.intro("SPARK ABSORBED  \u00b7  " + absorbBoss.getName() + "'S STOLEN POWER", p.label.toUpperCase(),
                    "PRESS " + slot + " TO USE IT   \u00b7   " + s.keyName(com.siphon.save.Settings.Action.POWER).toUpperCase()
                            + " CYCLES POWERS", p.color, 3.4f);
        }
        if (stateTime > 6.2f) {
            wren.setAbsorbing(false);
            camera.zoom = zoom;
            state = State.PLAYING;
            hud.toast(p.label + ": " + POWER_HELP[p.ordinal()], 6f);
        }
        shake = Math.max(0, shake - dt);
    }

    /**
     * Wren was knocked out during a boss fight: she gets up at the arena door with full hearts and the fight starts over.
     *
     * @param boss the boss
     */
    private void retryArena(Boss boss) {
        wren.revive(boss.getArenaLeft() + 12, boss.getFloorY());
        boss.reset(level);
        level.bossShots.clear();
        level.decoy = null;
        lastHearts = wren.getHearts();
        state = State.PLAYING;
        stateTime = 0;
        Audio.music(info.music);
        hud.toast("Knocked out! Wren drags herself up. The fight starts over.", 3f);
    }

    /**
     * Applies the zoom keys.
     *
     * @param dt seconds
     */
    private void handleZoom(float dt) {
        if (Controls.down(Action.ZOOM_IN)) {
            zoom -= dt * 0.8f;
        }
        if (Controls.down(Action.ZOOM_OUT)) {
            zoom += dt * 0.8f;
        }
        zoom = MathUtils.clamp(zoom, 0.55f, 1.8f);
    }

    /** Resolves Wren touching enemies, traps, fire, pickups and the exit. */
    private void collide() {
        for (Enemy e : level.enemies) {
            boolean onIceBlock = e.isFrozen() && wren.getX() < e.getX() + e.getWidth() && wren.getX() + wren.getWidth() > e.getX()
                    && wren.getY() <= e.iceTop() + 1 && wren.getY() > e.iceTop() - 18;
            if (e.isRemoved() || (!e.overlaps(wren) && !onIceBlock)) {
                continue;
            }
            if (e.isFrozen()) {
                float top = e.iceTop();
                if (wren.getVy() <= 0 && wren.getY() > top - 18) {
                    wren.landOn(top);
                }
                continue;
            }
            if (wren.getVy() < 0 && wren.getY() > e.getY() + e.getHeight() * 0.45f) {
                e.stomp(level, wren);
                wren.bounce(Controls.down(Action.JUMP));
                shake = Math.max(shake, 0.12f);
            } else if (e.isHarmful()) {
                if (wren.stunsOnDash()) {
                    e.knockOut(2.5f);
                } else {
                    e.onPlayerContact(wren);
                }
            }
        }
        for (BossShot b : level.bossShots) {
            if (b.isAlive() && b.overlaps(wren) && wren.hurt()) {
                b.pop();
            }
        }
        for (Trap t : level.traps) {
            boolean dodged = t instanceof com.siphon.entities.LaserGrid && wren.isCloaked();
            if (t.isHarmful() && !dodged && t.overlaps(wren)) {
                wren.hurt();
            }
        }
        for (PowerSource s : level.sources) {
            if (s.burns(wren)) {
                wren.hurt();
            }
        }
        for (Pickup p : level.pickups) {
            if (!p.isCollected() && p.overlaps(wren)) {
                if (p instanceof Canister && !((Canister) p).isKey()) {
                    openChoice((Canister) p);
                    return;
                }
                p.collect(wren, level);
            }
        }
        if (level.getExit().overlaps(wren)) {
            if (wren.hasKey()) {
                state = State.FINISHING;
                stateTime = 0;
                Audio.stopMusic();
                Audio.sfx("complete");
            } else if (lockedCooldown <= 0) {
                lockedCooldown = 2.5f;
                hud.toast("The gate is sealed. Find the key canister first.", 2.5f);
                Audio.sfx("locked");
            }
        }
    }

    /**
     * Eases the camera towards Wren (with a little look-ahead) so she stays near the centre, enforces the middle-80% rule as a hard limit, then keeps the camera inside the level.
     *
     * @param snap true to centre on Wren first
     */
    private void followPlayer(boolean snap) {
        camera.zoom = zoom;
        float vw = viewport.getWorldWidth() * zoom;
        float vh = viewport.getWorldHeight() * zoom;
        if (snap) {
            camera.position.set(wren.centerX(), wren.centerY(), 0);
        }
        if (!snap) {
            float ahead = wren.getFacing() * vw * 0.08f;
            float k = Math.min(1f, Gdx.graphics.getDeltaTime() * 5f);
            camera.position.x += (wren.centerX() + ahead - camera.position.x) * k;
            camera.position.y += (wren.centerY() + vh * 0.06f - camera.position.y) * k * 0.8f;
        }
        float marginX = vw * 0.1f;
        float marginY = vh * 0.1f;
        float left = camera.position.x - vw / 2f + marginX;
        float right = camera.position.x + vw / 2f - marginX;
        float bottom = camera.position.y - vh / 2f + marginY;
        float top = camera.position.y + vh / 2f - marginY;
        if (wren.centerX() < left) {
            camera.position.x -= left - wren.centerX();
        } else if (wren.centerX() > right) {
            camera.position.x += wren.centerX() - right;
        }
        if (wren.centerY() < bottom) {
            camera.position.y -= bottom - wren.centerY();
        } else if (wren.centerY() > top) {
            camera.position.y += wren.centerY() - top;
        }
        camera.position.x = clampAxis(camera.position.x, vw, level.pixelWidth());
        camera.position.y = clampAxis(camera.position.y, vh, level.pixelHeight());
        Boss boss = level.activeBoss();
        if (boss != null) {
            float lo = boss.getArenaLeft() - Tuning.TILE;
            float hi = boss.getArenaRight() + Tuning.TILE;
            camera.position.x = hi - lo > vw ? MathUtils.clamp(camera.position.x, lo + vw / 2f, hi - vw / 2f) : (lo + hi) / 2f;
        }
        camera.update();
    }

    /**
     * Keeps a camera coordinate inside the level, or centres it when the level is smaller than the view.
     *
     * @param pos       camera position
     * @param viewSize  visible size
     * @param worldSize level size
     * @return the clamped position
     */
    private static float clampAxis(float pos, float viewSize, float worldSize) {
        if (viewSize >= worldSize) {
            return worldSize / 2f;
        }
        return MathUtils.clamp(pos, viewSize / 2f, worldSize - viewSize / 2f);
    }

    /** Draws the backdrop, the world and the HUD. */
    private void draw() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        viewport.apply();
        drawBackdrop();
        float vw = camera.viewportWidth * camera.zoom;
        float vh = camera.viewportHeight * camera.zoom;
        view.set(camera.position.x - vw / 2f, camera.position.y - vh / 2f, vw, vh);
        float shakeX = shake > 0 ? MathUtils.random(-1f, 1f) * shake * 24f : 0f;
        float shakeY = shake > 0 ? MathUtils.random(-1f, 1f) * shake * 24f : 0f;
        camera.position.add(shakeX, shakeY, 0);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        level.render(batch, game.art, time, view);
        wren.render(batch, game.art, time);
        level.particles.render(batch, game.art);
        batch.end();
        if (dark > 0.01f) {
            darkness.render(batch, game.art, camera, level, wren, hud.getViewport(), dark);
            viewport.apply();
        }
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Boss b : level.bosses) {
            b.renderOverlay(batch, game.art, time);
        }
        if (!hud.isBusy()) {
            coach.render(batch, time);
        }
        batch.end();
        camera.position.sub(shakeX, shakeY, 0);
        camera.update();
        drawWeather();
        hud.render(batch, wren, level, time, camera.position.x, camera.position.y, camera.zoom);
        drawFlash();
    }

    /** Draws the sky and the two parallax skylines. */
    private void drawBackdrop() {
        hud.getViewport().apply();
        float w = hud.getViewport().getWorldWidth();
        float h = hud.getViewport().getWorldHeight();
        String name = info.theme.name();
        float camBottom = camera.position.y - camera.viewportHeight * camera.zoom / 2f;
        batch.setProjectionMatrix(hud.getViewport().getCamera().combined);
        batch.begin();
        batch.draw(game.art.region("sky_" + name), 0, 0, w, h);
        drawLayer(game.art.region("bg_far_" + name), 0.08f, camBottom, 0.12f, 0.9f, w);
        drawLayer(game.art.region("bg_near_" + name), 0.2f, camBottom, 0.2f, 0.95f, w);
        batch.setColor(1, 1, 1, 1);
        drawLayer(game.art.region("bg_mid_" + name), 0.38f, camBottom, 0.35f, 1.1f, w);
        batch.setColor(1, 1, 1, 1);
        batch.end();
    }

    /**
     * Draws one tiled parallax layer with uniform scale.
     *
     * @param region   the strip
     * @param parX     horizontal parallax factor
     * @param camBottom bottom of the camera view
     * @param parY     vertical parallax factor
     * @param scale    uniform enlargement
     * @param w        HUD width
     */
    private void drawLayer(TextureRegion region, float parX, float camBottom, float parY, float scale, float w) {
        float th = LAYER_HEIGHT * scale;
        float tw = th * region.getRegionWidth() / region.getRegionHeight();
        float x0 = -((camera.position.x * parX) % tw);
        float y = 40 - camBottom * parY;
        batch.setColor(1, 1, 1, 1);
        for (float x = x0; x < w; x += tw) {
            batch.draw(region, x, y, tw, th);
        }
    }

    /** Draws thin rain over the city and darkens the screen edges. */
    private void drawWeather() {
        hud.getViewport().apply();
        float w = hud.getViewport().getWorldWidth();
        float h = hud.getViewport().getWorldHeight();
        batch.setProjectionMatrix(hud.getViewport().getCamera().combined);
        batch.begin();
        TextureRegion white = game.art.region("white");
        float camShift = camera.position.x * 0.6f;
        for (int i = 0; i < 90; i++) {
            float speed = 620 + (i % 7) * 60;
            float x = ((i * 131.7f - time * 160f - camShift) % w + w) % w;
            float y = ((i * 71.3f - time * speed) % (h + 40) + h + 40) % (h + 40) - 20;
            batch.setColor(0.62f, 0.72f, 1f, 0.10f + (i % 3) * 0.04f);
            batch.draw(white, x, y, 0, 0, 1.5f, 14 + (i % 4) * 4, 1, 1, -12);
        }
        TextureRegion shade = game.art.region("edge_shadow");
        batch.setColor(0.01f, 0.01f, 0.05f, 1f);
        batch.draw(shade, 0, h - 120, w, 120);
        batch.draw(shade, 0, 100, w, -100);
        batch.setColor(1, 1, 1, 1);
        batch.end();
    }

    /** Draws the red damage flash over the world. */
    private void drawFlash() {
        if (wren.getHearts() < lastHearts || shake <= 0) {
            return;
        }
        hud.getViewport().apply();
        batch.setProjectionMatrix(hud.getViewport().getCamera().combined);
        batch.begin();
        batch.setColor(1f, 0.1f, 0.15f, shake * 0.8f);
        batch.draw(game.art.region("white"), 0, 0, hud.getViewport().getWorldWidth(), hud.getViewport().getWorldHeight());
        batch.setColor(1, 1, 1, 1);
        batch.end();
    }

    /** Shows the game over screen. */
    private void gameOver() {
        game.save.deaths += wren.getLivesLost();
        game.save.save();
        Audio.sfx("gameover");
        MessageScreen screen = new MessageScreen(game, "POWER OUT",
                "Wren's last heart goes dark. Helix Power keeps humming.\n\nDeaths this run: " + wren.getLivesLost());
        screen.option("Try again", () -> game.setScreen(new GameScreen(game, info)));
        screen.option("District map", () -> game.setScreen(new LevelSelectScreen(game)));
        screen.option("Main menu", () -> game.setScreen(new MainMenuScreen(game)));
        game.setScreen(screen);
    }

    /** Saves progress and shows the level complete or ending screen. */
    private void finishLevel() {
        int sparks = wren.getFreed() + wren.getDrained();
        float rating = Rating.compute(info, time, wren.getLivesLost(), sparks);
        int number = info.ordinal() + 1;
        game.save.record(number, rating, time);
        game.save.freed += wren.getFreed();
        game.save.drained += wren.getDrained();
        game.save.residue += wren.getResidue();
        game.save.deaths += wren.getLivesLost();
        game.save.emberTier = Math.max(game.save.emberTier, wren.getEmberTier());
        game.save.powers |= wren.getOwned();
        LevelInfo upcoming = info.next();
        int before = game.save.powers;
        if (upcoming != null) {
            game.save.powers |= districtPowers(upcoming);
        }
        boolean newPower = game.save.powers != before;
        game.save.unlocked = Math.max(game.save.unlocked, Math.min(LevelInfo.values().length, number + 1));
        game.save.save();
        String stats = "Rating: " + Math.round(rating) + "%  ·  " + Rating.label(rating)
                + "\nTime " + String.format("%d:%02d", (int) time / 60, (int) time % 60) + "    Hearts lost " + wren.getLivesLost()
                + "    Freed " + wren.getFreed() + "    Drained " + wren.getDrained();
        LevelInfo next = info.next();
        if (next == null) {
            Audio.sfx("victory");
            game.setScreen(new EndingScreen(game));
            return;
        }
        String gained = newPower ? "\n\nNEW POWER: " + next.reward.toUpperCase() + ". Switch powers with "
                + com.siphon.save.Settings.get().keyName(com.siphon.save.Settings.Action.POWER).toUpperCase() + "." : "";
        MessageScreen screen = new MessageScreen(game, "DISTRICT CLEAR", stats + gained + "\n\nNext: " + next.title + " — " + next.teaser);
        screen.option("Next: " + next.title, () -> game.setScreen(new GameScreen(game, next)));
        screen.option("Replay level", () -> game.setScreen(new GameScreen(game, info)));
        screen.option("District map", () -> game.setScreen(new LevelSelectScreen(game)));
        screen.option("Main menu", () -> game.setScreen(new MainMenuScreen(game)));
        game.setScreen(screen);
    }

    /**
     * Powers that a district hands Wren on arrival, so any district can be played from the map.
     * District n hands over the first n powers.
     *
     * @param district the district
     * @return bitmask of powers
     */
    private static int districtPowers(LevelInfo district) {
        int count = district.ordinal() + 1;
        return (1 << count) - 1;
    }

    /** Frees the open canister if the choice dialog is showing (used by the dev hooks). */
    public void autoResolveChoice() {
        if (state == State.CHOICE) {
            resolveChoice(true);
        }
    }

    /** @return the player (used by the dev hooks) */
    public Wren getPlayer() {
        return wren;
    }

    /** @return the level (used by the dev hooks) */
    public Level getLevel() {
        return level;
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
        hud.resize(width, height);
        pauseStage.getViewport().update(width, height, true);
        choiceStage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        batch.dispose();
        hud.dispose();
        darkness.dispose();
        pauseStage.dispose();
        choiceStage.dispose();
    }
}
