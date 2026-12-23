/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.annotation.TargetApi;
import android.content.Context;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Handler;

/** Android 6 and newer: a proper torch switch, with no camera permission at all. */
@TargetApi(23)
class Torch23 extends Torch {

    final CameraManager cameras;
    String id;
    private final Handler led;
    private final Events events;
    private boolean want;
    private boolean is;

    Torch23(Context c, Handler led, Events events) {
        cameras = (CameraManager) c.getSystemService(Context.CAMERA_SERVICE);
        this.led = led;
        this.events = events;
    }

    @Override boolean find() {
        try {
            for (String camera : cameras.getCameraIdList()) {
                CameraCharacteristics about = cameras.getCameraCharacteristics(camera);
                if (!Boolean.TRUE.equals(about.get(CameraCharacteristics.FLASH_INFO_AVAILABLE))) continue;
                Integer facing = about.get(CameraCharacteristics.LENS_FACING);
                boolean back = facing != null && facing == CameraCharacteristics.LENS_FACING_BACK;
                if (id == null || back) {
                    id = camera;
                    measure(about);
                }
                if (back) break;
            }
            if (id != null) cameras.registerTorchCallback(watch, led);
        } catch (Exception | AssertionError e) {
            // Some camera services fail in ways the documentation does not mention. No LED, then.
        }
        return id != null;
    }

    void measure(CameraCharacteristics about) {
    }

    @Override void shine(boolean on) throws Exception {
        if (id == null) throw new IllegalStateException("no LED");
        want = on;
        cameras.setTorchMode(id, on);
    }

    @Override void rest() {
        if (id == null || !want) return;
        try {
            shine(false);
        } catch (Exception e) {
            // Somebody else has the camera, so our light is off already.
        }
    }

    /** Notices when the LED is switched off behind our back, for example from quick settings. */
    private final CameraManager.TorchCallback watch = new CameraManager.TorchCallback() {
        @Override public void onTorchModeChanged(String camera, boolean on) {
            if (!camera.equals(id)) return;
            is = on;
            led.removeCallbacks(check);
            if (want && !on) led.postDelayed(check, 400); // late news of our own flashes is not a loss
        }

        @Override public void onTorchModeUnavailable(String camera) {
            if (!camera.equals(id) || !want) return;
            want = false;
            events.onTorchLost(true);
        }
    };

    private final Runnable check = new Runnable() {
        @Override public void run() {
            if (!want || is) return;
            want = false;
            events.onTorchLost(false);
        }
    };

    /** For subclasses that switch the LED on in their own way. */
    final void wanted() {
        want = true;
    }
}
