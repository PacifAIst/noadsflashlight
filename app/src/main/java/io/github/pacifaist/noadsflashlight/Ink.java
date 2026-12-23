/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

/**
 * Two inks, one sheet of paper and a pair of scissors. The app and its widgets are drawn with this
 * and nothing else. There is not one picture in the interface, so it weighs next to nothing and
 * looks sharp on any screen.
 */
final class Ink {

    static final int GOLD = 0xFFF3CD6B, PINK = 0xFFF2A7BF, PLUM = 0xFF24142B;

    static final Ink DARK = new Ink(0xFF1B1220, 0xFF2F2138, 0xFFFFF3F6, 0xFFCDAFC2);
    static final Ink LIGHT = new Ink(0xFFFFFFFF, 0xFFFCE8EE, 0xFF2B1730, 0xFF755069);

    // Icons
    static final int NONE = 0, POWER = 1, SUN = 2, MOON = 3, INFO = 4, HEART = 5, MEGAPHONE = 6, CLOCK = 7,
            BOLT = 8, PHONE = 9, MORSE = 10, CROSS = 11;

    /** The background, things that are switched off, words, and quieter words. */
    final int paper, card, text, soft;

    private Ink(int paper, int card, int text, int soft) {
        this.paper = paper;
        this.card = card;
        this.text = text;
        this.soft = soft;
    }

    // Tools. They are shared, so draw on the main thread only.

    private static final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint type = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private static final Path path = new Path();
    private static final RectF box = new RectF();
    private static Typeface strike;

    /** Height of a capital letter for a text size of 1. */
    static final float CAP = 0.72f;

    /** Protest Strike, by Octavio Pardo: letters taken from protest signs. */
    static Typeface letters(Context c) {
        if (strike == null) {
            try {
                strike = Typeface.createFromAsset(c.getAssets(), "strike.ttf");
            } catch (RuntimeException e) {
                strike = Typeface.DEFAULT_BOLD;
            }
            type.setTypeface(strike);
            type.setTextAlign(Paint.Align.CENTER);
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeCap(Paint.Cap.ROUND);
            line.setStrokeJoin(Paint.Join.ROUND);
        }
        return strike;
    }

    // Paper

    /** Cut with scissors, not with a ruler: every corner is a little off, always in the same way. */
    static void cut(Canvas c, float l, float t, float r, float b, float slip, int seed, int color) {
        shape(l, t, r, b, slip, seed);
        fill.setColor(color);
        c.drawPath(path, fill);
    }

    static void outline(Canvas c, float l, float t, float r, float b, float slip, int seed, float width, int color) {
        shape(l, t, r, b, slip, seed);
        line.setStrokeWidth(width);
        line.setColor(color);
        c.drawPath(path, line);
    }

    private static void shape(float l, float t, float r, float b, float slip, int seed) {
        path.rewind();
        path.moveTo(l + slip * chance(seed, 1), t + slip * chance(seed, 2));
        path.lineTo(r - slip * chance(seed, 3), t + slip * chance(seed, 4));
        path.lineTo(r - slip * chance(seed, 5), b - slip * chance(seed, 6));
        path.lineTo(l + slip * chance(seed, 7), b - slip * chance(seed, 8));
        path.close();
    }

    /** A beam that opens upwards: the full width at the top, foot wide at the bottom. */
    static void beam(Canvas c, float w, float h, float foot, float slip, int color) {
        path.rewind();
        path.moveTo(0, slip);
        path.lineTo(w, 0);
        path.lineTo((w + foot) / 2, h);
        path.lineTo((w - foot) / 2, h);
        path.close();
        fill.setColor(color);
        c.drawPath(path, fill);
    }

    static void disc(Canvas c, float x, float y, float radius, int color) {
        fill.setColor(color);
        c.drawCircle(x, y, radius, fill);
    }

    static void ring(Canvas c, float x, float y, float radius, float width, int color) {
        line.setStrokeWidth(width);
        line.setColor(color);
        c.drawCircle(x, y, radius, line);
    }

    private static float chance(int seed, int i) {
        int x = (seed * 31 + i) * 0x45D9F3B;
        x ^= x >>> 16;
        return (x & 255) / 255f;
    }

    // Words

    /** The largest text size at which s fits in a box that is this wide and has room for capitals this tall. */
    static float fit(String s, float width, float cap) {
        type.setTextSize(100);
        return Math.min(100 * width / Math.max(1, type.measureText(s)), cap / CAP);
    }

    static float width(String s, float size) {
        type.setTextSize(size);
        return type.measureText(s);
    }

    /** Centered on x, and on y by the height of the capitals. */
    static void word(Canvas c, String s, float x, float y, float size, int color) {
        type.setTextSize(size);
        type.setColor(color);
        c.drawText(s, x, y + size * CAP / 2, type);
    }

    // Icons. They all fit in a square with side s, centered on x, y.

