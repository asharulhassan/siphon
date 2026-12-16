# Artemis project requirements (official spec, verbatim)

Copied from the Artemis exercise text for the FoP 2026/27 project. This is the source of truth: if anything in DESIGN.md conflicts with this file, this file wins. Check Artemis for later changes.

---

Game Idea
The core idea of the game is navigating a character through a platform-based world, overcoming various challenges to reach a final prize. The world contains multiple different elements like traps, enemies, platforms, and keys that the player must interact with or evade to progress. The game unfolds across different levels made up of floors, platforms, walls, and other obstacles, featuring an entry point where the player starts and an exit that must be reached to progress to the next level and ultimately complete the game. Throughout the world, the player will encounter different paths and platform arrangements that create challenging sections and require careful navigation. Scattered throughout the levels are traps and enemies that the player must avoid or overcome, as well as keys that must be collected in order to unlock the exit and progress further through the game.

Your game must implement the following mechanics:
Walls, Platforms and Floors
The game world is designed as an open space, consisting of platforms, floors and walls. Although the world should be built using a tile-based grid (like placing blocks), character movement and collisions should be smooth and continuous, not just snapping from one grid square to the next. Each level has at least one entrance and exit. The entrance and exit point should be placed sensibly (for example situated at the border of the world). Typically, platformer games have their entrances on the left and their exits on the right, but this is up to you to decide. Make sure to place the entrances/exits outside of gaps, in reachable areas, but remain visually distinct from the world border. The entrance and the exit should be uniquely identifiable from gaps, floors and walls. In this context, platforms refer to a floating floor tile, meaning the player can jump on them and get down from them. The layout of a level can vary significantly, from very open and easy to navigate to dense and having few choices when it comes to navigation.

The world border
Similar to traditional maze runner, arcade-like games, the playable area is enclosed within a world border. This border can be invisible, or visible. For the visible world border approach, ensure that you use a separate tile texture than any other in-game texture in order to distinguish them during gameplay.

Story
Provide a background story of your game. Use your imagination and make your platformer game more interesting to play. For this, you will customize backgrounds, sprites, character designs, sounds, music, and visual effects, but everything should be related to the story behind your game. Creativity is a crucial aspect of grading.

Character
The main character must be able to move through the world in four directions (up, left, right, down). The movement, however, is different from top-down games. This means that the character can essentially only move freely left and right, whereas up means the player jumps. The latter movement is affected by gravity (i.e. after the jump ends, the player starts falling). The down movement is not part of the minimal requirements(check Extensions for more details). The player can also be controlled midair using the left/right movements. Generally, the character can only walk in free spaces; they cannot walk through walls. The character must have a number of lives or a death counter (the death counter should keep count of deaths per level/screen, there must be also a total death counter). The player must also have movement related abilities (e.g. dashing, crouching, slow fall, etc). If you choose to implement the lives system, once the character loses all their lives there should be a game over screen. The character must react to the environment with special VFX and sound, e.g., the character becomes red for a brief duration when damaged.

Gravity
Gravity is a mechanic used in platformer games. This means that the character will fall once their jumps end or they walk off an edge. To make sure you implement this properly, use a delta timer to simulate falling by using this command: Gdx.graphics.getDeltaTime() in combination with a move() method. Essentially, your movement should follow a formula such as this one: position = position + (velocity * deltaTime). You can customize your formula to suit the environment of the game, you can simulate earth gravitational acceleration or have lower/higher gravity. This also helps with smoother movement of the character. In short, the Gdx.graphics.getDeltaTime() method approximates time passed based on framerate. This allows you to scale how fast your player moves or how fast they fall/ascend when jumping, regardless of the computer's speed.

Obstacles
Your game should contain at least three kinds of obstacles. Essentially, an obstacle is an additional object on an otherwise free space within the level that causes the character to lose a life when contact occurs. Like the character, obstacles cannot pass through walls and are placed either on top of a wall, platform or floor or replace one of the latter completely.

The three kinds of obstacles are:

Traps: Obstacles with a fixed position within the level.

Enemies: Obstacles that are dynamic. This means their position within the level changes regularly in short intervals. For minimal requirements, they must move according to their assigned behaviour (see below)

Each enemy type must use a unique behavior (e.g. Patrol, Attack, Jump). This should be implemented simply, without complex path-finding:

