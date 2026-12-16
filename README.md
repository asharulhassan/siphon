# Siphon

A 2D side-view platformer in Java and libGDX (reference build for the TUM Campus Heilbronn FoP project).

**Story.** Kestrel runs on sparks: every child is born with a small fire in their hands. Wren was born without one. When Helix Power
starts draining people's sparks into glass canisters and takes her brother Rook, Wren smashes a canister and the fire rushes into
her. She can now drain power from anything that holds it. She climbs four districts of the city to the top of Helix Tower. At the
top she learns that the fire she has used all game is Rook's own spark.

## Run

```bash
./gradlew run
```

Needs JDK 17+. On macOS in IntelliJ add the VM option `-XstartOnFirstThread` to the run configuration.

## Controls (remappable in Settings, saved to `~/.siphon/settings.json`)

| Action | Keys |
|---|---|
| Move | Left/Right or A/D |
| Jump (hold for higher) | Up, W or Space |
| Drop through a fire escape | Down or S |
| Smoke dash (Ember, 25) / Magnet push (12) / Frost ice bridge (20) / Static blink (25) | Shift |
| Fireball (Ember, 15) / Magnet pull (12) / Frost ice shot (15) / Static decoy (20) | F or J |
| Cloak (Static, hold on the ground; 12 per second) | Down or S |
| Drain a source (hold); switches to that source's power | E |
| Switch power | Q or Tab |
| Zoom | + / - |
| Pause menu | Esc |

## Game mechanics

* **Drain (hold E).** Chimneys, fire barrels and gas lamps hold fire. Draining refills Ember and changes the level: a burning
  chimney blocks an alley until it is drained.
* **Ember.** Smoke dash goes through grates and live fences and makes Wren invulnerable. Ember slowly refills to 30 on its own
  (pilot light), so you are never stuck at zero. A fireball stuns enemies, wrecks siphon drones and burns
  barricades. Upgrade tiers: longer dash, dash stuns enemies, dash burns barricades.
* **Magnet (district 2 on).** Steel tiles carry a cyan strip. Touch steel in the air to cling: hold towards a steel wall to
  climb it, jump to kick off, or grab a steel ceiling and move along it. Clinging slowly uses Magnet. F pulls and Shift
  pushes the steel crate or siphon drone in front of Wren (12 each): a crate on a pressure plate opens the gate, a drone
  thrown into a wall is wrecked. Pylons and transformers fill Magnet; a drained pylon kills every live fence near it.
* **Frost (district 3 on).** Shift freezes the water ahead of Wren into an ice bridge that melts after 9 seconds. F throws
  an ice shot that arcs down, freezes the water where it lands and freezes robots into ice blocks Wren can stand on. Ice is
  slippery (faster, slow to stop). Falling into deep water sweeps her back to the last safe ground and costs a heart.
  Tanks and burst pipes fill Frost; a drained tank lowers the water around it (and empties a flooded tunnel).
* **Static (district 4).** Shift blinks Wren up to 4 tiles ahead, even through a wall, to the furthest free spot. F drops a
  decoy that drones and guards chase for 6 seconds; spark plates sense the decoy (not Wren), so a decoy on a plate holds its
  gate open. Holding Down on the ground cloaks her: lasers and drones ignore her, but she walks slowly. Screens, dishes and
  server racks fill Static; a drained screen shuts down the lasers it runs, a drained dish blinds its drones.
* **Bosses.** Each district ends in a boss arena; the doors lock and the camera holds until the boss falls. Each boss is
  hurt by one trick, named on its health bar: **Blackout** (Old Town) only in lamplight (light a lamp with a fireball when
  he is next to it); **Overload** (Power Yards) by a steel crate flung with Magnet, while you dodge his live floor on the
  steel columns and beams; **Undertow** (Waterworks) frozen with an ice shot while he rolls as a wave, then shattered with
  fire; **Anchor** (Helix Tower) baited out of his screens by a Static decoy; **the Conductor** one phase per stolen power,
  each broken with that power and then drained (hold E). Knocked out in an arena, Wren gets up at the door and the fight
  restarts. Every boss drops its bottled spark: free it or drain it.
