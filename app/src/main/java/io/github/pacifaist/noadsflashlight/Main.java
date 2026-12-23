/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.SeekBar;

/** Connects the buttons to the light. No splash, no welcome tour, no "rate us". */
public final class Main extends Activity implements Light.Watcher, View.OnClickListener,
        View.OnLongClickListener, SeekBar.OnSeekBarChangeListener {

    /** Which button a shortcut or a widget stands for: one of the modes in {@link Light}. */
    static final String BUTTON = "button";

    private Light light;
    private Deck deck;
    private Glow glow;
    private Dialog protest;
    private SharedPreferences memory;

    @Override protected void onCreate(Bundle old) {
        super.onCreate(old);
        memory = getSharedPreferences("look", MODE_PRIVATE);
        light = Light.get(this);
        deck = new Deck(this);
        View[] buttons = {deck.power, deck.sos, deck.strobe, deck.screen, deck.timer, deck.theme, deck.about, deck.corner};
        for (View b : buttons) b.setOnClickListener(this);
        deck.sign.setOnLongClickListener(this);
        deck.dial.setOnSeekBarChangeListener(this);
        setContentView(deck);
        if (Build.VERSION.SDK_INT >= 30) Compat.V30.stepAside(deck);
        dress();
        if (old == null) obey(getIntent());
    }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        obey(i);
    }

    /** A shortcut or a widget can ask for a mode. */
    private void obey(Intent i) {
        int button = i == null ? 0 : i.getIntExtra(BUTTON, 0);
        if (button >= Light.TORCH && button <= Light.SCREEN) light.set(button);
    }

    @Override protected void onStart() {
        super.onStart();
        light.watch(this);
        onLight(false);
    }

    @Override protected void onStop() {
        super.onStop();
        deck.removeCallbacks(second);
        light.watch(null);
        if (light.onScreen()) light.set(Light.OFF); // nobody is looking at the lamp any more
        closeGlow();
    }

    @Override protected void onDestroy() {
        if (protest != null) protest.dismiss();
        super.onDestroy();
    }

    // Looks

    /** Dark until you say otherwise: most people open a flashlight in the dark. */
    private boolean dark() {
        return memory.getBoolean("dark", true);
    }

    private void dress() {
        Ink ink = dark() ? Ink.DARK : Ink.LIGHT;
        deck.dress(ink);
        deck.mode(light.mode());
        if (Build.VERSION.SDK_INT >= 21) Compat.V21.bars(getWindow(), ink.paper, ink == Ink.LIGHT);
    }

    // The light has changed

    @Override public void onLight(boolean blink) {
        int mode = light.mode();
        if (light.onScreen()) {
            if (glow == null) {
                glow = new Glow(this);
                glow.show();
            } else if (blink) {
                glow.blink();
            } else {
                glow.update();
            }
        } else {
            closeGlow();
        }
        // The sign flashes along with SOS. Not with the strobe: one is enough.
        deck.lamp(mode == Light.SOS || mode == Light.SHOUT ? light.lit() : mode != Light.OFF);
        if (blink) return;
        deck.mode(mode);
        deck.timer(light.minutes(), light.left());
        dial(mode);
        deck.removeCallbacks(second);
        if (light.left() >= 0) deck.postDelayed(second, 1000);
    }

    private final Runnable second = new Runnable() {
        @Override public void run() {
            deck.timer(light.minutes(), light.left());
            if (light.left() > 0) deck.postDelayed(this, 1000);
        }
    };

    private void dial(int mode) {
        if (mode == Light.STROBE) {
            deck.dial.setMax(Light.FASTEST - 1);
            deck.dial.setProgress(light.speed() - 1);
            deck.dial.say(getString(R.string.speed), getString(R.string.speed_warning),
                    getString(R.string.speed_value, light.speed()));
        } else if (light.levels() > 1) {
            deck.dial.setMax(light.levels() - 1);
            deck.dial.setProgress(light.level() - 1);
            deck.dial.say(getString(R.string.brightness), getString(R.string.brightness), "");
        }
        deck.showDial(mode == Light.STROBE || light.levels() > 1);
    }

    private void closeGlow() {
        if (glow != null) glow.dismiss();
        glow = null;
    }

    // Fingers

    @Override public void onClick(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        if (v == deck.power) light.tap(Light.TORCH);
        else if (v == deck.sos) light.tap(Light.SOS);
        else if (v == deck.strobe) light.tap(Light.STROBE);
        else if (v == deck.screen) light.tap(Light.SCREEN);
        else if (v == deck.timer) light.nextTimer();
        else if (v == deck.corner) Edition.corner(this);
        else if (v == deck.theme) flip();
        else if (v == deck.about) {
            protest = new Protest(this, dark() ? Ink.DARK : Ink.LIGHT);
            protest.show();
        }
    }

    private void flip() {
        memory.edit().putBoolean("dark", !dark()).apply();
        dress();
    }

    /** Press and hold the sign, and the light says NO ADS in Morse until you switch it off. */
    @Override public boolean onLongClick(View v) {
        light.set(Light.SHOUT);
        return true;
    }

    @Override public void onProgressChanged(SeekBar bar, int progress, boolean byUser) {
        if (!byUser) return;
        if (light.mode() == Light.STROBE) {
            light.speed(progress + 1);
            dial(Light.STROBE);
        } else {
            light.level(progress + 1);
        }
    }

    @Override public void onStartTrackingTouch(SeekBar bar) {
    }

    @Override public void onStopTrackingTouch(SeekBar bar) {
    }
}