Patrol: The enemy moves either left or right until they reach a gap, wall, or the world border. When they reach one of these boundaries, they stop and start moving in the opposite direction in the same manner.
Attack: The enemy is stationary until the player appears in their sight (within a defined detection range). To keep this simple, detection can be purely distance-based (ignoring walls). When they spot the player, they start moving in their direction or shoot projectiles (depending on the type of enemy). At this point, they behave exactly like the Patrol enemy, but they do not change direction automatically; they stop when reaching an obstacle or gap.
Jump: The enemy has a fixed horizontal position, but they jump a predefined height. The jumps are done at regular intervals of time, meaning the enemy does not jump once and then stop forever.
Other behaviours can be implemented (such as Flight), but are not necessary.
The third obstacle must be something ingenious. Use your imagination.

Gaps
The platform-based world also contains gaps, a special type of obstacle. Once the player falls into a gap, they are sent back to the entrance and lose a life.

Keys
The ultimate goal for the main character is to get to the prize or progress to the next level.

There must be levels that cannot be completed without the use of at least a key. The key must be a collectible item that is accessible to the character. The exit should be impossible to open without the key.

Attempting to exit without a key should result in the path being blocked (think: the exit behaves like a wall until you have a key). The key can be anything that fits your theme, it is not mandatory for it to have the appearance of a key.

HUD
The game must have at least a small, basic HUD that is visible to the player at all times while navigating any level. It must at least display the following information:

The amount of lives remaining/death counter for the level, total deaths.

Whether a key has been collected.

A timer tracking the current playtime (must not include time spend while the game is paused).

Other visual indicators (e.g., power-ups, a dynamic minimap, or an arrow that points to the exit).

Be creative with the HUD.

Game Menu
There must be a game menu displayed at the launch of the game and any time a player presses the Esc key during gameplay. If a player presses Esc to access the menu, the game itself must be paused (i.e., the main character and all enemies stop moving). Additionally, the background music should stop or switch. In this menu, players must at least be able to:

Continue the game (if coming from Esc).
Load a new level and start a new game.
Exit the game.
Custom Key Bindings:
Create a settings menu that allows players to remap controls.

Bindings are saved in a JSON or other file and applied on game startup.

ALL UI and MENUS must be libGDX based (see below). No JavaFX or anything else.

Progression mechanic
As the game is based on linear progression, ensure that the levels are accessible in a specific order, i.e. at the beginning the player can only play level 1, then level 2 and so on.

Interactive elements
The players must get a score in the end, e.g., based on time playing.
There must be collectable lives, e.g., hearts on the ground.
There must be collectable power-ups (faster running, shield, etc.).
Victory and Game Over
If the player reaches the exit of a level without losing all their lives, the level is completed. In this case, display that the player has completed the level and stop the gameplay. A special victory screen shall be displayed when the player completes the final level and obtains the prize, meaning that they have successfully completed the game. If the player loses all their lives, the game is over. In this case, display that the game is over and stop the gameplay. In all cases, allow the player to return to the main menu.

Technical Requirements
Level files
Your program must be able to run any arbitrary "world" stored in a Java properties file. You can create a level file manually or implement a random generator, but make sure that the actual level file is created, so that the exit is accessible and the game elements are reasonably placed. All levels that exist in the world folder should be accessible in the game menu. Your program should read the file and start the game based on the level defined in this file. Properties files are a very simple way to store data in files in Java. Essentially, they just store key-value pairs of Strings; think of it as a Map<String, String>. In our level files, the key specifies the x and y coordinates, separated by a comma, for example: 5,6. The value specifies the type of the object at the given coordinates. The following types exist (you can create your own object types):

Value | Type
-------------------
0     | Wall
1     | World border  
2     | Entry point
3     | Exit
4     | Trap (static obstacle)
5     | Enemy (dynamic obstacle)
6     | Key
The coordinate system starts at the bottom left with 0,0. x coordinates extend to the right, and y coordinates go upwards. Check out one of the files in the worlds directory to get an idea.

Graphics
Your game must be a 2D game based on libGDX with a side view. Each object must be rendered as a 2D sprite at their respective coordinates as specified by the map file. Ensure to use proper, open-source 2D assets (images) to render the different object types. We recommend using simple 16x16 pixel graphics. Recommended sources include Kenney or OpenGameArt.

Viewport
Different computers have different screen sizes. Some players may want to play your game on a very large screen or maybe in a very small window. Therefore, please make sure to fulfill the following important requirements:

