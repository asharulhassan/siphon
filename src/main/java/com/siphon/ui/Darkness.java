package com.siphon.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.siphon.entities.ArenaLamp;
import com.siphon.entities.Fireball;
import com.siphon.entities.Power;
import com.siphon.entities.PowerSource;
import com.siphon.entities.Wren;
import com.siphon.map.Level;

/**
 * Blackout's darkness: a light map drawn into a frame buffer. The buffer starts nearly black and every light source
 * (Wren's own faint glow, burning lamps, fireballs, fire sources) erases a soft hole into it. The result is laid over
 * the world.
 */
public class Darkness implements Disposable {
    /** The light map. */
    private FrameBuffer fbo;
    /** The light map as a region, flipped the right way up. */
    private TextureRegion region;

    /**
     * Draws the darkness over the world.
     *
     * @param batch    sprite batch (not begun)
     * @param art      textures
     * @param camera   world camera
     * @param level    the level
     * @param wren     the player
     * @param hud      HUD viewport, which covers the screen
     * @param strength 0 for no darkness, 1 for full darkness
     */
    public void render(SpriteBatch batch, Art art, OrthographicCamera camera, Level level, Wren wren, Viewport hud, float strength) {
        int w = Gdx.graphics.getBackBufferWidth();
        int h = Gdx.graphics.getBackBufferHeight();
        if (w <= 0 || h <= 0 || strength <= 0) {
            return;
        }
        if (fbo == null || fbo.getWidth() != w || fbo.getHeight() != h) {
            if (fbo != null) {
                fbo.dispose();
            }
            fbo = new FrameBuffer(Pixmap.Format.RGBA8888, w, h, false);
            region = new TextureRegion(fbo.getColorBufferTexture());
            region.flip(false, true);
        }
        fbo.begin();
        Gdx.gl.glClearColor(0.01f, 0f, 0.03f, 0.95f * strength);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.setBlendFunction(GL20.GL_ZERO, GL20.GL_ONE_MINUS_SRC_ALPHA);
        TextureRegion glow = art.region("glow");
        batch.setColor(1, 1, 1, 0.85f);
        light(batch, glow, wren.centerX(), wren.centerY(), 120);
        for (ArenaLamp l : level.lamps) {
            if (l.isLit()) {
                float fade = Math.min(1f, l.getLit());
                batch.setColor(1, 1, 1, fade);
                light(batch, glow, l.centerX(), l.lightY(), ArenaLamp.RADIUS * 1.35f);
                light(batch, glow, l.centerX(), l.lightY(), ArenaLamp.RADIUS * 0.9f);
            } else {
                batch.setColor(1, 1, 1, 0.35f);
                light(batch, glow, l.centerX(), l.centerY(), 70);
            }
        }
        batch.setColor(1, 1, 1, 1);
        for (Fireball f : level.fireballs) {
            light(batch, glow, f.centerX(), f.centerY(), 80);
        }
        for (PowerSource s : level.sources) {
            if (s.isActive() && s.getPower() == Power.EMBER) {
                light(batch, glow, s.centerX(), s.centerY(), 110);
            }
        }
        batch.end();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        fbo.end();
        hud.apply();
        batch.setProjectionMatrix(hud.getCamera().combined);
        batch.begin();
        batch.setColor(1, 1, 1, 1);
        batch.draw(region, 0, 0, hud.getWorldWidth(), hud.getWorldHeight());
        batch.end();
    }

    /**
     * Erases a soft round hole.
     *
     * @param batch  sprite batch
     * @param glow   radial texture
     * @param cx     centre x
     * @param cy     centre y
     * @param radius radius
     */
    private static void light(SpriteBatch batch, TextureRegion glow, float cx, float cy, float radius) {
        batch.draw(glow, cx - radius, cy - radius, radius * 2, radius * 2);
    }

    @Override
    public void dispose() {
        if (fbo != null) {
            fbo.dispose();
        }
    }
}
