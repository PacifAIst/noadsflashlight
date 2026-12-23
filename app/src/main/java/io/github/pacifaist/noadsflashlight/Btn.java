/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

/** A big button. Screen readers, keyboards and TV remotes see an ordinary one. */
final class Btn extends View {

    static final int BARE = 0, CARD = 1, DISC = 2;

    final int seed;
    private final float dp;
    private int form = CARD, icon;
    private boolean stacked;
    private String label, name;
    private float size;
    private int fill, front, edge, behind;

    Btn(Context c, int seed) {
        super(c);
        this.seed = seed;
        dp = c.getResources().getDisplayMetrics().density;
        setClickable(true);
        setFocusable(true);
        Ink.letters(c);
    }

    /** What it is. stacked: the icon goes above the label instead of before it. */
    Btn is(int form, int icon, String label, boolean stacked, String name) {
        this.form = form;
        this.icon = icon;
        this.label = label;
        this.stacked = stacked;
        this.name = name;
        setContentDescription(name);
        invalidate();
        return this;
    }

    /** behind: the color that the icon is cut out of. */
    void paint(int fill, int front, int edge, int behind) {
        this.fill = fill;
        this.front = front;
        this.edge = edge;
        this.behind = behind;
        invalidate();
    }

    void on(boolean on) {
        if (isSelected() == on) return;
        setSelected(on);
        setContentDescription(on ? getResources().getString(R.string.on_state, name) : name);
    }

    /** Buttons in a row share the smallest size that any of them needs. */
    void textSize(float px) {
        size = px;
        invalidate();
    }

    float idealTextSize(float w, float h) {
        if (label == null) return 0;
        float room = stacked || icon == Ink.NONE ? w * .80f : w * .84f - h * .59f;
        return Ink.fit(label, room, stacked ? h * .19f : h * .32f);
    }

    /** How wide this button wants to be for its label to fit at a given height. */
    float idealWidth(float h) {
        return Ink.width(label, h * .32f / Ink.CAP) + h * 1.12f;
    }

    @Override public CharSequence getAccessibilityClassName() {
        return "android.widget.Button";
    }

    @Override protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), x = w / 2, y = h / 2;
        float slip = Math.min(h * .10f, dp * 7);
        if (isPressed()) c.translate(0, dp * 2);

        if (form == DISC) {
            float r = Math.min(x, y);
            Ink.disc(c, x, y, r, behind);
            Ink.disc(c, x, y, r * .93f, fill);
            Ink.ring(c, x, y, r * .80f, Math.max(1, r * .018f), (front & 0xFFFFFF) | 0x55000000);
            if (isFocused()) Ink.ring(c, x, y, r * .93f, dp * 3, edge);
            if (label != null) Ink.word(c, label, x, y, Ink.fit(label, r * 1.2f, r * .5f), front);
            else Ink.icon(c, icon, x, y, r * .82f, front, fill);
            return;
        }
        if (form == CARD) Ink.cut(c, 0, 0, w, h, slip, seed, fill);
        if (isFocused()) Ink.outline(c, dp * 2, dp * 2, w - dp * 2, h - dp * 2, slip, seed, dp * 3, edge);

        if (label == null) {
            Ink.icon(c, icon, x, y, Math.min(w, h) * .50f, front, form == CARD ? fill : behind);
        } else if (stacked) {
            Ink.stack(c, icon, label, x, y, w, h, size, front, fill);
        } else if (icon == Ink.NONE) {
            Ink.word(c, label, x, y, size, front);
        } else {
            float art = h * .42f, gap = h * .17f;
            float all = art + gap + Ink.width(label, size);
            Ink.icon(c, icon, x - all / 2 + art / 2, y, art, front, fill);
            Ink.word(c, label, x + (art + gap) / 2, y, size, front);
        }
    }
}
