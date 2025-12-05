package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;

public class AttackSpeedChip extends Chip{
    private Texture attackSpeedChipTexture;

    public AttackSpeedChip() {
        super(1, 1.0f);
        this.attackSpeedChipTexture = new Texture("Chips/attackspeedchip.png");
        this.sprite = new Sprite(attackSpeedChipTexture);
    }

    @Override
    public void boost(Player player) {
        this.setLevel(this.getLevel() + 1);
        this.setMultiplier(this.getMultiplier() + 0.2f);
        player.setGlobalAttackSpeed(this.getMultiplier());

        for (Weapon weapon : player.getWeaponsList()) {
            weapon.setAttackSpeed(weapon.getBaseAttackSpeed() * player.getGlobalAttackSpeed());
        }
    }


}
