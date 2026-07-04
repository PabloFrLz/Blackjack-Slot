package src.view;
import javafx.scene.media.AudioClip;
import java.util.HashMap;

public class Sounds {
    private static final HashMap<String, AudioClip> sounds = new HashMap<>();

    static {
        load("button", "file:recursos/sounds/old-click-button.wav");
        load("win", "file:recursos/sounds/sound-mechanical-02.wav");
        load("first_reel", "file:recursos/sounds/sound-mechanical-03.wav");
        load("reel_start", "file:recursos/sounds/reel-spin-start.wav");
        load("reel_rolling", "file:recursos/sounds/reel-spin-rolling.wav");
        load("reel_stop", "file:recursos/sounds/reel-spin-stoping.wav");
        load("splitflap_rolling", "file:recursos/sounds/split-flap-sound.wav");
    }

    private static void load(String name, String path) {
        try {
            AudioClip clip = new AudioClip(path);
            sounds.put(name, clip);
        } catch (Exception e) {
            System.err.println("Erro ao carregar som: " + name + " - " + e.getMessage());
        }
    }

    public static void play(String name) { // da play no audio
        AudioClip clip = sounds.get(name);
        if (clip != null) clip.play();
    }

    public static void stop(String name) { // para o audio
        AudioClip clip = sounds.get(name);
        if (clip != null) clip.stop();
    }

    public static void setVolume(String name, double volume) {
        AudioClip clip = sounds.get(name);
        if (clip != null) clip.setVolume(volume); // de 0.0 a 1.0
    }
}
