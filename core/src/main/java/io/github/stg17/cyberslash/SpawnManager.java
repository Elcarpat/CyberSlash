package io.github.stg17.cyberslash;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;

import java.util.List;

public class SpawnManager {
    private final World world;
    private final Map map;
    private TileGraph tileGraph;
    private float spawnTime = 0f;
    private float upgradeSpawnTimer = 0f;
    private float upgradeMonsterSpawnTimer = 0f;
    private float upgradeDifficultyTimer = 0f;
    private final float[] bossSpawnTimes;
    private int nextBossIndex = 0;
    private float spawnInterval = 1f;

    public SpawnManager(World world, Map map, float[] bossSpawnTimes) {
        this.world = world;
        this.map = map;
        this.bossSpawnTimes = bossSpawnTimes;
    }

    public void setTileGraph(TileGraph tileGraph) {
        this.tileGraph = tileGraph;
    }

    public void update(float delta, OrthographicCamera camera, Player player, List<Monster> monsters, int maxMonsters) {
        // Upgrade spawn rate
        upgradeSpawnTimer += delta;
        if (upgradeSpawnTimer >= 30f) {
            spawnInterval *= 0.9f;
            upgradeSpawnTimer = 0f;
        }

        // Upgrade monster stats
        upgradeMonsterSpawnTimer += delta;
        if (upgradeMonsterSpawnTimer >= 60f) {
            for (Monster monster : monsters) {
                monster.upgradeStats();
            }
            upgradeMonsterSpawnTimer = 0f;
        }

        // Upgrade difficulty
        upgradeDifficultyTimer += delta;
        if (upgradeDifficultyTimer >= 300f) {
            for (Monster monster : monsters) {
                monster.upgradeDifficulty();
            }
        }

        // Regular spawn
        spawnTime += delta;
        if (spawnTime >= spawnInterval && monsters.size() < maxMonsters) {
            spawnRobot(camera, player, monsters);
            spawnTime = 0f;
        }
    }

    public void checkBossSpawn(float timer, OrthographicCamera camera, Player player, List<Monster> monsters) {
        if (nextBossIndex < bossSpawnTimes.length && timer >= bossSpawnTimes[nextBossIndex]) {
            spawnBoss(camera, player, monsters);
            nextBossIndex++;
        }
    }

    private void spawnRobot(OrthographicCamera camera, Player player, List<Monster> monsters) {
        Robot newRobot = new Robot();
        Vector2 spawnPosition = findValidSpawnPosition(camera, player);

        if (spawnPosition != null) {
            newRobot.setPosition(spawnPosition);
            newRobot.createBody(world);

            if (tileGraph != null) {
                newRobot.setTileGraph(tileGraph);
            }

            monsters.add(newRobot);
        }
    }

    private void spawnBoss(OrthographicCamera camera, Player player, List<Monster> monsters) {
        Mecha newMecha = new Mecha();
        Vector2 spawnPosition = findValidSpawnPosition(camera, player);

        if (spawnPosition != null) {
            newMecha.setPosition(spawnPosition);
            newMecha.createBody(world);

            if (tileGraph != null) {
                newMecha.setTileGraph(tileGraph);
            }

            monsters.add(newMecha);
        }
    }

    private Vector2 findValidSpawnPosition(OrthographicCamera camera, Player player) {
        float halfWidth = camera.viewportWidth * camera.zoom * 0.5f;
        float halfHeight = camera.viewportHeight * camera.zoom * 0.5f;
        float minX = camera.position.x - halfWidth;
        float maxX = camera.position.x + halfWidth;
        float minY = camera.position.y - halfHeight;
        float maxY = camera.position.y + halfHeight;

        int maxAttempts = 10;
        for (int i = 0; i < maxAttempts; i++) {
            float x = minX + (float) Math.random() * (maxX - minX);
            float y = minY + (float) Math.random() * (maxY - minY);
            Vector2 position = new Vector2(x, y);

            if (isPositionOnGround(position)) {
                return position;
            }
        }
        return null;
    }

    private boolean isPositionOnGround(Vector2 pos) {
        if (pos == null || map == null) return false;

        TiledMapTileLayer groundLayer = (TiledMapTileLayer) map.getMap().getLayers().get("Ground");
        if (groundLayer == null) return false;

        float tileWidth = groundLayer.getTileWidth();
        float tileHeight = groundLayer.getTileHeight();
        float radius = 16f;

        Vector2[] pointsToCheck = {
            pos,
            new Vector2(pos.x - radius, pos.y - radius),
            new Vector2(pos.x + radius, pos.y - radius),
            new Vector2(pos.x - radius, pos.y + radius),
            new Vector2(pos.x + radius, pos.y + radius)
        };

        for (Vector2 point : pointsToCheck) {
            int cellX = (int) (point.x / tileWidth);
            int cellY = (int) (point.y / tileHeight);

            TiledMapTileLayer.Cell cell = groundLayer.getCell(cellX, cellY);
            if (cell == null || cell.getTile() == null) return false;
        }
        return true;
    }

    public void reset() {
        spawnTime = 0f;
        upgradeSpawnTimer = 0f;
        upgradeMonsterSpawnTimer = 0f;
        upgradeDifficultyTimer = 0f;
        nextBossIndex = 0;
        spawnInterval = 1f;
    }
}

