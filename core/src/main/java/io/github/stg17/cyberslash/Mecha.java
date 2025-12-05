package io.github.stg17.cyberslash;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

public class Mecha extends Monster {
    private SpriteBatch spriteBatch;

    public Mecha() {
        super(new Vector2(200, 200), 40, 40, 1000, 1000, 50,40,3f, 1);
        // 106x119
        this.texture = new Texture(Gdx.files.internal("Characters/mecha.png"));
        this.sprite = new Sprite(texture);
        this.spriteBatch = new SpriteBatch();
        setHitboxOffset(-44, -41);
    }


    public void createBody(World world) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(this.getPosition().x, this.getPosition().y);
        bodyDef.fixedRotation = true;

        Body body = world.createBody(bodyDef);
        body.setUserData(this);
        body.setSleepingAllowed(false);


        PolygonShape shape = new PolygonShape();
        shape.setAsBox(53, 59.5f);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.isSensor = false;
        fixtureDef.shape = shape;
        fixtureDef.density = 1f;

        body.createFixture(fixtureDef);
        shape.dispose();

        this.setBody(body);
    }


    public void render(OrthographicCamera camera) {
        spriteBatch.setProjectionMatrix(camera.combined);
        sprite.setPosition(this.getPosition().x, this.getPosition().y);
        spriteBatch.begin();
        sprite.draw(spriteBatch);
        spriteBatch.end();
    }


    public void updateWithPathfinding(float delta, Character player) {
        updatePathfinding(delta, player);
        update(delta);
    }

    @Override
    public void dispose() {
        super.dispose();
        spriteBatch.dispose();
    }
}
