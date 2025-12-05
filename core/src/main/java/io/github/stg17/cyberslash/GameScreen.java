package io.github.stg17.cyberslash;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;

import java.util.ArrayList;
import java.util.List;

public class GameScreen implements Screen {
    private final Game game;
    private Player player;
    private CharacterType characterType;
    private Robot robot;
    private Array<Item> items;
    private Chest chest;
    private Array<Chest> chests;
    private Gold gold;
    private Array<Gold> golds;
    private Xp xp;
    private Array<Xp> xps;
    private List<Monster> monsters;
    private InputManager inputManager;
    private OrthographicCamera camera;
    private OrthogonalTiledMapRenderer renderer;
    private World world;
    private Box2DDebugRenderer debugRenderer;
    private Map map;
    private HUD hud;
    private float timer = 0f;
    private float finishTime = 600f;
    private boolean gameStarted = false;
    private float startDelay = 0.5f;
    private PopupManager popupManager;
    private float monsterDamageTimer = 0f;
    private TileGraph tileGraph;
    private ContactManager contactManager;
    private SpawnManager spawnManager;

    public GameScreen(Game game, CharacterType characterType, float finishTime) {
        this.game = game;
        this.characterType = characterType;
        this.finishTime = finishTime;
    }

    @Override
    public void show() {
        gameStarted = false;
        world = new World(new Vector2(0, 0), true);
        items = new Array<Item>();
        chests = new Array<Chest>();
        golds = new Array<Gold>();
        xps = new Array<Xp>();

        // Initialiser les managers
        contactManager = new ContactManager();
        spawnManager = new SpawnManager(world, null, new float[]{ 240f, 540f, 840f });

        Gdx.graphics.setSystemCursor(Cursor.SystemCursor.None);

        switch (characterType) {
            case AGA:
                player = new Aga(world);
                break;
            case OGO:
                player = new Ogo(world);
                break;
            case SPARK:
                player = new Spark(world);
                break;
            default:
                player = new Aga(world);
                break;
        }

        robot = new Robot();
        this.hud = new HUD(player, finishTime);

        chests.add(new Chest(new Vector2(3700, 400), hud));
        chests.add(new Chest(new Vector2(3700, 360), hud));
        chests.add(new Chest(new Vector2(3700, 320), hud));
        chests.add(new Chest(new Vector2(3700, 280), hud));

        chests.add(new Chest(new Vector2(3700, 200), hud));
        chests.add(new Chest(new Vector2(3700, 160), hud));
        chests.add(new Chest(new Vector2(3700, 120), hud));
        chests.add(new Chest(new Vector2(3700, 80), hud));

        monsters = new ArrayList<>();
        inputManager = new InputManager();
        camera = new OrthographicCamera();
        debugRenderer = new Box2DDebugRenderer();
        popupManager = new PopupManager();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        debugRenderer = new Box2DDebugRenderer();
        this.map = new Map();
        this.renderer = map.setupMap();

        this.tileGraph = new TileGraph(map.getMap());

        spawnRandomItems();

        map.createBody(world, "Walls", "soft");
        map.createBody(world, "Border", "solid");

        player.createBody(world);
        for (Monster monster : monsters) {
            if (monster instanceof Robot) {
                Robot robot = (Robot) monster;
                robot.createBody(world);
            }
        }

        for (int i = 0; i < items.size; i++) {
            items.get(i).createBody(world);
        }

        for (int i = 0; i < chests.size; i++) {
            chests.get(i).createBody(world);
        }

        for (int i = 0; i < golds.size; i++) {
            golds.get(i).createBody(world);
        }

        for (int i = 0; i < xps.size; i++) {
            xps.get(i).createBody(world);
        }

        player.setLevelUpListener(newLevel -> popupManager.showLevelUp(player, world));

        // Configurer le ContactManager
        contactManager.setPlayer(player);
        world.setContactListener(contactManager);

        // Configurer le SpawnManager
        spawnManager = new SpawnManager(world, map, new float[]{ 240f, 540f, 840f });
        spawnManager.setTileGraph(tileGraph);


        InputManager.setInputProcessor(null);
    }

