/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Camera;
import android.os.Build;
import android.view.SurfaceHolder;

import java.util.List;

/**
 * Android 2.3 to 5.1. The only way to the LED was to open the camera, start a preview that nobody
 * looks at and ask for flash mode "torch".
 */
@SuppressWarnings("deprecation")
final class Torch9 extends Torch {

    /** Android 2.3 wants a real surface for the preview. Main lends it one pixel. */
    static volatile SurfaceHolder pixel;

    private final Context c;
    private Camera camera;
    private String on;

    Torch9(Context c) {
        this.c = c;
    }

    @Override boolean find() {
        return c.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH);
    }

    @Override void shine(boolean lit) throws Exception {
        if (camera == null) {
            if (!lit) return;
            open();
        }
        Camera.Parameters p = camera.getParameters();
        p.setFlashMode(lit ? on : Camera.Parameters.FLASH_MODE_OFF);
        camera.setParameters(p);
    }

    private void open() throws Exception {
        camera = Camera.open();
        if (camera == null) throw new IllegalStateException("no back camera");
        List<String> modes = camera.getParameters().getSupportedFlashModes();
        // A few old phones have no torch mode, but keep the LED on in this one while previewing.
        on = modes != null && !modes.contains(Camera.Parameters.FLASH_MODE_TORCH)
                && modes.contains(Camera.Parameters.FLASH_MODE_ON)
                ? Camera.Parameters.FLASH_MODE_ON : Camera.Parameters.FLASH_MODE_TORCH;
        if (Build.VERSION.SDK_INT >= 11) Compat.V11.previewNowhere(camera);
        else if (pixel != null) camera.setPreviewDisplay(pixel);
        camera.startPreview();
    }

    @Override void rest() {
        if (camera == null) return;
        try {
            shine(false);
            camera.stopPreview();
        } catch (Exception e) {
            // It is going away in any case.
        }
        camera.release();
        camera = null;
    }
}
