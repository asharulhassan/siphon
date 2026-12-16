package com.siphon.entities;

import com.siphon.Tuning;
import com.siphon.map.Level;

/**
 * Anything that moves under gravity and collides smoothly with the level.
 * Movement uses {@code position += velocity * dt}; collisions push the body out of the overlapping tile,
 * so there is no grid snapping.
 */
public abstract class MovingBody extends GameObject {
    /** Small gap that stops edge-touching from counting as overlap. */
    private static final float EPS = 0.01f;
    /** Horizontal velocity in px/s. */
    protected float vx;
    /** Vertical velocity in px/s (positive = up). */
    protected float vy;
    /** True when the last vertical move ended on something solid. */
    protected boolean onGround;
    /** The platform carrying this body, or null. */
    protected MovingPlatform riding;
    /** When true the body falls through semi-solid ledges. */
    protected boolean dropping;

    /**
     * Creates a body.
     *
     * @param x      left edge
     * @param y      bottom edge
     * @param width  width
     * @param height height
     */
    protected MovingBody(float x, float y, float width, float height) {
        super(x, y, width, height);
    }

    /** @return true if this body can push crates */
    protected boolean canPush() {
        return false;
    }

    /** @return true if crates pass through this body (bosses: a crate must hit them, not carry them) */
    protected boolean ignoresCrates() {
        return false;
    }

    /** @return true if this body breaks brittle coral on contact */
    protected boolean canPhase() {
        return false;
    }

    /**
     * Moves horizontally and resolves collisions.
     *
     * @param level the level
     * @param dx    distance to move in pixels
     * @return true if the body was blocked
     */
    public boolean moveX(Level level, float dx) {
        if (dx == 0) {
            return false;
        }
        x += dx;
        boolean blocked = false;
        int tileSize = Tuning.TILE;
        int x0 = (int) Math.floor(x / tileSize);
        int x1 = (int) Math.floor((x + width - EPS) / tileSize);
        int y0 = (int) Math.floor(y / tileSize);
        int y1 = (int) Math.floor((y + height - EPS) / tileSize);
        for (int tx = x0; tx <= x1; tx++) {
            for (int ty = y0; ty <= y1; ty++) {
                Tile t = level.tile(tx, ty);
                if (blocks(level, t, tx, ty)) {
                    x = dx > 0 ? t.x - width : t.x + t.width;
                    blocked = true;
                }
            }
        }
        for (Crate c : level.crates) {
            if (c != this && !ignoresCrates() && overlaps(c)) {
                if (canPush() && !c.isLocked()) {
                    c.moveX(level, dx);
                }
                if (overlaps(c)) {
                    x = dx > 0 ? c.x - width : c.x + c.width;
                    blocked = true;
                }
            }
        }
        return blocked;
    }

    /**
     * Moves vertically and resolves collisions, including landing on semi-solid ledges, crates and platforms.
     *
     * @param level the level
     * @param dy    distance to move in pixels
     */
    public void moveY(Level level, float dy) {
        float prevBottom = y;
        y += dy;
        onGround = false;
        riding = null;
        int tileSize = Tuning.TILE;
        int x0 = (int) Math.floor(x / tileSize);
        int x1 = (int) Math.floor((x + width - EPS) / tileSize);
        int y0 = (int) Math.floor(y / tileSize);
        int y1 = (int) Math.floor((y + height - EPS) / tileSize);
        for (int tx = x0; tx <= x1; tx++) {
            for (int ty = y0; ty <= y1; ty++) {
                Tile t = level.tile(tx, ty);
                if (blocks(level, t, tx, ty)) {
                    land(t, dy);
                } else if (t != null && t.isSemiSolid() && dy < 0 && !dropping && prevBottom >= t.y + t.height - EPS) {
                    land(t, dy);
                }
            }
        }
        for (Crate c : level.crates) {
            if (c != this && !ignoresCrates() && overlaps(c)) {
                land(c, dy);
            }
        }
        for (MovingPlatform p : level.platforms) {
            boolean overX = x < p.x + p.width && x + width > p.x;
            if (overX && dy < 0 && !dropping && prevBottom >= p.y + p.height - 1f && y < p.y + p.height) {
                y = p.y + p.height;
                vy = 0;
                onGround = true;
                riding = p;
            }
        }
        float top = level.pixelHeight();
        if (y + height > top) {
            y = top - height;
            vy = Math.min(vy, 0);
        }
    }

    /**
     * Snaps the body to the top or bottom of an obstacle it is overlapping.
     *
     * @param obstacle the obstacle
     * @param dy       the attempted vertical move
     */
    private void land(GameObject obstacle, float dy) {
        if (dy <= 0) {
            y = obstacle.y + obstacle.height;
            onGround = true;
        } else {
            y = obstacle.y - height;
        }
        vy = 0;
    }

    /**
     * Decides whether a tile blocks this body.
     *
     * @param level the level
     * @param t     the tile (may be null)
     * @param tx    column of the tile
     * @param ty    row of the tile
     * @return true if the tile is solid for this body
     */
    private boolean blocks(Level level, Tile t, int tx, int ty) {
        if (t == null || !t.isSolid()) {
            return false;
        }
        if (t instanceof GrateTile && canPhase()) {
            return false;
        }
        return true;
    }

    /** @return true while standing on something */
    public boolean isOnGround() {
        return onGround;
    }

    /** @return horizontal velocity */
    public float getVx() {
        return vx;
    }

    /** @return vertical velocity */
    public float getVy() {
        return vy;
    }

    /**
     * Sets the vertical velocity (used by bounces).
     *
     * @param vy new velocity in px/s
     */
    public void setVy(float vy) {
        this.vy = vy;
    }

    /** @return the platform carrying this body, or null */
    public MovingPlatform getRiding() {
        return riding;
    }
}