    private void spawnRandomItems() {
        java.util.Random random = new java.util.Random();

        float minX = 100f;
        float maxX = 3600f;
        float minY = 100f;
        float maxY = 3600f;

        float itemHalfSize = 16f;

        int chestCount = random.nextInt(50) + 15;
        int maxAttemptsPerChest = 10;

        for (int i = 0; i < chestCount; i++) {
            boolean spawned = false;

            for (int attempt = 0; attempt < maxAttemptsPerChest && !spawned; attempt++) {
                float x = minX + random.nextFloat() * (maxX - minX);
                float y = minY + random.nextFloat() * (maxY - minY);

                if (tileGraph != null && tileGraph.isWorldAreaWalkable(x, y, itemHalfSize, itemHalfSize)) {
                    Chest mainChest = new Chest(new Vector2(x, y), hud);
                    chests.add(mainChest);
                    spawned = true;

                    if (random.nextFloat() < 0.2f) {
                        float offsetX = (random.nextBoolean() ? 1 : -1) * 40f;
                        float neighborX = x + offsetX;
                        float neighborY = y;

                        if (tileGraph.isWorldAreaWalkable(neighborX, neighborY, itemHalfSize, itemHalfSize)) {
                            chests.add(new Chest(new Vector2(neighborX, neighborY), hud));
                        }
                    }
                }
            }
        }

        int maxAttemptsPerItem = 10;

        int goldCount = random.nextInt(10);
        for (int i = 0; i < goldCount; i++) {
            boolean spawned = false;

            for (int attempt = 0; attempt < maxAttemptsPerItem && !spawned; attempt++) {
                float x = minX + random.nextFloat() * (maxX - minX);
                float y = minY + random.nextFloat() * (maxY - minY);

                if (tileGraph != null && tileGraph.isWorldAreaWalkable(x, y, itemHalfSize, itemHalfSize)) {
                    Gold goldItem = new Gold(new Vector2(x, y));
                    golds.add(goldItem);
                    spawned = true;
                }
            }
        }

        int xpCount = random.nextInt(20);
        for (int i = 0; i < xpCount; i++) {
            boolean spawned = false;

            for (int attempt = 0; attempt < maxAttemptsPerItem && !spawned; attempt++) {
                float x = minX + random.nextFloat() * (maxX - minX);
                float y = minY + random.nextFloat() * (maxY - minY);

                if (tileGraph != null && tileGraph.isWorldAreaWalkable(x, y, itemHalfSize, itemHalfSize)) {
                    Xp xpItem = new Xp(new Vector2(x, y));
                    xps.add(xpItem);
                    spawned = true;
                }
            }
        }
    }




    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        World.setVelocityThreshold(Float.MAX_VALUE);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            popupManager.toggleSettings();
        }

        if (!popupManager.isActive()) {
            Vector2 movement = InputManager.getMovementDirection();
            player.move(movement);


            // Gérer le spawn des monstres
            spawnManager.update(delta, camera, player, monsters, 100);

            player.update(delta);
            for (int i = 0; i < monsters.size(); i++) {
                Monster monster = monsters.get(i);
                if (monster instanceof Robot && tileGraph != null) {
                    ((Robot) monster).updateWithPathfinding(delta, player);
                } else if (monster instanceof Mecha && tileGraph != null) {
                    ((Mecha) monster).updateWithPathfinding(delta, player);
                } else {
                    monster.update(delta);
                }
            }

            world.step(1 / 60f, 6, 2);

            InputManager.useItem(player, chests, items);

            // Nettoyer les corps à supprimer
            for (int i = 0; i < contactManager.getBodiesToRemove().size; i++) {
                world.destroyBody(contactManager.getBodiesToRemove().get(i));
            }
            contactManager.clearBodiesToRemove();

            robot.update(delta);

            // Nettoyer les monstres à supprimer
            for (int i = 0; i < contactManager.getMonstersToRemove().size(); i++) {
                Monster monster = contactManager.getMonstersToRemove().get(i);
                if (monster.getBody() != null) {
                    world.destroyBody(monster.getBody());
                }
                monsters.remove(monster);
                monster.dispose();
            }
            contactManager.clearMonstersToRemove();
        }

        for (int i = 0; i < items.size; i++) {
            Item item = items.get(i);
            if (item instanceof Heal) {
                ((Heal) item).update(delta, player);
            }
        }

        hud.update(delta);

        camera.position.x = player.getPosition().x + player.getWidth() / 2;
        camera.position.y = player.getPosition().y + player.getHeight() / 2;
        camera.zoom = 0.5f;
        camera.update();

        renderer.setView((OrthographicCamera) camera);
        renderer.render();

        //debugRenderer.render(world, camera.combined);

        for (int i = 0; i < items.size; i++) {
            Item item = items.get(i);
            if (!item.isInInventory()) {
                item.render(camera);
            }
        }

        for (int i = 0; i < chests.size; i++) {
            chests.get(i).render(camera, player);
        }

        for (int i = 0; i < golds.size; i++) {
            golds.get(i).render(camera);
        }

        for (int i = 0; i < xps.size; i++) {
            xps.get(i).render(camera);
        }

        for (Monster monster : monsters) {
            if (monster instanceof Robot) {
                Robot robot = (Robot) monster;
                robot.render(camera);
            }
            if (monster instanceof Mecha){
                Mecha mecha = (Mecha) monster;
                mecha.render(camera);
            }
        }

        // Utilisation du polymorphisme pour le rendu
        player.render(camera, monsters);

        for (int i = chests.size - 1; i >= 0; i--) {
            Chest chest = chests.get(i);
            if (chest.isOpen()) {
                chest.dispose();
                chests.removeIndex(i);
            }
        }

        hud.stage.draw();
        hud.updateTimer(timer);


        if (Gdx.input.isKeyJustPressed(Input.Keys.F)) {
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
        }
