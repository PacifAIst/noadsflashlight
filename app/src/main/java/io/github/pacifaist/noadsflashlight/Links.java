/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

/** The doors out of the app. They open in your browser: the app itself never touches the internet. */
final class Links {

    static final String CODE = "https://github.com/PacifAIst/noadsflashlight";
    static final String PRIVACY = CODE + "/blob/main/PRIVACY.md";

    private Links() {
    }

    static void open(Context c, String address) {
        try {
            c.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(address)));
        } catch (RuntimeException noBrowser) {
            Toast.makeText(c, address, Toast.LENGTH_LONG).show();
        }
    }

    static void passItOn(Context c) {
        Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, c.getString(R.string.pass_text, CODE));
        try {
            c.startActivity(Intent.createChooser(i, c.getString(R.string.pass)));
        } catch (RuntimeException nobodyToTell) {
            Toast.makeText(c, CODE, Toast.LENGTH_LONG).show();
        }
    }
}
