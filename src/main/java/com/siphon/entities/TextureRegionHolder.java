package com.siphon.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.siphon.ui.Art;

/** Small drawing helpers shared by objects that show animated fire. */
final class TextureRegionHolder {
    /** Not instantiable. */
    private TextureRegionHolder() {
    }

    /**
     * Draws an animated flame standing on a point.
     *
     * @param batch batch
     * @param art   textures
     * @param cx    centre x of the flame base
     * @param base  y of the flame base
     * @param time  animation time
     */
    static void flame(SpriteBatch batch, Art art, float cx, float base, float time) {
        TextureRegion[] frames = art.frames("flame");
        TextureRegion f = frames[(int) (time * 10f) % frames.length];
        batch.draw(f, cx - 24, base, 48, 96);
    }
}
