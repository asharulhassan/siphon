package com.siphon.screens;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.siphon.SiphonGame;
import com.siphon.map.LevelInfo;
import com.siphon.save.Rating;
import com.siphon.ui.Ui;

/** The district map: four districts in order, each unlocked by finishing the one before. */
public class LevelSelectScreen extends MenuScreen {
    /**
     * Creates the map.
     *
     * @param game the game
     */
    public LevelSelectScreen(SiphonGame game) {
        super(game);
    }

    /** Boss of each district, in order. */
    private static final String[] BOSSES = {"Blackout", "Overload", "Undertow", "Anchor + Conductor"};

    @Override
    protected void build() {
        root.add(Ui.label("DISTRICT MAP", "title")).padBottom(6).row();
        root.add(Ui.label("FREED " + game.save.freed + "     DRAINED " + game.save.drained
                + "     DEATHS " + game.save.deaths, "foam")).padBottom(22).row();
        Table row = new Table();
        for (LevelInfo info : LevelInfo.values()) {
            row.add(card(info)).width(222).fillY().pad(0, 6, 0, 6);
        }
        root.add(row).row();
        root.add(Ui.button("Main menu", this::onBack)).width(220).padTop(16).row();
    }

    /**
     * Builds the card of one district.
     *
     * @param info the district
     * @return the card
     */
    private Table card(LevelInfo info) {
        boolean open = info.ordinal() < game.save.unlocked;
        Table t = new Table();
        t.setBackground(Ui.panel());
        t.pad(16, 14, 16, 14).top().left();
        t.defaults().left().growX();
        t.add(Ui.label("DISTRICT " + (info.ordinal() + 1), "goldsmall")).padBottom(2).row();
        Label title = Ui.label(open ? info.title : "???", "default");
        title.setWrap(true);
        t.add(title).padBottom(12).row();
        t.add(line("SOURCE", open ? info.utility : "-")).row();
        t.add(line("POWER", open ? info.reward : "-")).row();
        t.add(line("BOSS", open ? BOSSES[info.ordinal()] : "-")).padBottom(12).row();
        float best = game.save.bestRating(info.ordinal() + 1);
        Label status = Ui.label(!open ? "LOCKED" : best < 0 ? "NOT CLEARED" : Math.round(best) + "% " + Rating.label(best),
                !open ? "small" : "foam");
        t.add(status).expandY().bottom().padBottom(10).row();
        t.add(Ui.button(open ? "Enter" : "Locked", () -> {
            if (open) {
                game.setScreen(new GameScreen(game, info));
            }
        })).height(44).row();
        return t;
    }

    /**
     * Builds one "LABEL  value" line of a card.
     *
     * @param label grey label
     * @param value value
     * @return the line
     */
    private Table line(String label, String value) {
        Table l = new Table();
        Label k = Ui.label(label, "small");
        k.setColor(0.55f, 0.6f, 0.78f, 1f);
        l.add(k).width(80).left().top();
        Label v = Ui.label(value, "small");
        v.setWrap(true);
        l.add(v).growX().left().padBottom(4);
        return l;
    }

    @Override
    protected void onBack() {
        game.setScreen(new MainMenuScreen(game));
    }
}
