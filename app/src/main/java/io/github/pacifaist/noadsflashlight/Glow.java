/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.SeekBar;

/**
 * The whole screen as a lamp, in four colors. It also stands in for the LED on devices without one,
 * SOS and strobe included. Tap the light to hide the controls, and tap again to get them back.
 */
final class Glow extends Dialog implements View.OnClickListener, SeekBar.OnSeekBarChangeListener,
        DialogInterface.OnCancelListener {

    /** Red is there for a reason: it lets your eyes stay used to the dark. */
    private static final int[] TINTS = {0xFFFFFFFF, 0xFFFFD98A, 0xFFFF9EBD, 0xFFFF2A1C};
    private static final int[] NAMES = {R.string.white, R.string.gold, R.string.pink, R.string.red};

    private final Light light;
    private final Pane pane;
    private int tint;
    private int brightness = 100;

    Glow(Context c) {
        super(c, R.style.Lamp);
        light = Light.get(c);
        pane = new Pane(c);
        setContentView(pane);
        setOnCancelListener(this);
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) Compat.V28.intoTheNotch(w);
        if (Build.VERSION.SDK_INT >= 30) Compat.V30.stepAside(pane);
        shine();
        update();
    }

    void update() {
        boolean strobe = light.mode() == Light.STROBE, steady = light.mode() == Light.SCREEN || light.mode() == Light.TORCH;
        Context c = getContext();
        pane.dial.setVisibility(strobe || steady ? View.VISIBLE : View.INVISIBLE);
        if (strobe) {
            pane.dial.setMax(Light.FASTEST - 1);
            pane.dial.setProgress(light.speed() - 1);
            pane.dial.say(c.getString(R.string.speed), c.getString(R.string.speed_warning),
                    c.getString(R.string.speed_value, light.speed()));
        } else {
            pane.dial.setMax(95);
            pane.dial.setProgress(brightness - 5);
            pane.dial.say(c.getString(R.string.brightness), c.getString(R.string.brightness), "");
        }
        blink();
    }

    void blink() {
        boolean lit = light.lit() || light.mode() == Light.SCREEN;
        int color = lit ? TINTS[tint] : Color.BLACK;
        pane.setBackgroundColor(color);
        getWindow().getDecorView().setBackgroundColor(color); // next to the notch as well
        // The strip with the navigation keys shines too. Hiding it would make Android interrupt with
        // a lecture about full screen, and this app is against interruptions.
        if (Build.VERSION.SDK_INT >= 21) Compat.V21.bars(getWindow(), color, lit);
    }

    private void shine() {
        WindowManager.LayoutParams p = getWindow().getAttributes();
        p.screenBrightness = brightness / 100f;
        getWindow().setAttributes(p);
    }

    @Override public void onClick(View v) {
        if (v == pane.off) {
            light.set(Light.OFF);
            return;
        }
        if (v == pane) {
            pane.hide(!pane.hidden);
            return;
        }
        for (int i = 0; i < TINTS.length; i++) if (v == pane.tints[i]) tint = i;
        pane.paint();
        blink();
    }

    @Override public void onProgressChanged(SeekBar bar, int progress, boolean byUser) {
        if (!byUser) return;
        if (light.mode() == Light.STROBE) {
            light.speed(progress + 1);
            update();
        } else {
            brightness = progress + 5;
            shine();
        }
    }

    @Override public void onStartTrackingTouch(SeekBar bar) {
    }

    @Override public void onStopTrackingTouch(SeekBar bar) {
    }

    /** The back button. */
    @Override public void onCancel(DialogInterface d) {
        light.set(Light.OFF);
    }

    /** A plum card with the controls at the bottom of the light. */
    final class Pane extends ViewGroup implements Compat.Insettable {

        final Btn[] tints = new Btn[TINTS.length];
        final Dial dial;
        final Btn off;
        boolean hidden;
        private final float dp;
        private int left, top, right, bottom;
        private float cardLeft, cardTop, cardRight, cardBottom;

        Pane(Context c) {
            super(c);
            dp = c.getResources().getDisplayMetrics().density;
            setWillNotDraw(false);
            for (int i = 0; i < tints.length; i++) {
                addView(tints[i] = new Btn(c, 20 + i).is(Btn.DISC, Ink.NONE, null, false, c.getString(NAMES[i])));
                tints[i].setOnClickListener(Glow.this);
            }
            addView(dial = new Dial(c));
            dial.dress(Ink.DARK);
            dial.setOnSeekBarChangeListener(Glow.this);
            addView(off = new Btn(c, 30).is(Btn.CARD, Ink.POWER, c.getString(R.string.off), false, c.getString(R.string.off)));
            off.paint(Ink.PINK, Ink.PLUM, Ink.DARK.text, Ink.PINK);
            off.setOnClickListener(Glow.this);
            setOnClickListener(Glow.this);
            paint();
        }

        void paint() {
            for (int i = 0; i < tints.length; i++) {
                boolean chosen = i == tint;
                tints[i].on(chosen);
                tints[i].paint(TINTS[i], Ink.PLUM, Ink.DARK.text, chosen ? Ink.DARK.text : Ink.PLUM);
            }
        }

        void hide(boolean hide) {
            hidden = hide;
            for (int i = 0; i < getChildCount(); i++) getChildAt(i).setVisibility(hide ? INVISIBLE : VISIBLE);
            if (!hide) update();
            invalidate();
        }

        @Override public void inset(int l, int t, int r, int b) {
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
            float pad = Math.min(dp * 16, Math.min(w, h) * .05f);
            float wide = Math.min(w - pad * 2, dp * 460), in = wide - pad * 2;
            float disc = Math.min(dp * 64, Math.min(in / 5, h * .16f)), low = Math.min(dp * 58, h * .16f);
            float high = Math.min(dp * 72, h * .20f);
            cardLeft = left + (w - wide) / 2;
            cardRight = cardLeft + wide;
            cardBottom = top + h - pad;
            cardTop = cardBottom - pad * 4 - disc - low - high;
            float y = cardTop + pad;
            for (int i = 0; i < tints.length; i++) {
                put(tints[i], cardLeft + pad + (in - disc) * i / (tints.length - 1), y, disc, disc);
            }
            y += disc + pad;
            put(dial, cardLeft + pad, y, in, low);
            y += low + pad;
            put(off, cardLeft + pad, y, in, high);
            off.textSize(off.idealTextSize(in, high));
        }

        private void put(View v, float x, float y, float w, float h) {
            int l = Math.round(x), t = Math.round(y), wide = Math.round(w), high = Math.round(h);
            v.measure(MeasureSpec.makeMeasureSpec(wide, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(high, MeasureSpec.EXACTLY));
            v.layout(l, t, l + wide, t + high);
        }

        @Override protected void onDraw(Canvas c) {
            if (!hidden) Ink.cut(c, cardLeft, cardTop, cardRight, cardBottom, dp * 8, 12, Ink.DARK.paper);
        }
    }
}
