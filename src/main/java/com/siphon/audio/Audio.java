package com.siphon.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.siphon.save.Settings;
import java.util.HashMap;
import java.util.Map;

/** Loads and plays every sound effect and music loop. Volumes come from {@link Settings}. */
public final class Audio {
    /** Names of the sound effects in assets/audio. */
    private static final String[] SFX = {"burst", "dash", "hit", "lifelost", "pickup", "key", "bounce", "click",
        "locked", "complete", "gameover", "victory", "break"};
    /** Names of the music loops in assets/audio. */
    private static final String[] MUSIC = {"music_menu", "music_level1", "music_level2", "music_level3", "music_victory"};
    /** Loaded sounds by name. */
    private static final Map<String, Sound> SOUNDS = new HashMap<>();
    /** Loaded music by name. */
    private static final Map<String, Music> TRACKS = new HashMap<>();
    /** The track playing now. */
    private static Music current;
    /** Name of the track playing now. */
    private static String currentName = "";

    /** Not instantiable. */
    private Audio() {
    }

    /** Loads all audio files. Call once after libGDX has started. */
    public static void load() {
        for (String s : SFX) {
            SOUNDS.put(s, Gdx.audio.newSound(Gdx.files.internal("audio/" + s + ".wav")));
        }
        for (String m : MUSIC) {
            Music track = Gdx.audio.newMusic(Gdx.files.internal("audio/" + m + ".wav"));
            track.setLooping(true);
            TRACKS.put(m, track);
        }
    }

    /**
     * Plays a sound effect once.
     *
     * @param name effect name
     */
    public static void sfx(String name) {
        Sound s = SOUNDS.get(name);
        if (s != null) {
            s.play(Settings.get().getSfx());
        }
    }

    /**
     * Starts a looping track; does nothing if it is already playing.
     *
     * @param name track name
     */
    public static void music(String name) {
        if (name.equals(currentName) && current != null && current.isPlaying()) {
            return;
        }
        stopMusic();
        current = TRACKS.get(name);
        currentName = name;
        if (current != null) {
            current.setVolume(Settings.get().getMusic());
            current.play();
        }
    }

    /** Stops the current track. */
    public static void stopMusic() {
        if (current != null) {
            current.stop();
        }
        current = null;
        currentName = "";
    }

    /** Pauses the current track (used by the pause menu). */
    public static void pauseMusic() {
        if (current != null) {
            current.pause();
        }
    }

    /** Resumes a paused track. */
    public static void resumeMusic() {
        if (current != null) {
            current.setVolume(Settings.get().getMusic());
            current.play();
        }
    }

    /** Applies the music volume from the settings to the playing track. */
    public static void refreshVolume() {
        if (current != null) {
            current.setVolume(Settings.get().getMusic());
        }
    }

    /** Frees all audio resources. */
    public static void dispose() {
        SOUNDS.values().forEach(Sound::dispose);
        TRACKS.values().forEach(Music::dispose);
        SOUNDS.clear();
        TRACKS.clear();
    }
}
