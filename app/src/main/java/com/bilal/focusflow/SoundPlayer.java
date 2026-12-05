package com.bilal.focusflow;

import android.media.AudioAttributes;
import android.media.MediaPlayer;

public class SoundPlayer {

    private static MediaPlayer player;
    private static boolean isPlaying = false;
    private static String currentSound = "";

    private static final String SOUND_RAIN = "https://cdn.pixabay.com/download/audio/2022/03/10/audio_d0a13f69d2.mp3";
    private static final String SOUND_FOREST = "https://cdn.pixabay.com/download/audio/2022/05/13/audio_231b1a6d97.mp3";
    private static final String SOUND_OCEAN = "https://cdn.pixabay.com/download/audio/2021/08/08/audio_dc39536c1a.mp3";
    private static final String SOUND_CAFE = "https://cdn.pixabay.com/download/audio/2022/01/18/audio_d0a13f69d2.mp3";

    public static String urlFor(String soundType) {
        switch (soundType) {
            case "rain": return SOUND_RAIN;
            case "forest": return SOUND_FOREST;
            case "ocean": return SOUND_OCEAN;
            case "cafe": return SOUND_CAFE;
            default: return null;
        }
    }

    public static void play(final String soundType) {
        if (isPlaying && currentSound.equals(soundType)) {
            stop();
            return;
        }
        stop();

        final String url = urlFor(soundType);
        if (url == null) return;

        new Thread(() -> {
            try {
                MediaPlayer mp = new MediaPlayer();
                mp.setAudioAttributes(
                        new AudioAttributes.Builder()
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .build()
                );
                mp.setDataSource(url);
                mp.setLooping(true);
                mp.prepare();
                mp.start();
                player = mp;
                isPlaying = true;
                currentSound = soundType;
            } catch (Exception e) {
                isPlaying = false;
                currentSound = "";
            }
        }).start();
    }

    public static void stop() {
        if (player != null) {
            try {
                if (player.isPlaying()) player.stop();
                player.release();
            } catch (Exception ignored) {
            }
            player = null;
        }
        isPlaying = false;
        currentSound = "";
    }

    public static boolean isPlaying() {
        return isPlaying;
    }

    public static String getCurrentSound() {
        return currentSound;
    }
}
