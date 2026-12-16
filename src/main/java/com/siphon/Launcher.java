package com.siphon;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

/** Desktop entry point. Optional developer arguments are documented in {@link DevHooks}. */
public final class Launcher {
    /** Not instantiable. */
    private Launcher() {
    }

    /**
     * Starts the game.
     *
     * @param args optional developer arguments
     */
    public static void main(String[] args) {
        DevHooks.parse(args);
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Efficiency");
        config.setWindowedMode(1280, 720);
        config.setWindowSizeLimits(640, 360, -1, -1);
        config.useVsync(true);
        config.setForegroundFPS(60);
        new Lwjgl3Application(new SiphonGame(), config);
    }
}
