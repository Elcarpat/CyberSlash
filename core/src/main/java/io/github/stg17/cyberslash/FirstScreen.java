package io.github.stg17.cyberslash;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

/** First screen of the application. Displayed after the application is created. */
public class FirstScreen implements Screen {
    private final Game game;
    private Stage stage;
    private Skin skin;
    private Texture buttonTexture;
    private Texture logoTexture;
    private BitmapFont font;
    protected Sprite sprite;
    private SpriteBatch spriteBatch;
    private final Vector2 cursorPosition = new Vector2();


    public FirstScreen(Game game) {
        this.game = game;
        this.spriteBatch = new SpriteBatch();
        this.logoTexture = new Texture(Gdx.files.internal("ui/CyberslashLogo9923.png"));
        this.sprite = new Sprite(logoTexture);

        cursorPosition.set(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
    }
    @Override
    public void show() {
        stage = new Stage();
        Gdx.input.setInputProcessor(stage);
        buttonTexture = new Texture(Gdx.files.internal("ui/cyberbutton.png"));
        skin = new Skin();
        font = new BitmapFont();
        skin.add("buttonTexture", buttonTexture);

        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = skin.newDrawable("buttonTexture");
        textButtonStyle.font = font;

        skin.add("default", textButtonStyle);

        TextButton textButton = new TextButton("", skin);

        float buttonX = (Gdx.graphics.getWidth() - textButton.getWidth()) / 2f;
        float buttonY = Gdx.graphics.getHeight() - sprite.getHeight() - textButton.getHeight();
        textButton.setPosition(buttonX, buttonY);

        stage.addActor(textButton);
        textButton.addListener(new ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                game.setScreen(new CharacterSelectionScreen(game));
            }
        });

    }


    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        float logox = (Gdx.graphics.getWidth() - sprite.getWidth()) / 2f;
        float logoy = (Gdx.graphics.getHeight() - sprite.getHeight()) - 20;
        sprite.setPosition(logox, logoy);

        spriteBatch.begin();
        sprite.draw(spriteBatch);
        spriteBatch.end();

        if (stage != null) {
            stage.act(delta);
            stage.draw();
        }

        if(Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)){
            Gdx.graphics.setWindowedMode(640, 480);
        }

        if(Gdx.input.isKeyJustPressed(Input.Keys.F)){
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
        }

        InputManager.updateCursorPosition(delta, cursorPosition,stage);
    }

    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a normal size before updating.
        if (width <= 0 || height <= 0 || stage == null) return;
        stage.getViewport().update(width, height, true);
        // Resize your screen here. The parameters represent the new window size.
    }

    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void hide() {
        // This method is called when another screen replaces this one.
    }

    @Override
    public void dispose() {
        // Destroy screen's assets here.
        if (stage != null) stage.dispose();
        if (skin != null) skin.dispose();
        if (buttonTexture != null) buttonTexture.dispose();
        if (font != null) font.dispose();
        spriteBatch.dispose();
    }
}
