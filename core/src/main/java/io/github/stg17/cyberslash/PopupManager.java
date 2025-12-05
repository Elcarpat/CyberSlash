package io.github.stg17.cyberslash;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import java.util.Random;

public class PopupManager {
    private Stage stage;
    private Skin skin;
    private boolean isActive;
    private Texture backgroundTexture;
    private final Vector2 cursorPosition = new Vector2();
    private Texture frameTexture;
    private BitmapFont customFont;
    private SettingsMenu settingsMenu;

    public PopupManager() {
        this.stage = new Stage(new ScreenViewport());
        this.isActive = false;
        this.frameTexture = new Texture(Gdx.files.internal("ui/frame.png"));
        this.settingsMenu = new SettingsMenu();
        setupSkin();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("Fonts/DePixelHalbfett.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 16;
        parameter.color = Color.WHITE;
        this.customFont = generator.generateFont(parameter);
        generator.dispose();

        cursorPosition.set(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
    }

    private void setupSkin() {
        Texture buttonTexture = new Texture(Gdx.files.internal("ui/cyberbutton.png"));
        skin = new Skin();
        skin.add("buttonTexture", buttonTexture);

        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = skin.newDrawable("buttonTexture");
        textButtonStyle.font = new BitmapFont();

        skin.add("default", textButtonStyle);
    }

    public void showFinishPopup(final Game game, final float time) {
        isActive = true;
        Gdx.input.setInputProcessor(stage);

        Table table = new Table();
        table.setFillParent(true);
        stage.clear();
        stage.addActor(table);

        Label label = new Label("End of the game", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        TextButton button = new TextButton("", skin);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(new Color(0, 0, 0, 0.8f));
        pixmap.fill();
        Drawable backgroundColor = new Image(new Texture(pixmap)).getDrawable();
        pixmap.dispose();
        int minutes = (int) (time / 60);
        int seconds = (int) (time % 60);
        String sTime = String.format("%d:%02d", minutes, seconds);

        Label timeLabel = new Label(sTime, new Label.LabelStyle(new BitmapFont(), Color.WHITE));

        table.setBackground(backgroundColor);
        table.add(label).pad(20);
        table.row();
        table.add(timeLabel).pad(20);
        table.row();
        table.add(button).pad(20);

        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new FirstScreen(game));
                closePopup();
            }
        });
    }

    public void showLevelUp(Player player, World world) {
        isActive = true;
        InputManager.setInputProcessor(stage);

        Table table = new Table();
        table.setFillParent(true);
        stage.clear();
        stage.addActor(table);

        Label label = new Label("Level Up", new Label.LabelStyle(customFont, Color.WHITE));
        label.setFontScale(2f);

        Array<Choice> choices = generateChoices(player);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(new Color(0, 0, 0, 0.5f));
        pixmap.fill();
        Drawable backgroundColor = new Image(new Texture(pixmap)).getDrawable();
        pixmap.dispose();

        table.setBackground(backgroundColor);
        table.add(label).pad(20);
        table.row();

        for (int i = 0; i < choices.size; i++) {
            Choice choice = choices.get(i);

            Table choiceTable = new Table();
            choiceTable.setBackground(createTransparentBackground());

            Sprite sprite = choice.isChip ? getChipSprite(choice.type) : getWeaponSprite(choice.type);

            if (sprite != null) {
                Image frame = new Image(frameTexture);
                Image spriteImage = new Image(sprite);

                Table frameWithSprite = new Table();
                frameWithSprite.stack(frame, spriteImage).size(96, 96);

                choiceTable.add(frameWithSprite).pad(10);
            }

            String descriptionText = choice.isChip ? getChipName(choice.type) : getWeaponName(choice.type);
            if (choice.isUpgrade) {
                descriptionText += "\n+" + choice.bonus;
            }

            Label descriptionLabel = new Label(descriptionText, new Label.LabelStyle(customFont, Color.WHITE));
            choiceTable.add(descriptionLabel).pad(10).expandX().left();

            final Choice finalChoice = choice;
            choiceTable.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (finalChoice.isChip) {
                        if (finalChoice.isUpgrade) {
                            Chip chip = getChipByClass(player, getChipClass(finalChoice.type));
                            if (chip != null) {
                                setChipBonus(chip , player);
                            }
                        } else {
                            Gdx.app.postRunnable(() -> {
                                player.getChipsList().add(createChip(finalChoice.type, player));
                                Chip chip = getChipByClass(player, getChipClass(finalChoice.type));
                                setChipBonus(chip , player);
                            });
                        }
                    } else {
                        if (finalChoice.isUpgrade) {
                            Weapon weapon = getWeaponByClass(player, getWeaponClass(finalChoice.type));
                            if (weapon != null) {
                                setWeaponBonus(finalChoice.bonus, weapon);
                            }
                        } else {
                            Gdx.app.postRunnable(() -> {
                                player.getWeaponsList().add(createWeapon(finalChoice.type, world, player));
                            });
                        }
                    }
                    closePopup();
                }
            });

            table.add(choiceTable).width(400).pad(10);
            table.row();
        }
    }

    private Drawable createTransparentBackground() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(new Color(0.2f, 0.2f, 0.2f, 0.7f));
        pixmap.fill();
        Drawable background = new Image(new Texture(pixmap)).getDrawable();
        pixmap.dispose();
        return background;
    }

    private Sprite getWeaponSprite(int type) {
        return switch (type) {
            case 0 -> new Sprite(new Texture("Weapons/katana.png"));
            case 1 -> new Sprite(new Texture("Weapons/revolver.png"));
            case 2 -> new Sprite(new Texture("Weapons/sniper.png"));
            case 3 -> new Sprite(new Texture("Weapons/thermalkatana.png"));
            default -> new Sprite(new Texture("Weapons/katana.png"));
        };
    }

    private Sprite getChipSprite(int type) {
        return switch (type) {
            case 0 -> new Sprite(new Texture("Chips/goldchip.png"));
            case 1 -> new Sprite(new Texture("Chips/healthchip.png"));
            case 2 -> new Sprite(new Texture("Chips/damagechip.png"));
            case 3 -> new Sprite(new Texture("Chips/xpchip.png"));
            case 4 -> new Sprite(new Texture("Chips/projectilechip.png"));
            case 5 -> new Sprite(new Texture("Chips/attackspeedchip.png"));
            default -> new Sprite(new Texture("Chips/goldchip.png"));
        };
    }

    private Array<Choice> generateChoices(Player player) {
        Array<Choice> choices = new Array<>();
        Array<Integer> usedWeaponTypes = new Array<>();
        Array<Integer> usedChipTypes = new Array<>();
        Random random = new Random();

        boolean hasMaxWeapons = player.getWeaponsList().size() >= player.getMaxWeapons();
        boolean hasMaxChips = player.getChipsList().size() >= player.getMaxChips();

        for (int i = 0; i < 3; i++) {
            Choice choice = new Choice();

            boolean shouldBeChip = random.nextBoolean();

            if (shouldBeChip) {
                if (!generateChipChoice(player, choice, usedChipTypes, hasMaxChips, random)) {
                    if (!generateWeaponChoices(player, choice, usedWeaponTypes, hasMaxWeapons, random)) {
                        break;
                    }
                }
            } else {
                if (!generateWeaponChoices(player, choice, usedWeaponTypes, hasMaxWeapons, random)) {
                    if (!generateChipChoice(player, choice, usedChipTypes, hasMaxChips, random)) {
                        break;
                    }
                }
            }

            choices.add(choice);
        }

        return choices;
    }

    private boolean generateWeaponChoices(Player player, Choice choice, Array<Integer> usedTypes, boolean hasMax, Random random) {
        Array<Integer> ownedTypes = getOwnedWeaponTypes(player);
        Array<Integer> unownedTypes = getUnownedWeaponTypes(player);

        Array<Integer> availableOwned = filterUsed(ownedTypes, usedTypes);
        Array<Integer> availableUnowned = filterUsed(unownedTypes, usedTypes);

        if (hasMax) {
            if (availableOwned.size > 0) {
                int type = availableOwned.get(random.nextInt(availableOwned.size));
                choice.type = type;
                choice.isUpgrade = true;
                choice.isChip = false;
                choice.bonus = randomWeaponBonus(getWeaponCategory(type));
                usedTypes.add(type);
                return true;
            }
        } else {
            boolean canUpgrade = availableOwned.size > 0;
            boolean canAddNew = availableUnowned.size > 0;

            if (!canUpgrade && !canAddNew) {
                return false;
            }

            boolean shouldUpgrade = canUpgrade && (!canAddNew || random.nextBoolean());

            if (shouldUpgrade) {
                int type = availableOwned.get(random.nextInt(availableOwned.size));
                choice.type = type;
                choice.isUpgrade = true;
                choice.isChip = false;
                choice.bonus = randomWeaponBonus(getWeaponCategory(type));
                usedTypes.add(type);
            } else {
                int type = availableUnowned.get(random.nextInt(availableUnowned.size));
                choice.type = type;
                choice.isUpgrade = false;
                choice.isChip = false;
                usedTypes.add(type);
            }
            return true;
        }

        return false;
    }

    private boolean generateChipChoice(Player player, Choice choice, Array<Integer> usedTypes, boolean hasMax, Random random) {
        Array<Integer> ownedTypes = getOwnedChipTypes(player);
        Array<Integer> unownedTypes = getUnownedChipTypes(player);

        Array<Integer> availableOwned = filterUsed(ownedTypes, usedTypes);
        Array<Integer> availableUnowned = filterUsed(unownedTypes, usedTypes);

        if (hasMax) {
            if (availableOwned.size > 0) {
                int type = availableOwned.get(random.nextInt(availableOwned.size));
                choice.type = type;
                choice.isUpgrade = true;
                choice.isChip = true;
                choice.bonus = randomChipBonus(type);
                usedTypes.add(type);
                return true;
            }
        } else {
            boolean canUpgrade = availableOwned.size > 0;
            boolean canAddNew = availableUnowned.size > 0;

            if (!canUpgrade && !canAddNew) {
                return false;
            }

            boolean shouldUpgrade = canUpgrade && (!canAddNew || random.nextBoolean());

            if (shouldUpgrade) {
                int type = availableOwned.get(random.nextInt(availableOwned.size));
                choice.type = type;
                choice.isUpgrade = true;
                choice.isChip = true;
                choice.bonus = randomChipBonus(type);
                usedTypes.add(type);
            } else {
                int type = availableUnowned.get(random.nextInt(availableUnowned.size));
                choice.type = type;
                choice.isUpgrade = false;
                choice.isChip = true;
                usedTypes.add(type);
            }
            return true;
        }

        return false;
    }

    private Array<Integer> filterUsed(Array<Integer> types, Array<Integer> usedTypes) {
        Array<Integer> filtered = new Array<>();
        for (Integer type : types) {
            if (!usedTypes.contains(type, false)) {
                filtered.add(type);
            }
        }
        return filtered;
    }

    private Array<Integer> getOwnedWeaponTypes(Player player) {
        Array<Integer> types = new Array<>();
        for (Weapon weapon : player.getWeaponsList()) {
            if (weapon instanceof Katana) types.add(0);
            else if (weapon instanceof Revolver) types.add(1);
            else if (weapon instanceof Sniper) types.add(2);
            else if (weapon instanceof ThermalKatana) types.add(3);
        }
        return types;
    }

    private Array<Integer> getUnownedWeaponTypes(Player player) {
        Array<Integer> allTypes = new Array<>(new Integer[]{0, 1, 2, 3});
        Array<Integer> owned = getOwnedWeaponTypes(player);
        for (Integer type : owned) {
            allTypes.removeValue(type, false);
        }
        return allTypes;
    }

    private Array<Integer> getOwnedChipTypes(Player player) {
        Array<Integer> types = new Array<>();
        for (Chip chip : player.getChipsList()) {
            if (chip instanceof GoldChip) types.add(0);
            else if (chip instanceof HealthChip) types.add(1);
            else if (chip instanceof DamageChip) types.add(2);
            else if (chip instanceof ExperienceChip) types.add(3);
            else if (chip instanceof ProjectileChip) types.add(4);
            else if (chip instanceof AttackSpeedChip) types.add(5);
        }
        return types;
    }

    private Array<Integer> getUnownedChipTypes(Player player) {
        Array<Integer> allTypes = new Array<>(new Integer[]{0, 1, 2, 3, 4, 5});
        Array<Integer> owned = getOwnedChipTypes(player);
        for (Integer type : owned) {
            allTypes.removeValue(type, false);
        }
        return allTypes;
    }

    private static class Choice {
        int type;
        boolean isUpgrade;
        boolean isChip;
        String bonus;
    }

    private String getWeaponName(int type) {
        return switch (type) {
            case 0 -> "Katana";
            case 1 -> "Revolver";
            case 2 -> "Sniper";
            case 3 -> "ThermalKatana";
            default -> "Katana";
        };
    }

    private String getChipName(int type) {
        return switch (type) {
            case 0 -> "Gold Chip";
            case 1 -> "Health Chip";
            case 2 -> "Damage Chip";
            case 3 -> "Experience Chip";
            case 4 -> "Projectile Chip";
            case 5 -> "Attack speed Chip";
            default -> "Gold Chip";
        };
    }

    private Weapon createWeapon(int type, World world, Player player) {
        return switch (type) {
            case 0 -> new Katana(player, world);
            case 1 -> new Revolver(player, world);
            case 2 -> new Sniper(player, world);
            case 3 -> new ThermalKatana(player, world);
            default -> new Katana(player, world);
        };
    }

    private Chip createChip(int type, Player player) {
        return switch (type) {
            case 0 -> new GoldChip();
            case 1 -> new HealthChip();
            case 2 -> new DamageChip();
            case 3 -> new ExperienceChip();
            case 4 -> new ProjectileChip();
            case 5 -> new AttackSpeedChip();
            default -> new GoldChip();
        };
    }

    private String randomWeaponBonus(String weaponType){
        int random = (int) (Math.random() * 4);

        if (weaponType.equals("Melee")){
            return switch (random) {
                case 0 -> "Damage";
                case 1 -> "Attack speed";
                case 2 -> "Projectile count";
                case 3 -> "Size";
                default -> null;
            };
        }

        if (weaponType.equals("Ranged")){
            return switch (random) {
                case 0 -> "Damage";
                case 1 -> "Attack speed";
                case 2 -> "Projectile count";
                case 3 -> "Range";
                default -> null;
            };
        }

        return null;
    }

    private String randomChipBonus(int type) {
        return switch (type) {
            case 0 -> "Gold";
            case 1 -> "Health";
            case 2 -> "Damage";
            case 3 -> "Experience";
            case 4 -> "Projectile count";
            case 5 -> "Attack speed";
            default -> null;
        };
    }

    private String getWeaponCategory(int type) {
        return switch (type) {
            case 0 -> "Melee";
            case 1 -> "Ranged";
            case 2 -> "Ranged";
            case 3 -> "Melee";
            default -> "Melee";
        };
    }

    private Class<? extends Weapon> getWeaponClass(int type) {
        return switch (type) {
            case 0 -> Katana.class;
            case 1 -> Revolver.class;
            case 2 -> Sniper.class;
            case 3 -> ThermalKatana.class;
            default -> Katana.class;
        };
    }

    private Class<? extends Chip> getChipClass(int type) {
        return switch (type) {
            case 0 -> GoldChip.class;
            case 1 -> HealthChip.class;
            case 2 -> DamageChip.class;
            case 3 -> ExperienceChip.class;
            case 4 -> ProjectileChip.class;
            case 5 -> AttackSpeedChip.class;
            default -> GoldChip.class;
        };
    }

    private Weapon getWeaponByClass(Player player, Class<? extends Weapon> weaponClass) {
        for (Weapon weapon : player.getWeaponsList()) {
            if (weapon.getClass().equals(weaponClass)) {
                return weapon;
            }
        }
        return null;
    }

    private Chip getChipByClass(Player player, Class<? extends Chip> chipClass) {
        for (Chip chip : player.getChipsList()) {
            if (chip.getClass().equals(chipClass)) {
                return chip;
            }
        }
        return null;
    }

    private void setWeaponBonus(String bonus, Weapon weapon){
        switch (bonus) {
            case "Damage" -> weapon.setDamage(weapon.getAttackDamage() + 1.2f);
            case "Attack speed" -> weapon.setAttackSpeed(weapon.getAttackSpeed() * 1.2f);
            case "Projectile count" -> weapon.setProjectileCount(weapon.getProjectileCount() + 1);
            case "Range" -> ((Ranged) weapon).setRange(((Ranged) weapon).getRange() + 50f);
            case "Size" -> ((Melee) weapon).setSize(((Melee) weapon).getSize() + 1);
        }
    }

    private void setChipBonus(Chip chip, Player player) {
        chip.boost(player);
    }

    public void render(float delta) {
        if (isActive) {
            InputManager.updateCursorPosition(delta, cursorPosition ,stage);
            stage.act(delta);
            stage.draw();
        }
        settingsMenu.render(delta);
    }

    public void closePopup() {
        isActive = false;
        stage.clear();
    }

    public void showSettings() {
        settingsMenu.show();
        Gdx.input.setInputProcessor(settingsMenu.getStage());
    }

    public void hideSettings() {
        settingsMenu.hide();
        Gdx.input.setInputProcessor(null);
    }

    public boolean isSettingsVisible() {
        return settingsMenu.isVisible();
    }

    public void toggleSettings() {
        if (settingsMenu.isVisible()) {
            hideSettings();
        } else {
            showSettings();
        }
    }

    public boolean isActive() {
        return isActive || settingsMenu.isVisible();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        if (settingsMenu != null) {
            settingsMenu.resize(width, height);
        }
    }

    public void dispose() {
        if (stage != null) {
            stage.dispose();
        }
        if (skin != null) {
            skin.dispose();
        }
        if (frameTexture != null) {
            frameTexture.dispose();
        }
        if (customFont != null) {
            customFont.dispose();
        }
        if (settingsMenu != null) {
            settingsMenu.dispose();
        }
    }
}
