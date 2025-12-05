package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

public class Chest {
    private Sprite sprite;
    private SpriteBatch spriteBatch;
    private Texture chest;
    private Texture chestInRange;
    private Vector2 position;
    private Body body;
    private HUD hud;
    private float range = 50f;
    protected Vector2 hitboxOffset;
    private boolean isOpen = false;
    private static int price = 30;

    private enum ItemType {
        HEAL,
        ENERGY
    }
    public Chest() {
        this.chest = new Texture("Items/chest.png");
        this.chestInRange = new Texture("Items/chestinrange.png");
        this.spriteBatch = new SpriteBatch();
        this.sprite = new Sprite(chest);
    }

    public Chest(Vector2 position, HUD hud) {
        this.chest = new Texture("Items/chest.png");
        this.chestInRange = new Texture("Items/chestinrange.png");
        this.spriteBatch = new SpriteBatch();
        this.sprite = new Sprite(chest);
        this.position = position;
        this.hitboxOffset = new Vector2(16, 16);
        this.hud = hud;
    }

    public Sprite getSprite() {
        return sprite;
    }

    public Vector2 getPosition() {
        return position;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public void createBody(World world) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(
            this.getPosition().x + hitboxOffset.x,
            this.getPosition().y + hitboxOffset.y
        );

        Body body = world.createBody(bodyDef);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(16, 14);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;

        body.createFixture(fixtureDef);
        shape.dispose();

        this.setBody(body);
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

    public boolean isOpen() {
        return isOpen;
    }

    public void setHitboxOffset(float offsetX, float offsetY) {
        this.hitboxOffset.set(offsetX, offsetY);
    }

    public boolean isPlayerInRange(Player player, float range) {
        return this.position.dst(player.getPosition()) < range;
    }

    public Item open(Player player) {
        if (isPlayerInRange(player, range)) {
            if (player.getGold() < price) {
                hud.showNotification("Not enough gold!");
                return null;
            }
            else {
                player.setGold(player.getGold() - price);
                this.setPrice(price + 20);
                Item randomItem = generateRandomItem();
                player.setItem(randomItem);
                this.removeFromWorld();
                this.isOpen = true;
                return randomItem;
            }
        }
        return null;
    }

    private Item generateRandomItem() {
        ItemType[] types = ItemType.values();
        ItemType randomType = types[MathUtils.random(types.length - 1)];

        return switch (randomType) {
            case HEAL -> new Heal(this.position.cpy());
            case ENERGY -> new Energy(this.position.cpy());
            default -> null;
        };
    }

    public void render(OrthographicCamera camera, Player player) {
        spriteBatch.setProjectionMatrix(camera.combined);

        if (isPlayerInRange(player, range)) {
            sprite.setTexture(chestInRange);
        } else {
            sprite.setTexture(chest);
        }

        sprite.setPosition(this.getPosition().x, this.getPosition().y);
        spriteBatch.begin();
        sprite.draw(spriteBatch);
        spriteBatch.end();
    }

    public void dispose() {
        chest.dispose();
        chestInRange.dispose();
        spriteBatch.dispose();
    }
}
