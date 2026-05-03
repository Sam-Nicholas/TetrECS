package uk.ac.soton.comp1206.game;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Multimedia {
    private static final Logger logger = LogManager.getLogger(Multimedia.class);

    /**
     * The mediaplayer for sounds effects
     */
    private static MediaPlayer mediaPlayer;

    /**
     * The mediaplayer for the music
     */
    private static MediaPlayer backgroundPlayer;

    /**
     * Whether the mediaplayer is muted
     */
    private static boolean mute = false;

    /**
     * Plays an intro of background music and then a main section so it's able to loop better
     * @param intro the intro section of the music
     * @param music the main section of the music
     */
    public static void playBackgroundMusicFromStart(String intro, String music) {
        playBackgroundMusic(intro, false);
        backgroundPlayer.setOnEndOfMedia(() -> {
            playBackgroundMusic(music, true);
        });
    }

    /**
     * Plays a music file, with the option to loop it
     * @param music the name of a music file
     * @param loopMusic has the option to loop the current track
     */
    public static void playBackgroundMusic(String music, boolean loopMusic) {
        if (!mute) {
            logger.info("Turning on background music. Current song: " + music);
            if (backgroundPlayer != null) {
                backgroundPlayer.stop();
            }
            try {
                String toPlay = Multimedia.class.getResource("/music/" + music).toExternalForm();
                Media play = new Media(toPlay);
                backgroundPlayer = new MediaPlayer(play);
                if (loopMusic) {
                    backgroundPlayer.setCycleCount(-1);
                }
                backgroundPlayer.play();
            } catch (Exception e) {
                e.printStackTrace();
                logger.error("Can't play music, disabling audio");
            }
        }
    }

    /**
     * Plays a short sound
     * @param sound the name of the sound file
     */
    public static void playSound(String sound) {
        String toPlay = Multimedia.class.getResource("/sounds/" + sound).toExternalForm();
        try {
            Media play = new Media(toPlay);
            mediaPlayer = new MediaPlayer(play);
            mediaPlayer.play();
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.toString());
        }
    }

    /**
     * Halts all music and sounds
     */
    public static void stopAll() {
        if (backgroundPlayer != null) {
            backgroundPlayer.stop();
        }
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
    }
}