    static void icon(Canvas c, int which, float x, float y, float s, int color, int behind) {
        float r = s / 2;
        fill.setColor(color);
        line.setColor(color);
        line.setStrokeWidth(s * .11f);
        path.rewind();
        switch (which) {
            case POWER:
                line.setStrokeWidth(s * .13f);
                box.set(x - r * .86f, y - r * .74f, x + r * .86f, y + r * .98f);
                c.drawArc(box, -55, 290, false, line);
                c.drawLine(x, y - r * .92f, x, y + r * .06f, line);
                break;
            case SUN:
                c.drawCircle(x, y, r * .42f, fill);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    float dx = (float) Math.cos(a) * r, dy = (float) Math.sin(a) * r;
                    c.drawLine(x + dx * .70f, y + dy * .70f, x + dx * .92f, y + dy * .92f, line);
                }
                break;
            case MOON:
                c.drawCircle(x - r * .04f, y + r * .04f, r * .84f, fill);
                fill.setColor(behind);
                c.drawCircle(x + r * .36f, y - r * .30f, r * .70f, fill);
                break;
            case INFO:
                c.drawCircle(x, y, r * .95f, fill);
                fill.setColor(behind);
                c.drawCircle(x, y - r * .46f, r * .15f, fill);
                line.setColor(behind);
                line.setStrokeWidth(s * .12f);
                c.drawLine(x, y - r * .06f, x, y + r * .50f, line);
                break;
            case HEART:
                path.moveTo(x, y + r * .86f);
                path.cubicTo(x - r * 1.55f, y - r * .20f, x - r * .62f, y - r * 1.28f, x, y - r * .42f);
                path.cubicTo(x + r * .62f, y - r * 1.28f, x + r * 1.55f, y - r * .20f, x, y + r * .86f);
                path.close();
                c.drawPath(path, fill);
                break;
            case MEGAPHONE:
                path.moveTo(x - r * .95f, y - r * .22f);
                path.lineTo(x - r * .42f, y - r * .30f);
                path.lineTo(x + r * .42f, y - r * .84f);
                path.lineTo(x + r * .42f, y + r * .62f);
                path.lineTo(x - r * .20f, y + r * .24f);
                path.lineTo(x - r * .06f, y + r * .86f);
                path.lineTo(x - r * .44f, y + r * .86f);
                path.lineTo(x - r * .60f, y + r * .22f);
                path.lineTo(x - r * .95f, y + r * .20f);
                path.close();
                c.drawPath(path, fill);
                line.setStrokeWidth(s * .09f);
                c.drawLine(x + r * .68f, y - r * .10f, x + r * .95f, y - r * .10f, line);
                c.drawLine(x + r * .66f, y - r * .48f, x + r * .88f, y - r * .66f, line);
                c.drawLine(x + r * .66f, y + r * .28f, x + r * .88f, y + r * .46f, line);
                break;
            case CLOCK:
                c.drawCircle(x, y, r * .84f, line);
                c.drawLine(x, y, x, y - r * .48f, line);
                c.drawLine(x, y, x + r * .36f, y + r * .14f, line);
                break;
            case BOLT:
                path.moveTo(x + r * .22f, y - r);
                path.lineTo(x - r * .62f, y + r * .16f);
                path.lineTo(x - r * .06f, y + r * .16f);
                path.lineTo(x - r * .24f, y + r);
                path.lineTo(x + r * .62f, y - r * .22f);
                path.lineTo(x + r * .06f, y - r * .22f);
                path.close();
                c.drawPath(path, fill);
                break;
            case PHONE: // shining to both sides
                box.set(x - r * .42f, y - r * .90f, x + r * .42f, y + r * .90f);
                c.drawRoundRect(box, r * .18f, r * .18f, line);
                box.set(x - r * .18f, y - r * .62f, x + r * .18f, y + r * .62f);
                c.drawRect(box, fill);
                line.setStrokeWidth(s * .08f);
                for (int i = -1; i <= 1; i++) {
                    c.drawLine(x + r * .74f, y + r * .42f * i, x + r * 1.02f, y + r * .54f * i, line);
                    c.drawLine(x - r * .74f, y + r * .42f * i, x - r * 1.02f, y + r * .54f * i, line);
                }
                break;
            case MORSE: // three dots, three dashes, three dots
                for (int row = -1; row <= 1; row++) {
                    for (int i = -1; i <= 1; i++) {
                        float mid = x + i * r * .76f, half = r * (row == 0 ? .27f : .17f);
                        box.set(mid - half, y + row * r * .62f - r * .17f, mid + half, y + row * r * .62f + r * .17f);
                        c.drawRect(box, fill);
                    }
                }
                break;
            case CROSS:
                line.setStrokeWidth(s * .14f);
                c.drawLine(x - r * .62f, y - r * .62f, x + r * .62f, y + r * .62f, line);
                c.drawLine(x + r * .62f, y - r * .62f, x - r * .62f, y + r * .62f, line);
                break;
            default:
        }
    }

    /** An icon with its label underneath, in the middle of a w by h card. */
    static void stack(Canvas c, int icon, String label, float x, float y, float w, float h, float size, int color, int behind) {
        float art = Math.min(h * .36f, w * .42f), cap = size * CAP, gap = h * .11f;
        float top = y - (art + gap + cap) / 2;
        icon(c, icon, x, top + art / 2, art, color, behind);
        word(c, label, x, top + art + gap + cap / 2, size, color);
    }
}
