package io.github.stg17.cyberslash;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.controllers.ControllerListener;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Array;


public class InputManager  implements ControllerListener {
    private static final float DEADZONE = 0.2f;
    private static Controller controller;
    private static boolean buttonJustPressed = false;
    private static boolean buttonAJustPressed = false;

    public enum lastDirection {
        UP, DOWN, LEFT, RIGHT
    }

    private static lastDirection currentLastDirection = lastDirection.RIGHT;

    static {
        if (Controllers.getControllers().size > 0) {
            controller = Controllers.getControllers().first();
        }
    }

    public InputManager() {
        Controllers.addListener(this);
    }


    @Override
    public void connected(Controller controller) {
        if (InputManager.controller == null){
            InputManager.controller = controller;
        }
    }

    @Override
    public void disconnected(Controller controller) {
        if (InputManager.controller == controller) {
            InputManager.controller = null;
        }
    }

    @Override
    public boolean buttonDown(Controller controller, int buttonCode) {
        if (buttonCode == 0) {
            buttonJustPressed = true;
            buttonAJustPressed = true;
        }
        return false;
    }

    @Override
    public boolean buttonUp(Controller controller, int buttonCode) {
        return false;
    }

    @Override
    public boolean axisMoved(Controller controller, int axisCode, float value) {
        return false;
    }

    public static Vector2 getMovementDirection() {
        Vector2 direction = new Vector2(0, 0);

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            direction.x = -1;
            currentLastDirection = lastDirection.LEFT;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            direction.x = 1;
            currentLastDirection = lastDirection.RIGHT;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            direction.y = 1;
            currentLastDirection = lastDirection.UP;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            direction.y = -1;
            currentLastDirection = lastDirection.DOWN;
        }

        if (controller != null) {
            float axisX = controller.getAxis(0);
            float axisY = -controller.getAxis(1);

            if (Math.abs(axisX) > DEADZONE) {
                direction.x = axisX;
                currentLastDirection = axisX > 0 ? lastDirection.RIGHT : lastDirection.LEFT;
            }
            if (Math.abs(axisY) > DEADZONE) {
                direction.y = axisY;
                currentLastDirection = axisY > 0 ? lastDirection.UP : lastDirection.DOWN;
            }

        }

        return direction.len() > 0 ? direction.nor() : direction;
    }

    public enum Direction {
        UP, DOWN, LEFT, RIGHT, NONE
    }

    public static Direction getDiscreteDirection() {
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) return Direction.LEFT;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) return Direction.RIGHT;
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) return Direction.UP;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) return Direction.DOWN;

        if (controller != null) {
            float axisX = controller.getAxis(0);
            float axisY = -controller.getAxis(1);

            if (Math.abs(axisX) > DEADZONE) {
                return axisX > 0 ? Direction.UP : Direction.DOWN;
            }
            if (Math.abs(axisY) > DEADZONE) {
                return axisY > 0 ? Direction.RIGHT : Direction.LEFT;
            }
        }
        return Direction.NONE;
    }



    public static Direction getLastPressedDirection() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)){
            currentLastDirection = lastDirection.LEFT;
            return Direction.LEFT;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)){
            currentLastDirection = lastDirection.RIGHT;
            return Direction.RIGHT;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)){
            currentLastDirection = lastDirection.UP;
            return Direction.UP;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)){
            currentLastDirection = lastDirection.DOWN;
            return Direction.DOWN;
        }
        return Direction.NONE;
    }


    public static lastDirection getLastDirection() {
        return currentLastDirection;
    }

    public static void useItem(Player player, Array<Chest> chests, Array<Item> items) {
        boolean actionPressed = Gdx.input.isKeyPressed(Input.Keys.E) || buttonJustPressed;

        if (!actionPressed) return;

        buttonJustPressed = false;

        for (int i = 0; i < chests.size; i++) {
            Chest chest = chests.get(i);
            if (!chest.isOpen() && chest.isPlayerInRange(player, 50) && player.getItem() == null) {
                chest.open(player);
                return;
            }
        }

        if (player.getItem() != null) {
            player.useItem();
        }
    }

    public static boolean isActionButtonPressed() {
        boolean result = buttonAJustPressed;
        buttonAJustPressed = false;
        return result;
    }

    public static void clearInputStates(){
        buttonJustPressed = false;
        buttonAJustPressed = false;
    }

    public static void setInputProcessor(com.badlogic.gdx.InputProcessor processor) {
        clearInputStates();
        Gdx.input.setInputProcessor(processor);
    }

    public static void updateCursorPosition(float delta, Vector2 cursorPosition, Stage stage) {
        Vector2 pos = getMovementDirection();

        Gdx.graphics.setSystemCursor(Cursor.SystemCursor.Arrow);

        if (pos.len() > 0){
            float cursorSpeed = 300f;
            cursorPosition.x += pos.x * delta * cursorSpeed;
            cursorPosition.y += pos.y * delta * cursorSpeed;

            cursorPosition.x = Math.max(0, Math.min(Gdx.graphics.getWidth(), cursorPosition.x));
            cursorPosition.y = Math.max(0, Math.min(Gdx.graphics.getHeight(), cursorPosition.y));

            Gdx.input.setCursorPosition((int) cursorPosition.x, Gdx.graphics.getHeight() - (int) cursorPosition.y);
        }

        if (isActionButtonPressed()) {
            Vector2 stageCoords = stage.screenToStageCoordinates(
                new Vector2(cursorPosition.x, cursorPosition.y));
            stage.touchDown((int) stageCoords.x, (int) stageCoords.y, 0, 0);
            stage.touchUp((int) stageCoords.x, (int) stageCoords.y, 0, 0);
        }
    }

    public void dispose() {
        Controllers.removeListener(this);
    }

}
