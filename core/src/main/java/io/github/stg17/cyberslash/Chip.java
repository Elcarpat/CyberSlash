package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public abstract class Chip {
    protected SpriteBatch spriteBatch;
    protected Sprite sprite;

    private int level;
    private float multiplier;

    public Chip (int level, float multiplier) {
        this.level = level;
        this.multiplier = multiplier;
        this.spriteBatch = spriteBatch;
    }

    public Sprite getSprite() {
        return sprite;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public float getMultiplier() {
        return multiplier;
    }

    public void setMultiplier(float multiplier) {
        this.multiplier = multiplier;
    }

    public abstract void boost(Player player);

    public void dispose() {
        spriteBatch.dispose();
    }
}
