package com.siphon.entities;

import com.siphon.audio.Audio;
import com.siphon.map.Level;
import com.siphon.map.Theme;

/**
 * Stays on its spot and hops up on a timer (flounder, jellyfish, leaping mullet).
 * The kelp-forest jellyfish is bouncy: land on top of it and it throws you upward instead of hurting you.
 */
public class JumpEnemy extends Enemy {
    /** Jump launch speed in px/s. */
    private static final float JUMP_SPEED = 430f;
    /** Seconds until the next jump. */
    private float timer;
    /** True if the player can bounce off the top. */
    private final boolean bouncy;

    /**
     * Creates a jump enemy.
     *
     * @param tx    column
     * @param ty    row
     * @param theme visual theme
     */
    public JumpEnemy(int tx, int ty, Theme theme) {
        super(tx, ty, 30, 30, theme);
        this.bouncy = false;
        this.timer = 0.5f + (tx % 5) * 0.2f;
    }

    @Override
    protected void behave(float dt, Level level) {
        timer -= dt;
        if (timer <= 0 && onGround) {
            vy = JUMP_SPEED;
            timer = 1.6f;
        }
        applyGravity(dt, level);
    }

    @Override
    public void onPlayerContact(Wren player) {
        if (bouncy && player.getVy() < 0 && player.getY() > centerY() - 4) {
            player.setVy(400f);
            Audio.sfx("bounce");
        } else {
            super.onPlayerContact(player);
        }
    }

    @Override
    protected String spriteKind() {
        return "hopper";
    }
}
