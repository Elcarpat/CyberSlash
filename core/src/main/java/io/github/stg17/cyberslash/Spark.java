package io.github.stg17.cyberslash;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

import java.util.List;

public class Spark extends Player {
    private SpriteBatch spriteBatch;
    private Texture textureFront;
    private Texture textureBack;
    private Texture textureLeft;
    private Texture textureRight;
    private Weapon ThermalKatana;
//    private HealthChip healthChip;
//    private ExperienceChip experienceChip;
//    private AttackSpeedChip attackspeedChip;
//    private ProjectileChip projectileChip;
//    private DamageChip damageChip;
//    private GoldChip goldChip;

    public Spark(World world) {
        // Milieu de map: 1900, 2700
        super(new Vector2(1900, 2700), 50, 50, 80, 80, 80, 10f, 1, 0, 100, 1f, 1f, 1f, 1f, 1.0f, 0);
        this.ThermalKatana = new ThermalKatana(this, world);
//        this.healthChip = new HealthChip();
//        this.experienceChip = new ExperienceChip();
//        this.attackspeedChip = new AttackSpeedChip();
//        this.projectileChip = new ProjectileChip();
//        this.damageChip = new DamageChip();
//        this.goldChip = new GoldChip();

        this.textureFront = new Texture(Gdx.files.internal("Characters/sparkfront.png"));
        this.textureBack = new Texture(Gdx.files.internal("Characters/sparkback.png"));
        this.textureLeft = new Texture(Gdx.files.internal("Characters/sparkleft.png"));
        this.textureRight = new Texture(Gdx.files.internal("Characters/sparkright.png"));
        this.texture = textureFront;
        this.sprite = new Sprite(texture);
        this.spriteBatch = new SpriteBatch();
        setHitboxOffset(9,11);
        this.setMainWeapon(ThermalKatana);
        this.getWeaponsList().add(ThermalKatana);
//        this.getChipsList().add(healthChip);
//        this.getChipsList().add(experienceChip);s
//        this.getChipsList().add(attackspeedChip);
//        this.getChipsList().add(projectileChip);
//        this.getChipsList().add(damageChip);
//        this.getChipsList().add(goldChip);

    }

    public void render(OrthographicCamera camera, List<Monster> monsters) {
        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        sprite.draw(spriteBatch);

        ThermalKatana thermalKatana = (ThermalKatana) this.getMainWeapon();

        InputManager.lastDirection direction = InputManager.getLastDirection();

        Monster target = null;
        if (monsters != null && !monsters.isEmpty()) {
            float minDistance = Float.MAX_VALUE;
            for (Monster monster : monsters) {
                float distance = this.getPosition().dst(monster.getPosition());
                if (distance < minDistance) {
                    minDistance = distance;
                    target = monster;
                }
            }
        }

        switch (direction) {
            case UP:
                sprite.setTexture(textureBack);
                for (Weapon weapon : this.getWeaponsList()) {
                    if (weapon instanceof Melee) {
                        ((Melee) weapon).attackUp(this, camera, this.getPosition().x, this.getPosition().y);
                    }
                }
                break;
            case DOWN:
                sprite.setTexture(textureFront);
                for (Weapon weapon : this.getWeaponsList()) {
                    if (weapon instanceof Melee) {
                        ((Melee) weapon).attackDown(this, camera, this.getPosition().x, this.getPosition().y);
                    }
                }
                break;
            case LEFT:
                sprite.setTexture(textureLeft);
                for (Weapon weapon : this.getWeaponsList()) {
                    if (weapon instanceof Melee) {
                        ((Melee) weapon).attackLeft(this, camera, this.getPosition().x, this.getPosition().y);
                    }
                }
                break;
            case RIGHT:
                sprite.setTexture(textureRight);
                for (Weapon weapon : this.getWeaponsList()) {
                    if (weapon instanceof Melee) {
                        ((Melee) weapon).attackRight(this, camera, this.getPosition().x, this.getPosition().y);
                    }
                }
                break;
            default:
                for (Weapon weapon : this.getWeaponsList()) {
                    if (weapon instanceof Melee) {
                        ((Melee) weapon).attackDown(this, camera, this.getPosition().x, this.getPosition().y);
                    }
                }
                break;
        }

        if (target != null) {
            for (Weapon weapon : this.getWeaponsList()) {
                if (weapon instanceof Ranged) {
                    if (weapon instanceof Revolver) {
                        ((Revolver) weapon).setMonsters(monsters);
                    }
                    if (weapon instanceof Sniper) {
                        ((Sniper) weapon).setMonsters(monsters);
                    }
                    ((Ranged) weapon).attackRanged(this, target);
                }
            }
        }



        spriteBatch.end();

        for (Weapon weapon :  this.getWeaponsList()) {
            switch (weapon.getClass().getSimpleName()) {
                case "Revolver":
                    ((Revolver) weapon).render(camera);
                    break;
                case "Sniper":
                    ((Sniper) weapon).render(camera);
                    break;
            }
        }

    }

    @Override
    public void createBody(World world) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(this.getPosition().x, this.getPosition().y);
        bodyDef.fixedRotation = true;

        Body body = world.createBody(bodyDef);
        body.setUserData(this); // Identifier Aga dans les collisions

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(8, 29/2f);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.isSensor = false;
        fixtureDef.shape = shape;
        fixtureDef.density = 1f;
        fixtureDef.friction = 0f;
        fixtureDef.restitution = 0f;

        body.createFixture(fixtureDef);
        shape.dispose();

        this.setBody(body);
    }

    @Override
    public void useItem() {
        if (this.getItem() != null) {
            this.getItem().consume(this);
            this.setItem(null);
        }
    }



    @Override
    public void update(float delta) {
        super.update(delta);
        for (Weapon weapon : this.getWeaponsList()) {
            weapon.update(delta);
        }

        if (getActiveEnergyEffects() == null) return;

        for (int i = 0; i < getActiveEnergyEffects().size; i++) {
            Energy effect = getActiveEnergyEffects().get(i);
            effect.update(delta, this);
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        textureFront.dispose();
        textureBack.dispose();
        textureLeft.dispose();
        textureRight.dispose();
        spriteBatch.dispose();
        for (Weapon weapon :  this.getWeaponsList()) {
            weapon.dispose();
        }
    }
}
