package io.github.stg17.cyberslash;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;

import java.util.ArrayList;
import java.util.List;

public class Sniper extends Ranged {
    private SpriteBatch spriteBatch;
    private Texture bulletTexture;
    private Texture sniper;
    private World world;
    private Array<Bullet> activeBullets;
    private float attackTimer = 0f;
    private List<Monster> monsters;
    private Sound sniperShot;

    public Sniper(Player player, World world) {
        super(player,30, 30, 1, 0.6f * player.getGlobalAttackSpeed(), 0.6f, 1 + player.getGlobalProjectileCount(), 1, 400f);
        this.world = world;
        this.bulletTexture = new Texture("Weapons/sniperbullet.png");
        // Dimensions: 58x19
        // Dimensions: 52x27
        this.sniper = new Texture("Weapons/sniper.png");
        this.sprite = new Sprite(sniper);
        this.spriteBatch = new SpriteBatch();
        this.activeBullets = new Array<>();
        this.sniperShot = Gdx.audio.newSound(Gdx.files.internal("Audio/snipershot.mp3"));
    }

    public void removeBulletOnContact(Body bulletBody) {
        for (Bullet bullet : activeBullets) {
            if (bullet.getBody() == bulletBody) {
                bullet.markForRemoval();
                break;
            }
        }
    }

    @Override
    public void update(float delta) {
        attackTimer += delta;

        for (int i = activeBullets.size - 1; i >= 0; i--) {
            Bullet bullet = activeBullets.get(i);
            bullet.update(delta);
            if (bullet.shouldRemove()) {
                bullet.dispose();
                activeBullets.removeIndex(i);
            }
        }
    }

    @Override
    public void attackRanged(Player player, Monster target) {
        float attackInterval = 1f / this.attackSpeed;

        if (attackTimer >= attackInterval && target != null) {
            List<Monster> allMonsters = getAllMonsters();

            List<Monster> closestMonsters = new ArrayList<>();
            List<Monster> monstersCopy = new ArrayList<>(allMonsters);

            int projectilesToFire = (int) Math.min(getProjectileCount(), monstersCopy.size());

            for (int i = 0; i < projectilesToFire; i++) {
                Monster closest = null;
                float minDistance = Float.MAX_VALUE;

                for (Monster monster : monstersCopy) {
                    float distance = player.getPosition().dst(monster.getPosition());
                    if (distance <= range && distance < minDistance) {
                        minDistance = distance;
                        closest = monster;
                    }
                }

                if (closest != null) {
                    closestMonsters.add(closest);
                    monstersCopy.remove(closest);
                }
            }

            for (Monster targetMonster : closestMonsters) {
                Vector2 direction = new Vector2(
                    targetMonster.getPosition().x - player.getPosition().x,
                    targetMonster.getPosition().y - player.getPosition().y
                ).nor();

                Vector2 centerPos = new Vector2(
                    player.getPosition().x + player.getWidth() / 3f,
                    player.getPosition().y + player.getHeight() / 3f
                );

                Bullet bullet = new Bullet(world, centerPos, direction, this.getDamage());
                activeBullets.add(bullet);
                sniperShot.play(AudioManager.getSoundVolume() / getProjectileCount());
            }

            attackTimer = 0f;
        }
    }

    private List<Monster> getAllMonsters() {
        return monsters != null ? monsters : new ArrayList<>();
    }


    public void setMonsters(List<Monster> monsters) {
        this.monsters = monsters;
    }


    public void render(OrthographicCamera camera) {
        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        for (Bullet bullet : activeBullets) {
            bullet.render(spriteBatch);
        }
        spriteBatch.end();
    }

    public void dispose() {
        bulletTexture.dispose();
        spriteBatch.dispose();
        for (Bullet bullet : activeBullets) {
            bullet.dispose();
        }
    }

    @Override
    public void attack(){}

    private class Bullet {
        private Body body;
        private Sprite sprite;
        private float lifetime = 0f;
        private float maxLifetime = 1f;
        private boolean shouldRemove = false;

        public Bullet(World world, Vector2 startPos, Vector2 direction, float damage) {
            sprite = new Sprite(bulletTexture);
            createBody(world, startPos, direction, damage);
        }

        public Body getBody() {
            return body;
        }

        public void markForRemoval() {
            shouldRemove = true;
        }


        private void createBody(World world, Vector2 startPos, Vector2 direction, float damage) {
            BodyDef bodyDef = new BodyDef();
            bodyDef.type = BodyDef.BodyType.DynamicBody;
            bodyDef.position.set(startPos);
            bodyDef.bullet = true;

            body = world.createBody(bodyDef);
            body.setUserData(Sniper.this);

            CircleShape shape = new CircleShape();
            shape.setRadius(3f);

            FixtureDef fixtureDef = new FixtureDef();
            fixtureDef.shape = shape;
            fixtureDef.isSensor = true;
            fixtureDef.density = 0f;

            body.createFixture(fixtureDef);
            shape.dispose();

            float speed = 500f;
            Vector2 velocity = new Vector2(direction).scl(speed);
            body.setLinearVelocity(velocity);
        }

        public void update(float delta) {
            lifetime += delta;
            if (lifetime >= maxLifetime) {
                shouldRemove = true;
            }
        }

        public void render(SpriteBatch batch) {
            if (body != null) {
                sprite.setPosition(body.getPosition().x - 2, body.getPosition().y - 2);
                sprite.setSize(4, 4);
                sprite.draw(batch);
            }
        }

        public boolean shouldRemove() {
            return shouldRemove;
        }

        public void dispose() {
            if (body != null && world != null) {
                world.destroyBody(body);
                body = null;
            }
        }
    }
}