The level may be larger than the screen.
Implement a camera movement mechanism that ensures that the player character is always visible within at least the middle 80% of the screen horizontally and vertically during gameplay.
If the window is resized, ensure to readjust the camera position to adhere to this rule as well.
Your game must adapt to different sizes of your program window.
Your game must allow the user to zoom the camera in and out.
Note: You can use a background behind the map itself so that the viewport does not simply show a black background. For bonus points, try to keep the viewport only within the playable area, i.e. once the player gets far enough from the border, the camera becomes centered, but if they are next to the border, the camera shifts right/left/up/down to show only the level itself.

Music and Sounds
Include music and sound effects in your game. Use the Music and Sound classes of libGDX to achieve this. There is an example of playing music in the template. Ensure to balance the volume of music and sound effects. Choose royalty-free tracks and effects, for example from OpenGameArt, or create them yourself.

Background Music
Gameplay: Loop a background track during gameplay, matching the game's intensity and theme (story).
Menu: Play a different, calmer track for the game menu.
Sound Effects
Play sound effects if something happens to make the experience more immersive. Play proper sound effects at least for the following events:

Life lost
Key collected
Victory
Level completion
Game over
and more...
Code Structure
Implement your game in an object-oriented manner using concepts presented in the lecture.
The different object types like wall, entry, exit, trap, and enemy should be dedicated classes, inheriting from at least one common superclass, such as a GameObject that contains shared functionality and properties.
Avoid code duplication using inheritance, delegation, and proper usage of method extraction.
Your code must be clear, no commented code should be present in the final version of the program; all code should be formatted according to the Java standards.
Do not copy from other teams. We will conduct a plagiarism check among teams (even from previous years and other campuses).
Documentation
Your code must be documented properly. Document each class and each method with proper JavaDoc!
Create a README file that documents your project structure so a reviewer can easily understand:
Your code structure - how is everything organized, what does the class hierarchy look like?
Include UML class diagrams. You can use Apollon or any other tool.
How to run and use your game?
Rules for and description of game mechanics that go beyond the minimal requirements.
Write code in a way that is readable without the need of very long documentation or comments! This is the best practice for your future careers!!!
Checklist
Too much to process? Then remember the following key points:

Your game must have a background story; therefore, all multimedia elements must be aligned with it.
Your program must be able to read any level from a properties file and play it.
Obstacles: at least 3 with 2 explicitly explained and 1 based on your own creativity.
The character must be movable with the arrow keys in two directions, must be able to jump, and drop through the special platform tiles.
The game uses a gravity mechanic for jumps/falling. Be sure to implement it properly.
The character has a limited number of lives.
The character must collect a key from the level and reach the exit/prize before losing all lives.
Collectable power-ups (faster running, shield, extra life ...).
On contact with any obstacle, the player loses one life.
Enemies are dynamic obstacles. Be sure to implement their different states such as Patrol/Attack/Jump etc.
The character must react to the environment with special VFX and sound, e.g., the character is damaged by an enemy and becomes red for a second.
HUD: Display the number of lives left, the timer, key collection status and other visual indicators - these are up to your creativity.
Game Menu: Available on startup and through the Esc button; must allow to continue playing, choosing a new level, or exiting.
Victory and Game over. Your game must display that the player has completed a level, finished the game or lost, stop the gameplay, and allow to return to the main menu afterwards.
Render the game using ONLY libGDX as a 2D game with a side view using simple 2D assets.
Support different screen sizes and camera zoom in/out.
Play background music during gameplay, in the menu and during the pause.
Use sound effects when something happens in the game.
There must be a Settings menu with custom key bindings; remapped keys are stored in a config file and loaded on startup.
Use object-orientation to implement your game. We will review your code.
Document your code and your project properly.
Do NOT rely purely on documentation for code comprehension, try to keep the code as easily understandable as possible.
These minimal requirements give you the chance to present the project!
Note: Completing ONLY this checklist will result in a 4.0 passing grade. See the "Extensions" section below to improve your grade up to 100%.

Extensions
The extensions demonstrate a deeper understanding of the material and exercises. Implementing all of the following extensions guarantees a 100% score in the project -> check Organganizational considerations for more details.

