package io.github.stg17.cyberslash;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.ArrayList;

public class HUD implements Disposable {
    public Stage stage;
    private Viewport viewport;
    private Player player;
    private Animation<TextureRegion> goldAnimation;
    private float goldStateTime;
    private Texture frameTexture;
    private Texture goldSheet;
    private Chest chest;

    private Label hpLabel;
    private Label levelLabel;
    private Label xpLabel;
    private Label moveSpeedLabel;
    private Label positionLabel;
    private Label timerLabel;
    private Table weaponImagesTable;
    private Table goldTable;
    private Table chipImagesTable;
    private Table itemImageTable;
    private Table chestPriceTable;
    private Image eKeyImage = new Image(new Texture(Gdx.files.internal("ui/keyE.png")));
    private BitmapFont customFont;

    private Label notificationLabel;
    private float notificationTimer;
    private static final float NOTIFICATION_DURATION = 2f;

    private float finishTime;
    private float currentTimer;

    public HUD(Player player, float finishTime) {
        this.player = player;
        this.finishTime = finishTime;
        this.currentTimer = 0f;
        this.chest = new Chest();
        viewport = new FitViewport(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), new OrthographicCamera());
        stage = new Stage(viewport);

        frameTexture = new Texture(Gdx.files.internal("ui/frame.png"));
        goldSheet = new Texture("Items/Animations/goldAnim.png");
        createGoldAnimation();
        goldStateTime = 0f;

        Table leftStatsTable = new Table();
        leftStatsTable.top().left();

        leftStatsTable.setFillParent(true);
        leftStatsTable.pad(10);

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("Fonts/DePixelHalbfett.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 16;
        parameter.color = Color.WHITE;

        this.customFont = generator.generateFont(parameter);
        generator.dispose();

        Label.LabelStyle labelStyle = new Label.LabelStyle(customFont, Color.WHITE);

        Label.LabelStyle goldStyle = new Label.LabelStyle(customFont, Color.YELLOW);

        hpLabel = new Label(String.format("HP: %.0f", player.getHp()) + "/" + player.getMaxHp(), labelStyle);
        xpLabel = new Label(String.format("XP: %.0f", player.getExperience()) + "/" + player.getMaxExperience(), labelStyle);
        levelLabel = new Label("Level: " + player.getLevel(), labelStyle);
        moveSpeedLabel = new Label(String.format("Move Speed: %.1f", player.getMoveSpeed()), labelStyle);
        positionLabel = new Label("x: " + player.getPosition().x + " y: " + player.getPosition().y, labelStyle);

        leftStatsTable.add(hpLabel).left().padTop(10);
        leftStatsTable.row();
        leftStatsTable.add(levelLabel).left().padTop(20);
        leftStatsTable.row();
        leftStatsTable.add(xpLabel).left().padTop(5);
        leftStatsTable.row();
        leftStatsTable.add(moveSpeedLabel).left().padTop(20);
        leftStatsTable.row();
        leftStatsTable.add(positionLabel).left().padTop(20);

        Label.LabelStyle errorStyle = new Label.LabelStyle(customFont, Color.RED);

        notificationLabel = new Label("", errorStyle);
        notificationLabel.setFontScale(2f);
        notificationLabel.setPosition(Gdx.graphics.getWidth() / 2f - 200, Gdx.graphics.getHeight() - 50);
        notificationLabel.setVisible(false);
        stage.addActor(notificationLabel);

        stage.addActor(leftStatsTable);

        Table topCenterTable = new Table();
        topCenterTable.top();
        topCenterTable.setFillParent(true);
        topCenterTable.pad(10);

        timerLabel = new Label(formatTime(finishTime), labelStyle);
        timerLabel.setFontScale(2f);
        topCenterTable.add(timerLabel);

        stage.addActor(topCenterTable);

        Table rightStatsTable = new Table();

        goldTable = getGoldTable();
        chestPriceTable = getChestPriceTable();
        weaponImagesTable = getWeaponImagesTable();
        chipImagesTable = getChipImagesTable();
        itemImageTable = getItemImageTable();

        rightStatsTable.top().right();
        rightStatsTable.setFillParent(true);
        rightStatsTable.pad(10);

        rightStatsTable.add(goldTable).right().padTop(5);
        rightStatsTable.row();
        rightStatsTable.add(chestPriceTable).right().padTop(10);
        rightStatsTable.row();
        rightStatsTable.add(weaponImagesTable).right().padTop(10).padRight(-5);
        rightStatsTable.row();
        rightStatsTable.add(chipImagesTable).right().padTop(5).padRight(-5);
        rightStatsTable.row();
        rightStatsTable.add(itemImageTable).right().padTop(5).padRight(-5);

        stage.addActor(rightStatsTable);
    }

    private void createGoldAnimation() {
        TextureRegion[][] tmp = TextureRegion.split(goldSheet,
            goldSheet.getWidth() / 5,
            goldSheet.getHeight() / 1);

        TextureRegion[] goldFrames = new TextureRegion[5];
        int index = 0;
        for (int i = 0; i < 1; i++) {
            for (int j = 0; j < 5; j++) {
                goldFrames[index++] = tmp[i][j];
            }
        }
        goldAnimation = new Animation<>(0.1f, goldFrames);
    }

