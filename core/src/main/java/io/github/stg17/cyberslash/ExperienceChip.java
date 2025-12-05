package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;

public class ExperienceChip extends Chip{
    private Texture experienceChipTexture;

    public ExperienceChip() {
        super(1, 1.0f);
        this.experienceChipTexture = new Texture("Chips/xpchip.png");
        this.sprite = new Sprite(experienceChipTexture);
    }

    @Override
    public void boost(Player player) {
        this.setLevel(this.getLevel() + 1);
        this.setMultiplier(this.getMultiplier() + 0.2f);
        player.setXpGain(player.getBaseXpGain() * this.getMultiplier());
    }
}
