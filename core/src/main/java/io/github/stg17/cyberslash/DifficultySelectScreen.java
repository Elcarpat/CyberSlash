package io.github.stg17.cyberslash;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class DifficultySelectScreen implements Screen {
    private final Game game;
    private final CharacterType characterType;
    private Stage stage;
    private BitmapFont customFont;
    private final Vector2 cursorPosition = new Vector2();
    private Texture buttonTexture;

    public DifficultySelectScreen(Game game, CharacterType characterType) {
        this.game = game;
        this.characterType = characterType;
        cursorPosition.set(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
    }

    @Override
    public void show() {
        stage = new Stage(new FitViewport(Gdx.graphics.getWidth(), Gdx.graphics.getHeight()));
        Gdx.input.setInputProcessor(stage);

        buttonTexture = new Texture(Gdx.files.internal("ui/cyberbutton.png"));

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("Fonts/DePixelHalbfett.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 32;
        parameter.color = Color.WHITE;
        customFont = generator.generateFont(parameter);
        generator.dispose();

        Table mainTable = new Table();
        mainTable.setFillParent(true);

        Label titleLabel = new Label("Choisissez la difficulté", new Label.LabelStyle(customFont, Color.WHITE));
        mainTable.add(titleLabel).padBottom(50);
        mainTable.row();

        TextButton easyButton = createDifficultyButton("Facile", 300f, Color.GREEN);
        TextButton normalButton = createDifficultyButton("Normal", 600f, Color.YELLOW);
        TextButton hardButton = createDifficultyButton("Difficile", 900f, Color.RED);

        mainTable.add(easyButton).pad(20).width(300).height(80);
        mainTable.row();
        mainTable.add(normalButton).pad(20).width(300).height(80);
        mainTable.row();
        mainTable.add(hardButton).pad(20).width(300).height(80);

        stage.addActor(mainTable);
    }

    private TextButton createDifficultyButton(String text, float finishTime, Color color) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = customFont;
        style.fontColor = color;

        TextButton button = new TextButton(text, style);

        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game, characterType, finishTime));
            }
        });

        return button;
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
        customFont.dispose();
        buttonTexture.dispose();
    }
}
