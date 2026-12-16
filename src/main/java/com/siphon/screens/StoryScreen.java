package com.siphon.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.siphon.SiphonGame;
import com.siphon.Tuning;
import com.siphon.audio.Audio;
import com.siphon.map.LevelInfo;
import com.siphon.ui.Fonts;
import java.util.ArrayList;
import java.util.List;

/**
 * The animated opening: eight short scenes with camera pans, particles and typed captions, then the title card.
 * Space or a click finishes the caption or moves on; Esc skips to the game.
 */
public class StoryScreen extends ScreenAdapter {
    /** Captions, one per scene. */
    private static final String[] TEXT = {
        "In Kestrel, one person in a hundred is born with a spark. Helix Power hunts them, so the few who have one hide it.",
        "Wren's little brother Rook had one. In the blackout, he lit his palm so the neighbours could find the stairs.",
        "On every Helix screen, the dark city showed one light. SPARK DETECTED. Old Town. Rooftop.",
        "The drones found him in minutes. They took Rook, and started pouring his fire into glass.",
        "Wren, born with nothing, smashed the canister. The fire did not go home. It rushed into her.",
        "Then every light in Kestrel went out.",
        "At dawn, a chimney's flame bent towards her hand. She could drain it. She could drain anything.",
        "Now she hides it too. Four districts. One tower full of stolen sparks. Rook is at the top.",
        ""
    };
    /** Height of the letterbox bars. */
    private static final float BAR = 64f;
    /** Characters typed per second. */
    private static final float TYPE_SPEED = 42f;

    /** One effect particle. */
    private static final class P {
        /** Position. */
        float x;
        /** Position. */
        float y;
        /** Velocity. */
        float vx;
        /** Velocity. */
        float vy;
        /** Seconds left. */
        float life;
        /** Starting life. */
        float max;
        /** Size in pixels. */
        float size;
        /** Colour. */
        Color color;
        /** Texture key. */
        String tex;
        /** Point the particle is pulled towards, or NaN. */
        float tx = Float.NaN;
        /** Point the particle is pulled towards. */
        float ty;
    }

    /** The game. */
    private final SiphonGame game;
    /** Batch. */
    private final SpriteBatch batch = new SpriteBatch();
    /** Viewport. */
    private final ExtendViewport viewport = new ExtendViewport(Tuning.VIEW_W, Tuning.VIEW_H);
    /** Text measuring. */
    private final GlyphLayout layout = new GlyphLayout();
    /** Live particles. */
    private final List<P> parts = new ArrayList<>();
    /** Current scene. */
    private int scene;
    /** Seconds in the current scene. */
    private float t;
    /** Seconds the caption has been fully shown. */
    private float hold;
    /** Fade out progress when leaving a scene, or negative when not leaving. */
    private float leaving = -1f;
    /** Screen shake. */
    private float shake;
    /** True once the canister has burst in scene 4. */
    private boolean burst;

