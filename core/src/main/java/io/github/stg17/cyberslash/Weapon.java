package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.physics.box2d.Body;

public abstract class Weapon {
    private Player player;
    private float damage;
    private float baseDamage;
    private int level = 1;
    protected float attackSpeed;
    protected float baseAttackSpeed;
    private int projectileCount;
    private float knockback;
    protected Sprite sprite;
    protected Body body;

    public Weapon(Player player, float damage, float baseDamage, int level, float attackSpeed, float baseAttackSpeed, int projectileCount, float knockback) {
        this.player = player;
        this.damage = damage;
        this.baseDamage = baseDamage;
        this.level = level;
        this.attackSpeed = attackSpeed;
        this.baseAttackSpeed = baseAttackSpeed;
        this.projectileCount = projectileCount;
        this.knockback = knockback;
    }

    public abstract void attack();

    public int getAttackDamage() {
        return (int) damage;
    }

    public float getDamage() {
        return damage;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public float getBaseDamage() {
        return baseDamage;
    }

    public void setBaseDamage(float baseDamage) {
        this.baseDamage = baseDamage;
    }

    public abstract void update(float delta);


    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public float getAttackSpeed() {
        return attackSpeed;
    }

    public void setAttackSpeed(float attackSpeed) {
        this.attackSpeed = attackSpeed;
    }

    public float getBaseAttackSpeed() {
        return baseAttackSpeed;
    }

    public int getProjectileCount() {
        return projectileCount;
    }

    public void setProjectileCount(int projectileCount) {
        this.projectileCount = projectileCount;
    }

    public float getKnockback() {
        return knockback;
    }

    public void setKnockback(float knockback) {
        this.knockback = knockback;
    }

    public Sprite getSprite() {
        return sprite;
    }

    public Body getBody() {
        return body;
    }

    public void setBody(Body body) {
        this.body = body;
    }

    public abstract void dispose();
}
