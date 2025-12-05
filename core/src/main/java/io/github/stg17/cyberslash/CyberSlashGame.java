package io.github.stg17.cyberslash;

import com.badlogic.gdx.Game;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class CyberSlashGame extends Game {
    private final Game game;

    public CyberSlashGame() {
        this.game = this;
    }

    @Override
    public void create() {
        setScreen(new FirstScreen(game));
    }
}
