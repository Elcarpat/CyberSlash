package io.github.stg17.cyberslash;

import com.badlogic.gdx.ai.pfa.Heuristic;

public class ManhattanHeuristic implements Heuristic<TileNode> {
    @Override
    public float estimate(TileNode node, TileNode endNode) {
        int dx = Math.abs(node.getX() - endNode.getX());
        int dy = Math.abs(node.getY() - endNode.getY());
        return dx + dy;
    }
}

