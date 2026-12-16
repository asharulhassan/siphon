package com.siphon.screens;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.siphon.SiphonGame;
import com.siphon.save.Settings;
import com.siphon.save.Settings.Action;
import com.siphon.ui.Ui;

/** A one-page guide to Wren's moves and powers, reachable from the main menu and the pause menu. */
public class HowToScreen extends MenuScreen {
    /** Screen to return to. */
    private final Screen back;

    /** Page shown: 0 Ember, 1 Magnet, 2 Frost, 3 Static. */
    private int page;

    /**
     * Creates the guide.
     *
     * @param game the game
     * @param back screen to return to
     */
    public HowToScreen(SiphonGame game, Screen back) {
        super(game);
        this.back = back;
    }

    @Override
    protected void build() {
        root.add(Ui.label("HOW TO SIPHON", "title")).padBottom(0).row();
        Table tabs = new Table();
        String[] names = {"Ember", "Magnet", "Frost", "Static"};
        for (int i = 0; i < names.length; i++) {
            final int target = i;
            tabs.add(Ui.button(page == i ? "[ " + names[i] + " ]" : names[i], () -> showPage(target))).width(150).padRight(8);
        }
        root.add(tabs).padBottom(4).row();
        Table grid = new Table();
        if (page == 1) {
            magnetCards(grid);
        } else if (page == 2) {
            frostCards(grid);
        } else if (page == 3) {
            staticCards(grid);
        } else {
            emberCards(grid);
        }
        root.add(grid).row();
        root.add(Ui.button("Back", this::onBack)).width(220).padTop(6).row();
    }

    /**
     * Chooses which page is shown first.
     *
     * @param first 0 Ember, 1 Magnet, 2 Frost, 3 Static
     * @return this screen
     */
    public HowToScreen startOn(int first) {
        page = first;
        return this;
    }

    /**
     * Switches to another page.
     *
     * @param target 0 Ember, 1 Magnet, 2 Frost, 3 Static
     */
    private void showPage(int target) {
        page = target;
        root.clear();
        build();
    }

    /**
     * Adds the basics and Ember cards.
     *
     * @param grid the grid
     */
    private void emberCards(Table grid) {
        card(grid, "wren_run", k(Action.LEFT) + " " + k(Action.RIGHT) + " / " + k(Action.JUMP), "RUN AND JUMP",
                "Hold jump to leap higher. " + k(Action.DOWN) + " drops down.");
        card(grid, "source_chimney", "HOLD " + k(Action.DRAIN), "DRAIN",
                "Stand by fire to fill Ember.");
        card(grid, "wren_dash", k(Action.DASH), "SMOKE DASH  · 25",
                "Turn to smoke: through grates and fences.");
        grid.row();
        card(grid, "fireball", k(Action.FIRE), "FIREBALL  · 15",
                "Burns barricades, stuns guards, hurts drones.");
        card(grid, "sweeper_OLD_TOWN", "LAND ON TOP", "STOMP",
                "Land on a robot to wreck it. Sides hurt.");
        card(grid, "drone_OLD_TOWN", "STOMP / FIRE", "SIPHON DRONE",
                "Steals your power. Wreck it to get it back.");
        grid.row();
        card(grid, "canister_full", "TOUCH", "BOTTLED SPARK",
                "Free (+1 heart) or drain (upgrade).");
        card(grid, "canister_key", "TOUCH", "KEY CANISTER",
                "One per district. It unlocks the exit door.");
        card(grid, "item_shield", k(Action.POWER), "MORE POWERS",
                "One per district: Magnet, Frost, Static. Swap: " + k(Action.POWER) + ".");
    }

