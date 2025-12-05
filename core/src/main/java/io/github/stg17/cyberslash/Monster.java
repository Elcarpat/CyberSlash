package io.github.stg17.cyberslash;

import com.badlogic.gdx.ai.pfa.GraphPath;
import com.badlogic.gdx.math.Vector2;

public abstract class Monster extends Character{
    private float damage;
    private float baseDamage;
    private float baseMoveSpeed;
    private TileGraph tileGraph;
    private IA_Mob<TileNode> pathFinder;
    private GraphPath<TileNode> path;
    private int currentPathIndex;
    private float pathUpdateTimer;
    private static final float PATH_UPDATE_INTERVAL = 1.0f;
    private static final float NODE_PROXIMITY_DISTANCE = 16f;

    public Monster(Vector2 position, float width, float height, float baseHp, float hp, float maxHp, float damage, float speed, int level) {
        super(new Vector2(100, 100), width, height, baseHp, hp, maxHp, speed, level);
        this.damage = damage;
        this.baseDamage = damage;
        this.baseMoveSpeed = speed;
        this.currentPathIndex = 0;
        this.pathUpdateTimer = 0f;
    }

    public float getDamage() {
        return damage;
    }

    public float getBaseDamage() {
        return baseDamage;
    }

    public void setBaseDamage(float baseDamage) {
        this.baseDamage = baseDamage;
    }

    public float getBaseMoveSpeed() {
        return baseMoveSpeed;
    }

    public void setBaseMoveSpeed(float baseMoveSpeed) {
        this.baseMoveSpeed = baseMoveSpeed;
    }

    public void setTileGraph(TileGraph tileGraph) {
        this.tileGraph = tileGraph;
        this.pathFinder = new IA_Mob<>(tileGraph);
        this.path = new com.badlogic.gdx.ai.pfa.DefaultGraphPath<>();
    }

    public void goToPlayer(Character player) {
        if (tileGraph == null || pathFinder == null) {
            return;
        }

        float monsterCenterX = getPosition().x + getWidth() / 2;
        float monsterCenterY = getPosition().y + getHeight() / 2;
        float playerCenterX = player.getPosition().x + player.getWidth() / 2;
        float playerCenterY = player.getPosition().y + player.getHeight() / 2;

        TileNode startNode = tileGraph.getNodeAtWorldPosition(monsterCenterX, monsterCenterY);
        TileNode endNode = tileGraph.getNodeAtWorldPosition(playerCenterX, playerCenterY);

        if (startNode == null || endNode == null) {
            return;
        }

        if (!startNode.equals(endNode)) {
            path.clear();
            pathFinder.searchNodePath(startNode, endNode, new ManhattanHeuristic(), path);
            currentPathIndex = 0;
        }
    }

    public void followPath() {
        if (path == null || path.getCount() == 0 || tileGraph == null) {
            return;
        }

        if (currentPathIndex >= path.getCount()) {
            return;
        }

        TileNode targetNode = path.get(currentPathIndex);
        Vector2 targetPosition = targetNode.getWorldPosition(
            tileGraph.getTileWidth(),
            tileGraph.getTileHeight()
        );

        Vector2 currentPos = new Vector2(
            getPosition().x + getWidth() / 2,
            getPosition().y + getHeight() / 2
        );

        Vector2 direction = targetPosition.sub(currentPos);
        float distance = direction.len();

        if (distance < NODE_PROXIMITY_DISTANCE) {
            currentPathIndex++;
            if (currentPathIndex < path.getCount()) {
                targetNode = path.get(currentPathIndex);
                targetPosition = targetNode.getWorldPosition(
                    tileGraph.getTileWidth(),
                    tileGraph.getTileHeight()
                );
                currentPos = new Vector2(
                    getPosition().x + getWidth() / 2,
                    getPosition().y + getHeight() / 2
                );
                direction = targetPosition.sub(currentPos);
            } else {
                return;
            }
        }

        direction.nor();
        move(direction);
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        pathUpdateTimer += deltaTime;
    }

    public void updatePathfinding(float deltaTime, Character player) {
        if (tileGraph == null) {
            return;
        }

        pathUpdateTimer += deltaTime;

        if (pathUpdateTimer >= PATH_UPDATE_INTERVAL) {
            goToPlayer(player);
            pathUpdateTimer = 0f;
        }

        if (path != null && path.getCount() > 0) {
            followPath();
        }
    }

    public GraphPath<TileNode> getPath() {
        return path;
    }

    public boolean hasPath() {
        return path != null && path.getCount() > 0;
    }

    public void upgradeStats() {
        float newBaseHp = this.getBaseHp() * 1.1f;
        this.setHp(newBaseHp);

        float newBaseDamage = this.baseDamage * 1.05f;
        this.damage = newBaseDamage;

        float newBaseMoveSpeed = this.baseMoveSpeed * 1.02f;
        this.setMoveSpeed(newBaseMoveSpeed);
    }

    public void upgradeDifficulty() {
        float newBaseHp = this.getBaseHp() * 1.2f;
        this.setHp(newBaseHp);

        float newBaseDamage = this.baseDamage * 1.2f;
        this.damage = newBaseDamage;

        float newBaseMoveSpeed = this.baseMoveSpeed * 1.05f;
        this.setMoveSpeed(newBaseMoveSpeed);
    }
}
