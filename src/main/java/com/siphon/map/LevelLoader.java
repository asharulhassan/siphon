package com.siphon.map;

import com.badlogic.gdx.Gdx;
import com.siphon.entities.AttackEnemy;
import com.siphon.entities.BarricadeTile;
import com.siphon.entities.BorderTile;
import com.siphon.entities.Canister;
import com.siphon.entities.Crate;
import com.siphon.entities.PowerSource;
import com.siphon.entities.Exit;
import com.siphon.entities.FireEscapeTile;
import com.siphon.entities.GateTile;
import com.siphon.entities.GrateTile;
import com.siphon.entities.JumpEnemy;
import com.siphon.entities.LiveFence;
import com.siphon.entities.MovingPlatform;
import com.siphon.entities.PatrolEnemy;
import com.siphon.entities.Plate;
import com.siphon.entities.PowerItem;
import com.siphon.entities.SiphonDrone;
import com.siphon.entities.SteamVent;
import com.siphon.entities.SteelTile;
import com.siphon.entities.Trap;
import com.siphon.entities.WallTile;
import com.siphon.Tuning;
import java.io.IOException;
import java.io.Reader;
import java.util.Properties;

/** Reads a level from a Java .properties file: each key is "x,y" (0,0 = bottom left) and each value an object type. */
public final class LevelLoader {
    /** Not instantiable. */
    private LevelLoader() {
    }

    /**
     * Loads a level.
     *
     * @param info which level
     * @return the finished level
     */
    public static Level load(LevelInfo info) {
        Properties props = new Properties();
        try (Reader reader = Gdx.files.internal("levels/" + info.file).reader()) {
            props.load(reader);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read level " + info.file, e);
        }
        int maxX = 0;
        int maxY = 0;
        for (String key : props.stringPropertyNames()) {
            String[] parts = key.split(",");
            maxX = Math.max(maxX, Integer.parseInt(parts[0].trim()));
            maxY = Math.max(maxY, Integer.parseInt(parts[1].trim()));
        }
        Level level = new Level(info, maxX + 1, maxY + 1);
        for (String key : props.stringPropertyNames()) {
            String[] parts = key.split(",");
            int tx = Integer.parseInt(parts[0].trim());
            int ty = Integer.parseInt(parts[1].trim());
            int code = Integer.parseInt(props.getProperty(key).trim());
            place(level, info.theme, tx, ty, code);
        }
        level.finish();
        return level;
    }

    /**
     * Creates the object for one cell.
     *
     * @param level the level being built
     * @param theme visual theme
     * @param tx    column
     * @param ty    row
     * @param code  object type code
     */
    private static void place(Level level, Theme theme, int tx, int ty, int code) {
        switch (code) {
            case LevelCodes.WALL:
                level.setTile(tx, ty, new WallTile(tx, ty, theme));
                break;
            case LevelCodes.BORDER:
                level.setTile(tx, ty, new BorderTile(tx, ty, theme));
                break;
            case LevelCodes.ESCAPE:
                level.setTile(tx, ty, new FireEscapeTile(tx, ty, theme));
                break;
            case LevelCodes.STEEL:
                level.setTile(tx, ty, new SteelTile(tx, ty, theme));
                break;
            case LevelCodes.WATER:
                com.siphon.entities.WaterTile w = new com.siphon.entities.WaterTile(tx, ty, theme);
                level.setTile(tx, ty, w);
                level.water.add(w);
                break;
            case LevelCodes.TANK:
                level.sources.add(new PowerSource(tx, ty, PowerSource.Kind.TANK));
                break;
            case LevelCodes.LASER:
                level.traps.add(new com.siphon.entities.LaserGrid(tx, ty, theme));
                break;
            case LevelCodes.SCREEN:
                level.sources.add(new PowerSource(tx, ty, PowerSource.Kind.SCREEN));
                break;
            case LevelCodes.DISH:
                level.sources.add(new PowerSource(tx, ty, PowerSource.Kind.DISH));
                break;
            case LevelCodes.RACK:
                level.sources.add(new PowerSource(tx, ty, PowerSource.Kind.RACK));
                break;
            case LevelCodes.PIPE:
                level.sources.add(new PowerSource(tx, ty, PowerSource.Kind.PIPE));
                break;
            case LevelCodes.GRATE:
                level.setTile(tx, ty, new GrateTile(tx, ty, theme));
                break;
            case LevelCodes.BARRICADE:
                level.setTile(tx, ty, new BarricadeTile(tx, ty, theme));
                break;
            case LevelCodes.GATE:
                GateTile gate = new GateTile(tx, ty, theme);
                level.setTile(tx, ty, gate);
                level.gates.add(gate);
                break;
            case LevelCodes.ARENA_DOOR:
                GateTile door = new GateTile(tx, ty, theme);
                level.setTile(tx, ty, door);
                level.arenaDoors.add(door);
                break;
            case LevelCodes.ENTRY:
                level.setEntry(tx * Tuning.TILE + 8, ty * Tuning.TILE);
                break;
            case LevelCodes.EXIT:
                level.setExit(new Exit(tx, ty, theme));
                break;
            default:
                placeObject(level, theme, tx, ty, code);
                break;
        }
    }

