/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.annotation.TargetApi;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** An SOS button for quick settings, next to the plain flashlight that Android already has there. */
@TargetApi(24)
public final class SosTile extends TileService {

    @Override public void onStartListening() {
        show();
    }

    @Override public void onClick() {
        Light.get(this).tap(Light.SOS);
        show();
    }

    private void show() {
        Tile tile = getQsTile();
        if (tile == null) return;
        Light light = Light.get(this);
        tile.setState(!light.hasLed() ? Tile.STATE_UNAVAILABLE
                : light.mode() == Light.SOS ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.updateTile();
    }
}
