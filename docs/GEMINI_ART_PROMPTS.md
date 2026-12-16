# Siphon art prompts (for Gemini or any image model)

Image models know nothing about Siphon. This file gives them the context, the style rules, the exact sizes and the file
names, so every image fits the game and the others. Generate one asset at a time and attach reference images.

## How the pipeline works

1. Export the current art as references: `./gradlew run --args="--screen dumpart"`. This writes every texture to
   `art-reference/` under the exact file name the game uses (343 files, listed with sizes in `docs/ART_INDEX.md`).
2. Start a Gemini chat, paste the **master prompt** below once, then one **asset prompt** per image. Attach the matching
   file from `art-reference/` (shows the size, pose and silhouette) plus your own mood references.
3. Save the result as `assets/art/<same file name>.png` (transparent PNG). Restart the game: the file replaces the art drawn
   in code. Delete it to go back.
4. Any resolution works as long as the **aspect ratio** matches the table. Best: exactly 4x the size in the index
   (a 32x44 sprite becomes 128x176), so one art pixel is a clean 8x8 block.
5. Animation frames are separate files: `wren_run_0.png` ... `wren_run_3.png`. Keep the character in the same spot and
   size in every frame or it will jitter.

Licence note for the course: only copyright-free assets are allowed. Write in the README which images are AI-generated
and with which tool. Never use reference images from other games as more than mood, and never copy characters or logos.

---

## Master prompt (paste once at the start of every chat)

```
You are the art director for SIPHON, an original 2D side-scrolling pixel-art platformer made by a university team in
Java/libGDX. Keep every image consistent with these rules for the whole conversation.

STORY AND WORLD
A rain-soaked neon city at night, ruled by Helix Power, a company that controls the gas, electricity, water and phone
network and "drains" people born with sparks (elemental powers). The hero is Wren, a teenage girl born WITHOUT a spark
who can drain power from the city itself (fire from gas lamps, magnetism from pylons, frost from water tanks, static
from screens). She is searching for her little brother Rook. Tone: hopeful underdog, moody but colourful, not gory.
Four districts: 1 Old Town (gas, fire), 2 Power Yards (electricity, magnetism), 3 Waterworks (water, frost),
4 Helix Tower (network, static, the corporate tower).

STYLE (never break these)
- True pixel art on a strict grid: hard edges, no anti-aliasing, no blur, no soft brushes, no photographic texture,
  no gradients inside sprites (2-4 flat shades per colour instead). Chunky readable silhouettes.
- 1-pixel dark outline in #0B0C1C around characters and props. Light comes from the upper left.
- Palette: deep navy night (#0A0D26, #1B2050, #2A2F5C, #4A5290) with neon accents: cyan #3DF2FF, ember orange #FF6A2A,
  hazard yellow #FFE14A, water blue #6AE0FF, frost #9AE8FF, static magenta #FF3DC8, warm window light #FFD86A.
  Each district leans on its own accent (listed per asset).
- Transparent background (PNG with alpha) for every sprite and prop, and for background layers above the skyline.
- NO text, letters, numbers or logos inside any image. The game draws all text itself with the fonts Bungee (titles)
  and Chakra Petch (interface). Signs use symbols and coloured stripes, never words.
- Characters and enemies are drawn small and side-on (2D platformer view). Enemies and bosses face LEFT; Wren faces RIGHT.
- Original designs only: nothing from existing games, films or brands.

OUTPUT
Exactly the pixel size I give (or the exact multiple I ask for), the character centred and standing on the bottom edge,
nothing cut off, transparent PNG. One image per answer.
```

---

## Backgrounds (per district)

Each district has 4 layers drawn behind the level. The far, mid and near layers scroll at different speeds (parallax)
and repeat sideways, so **their left and right edges must join seamlessly**. Everything above the skyline is transparent.

| File | Shape | Recommended export | Scrolls |
|---|---|---|---|
| `sky_<DISTRICT>.png` | 16:9, full screen | 1920x1080 | does not move |
| `bg_far_<DISTRICT>.png` | 8:3 | 1920x720 | slowest, very distant |
| `bg_near_<DISTRICT>.png` | 2:1 | 1440x720 | middle |
| `bg_mid_<DISTRICT>.png` | 10:3 | 2400x720 | fastest, closest |

`<DISTRICT>` is `OLD_TOWN`, `POWER_YARDS`, `WATERWORKS` or `HELIX_TOWER`. Keep the bottom quarter of every layer dark
and plain: the level's ground covers it and the HUD sits on top.

Background prompt template:

```
Background layer for SIPHON, district: <DISTRICT NAME>. Layer: <sky | far | near | mid>.
Size <W>x<H>, transparent above the skyline, left and right edges tile seamlessly, no text.
Mood: <district mood from below>. Detail level: <far = flat silhouettes in one or two shades, few lit windows;
near = more shapes and windows; mid = closest buildings with neon signs (symbols only), rooftop props, rain-wet edges>.
Keep the values darker than the gameplay layer so characters stay readable.
```

District moods:

- **Old Town** (accent ember orange + cyan): crooked brick tenements, chimneys with smoke, gas street lamps, laundry lines,
  fire escapes, rain, a few warm windows. Sky #0A0D26 to #26204A.
