package tests;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import io.github.stg17.cyberslash.Character;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CharacterTest {

    // Concrete implementation of Character for testing purposes
    private static class TestCharacter extends Character {
        public TestCharacter(Vector2 position, float width, float height, float baseHp, float hp, float maxHp, float moveSpeed, int level, SpriteBatch batch) {
            super(position, width, height, baseHp, hp, maxHp, moveSpeed, level, batch);
            // Create a mock sprite without requiring actual graphics context
            this.sprite = mock(Sprite.class);
        }
    }

    private TestCharacter character;
    private SpriteBatch mockBatch;

    @BeforeEach
    public void setUp() {
        // Simple mock du SpriteBatch - pas besoin de contexte OpenGL !
        mockBatch = mock(SpriteBatch.class);
        Vector2 initialPosition = new Vector2(100, 100);
        character = new TestCharacter(initialPosition, 50, 50, 100, 100, 100, 3f, 1, mockBatch);
    }



    @Test
    public void testCharacterInitialization() {
        assertAll("Character initialization",
            () -> assertEquals(100, character.getPosition().x, "Initial X position should be 100"),
            () -> assertEquals(100, character.getPosition().y, "Initial Y position should be 100"),
            () -> assertEquals(50, character.getWidth(), "Width should be 50"),
            () -> assertEquals(50, character.getHeight(), "Height should be 50"),
            () -> assertEquals(100, character.getHp(), "HP should be 100"),
            () -> assertEquals(3f, character.getMoveSpeed(), "Move speed should be 3"),
            () -> assertEquals(1, character.getLevel(), "Level should be 1"),
            () -> assertNotNull(character.getVelocity(), "Velocity should not be null"),
            () -> assertEquals(0, character.getVelocity().x, "Initial velocity X should be 0"),
            () -> assertEquals(0, character.getVelocity().y, "Initial velocity Y should be 0")
        );
    }

    @Test
    public void testGetPosition() {
        Vector2 position = character.getPosition();
        assertNotNull(position, "Position should not be null");
        assertEquals(100, position.x, "Position X should be 100");
        assertEquals(100, position.y, "Position Y should be 100");
    }

    @Test
    public void testGetVelocity() {
        Vector2 velocity = character.getVelocity();
        assertNotNull(velocity, "Velocity should not be null");
        assertEquals(0, velocity.x, "Initial velocity X should be 0");
        assertEquals(0, velocity.y, "Initial velocity Y should be 0");
    }

    @Test
    public void testGetWidth() {
        assertEquals(50, character.getWidth(), "Width should be 50");
    }

    @Test
    public void testGetHeight() {
        assertEquals(50, character.getHeight(), "Height should be 50");
    }

    @Test
    public void testGetHp() {
        assertEquals(100, character.getHp(), "HP should be 100");
    }

    @Test
    public void testGetMoveSpeed() {
        assertEquals(3f, character.getMoveSpeed(), "Move speed should be 3");
    }

    @Test
    public void testGetLevel() {
        assertEquals(1, character.getLevel(), "Level should be 1");
    }

    @Test
    public void testGetSprite() {
        assertNotNull(character.getSprite(), "Sprite should not be null");
    }

    @Test
    public void testMove() {
        Vector2 direction = new Vector2(1, 0);
        character.move(direction);

        assertAll("Move right",
            () -> assertEquals(30, character.getVelocity().x, 0.01, "Velocity X should be 30 (1 * 3 * 10)"),
            () -> assertEquals(0, character.getVelocity().y, "Velocity Y should be 0")
        );
    }

    @Test
    public void testMoveUp() {
        Vector2 direction = new Vector2(0, 1);
        character.move(direction);

        assertAll("Move up",
            () -> assertEquals(0, character.getVelocity().x, "Velocity X should be 0"),
            () -> assertEquals(30, character.getVelocity().y, 0.01, "Velocity Y should be 30 (1 * 3 * 10)")
        );
    }

    @Test
    public void testMoveDiagonal() {
        Vector2 direction = new Vector2(1, 1);
        character.move(direction);

        assertAll("Move diagonal",
            () -> assertEquals(30, character.getVelocity().x, 0.01, "Velocity X should be 30 (1 * 3 * 10)"),
            () -> assertEquals(30, character.getVelocity().y, 0.01, "Velocity Y should be 30 (1 * 3 * 10)")
        );
    }

    @Test
    public void testMoveNegativeDirection() {
        Vector2 direction = new Vector2(-1, -1);
        character.move(direction);

        assertAll("Move negative direction",
            () -> assertEquals(-30, character.getVelocity().x, 0.01, "Velocity X should be -30 (-1 * 3 * 10)"),
            () -> assertEquals(-30, character.getVelocity().y, 0.01, "Velocity Y should be -30 (-1 * 3 * 10)")
        );
    }

    @Test
    public void testUpdate() {
        Vector2 direction = new Vector2(1, 0);
        character.move(direction);

        float deltaTime = 0.1f;
        character.update(deltaTime);

        assertAll("Update position",
            () -> assertEquals(103, character.getPosition().x, 0.01, "Position X should be updated (100 + 30 * 0.1)"),
            () -> assertEquals(100, character.getPosition().y, 0.01, "Position Y should remain 100")
        );
    }

    @Test
    public void testUpdateMultipleTimes() {
        Vector2 direction = new Vector2(1, 1);
        character.move(direction);

        character.update(0.1f);
        character.update(0.1f);

        assertAll("Update position twice",
            () -> assertEquals(106, character.getPosition().x, 0.01, "Position X should be 106 (100 + 2 * 3)"),
            () -> assertEquals(106, character.getPosition().y, 0.01, "Position Y should be 106 (100 + 2 * 3)")
        );
    }

    @Test
    public void testKill() {
        assertEquals(100, character.getHp(), "HP should initially be 100");
        character.kill();
        assertEquals(0, character.getHp(), "HP should be 0 after kill");
    }

    @Test
    public void testCharacterWithDifferentStats() {
        TestCharacter customCharacter = new TestCharacter(
            new Vector2(200, 300),
            75,
            100,
            150,
            150,
            150,
            5f,
            10,
            mockBatch
        );

        assertAll("Custom character stats",
            () -> assertEquals(200, customCharacter.getPosition().x, "Position X should be 200"),
            () -> assertEquals(300, customCharacter.getPosition().y, "Position Y should be 300"),
            () -> assertEquals(75, customCharacter.getWidth(), "Width should be 75"),
            () -> assertEquals(100, customCharacter.getHeight(), "Height should be 100"),
            () -> assertEquals(150, customCharacter.getHp(), "HP should be 150"),
            () -> assertEquals(5f, customCharacter.getMoveSpeed(), "Move speed should be 5"),
            () -> assertEquals(10, customCharacter.getLevel(), "Level should be 10")
        );
    }

    @Test
    public void testVelocityPersistence() {
        Vector2 direction = new Vector2(1, 0);
        character.move(direction);

        assertEquals(30, character.getVelocity().x, 0.01, "Velocity should persist");

        // Move in different direction
        character.move(new Vector2(0, 1));
        assertEquals(0, character.getVelocity().x, 0.01, "Velocity X should be reset to 0");
        assertEquals(30, character.getVelocity().y, 0.01, "Velocity Y should be 30");
    }
}
