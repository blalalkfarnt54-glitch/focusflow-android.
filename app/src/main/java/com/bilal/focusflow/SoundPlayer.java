package com.bilal.focusflow;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;

public class SoundPlayer {

    private static MediaPlayer player;
    private static boolean isPlaying = false;
    private static String currentSound = "";

    // روابط أصوات هادئة مجانية من الإنترنت
    private static final String SOUND_RAIN = "https://cdn.pixabay.com/download/audio/2022/03/10/audio_d0a13f69d2.mp3";
    private static final String SOUND_FOREST = "https://cdn.pixabay.com/download/audio/2022/05/13/audio_231b1a6d97.mp3";
    private static final String SOUND_OCEAN = "https://cdn.pixabay.com/download/audio/2021/08/08/audio_dc39536c1a.mp3";
    private static final String SOUND_CAFE = "https://cdn.pixabay.com/download/audio/2022/01/18/audio_d0a13f69d2.mp3";

    public static void play(String soundType) {
        if (isPlaying && currentSound.equals(soundType)) {
            stop();
            return;
        }

        stop();

        String url;
        switch (soundType) {
            case "rain": url = SOUND_RAIN; break;
            case "forest": url = SOUND_FOREST; break;
            case "ocean": url = SOUND_OCEAN; break;
            case "cafe": url = SOUND_CAFE; break;
            default: return;
        }

        new Thread(() -> {
            try {
                player = new MediaPlayer();
                player.setAudioAttributes(
                    new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                );
                player.setDataSource(url);
                player.setLooping(true);
                player.prepareAsync();
                player.setOnPreparedListener(mp -> {
                    mp.start();
                    isPlaying = true;
                    currentSound = soundType;
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static void stop() {
        if (player != null) {
            try {
                if (player.isPlaying()) {
                    player.stop();
                }
                player.release();
                player = null;
                isPlaying = false;
                currentSound = "";
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static boolean isPlaying() {
        return isPlaying;
    }

    public static String getCurrentSound() {
        return currentSound;
    }
}
