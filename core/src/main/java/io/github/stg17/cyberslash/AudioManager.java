package io.github.stg17.cyberslash;

public class AudioManager {
    private static float musicVolume = 0.5f;
    private static float soundVolume = 0.5f;

    public static void setMusicVolume(float volume) {
        musicVolume = Math.max(0f, Math.min(1f, volume));
    }

    public static float getMusicVolume() {
        return musicVolume;
    }

    public static void setSoundVolume(float volume) {
        soundVolume = Math.max(0f, Math.min(1f, volume));
    }

    public static float getSoundVolume() {
        return soundVolume;
    }
}

