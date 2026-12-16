package com.siphon;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import com.siphon.audio.Audio;
import com.siphon.save.SaveData;
import com.siphon.save.Settings;
import com.siphon.screens.MainMenuScreen;
import com.siphon.screens.SettingsScreen;
import com.siphon.ui.Art;
import com.siphon.ui.Fonts;
import com.siphon.ui.Ui;

/** The libGDX application: owns the shared art, save data and the chosen fish, and switches screens. */
public class SiphonGame extends Game {
    /** All generated textures. */
    public Art art;
    /** Saved progress. */
    public SaveData save;
    /** Draws the fade between screens. */
    private ShapeRenderer fadeShapes;
    /** Seconds since the last screen change. */
    private float sinceSwitch = 1f;
    /** The fish the player picked. */

    @Override
    public void create() {
        Settings.get();
        art = new Art();
        Fonts.load();
        Ui.init(art);
        Audio.load();
        save = SaveData.load();
        fadeShapes = new ShapeRenderer();
        fadeShapes.setProjectionMatrix(new com.badlogic.gdx.math.Matrix4().setToOrtho2D(0, 0, 1, 1));
        setScreen(new MainMenuScreen(this));
        DevHooks.start(this);
    }

    @Override
    public void setScreen(Screen screen) {
        Screen old = getScreen();
        sinceSwitch = 0;
        super.setScreen(screen);
        if (old instanceof Disposable && old != screen && !(screen instanceof SettingsScreen)) {
            ((Disposable) old).dispose();
        }
    }

    @Override
    public void render() {
        super.render();
        sinceSwitch += Gdx.graphics.getDeltaTime();
        if (sinceSwitch < 0.35f) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            fadeShapes.begin(ShapeRenderer.ShapeType.Filled);
            fadeShapes.setColor(0.02f, 0.02f, 0.08f, 1f - sinceSwitch / 0.35f);
            fadeShapes.rect(0, 0, 1, 1);
            fadeShapes.end();
        }
        DevHooks.afterFrame(this);
    }

    @Override
    public void dispose() {
        super.dispose();
        Audio.dispose();
        Fonts.dispose();
        fadeShapes.dispose();
        art.dispose();
    }
}
