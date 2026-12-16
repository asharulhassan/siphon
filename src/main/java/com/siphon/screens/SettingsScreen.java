package com.siphon.screens;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.siphon.SiphonGame;
import com.siphon.audio.Audio;
import com.siphon.save.Settings;
import com.siphon.save.Settings.Action;
import com.siphon.ui.Ui;

/** Key bindings (saved to JSON), volumes and the progress reset button. */
public class SettingsScreen extends MenuScreen {
    /** The screen to return to. */
    private final Screen back;
    /** The action currently waiting for a key press, or null. */
    private Action waiting;
    /** Message shown below the bindings. */
    private String note = "Click a key to change it, then press the new key.";

    /**
     * Creates the settings screen.
     *
     * @param game the game
     * @param back screen to return to
     */
    public SettingsScreen(SiphonGame game, Screen back) {
        super(game);
        this.back = back;
        stage.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (waiting == null) {
                    return false;
                }
                if (keycode != Input.Keys.ESCAPE) {
                    Settings.get().rebind(waiting, keycode);
                }
                waiting = null;
                refresh();
                return true;
            }
        });
    }

    @Override
    protected void build() {
        root.add(Ui.label("SETTINGS", "title")).padBottom(6).row();
        Table keys = new Table();
        Action[] all = Action.values();
        for (int i = 0; i < all.length; i++) {
            Action a = all[i];
            Label name = Ui.label(a.label, "small");
            keys.add(name).left().width(150).padRight(8);
            String text = waiting == a ? "press a key..." : Settings.get().keyName(a);
            TextButton b = Ui.button(text, () -> {
                waiting = a;
                refresh();
            });
            keys.add(b).width(170).height(36).pad(3, 0, 3, i % 2 == 0 ? 40 : 0);
            if (i % 2 == 1) {
                keys.row();
            }
        }
        root.add(keys).row();
        Table vol = new Table();
        vol.add(Ui.label("Music", "small")).padRight(10);
        vol.add(slider(Settings.get().getMusic(), v -> {
            Settings.get().setMusic(v);
            Audio.refreshVolume();
        })).width(200).padRight(40);
        vol.add(Ui.label("Effects", "small")).padRight(10);
        vol.add(slider(Settings.get().getSfx(), v -> Settings.get().setSfx(v))).width(200);
        root.add(vol).padTop(10).row();
        root.add(Ui.label(note.isEmpty() ? "Click a key, then press the new one. Saved to ~/.siphon/settings.json" : note, "small"))
                .padTop(8).row();
        Table buttons = new Table();
        buttons.add(Ui.button("Default keys", () -> {
            Settings.get().resetKeys();
            Settings.get().save();
            refresh();
        })).width(190).height(42).pad(4);
        buttons.add(Ui.button("Reset progress", () -> {
            game.save.reset();
            note = "Progress reset.";
            refresh();
        })).width(190).height(42).pad(4);
        buttons.add(Ui.button("Back", this::onBack)).width(190).height(42).pad(4);
        root.add(buttons).padTop(6).row();
    }

    /**
     * Creates a volume slider.
     *
     * @param value  starting value 0..1
     * @param change called with the new value
     * @return the slider
     */
    private Slider slider(float value, java.util.function.Consumer<Float> change) {
        Slider s = new Slider(0, 1, 0.05f, false, Ui.skin());
        s.setValue(value);
        s.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, com.badlogic.gdx.scenes.scene2d.Actor actor) {
                change.accept(s.getValue());
            }
        });
        s.addListener(new InputListener() {
            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                Settings.get().save();
                Audio.sfx("click");
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                return true;
            }
        });
        return s;
    }

    /** Rebuilds the widgets after a change. */
    private void refresh() {
        root.clear();
        build();
    }

    @Override
    protected void onBack() {
        if (waiting != null) {
            waiting = null;
            refresh();
            return;
        }
        Settings.get().save();
        game.setScreen(back);
    }
}