Semi-solid platforms
Allow the player to get down from a platform by pressing the down arrow. This essentially makes the player "phase" through a platform, then fall down until they reach a tile or a gap.
Remember that gravity will affect this mechanic.
Moving platforms
Special type of platform that moves regularly. Can be solid or semi-solid.
Destructible terrain
Certain floor/platforms/walls can be destroyed by the player, for example by walking over them or using a special "destroy" key.
Be sure to use different textures to avoid confusion.
Puzzles
Implement a different type of level (can have a separate menu screen), in which the exit is opened by doing a series of tasks.
Be creative! Do not just reuse keys/collectibles only.
Save System with Serialization
Save and load the full game state (player stats, current level, inventory, shop purchases) to a binary or JSON file.
Also implement a button that resets this save.
Achievements System
Create an “Achievement Manager” that tracks milestones from an external file.
The game fires events (e.g., when an enemy is killed), and the manager listens and unlocks achievements.
Hidden areas
Implement hidden areas within levels that can be reached by doing something specific (e.g. destroying terrain, collecting a specific number of pick-ups etc.).
Add custom collectibles in these hidden areas that trigger achievements.
In-Game Developer Console
Allows the player to enter console commands (to issue items, change stats, etc.).
Store variables in a HashMap and apply changes dynamically.
Leaderboards
Implement a system to submit player scores (time, score, etc.) from each level to a local file.
Add a menu screen to view local high scores.
Character Progression
Allow the player to gain permanent abilities as rewards from chests or pickups. These can be at key points in the game, allowing you to progress further or easier.
E.g. double jump, higher jump, wall climb, higher speed, etc.
Extra features
Unleash Your Creativity! Treat this project as your experimental playground, a space where you can try out innovative ideas, apply your acquired knowledge, and continuously learn along the way. We're excited to see the remarkable game you'll create and be impressed by your ingenuity! You are free to extend the game as you like as long as the minimal requirements and the extensions are fulfilled. Some examples follow below.

Further abilities for the main character other than walking, such as combat with enemies.
Light levels.
Teleporting enemies.
Movable walls, obstacles or platforms.
Different surfaces with unique physics.
Multiple kinds of things other than a key to exit (remember, having to collect a key is the minimal requirement; you can require more things before you open the exit/final chest). You can also implement multi-level requirements in order to access the final prize!
Level editors.
What about 2 players?
Go wild! Any idea is a great idea when implemented properly.
Of course, there will be bonus points for the extra features!

Organizational considerations
Third party libraries
Third party code libraries that can be installed through Gradle are in general not allowed. We want you to implement things yourself and avoid relying on third party features. You are free to use all the various functionality built into libGDX. However, this covers only the base framework; not all libGDX extensions are allowed. The following libGDX extensions are approved to use: Box2D, Bullet, FreeTypeFont, Controllers, Tools, Box2DLights. These are explicitly not allowed: Ashley, AI. If you need a third party library for a certain use case, please ask the course instructors for approval before using them.

Scores & Grades
This game accounts for 40% of your final grade which can be achieved by scoring 100% in the project.
You can score 100% in the project by fulfilling the minimal requirements and the extensions for your project. This results in a 1.0 grade on the project.
You can contribute up to 40% of your final score by delivering a top-notch project! 🙂
Any bonus points will be added to the total score of the course, meaning they can boost your final score.
Note: Only implementing the minimal requirements results in a 4.0 grade on the project.

Presentations
If your project is accepted (accomplish the minimum requirements), you must book a time slot for the presentation. When the deadline is approaching.
Your presentation will in total last 20 minutes, and will be divided into the following sections:
10 minutes for presenting both the game and your code (split your time wisely)
5 minutes to answer our questions
5 minutes for technical and mental preparation
The presentation will be done without slides. This means that you can go over code, but not read it, at most present classes overall or certain mechanics or game logic.
All team members must present the project (split the content wisely).
You must be on time. We will not modify the time slots, so if you arrive 15 minutes late, you will have to present in 5 minutes, with no adjustments to how you will be graded.
All team members will be asked questions, therefore, all members should know the entire codebase well.
The presentation grade will be communicated later. Hint: we recommend that you make a checklist of the features you will go through during the presentation so you can follow it and not forget anything to present
Troubleshooting
Fix the classpath
It's important that you use the run configuration that is delivered with the template. You will have to adapt the classpath setting. Please follow the steps in this GIF:

Click to expand the image.
Fix Gradle JVM
On some machines, you run might into this issue:

Click to expand the image.
To resolve it, click `Open Gradle settings` and select the `Project SDK` as your `Gradle JVM`:
Click to expand the image.
Windows and Linux
If you are on Mac, please add the -XstartOnFirstThread VM option in the run configuration:

Click to expand the image.