    private Table getChestPriceTable() {
        Table chestPriceTable = new Table();
        Sprite chestSprite = chest.getSprite();
        if (chestSprite != null) {
            Image chestImage = new Image(chestSprite);
            chestPriceTable.add(chestImage).size(32, 32).pad(5);
            Label priceLabel = new Label("Price: " + chest.getPrice(), new Label.LabelStyle(customFont, Color.WHITE));
            chestPriceTable.add(priceLabel).pad(5);
        }

        return chestPriceTable;
    }

    private Table getWeaponImagesTable() {
        Table weaponTable = new Table();

        if (player.getWeaponsList() == null || player.getWeaponsList().isEmpty()) {
            return weaponTable;
        }

        for (Weapon weapon : player.getWeaponsList()) {
            Sprite weaponSprite = weapon.getSprite();
            if (weaponSprite != null) {
                Image frame = new Image(frameTexture);
                Image weaponImage = new Image(weaponSprite);

                Table frameWithWeapon = new Table();
                frameWithWeapon.stack(frame, weaponImage).size(96, 96);

                weaponTable.add(frameWithWeapon).pad(5);
            }
        }

        return weaponTable;
    }

    private Table getGoldTable() {
        Table goldTable = new Table();

        TextureRegion currentFrame = goldAnimation.getKeyFrame(goldStateTime, true);
        Image goldImage = new Image(currentFrame);

        goldTable.add(goldImage).size(32, 32).pad(5);
        Label goldAmountLabel = new Label("x " + player.getGold(), new Label.LabelStyle(customFont, Color.YELLOW));
        goldTable.add(goldAmountLabel).pad(5);

        return goldTable;
    }

    private Table getChipImagesTable() {
        Table chipTable = new Table();

        if (player.getChipsList() == null || player.getChipsList().isEmpty()) {
            return chipTable;
        }

        for (Chip chip : player.getChipsList()) {
            Sprite chipSrite = chip.getSprite();
            if (chipSrite != null) {
                Image frame = new Image(frameTexture);
                Image chipImage = new Image(chipSrite);

                Table frameWithChip = new Table();
                frameWithChip.stack(frame, chipImage).size(96, 96);

                chipTable.add(frameWithChip).pad(5);
            }
        }

        return chipTable;
    }

    private Table getItemImageTable() {
        Table itemTable = new Table();

        if (player.getItem() == null) {
            return itemTable;
        }

        Sprite itemSprite = player.getItem().getItemIcon();
        if (itemSprite != null) {
            Image frame = new Image(frameTexture);
            Image itemImage = new Image(itemSprite);

            Table frameWithItem = new Table();
            frameWithItem.stack(frame, itemImage).size(96, 96);

            itemTable.add(frameWithItem).pad(5);
            itemTable.row();
            itemTable.add(eKeyImage).size(32, 32).padTop(5);
        }

        return itemTable;
    }

    private String formatTime(float timeInSeconds) {
        int minutes = (int) (timeInSeconds / 60);
        int seconds = (int) (timeInSeconds % 60);
        return String.format("%d:%02d", minutes, seconds);
    }

    public void showNotification(String message) {
        notificationLabel.setText(message);
        notificationLabel.setVisible(true);
        notificationTimer = NOTIFICATION_DURATION;
    }

    public void updateTimer(float currentTimer) {
        this.currentTimer = currentTimer;
        float remainingTime = Math.max(0, finishTime - currentTimer);
        timerLabel.setText(formatTime(remainingTime));
    }

    public void update(float delta) {
        goldStateTime += delta;

        hpLabel.setText(String.format("HP: %.0f/%.0f", player.getHp(), player.getMaxHp()));
        xpLabel.setText(String.format("XP: %.0f/%.0f", player.getExperience(), player.getMaxExperience()));
        levelLabel.setText("Level: " + player.getLevel());
        moveSpeedLabel.setText(String.format("Move Speed: %.1f", player.getMoveSpeed()));
        positionLabel.setText("x: " + Math.floor(player.getPosition().x) + " y: " + Math.floor(player.getPosition().y));
        weaponImagesTable.clear();
        weaponImagesTable.add(getWeaponImagesTable());
        chipImagesTable.clear();
        chipImagesTable.add(getChipImagesTable());
        itemImageTable.clear();
        itemImageTable.add(getItemImageTable());
        goldTable.clear();
        goldTable.add(getGoldTable());
        chestPriceTable.clear();
        chestPriceTable.add(getChestPriceTable());

        if (notificationTimer > 0) {
            notificationTimer -= delta;
            if (notificationTimer <= 0) {
                notificationLabel.setVisible(false);
            }
        }
    }

    @Override
    public void dispose() {
        stage.dispose();
        frameTexture.dispose();
        goldSheet.dispose();
        customFont.dispose();
    }
}
