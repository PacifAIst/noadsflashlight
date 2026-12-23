/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.widget.Toast;

/**
 * The light itself. There is one per process, and the screen, the widgets, the tile and the
 * notification all talk to it.
 *
 * Call it from the main thread. The LED is switched on a thread of its own, because that takes from
 * a few milliseconds on a new phone to a whole second on a 2011 one.
 */
final class Light implements Torch.Events {

    static final int OFF = 0, TORCH = 1, SOS = 2, STROBE = 3, SCREEN = 4, SHOUT = 5;

    static final int FASTEST = 15; // flashes per second

    /** One Morse unit. A dot is 1, a dash is 3, and the gaps are 1, 3 (letters) and 7 (words). */
    private static final int UNIT = 200;

    private static final String SOS_CODE = "... --- .../";
    private static final String NO_ADS_CODE = "-. ---/.- -.. .../"; // press and hold the sign

    interface Watcher {
        /** blink: only {@link #lit()} has changed, because SOS or strobe is at work. */
        void onLight(boolean blink);
    }

    private static Light one;

    static Light get(Context c) {
        if (one == null) one = new Light(c.getApplicationContext());
        return one;
    }

    private final Context app;
    private final SharedPreferences memory;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Handler led;
    private final PowerManager.WakeLock awake;
    private final Torch torch;
    private Watcher watcher;

    private int mode = OFF;
    private int minutes;
    private long endsAt;
    private int levels = 1;
    private boolean hasLed;

    // Shared with the LED thread.
    private volatile boolean lit;
    private volatile boolean onScreen;
    private volatile int perSecond;

    // Used only on the LED thread.
    private int[] rhythm;
    private int beat;
    private long due;

