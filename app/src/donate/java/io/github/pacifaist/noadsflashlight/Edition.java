/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.content.Context;

/** The button in the top right corner is for donations. This is the edition on GitHub and on Google Play. */
final class Edition {

    static final int CORNER = R.string.donate;
    static final int CORNER_ICON = Ink.HEART;

    private Edition() {
    }

    static void corner(Context c) {
        Links.open(c, "https://whydonate.com/fundraising/support-100-free-open-source-github-repositories");
    }
}