- **Power Yards** (accent hazard yellow): electrical substations, pylons and cables, transformers, steel gantries, cooling
  towers, yellow-black hazard stripes, sparks. Sky #0A1424 to #1F2C3A.
- **Waterworks** (accent water blue): pump houses, giant pipes and valves, water towers, reservoirs with reflections,
  wet concrete, mist. Sky #061A26 to #103A46.
- **Helix Tower** (accent static magenta): glass corporate skyscrapers, the huge Helix tower with a spiral of light,
  billboard screens (symbols only), satellite dishes, server-room glow. Sky #0C0A1E to #241A3C.

---

## Characters

Sizes below are the in-game sizes; export at 4x. Attach the matching `art-reference` file.

| Who | Files | In-game size | Notes |
|---|---|---|---|
| Wren | `wren_idle_0..1`, `wren_run_0..3`, `wren_jump_0`, `wren_fall_0`, `wren_dash_0`, `wren_drain_0..1`, `wren_cling_0..1`, `wren_hang_0..1` | 32x44 | faces RIGHT |
| Sweeper robot | `sweeper_<DISTRICT>_0..1` | 32x28 | small patrol bot |
| Warden | `warden_<DISTRICT>_0..1` | 32x44 | armoured guard |
| Hopper | `hopper_<DISTRICT>_0..1` | 32x32 | jumping bot |
| Siphon drone | `drone_<DISTRICT>_0..1` | 36x28 | flying drain drone |
| Blackout | `boss_blackout`, `boss_blackout_hurt` | 72x84 | boss 1 |
| Overload | `boss_overload`, `boss_overload_slam`, `boss_overload_hurt` | 96x100 | boss 2 |
| Undertow | `boss_undertow`, `boss_undertow_wave` | 64x96, 96x64 | boss 3 |
| Anchor | `boss_anchor`, `boss_anchor_hit` | 60x84 | mid-boss |
| The Conductor | `boss_conductor`, `boss_conductor_hurt` | 72x104 | final boss |

Character prompt template:

```
Sprite for SIPHON: <name>, <pose>. Canvas <W>x<H> pixels at 4x scale (so <4W>x<4H>), transparent background,
standing on the bottom edge, facing <LEFT|RIGHT>, follow the master style rules. Match the silhouette, proportions and
pose of the attached reference exactly; only improve shading, detail and character.
Description: <from below>
```

Descriptions:

- **Wren**: teenage girl, slim, blue hooded jacket (#4A5FB0, lighter #7A90E8 on top), dark trousers and boots, short dark
  hair under the hood, brown skin, a small glowing ember in her right hand (orange, or the colour of her current power).
  Determined, not grim. Run cycle frames 0-3: contact, passing, contact, passing. Drain pose: arm forward, pulling energy.
- **Sweeper / Warden / Hopper / Drone**: Helix Power security robots. Navy-steel bodies, one red eye, details in the
  district accent colour. Two frames each (idle bob or step).
- **Blackout**: a hunched man made of living shadow in a ragged cloak, almost black (#08060F to #2C2250), only two pale
  violet eyes. Hurt version: caught in light, the shadow peels back to show a grey face, flinching.
- **Overload**: big lineman in an insulated blue-grey suit, yellow hard hat, yellow-black hazard stripes on the chest,
  heavy gloves, coils on his back. Slam: both fists raised overhead. Hurt: blackened, smoking, coils dark.
- **Undertow**: a tall figure made of flowing water (blues #0A3A5A to #C8F4FF), spray crest on the head, white eyes.
  Wave version: the same water as a curling wave rolling left, with the eyes in the crest.
- **Anchor**: a slick TV presenter in a magenta suit and white shirt, perfect black hair, big white smile, microphone.
  Hit version: lunging forward, microphone thrust out.
- **The Conductor**: tall older man, grey long coat, white hair, cold face, a chest harness with four glowing cells
  (orange, cyan, light blue, magenta), a conductor's baton. Hurt version: hunched, harness flickering.

---

## Tiles and props

Tiles are 48x48 in game and must tile seamlessly on all sides (`wall_`, `cap_`, `border_`, `barricade_` and so on, four
variants `_0` to `_3` per district). Props sit on the ground and keep a transparent background.

```
Tile for SIPHON, district <DISTRICT NAME>: <wall | top cap | border | barricade>, variant <n>. 48x48 at 4x (192x192),
seamless on all four sides, pixel art, palette of the district, light from upper left, no text. Match the attached
reference's layout (where the top edge, mortar lines and highlights are) so it fits the level grid.
```

Props worth replacing first (biggest visual win): `source_*` (power sources: chimney, barrel, lamp, pylon, transformer,
tank, pipe, screen, dish, rack, each with an `_out` drained version), `lamppost` / `lamppost_lit`, `bigscreen` /
`bigscreen_anchor`, `crate`, `canister_full`, `canister_key`, `gate`, `gate_open`.

---

## Consistency checklist (check every image before saving)

- Same outline colour (#0B0C1C), same light direction, same pixel scale as the other images.
- Palette only from the master prompt plus the district accent.
- Transparent where nothing is drawn; no white or checkerboard background baked in.
- No text or logos anywhere.
- Exact aspect ratio from `docs/ART_INDEX.md`; character centred on the bottom edge.
- Frames of one animation line up (feet on the same row, same height).