//        debugRenderer.render(world, camera.combined);

        monsterDamageTimer += delta;
        float damageInterval = 1f;
        if (monsterDamageTimer >= damageInterval) {
            for (int i = 0; i < monsters.size(); i++) {
                Monster monster = monsters.get(i);
                if (isCollidingWith(player, monster)) {
                    player.takeDamage(monster.getDamage());
                }
            }
            monsterDamageTimer = 0f;
        }

        if (!popupManager.isActive()) {
            if (!gameStarted) {
                startDelay -= delta;
                if (startDelay <= 0) {
                    gameStarted = true;
                }
            } else {
                timer += delta;
            }
        }

        spawnManager.checkBossSpawn(timer, camera, player, monsters);

        float finishTime = this.finishTime;
        if ((timer >= finishTime || player.getHp() <= 0) && !popupManager.isActive()) {
            popupManager.showFinishPopup(game, timer);
            timer = 0f;
        }

        if (!popupManager.isActive()) {
            InputManager.setInputProcessor(null);
        }

        popupManager.render(delta);
    }

    private boolean isCollidingWith(Character character1, Character character2) {
        if (character1.getBody() == null || character2.getBody() == null) return false;

        Array<Contact> contacts = world.getContactList();
        for (int i = 0; i < contacts.size; i++) {
            Contact contact = contacts.get(i);
            Body bodyA = contact.getFixtureA().getBody();
            Body bodyB = contact.getFixtureB().getBody();

            if (!contact.isTouching()) continue;

            Object userDataA = bodyA.getUserData();
            Object userDataB = bodyB.getUserData();

            if ((userDataA == character1 && userDataB == character2) ||
                (userDataA == character2 && userDataB == character1)) {
                return true;
            }
        }
        return false;
    }



    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        hud.stage.getViewport().update(width, height, true);
        popupManager.resize(width, height);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        if (player != null && player.getSprite() != null && player.getSprite().getTexture() != null) {
            player.dispose();
        }

        if (robot != null && robot.getSprite() != null && robot.getSprite().getTexture() != null) {
            robot.getSprite().getTexture().dispose();
        }

        for (int i = 0; i < items.size; i++) {
            items.get(i).dispose();
        }

        for (int i = 0; i < chests.size; i++) {
            chests.get(i).dispose();
        }

        for (int i = 0; i < golds.size; i++) {
            golds.get(i).dispose();
        }

        for (int i = 0; i < xps.size; i++) {
            xps.get(i).dispose();
        }

        if (renderer != null) {
            renderer.dispose();
        }

        if (world != null) {
            world.dispose();
        }

        if (hud != null) {
            hud.dispose();
        }

        if (popupManager != null) {
            popupManager.dispose();
        }
    }
}
