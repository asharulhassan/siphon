package com.siphon.screens;

import com.siphon.SiphonGame;
import com.siphon.ui.Ui;

/** The final screen: one of three endings chosen by how many sparks Wren freed or drained. */
public class EndingScreen extends MenuScreen {
    /**
     * Creates the ending.
     *
     * @param game the game
     */
    public EndingScreen(SiphonGame game) {
        super(game);
    }

    @Override
    protected void build() {
        int freed = game.save.freed;
        int drained = game.save.drained;
        String title;
        String body;
        if (freed > 0 && freed >= drained * 2) {
            title = "THE CITY LIGHTS UP";
            body = "Every freed spark finds its way home. Strangers press into the tower to carry Wren out.";
        } else if (drained > freed * 2) {
            title = "THE LAST FIRE";
            body = "The tower goes dark, and so does the city. Wren holds more fire than anyone in Kestrel, and nobody is left to light.";
        } else {
            title = "A FLICKER OF DAWN";
            body = "Some sparks go home, some do not. Kestrel wakes up dim, but awake.";
        }
        game.save.started = true;
        root.add(Ui.label(title, "title")).padBottom(14).row();
        root.add(Ui.paragraph("At the top of the tower Wren finds Rook, and understands: the fire she has used all game was "
                + "Rook's own spark. It never left him. It was only waiting for her hand.\n\n" + body
                + "\n\nSparks freed " + freed + "   ·   drained " + drained)).width(720).padBottom(22).row();
        root.add(Ui.button("Leaderboard", () -> game.setScreen(new LeaderboardScreen(game)))).width(300).pad(4).row();
        root.add(Ui.button("Main menu", () -> game.setScreen(new MainMenuScreen(game)))).width(300).pad(4).row();
    }
}
