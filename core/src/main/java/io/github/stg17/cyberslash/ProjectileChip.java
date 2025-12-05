package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;

public class ProjectileChip extends Chip{
    private Texture healthChipTexture;

    public ProjectileChip() {
        super(1, 1.0f);
        this.healthChipTexture = new Texture("Chips/projectilechip.png");
        this.sprite = new Sprite(healthChipTexture);
    }

    @Override
    public void boost(Player player) {
        this.setLevel(this.getLevel() + 1);
        player.setGlobalProjectileCount(player.getGlobalProjectileCount() + 1);

        for (Weapon weapon : player.getWeaponsList()) {
                weapon.setProjectileCount(1 + player.getGlobalProjectileCount());
            }
        }
    }
