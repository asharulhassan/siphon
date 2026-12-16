package com.siphon.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;

/**
 * The game's fonts (Inter, SIL Open Font License) rasterised at twice their display size and scaled down,
 * so text stays sharp when the window is bigger than the 960x540 virtual screen.
 */
public final class Fonts {
    /** Body text. */
    public static BitmapFont body;
    /** Small text. */
    public static BitmapFont small;
    /** HUD numbers and labels. */
    public static BitmapFont hud;
    /** Big titles. */
    public static BitmapFont title;
    /** Huge banner text. */
    public static BitmapFont banner;

    /** Not instantiable. */
    private Fonts() {
    }

    /** Loads all fonts. Call once after libGDX has started. */
    public static void load() {
        FreeTypeFontGenerator semi = new FreeTypeFontGenerator(Gdx.files.internal("fonts/ChakraPetch-SemiBold.ttf"));
        FreeTypeFontGenerator extra = new FreeTypeFontGenerator(Gdx.files.internal("fonts/ChakraPetch-Bold.ttf"));
        FreeTypeFontGenerator display = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Bungee-Regular.ttf"));
        body = make(semi, 22, Color.WHITE, 0, 2, 0.45f);
        small = make(semi, 17, Color.WHITE, 0, 2, 0.45f);
        hud = make(extra, 19, Color.WHITE, 0, 2, 0.55f);
        title = make(display, 54, new Color(1f, 0.55f, 0.2f, 1f), 2.5f, 5, 0.6f);
        banner = make(display, 38, new Color(0.24f, 0.95f, 1f, 1f), 2f, 4, 0.6f);
        semi.dispose();
        extra.dispose();
        display.dispose();
    }

    /**
     * Rasterises one font.
     *
     * @param gen    generator for the typeface
     * @param size   display size in virtual pixels
     * @param color  fill colour
     * @param border outline width in display pixels
     * @param shadow shadow offset in display pixels
     * @param shadowAlpha opacity of the shadow
     * @return the font, already scaled to display size
     */
    private static BitmapFont make(FreeTypeFontGenerator gen, int size, Color color, float border, int shadow,
                                   float shadowAlpha) {
        FreeTypeFontParameter p = new FreeTypeFontParameter();
        p.size = size * 2;
        p.color = color;
        p.borderWidth = border * 2;
        p.borderColor = new Color(0.03f, 0.04f, 0.12f, 1f);
        p.shadowOffsetX = shadow;
        p.shadowOffsetY = shadow;
        p.shadowColor = new Color(0, 0, 0, shadowAlpha);
        p.minFilter = Texture.TextureFilter.Linear;
        p.magFilter = Texture.TextureFilter.Linear;
        p.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "–—•";
        BitmapFont f = gen.generateFont(p);
        f.getData().setScale(0.5f);
        f.setUseIntegerPositions(false);
        return f;
    }

    /** Frees every font. */
    public static void dispose() {
        body.dispose();
        small.dispose();
        hud.dispose();
        title.dispose();
        banner.dispose();
    }
}
