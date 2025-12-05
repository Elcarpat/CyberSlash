package io.github.stg17.cyberslash;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

import java.util.concurrent.TimeUnit;

public class Energy extends Item {
    private SpriteBatch spriteBatch;
    private Texture energy;
    private Texture icon;
    private float speedBoost = 1.5f;
    private float boostTimer = 0f;
    private boolean isBoostActive = false;

    public Energy(Vector2 position) {
        super(position);
        this.energy = new Texture("Items/energy.png");
        this.sprite = new Sprite(energy);
        this.icon = new Texture("Items/energyicon.png");
        this.itemIcon = new Sprite(icon);
        this.spriteBatch = new SpriteBatch();
        setHitboxOffset(15, 15);
    }

    public Energy() {
        super();
        this.energy = new Texture("Items/energy.png");
        this.sprite = new Sprite(energy);
        this.spriteBatch = new SpriteBatch();
    }

    public float getSpeedBoost() {
        return speedBoost;
    }

    public void consume(Player player) {
        if (!isBoostActive){
            player.setMoveSpeed(player.getMoveSpeed() * speedBoost);
            isBoostActive = true;
            boostTimer = 15f;
            player.addActiveEnergyEffect(this);
        }
    }

    public void update(float delta, Player player) {
        if (isBoostActive) {
            boostTimer -= delta;
            if (boostTimer <= 0) {
                player.setMoveSpeed(player.getMoveSpeed() / speedBoost);
                isBoostActive = false;
                player.removeActiveEnergyEffect(this);
            }
        }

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
        shape.setAsBox(8, 12);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.isSensor = true;

        body.setTransform(body.getPosition().x, body.getPosition().y, 12f);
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
