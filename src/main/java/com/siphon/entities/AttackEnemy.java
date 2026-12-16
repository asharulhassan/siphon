package com.siphon.entities;

import com.siphon.Tuning;
import com.siphon.map.Level;
import com.siphon.map.Theme;

/**
 * Stays still until the player comes within range, then charges. It stops at walls and gaps, rests briefly,
 * then re-arms (barracuda, grouper, conger eel).
 */
public class AttackEnemy extends Enemy {
    /** Charging speed in px/s. */
    private static final float CHARGE_SPEED = 150f;
    /** Seconds left in the post-charge rest. */
    private float rest;

    /**
     * Creates an attack enemy.
     *
     * @param tx    column
     * @param ty    row
     * @param theme visual theme
     */
    public AttackEnemy(int tx, int ty, Theme theme) {
        super(tx, ty, 50, 28, theme);
    }

    @Override
    protected void behave(float dt, Level level) {
        applyGravity(dt, level);
        if (rest > 0) {
            rest -= dt;
            return;
        }
        Wren w = level.getPlayer();
        GameObject p = level.decoy != null ? level.decoy : w;
        float dx = p.centerX() - centerX();
        boolean visible = p != w || !w.isCloaked();
        boolean inRange = visible && Math.abs(dx) < Tuning.ATTACK_RANGE_TILES * Tuning.TILE && Math.abs(p.centerY() - centerY()) < 2.5f * Tuning.TILE;
        if (!inRange) {
            return;
        }
        dir = dx >= 0 ? 1 : -1;
        if (!groundAhead(level) || moveX(level, dir * CHARGE_SPEED * dt)) {
            rest = 1.5f;
        }
    }

    @Override
    protected String spriteKind() {
        return "warden";
    }
}
