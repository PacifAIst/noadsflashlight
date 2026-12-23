/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

/**
 * Keeps the light on when you leave the app or the screen goes dark. It runs only while the LED is
 * on, says so in a notification, and stops as soon as the light does.
 */
public final class LightService extends Service {

    private static final int NOTICE = 1;

    private static LightService live;

    /** What a tap on a widget does. */
    static PendingIntent onTap(Context c, int button) {
        Intent i = new Intent(c, LightService.class).putExtra(Main.BUTTON, button);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
        return Build.VERSION.SDK_INT >= 26
                ? Compat.V26.foreground(c, button, i, flags)
                : PendingIntent.getService(c, button, i, flags);
    }

    /** Starts or stops the service to match the light. */
    static void sync(Context c) {
        boolean need = Light.get(c).needsService();
        if (live != null) {
            if (need) live.raise();
            else live.leave();
        } else if (need) {
            Intent i = new Intent(c, LightService.class);
            try {
                c.startService(i);
            } catch (RuntimeException inBackground) {
                try {
                    if (Build.VERSION.SDK_INT >= 26) Compat.V26.start(c, i);
                } catch (RuntimeException refused) {
                    // Then the light stays on for as long as Android lets the app live.
                }
            }
        }
    }

    @Override public int onStartCommand(Intent i, int flags, int id) {
        // Android wants to see the notification before anything else, even if we are here to switch off.
        live = this;
        raise();
        Light light = Light.get(this);
        int button = i == null ? 0 : i.getIntExtra(Main.BUTTON, 0);
        if (button != 0) light.tap(button);
        if (!light.needsService() && live == this) leave();
        return START_NOT_STICKY;
    }

    private void raise() {
        try {
            if (Build.VERSION.SDK_INT >= 34) Compat.V34.raise(this, NOTICE, notice());
            else startForeground(NOTICE, notice());
        } catch (RuntimeException refused) {
            // Not allowed from the background. The light works all the same.
        }
    }

    private void leave() {
        live = null;
        stopForeground(true);
        stopSelf();
    }

    /** Swiping the app away means "I am done". */
    @Override public void onTaskRemoved(Intent root) {
        Light.get(this).set(Light.OFF);
    }

    @Override public void onDestroy() {
        if (live != this) return;
        live = null;
        Light.get(this).set(Light.OFF);
    }

    @Override public IBinder onBind(Intent i) {
        return null;
    }

    @SuppressWarnings("deprecation")
    private Notification notice() {
        int flags = Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0;
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, Main.class), flags);
        String title = getString(R.string.notice), text = getString(R.string.notice_text);
        if (Build.VERSION.SDK_INT >= 16) {
            return Compat.V16.notice(this, R.drawable.ic_light, title, text, getString(R.string.turn_off),
                    open, onTap(this, Light.TORCH));
        }
        Notification n = new Notification(R.drawable.ic_light, title, 0);
        n.flags |= Notification.FLAG_ONGOING_EVENT;
        try {
            // Gone from today's SDK, but it is what these phones have.
            Notification.class.getMethod("setLatestEventInfo", Context.class, CharSequence.class,
                    CharSequence.class, PendingIntent.class).invoke(n, this, title, text, open);
        } catch (Exception e) {
            n.contentIntent = open;
        }
        return n;
    }
}