    /**
     * Adds the Static cards.
     *
     * @param grid the grid
     */
    private void staticCards(Table grid) {
        card(grid, "source_screen", "HOLD " + k(Action.DRAIN), "DRAIN SCREENS",
                "Fills Static and kills the lasers it runs.");
        card(grid, "source_dish", "HOLD " + k(Action.DRAIN), "DRAIN DISHES",
                "Drones it guided lose track of you.");
        card(grid, "wren_dash", k(Action.DASH), "BLINK  · 25",
                "Teleport 4 tiles ahead, even through walls.");
        grid.row();
        card(grid, "wren_idle", k(Action.FIRE), "DECOY  · 20",
                "A copy drones chase. It holds plates for 6 s.");
        card(grid, "laser_emitter", "HOLD " + k(Action.DOWN), "CLOAK",
                "Lasers and drones ignore you. Walk slowly.");
        card(grid, "plate", "DECOY ON IT", "SPARK PLATES",
                "They sense sparks, not you. Gates shut again.");
    }

    /**
     * Adds the Frost cards.
     *
     * @param grid the grid
     */
    private void frostCards(Table grid) {
        card(grid, "source_tank", "HOLD " + k(Action.DRAIN), "DRAIN TANKS",
                "Fills Frost and drops the water level nearby.");
        card(grid, "ice_top", k(Action.DASH), "ICE BRIDGE  · 20",
                "Freezes the water ahead. It melts in 9 s.");
        card(grid, "iceshot", k(Action.FIRE), "ICE SHOT  · 15",
                "Arcs down: freezes water and robots.");
        grid.row();
        card(grid, "sweeper_WATERWORKS", "FREEZE IT", "ICE STEP",
                "A frozen robot is a block you can stand on.");
        card(grid, "water", "DON'T FALL IN", "DEEP WATER",
                "It sweeps you back to safe ground: -1 heart.");
        card(grid, "ice", "RUN", "SLIPPERY ICE",
                "Faster on ice, but slow to stop.");
    }

    /**
     * Adds the Magnet cards.
     *
     * @param grid the grid
     */
    private void magnetCards(Table grid) {
        card(grid, "source_pylon", "HOLD " + k(Action.DRAIN), "DRAIN PYLONS",
                "Fills Magnet and kills the fences near it.");
        card(grid, "wren_cling", "JUMP AT STEEL", "CLING AND CLIMB",
                "Touch cyan steel mid-air. Hold towards it to climb.");
        card(grid, "wren_hang", "JUMP UP", "HANG",
                "Grab a steel ceiling and move. " + k(Action.DOWN) + " lets go.");
        grid.row();
        card(grid, "crate", k(Action.FIRE) + " PULL  " + k(Action.DASH) + " PUSH", "MOVE CRATES  · 12",
                "Throw a steel crate onto a plate to open a gate.");
        card(grid, "drone_POWER_YARDS", k(Action.DASH) + " / " + k(Action.FIRE), "SLAM DRONES  · 12",
                "Throw a drone into a wall to wreck it.");
        card(grid, "diamond", k(Action.POWER), "SWITCH POWER",
                "Draining a source picks its power for you.");
    }

    /**
     * Returns a key name for an action.
     *
     * @param a action
     * @return key name in capitals
     */
    private static String k(Action a) {
        return Settings.get().keyName(a).toUpperCase();
    }

    /**
     * Adds one card to the grid.
     *
     * @param grid  the grid
     * @param icon  art key of the picture
     * @param keys  keys to press
     * @param title card title
     * @param text  explanation
     */
    private void card(Table grid, String icon, String keys, String title, String text) {
        Table c = new Table();
        c.setBackground(Ui.panel());
        c.pad(8, 10, 8, 10);
        Image img = new Image(game.art.region(icon));
        img.setScaling(Scaling.fit);
        c.add(img).size(44, 44).padRight(8).top();
        Table words = new Table();
        words.add(Ui.label(title, "goldsmall")).left().row();
        words.add(Ui.label(keys, "foamsmall")).left().row();
        Label l = Ui.label(text, "small");
        l.setWrap(true);
        l.setAlignment(Align.topLeft);
        words.add(l).width(214).left().padTop(2);
        c.add(words).top().left();
        grid.add(c).width(304).height(104).pad(4);
    }

    @Override
    protected void onBack() {
        game.setScreen(back);
    }
}