    /**
     * Creates the story.
     *
     * @param game the game
     */
    public StoryScreen(SiphonGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        Audio.music("music_menu");
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 1f / 30f);
        t += dt;
        shake = Math.max(0, shake - dt);
        input();
        int typed = Math.min(TEXT[scene].length(), (int) (Math.max(0, t - 0.6f) * TYPE_SPEED));
        if (typed >= TEXT[scene].length() && leaving < 0) {
            hold += dt;
            if (scene < TEXT.length - 1 && hold > 3.2f) {
                leaving = 0;
            }
        }
        if (leaving >= 0) {
            leaving += dt;
            if (leaving > 0.5f) {
                nextScene();
            }
        }
        updateParticles(dt);
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        float w = viewport.getWorldWidth();
        float h = viewport.getWorldHeight();
        viewport.getCamera().position.set(w / 2f + (shake > 0 ? MathUtils.random(-8f, 8f) * shake : 0),
                h / 2f + (shake > 0 ? MathUtils.random(-8f, 8f) * shake : 0), 0);
        viewport.getCamera().update();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        drawScene(w, h);
        drawParticles();
        float fadeIn = 1f - MathUtils.clamp(t / 0.6f, 0f, 1f);
        float fadeOut = leaving >= 0 ? MathUtils.clamp(leaving / 0.5f, 0f, 1f) : 0f;
        rect(0, 0, w, h, 0, 0, 0, Math.max(fadeIn, fadeOut));
        letterbox(w, h, Math.min(TEXT[scene].length(), (int) (Math.max(0, t - 0.6f) * TYPE_SPEED)));
        batch.end();
    }

    /** Reads Space, Enter, clicks and Esc. */
    private void input() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            finish();
            return;
        }
        boolean next = Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.justTouched();
        if (!next || t < 0.3f) {
            return;
        }
        if (scene == TEXT.length - 1) {
            finish();
            return;
        }
        int full = TEXT[scene].length();
        if ((t - 0.6f) * TYPE_SPEED < full) {
            t = 0.6f + full / TYPE_SPEED;
        } else if (leaving < 0) {
            leaving = 0;
            Audio.sfx("click");
        }
    }

    /** Moves to the next scene. */
    private void nextScene() {
        scene++;
        t = 0;
        hold = 0;
        leaving = -1;
        parts.clear();
        if (scene == TEXT.length - 1) {
            Audio.sfx("key");
            for (int i = 0; i < 90; i++) {
                float a = MathUtils.random(MathUtils.PI2);
                float s = MathUtils.random(60, 420);
                spawn(viewport.getWorldWidth() / 2f, viewport.getWorldHeight() / 2f + 40, MathUtils.cos(a) * s, MathUtils.sin(a) * s,
                        MathUtils.random(0.8f, 2.2f), MathUtils.random(6, 14), ember(), "ember");
            }
        }
    }

    /**
     * Draws the current scene.
     *
     * @param w width
     * @param h height
     */
    private void drawScene(float w, float h) {
        switch (scene) {
            case 0:
                sceneCity(w, h);
                break;
            case 1:
                sceneBlackout(w, h);
                break;
            case 2:
                sceneScreens(w, h);
                break;
            case 3:
                sceneDrones(w, h);
                break;
            case 4:
                sceneSmash(w, h);
                break;
            case 5:
                sceneLightsOut(w, h);
                break;
            case 6:
                sceneDawn(w, h);
                break;
            case 7:
                sceneTower(w, h);
                break;
            default:
                sceneTitle(w, h);
                break;
        }
    }

    /**
     * Draws sky and skyline layers with a slow pan.
     *
     * @param w      width
     * @param h      height
     * @param pan    horizontal pan speed
     * @param bright brightness of the city
     */
    private void city(float w, float h, float pan, float bright) {
        batch.setColor(bright, bright, bright, 1);
        batch.draw(game.art.region("sky_OLD_TOWN"), 0, 0, w, h);
        stars(w, h, bright);
        layer("bg_far_OLD_TOWN", w, pan * 0.3f, 1.3f, 120, bright);
        layer("bg_near_OLD_TOWN", w, pan * 0.6f, 1.4f, 90, bright);
        layer("bg_mid_OLD_TOWN", w, pan, 1.3f, 40, bright);
        batch.setColor(1, 1, 1, 1);
    }

    /**
     * Draws twinkling stars.
     *
     * @param w      width
     * @param h      height
     * @param bright brightness
     */
    private void stars(float w, float h, float bright) {
        for (int i = 0; i < 70; i++) {
            float sx = (i * 173.3f) % w;
            float sy = h * 0.45f + (i * 97.1f) % (h * 0.55f);
            rect(sx, sy, 2, 2, 1, 1, 1, bright * (0.3f + 0.3f * MathUtils.sin(t * 2f + i)));
        }
    }

    /**
     * Draws one tiled skyline layer.
     *
     * @param key    texture key
     * @param w      width
     * @param speed  pan speed
     * @param scale  uniform scale
     * @param y      bottom
     * @param bright brightness
     */
    private void layer(String key, float w, float speed, float scale, float y, float bright) {
        TextureRegion r = game.art.region(key);
        float tw = r.getRegionWidth() * scale;
        batch.setColor(bright, bright, bright, 1);
        for (float x = -((t * speed + 200) % tw); x < w; x += tw) {
            batch.draw(r, x, y, tw, r.getRegionHeight() * scale);
        }
    }

    /**
     * Draws a dark rooftop slab in the foreground.
     *
     * @param w   width
     * @param top height of its top edge
     */
    private void roof(float w, float top) {
        rect(0, 0, w, top, 0.06f, 0.07f, 0.17f, 1);
        rect(0, top - 6, w, 6, 0.29f, 0.32f, 0.56f, 1);
        for (float x = 20; x < w; x += 90) {
            rect(x, top - 40, 22, 26, 0.1f, 0.11f, 0.25f, 1);
        }
    }

    /**
     * Scene 1: a dark city; a Helix searchlight sweeps the rooftops and the one person with a spark hides it.
     *
     * @param w width
     * @param h height
     */
    private void sceneCity(float w, float h) {
        city(w, h, 16, 1f);
        float beam = w * 0.5f + MathUtils.sin(t * 0.7f) * w * 0.45f;
        batch.setColor(0.75f, 0.9f, 1f, 0.12f);
        batch.draw(game.art.region("white"), beam - 50, 150, 100, h - 150);
        glow(beam, 170, 160, 0.75f, 0.9f, 1f, 0.35f);
        roof(w, 150);
        for (int i = 0; i < 11; i++) {
            float x = 40 + i * (w - 80) / 10f + MathUtils.sin(i * 3.1f) * 20;
            float s = 3.2f;
            batch.setColor(0.55f, 0.5f, 0.75f, 1);
            batch.draw(game.art.region("citizen"), x, 144, 10 * s, 20 * s);
            if (i != 7 || t % 4f > 1.3f) {
                continue;
            }
            float fx = x + 9 * s;
            float fy = 144 + 17 * s + MathUtils.sin(t * 3 + i) * 2;
            glow(fx, fy, 46 + MathUtils.sin(t * 7 + i) * 4, 1f, 0.55f, 0.2f, 0.7f);
            rect(fx - 3, fy - 3, 6, 7, 1f, 0.85f, 0.4f, 1);
            if (MathUtils.random() < 0.08f) {
                spawn(fx, fy, MathUtils.random(-10, 10), MathUtils.random(30, 70), 1.6f, 5, ember(), "ember");
            }
        }
    }

    /**
     * Scene 2: a blackout; Rook lights his palm for Wren.
     *
     * @param w width
     * @param h height
     */
    private void sceneBlackout(float w, float h) {
        city(w, h, 6, 0.3f);
        roof(w, 170);
        float cx = w / 2f;
        boolean lit = t > 1.4f;
        float light = lit ? MathUtils.clamp((t - 1.4f) * 1.5f, 0f, 1f) : 0f;
        glow(cx + 40, 330, 520 * light, 1f, 0.5f, 0.15f, 0.55f * light);
        sprite("wren_idle", cx - 150, 164, 4f, 0.5f + 0.5f * light, false);
        sprite(lit ? "rook_lit" : "rook", cx + 10, 164, 4.2f, 0.5f + 0.5f * light, false);
        if (lit) {
            float hx = cx + 10 + 14 * 4.2f;
            float hy = 164 + 20 * 4.2f;
            glow(hx, hy, 90 + MathUtils.sin(t * 12) * 8, 1f, 0.7f, 0.3f, 0.9f);
            if (MathUtils.random() < 0.3f) {
                spawn(hx, hy, MathUtils.random(-15, 15), MathUtils.random(40, 110), 1.2f, 6, ember(), "ember");
            }
        }
    }

    /**
     * Scene 3: one light wakes on every Helix screen.
     *
     * @param w width
     * @param h height
     */
    private void sceneScreens(float w, float h) {
        city(w, h, 10, 0.55f);
        float cx = w / 2f;
        rect(cx - 140, 0, 280, h, 0.05f, 0.04f, 0.12f, 1);
        float pulse = 0.75f + 0.25f * MathUtils.sin(t * 4);
        glow(cx, h * 0.62f, 620, 1f, 0.24f, 0.78f, 0.45f * pulse);
        float bx = cx - 230;
        float by = h * 0.47f;
        rect(bx, by, 460, 160, 0.08f, 0.03f, 0.12f, 1);
        rect(bx, by, 460, 4, 1f, 0.24f, 0.78f, 1);
        rect(bx, by + 156, 460, 4, 1f, 0.24f, 0.78f, 1);
        for (float y = by + 8; y < by + 156; y += 6) {
            rect(bx + 4, y, 452, 2, 1f, 0.24f, 0.78f, 0.06f);
        }
        Fonts.banner.setColor(1f, 0.3f, 0.82f, pulse);
        layout.setText(Fonts.banner, "HELIX POWER");
        Fonts.banner.draw(batch, "HELIX POWER", cx - layout.width / 2f, by + 128);
        Fonts.banner.setColor(Color.WHITE);
        String marquee = "SPARK DETECTED · OLD TOWN · REPORT UNREGISTERED SPARKS · HELIX KEEPS YOU SAFE · ";
        layout.setText(Fonts.hud, marquee);
        float mx = bx + 20 - (t * 90) % layout.width;
        batch.flush();
        Rectangle clip = new Rectangle();
        ScissorStack.calculateScissors(viewport.getCamera(), batch.getTransformMatrix(), new Rectangle(bx + 6, by, 448, 160), clip);
        if (ScissorStack.pushScissors(clip)) {
            Fonts.hud.setColor(1f, 0.85f, 0.95f, 1f);
            Fonts.hud.draw(batch, marquee, mx, by + 52);
            Fonts.hud.draw(batch, marquee, mx + layout.width, by + 52);
            Fonts.hud.setColor(Color.WHITE);
            batch.flush();
            ScissorStack.popScissors();
        }
        roof(w, 120);
        for (int i = 0; i < 9; i++) {
            float x = (i * 130 + t * 22) % (w + 100) - 50;
            batch.setColor(0.45f, 0.35f, 0.6f, 1);
            batch.draw(game.art.region("citizen"), x, 114, 30, 60);
        }
    }

    /**
     * Scene 4: the drones take Rook.
     *
     * @param w width
     * @param h height
     */
    private void sceneDrones(float w, float h) {
        city(w, h, 8, 0.4f);
        roof(w, 150);
        float cx = w / 2f;
        float lift = Math.max(0, t - 2.2f) * 70;
        boolean alarm = ((int) (t * 3)) % 2 == 0;
        if (alarm) {
            rect(0, 0, w, h, 1f, 0.1f, 0.2f, 0.07f);
        }
        for (int i = 0; i < 3; i++) {
            float dx = cx - 200 + i * 200;
            float dy = Math.max(h * 0.62f + (i == 1 ? 10 : 0), h + 60 - t * 220) + (i == 1 ? lift : 0);
            batch.setColor(1f, 0.92f, 0.9f, 0.16f);
            batch.draw(game.art.region("glow"), dx - 70, 150, 140, dy - 150 + 20);
            batch.setColor(1, 1, 1, 1);
            TextureRegion d = game.art.frames("drone_OLD_TOWN")[(int) (t * 4 + i) % 2];
            batch.draw(d, dx - 54, dy, 108, 84);
        }
        float ry = 144 + lift;
        sprite("rook", cx - 34, ry, 4.2f, 1f, false);
        if (t > 2.2f) {
            batch.setColor(1, 1, 1, 1);
            batch.draw(game.art.region("canister_full"), cx + 60, ry + 40, 56, 96);
            glow(cx + 88, ry + 88, 120, 1f, 0.5f, 0.2f, 0.7f);
        }
    }

    /**
     * Scene 5: Wren smashes the canister and the fire rushes into her.
     *
     * @param w width
     * @param h height
     */
    private void sceneSmash(float w, float h) {
        city(w, h, 4, 0.35f);
        roof(w, 150);
        float cx = w / 2f + 80;
        float wx = w / 2f - 220;
        float handX = wx + 13 * 4f;
        float handY = 144 + 16 * 4f;
        if (t > 1.1f && !burst) {
            burst = true;
            shake = 0.6f;
            Audio.sfx("break");
            for (int i = 0; i < 40; i++) {
                float a = MathUtils.random(MathUtils.PI2);
                float s = MathUtils.random(120, 520);
                spawn(cx, 200, MathUtils.cos(a) * s, MathUtils.sin(a) * s + 120, MathUtils.random(0.6f, 1.4f), MathUtils.random(8, 16),
                        new Color(0.8f, 0.95f, 1f, 1f), "shard");
            }
        }
        if (!burst) {
            batch.setColor(1, 1, 1, 1);
            batch.draw(game.art.region("canister_full"), cx - 35, 144, 70, 120);
            glow(cx, 204, 160, 1f, 0.5f, 0.2f, 0.7f);
        } else {
            batch.setColor(1, 1, 1, 1);
            batch.draw(game.art.region("canister_empty"), cx - 35, 144, 70, 120);
            if (t < 3.8f) {
                for (int i = 0; i < 4; i++) {
                    P p = spawn(cx + MathUtils.random(-16, 16), 210 + MathUtils.random(-20, 20), MathUtils.random(-80, 80),
                            MathUtils.random(60, 200), 1.2f, MathUtils.random(7, 13), ember(), "ember");
                    p.tx = handX;
                    p.ty = handY;
                }
            }
            float flash = MathUtils.clamp(1.6f - t, 0f, 1f);
            rect(0, 0, w, h, 1f, 0.95f, 0.85f, flash * 0.8f);
        }
        float power = burst ? MathUtils.clamp((t - 1.1f) / 2.5f, 0f, 1f) : 0f;
        glow(handX, handY, 80 + 260 * power, 1f, 0.5f, 0.15f, 0.25f + 0.5f * power);
        sprite("wren_drain", wx, 144, 4f, 1f, false);
    }

    /**
     * Scene 6: every light in the city goes out.
     *
     * @param w width
     * @param h height
     */
    private void sceneLightsOut(float w, float h) {
        city(w, h, 3, 0.9f);
        float dark = MathUtils.clamp((t - 0.4f) / 2.2f, 0f, 1f);
        boolean flicker = t < 1.2f && MathUtils.random() < 0.25f;
        rect(0, 0, w, h, 0, 0, 0.02f, flicker ? 0.9f : dark * 0.97f);
        float cx = w / 2f;
        glow(cx, 180, 70 + MathUtils.sin(t * 6) * 6, 1f, 0.5f, 0.15f, 0.8f);
        rect(cx - 3, 177, 6, 7, 1f, 0.85f, 0.4f, 1);
    }

    /**
     * Scene 7: dawn; a chimney's flame bends to Wren's hand.
     *
     * @param w width
     * @param h height
     */
    private void sceneDawn(float w, float h) {
        int strips = 30;
        for (int i = 0; i < strips; i++) {
            float k = i / (float) (strips - 1);
            rect(0, h * k, w, h / strips + 1, 1f - 0.75f * k, 0.55f - 0.4f * k, 0.32f + 0.05f * k, 1);
        }
        glow(w * 0.7f, 170, 520, 1f, 0.65f, 0.3f, 0.75f);
        rect(w * 0.7f - 60, 140, 120, 60, 1f, 0.85f, 0.55f, 0.9f);
        layer("bg_far_OLD_TOWN", w, 4, 1.3f, 110, 0.35f);
        layer("bg_mid_OLD_TOWN", w, 8, 1.3f, 40, 0.25f);
        roof(w, 150);
        float chx = w / 2f + 150;
        batch.setColor(1, 1, 1, 1);
        batch.draw(game.art.region("source_chimney"), chx - 36, 144, 72, 144);
        TextureRegion[] flame = game.art.frames("flame");
        float lean = MathUtils.clamp((t - 1f) * 0.4f, 0f, 1f);
        batch.draw(flame[(int) (t * 10) % flame.length], chx - 36, 280, 36, 0, 72, 144, 1, 1, 30 * lean);
        float wx = w / 2f - 230;
        float handX = wx + 13 * 4f;
        float handY = 144 + 16 * 4f;
        if (t > 1.4f && MathUtils.random() < 0.7f) {
            P p = spawn(chx + MathUtils.random(-10, 10), 330, MathUtils.random(-120, -40), MathUtils.random(40, 140), 1.6f,
                    MathUtils.random(7, 12), ember(), "ember");
            p.tx = handX;
            p.ty = handY;
        }
        glow(handX, handY, 120, 1f, 0.55f, 0.2f, 0.7f);
        sprite("wren_drain", wx, 144, 4f, 1f, false);
    }

    /**
     * Scene 8: the camera climbs Helix Tower while Wren runs.
     *
     * @param w width
     * @param h height
     */
    private void sceneTower(float w, float h) {
        city(w, h, 20, 0.6f);
        float cx = w * 0.62f;
        float rise = Math.min(t * 60, 260);
        rect(cx - 70, 0, 140, h + 200 - rise, 0.04f, 0.03f, 0.1f, 1);
        rect(cx - 40, 0, 80, h + 300 - rise, 0.05f, 0.04f, 0.13f, 1);
        float top = h + 300 - rise;
        for (float y = 30; y < top; y += 26) {
            rect(cx - 30, y, 60, 3, 1f, 0.24f, 0.78f, 0.25f);
        }
        float beacon = 0.6f + 0.4f * MathUtils.sin(t * 5);
        glow(cx, Math.min(top, h - 40), 260, 1f, 0.24f, 0.78f, beacon * 0.7f);
        roof(w, 120);
        float wx = (t * 140) % (w + 200) - 100;
        sprite("wren_run", wx, 114, 3.2f, 1f, false);
        glow(wx + 13 * 3.2f, 114 + 16 * 3.2f, 60, 1f, 0.55f, 0.2f, 0.6f);
    }

    /**
     * The title card.
     *
     * @param w width
     * @param h height
     */
    private void sceneTitle(float w, float h) {
        rect(0, 0, w, h, 0.02f, 0.02f, 0.07f, 1);
        glow(w / 2f, h / 2f + 40, 700, 1f, 0.45f, 0.15f, 0.35f + 0.1f * MathUtils.sin(t * 2));
        float s = Fonts.title.getData().scaleX;
        float grow = 1.6f + 0.25f * (1f - MathUtils.clamp(t * 2f, 0f, 1f));
        Fonts.title.getData().setScale(s * grow);
        layout.setText(Fonts.title, "SIPHON");
        Fonts.title.draw(batch, "SIPHON", (w - layout.width) / 2f, h / 2f + 90);
        Fonts.title.getData().setScale(s);
        Fonts.hud.setColor(0.24f, 0.95f, 1f, 1f);
        String sub = "DRAIN THE FIRE · FREE THE CITY · FIND ROOK";
        layout.setText(Fonts.hud, sub);
        Fonts.hud.draw(batch, sub, (w - layout.width) / 2f, h / 2f - 20);
        Fonts.hud.setColor(1, 1, 1, 0.5f + 0.5f * MathUtils.sin(t * 4));
        layout.setText(Fonts.hud, "PRESS SPACE TO BEGIN");
        Fonts.hud.draw(batch, "PRESS SPACE TO BEGIN", (w - layout.width) / 2f, h / 2f - 90);
        Fonts.hud.setColor(Color.WHITE);
        if (MathUtils.random() < 0.4f) {
            spawn(MathUtils.random(w), -10, MathUtils.random(-10, 10), MathUtils.random(40, 110), 5f, MathUtils.random(4, 9), ember(), "ember");
        }
    }

    /**
     * Draws the letterbox bars and the typed caption.
     *
     * @param w     width
     * @param h     height
     * @param typed characters to show
     */
    private void letterbox(float w, float h, int typed) {
        if (scene == TEXT.length - 1) {
            return;
        }
        rect(0, h - BAR, w, BAR, 0, 0, 0, 1);
        rect(0, 0, w, BAR + 50, 0, 0, 0, 1);
        rect(0, BAR + 50, w, 2, 1f, 0.42f, 0.16f, 0.6f);
        String shown = TEXT[scene].substring(0, typed);
        float tw = Math.min(w - 120, 820);
        Fonts.body.setColor(0.93f, 0.95f, 1f, 1f);
        Fonts.body.draw(batch, shown, (w - tw) / 2f, BAR + 30, tw, 1, true);
        Fonts.small.setColor(0.54f, 0.58f, 0.77f, 1f);
        Fonts.small.draw(batch, (scene + 1) + " / " + (TEXT.length - 1), 24, h - 26);
        layout.setText(Fonts.small, "SPACE  next      ESC  skip");
        Fonts.small.draw(batch, "SPACE  next      ESC  skip", w - layout.width - 24, h - 26);
        if (typed >= TEXT[scene].length()) {
            Fonts.small.setColor(1f, 0.55f, 0.2f, 0.5f + 0.5f * MathUtils.sin(t * 6));
            Fonts.small.draw(batch, "▸", w / 2f - 4, 22);
        }
        Fonts.small.setColor(Color.WHITE);
        Fonts.body.setColor(Color.WHITE);
    }

    /**
     * Draws a sprite scaled up from its native size.
     *
     * @param key    frames key
     * @param x      left
     * @param y      bottom
     * @param scale  enlargement of the native 16x22 pixel sprite (32x44 region)
     * @param bright brightness
     * @param flip   true to face left
     */
    private void sprite(String key, float x, float y, float scale, float bright, boolean flip) {
        TextureRegion[] f = game.art.frames(key);
        TextureRegion r = f[(int) (t * (key.equals("wren_run") ? 10 : 2.5f)) % f.length];
        float sw = r.getRegionWidth() / 2f * scale;
        float sh = r.getRegionHeight() / 2f * scale;
        batch.setColor(bright, bright, bright, 1);
        batch.draw(r, flip ? x + sw : x, y, flip ? -sw : sw, sh);
        batch.setColor(1, 1, 1, 1);
    }

    /**
     * Draws a coloured glow.
     *
     * @param cx   centre x
     * @param cy   centre y
     * @param size diameter
     * @param r    red
     * @param g    green
     * @param b    blue
     * @param a    alpha
     */
    private void glow(float cx, float cy, float size, float r, float g, float b, float a) {
        batch.setColor(r, g, b, a);
        batch.draw(game.art.region("glow"), cx - size / 2f, cy - size / 2f, size, size);
        batch.setColor(1, 1, 1, 1);
    }

    /**
     * Fills a rectangle.
     *
     * @param x left
     * @param y bottom
     * @param w width
     * @param h height
     * @param r red
     * @param g green
     * @param b blue
     * @param a alpha
     */
    private void rect(float x, float y, float w, float h, float r, float g, float b, float a) {
        batch.setColor(r, g, b, a);
        batch.draw(game.art.region("white"), x, y, w, h);
        batch.setColor(1, 1, 1, 1);
    }

    /** @return a random ember colour */
    private static Color ember() {
        return new Color(1f, MathUtils.random(0.4f, 0.85f), 0.15f, 1f);
    }

    /**
     * Adds a particle.
     *
     * @param x     x
     * @param y     y
     * @param vx    velocity x
     * @param vy    velocity y
     * @param life  seconds
     * @param size  pixels
     * @param color colour
     * @param tex   texture key
     * @return the particle
     */
    private P spawn(float x, float y, float vx, float vy, float life, float size, Color color, String tex) {
        P p = new P();
        p.x = x;
        p.y = y;
        p.vx = vx;
        p.vy = vy;
        p.life = life;
        p.max = life;
        p.size = size;
        p.color = color;
        p.tex = tex;
        if (parts.size() < 900) {
            parts.add(p);
        }
        return p;
    }

    /**
     * Moves particles; ones with a target are pulled into it like fire being drained.
     *
     * @param dt seconds
     */
    private void updateParticles(float dt) {
        for (int i = parts.size() - 1; i >= 0; i--) {
            P p = parts.get(i);
            p.life -= dt;
            if (!Float.isNaN(p.tx)) {
                float dx = p.tx - p.x;
                float dy = p.ty - p.y;
                p.vx += dx * 6f * dt;
                p.vy += dy * 6f * dt;
                p.vx *= 1f - 2.2f * dt;
                p.vy *= 1f - 2.2f * dt;
                if (dx * dx + dy * dy < 200) {
                    p.life = 0;
                }
            } else if ("shard".equals(p.tex)) {
                p.vy -= 900 * dt;
            }
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            if (p.life <= 0) {
                parts.remove(i);
            }
        }
    }

    /** Draws particles. */
    private void drawParticles() {
        for (P p : parts) {
            float a = Math.min(1f, p.life / p.max * 2f);
            batch.setColor(p.color.r, p.color.g, p.color.b, a);
            batch.draw(game.art.region(p.tex), p.x - p.size / 2f, p.y - p.size / 2f, p.size, p.size);
        }
        batch.setColor(1, 1, 1, 1);
    }

    /** Leaves the story and drops the player straight into Old Town. */
    private void finish() {
        game.setScreen(new GameScreen(game, LevelInfo.OLD_TOWN));
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        batch.dispose();
    }
}
