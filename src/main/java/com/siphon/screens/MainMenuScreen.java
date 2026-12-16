package com.siphon.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.siphon.SiphonGame;
import com.siphon.audio.Audio;
import com.siphon.map.LevelInfo;
import com.siphon.ui.Ui;

/**
 * The title screen. A dark column on the left holds the title and the buttons; Wren stands on a rooftop ledge on the
 * right with her ember glow, over the scrolling skyline of the menu backdrop.
 */
public class MainMenuScreen extends MenuScreen {
    /** Width of every menu button. */
    private static final float BUTTON_W = 300;
    /** Height of every menu button. */
    private static final float BUTTON_H = 46;
    /** Space between two buttons. */
    private static final float GAP = 8;
    /** Ember orange used for the accents. */
    private static final Color EMBER = new Color(1f, 0.42f, 0.16f, 1f);

    /**
     * Creates the main menu.
     *
     * @param game the game
     */
    public MainMenuScreen(SiphonGame game) {
        super(game);
    }

    @Override
    protected void build() {
        Audio.music("music_menu");
        root.left().padLeft(64);
        Table col = new Table();
        col.left().defaults().left();
        col.add(Ui.label("SIPHON", "title")).padBottom(0).row();
        col.add(Ui.label("Drain the fire. Free the city. Find Rook.", "foam")).padBottom(28).row();
        if (game.save.started) {
            int d = Math.min(game.save.unlocked, LevelInfo.values().length);
            LevelInfo next = LevelInfo.values()[d - 1];
            add(col, "Continue", () -> game.setScreen(new GameScreen(game, next)));
            Label where = Ui.label("DISTRICT " + d + "  \u00b7  " + next.title.toUpperCase(), "small");
            where.setColor(0.55f, 0.6f, 0.78f, 1f);
            col.add(where).padTop(-2).padBottom(GAP + 6).padLeft(4).row();
            add(col, "District map", () -> game.setScreen(new LevelSelectScreen(game)));
        }
        add(col, "New game", () -> {
            game.save.reset();
            game.save.started = true;
            game.save.save();
            game.setScreen(new StoryScreen(game));
        });
        add(col, "How to play", () -> game.setScreen(new HowToScreen(game, this)));
        add(col, "Settings / keys", () -> game.setScreen(new SettingsScreen(game, this)));
        add(col, "Leaderboard", () -> game.setScreen(new LeaderboardScreen(game)));
        add(col, "Quit", () -> Gdx.app.exit());
        root.add(col).left();
        Label foot = Ui.label("FoP 2026  \u00b7  TUM Campus Heilbronn", "small");
        foot.setColor(0.45f, 0.5f, 0.68f, 1f);
        foot.setAlignment(Align.left);
        stage.addActor(foot);
        foot.setPosition(64, 18);
    }

    /**
     * Adds one button to the menu column.
     *
     * @param col    the column
     * @param text   button text
     * @param action what it does
     */
    private void add(Table col, String text, Runnable action) {
        col.add(Ui.button(text, action)).width(BUTTON_W).height(BUTTON_H).padBottom(GAP).row();
    }

    @Override
    protected void drawExtras(SpriteBatch batch, float w, float h, float t) {
        TextureRegion white = game.art.region("white");
        for (int i = 0; i < 24; i++) {
            float a = 0.82f * (1f - i / 24f);
            batch.setColor(0.03f, 0.03f, 0.1f, a);
            batch.draw(white, i * 22, 0, 22, h);
        }
        batch.setColor(EMBER);
        batch.draw(white, 0, 0, 4, h);
        float ledgeX = w * 0.66f;
        float ledgeY = 120;
        batch.setColor(0.07f, 0.07f, 0.16f, 1f);
        batch.draw(white, ledgeX, 0, w - ledgeX, ledgeY);
        batch.setColor(EMBER.r, EMBER.g, EMBER.b, 0.9f);
        batch.draw(white, ledgeX, ledgeY - 3, w - ledgeX, 3);
        TextureRegion[] idle = game.art.frames("wren_idle");
        TextureRegion frame = idle[(int) (t * 2.5f) % idle.length];
        float scale = 3.5f;
        float fw = frame.getRegionWidth() * scale;
        float fh = frame.getRegionHeight() * scale;
        float wx = ledgeX + (w - ledgeX) * 0.42f - fw / 2f;
        float glow = 0.45f + 0.15f * MathUtils.sin(t * 3f);
        batch.setColor(EMBER.r, EMBER.g, EMBER.b, glow);
        batch.draw(game.art.region("glow"), wx + fw / 2f - 170, ledgeY - 120, 340, 340);
        batch.setColor(1, 1, 1, 1);
        batch.draw(frame, wx, ledgeY - 3, fw, fh);
    }
}
