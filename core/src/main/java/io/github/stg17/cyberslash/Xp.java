package io.github.stg17.cyberslash;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

public class Xp extends Coins {
    private static final int FRAME_COLS = 4, FRAME_ROWS = 1;

    private SpriteBatch spriteBatch;
    private final Texture xpSheet;
    private Animation<TextureRegion> xpAnimation;
    private float stateTime;
    private boolean collected;

    public Xp(Vector2 position) {
        super(position);
        this.spriteBatch = new SpriteBatch();
        this.xpSheet = new Texture("Items/Animations/xpAnim.png");
        this.collected = false;
        setHitboxOffset(15, 15);
        create();
    }

    public void create() {
        TextureRegion[][] tmp = TextureRegion.split(xpSheet,
            xpSheet.getWidth() / FRAME_COLS,
            xpSheet.getHeight() / FRAME_ROWS);

        TextureRegion[] goldFrames = new TextureRegion[FRAME_COLS * FRAME_ROWS];
        int index = 0;
        for (int i = 0; i < FRAME_ROWS; i++) {
            for (int j = 0; j < FRAME_COLS; j++) {
                goldFrames[index++] = tmp[i][j];
            }
        }
        xpAnimation = new Animation<TextureRegion>(0.1f, goldFrames);
        stateTime = 0f;
    }

    public void collect(Player player) {
        player.setExperience(player.getExperience() + (40f * player.getXpGain()));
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
            TextureRegion currentFrame = xpAnimation.getKeyFrame(stateTime, true);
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
        xpSheet.dispose();
    }
}
