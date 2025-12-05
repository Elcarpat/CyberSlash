package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.OrthographicCamera;

public abstract class Melee extends Weapon {
    private float size;

    public Melee(Player player, float damage, float baseDamage, int level, float attackSpeed, float baseAttackSpeed, int projectileCount, float knockback, float size) {
        super(player, damage, baseDamage, level, attackSpeed, baseAttackSpeed, projectileCount, knockback);
        this.size = size;
    }

    public float getSize() {
        return size;
    }

    public void setSize(float size) {
        this.size = size;
    }

    public abstract void attackUp(Player player, OrthographicCamera camera, float x, float y);
    public abstract void attackDown(Player player, OrthographicCamera camera, float x, float y);
    public abstract void attackLeft(Player player, OrthographicCamera camera, float x, float y);
    public abstract void attackRight(Player player, OrthographicCamera camera, float x, float y);

}
