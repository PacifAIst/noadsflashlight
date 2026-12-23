/*
 * NO ADS FLASHLIGHT - LINTERNA SIN ANUNCIOS
 * Copyright (C) 2026 PacifAIst
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.pacifaist.noadsflashlight;

/** The same widget, four cells wide from the start, for launchers that cannot stretch the small one. */
public final class WidgetRow extends Widget {

    @Override int usual() {
        return ROW;
    }
}
