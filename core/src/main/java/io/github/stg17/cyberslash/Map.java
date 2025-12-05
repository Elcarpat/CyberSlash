package io.github.stg17.cyberslash;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.physics.box2d.*;

import java.util.ArrayList;
import java.util.List;

public class Map {
    private TiledMap map;

    public OrthogonalTiledMapRenderer setupMap() {
        map = new TmxMapLoader().load("Map/Cyberslashmap.tmx");
        return new OrthogonalTiledMapRenderer(map);
    }

    public TiledMap getMap() {
        return map;
    }

    public void createBody(World world, String layerName, String value){
        if (map == null) throw new IllegalStateException("Map not loaded. Call setupMap() first.");
        MapLayer rawLayer = map.getLayers().get(layerName);
        if(!(rawLayer instanceof TiledMapTileLayer)) throw new IllegalStateException("Layer not found or not a TiledMapTileLayer: " + layerName);

        TiledMapTileLayer layer = (TiledMapTileLayer) rawLayer;

        Object layerCollision = layer.getProperties().get("collision");
        System.out.println("Propriété 'collision' du layer '" + layerName + "': " + layerCollision);

        if (layerCollision == null || !value.equals(layerCollision.toString())) {
            System.out.println("Le layer n'a pas la propriété collision='soft', aucun corps créé");
            return;
        }

        float tileWidth = layer.getTileWidth();
        float tileHeight = layer.getTileHeight();

        int wallsCreated = 0;
        for (int x= 0; x < layer.getWidth(); x++){
            for (int y= 0; y < layer.getHeight(); y++){
                TiledMapTileLayer.Cell cell = layer.getCell(x, y);
                if (cell != null && cell.getTile() != null) {
                    BodyDef bodyDef = new BodyDef();
                    bodyDef.type = BodyDef.BodyType.StaticBody;
                    bodyDef.position.set((x+0.5f) * tileWidth, (y+0.5f) * tileHeight);

                    Body body = world.createBody(bodyDef);

                    PolygonShape shape = new PolygonShape();
                    shape.setAsBox(tileWidth/2, tileHeight/2);

                    FixtureDef fixtureDef = new FixtureDef();
                    fixtureDef.shape = shape;
                    fixtureDef.friction = 0.0f;
                    body.createFixture(fixtureDef);
                    body.setUserData("Wall");
                    shape.dispose();

                }
            }
        }
    }
}
