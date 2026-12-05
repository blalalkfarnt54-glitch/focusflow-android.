package com.bilal.focusflow;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;

import java.util.Random;

public class SoundPlayer {

    private static AudioTrack track;
    private static Thread thread;
    private static volatile boolean running = false;
    private static String current = "";
    private static long startedAt = 0;

    public static synchronized void play(final String type) {
        if (running && type.equals(current)) {
            stop();
            return;
        }
        stop();
        running = true;
        current = type;
        startedAt = System.currentTimeMillis();
        thread = new Thread(() -> generate(type));
        thread.start();
    }

    public static synchronized void stop() {
        running = false;
        if (thread != null) {
            try { thread.join(300); } catch (Exception ignored) {}
            thread = null;
        }
        if (track != null) {
            try { track.stop(); track.release(); } catch (Exception ignored) {}
            track = null;
        }
        current = "";
    }

    public static boolean isPlaying() { return running; }
    public static String getCurrentSound() { return current; }
    public static long getElapsedMs() { return running ? System.currentTimeMillis() - startedAt : 0; }

    private static void generate(String type) {
        int sr = 44100;
        int min = AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
        if (min <= 0) { running = false; return; }

        AudioTrack t = new AudioTrack(AudioManager.STREAM_MUSIC, sr,
                AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                min * 4, AudioTrack.MODE_STREAM);
        track = t;
        t.play();

        short[] buf = new short[Math.max(512, min / 2)];
        Random rnd = new Random(987654321L);

        int mode;
        switch (type) {
            case "rain": mode = 0; break;
            case "ocean": mode = 1; break;
            case "forest": mode = 2; break;
            default: mode = 3; break;
        }

        double brown = 0, pink = 0, murmur = 0;
        double time = 0;
        double birdPhase = 0, nextBird = 0.8, birdStart = -1, birdDur = 0, birdF = 0;
        double clinkPhase = 0, clinkEnv = 0;
        double talkEnv = 0.4, talkTarget = 0.4, nextTalk = 0.5;

        while (running) {
            for (int i = 0; i < buf.length; i++) {
                double white = rnd.nextDouble() * 2 - 1;
                double s = 0;
                time += 1.0 / sr;

                brown = (brown + 0.02 * white) / 1.02;
                pink = pink + 0.12 * (white - pink);

                if (mode == 0) {
                    double flutter = 0.8 + 0.2 * Math.sin(2 * Math.PI * 0.25 * time) * Math.sin(2 * Math.PI * 0.07 * time);
                    s = pink * 0.55 * flutter + white * 0.02;
                } else if (mode == 1) {
                    double w = 0.5 + 0.5 * Math.sin(2 * Math.PI * time / 12.0);
                    double w2 = 0.5 + 0.5 * Math.sin(2 * Math.PI * time / 5.3 + 1.7);
                    double gain = 0.15 + 0.85 * (w * w * 0.7 + w2 * w2 * 0.3);
                    s = brown * 3.0 * gain;
                } else if (mode == 2) {
                    s = pink * 0.16;
                    if (time >= nextBird && birdStart < 0) {
                        birdStart = time;
                        birdDur = 0.12 + rnd.nextDouble() * 0.25;
                        birdF = 2200 + rnd.nextDouble() * 1800;
                    }
                    if (birdStart >= 0) {
                        double bt = time - birdStart;
                        if (bt > birdDur) {
                            birdStart = -1;
                            nextBird = time + 1.0 + rnd.nextDouble() * 4.0;
                        } else {
                            double env = Math.sin(Math.PI * bt / birdDur);
                            birdPhase += 2 * Math.PI * (birdF + 600 * Math.sin(2 * Math.PI * 25 * bt)) / sr;
                            s += Math.sin(birdPhase) * 0.22 * env;
                        }
                    }
                } else {
                    if (time >= nextTalk) {
                        talkTarget = 0.15 + rnd.nextDouble() * 0.55;
                        nextTalk = time + 0.4 + rnd.nextDouble() * 1.6;
                    }
                    talkEnv += 0.002 * (talkTarget - talkEnv);
                    murmur = murmur + 0.05 * (brown * 3.0 - murmur);
                    s = pink * 0.28 * talkEnv + murmur * 0.25;
                    if (clinkEnv > 0.001) {
                        clinkPhase += 2 * Math.PI * 1900 / sr;
                        s += Math.sin(clinkPhase) * 0.12 * clinkEnv;
                        clinkEnv *= 0.996;
                    } else if (rnd.nextDouble() < 0.000015) {
                        clinkEnv = 1;
                        clinkPhase = 0;
                    }
                }

                if (s > 0.95) s = 0.95;
                if (s < -0.95) s = -0.95;
                buf[i] = (short) (s * 32767);
            }
            if (t.write(buf, 0, buf.length) < 0) break;
        }
    }
}
