package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

public class Heal extends Item {
    private SpriteBatch spriteBatch;
    private Texture medkit;
    private Texture icon;
    private float healAmount = 30f;

    public Heal(Vector2 position) {
        super(position);
        this.medkit = new Texture("Items/heal.png");
        this.icon = new Texture("Items/healicon.png");
        this.sprite = new Sprite(medkit);
        this.itemIcon = new Sprite(icon);
        this.spriteBatch = new SpriteBatch();
        setHitboxOffset(16, 13);
    }

    public Heal() {
        super();
        this.medkit = new Texture("Items/heal.png");
        this.sprite = new Sprite(medkit);
        this.spriteBatch = new SpriteBatch();
    }

    public float getHealAmount() {
        return healAmount;
    }

    public void consume(Player player) {
        player.setHp(player.getHp() + healAmount);
    }

    public void update(float delta, Player player) {
    }

    public void createBody(World world) {
        if (isInInventory()) return;

        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(
            this.getPosition().x + hitboxOffset.x,
            this.getPosition().y + hitboxOffset.y
        );

        Body body = world.createBody(bodyDef);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(12, 8);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.isSensor = true;

        body.createFixture(fixtureDef);
        shape.dispose();

        this.setBody(body);
    }

    public void render(OrthographicCamera camera) {
        if (isInInventory()) return;

        spriteBatch.setProjectionMatrix(camera.combined);
        sprite.setPosition(this.getPosition().x, this.getPosition().y);
        spriteBatch.begin();
        sprite.draw(spriteBatch);
        spriteBatch.end();
    }

    @Override
    public void dispose() {
        super.dispose();
        spriteBatch.dispose();
    }
}
