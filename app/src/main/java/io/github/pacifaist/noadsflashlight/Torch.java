/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.content.Context;
import android.os.Build;
import android.os.Handler;

/**
 * The LED, whatever way this version of Android has of switching it on. Everything here runs on the
 * LED thread, except {@link #usualLevel()}.
 */
abstract class Torch {

    interface Events {
        void onTorchLost(boolean cameraBusy);
    }

    static Torch make(Context c, Handler led, Events events) {
        if (Build.VERSION.SDK_INT >= 33) return new Torch33(c, led, events);
        if (Build.VERSION.SDK_INT >= 23) return new Torch23(c, led, events);
        return new Torch9(c);
    }

    /** Looks for an LED. False means that there is none. */
    abstract boolean find();

    abstract void shine(boolean on) throws Exception;

    /** Off, and let go of the camera. */
    abstract void rest();

    /** Brightness steps, 1 if the LED is just on or off. */
    int levels() {
        return 1;
    }

    /** From 1 to levels(), or 0 for whatever the maker thought was right. */
    void level(int l) {
    }

    int usualLevel() {
        return 1;
    }
}
