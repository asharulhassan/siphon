package com.siphon.screens;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.siphon.SiphonGame;
import com.siphon.map.LevelInfo;
import com.siphon.save.Rating;
import com.siphon.save.SaveData;
import com.siphon.ui.Ui;
import java.util.ArrayList;
import java.util.List;

/** Shows the best rating and time per district, read from the save file. */
public class LeaderboardScreen extends MenuScreen {
    /**
     * Creates the screen.
     *
     * @param game the game
     */
    public LeaderboardScreen(SiphonGame game) {
        super(game);
    }

    @Override
    protected void build() {
        root.add(Ui.label("LEADERBOARD", "title")).padBottom(14).row();
        Table t = new Table();
        t.setBackground(Ui.panel());
        t.pad(18);
        t.add(Ui.label("District", "gold")).width(220).left();
        t.add(Ui.label("Rating", "gold")).width(220).left();
        t.add(Ui.label("Time", "gold")).width(90).left().row();
        List<SaveData.ScoreEntry> sorted = new ArrayList<>(game.save.scores);
        sorted.sort((a, b) -> Float.compare(b.rating, a.rating));
        if (sorted.isEmpty()) {
            t.add(Ui.label("Nobody has cleared a district yet.", "default")).colspan(3).padTop(10).row();
        }
        for (SaveData.ScoreEntry e : sorted) {
            t.add(Ui.label(LevelInfo.values()[e.level - 1].title, "default")).left();
            t.add(Ui.label(Math.round(e.rating) + "%  " + Rating.label(e.rating), "default")).left();
            t.add(Ui.label(String.format("%d:%02d", (int) e.time / 60, (int) e.time % 60), "default")).left().row();
        }
        root.add(t).row();
        root.add(Ui.button("Back", this::onBack)).width(200).padTop(16).row();
    }

    @Override
    protected void onBack() {
        game.setScreen(new MainMenuScreen(game));
    }
}
