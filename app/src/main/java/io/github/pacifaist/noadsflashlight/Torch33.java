/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.annotation.TargetApi;
import android.content.Context;
import android.hardware.camera2.CameraCharacteristics;
import android.os.Handler;

/** Android 13 and newer: the same switch, with a dimmer on phones whose LED allows it. */
@TargetApi(33)
final class Torch33 extends Torch23 {

    private volatile int most = 1;
    private volatile int usual = 1;
    private int level;

    Torch33(Context c, Handler led, Events events) {
        super(c, led, events);
    }

    @Override void measure(CameraCharacteristics about) {
        Integer max = about.get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL);
        Integer def = about.get(CameraCharacteristics.FLASH_INFO_STRENGTH_DEFAULT_LEVEL);
        most = max == null ? 1 : Math.max(1, max);
        usual = def == null ? 1 : Math.max(1, Math.min(most, def));
    }

    @Override void shine(boolean on) throws Exception {
        if (on && level > 0 && most > 1 && id != null) {
            wanted();
            cameras.turnOnTorchWithStrengthLevel(id, Math.min(level, most));
        } else {
            super.shine(on);
        }
    }

    @Override int levels() {
        return most;
    }

    @Override void level(int l) {
        level = l;
    }

    @Override int usualLevel() {
        return usual;
    }
}
