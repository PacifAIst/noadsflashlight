/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.content.Context;

/**
 * Google Play edition: Play takes down apps that link to a donation page outside its own billing, so
 * the button in the top right corner passes the word on instead.
 */
final class Edition {

    static final int CORNER = R.string.pass;
    static final int CORNER_ICON = Ink.MEGAPHONE;

    private Edition() {
    }

    static void corner(Context c) {
        Links.passItOn(c);
    }
}
