/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;

/**
 * The one and only screen: a lamp that throws a protest sign, and a few big buttons. It fits itself
 * to whatever room there is, from a 2.8 inch phone to a tablet, a foldable or half a split screen.
 */
final class Deck extends ViewGroup implements Compat.Insettable {

    final Sign sign;
    final Btn power, sos, strobe, screen, timer, theme, about, corner;
    final Dial dial;

    private final float dp;
    private final View pixel;
    private Ink ink = Ink.DARK;
    private boolean on, dialShown;
    private int left, top, right, bottom;

    Deck(Context c) {
        super(c);
        Resources r = c.getResources();
        dp = r.getDisplayMetrics().density;
        addView(sign = new Sign(c));
        addView(power = new Btn(c, 1).is(Btn.DISC, Ink.POWER, null, false, r.getString(R.string.light)));
        addView(sos = mode(c, 2, Ink.MORSE, R.string.sos));
        addView(strobe = mode(c, 3, Ink.BOLT, R.string.strobe));
        addView(screen = mode(c, 4, Ink.PHONE, R.string.screen));
        addView(timer = new Btn(c, 5));
        addView(dial = new Dial(c));
        dial.setVisibility(INVISIBLE);
        addView(theme = new Btn(c, 6));
        addView(about = new Btn(c, 7).is(Btn.BARE, Ink.INFO, null, false, r.getString(R.string.about)));
        addView(corner = new Btn(c, 8).is(Btn.CARD, Edition.CORNER_ICON, r.getString(Edition.CORNER), false,
                r.getString(Edition.CORNER)));
        pixel = Build.VERSION.SDK_INT < 11 ? Torch9.pixel(c) : null;
        if (pixel != null) addView(pixel);
        timer(0, -1);
    }

    private static Btn mode(Context c, int seed, int icon, int label) {
        String s = c.getString(label);
        return new Btn(c, seed).is(Btn.CARD, icon, s, true, s);
    }

    void dress(Ink ink) {
        this.ink = ink;
        setBackgroundColor(ink.paper);
        theme.is(Btn.BARE, ink == Ink.DARK ? Ink.SUN : Ink.MOON, null, false, getResources().getString(R.string.theme));
        theme.paint(0, ink.text, ink.text, ink.paper);
        about.paint(0, ink.text, ink.text, ink.paper);
        corner.paint(Ink.PINK, Ink.PLUM, ink.text, Ink.PINK);
        dial.dress(ink);
        paintTimer();
        lamp(on);
    }

    /** Lights the sign and the big button, or puts them out. */
    void lamp(boolean shining) {
        on = shining;
        sign.paint(on ? Ink.GOLD : ink.card, on ? Ink.PLUM : ink.text);
        power.paint(on ? Ink.GOLD : Ink.PINK, Ink.PLUM, ink.text, ink.paper);
    }

    void mode(int mode) {
        power.on(mode != Light.OFF);
        press(sos, mode == Light.SOS);
        press(strobe, mode == Light.STROBE);
        press(screen, mode == Light.SCREEN);
    }

    private void press(Btn b, boolean down) {
        b.on(down);
        b.paint(down ? Ink.GOLD : ink.card, down ? Ink.PLUM : ink.text, ink.text, ink.card);
    }

    private int minutes;
    private long toGo;

    /** minutes: what is chosen. left: milliseconds to go, or -1 if it is not counting. */
    void timer(int minutes, long left) {
        this.minutes = minutes;
        toGo = left;
        Resources r = getResources();
        String chosen = r.getString(R.string.timer_minutes, minutes);
        // With the slider next to it there is only room for the clock.
        String shown = minutes == 0 ? (dialShown ? null : r.getString(R.string.timer_short)) : left < 0 ? chosen : clock(left);
        timer.is(Btn.CARD, Ink.CLOCK, shown, false,
                minutes == 0 ? r.getString(R.string.timer_none) : r.getString(R.string.timer) + " " + chosen);
        paintTimer();
        timer.textSize(timer.idealTextSize(timer.getWidth(), timer.getHeight()));
    }

    private void paintTimer() {
        boolean set = minutes > 0;
        timer.paint(set ? Ink.PINK : ink.card, set ? Ink.PLUM : ink.text, ink.text, set ? Ink.PINK : ink.card);
    }

