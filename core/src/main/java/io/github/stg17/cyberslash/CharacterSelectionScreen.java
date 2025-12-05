package io.github.stg17.cyberslash;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class CharacterSelectionScreen implements Screen {
    private final Game game;
    private Stage stage;
    private Texture frameTexture;
    private Texture agaTexture;
    private Texture ogoTexture;
    private Texture sparkTexture;
    private BitmapFont customFont;
    private final Vector2 cursorPosition = new Vector2();

    public CharacterSelectionScreen(Game game) {
        this.game = game;

        cursorPosition.set(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
    }

    @Override
    public void show() {
        stage = new Stage(new FitViewport(Gdx.graphics.getWidth(), Gdx.graphics.getHeight()));
        Gdx.input.setInputProcessor(stage);

        frameTexture = new Texture(Gdx.files.internal("ui/frame.png"));
        agaTexture = new Texture(Gdx.files.internal("Characters/agafront.png"));
        ogoTexture = new Texture(Gdx.files.internal("Characters/ogofront.png"));
        sparkTexture = new Texture(Gdx.files.internal("Characters/sparkfront.png"));

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("Fonts/DePixelHalbfett.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 32;
        parameter.color = Color.WHITE;
        customFont = generator.generateFont(parameter);
        generator.dispose();

        Table mainTable = new Table();
        mainTable.setFillParent(true);

        Label titleLabel = new Label("Choisissez votre personnage", new Label.LabelStyle(customFont, Color.WHITE));
        mainTable.add(titleLabel).padBottom(50).colspan(3);
        mainTable.row();

        Table agaTable = createCharacterFrame(agaTexture, "AGA", CharacterType.AGA);
        Table ogoTable = createCharacterFrame(ogoTexture, "OGO", CharacterType.OGO);
        Table sparkTable = createCharacterFrame(sparkTexture, "SPARK", CharacterType.SPARK);

        mainTable.add(agaTable).pad(20);
        mainTable.add(ogoTable).pad(20);
        mainTable.add(sparkTable).pad(20);

        stage.addActor(mainTable);
    }

    private Table createCharacterFrame(Texture characterTexture, String name, CharacterType type) {
        Table frameTable = new Table();

        Image frame = new Image(frameTexture);
        Image character = new Image(characterTexture);

        Table stackTable = new Table();
        stackTable.stack(frame, character).size(128, 128);

        Label nameLabel = new Label(name, new Label.LabelStyle(customFont, Color.WHITE));

        frameTable.add(stackTable);
        frameTable.row();
        frameTable.add(nameLabel).padTop(10);

        frameTable.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new DifficultySelectScreen(game, type));
            }
        });


        return frameTable;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();

        InputManager.updateCursorPosition(delta, cursorPosition, stage);
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
        frameTexture.dispose();
        agaTexture.dispose();
        ogoTexture.dispose();
        sparkTexture.dispose();
        customFont.dispose();
    }
}