    /**
     * Creates a non-tile object (enemy, trap, pickup, source or mechanism).
     *
     * @param level the level being built
     * @param theme visual theme
     * @param tx    column
     * @param ty    row
     * @param code  object type code
     */
    private static void placeObject(Level level, Theme theme, int tx, int ty, int code) {
        switch (code) {
            case LevelCodes.TRAP:
                level.traps.add(new Trap(tx, ty, theme));
                break;
            case LevelCodes.FENCE:
                level.traps.add(new LiveFence(tx, ty, theme));
                break;
            case LevelCodes.STEAM:
                level.traps.add(new SteamVent(tx, ty, theme));
                break;
            case LevelCodes.PATROL:
                level.enemies.add(new PatrolEnemy(tx, ty, theme));
                break;
            case LevelCodes.ATTACK:
                level.enemies.add(new AttackEnemy(tx, ty, theme));
                break;
            case LevelCodes.JUMP:
                level.enemies.add(new JumpEnemy(tx, ty, theme));
                break;
            case LevelCodes.SIPHON_DRONE:
                level.enemies.add(new SiphonDrone(tx, ty, theme));
                break;
            case LevelCodes.KEY:
                level.pickups.add(new Canister(tx, ty, true));
                break;
            case LevelCodes.CANISTER:
                level.pickups.add(new Canister(tx, ty, false));
                break;
            case LevelCodes.MED_PATCH:
                level.pickups.add(new PowerItem(tx, ty, PowerItem.Kind.MED));
                break;
            case LevelCodes.OVERCHARGE:
                level.pickups.add(new PowerItem(tx, ty, PowerItem.Kind.CELL));
                break;
            case LevelCodes.BOOTS:
                level.pickups.add(new PowerItem(tx, ty, PowerItem.Kind.BOOTS));
                break;
            case LevelCodes.SHIELD:
                level.pickups.add(new PowerItem(tx, ty, PowerItem.Kind.SHIELD));
                break;
            case LevelCodes.CHIMNEY:
                level.sources.add(new PowerSource(tx, ty, PowerSource.Kind.CHIMNEY));
                break;
            case LevelCodes.BARREL:
                level.sources.add(new PowerSource(tx, ty, PowerSource.Kind.BARREL));
                break;
            case LevelCodes.LAMP:
                level.sources.add(new PowerSource(tx, ty, PowerSource.Kind.LAMP));
                break;
            case LevelCodes.PYLON:
                level.sources.add(new PowerSource(tx, ty, PowerSource.Kind.PYLON));
                break;
            case LevelCodes.TRANSFORMER:
                level.sources.add(new PowerSource(tx, ty, PowerSource.Kind.TRANSFORMER));
                break;
            case LevelCodes.CRATE:
                level.crates.add(new Crate(tx, ty));
                break;
            case LevelCodes.PLATE:
                level.plates.add(new Plate(tx, ty));
                break;
            case LevelCodes.RAIL:
                level.platforms.add(new MovingPlatform(tx, ty));
                break;
            case LevelCodes.LAMP_POST:
                level.lamps.add(new com.siphon.entities.ArenaLamp(tx, ty));
                break;
            case LevelCodes.BIG_SCREEN:
                level.bossScreens.add(new com.siphon.entities.BossScreen(tx, ty));
                break;
            default:
                placeBoss(level, theme, tx, ty, code);
                break;
        }
    }

    /**
     * Creates a boss.
     *
     * @param level the level being built
     * @param theme visual theme
     * @param tx    column
     * @param ty    row
     * @param code  boss code
     */
    private static void placeBoss(Level level, Theme theme, int tx, int ty, int code) {
        com.siphon.entities.Boss boss;
        switch (code) {
            case LevelCodes.BLACKOUT:
                boss = new com.siphon.entities.Blackout(tx, ty, theme);
                break;
            case LevelCodes.OVERLOAD:
                boss = new com.siphon.entities.Overload(tx, ty, theme);
                break;
            case LevelCodes.UNDERTOW:
                boss = new com.siphon.entities.Undertow(tx, ty, theme);
                break;
            case LevelCodes.ANCHOR:
                boss = new com.siphon.entities.Anchor(tx, ty, theme);
                break;
            case LevelCodes.CONDUCTOR:
                boss = new com.siphon.entities.Conductor(tx, ty, theme);
                break;
            default:
                return;
        }
        level.bosses.add(boss);
        level.enemies.add(boss);
    }
}
