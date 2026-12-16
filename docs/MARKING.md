# Marking criteria

From the FoP lecture slides "05 Object Orientation II" (Nov 19, 2026), Mohamed Ben Salha. Artemis has the official details; follow the official specification where they differ.

## Weight in the course

- **Project: 40%** of the base course grade.
- **Presentation: 10%** of the base course grade.
- **Bonus:** up to **+25 points** for extra features, added directly to the total course score.
- One shared team grade for project + presentation, plus individual Q&A on the entire codebase.

## Project points (150 total)

**Minimal requirements: 100 points = grade 4.0.** All of them must be fulfilled to pass and to be allowed to present.

| Category | Points |
|---|---|
| Movement, gravity and abilities (left/right, sprint, jump with `position += velocity * deltaTime`, dash/crouch/slow-fall, lives, damage flash VFX + SFX) | 20 |
| Levels from `.properties` files (`x,y = type`; 0 wall, 1 border, 2 entry, 3 exit, 4 trap, 5 enemy, 6 key) | 10 |
| Camera and viewport (player in the middle 80%, window resize, camera zoom) | 10 |
| Traps + gaps (gap: lose 1 life and respawn at the entrance) | 10 |
| Enemies: Patrol / Attack / Jump | 10 |
| 3rd creative obstacle | 5 |
| Story (cohesive theme across sprites, music, SFX, VFX) | 5 |
| World border | 5 |
| HUD (lives, key, timer, plus creative indicators) | 5 |
| Menus (main, pause/Esc, victory, game over, JSON key bindings; libGDX only) | 5 |
| Keys and progression (key unlocks the exit; heart and power-up pickups) | 5 |
| Audio (copyright-free looping music + event sound effects) | 5 |
| Documentation and code structure (GameObject hierarchy, packages, JavaDoc, README + UML) | 5 |
| **Total** | **100** |

The slides group these as: movement 20, levels + camera 2 × 10, obstacles 25 (traps/gaps 10, enemies 10, 3rd obstacle 5), and story, border, HUD, menus, keys, audio, docs 7 × 5 = 35.

**Official extensions: 10 × 5 = 50 points.** Each 5-point extension improves the grade by 0.3.
1. Semi-solid platforms
2. Moving platforms
3. Destructible terrain
4. Puzzles
5. Save system (JSON/binary + reset)
6. Achievements (`AchievementManager`)
7. Hidden areas (secret collectibles)
8. Developer console (`help` + `HashMap`)
9. Leaderboards (menu + external file)
10. Character progression (permanent perks)

**Grade scale:** 100 pts = 4.0 · 115 = 3.0 · 135 = 1.7 · 150 = 1.0.

**Extra features:** about 5 points each, up to +25 bonus on the course score.

## Presentation (10% of course grade)

- Only allowed if the project works and fulfils all minimal requirements (100 points).
- 20 minutes total, **no slides**:
  - 10 min: game and code demo (story, gameplay, extensions, OOP architecture), live or screencast.
  - 5 min: Q&A, asked to **all four members** about any part of the codebase.
  - 5 min: technical and mental preparation.
- All team members must present. Arrive on time: slots are not moved.
- A creative screencast (screen recording of the game, story and code) is due separately.

## Rules that can cost the grade

- Automated and manual plagiarism checks across teams and past years: no copying.
- Only copyright-free assets (Kenney, OpenGameArt) and allowed libGDX extensions (Box2D, Bullet, FreeTypeFont, Controllers, Tools, Box2DLights). Ashley and AI extensions are forbidden; no other Gradle libraries without approval.
- The tutor guides teamwork and practices but will not code for you. Report team problems to your tutor early.

## Timeline

| Date | Milestone |
|---|---|
| Nov 18 – 27 | Form a team of 4 and report to the tutor |
| Dec 7 – 13 | Pair-programming session 1 (on site) |
| Jan 11 – 17 | Pair-programming session 2 (on site) |
| **Sun Jan 24, 23:59** | Final project submission |
| **Wed Jan 27, 23:59** | Screencast submission |

**Pair-programming sessions:** pick a feature from the backlog; one driver, one navigator; switch every 15–20 minutes; test and merge into `main` together; submit a session report on Artemis before leaving.
