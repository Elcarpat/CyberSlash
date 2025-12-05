package io.github.stg17.cyberslash;

import com.badlogic.gdx.ai.pfa.Connection;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TileNode {
    private final int x;
    private final int y;
    private final int index;
    private final Array<Connection<TileNode>> connections;

    public TileNode(int x, int y, int index) {
        this.x = x;
        this.y = y;
        this.index = index;
        this.connections = new Array<>();
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getIndex() {
        return index;
    }

    public Array<Connection<TileNode>> getConnections() {
        return connections;
    }

    public Vector2 getWorldPosition(float tileWidth, float tileHeight) {
        return new Vector2((x + 0.5f) * tileWidth, (y + 0.5f) * tileHeight);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        TileNode other = (TileNode) obj;
        return x == other.x && y == other.y;
    }

    @Override
    public int hashCode() {
        return 31 * x + y;
    }

    @Override
    public String toString() {
        return "TileNode(" + x + ", " + y + ")";
    }
}

