package com.siphon.screens;

import com.siphon.SiphonGame;
import com.siphon.ui.Ui;
import java.util.ArrayList;
import java.util.List;

/** A simple screen with a big title, some text and a few buttons: level complete, game over and victory. */
public class MessageScreen extends MenuScreen {
    /** One button. */
    private static final class Option {
        /** Button text. */
        final String text;
        /** Action on click. */
        final Runnable action;

        /**
         * Creates an option.
         *
         * @param text   button text
         * @param action action
         */
        Option(String text, Runnable action) {
            this.text = text;
            this.action = action;
        }
    }

    /** Big title. */
    private final String title;
    /** Body text. */
    private final String body;
    /** Buttons. */
    private final List<Option> options = new ArrayList<>();

    /**
     * Creates the screen.
     *
     * @param game  the game
     * @param title the title
     * @param body  the text under the title
     */
    public MessageScreen(SiphonGame game, String title, String body) {
        super(game);
        this.title = title;
        this.body = body;
    }

    /**
     * Adds a button.
     *
     * @param text   button text
     * @param action what it does
     * @return this screen, for chaining
     */
    public MessageScreen option(String text, Runnable action) {
        options.add(new Option(text, action));
        return this;
    }

    @Override
    protected void build() {
        root.add(Ui.label(title, "title")).padBottom(14).row();
        root.add(Ui.paragraph(body)).width(700).center().padBottom(24).row();
        for (Option o : options) {
            root.add(Ui.button(o.text, o.action)).width(300).pad(4).row();
        }
    }
}
