package io.github.stg17.cyberslash;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

public class ThermalKatana extends Melee {
    private static final int FRAME_COLS = 5, FRAME_ROWS = 2;
    private boolean isAttacking = false;

    private SpriteBatch spriteBatch;
    private Texture katana;
    private Texture katanaSheet;
    private Animation<TextureRegion> katanaAnimation;
    private Body body;
    private World world;
    private float stateTime;
    private float attackTimer = 0f;
    private Sound slash;
    private Sound fire;

    public ThermalKatana(Player player, World world) {
        super(player, 35, 35,1, 0.65f * player.getGlobalAttackSpeed(), 0.65f, 1 + player.getGlobalProjectileCount(), 1, 1.5f);
        this.world = world;
        this.katana = new Texture("Weapons/thermalkatana.png");
        this.sprite = new Sprite(katana);
        this.spriteBatch = new SpriteBatch();
        this.slash = Gdx.audio.newSound(Gdx.files.internal("Audio/slash.mp3"));
        this.fire = Gdx.audio.newSound(Gdx.files.internal("Audio/firewhoosh.mp3"));
        create();
        createBody();
    }

    public void create() {
        katanaSheet = new Texture("Weapons/Animations/ThermalKatanaSpritesheet.png");

        TextureRegion[][] tmp = TextureRegion.split(katanaSheet,
            katanaSheet.getWidth() / FRAME_COLS,
            katanaSheet.getHeight() / FRAME_ROWS);

        TextureRegion[] katanaFrames = new TextureRegion[FRAME_COLS * FRAME_ROWS];
        int index = 0;
        for (int i = 0; i < FRAME_ROWS; i++) {
            for (int j = 0; j < FRAME_COLS; j++) {
                katanaFrames[index++] = tmp[i][j];
            }
        }
        katanaAnimation = new Animation<TextureRegion>(0.025f, katanaFrames);
        stateTime = 0f;
    }

    @Override
    public void update(float delta) {
        attackTimer += delta;
        float attackInterval = 1f / this.attackSpeed;

        if (attackTimer >= attackInterval) {
            attack();
            attackTimer = 0f;
        }

        if (isAttacking) {
            stateTime += delta;

            if (katanaAnimation.isAnimationFinished(stateTime)) {
                isAttacking = false;
                body.setActive(false);
            }
        }
    }

    public void render(OrthographicCamera camera, float x, float y) {
        if (isAttacking) {
            TextureRegion currentFrame = katanaAnimation.getKeyFrame(stateTime, false);

            float width = currentFrame.getRegionWidth();
            float height = currentFrame.getRegionHeight();
            float scale = 0.4f;

            float centerX = x + (width * scale) / 2f;
            float centerY = y + (height * scale) / 2f;

            if (body.isActive()) {
                body.setTransform(centerX, centerY, 0);
            }

            spriteBatch.setProjectionMatrix(camera.combined);
            spriteBatch.begin();
            spriteBatch.draw(currentFrame, x, y, width * scale, height * scale);
            spriteBatch.end();
        }
    }

    @Override
    public void attackUp(Player player, OrthographicCamera camera, float x, float y) {
        updateBodyShape(false);
        this.render(camera, player.getPosition().x - 10, player.getPosition().y + 20);
    }

    @Override
    public void attackDown(Player player, OrthographicCamera camera, float x, float y) {
        updateBodyShape(false);
        this.render(camera, player.getPosition().x - 10, player.getPosition().y - 45);
    }

    @Override
    public void attackLeft(Player player, OrthographicCamera camera, float x, float y) {
        updateBodyShape(true);
        this.render(camera, player.getPosition().x - 40, player.getPosition().y - 10);
    }

    @Override
    public void attackRight(Player player, OrthographicCamera camera, float x, float y) {
        updateBodyShape(true);
        this.render(camera, player.getPosition().x + 20, player.getPosition().y - 10);
    }

    private void createBody() {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(0, 0);
        bodyDef.bullet = true;

        body = world.createBody(bodyDef);
        body.setUserData(this);

        updateBodyShape(true);
        body.setActive(false);
    }

    private void updateBodyShape(boolean isHorizontal) {
        if (body.getFixtureList().size > 0) {
            body.destroyFixture(body.getFixtureList().first());
        }

        PolygonShape shape = new PolygonShape();
        float scale = 0.25f;

        if (isHorizontal) {
            shape.setAsBox(40f * scale, 120f * scale);
        } else {
            shape.setAsBox(120f * scale, 40f * scale);
        }

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.isSensor = true;
        fixtureDef.density = 0f;

        body.createFixture(fixtureDef);
        shape.dispose();
    }

    @Override
    public void setSize(float size) {
        float oldSize = this.getSize();
        super.setSize(size);

        float sizeMultiplier = size / oldSize;
        updateAttackSize(body, sprite, sizeMultiplier);
    }

    @Override
    public void attack() {
        if (!isAttacking) {
            isAttacking = true;
            stateTime = 0f;
            body.setActive(true);
            slash.play(AudioManager.getSoundVolume());
            fire.play(AudioManager.getSoundVolume());
        }
    }

    protected void updateAttackSize(Body body, Sprite sprite, float sizeMultiplier) {
        Fixture fixture = body.getFixtureList().first();
        Shape shape = fixture.getShape();

        if (shape instanceof PolygonShape polygonShape) {
            body.destroyFixture(fixture);

            PolygonShape newShape  = new PolygonShape();
            Vector2[] vertices = new Vector2[polygonShape.getVertexCount()];
            for (int i = 0; i < polygonShape.getVertexCount(); i++) {
                Vector2 vertex = new Vector2();
                polygonShape.getVertex(i, vertex);
                vertices[i] = vertex.scl(sizeMultiplier);
            }
            newShape.set(vertices);

            FixtureDef fixtureDef = new FixtureDef();
            fixtureDef.shape = newShape;
            fixtureDef.isSensor = true;
            body.createFixture(fixtureDef);

            newShape.dispose();
        }

        float currenWidth = sprite.getWidth();
        float currenHeight = sprite.getHeight();
        sprite.setSize(currenWidth * sizeMultiplier, currenHeight * sizeMultiplier);
    }

    public void dispose() {
        katana.dispose();
        katanaSheet.dispose();
        spriteBatch.dispose();
        slash.dispose();
        fire.dispose();
        if (body != null && world != null) {
            world.destroyBody(body);
        }
    }
}
