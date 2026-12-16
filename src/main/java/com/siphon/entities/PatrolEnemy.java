package com.siphon.entities;

import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.map.Theme;

/** Walks back and forth and turns around at walls, gaps and the world border (crab, lobster, plastic bag). */
public class PatrolEnemy extends Enemy {
    /**
     * Creates a patrol enemy.
     *
     * @param tx    column
     * @param ty    row
     * @param theme visual theme
     */
    public PatrolEnemy(int tx, int ty, Theme theme) {
        super(tx, ty, 34, 28, theme);
    }

    @Override
    protected void behave(float dt, Level level) {
        vx = dir * Tuning.PATROL_SPEED;
        boolean blocked = moveX(level, vx * dt);
        applyGravity(dt, level);
        if (blocked || (onGround && !groundAhead(level))) {
            dir = -dir;
        }
    }

    @Override
    protected String spriteKind() {
        return "sweeper";
    }
}
