package io.github.stg17.cyberslash;

public abstract class Ranged extends Weapon {
    protected float range;

    public Ranged(Player player, float damage, float baseDamage, int level, float attackSpeed, float baseAttackSpeed, int projectileCount, float knockback, float range) {
        super(player, damage, baseDamage, level, attackSpeed, baseAttackSpeed, projectileCount, knockback);
        this.range = range;
    }

    public abstract void attackRanged(Player player, Monster monster);

    public float getRange() {
        return range;
    }

    public void setRange(float range) {
        this.range = range;
    }
}
