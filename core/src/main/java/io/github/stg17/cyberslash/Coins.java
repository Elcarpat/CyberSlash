package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.World;

public abstract class Coins {
    private Body body;
    private Vector2 position;
    protected Vector2 hitboxOffset;

    public Coins(Vector2 position) {
        this.position = position;
        this.hitboxOffset = new Vector2(0, 0);
    }

    public abstract void createBody(World world);

    public abstract void render(OrthographicCamera camera);

    public Vector2 getPosition() {
        return position;
    }

    public Body getBody() {
        return body;
    }

    public void setBody(Body body) {
        this.body = body;
        if (body != null) {
            body.setUserData(this);
        }
    }

    public void removeFromWorld() {
        if (body != null) {
            body.getWorld().destroyBody(body);
            body = null;
        }
    }

    public void setHitboxOffset(float offsetX, float offsetY) {
        this.hitboxOffset.set(offsetX, offsetY);
    }
}