    private Light(Context c) {
        app = c;
        memory = c.getSharedPreferences("light", Context.MODE_PRIVATE);
        perSecond = memory.getInt("speed", 3);
        hasLed = memory.getBoolean("led", c.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH));
        awake = ((PowerManager) c.getSystemService(Context.POWER_SERVICE))
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "noadsflashlight:light");
        awake.setReferenceCounted(false);
        HandlerThread thread = new HandlerThread("led");
        thread.start();
        led = new Handler(thread.getLooper());
        torch = Torch.make(c, led, this);
        led.post(new Runnable() {
            @Override public void run() {
                final boolean found = torch.find();
                final int steps = torch.levels();
                torch.level(memory.getInt("level", 0));
                main.post(new Runnable() {
                    @Override public void run() {
                        met(found, steps);
                    }
                });
            }
        });
    }

    /** We now know for sure what this device has. Remember it for the widget. */
    private void met(boolean found, int steps) {
        levels = steps;
        if (found != hasLed) {
            hasLed = found;
            memory.edit().putBoolean("led", found).apply();
            if (!found && mode != OFF && !onScreen) {
                int wanted = mode;
                set(OFF);
                set(wanted);
            }
            Widget.refresh(app);
        }
        tell(false);
    }

    // What is going on

    int mode() {
        return mode;
    }

    /** Is it shining right now? During SOS and strobe this goes on and off. */
    boolean lit() {
        return lit;
    }

    /** The screen is the lamp: because you asked for it, or because there is no LED. */
    boolean onScreen() {
        return mode == SCREEN || (mode != OFF && onScreen);
    }

    boolean hasLed() {
        return hasLed;
    }

    /** True while the light must outlive the app's window. */
    boolean needsService() {
        return mode != OFF && !onScreen();
    }

    int minutes() {
        return minutes;
    }

    /** Milliseconds until the timer switches the light off, or -1 without a timer. */
    long left() {
        return endsAt == 0 ? -1 : Math.max(0, endsAt - SystemClock.elapsedRealtime());
    }

    int speed() {
        return perSecond;
    }

    /** How many brightness steps the LED has. 1 means that it is just on or off. */
    int levels() {
        return levels;
    }

    int level() {
        int l = memory.getInt("level", 0);
        return l > 0 ? Math.min(l, levels) : torch.usualLevel();
    }

    void watch(Watcher w) {
        watcher = w;
    }

    // What you can do with it

    /**
     * A tap on a button, wherever it is. Every button is its own off switch, and the big one is a
     * master switch: it also puts out SOS, strobe and screen.
     */
    void tap(int button) {
        set(button == mode || (button == TORCH && mode != OFF) ? OFF : button);
    }

    void set(int m) {
        if (m == mode) return;
        boolean fresh = mode == OFF;
        mode = m;
        onScreen = m == SCREEN || !hasLed;
        if (m == OFF) {
            lit = false;
            minutes = 0;
            endsAt = 0;
            main.removeCallbacks(timeUp);
        } else if (fresh && minutes > 0) {
            startTimer();
        }
        final int[] next = m == SOS ? morse(SOS_CODE) : m == SHOUT ? morse(NO_ADS_CODE) : null;
        final int now = m;
        led.post(new Runnable() {
            @Override public void run() {
                play(now, next);
            }
        });
        stayAwake();
        tell(false);
        LightService.sync(app);
        Widget.refresh(app);
    }

    /** The timer: 0, 5, 15, 30, 60 minutes, and round again. */
    void nextTimer() {
        minutes = minutes == 0 ? 5 : minutes == 5 ? 15 : minutes == 15 ? 30 : minutes == 30 ? 60 : 0;
        endsAt = 0;
        main.removeCallbacks(timeUp);
        if (mode != OFF && minutes > 0) startTimer();
        stayAwake();
        tell(false);
    }

    void speed(int flashesPerSecond) {
        perSecond = Math.max(1, Math.min(FASTEST, flashesPerSecond));
        memory.edit().putInt("speed", perSecond).apply();
    }

    void level(final int l) {
        memory.edit().putInt("level", l).apply();
        led.post(new Runnable() {
            @Override public void run() {
                torch.level(l);
                if (lit && !onScreen) flash(true);
            }
        });
    }

    // The timer

    private final Runnable timeUp = new Runnable() {
        @Override public void run() {
            set(OFF);
        }
    };

    private void startTimer() {
        long ms = minutes * 60000L;
        endsAt = SystemClock.elapsedRealtime() + ms;
        main.postDelayed(timeUp, ms);
    }

    /** A steady LED needs no processor. A rhythm or a countdown does. */
    private void stayAwake() {
        boolean busy = mode != OFF && mode != SCREEN && (mode != TORCH || endsAt != 0);
        if (busy) awake.acquire(12 * 60 * 60 * 1000L);
        else if (awake.isHeld()) awake.release();
    }

    // The LED thread

    private final Runnable next = new Runnable() {
        @Override public void run() {
            if (!flash((beat & 1) == 0)) return;
            // Count from when this beat was due, not from now, so that the rhythm never drifts.
            due = Math.max(due + (rhythm == null ? 500 / perSecond : rhythm[beat]), SystemClock.uptimeMillis() + 1);
            beat = (beat + 1) % (rhythm == null ? 2 : rhythm.length);
            led.postAtTime(this, due);
        }
    };

    private void play(int m, int[] steps) {
        led.removeCallbacks(next);
        if (m == OFF || onScreen) torch.rest();
        if (m == OFF) return;
        if (m == TORCH || m == SCREEN) {
            flash(true);
            return;
        }
        rhythm = steps;
        beat = 0;
        due = SystemClock.uptimeMillis();
        next.run();
    }

    private boolean flash(boolean on) {
        if (!onScreen) {
            try {
                torch.shine(on);
            } catch (Exception e) {
                onTorchLost(true);
                return false;
            }
        }
        lit = on;
        main.post(blink);
        return true;
    }

    private final Runnable blink = new Runnable() {
        @Override public void run() {
            if (mode == OFF) lit = false;
            tell(true);
        }
    };

    /** The camera went to another app, or the LED was switched off from somewhere else. */
    @Override public void onTorchLost(final boolean cameraBusy) {
        led.removeCallbacks(next);
        main.post(new Runnable() {
            @Override public void run() {
                if (mode == OFF || onScreen()) return;
                set(OFF);
                if (cameraBusy) Toast.makeText(app, R.string.busy, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void tell(boolean blink) {
        if (watcher != null) watcher.onLight(blink);
    }

    /** Dots, dashes, spaces between letters and slashes between words, as on, off, on, off... in ms. */
    static int[] morse(String code) {
        int[] out = new int[code.length() * 2];
        int n = 0;
        for (int i = 0; i < code.length(); i++) {
            char k = code.charAt(i);
            if (k == '.' || k == '-') {
                out[n++] = (k == '.' ? 1 : 3) * UNIT;
                out[n++] = UNIT;
            } else {
                out[n - 1] = (k == ' ' ? 3 : 7) * UNIT;
            }
        }
        int[] cut = new int[n];
        System.arraycopy(out, 0, cut, 0, n);
        return cut;
    }
}
