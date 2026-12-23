/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Build;
import android.os.Bundle;
import android.widget.RemoteViews;

/**
 * The home screen widget. Small, it is one big button. Stretch it and SOS, strobe and screen show
 * up; stretch it more and you get the sign as well. It is painted with the same ink as the app.
 */
public class Widget extends AppWidgetProvider {

    /** How wide it is, in dp, until the launcher says otherwise. */
    static final int ONE = 64, ROW = 290, HIGH = 64;

    int usual() {
        return ONE;
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) draw(c, m, id, usual());
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
        draw(c, m, id, usual());
    }

    /** Repaints every widget there is. */
    static void refresh(Context c) {
        try {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            if (m == null) return;
            for (int id : m.getAppWidgetIds(new ComponentName(c, Widget.class))) draw(c, m, id, ONE);
            for (int id : m.getAppWidgetIds(new ComponentName(c, WidgetRow.class))) draw(c, m, id, ROW);
        } catch (RuntimeException e) {
            // A launcher in a bad mood must never get in the way of the light.
        }
    }

    private static void draw(Context c, AppWidgetManager m, int id, int usual) {
        float w = usual, h = HIGH;
        if (Build.VERSION.SDK_INT >= 16) {
            Bundle o = Compat.V16.options(m, id);
            RemoteViews all = Build.VERSION.SDK_INT >= 31 ? Compat.V31.everySize(c, o) : null;
            if (all != null) {
                m.updateAppWidget(id, all);
                return;
            }
            // A phone held upright shows the widget at its narrowest and tallest.
            int narrow = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
            int tall = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
            if (narrow > 0 && tall > 0) {
                w = narrow;
                h = tall;
            }
        }
        m.updateAppWidget(id, paint(c, w, h));
    }

    static RemoteViews paint(Context c, float w, float h) {
        Light light = Light.get(c);
        boolean row = w >= 150, tall = row && h >= 110;
        RemoteViews v = new RemoteViews(c.getPackageName(),
                tall ? R.layout.widget_tall : row ? R.layout.widget_row : R.layout.widget_one);
        // Enough pixels to look sharp, and few enough for Android to pass them to the launcher.
        float px = Math.min(3, c.getResources().getDisplayMetrics().density);
        w = (w - 4) * px;
        h = (h - 4) * px;
        int mode = light.mode();
        if (tall) {
            v.setImageViewBitmap(R.id.light, big(c, w, h * .6f, px, mode != Light.OFF));
        } else {
            v.setImageViewBitmap(R.id.light, small(c, row ? w / 4 : w, h, px, 1, Ink.POWER, null, mode != Light.OFF));
        }
        v.setOnClickPendingIntent(R.id.light, tap(c, light, Light.TORCH));
        if (!row) return v;
        float each = tall ? w / 3 : w / 4, high = tall ? h * .4f : h;
        v.setImageViewBitmap(R.id.sos, small(c, each, high, px, 2, Ink.MORSE, c.getString(R.string.sos), mode == Light.SOS));
        v.setImageViewBitmap(R.id.strobe, small(c, each, high, px, 3, Ink.BOLT, c.getString(R.string.strobe), mode == Light.STROBE));
        v.setImageViewBitmap(R.id.screen, small(c, each, high, px, 4, Ink.PHONE, c.getString(R.string.screen), mode == Light.SCREEN));
        v.setOnClickPendingIntent(R.id.sos, tap(c, light, Light.SOS));
        v.setOnClickPendingIntent(R.id.strobe, tap(c, light, Light.STROBE));
        v.setOnClickPendingIntent(R.id.screen, tap(c, light, Light.SCREEN));
        return v;
    }

    /** The screen can only shine with the app open. Everything else happens without leaving home. */
    private static PendingIntent tap(Context c, Light light, int button) {
        if (button != Light.SCREEN && light.hasLed()) return LightService.onTap(c, button);
        Intent i = new Intent(c, Main.class).putExtra(Main.BUTTON, button).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(c, 10 + button, i,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
    }

    /** One sticker: plum when it is off, gold when it is on. */
    static Bitmap small(Context c, float w, float h, float px, int seed, int icon, String label, boolean on) {
        Bitmap b = sheet(w, h);
        Canvas k = new Canvas(b);
        Ink.letters(c);
        float gap = 2 * px, x = w / 2, y = h / 2;
        int fill = on ? Ink.GOLD : Ink.DARK.paper, front = on ? Ink.PLUM : Ink.DARK.text;
        Ink.cut(k, gap, gap, w - gap, h - gap, Math.min(h * .09f, 6 * px), seed, fill);
        if (label == null) {
            float r = Math.min(w, h) * .34f;
            Ink.disc(k, x, y, r, on ? Ink.PLUM : Ink.PINK);
            Ink.icon(k, icon, x, y, r * 1.05f, on ? Ink.GOLD : Ink.PLUM, 0);
        } else {
            Ink.stack(k, icon, label, x, y, w, h, Ink.fit(label, w * .74f, h * .17f), front, fill);
        }
        return b;
    }

    /** The big button with the sign next to it. */
    static Bitmap big(Context c, float w, float h, float px, boolean on) {
        Bitmap b = sheet(w, h);
        Canvas k = new Canvas(b);
        Ink.letters(c);
        float gap = 2 * px, r = h * .33f, x = h * .56f, y = h / 2;
        Ink.cut(k, gap, gap, w - gap, h - gap, Math.min(h * .09f, 6 * px), 9, on ? Ink.GOLD : Ink.DARK.paper);
        Ink.disc(k, x, y, r, on ? Ink.PLUM : Ink.PINK);
        Ink.icon(k, Ink.POWER, x, y, r * 1.05f, on ? Ink.GOLD : Ink.PLUM, 0);
        String[] lines = {c.getString(R.string.sign_1), c.getString(R.string.sign_2), c.getString(R.string.sign_3)};
        float from = x + r + h * .14f, room = w - from - h * .16f;
        k.translate(from, 0);
        Sign.write(k, lines, room, h, room, h, on ? Ink.PLUM : Ink.DARK.text);
        return b;
    }

    private static Bitmap sheet(float w, float h) {
        return Bitmap.createBitmap(Math.max(1, Math.round(w)), Math.max(1, Math.round(h)), Bitmap.Config.ARGB_8888);
    }
}
