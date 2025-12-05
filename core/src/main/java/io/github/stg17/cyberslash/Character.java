package io.github.stg17.cyberslash;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;

public abstract class Character {
    private SpriteBatch batch;
    protected Texture texture;
    protected Sprite sprite;
    private Vector2 velocity;
    private Vector2 position;
    private float width;
    private float height;
    private float hp;
    private float baseHp;
    private float maxHp;
    private float moveSpeed;
    private int level;
    private Body body;
    private Vector2 hitboxOffset;



    public Character(Vector2 position, float width, float height, float baseHp, float hp, float maxHp, float moveSpeed, int level) {
        this(position, width, height, baseHp, hp, maxHp, moveSpeed, level, new SpriteBatch());
    }

    // Constructeur avec injection de SpriteBatch pour les tests
    public Character(Vector2 position, float width, float height, float baseHp, float hp, float maxHp, float moveSpeed, int level, SpriteBatch batch) {
        this.position = position;
        this.width = width;
        this.height = height;
        this.hp = hp;
        this.maxHp = maxHp;
        this.baseHp = baseHp;
        this.moveSpeed = moveSpeed;
        this.level = level;
        this.velocity = new Vector2(0, 0);
        this.batch = batch;
        this.hitboxOffset = new Vector2(0, 0);
    }


    public Sprite getSprite() {
        return sprite;
    }

    public Vector2 getPosition() {
        return position;
    }

    public void setPosition(Vector2 position) {
        this.position = position;
    }

    public Vector2 getVelocity() {
        return velocity;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public float getBaseHp() {
        return baseHp;
    }

    public void setBaseHp(float baseHp) {
        this.baseHp = baseHp;
    }

    public float getHp() {
        return hp;
    }

    public void setHp(float hp) {
        if (hp > maxHp) {
            setHp(maxHp);
        }
        else {
            this.hp = hp;
        }
    }

    public float getMaxHp() {
        return maxHp;
    }

    public void setMaxHp(float maxHp) {
        this.maxHp = maxHp;
    }

    public float getMoveSpeed() {
        return moveSpeed;
    }

    public void setMoveSpeed(float moveSpeed) {
        this.moveSpeed = moveSpeed;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public Body getBody() {
        return body;
    }

    public void setBody(Body body) {
        this.body = body;
        body.setUserData(this);
    }


    public void setHitboxOffset(float offsetX, float offsetY) {
        this.hitboxOffset.set(offsetX, offsetY);
    }

    public void move(Vector2 direction) {
        float moveSpeed = this.getMoveSpeed();
        velocity.set(direction.x * moveSpeed * 10, direction.y * moveSpeed * 10);

        if (body != null) {
            body.setLinearVelocity(velocity);
        }
    }


    public void update(float deltaTime) {
        if (body != null) {
            position.set(body.getPosition().x - width /2 + hitboxOffset.x,
                        body.getPosition().y - height /2 + hitboxOffset.y);
            sprite.setPosition(position.x, position.y);
        } else {
            position.add(velocity.x * deltaTime, velocity.y * deltaTime);
            sprite.setPosition(position.x, position.y);
        }
    }

    public void render() {
        batch.begin();
        sprite.draw(batch);
        batch.end();
    }

    public void kill() {
        hp = 0;
    }

    public float takeDamage(float damage) {
        this.hp -= damage;
        if (hp <= 0) {
            hp = 0;
            kill();
        }
        return hp;
    }

    public void dispose() {
        texture.dispose();
        batch.dispose();
    }
}