    private static String clock(long ms) {
        long s = (ms + 999) / 1000;
        return s / 60 + (s % 60 < 10 ? ":0" : ":") + s % 60;
    }

    void showDial(boolean show) {
        if (show == dialShown) return;
        dialShown = show;
        dial.setVisibility(show ? VISIBLE : INVISIBLE);
        timer(minutes, toGo);
        requestLayout();
    }

    @Override public void inset(int l, int t, int r, int b) {
        if (l == left && t == top && r == right && b == bottom) return;
        left = l;
        top = t;
        right = r;
        bottom = b;
        requestLayout();
    }

    @Override protected void onMeasure(int w, int h) {
        setMeasuredDimension(MeasureSpec.getSize(w), MeasureSpec.getSize(h));
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        float w = r - l - left - right, h = b - t - top - bottom;
        if (w <= 0 || h <= 0) return;
        float pad = clamp(Math.min(w, h) * .045f, 10, 32);
        if (w > h) wide(w, h, pad);
        else tall(w, h, pad);
        if (pixel != null) put(pixel, 0, 0, 1, 1);
    }

    private void tall(float w, float h, float pad) {
        float gap = pad * .6f;
        float bar = clamp(h * .07f, 44, 68), low = clamp(h * .085f, 46, 84), modes = clamp(h * .145f, 58, 150);
        topBar(pad * .5f, gap * .5f, w - pad, bar);
        float y = h - pad - low;
        lowRow(pad, y, w - pad * 2, low, gap);
        y -= gap + modes;
        modes(pad, y, w - pad * 2, modes, gap);
        lamp(pad, bar + gap, w - pad * 2, y - gap - bar - gap);
    }

    private void wide(float w, float h, float pad) {
        float gap = pad * .6f;
        float bar = clamp(h * .11f, 44, 68), low = clamp(h * .16f, 46, 84);
        float half = w * .47f, from = half + pad, room = w - from - pad;
        lamp(pad, pad * .8f, half - pad, h - pad * 1.6f);
        topBar(from - pad * .5f, gap * .5f, w - pad, bar);
        float free = h - bar - gap - pad;
        float modes = Math.min(free - low - gap, Math.max(room / 3 * 1.15f, dp * 58));
        float y = bar + gap + (free - modes - gap - low) / 2;
        modes(from, y, room, modes, gap);
        lowRow(from, y + modes + gap, room, low, gap);
    }

    /** Theme and info on the left, and the button that matters in the top right corner. */
    private void topBar(float x, float y, float end, float h) {
        put(theme, x, y, h, h);
        put(about, x + h, y, h, h);
        float tall = h * .84f, want = Math.min(corner.idealWidth(tall), end - x - h * 2.1f);
        put(corner, end - want, y + (h - tall) / 2, want, tall);
        corner.textSize(corner.idealTextSize(want, tall));
    }

    private void modes(float x, float y, float w, float h, float gap) {
        float each = (w - gap * 2) / 3;
        float size = Math.min(sos.idealTextSize(each, h),
                Math.min(strobe.idealTextSize(each, h), screen.idealTextSize(each, h)));
        Btn[] all = {sos, strobe, screen};
        for (int i = 0; i < 3; i++) {
            put(all[i], x + i * (each + gap), y, each, h);
            all[i].textSize(size);
        }
    }

    private void lowRow(float x, float y, float w, float h, float gap) {
        float third = (w - gap * 2) / 3;
        put(timer, x, y, dialShown ? third : w, h);
        put(dial, x + third + gap, y, w - third - gap, h);
        timer.textSize(timer.idealTextSize(dialShown ? third : w, h));
    }

    private void lamp(float x, float y, float w, float h) {
        float d = Math.min(Math.min(h * .50f, w * .60f), dp * 340);
        put(power, x + (w - d) / 2, y + h - d, d, d);
        put(sign, x, y, w, h - d / 2);
        sign.shape(d * .70f, d / 2);
    }

    private void put(View v, float x, float y, float w, float h) {
        int l = left + Math.round(x), t = top + Math.round(y), wide = Math.round(w), high = Math.round(h);
        v.measure(MeasureSpec.makeMeasureSpec(wide, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(high, MeasureSpec.EXACTLY));
        v.layout(l, t, l + wide, t + high);
    }

    private float clamp(float px, float min, float max) {
        return Math.max(dp * min, Math.min(dp * max, px));
    }
}