* **Bottled sparks (karma).** Each canister is a choice. Free it for a heart and karma, or drain it for an instant Ember tier.
  The totals pick one of three endings.
* **Siphon drone** (the third, creative obstacle). Its beam drains Wren's active power while she stays in it. Destroying it with
  fireballs returns what it stole.
* **Stomp.** Landing on an enemy or a siphon drone knocks it out and bounces Wren up (hold jump to bounce higher).
* **Coach cards.** A floating card in the level names the power for the obstacle just ahead; the pause menu has a How to play page.
* **Key.** A key canister per district opens the exit door.
* **Pickups.** Med patch (+1 heart), overcharge cell (fills meters), kinetic boots (speed), spark shield (absorbs one hit).
* **Gaps and water** cost a heart and return Wren to the last firm ground she stood on, with at least 50 Ember (40 of any
  other power) so a district can never be soft-locked.
* **Score.** A rating from time, hearts lost and sparks handled; best per district is stored and shown on the leaderboard.

New game opens with an animated eight-scene intro (Space skips a caption, Esc skips the intro) and then goes straight into
Old Town.

Status of the full design: Ember (Old Town), Magnet (Power Yards: steel climb, ceiling hang over a pit, crate-and-gate
puzzle, pylon and fences, steel tower) and Frost (Waterworks: ice bridges, frozen-robot step, tank and flooded tunnel, key
island) and Static (Helix Tower: cloak through a laser hall, blink wall, decoy on a spark plate, dish and drone hall,
screen-powered lasers, sealed key vault) are playable. The five boss fights are playable. The terminal shop is designed (see
`docs/DESIGN.md`) but not implemented yet. `tools/build_level1.py` to `build_level4.py` generate the four maps; `tools/arena.py` builds the boss arenas.

## Code structure

```
com.siphon
  Launcher, SiphonGame, Tuning, DevHooks (test switches)
  entities   GameObject
               Tile -> WallTile -> BorderTile, GateTile, SteelTile, BarricadeTile, GrateTile, FireEscapeTile (semi-solid)
               MovingBody -> Wren, Enemy -> PatrolEnemy, AttackEnemy, JumpEnemy, SiphonDrone ; Crate
               Tile -> WaterTile ; MovingBody -> Decoy
               Trap -> LiveFence, SteamVent, LaserGrid ; Pickup -> PowerItem, Canister
               PowerSource, Fireball, Exit, Plate, MovingPlatform, Decor ; Particles ; Power (enum)
  map        Level, LevelLoader (.properties), LevelCodes, LevelInfo, Theme
  screens    GameScreen, MainMenuScreen, LevelSelectScreen, StoryScreen, EndingScreen, SettingsScreen,
             LeaderboardScreen, HowToScreen, MessageScreen, MenuScreen
  save       Settings, Controls (key bindings, JSON), SaveData (JSON progress), Rating
  ui         Art (all textures, drawn in code), Pix (pixel canvas), Hud, Coach, Fonts, Ui
  audio      Audio
```

Movement is `position += velocity * deltaTime` with smooth tile collisions. The camera eases towards Wren with look-ahead, keeps
her inside the middle 80% of the view, supports zoom and window resizing, and stays inside the level.

## Levels

Levels are Java `.properties` files in `assets/levels`: key `x,y` (0,0 bottom-left), value = object code. Codes 0 to 6 are the
course spec (wall, border, entry, exit, trap, enemy, key); ours start at 7 (see `map/LevelCodes.java`).
`tools/build_level1.py` to `tools/build_level4.py` generate them. Test switches (for developers):
`./gradlew run --args="--level 1 --at 40,3 --god 1 --bot smart --shot 120:/tmp/a.png --quit 600"`.

## Assets and licences

All art is generated in code at start-up (`ui/Art.java`), and all sound and music is synthesised by `tools/gen_audio.py`, so there
are no third-party image or audio files. Fonts (SIL Open Font License): Bungee (David Jonathan Ross) and Chakra Petch
(Cadson Demak), from Google Fonts. libGDX (Apache 2.0) and its FreeType extension are the only dependencies.
