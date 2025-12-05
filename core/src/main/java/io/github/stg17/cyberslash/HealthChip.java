package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;

public class HealthChip extends Chip{
    private Texture healthChipTexture;

    public HealthChip() {
        super(1, 1f);
        this.healthChipTexture = new Texture("Chips/healthchip.png");
        this.sprite = new Sprite(healthChipTexture);
    }

    @Override
    public void boost(Player player) {
        this.setLevel(this.getLevel() + 1);
        this.setMultiplier(this.getMultiplier() + 0.05f);
        player.setMaxHp(player.getBaseHp() * this.getMultiplier());
    }


}
