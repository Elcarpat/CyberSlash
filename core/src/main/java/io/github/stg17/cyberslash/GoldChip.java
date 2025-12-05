package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;

public class GoldChip extends Chip{
    private Texture goldChipTexture;

    public GoldChip() {
        super(1, 1.0f);
        this.goldChipTexture = new Texture("Chips/goldchip.png");
        this.sprite = new Sprite(goldChipTexture);
    }

    @Override
    public void boost(Player player) {
        this.setLevel(this.getLevel() + 1);
        this.setMultiplier(this.getMultiplier() + 0.1f);
        player.setGoldGain(player.getBaseGoldGain() * this.getMultiplier());
    }
}
