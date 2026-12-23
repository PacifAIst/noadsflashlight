/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.annotation.TargetApi;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Insets;
import android.graphics.SurfaceTexture;
import android.hardware.Camera;
import android.os.Bundle;
import android.util.SizeF;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.RemoteViews;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Everything that Android 2.3 has never heard of lives in here, in one small class per version. Old
 * phones never load a class that they would not understand, and new ones get what they expect.
 */
final class Compat {

    private Compat() {
    }

    @TargetApi(11)
    @SuppressWarnings("deprecation")
    static final class V11 {
        private static SurfaceTexture nowhere;

        static void previewNowhere(Camera camera) throws IOException {
            nowhere = new SurfaceTexture(0);
            camera.setPreviewTexture(nowhere);
        }
    }

    @TargetApi(16)
    @SuppressWarnings("deprecation")
    static final class V16 {
        static Bundle options(AppWidgetManager m, int id) {
            return m.getAppWidgetOptions(id);
        }

        static Notification notice(Context c, int icon, String title, String text, String action,
                PendingIntent open, PendingIntent off) {
            Notification.Builder b = android.os.Build.VERSION.SDK_INT >= 26
                    ? V26.builder(c) : new Notification.Builder(c).setPriority(Notification.PRIORITY_LOW);
            b.setSmallIcon(icon).setContentTitle(title).setContentText(text)
                    .setContentIntent(open).setOngoing(true).addAction(icon, action, off);
            if (android.os.Build.VERSION.SDK_INT >= 21) V21.dress(b);
            if (android.os.Build.VERSION.SDK_INT >= 31) V31.atOnce(b);
            return b.build();
        }
    }

    @TargetApi(19)
    @SuppressWarnings("deprecation")
    static final class V19 {
        static void fullScreen(Window w) {
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    @TargetApi(21)
    @SuppressWarnings("deprecation")
    static final class V21 {
        /** Status and navigation bars in the color of the paper, with icons that can be read on it. */
        static void bars(Window w, Ink ink) {
            int version = android.os.Build.VERSION.SDK_INT;
            boolean bright = ink == Ink.LIGHT;
            // Before Android 6 and 8 the icons are always white, so they need something dark behind.
            w.setStatusBarColor(version >= 23 || !bright ? ink.paper : Ink.PLUM);
            w.setNavigationBarColor(version >= 26 || !bright ? ink.paper : Ink.PLUM);
            if (version >= 30) {
                V30.barIcons(w, bright);
            } else if (version >= 23) {
                int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                        | (version >= 26 ? View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0);
                w.getDecorView().setSystemUiVisibility(bright ? light : 0);
            }
            if (version >= 29) V29.noScrim(w);
        }

        static void dress(Notification.Builder b) {
            b.setColor(Ink.PINK).setVisibility(Notification.VISIBILITY_PUBLIC)
                    .setCategory(Notification.CATEGORY_SERVICE);
        }
    }

    @TargetApi(26)
    static final class V26 {
        private static final String CHANNEL = "light";

        static Notification.Builder builder(Context c) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, c.getString(R.string.channel),
                    NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(false);
            ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(ch);
            return new Notification.Builder(c, CHANNEL);
        }

        static PendingIntent foreground(Context c, int code, Intent i, int flags) {
            return PendingIntent.getForegroundService(c, code, i, flags);
        }

        static void start(Context c, Intent i) {
            c.startForegroundService(i);
        }
    }

    @TargetApi(28)
    static final class V28 {
        static void intoTheNotch(Window w) {
            WindowManager.LayoutParams p = w.getAttributes();
            p.layoutInDisplayCutoutMode = android.os.Build.VERSION.SDK_INT >= 30
                    ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            w.setAttributes(p);
        }
    }

    @TargetApi(29)
    static final class V29 {
        static void noScrim(Window w) {
            w.setNavigationBarContrastEnforced(false);
        }
    }

    @TargetApi(30)
    static final class V30 {
        static void barIcons(Window w, boolean dark) {
            WindowInsetsController bars = w.getInsetsController();
            int both = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            if (bars != null) bars.setSystemBarsAppearance(dark ? both : 0, both);
        }

        static void fullScreen(Window w) {
            w.setDecorFitsSystemWindows(false);
            WindowInsetsController bars = w.getInsetsController();
            if (bars == null) return;
            bars.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            bars.hide(WindowInsets.Type.systemBars());
        }

        /** From Android 15 on we are drawn under the system bars, so step out of their way. */
        static void stepAside(final Insettable v) {
            ((View) v).setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override public WindowInsets onApplyWindowInsets(View view, WindowInsets all) {
                    Insets i = all.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    v.inset(i.left, i.top, i.right, i.bottom);
                    return all;
                }
            });
        }
    }

    /** A view that keeps its contents clear of bars and notches. */
    interface Insettable {
        void inset(int left, int top, int right, int bottom);
    }

    @TargetApi(31)
    @SuppressWarnings("deprecation")
    static final class V31 {
        static void atOnce(Notification.Builder b) {
            b.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE);
        }

        /** A widget painted once for every size it may have: upright, on its side, unfolded... */
        static RemoteViews everySize(Context c, Bundle options) {
            List<SizeF> sizes = options.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES);
            Map<SizeF, RemoteViews> each = new HashMap<>();
            if (sizes != null) {
                for (SizeF s : sizes) {
                    if (each.size() < 16) each.put(s, Widget.paint(c, s.getWidth(), s.getHeight())); // 16 is the limit
                }
            }
            return each.isEmpty() ? null : new RemoteViews(each);
        }
    }

    @TargetApi(34)
    static final class V34 {
        static void raise(Service s, int id, Notification n) {
            s.startForeground(id, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        }
    }
}
