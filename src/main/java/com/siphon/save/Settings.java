package com.siphon.save;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import java.util.EnumMap;
import java.util.Map;

/** User settings: key bindings and volumes, stored as JSON in the user's home folder and loaded at startup. */
public final class Settings {
    /** Game actions that can be remapped. Each has up to three default keys; the first is the one the menu rebinds. */
    public enum Action {
        /** Run left. */
        LEFT("Run left", Keys.LEFT, Keys.A, 0),
        /** Run right. */
        RIGHT("Run right", Keys.RIGHT, Keys.D, 0),
        /** Jump. */
        JUMP("Jump", Keys.UP, Keys.W, Keys.SPACE),
        /** Drop through fire escapes. */
        DOWN("Drop through", Keys.DOWN, Keys.S, 0),
        /** Smoke dash (spends charge). */
        DASH("Smoke dash", Keys.SHIFT_LEFT, Keys.SHIFT_RIGHT, 0),
        /** Throw a fireball (spends charge). */
        FIRE("Fireball", Keys.F, Keys.J, 0),
        /** Hold to drain a nearby spark source. */
        DRAIN("Drain (hold)", Keys.E, 0, 0),
        /** Cycle to the next owned power. */
        POWER("Next power", Keys.Q, Keys.TAB, 0),
        /** Pick Ember directly. */
        POWER_1("Use Ember", Keys.NUM_1, Keys.NUMPAD_1, 0),
        /** Pick Magnet directly. */
        POWER_2("Use Magnet", Keys.NUM_2, Keys.NUMPAD_2, 0),
        /** Pick Frost directly. */
        POWER_3("Use Frost", Keys.NUM_3, Keys.NUMPAD_3, 0),
        /** Pick Static directly. */
        POWER_4("Use Static", Keys.NUM_4, Keys.NUMPAD_4, 0),
        /** Zoom camera in. */
        ZOOM_IN("Zoom in", Keys.EQUALS, Keys.PLUS, Keys.NUMPAD_ADD),
        /** Zoom camera out. */
        ZOOM_OUT("Zoom out", Keys.MINUS, Keys.NUMPAD_SUBTRACT, 0);

        /** Name shown in the settings menu. */
        public final String label;
        /** Default keys. */
        private final int[] defaults;

        /**
         * Creates an action.
         *
         * @param label menu label
         * @param keys  up to three default keys
         */
        Action(String label, int... keys) {
            this.label = label;
            this.defaults = keys;
        }
    }

    /** Location of the settings file relative to the user's home folder. */
    private static final String FILE = ".siphon/settings.json";
    /** The single shared instance. */
    private static Settings instance;
    /** Key codes per action (three slots each, 0 = unused). */
    private final Map<Action, int[]> keys = new EnumMap<>(Action.class);
    /** Music volume 0..1. */
    private float music = 0.5f;
    /** Sound effect volume 0..1. */
    private float sfx = 0.8f;

    /** Creates settings with default keys. */
    private Settings() {
        resetKeys();
    }

    /**
     * Returns the shared settings, loading them from disk on first use.
     *
     * @return the settings
     */
    public static Settings get() {
        if (instance == null) {
            instance = new Settings();
            instance.load();
        }
        return instance;
    }

    /** Restores the default key bindings. */
    public void resetKeys() {
        for (Action a : Action.values()) {
            int[] k = new int[3];
            System.arraycopy(a.defaults, 0, k, 0, a.defaults.length);
            keys.put(a, k);
        }
    }

    /** Reads the settings file if it exists. */
    private void load() {
        FileHandle f = Gdx.files.external(FILE);
        if (!f.exists()) {
            return;
        }
        try {
            JsonValue root = new JsonReader().parse(f);
            for (Action a : Action.values()) {
                JsonValue v = root.get(a.name());
                if (v != null && v.size == 3) {
                    keys.put(a, v.asIntArray());
                }
            }
            music = root.getFloat("music", music);
            sfx = root.getFloat("sfx", sfx);
        } catch (RuntimeException e) {
            Gdx.app.error("Settings", "Could not read settings, using defaults", e);
        }
    }

    /** Writes the settings to disk as JSON. */
    public void save() {
        Json json = new Json(JsonWriter.OutputType.json);
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        for (Action a : Action.values()) {
            int[] k = keys.get(a);
            sb.append("  \"").append(a.name()).append("\": [").append(k[0]).append(", ").append(k[1]).append(", ")
                    .append(k[2]).append("],\n");
        }
        sb.append("  \"music\": ").append(music).append(",\n");
        sb.append("  \"sfx\": ").append(sfx).append("\n}\n");
        Gdx.files.external(FILE).writeString(json.prettyPrint(sb.toString()), false);
    }

    /**
     * Returns the key codes bound to an action.
     *
     * @param a the action
     * @return array of three key codes (0 = unused)
     */
    public int[] keysFor(Action a) {
        return keys.get(a);
    }

    /**
     * Replaces the main key of an action.
     *
     * @param a   the action
     * @param key the new key code
     */
    public void rebind(Action a, int key) {
        keys.get(a)[0] = key;
        save();
    }

    /**
     * Returns the readable name of an action's main key.
     *
     * @param a the action
     * @return key name
     */
    public String keyName(Action a) {
        return Keys.toString(keys.get(a)[0]);
    }

    /** @return music volume 0..1 */
    public float getMusic() {
        return music;
    }

    /** @return effects volume 0..1 */
    public float getSfx() {
        return sfx;
    }

    /**
     * Sets the music volume.
     *
     * @param v volume 0..1
     */
    public void setMusic(float v) {
        music = v;
    }

    /**
     * Sets the effects volume.
     *
     * @param v volume 0..1
     */
    public void setSfx(float v) {
        sfx = v;
    }
}
