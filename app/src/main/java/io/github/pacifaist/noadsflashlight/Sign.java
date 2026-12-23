/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

/** The beam of light, which is also a protest sign. It says the name of the app in two languages. */
final class Sign extends View {

    private final String[] lines;
    private float foot, hidden;
    private int fill, front;

    Sign(Context c) {
        super(c);
        Ink.letters(c);
        lines = new String[] {c.getString(R.string.sign_1), c.getString(R.string.sign_2), c.getString(R.string.sign_3)};
        setContentDescription(lines[0] + " " + lines[1] + ". " + lines[2]);
        setLongClickable(true);
    }

    /** foot: how wide the beam is where it leaves the lamp. hidden: how much of it the lamp covers. */
    void shape(float foot, float hidden) {
        this.foot = foot;
        this.hidden = hidden;
    }

    void paint(int fill, int front) {
        this.fill = fill;
        this.front = front;
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), room = h - hidden, slip = Math.min(room * .05f, w * .025f);
        Ink.beam(c, w, h, foot, slip, fill);
        // The words lean with the top edge, as they would on a sign that somebody painted by hand.
        c.rotate((float) -Math.toDegrees(slip / w), w / 2, 0);
        write(c, lines, w, h, foot, room, front);
    }

    /**
     * Three lines, each as wide as the beam is at that height, in the top part of it (room).
     * Also used by the widget, where the beam is a plain rectangle and the words go in the middle.
     */
    static void write(Canvas c, String[] lines, float w, float h, float foot, float room, int color) {
        boolean beam = foot < w;
        float[] size = new float[3];
        float[] most = {.42f, .29f, .13f};
        float gap = room * .06f, pad = room * .12f, y = pad;
        for (int i = 0; i < 3; i++) {
            float cap = room * most[i];
            for (int again = 0; again < 3; again++) { // the lower the line ends, the narrower the beam
                float wide = w + (foot - w) * (y + cap) / h;
                size[i] = Ink.fit(lines[i], wide * (!beam ? .98f : i < 2 ? .87f : .78f), room * most[i]);
                cap = size[i] * Ink.CAP;
            }
            y += cap + gap;
        }
        float tall = y - gap - pad, k = Math.min(1, (room - pad * (beam ? 1.5f : 2)) / tall);
        float spare = room - pad * 2 - tall * k;
        y = pad + Math.max(0, spare) * (beam ? .12f : .5f);
        for (int i = 0; i < 3; i++) {
            float cap = size[i] * Ink.CAP * k;
            Ink.word(c, lines[i], w / 2, y + cap / 2, size[i] * k, color);
            y += cap + gap * k;
        }
    }
}
