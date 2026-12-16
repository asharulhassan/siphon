package com.siphon.save;

import com.badlogic.gdx.Gdx;
import java.util.EnumSet;
import java.util.Set;

/** Answers "is this action held / just pressed?" using the remappable key bindings. */
public final class Controls {
    /** Actions held by a script (used by automated tests). */
    private static final Set<Settings.Action> VIRTUAL_DOWN = EnumSet.noneOf(Settings.Action.class);
    /** Actions tapped by a script this frame. */
    private static final Set<Settings.Action> VIRTUAL_TAP = EnumSet.noneOf(Settings.Action.class);

    /** Not instantiable. */
    private Controls() {
    }

    /**
     * Tests whether an action is currently held.
     *
     * @param a the action
     * @return true if any of its keys is down
     */
    public static boolean down(Settings.Action a) {
        if (VIRTUAL_DOWN.contains(a) || VIRTUAL_TAP.contains(a)) {
            return true;
        }
        for (int k : Settings.get().keysFor(a)) {
            if (k != 0 && Gdx.input.isKeyPressed(k)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tests whether an action was pressed during this frame.
     *
     * @param a the action
     * @return true on the first frame of a key press
     */
    public static boolean pressed(Settings.Action a) {
        if (VIRTUAL_TAP.contains(a)) {
            return true;
        }
        for (int k : Settings.get().keysFor(a)) {
            if (k != 0 && Gdx.input.isKeyJustPressed(k)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Scripted input: hold or release an action.
     *
     * @param a    the action
     * @param held true to hold
     */
    public static void script(Settings.Action a, boolean held) {
        if (held) {
            VIRTUAL_DOWN.add(a);
        } else {
            VIRTUAL_DOWN.remove(a);
        }
    }

    /**
     * Scripted input: press an action for one frame.
     *
     * @param a the action
     */
    public static void tap(Settings.Action a) {
        VIRTUAL_TAP.add(a);
    }

    /** Clears one-frame scripted taps; call once per frame after the game update. */
    public static void endFrame() {
        VIRTUAL_TAP.clear();
    }
}
