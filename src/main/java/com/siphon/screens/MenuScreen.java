package com.siphon.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.siphon.SiphonGame;
import com.siphon.Tuning;

/** Base class of every menu: an animated underwater backdrop with a scene2d stage on top. */
public abstract class MenuScreen extends ScreenAdapter {
    /** The game. */
    protected final SiphonGame game;
    /** The scene2d stage that holds the widgets. */
    protected final Stage stage;
    /** Table that fills the screen; subclasses add their widgets to it. */
    protected final Table root = new Table();
    /** Draws the backdrop. */
    private final SpriteBatch batch = new SpriteBatch();
    /** Seconds since the screen opened (drives the bubbles). */
    private float time;

    /**
     * Creates a menu screen.
     *
     * @param game the game
     */
    protected MenuScreen(SiphonGame game) {
        this.game = game;
        this.stage = new Stage(new ExtendViewport(Tuning.VIEW_W, Tuning.VIEW_H));
        root.setFillParent(true);
        stage.addActor(root);
    }

    /** Fills {@link #root} with widgets. Called each time the screen is shown. */
    protected abstract void build();

    /** Called when Esc is pressed. Does nothing by default. */
    protected void onBack() {
    }

    @Override
    public void show() {
        root.clear();
        build();
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        time += delta;
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            onBack();
        }
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.getViewport().apply();
        float w = stage.getViewport().getWorldWidth();
        float h = stage.getViewport().getWorldHeight();
        batch.setProjectionMatrix(stage.getCamera().combined);
        batch.begin();
        batch.setColor(1, 1, 1, 1);
        batch.draw(game.art.region("sky_OLD_TOWN"), 0, 0, w, h);
        for (int i = 0; i < 60; i++) {
            float sx = (i * 173) % (int) w;
            float sy = h * 0.35f + (i * 97) % (int) (h * 0.65f);
            batch.setColor(1, 1, 1, 0.3f + 0.3f * (float) Math.sin(time * 1.5f + i));
            batch.draw(game.art.region("white"), sx, sy, 2, 2);
        }
        batch.setColor(1, 1, 1, 1);
        drawLayer("bg_far_OLD_TOWN", w, 8f, 0.9f, 30f);
        drawLayer("bg_near_OLD_TOWN", w, 16f, 1.1f, 0f);
        for (int i = 0; i < 24; i++) {
            float speed = 20 + (i * 7) % 30;
            float ey = (time * speed + i * 83) % (h + 40) - 20;
            float ex = (i * 131) % w + (float) Math.sin(time + i) * 18;
            batch.setColor(1f, 0.55f, 0.2f, 0.7f);
            batch.draw(game.art.region("ember"), ex, ey, 6 + i % 5, 6 + i % 5);
        }
        batch.setColor(1, 1, 1, 1);
        drawExtras(batch, w, h, time);
        batch.setColor(1, 1, 1, 1);
        batch.end();
        stage.act(delta);
        stage.draw();
    }

    /**
     * Draws extra scenery between the backdrop and the widgets. Does nothing by default.
     *
     * @param batch batch, already begun
     * @param w     screen width
     * @param h     screen height
     * @param t     seconds since the screen opened
     */
    protected void drawExtras(SpriteBatch batch, float w, float h, float t) {
    }

    /**
     * Draws one scrolling skyline layer along the bottom of the screen.
     *
     * @param key    texture key
     * @param w      screen width
     * @param speed  scroll speed
     * @param scale  uniform scale
     * @param lift   vertical offset
     */
    private void drawLayer(String key, float w, float speed, float scale, float lift) {
        com.badlogic.gdx.graphics.g2d.TextureRegion r = game.art.region(key);
        float tw = r.getRegionWidth() * scale;
        float th = r.getRegionHeight() * scale;
        for (float x = -((time * speed) % tw); x < w; x += tw) {
            batch.draw(r, x, lift - 10, tw, th);
        }
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
        batch.dispose();
    }
}
