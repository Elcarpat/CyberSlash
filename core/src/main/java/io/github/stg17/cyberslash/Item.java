package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.World;


public abstract class Item {
    protected Sprite sprite;
    protected Sprite itemIcon;
    private Vector2 position;
    private Body body;
    protected Vector2 hitboxOffset;
    private boolean inInventory;

    public Item(Vector2 position) {
        this.position = position;
        this.hitboxOffset = new Vector2(0, 0);
        this.inInventory = false;
    }

    public Item() {
        this.hitboxOffset = new Vector2(0, 0);
        this.inInventory = true;
    }

    public abstract void createBody(World world);

    public abstract void render(OrthographicCamera camera);

    public abstract void consume(Player player);

    public boolean isInInventory() {
        return inInventory;
    }

    public void setInInventory(boolean inInventory) {
        this.inInventory = inInventory;
    }

    public Vector2 getPosition() {
        return position;
    }

    public Body getBody() {
        return body;
    }

    public Sprite getItemIcon() {
        return itemIcon;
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

    public void dispose() {
        sprite.getTexture().dispose();
    }
}
