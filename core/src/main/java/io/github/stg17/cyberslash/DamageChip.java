package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;

public class DamageChip extends Chip{
    private Texture damageChipTexture;

    public DamageChip() {
        super(1, 1f);
        this.damageChipTexture = new Texture("Chips/damagechip.png");
        this.sprite = new Sprite(damageChipTexture);
    }

    @Override
    public void boost(Player player) {
        this.setLevel(this.getLevel() + 1);
        this.setMultiplier(this.getMultiplier() + 0.05f);
        for (Weapon weapon : player.getWeaponsList()) {
            weapon.setDamage(weapon.getBaseDamage() * this.getMultiplier());
        }
    }


}
