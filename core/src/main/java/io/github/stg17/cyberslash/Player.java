package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;

import java.util.ArrayList;

public abstract class Player extends Character {
    private Weapon mainWeapon;
    private Item item;
    private ArrayList<Weapon> weaponsList;
    private ArrayList<Chip> chipsList;
    private int gold;
    private float experience;
    private float maxExperience;
    private int maxWeapons = 3;
    private int maxChips = 3;
    private float xpGain;
    private float goldGain;
    private float baseXpGain;
    private float baseGoldGain;
    private float globalAttackSpeed;
    private int globalProjectileCount;
    private Array<Energy> activeEnergyEffects;
    private LevelUpListener levelUpListener;

    public interface LevelUpListener {
        void onLevelUp(int newLevel);
    }

    public Player(Vector2 position, float width, float height, float baseHp, float hp, float maxHp, float speed, int level, float experience, float maxExperience, float xpGain, float goldGain, float baseXpGain, float baseGoldGain, float globalAttackSpeed, int globalProjectileCount) {
        super(position, width, height, baseHp, hp, maxHp, speed, level);
        this.experience = experience;
        this.maxExperience = maxExperience;
        this.xpGain = xpGain;
        this.baseXpGain = baseXpGain;
        this.goldGain = goldGain;
        this.baseGoldGain = baseGoldGain;
        this.globalAttackSpeed = globalAttackSpeed;
        this.globalProjectileCount = 0;
        this.gold = 0;
        this.weaponsList = new ArrayList<Weapon>();
        this.chipsList = new ArrayList<Chip>();
        this.activeEnergyEffects = new Array<Energy>();
    }

    public Weapon getMainWeapon() {
        return mainWeapon;
    }

    public ArrayList<Weapon> getWeaponsList() {
        return weaponsList;
    }

    public ArrayList<Chip> getChipsList() { return chipsList; }

    public float getExperience() {
        return experience;
    }

    public Sprite getSprite() { return sprite;}

    public void setLevelUpListener(LevelUpListener levelUpListener) {
        this.levelUpListener = levelUpListener;
    }

    public void setExperience(float experience) {
        this.experience = experience;
        while (this.experience >= this.maxExperience) {
            this.experience -= this.maxExperience;
            this.setLevel(this.getLevel() + 1);
            this.setMaxExperience(this.getMaxExperience() + 30f);
            if(levelUpListener != null) {
                levelUpListener.onLevelUp(this.getLevel());
            }
            this.setMaxExperience(this.getMaxExperience() * 1.2f);
        }


    }

    public float getMaxExperience() {
        return maxExperience;
    }

    public void setMaxExperience(float maxExperience) {
        this.maxExperience = maxExperience;
    }

    public float getXpGain() {
        return xpGain;
    }

    public void setXpGain(float xpGain) {
        this.xpGain = xpGain;
    }

    public float getBaseXpGain() {
        return baseXpGain;
    }

    public int getGold() {
        return gold;
    }

    public void setGold(int gold) {
        this.gold = (int) gold;
    }

    public abstract void createBody(World world);

    public abstract void render(com.badlogic.gdx.graphics.OrthographicCamera camera, java.util.List<Monster> monsters);

    public float getGoldGain() {
        return goldGain;
    }

    public void setGoldGain(float goldGain) {
        this.goldGain = goldGain;
    }

    public float getBaseGoldGain() {
        return baseGoldGain;
    }


    public float getGlobalAttackSpeed() {
        return globalAttackSpeed;
    }

    public int getGlobalProjectileCount() {
        return globalProjectileCount;
    }

    public void setGlobalAttackSpeed(float globalAttackSpeed) {
        this.globalAttackSpeed = globalAttackSpeed;
    }

    public void setGlobalProjectileCount(int globalProjectileCount) {
        this.globalProjectileCount = globalProjectileCount;
    }

    public Item getItem() {
        return item;
    }

    public void useItem() {}

    public void collectItem(Item item) {
        this.item = item;
    }

    public int getMaxWeapons() {
        return maxWeapons;
    }

    public int getMaxChips() {
        return  maxChips;
    }

    public void setMainWeapon(Weapon weapon) {
        this.mainWeapon = weapon;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public void addActiveEnergyEffect(Energy effect) {
        if (activeEnergyEffects == null) {
            activeEnergyEffects = new Array<Energy>();
        }
        activeEnergyEffects.add(effect);
    }

    public void removeActiveEnergyEffect(Energy effect) {
        if (activeEnergyEffects == null) return;
        activeEnergyEffects.removeValue(effect, true);
    }

    public Array<Energy> getActiveEnergyEffects() {
        return activeEnergyEffects;
    }
}
