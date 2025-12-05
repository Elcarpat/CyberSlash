package io.github.stg17.cyberslash;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

public class Gold extends Coins {
    private static final int FRAME_COLS = 5, FRAME_ROWS = 1;

    private SpriteBatch spriteBatch;
    private final Texture goldSheet;
    private Animation<TextureRegion> goldAnimation;
    private float stateTime;
    private boolean collected;

    public Gold(Vector2 position) {
        super(position);
        this.spriteBatch = new SpriteBatch();
        this.goldSheet = new Texture("Items/Animations/goldAnim.png");
        this.collected = false;
        setHitboxOffset(15, 15);
        create();
    }

    public void create() {
        TextureRegion[][] tmp = TextureRegion.split(goldSheet,
            goldSheet.getWidth() / FRAME_COLS,
            goldSheet.getHeight() / FRAME_ROWS);

        TextureRegion[] goldFrames = new TextureRegion[FRAME_COLS * FRAME_ROWS];
        int index = 0;
        for (int i = 0; i < FRAME_ROWS; i++) {
            for (int j = 0; j < FRAME_COLS; j++) {
                goldFrames[index++] = tmp[i][j];
            }
        }
        goldAnimation = new Animation<TextureRegion>(0.1f, goldFrames);
        stateTime = 0f;
    }

    public void collect(Player player) {
        player.setGold(player.getGold() + (int)(30 * player.getGoldGain()));
        this.collected = true;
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
        shape.setAsBox(8, 8);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.isSensor = true;

        body.createFixture(fixtureDef);

        shape.dispose();

        this.setBody(body);
    }


    @Override
    public void render(OrthographicCamera camera) {
        if (getBody() != null && !collected) {
            TextureRegion currentFrame = goldAnimation.getKeyFrame(stateTime, true);
            spriteBatch.setProjectionMatrix(camera.combined);
            spriteBatch.begin();

            float width = currentFrame.getRegionWidth();
            float height = currentFrame.getRegionHeight();
            float x = getBody().getPosition().x - width / 2;
            float y = getBody().getPosition().y - height / 2;

            spriteBatch.draw(currentFrame, x, y, width, height);
            spriteBatch.end();

            stateTime += Gdx.graphics.getDeltaTime();
        }
    }


    public void dispose() {
        spriteBatch.dispose();
        goldSheet.dispose();
    }
}
