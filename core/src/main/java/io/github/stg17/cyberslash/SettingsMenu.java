package io.github.stg17.cyberslash;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class SettingsMenu {
    private Stage stage;
    private Table table;
    private boolean isVisible;
    private Skin skin;

    private Slider musicVolumeSlider;
    private Slider soundVolumeSlider;
    private Label musicVolumeLabel;
    private Label soundVolumeLabel;


    public SettingsMenu() {
        stage = new Stage(new ScreenViewport());
        isVisible = false;

        createSkin();
        createUI();
    }

    private void createSkin() {
        skin = new Skin();
        BitmapFont font = new BitmapFont();
        font.getData().setScale(1.5f);
        skin.add("default", font);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = Color.YELLOW;
        buttonStyle.downFontColor = Color.GRAY;
        skin.add("default", buttonStyle);

        Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
        Pixmap pixmap = new Pixmap(10, 10, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        skin.add("white", new Texture(pixmap));
        pixmap.dispose();

        pixmap = new Pixmap(20, 20, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.YELLOW);
        pixmap.fill();
        skin.add("yellow", new Texture(pixmap));
        pixmap.dispose();

        sliderStyle.background = skin.newDrawable("white", Color.DARK_GRAY);
        sliderStyle.knob = skin.newDrawable("yellow", Color.YELLOW);
        skin.add("default-horizontal", sliderStyle);
    }

    private void createUI() {
        table = new Table();
        table.setFillParent(true);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.8f);
        pixmap.fill();
        Texture bgTexture = new Texture(pixmap);
        pixmap.dispose();
        table.setBackground(skin.newDrawable("white", new Color(0, 0, 0, 0.8f)));

        Label titleLabel = new Label("PARAMETRES", skin);
        titleLabel.setFontScale(2f);
        titleLabel.setColor(Color.CYAN);
        table.add(titleLabel).colspan(3).padBottom(50).row();

        table.add(new Label("Volume Musique:", skin)).padRight(20);
        musicVolumeSlider = new Slider(0, 100, 1, false, skin);
        musicVolumeSlider.setValue(AudioManager.getMusicVolume() * 100);
        table.add(musicVolumeSlider).width(300).padRight(20);
        musicVolumeLabel = new Label(String.format("%.0f%%", AudioManager.getMusicVolume() * 100), skin);
        table.add(musicVolumeLabel).width(80).row();

        musicVolumeSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float volume = musicVolumeSlider.getValue() / 100f;
                AudioManager.setMusicVolume(volume);
                musicVolumeLabel.setText(String.format("%.0f%%", volume * 100));
            }
        });

        table.row().padTop(20);

        table.add(new Label("Volume Sons:", skin)).padRight(20);
        soundVolumeSlider = new Slider(0, 100, 1, false, skin);
        soundVolumeSlider.setValue(AudioManager.getSoundVolume() * 100);
        table.add(soundVolumeSlider).width(300).padRight(20);
        soundVolumeLabel = new Label(String.format("%.0f%%", AudioManager.getSoundVolume() * 100), skin);
        table.add(soundVolumeLabel).width(80).row();

        soundVolumeSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float volume = soundVolumeSlider.getValue() / 100f;
                AudioManager.setSoundVolume(volume);
                soundVolumeLabel.setText(String.format("%.0f%%", volume * 100));
            }
        });

        table.row().padTop(40);

        Label resolutionLabel = new Label("Resolution:", skin);
        table.add(resolutionLabel).colspan(3).padBottom(20).row();

        Table resolutionTable = new Table();

        TextButton btn640x480 = new TextButton("640x480", skin);
        btn640x480.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                changeResolution(640, 480);
            }
        });
        resolutionTable.add(btn640x480).width(150).pad(5);

        TextButton btn800x600 = new TextButton("800x600", skin);
        btn800x600.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
               changeResolution(800, 600);
            }
        });
        resolutionTable.add(btn800x600).width(150).pad(5);

        TextButton btn1024x768 = new TextButton("1024x768", skin);
        btn1024x768.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                changeResolution(1024, 768);
            }
        });
        resolutionTable.add(btn1024x768).width(150).pad(5).row();

        TextButton btn1280x720 = new TextButton("1280x720", skin);
        btn1280x720.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                changeResolution(1280, 720);
            }
        });
        resolutionTable.add(btn1280x720).width(150).pad(5);

        TextButton btn1920x1080 = new TextButton("1920x1080", skin);
        btn1920x1080.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                changeResolution(1920, 1080);
            }
        });
        resolutionTable.add(btn1920x1080).width(150).pad(5);

        TextButton btnFullscreen = new TextButton("Plein Ecran", skin);
        btnFullscreen.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            }
        });
        resolutionTable.add(btnFullscreen).width(150).pad(5);

        table.add(resolutionTable).colspan(3).row();

        table.row().padTop(50);

        TextButton resumeButton = new TextButton("REPRENDRE (ESC)", skin);
        resumeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                hide();
            }
        });
        table.add(resumeButton).colspan(3).width(300).height(50);

        stage.addActor(table);
    }

    public void show() {
        isVisible = true;
        Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);
    }

    public void hide() {
        isVisible = false;
    }

    public boolean isVisible() {
        return isVisible;
    }

    public void render(float delta) {
        if (isVisible) {
            stage.act(delta);
            stage.draw();
        }
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
        skin.dispose();
    }

    public Stage getStage() {
        return stage;
    }

    private void changeResolution(int width, int height) {
        Gdx.graphics.setWindowedMode(width, height);
    }
}

