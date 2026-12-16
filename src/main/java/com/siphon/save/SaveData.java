package com.siphon.save;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import java.util.ArrayList;
import java.util.List;

/** Everything that is saved between sessions: progress, powers, upgrades, karma and best scores (JSON). */
public class SaveData {
    /** One best score. */
    public static class ScoreEntry {
        /** District number starting at 1. */
        public int level;
        /** Score 0-100. */
        public float rating;
        /** Time in seconds. */
        public float time;
    }

    /** Save file location in the user's home folder. */
    private static final String FILE = ".siphon/save.json";
    /** Highest unlocked district number. */
    public int unlocked = 1;
    /** Powers owned: bit 0 Ember, 1 Magnet, 2 Frost, 3 Static. */
    public int powers = 1;
    /** Ember upgrade tier 0-3. */
    public int emberTier;
    /** Sparks freed so far. */
    public int freed;
    /** Sparks drained so far. */
    public int drained;
    /** Residue collected from wrecked drones, spent at terminals. */
    public int residue;
    /** Hearts lost over the whole game. */
    public int deaths;
    /** True once a game has been started. */
    public boolean started;
    /** Best scores. */
    public List<ScoreEntry> scores = new ArrayList<>();

    /**
     * Loads the save file or returns a fresh one.
     *
     * @return the data
     */
    public static SaveData load() {
        FileHandle f = Gdx.files.external(FILE);
        if (f.exists()) {
            try {
                Json json = new Json();
                json.setElementType(SaveData.class, "scores", ScoreEntry.class);
                return json.fromJson(SaveData.class, f);
            } catch (RuntimeException e) {
                Gdx.app.error("SaveData", "Save file unreadable, starting fresh", e);
            }
        }
        return new SaveData();
    }

    /** Writes the save file. */
    public void save() {
        Json json = new Json(JsonWriter.OutputType.json);
        Gdx.files.external(FILE).writeString(json.prettyPrint(this), false);
    }

    /** Starts over (the reset-save button). */
    public void reset() {
        unlocked = 1;
        powers = 1;
        emberTier = 0;
        freed = 0;
        drained = 0;
        residue = 0;
        deaths = 0;
        started = false;
        scores.clear();
        save();
    }

    /**
     * Remembers a score if it beats the old one.
     *
     * @param level  district number
     * @param rating score
     * @param time   seconds
     */
    public void record(int level, float rating, float time) {
        for (ScoreEntry e : scores) {
            if (e.level == level) {
                if (rating > e.rating) {
                    e.rating = rating;
                    e.time = time;
                }
                return;
            }
        }
        ScoreEntry e = new ScoreEntry();
        e.level = level;
        e.rating = rating;
        e.time = time;
        scores.add(e);
    }

    /**
     * Returns the best score of a district.
     *
     * @param level district number
     * @return the score, or -1 if never finished
     */
    public float bestRating(int level) {
        float best = -1;
        for (ScoreEntry e : scores) {
            if (e.level == level) {
                best = Math.max(best, e.rating);
            }
        }
        return best;
    }

    /**
     * Returns the karma: positive when mostly freeing, negative when mostly draining.
     *
     * @return freed minus drained
     */
    public int karma() {
        return freed - drained;
    }
}
