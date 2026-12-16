package com.siphon.save;

import com.siphon.map.LevelInfo;

/** Computes the district score: how quickly and cleanly Wren got through. */
public final class Rating {
    /** Not instantiable. */
    private Rating() {
    }

    /**
     * Scores a finished district from 0 to 100.
     *
     * @param info      the district
     * @param time      seconds played
     * @param livesLost hearts lost
     * @param sparks    bottled sparks collected (freed or drained)
     * @return the score
     */
    public static float compute(LevelInfo info, float time, int livesLost, int sparks) {
        float timeScore = Math.min(1f, info.parTime / Math.max(time, 1f));
        float lifeScore = 1f / (1f + livesLost * 0.6f);
        float sparkScore = Math.min(1f, sparks / 6f);
        return 100f * (0.5f * timeScore + 0.3f * lifeScore + 0.2f * sparkScore);
    }

    /**
     * Gives a score a name.
     *
     * @param rating the score
     * @return the label
     */
    public static String label(float rating) {
        if (rating >= 90) {
            return "Blazing";
        } else if (rating >= 70) {
            return "Live wire";
        } else if (rating >= 50) {
            return "Flickering";
        }
        return "Dim";
    }
}
