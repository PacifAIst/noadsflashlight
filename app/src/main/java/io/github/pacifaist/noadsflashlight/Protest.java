/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Why this app exists, its privacy policy and its license, on one card. */
final class Protest extends Dialog implements View.OnClickListener {

    private final Card card;

    Protest(Context c, Ink ink) {
        super(c, R.style.Card);
        card = new Card(c, ink);
        setContentView(card);
        if (android.os.Build.VERSION.SDK_INT >= 30) Compat.V30.stepAside(card);
        if (android.os.Build.VERSION.SDK_INT >= 21) Compat.V21.bars(getWindow(), ink.paper, ink == Ink.LIGHT);
    }

    @Override public void onClick(View v) {
        Context c = getContext();
        if (v == card.code) Links.open(c, Links.CODE);
        else if (v == card.privacy) Links.open(c, Links.PRIVACY);
        else if (v == card.pass) Links.passItOn(c);
        else dismiss();
    }

    final class Card extends ViewGroup implements Compat.Insettable {

        final Btn close, pass, privacy, code;
        private final ScrollView scroll;
        private final Ink ink;
        private final String title;
        private final float dp;
        private int left, top, right, bottom;
        private float x0, y0, x1, y1, tape;

        Card(Context c, Ink ink) {
            super(c);
            this.ink = ink;
            dp = c.getResources().getDisplayMetrics().density;
            title = c.getString(R.string.protest_title);
            setBackgroundColor((ink.paper & 0xFFFFFF) | 0xE6000000);
            LinearLayout words = new LinearLayout(c);
            words.setOrientation(LinearLayout.VERTICAL);
            words.addView(text(c, R.string.protest, 17, ink.text));
            words.addView(text(c, R.string.protest_small, 13.5f, ink.soft));
            addView(scroll = new ScrollView(c));
            scroll.addView(words);
            scroll.setVerticalFadingEdgeEnabled(true); // a hint that there is more below
            scroll.setFadingEdgeLength(Math.round(dp * 28));
            addView(close = button(c, Btn.BARE, Ink.CROSS, null, R.string.close));
            addView(pass = button(c, Btn.CARD, Ink.MEGAPHONE, c.getString(R.string.pass), R.string.pass));
            addView(privacy = button(c, Btn.CARD, Ink.NONE, c.getString(R.string.privacy), R.string.privacy));
            addView(code = button(c, Btn.CARD, Ink.NONE, c.getString(R.string.code), R.string.code));
            close.paint(0, ink.text, ink.text, ink.card);
            pass.paint(Ink.PINK, Ink.PLUM, ink.text, Ink.PINK);
            privacy.paint(ink.paper, ink.text, ink.text, ink.paper);
            code.paint(Ink.GOLD, Ink.PLUM, ink.text, Ink.GOLD);
            setOnClickListener(Protest.this); // outside the card
        }

        private TextView text(Context c, int what, float size, int color) {
            TextView t = new TextView(c);
            t.setText(what);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
            t.setTextColor(color);
            t.setLineSpacing(0, 1.12f);
            t.setPadding(0, 0, 0, Math.round(dp * 14));
            return t;
        }

        private Btn button(Context c, int form, int icon, String label, int name) {
            Btn b = new Btn(c, 40 + getChildCount()).is(form, icon, label, false, c.getString(name));
            b.setOnClickListener(Protest.this);
            return b;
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
            float out = Math.min(dp * 14, Math.min(w, h) * .04f), pad = Math.min(dp * 20, w * .055f), gap = pad * .5f;
            float wide = Math.min(w - out * 2, dp * 480), in = wide - pad * 2, high = Math.min(dp * 52, h * .13f);
            tape = Math.min(dp * 58, h * .14f);
            float fixed = tape + pad * 2.2f + high * 2 + gap * 2;
            scroll.measure(MeasureSpec.makeMeasureSpec(Math.round(in), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.round(h - out * 2 - fixed), MeasureSpec.AT_MOST));
            float body = scroll.getMeasuredHeight(), all = fixed + body;
            x0 = left + (w - wide) / 2;
            y0 = top + (h - all) / 2;
            x1 = x0 + wide;
            y1 = y0 + all;
            float x = x0 + pad, y = y0 + pad * .5f;
            put(close, x1 - pad * .4f - tape, y, tape, tape);
            y += tape + pad * .7f;
            put(scroll, x, y, in, body);
            y += body + gap;
            float half = (in - gap) / 2;
            put(pass, x, y, half, high);
            put(privacy, x + half + gap, y, half, high);
            y += high + gap;
            put(code, x, y, in, high);
            float size = Math.min(pass.idealTextSize(half, high), privacy.idealTextSize(half, high));
            pass.textSize(size);
            privacy.textSize(size);
            code.textSize(code.idealTextSize(in, high));
        }

        private void put(View v, float x, float y, float w, float h) {
            int l = Math.round(x), t = Math.round(y), wide = Math.round(w), high = Math.round(h);
            v.measure(MeasureSpec.makeMeasureSpec(wide, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(high, MeasureSpec.EXACTLY));
            v.layout(l, t, l + wide, t + high);
        }

        @Override protected void dispatchDraw(Canvas c) {
            Ink.cut(c, x0, y0, x1, y1, dp * 9, 14, ink.card);
            float end = x1 - tape * 1.35f, mid = y0 + tape * .72f;
            Ink.cut(c, x0 - dp * 5, y0 + tape * .20f, end, y0 + tape * 1.22f, dp * 7, 15, Ink.PINK);
            float room = end - x0;
            Ink.word(c, title, x0 + room / 2, mid, Ink.fit(title, room * .84f, tape * .46f), Ink.PLUM);
            super.dispatchDraw(c);
        }
    }
}
