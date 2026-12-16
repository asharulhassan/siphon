# Siphon – game design (best-of-the-best version)

A 2D side-scrolling platformer. Wren, who was born without a spark, can drain power from anything that holds it. She climbs through four districts of Kestrel to rescue her brother Rook from Helix Power.

Inspired by the absorb-powers idea in *inFAMOUS Second Son*. The story, city, characters, powers and bosses here are our own. Never use that game's names, art, logos or characters. Section 9 lists what is deliberately different.

Visual boards: see `docs/design-canvas/README.md`. The **Journey** board (`SiphonJourney.dc.html`) is the one-page summary of this file. The older Siphon boards (Powers, Enemies, Progression, Map) still show an earlier lineup (Lumen, Basalt, Lamplighter, Prism); **this file wins where they differ.**

---

## 1. World rules

- **Sparks:** about one person in a hundred in Kestrel is born with a spark, a power over one element.
- **Helix Power** runs the city's utilities (gas, electricity, water, phone network) and fuels them with sparks. It hunts people with sparks and drains them into glass canisters.
- **Detection:** using a spark makes a blip on Helix's grid. That's why people hide their sparks.
- **Sparks grow back.** Helix keeps people alive in Helix Tower and drains them again and again. The tower runs on people.
- **Wren was born empty:** no spark of her own, but able to hold any. Helix's machines are a crude copy of what she does naturally. That's the title.
- **Enforcers:** some people with sparks made a deal (serve Helix and you won't be drained). The bosses are these people.

## 2. Opening story (8 panels, `SiphonStory.dc.html`)

1. **Kestrel:** people are born with sparks. Helix hunts them. Using your spark gets you noticed.
2. **The blackout:** the city's grid fails. Rook, Wren's little brother, lights his hand so the neighbours can find the stairs. Wren: "Rook, put it out!"
3. **One light:** on Helix's monitors, the whole city is dark except one dot. Drones are dispatched.
4. **The rooftop:** the drones catch Rook and start pulling his spark into a canister.
5. **The smash:** Wren smashes the canister so the fire can go back to Rook. It rushes into her instead, all of it.
6. **Lights out:** the surge knocks her out. The drones carry Rook to Helix Tower.
7. **Dawn:** she wakes with heat under her skin. A chimney's fire bends towards her hand.
8. **The climb:** Rook is alive in the tower. Four districts, four pump stations, canisters full of people to free or drain. → Level 1.

The blackout was caused on purpose by **Blackout**, the first boss, to flush out people with sparks.

## 3. The journey

Pattern for every district: arrive with a new power, use it through the level, fight the boss guarding that district's pump station, wreck the station, **gain the next power**. After each boss, choose whether to free or drain their spark.

| District | Utility Helix controls | You use | Recharge from | Boss | How you beat the boss | You gain |
|---|---|---|---|---|---|---|
| 1 Old Town | Gas | **Ember** (Rook's fire) | Chimneys, fire barrels, gas lamps | **Blackout**: swallows light, hunts you in the dark | Your fire is the only light; burn gas lamps to catch him in the open | **Magnet** |
| 2 Power Yards | Electricity | **Magnet** | Pylons, transformers, steel cables | **Overload**: electrifies the metal floor in waves | Hang from steel beams above the floor, pull metal crates into him to short him out | **Frost** |
| 3 Waterworks | Water | **Frost** | Water tanks, pipes, fountains | **Undertow**: floods the arena, turns into water to dodge | Freeze the waves into stairs, freeze him solid while he is water | **Static** |
| 4 Helix Tower | Phone network + the core | **Static** + all four | Screens, satellite dishes, server racks | **Anchor** (mid-boss): TV presenter who dives through screens. Then **the Conductor**: Helix's director, born without a spark, wearing a harness of four stolen sparks | Anchor: bait him out with a Static decoy. Conductor: one phase per element; drain each element off him with the matching power | The ending |

Power order teaches step by step: dash and burn → cling and pull → build your own platforms → teleport and trick → combine all four.

## 4. Powers

Each power has its own charge meter. Using it drains the meter; draining a source (hold E) refills it. **Draining a source also changes the level** (puzzle hook).

| Power | Movement | Puzzles | Fight | Draining a source changes the level | Upgrades (3 tiers) |
|---|---|---|---|---|---|
| **Ember** | Smoke-dash through grates and between drones | Burn wooden barricades, rope bridges | Fireball stun | Drain a burning chimney → the path above it becomes safe | Longer dash → dash through and stun drones → fire trail burns barricades |
| **Magnet** | Cling to steel beams and walls; ride magnetic rails | Pull/push metal crates onto pressure plates | Pull drones into walls | Drain a pylon → that area's live fences switch off | Longer cling → pull from further → throw crates |
| **Frost** | Freeze water into platforms; slide fast on ice | Make your own bridges and stairs from water | Freeze enemies for a few seconds | Drain a tank → the water level drops, revealing new paths | Bigger platforms → longer freeze → ice lasts until you leave |
| **Static** | Teleport between screens | Decoy holds a plate or lures drones and bosses | Short invisibility | Drain a screen → the drones it guides lose track of you | Longer invisibility → decoy lasts longer → teleport across the whole level |

Upgrades are bought at hacked Helix terminals with **residue** (from wrecked drones) and **core shards** (from secret rooms).

## 5. Free or drain (karma)

Every bottled spark (canister) found in a level, and every defeated boss, is a choice:
- **Free it:** the person goes home. Later they help: open a gate, light a room, distract a boss.
- **Drain it:** an instant free upgrade tier. That's what Helix does.

Canisters carry name labels; missing-person posters and freed people's lines ("They took my sister too") hint that there are many people like Rook.

**The reveal at the top of the tower:** hundreds of people in pods, Rook among them. **The fire Wren has used all game is Rook's own spark.**

| Karma | Ending |
|---|---|
| Mostly freed | Wren gives Rook his fire back and loses her first power. Freed people help shut the tower down. The city goes dark for a night, then people light it themselves. |
| Mixed | Wren frees Rook but keeps his fire. He's safe but has lost what made him him. |
| Mostly drained | Wren is stronger than Helix ever was. She frees Rook; he looks at her the way they looked at the drones. |

Code: a `KarmaManager` with `freed` / `drained` counters, events to the `AchievementManager`, saved with the save system, compared at the end to pick one of three ending screens.

## 6. Enemies, traps, pickups

One Java class per behaviour, reskinned per district. The bosses are simple state machines with 2–3 attack patterns.

| | Old Town | Power Yards | Waterworks | Helix Tower |
|---|---|---|---|---|
| **Patrol** | Sweeper drone | Cable crawler (along wires and ceilings) | Pipe crawler | Sentinel (armoured) |
| **Attack** (wakes in range, charges, stops at walls) | Warden | Arc turret (fires when you are in range) | Pressure hound (charges along pipes) | Static hound (teleports next to you: a listed bonus feature) |
| **Jump** (fixed x, timer) | Hopper bot | Piston guard | Water jet (bursts on a timer) | Dish leaper |
| **Trap** | Live fence, steam vent, broken glass | Live floor plates, arc lines | Scalding pipes | Laser grids |
| **Gap** | Between rooftops | Pits in the yard | Drains / deep water | Shafts in the tower |
| **3rd creative obstacle** | **Siphon drone**: its beam drains *your* active power's charge. Destroy it to get the charge back. Present in every district. | | | |

- **Key:** a spark canister per level unlocks the district gate (acts as a wall until collected).
- **Pickups (spec):** med patch (+1 heart, the collectable life), overcharge cell (fills every meter), kinetic boots (speed), spark shield (one free hit).
- **Collectibles:** bottled sparks in secret rooms → achievements, 100% completion.

## 7. HUD and menus

- HUD: hearts + deaths this level + total deaths; power wheel (owned powers, active one highlighted) with the active power's charge meter; timer; key status; sparks freed / drained; arrow to the exit.
- Menus (libGDX): main menu (Continue, New game, Settings/keys, Leaderboard, Quit), district map with linear unlock, Esc pause, level complete, game over, victory/ending screens.

## 8. How Siphon covers the marking

| Extension | In Siphon |
|---|---|
| Semi-solid platforms | Fire escapes, shop awnings, catwalks |
| Moving platforms | Magnetic rails, lifts in the Power Yards, floating ice |
| Destructible terrain | Ember burns barricades; Magnet pulls apart scrap walls |
| Puzzles | Magnet crates on plates, Frost bridges, Static decoys on plates |
| Save system | Progress, powers, upgrades, karma, terminal purchases (the "shop") |
| Achievements | Events from freeing/draining, bosses, secret rooms |
| Hidden areas | Behind burnt barricades, under drained water, through screens |
| Developer console | e.g. `give magnet`, `charge 100`, `karma +5` |
| Leaderboards | Best time / score per district |
| Character progression | **The whole game:** each power is permanent, gained at a key point, upgraded in tiers |

Bonus hooks: combat (fireball, freezing), teleporting enemies (static hound), light levels (Blackout's dark arena, Ember as light), different surfaces with unique physics (ice), movable objects (Magnet crates), several powers.

## 9. What is deliberately different from Second Son

| Second Son | Siphon |
|---|---|
| 3D open-world combat game | 2D platformer, fixed levels, movement + puzzles |
| Powers absorbed from other people by touch | Powers taken by wrecking Helix's pump stations; people's sparks are the free-or-drain choice |
| Smoke, neon, video, concrete | Ember, Magnet, Frost, Static (only Ember's smoke dash echoes Second Son) |
| Government agency hunting people with powers | Utility company harvesting people to run a city |
| Karma from combat behaviour and story choices, blue/red power trees | Karma from every collectible: power now vs help later; decides the ending |

## 10. Scores (team-agreed rubric, see `COMPARISON.md`)

Powers: Magnet 83, Frost 81, Static 74, Ember 73 (average 78). Bosses: Blackout 85, Overload 82, Undertow 78, Anchor 78, Conductor 77 (average 80).

## 11. Scope and risks (honest)

- **Four powers = four movement systems** plus four charge meters and animations for each. This is the most code of all concepts.
- **Five bosses** are not required by the spec; they count toward bonus points (combat).
- Free city-at-night tiles exist (Kenney/OpenGameArt); Wren needs custom animations per power.

Build order if chosen:
1. Minimum requirements with Ember only, one district.
2. Magnet district, then Frost, then Static (each with its sources and puzzles, no boss).
3. Extensions.
4. Bosses in this order: Blackout → Overload → Undertow → Anchor → Conductor (cut the Conductor to two phases if short on time).
