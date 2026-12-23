/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.SeekBar;

/** A fat slider with a caption: brightness or strobe speed. */
final class Dial extends SeekBar {

    private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final float dp;
    private Ink ink = Ink.DARK;
    private String caption = "", value = "";

    Dial(Context c) {
        super(c);
        dp = c.getResources().getDisplayMetrics().density;
        setThumb(null);
        setProgressDrawable(null);
        setBackgroundDrawable(null);
        setKeyProgressIncrement(1);
        int side = Math.round(dp * 15);
        setPadding(side, 0, side, 0);
    }

    void dress(Ink ink) {
        this.ink = ink;
        invalidate();
    }

    void say(String name, String caption, String value) {
        setContentDescription(name);
        this.caption = caption;
        this.value = value;
        invalidate();
    }

    @Override protected synchronized void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float knob = Math.min(dp * 15, h * .27f), y = h * .36f;
        float from = getPaddingLeft(), to = w - getPaddingRight();
        float at = from + (to - from) * getProgress() / Math.max(1, getMax());
        float thick = knob * .42f;
        Ink.cut(c, from - knob * .6f, y - thick, to + knob * .6f, y + thick, thick * .5f, 3, ink.card);
        Ink.cut(c, from - knob * .6f, y - thick, at, y + thick, thick * .5f, 3, Ink.GOLD);
        Ink.disc(c, at, y, knob, Ink.PINK);
        if (isFocused()) Ink.ring(c, at, y, knob, dp * 3, ink.text);

        float words = Math.min(dp * 13, h * .22f), base = h - words * .30f;
        float end = to + knob * .6f;
        small.setColor(ink.soft);
        small.setTextSize(words);
        float room = end - from + knob * .6f - (value.length() == 0 ? 0 : Ink.width(value, words * 1.15f) + dp * 8);
        float wide = small.measureText(caption);
        if (wide > room) small.setTextSize(words * room / wide);
        c.drawText(caption, from - knob * .6f, base, small);
        if (value.length() > 0) {
            Ink.word(c, value, end - Ink.width(value, words * 1.15f) / 2, base - words * .38f, words * 1.15f, ink.text);
        }
    }
}
