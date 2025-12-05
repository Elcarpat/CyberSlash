package io.github.stg17.cyberslash;

import com.badlogic.gdx.ai.pfa.Connection;
import com.badlogic.gdx.ai.pfa.DefaultConnection;
import com.badlogic.gdx.ai.pfa.indexed.IndexedGraph;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.utils.Array;

public class TileGraph implements IndexedGraph<TileNode> {
    private Array<TileNode> nodes;
    private TiledMapTileLayer groundLayer;
    private TiledMapTileLayer wallLayer;
    private int mapWidth;
    private int mapHeight;

    public TileGraph(TiledMap map) {
        this.groundLayer = (TiledMapTileLayer) map.getLayers().get("Ground");
        this.wallLayer = (TiledMapTileLayer) map.getLayers().get("Walls");

        if (groundLayer == null) {
            throw new IllegalStateException("Ground layer not found in map");
        }

        this.mapWidth = groundLayer.getWidth();
        this.mapHeight = groundLayer.getHeight();
        this.nodes = new Array<>();

        buildGraph();
    }

    private void buildGraph() {
        for (int y = 0; y < mapHeight; y++) {
            for (int x = 0; x < mapWidth; x++) {
                if (isWalkable(x, y)) {
                    TileNode node = new TileNode(x, y, nodes.size);
                    nodes.add(node);
                }
            }
        }

        int[][] directions = {
            {0, 1}, {1, 0}, {0, -1}, {-1, 0},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
        };

        for (int i = 0; i < nodes.size; i++) {
            TileNode node = nodes.get(i);

            for (int d = 0; d < directions.length; d++) {
                int[] dir = directions[d];
                int nx = node.getX() + dir[0];
                int ny = node.getY() + dir[1];

                if (isWalkable(nx, ny)) {
                    TileNode neighbor = getNodeAt(nx, ny);
                    if (neighbor != null) {
                        float cost = (dir[0] != 0 && dir[1] != 0) ? 1.414f : 1.0f;
                        node.getConnections().add(new DefaultConnection<>(node, neighbor) {
                            @Override
                            public float getCost() {
                                return cost;
                            }
                        });
                    }
                }
            }
        }
    }

    private boolean isWalkable(int x, int y) {
        if (x < 0 || y < 0 || x >= mapWidth || y >= mapHeight) {
            return false;
        }

        TiledMapTileLayer.Cell groundCell = groundLayer.getCell(x, y);
        if (groundCell == null || groundCell.getTile() == null) {
            return false;
        }

        if (wallLayer != null) {
            TiledMapTileLayer.Cell wallCell = wallLayer.getCell(x, y);
            if (wallCell != null && wallCell.getTile() != null) {
                return false;
            }
        }

        return true;
    }

    public boolean isWorldAreaWalkable(float worldX, float worldY, float halfWidth, float halfHeight) {
        float left   = worldX - halfWidth;
        float right  = worldX + halfWidth;
        float bottom = worldY - halfHeight;
        float top    = worldY + halfHeight;

        int tileLeft   = (int) (left / groundLayer.getTileWidth());
        int tileRight  = (int) (right / groundLayer.getTileWidth());
        int tileBottom = (int) (bottom / groundLayer.getTileHeight());
        int tileTop    = (int) (top / groundLayer.getTileHeight());

        for (int ty = tileBottom; ty <= tileTop; ty++) {
            for (int tx = tileLeft; tx <= tileRight; tx++) {
                if (!isWalkable(tx, ty)) {
                    return false;
                }
            }
        }
        return true;
    }


    public TileNode getNodeAt(int x, int y) {
        for (int i = 0; i < nodes.size; i++) {
            TileNode node = nodes.get(i);
            if (node.getX() == x && node.getY() == y) {
                return node;
            }
        }
        return null;
    }

    public TileNode getNodeAtWorldPosition(float worldX, float worldY) {
        int tileX = (int) (worldX / groundLayer.getTileWidth());
        int tileY = (int) (worldY / groundLayer.getTileHeight());
        TileNode node = getNodeAt(tileX, tileY);

        if (node == null) {
            node = findNearestWalkableNode(tileX, tileY);
        }

        return node;
    }

    private TileNode findNearestWalkableNode(int centerX, int centerY) {
        int maxRadius = 5;

        for (int radius = 1; radius <= maxRadius; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    if (Math.abs(dx) == radius || Math.abs(dy) == radius) {
                        int checkX = centerX + dx;
                        int checkY = centerY + dy;
                        TileNode node = getNodeAt(checkX, checkY);
                        if (node != null) {
                            return node;
                        }
                    }
                }
            }
        }

        return null;
    }

    @Override
    public int getIndex(TileNode node) {
        return node.getIndex();
    }

    @Override
    public int getNodeCount() {
        return nodes.size;
    }

    @Override
    public Array<Connection<TileNode>> getConnections(TileNode fromNode) {
        return fromNode.getConnections();
    }

    public float getTileWidth() {
        return groundLayer.getTileWidth();
    }

    public float getTileHeight() {
        return groundLayer.getTileHeight();
    }
}

