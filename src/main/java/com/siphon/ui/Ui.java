package com.siphon.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.siphon.audio.Audio;

/** Builds the scene2d skin in code and creates menu widgets with a consistent look. */
public final class Ui {
    /** Gold accent colour. */
    public static final Color GOLD = new Color(1f, 0.85f, 0.42f, 1f);
    /** Sea-foam text colour. */
    public static final Color FOAM = new Color(0.24f, 0.95f, 1f, 1f);
    /** The skin. */
    private static Skin skin;
    /** Panel background. */
    private static NinePatchDrawable panel;

    /** Not instantiable. */
    private Ui() {
    }

    /**
     * Creates the skin. Call once after the art and fonts exist.
     *
     * @param art the art, used for the nine-patch images
     */
    public static void init(Art art) {
        skin = new Skin();
        skin.add("default", new Label.LabelStyle(Fonts.body, Color.WHITE));
        skin.add("title", new Label.LabelStyle(Fonts.title, Color.WHITE));
        skin.add("gold", new Label.LabelStyle(Fonts.body, GOLD));
        skin.add("foam", new Label.LabelStyle(Fonts.body, FOAM));
        skin.add("goldsmall", new Label.LabelStyle(Fonts.small, GOLD));
        skin.add("small", new Label.LabelStyle(Fonts.small, new Color(0.85f, 0.92f, 0.96f, 1f)));
        skin.add("foamsmall", new Label.LabelStyle(Fonts.small, FOAM));
        panel = nine(art, "panel9", 18);
        TextButton.TextButtonStyle tb = new TextButton.TextButtonStyle();
        tb.font = Fonts.body;
        tb.fontColor = Color.WHITE;
        tb.overFontColor = Color.WHITE;
        tb.disabledFontColor = new Color(0.62f, 0.66f, 0.72f, 1f);
        tb.up = nine(art, "button9_up", 16);
        tb.over = nine(art, "button9_over", 16);
        tb.down = nine(art, "button9_down", 16);
        tb.disabled = nine(art, "button9_dis", 16);
        tb.pressedOffsetY = -2;
        skin.add("default", tb);
        Slider.SliderStyle ss = new Slider.SliderStyle();
        SpriteDrawable bar = (SpriteDrawable) new TextureRegionDrawable(art.region("white")).tint(new Color(0.12f, 0.26f, 0.4f, 1f));
        bar.setMinHeight(8);
        ss.background = bar;
        SpriteDrawable knob = (SpriteDrawable) new TextureRegionDrawable(art.region("white")).tint(GOLD);
        knob.setMinWidth(14);
        knob.setMinHeight(28);
        ss.knob = knob;
        skin.add("default-horizontal", ss);
    }

    /**
     * Wraps a nine-patch image as a drawable.
     *
     * @param art    art provider
     * @param key    image key
     * @param border size of the unstretched corners
     * @return the drawable
     */
    private static NinePatchDrawable nine(Art art, String key, int border) {
        NinePatch np = new NinePatch(art.region(key), border, border, border, border);
        return new NinePatchDrawable(np);
    }

    /** @return the skin */
    public static Skin skin() {
        return skin;
    }

    /** @return the panel background drawable */
    public static NinePatchDrawable panel() {
        return panel;
    }

    /**
     * Creates a button that plays a click and runs an action.
     *
     * @param text   button text
     * @param action what to do on click
     * @return the button
     */
    public static TextButton button(String text, Runnable action) {
        TextButton b = new TextButton(text, skin);
        b.pad(10, 26, 12, 26);
        b.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Audio.sfx("click");
                action.run();
            }
        });
        return b;
    }

    /**
     * Creates a wrapped, centred paragraph label.
     *
     * @param text the text
     * @return the label
     */
    public static Label paragraph(String text) {
        Label l = new Label(text, skin, "default");
        l.setWrap(true);
        l.setAlignment(com.badlogic.gdx.utils.Align.center);
        return l;
    }

    /**
     * Creates a label in a named style.
     *
     * @param text  the text
     * @param style one of default, title, gold, foam, small
     * @return the label
     */
    public static Label label(String text, String style) {
        return new Label(text, skin, style);
    }
}
