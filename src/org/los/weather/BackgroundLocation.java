// SPDX-FileCopyrightText: The LineageOS Project
// SPDX-License-Identifier: Apache-2.0
package org.los.weather;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.PackageManager;

/**
 * Location access while the app is closed, without it the background updates stay at the last
 * place. Android only grants it separately, after the access while the app is in use.
 */
final class BackgroundLocation {
    static final int REQUEST = 2;

    private static final String ASKED = "background_location_asked";

    private BackgroundLocation() {}

    static boolean granted(Context c) {
        return c.checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    static boolean missing(Context c) {
        return !Prefs.manualLocation(c) && Locator.hasPermission(c) && !granted(c);
    }

    /** Asks when the app opens, only the first time. */
    static void askOnce(Activity a) {
        if (!Prefs.get(a).getBoolean(ASKED, false)) ask(a);
    }

    /** Explains what it is for, then opens the system's permission screen. */
    static void ask(Activity a) {
        if (!missing(a) || a.isFinishing()) return;
        Prefs.get(a).edit().putBoolean(ASKED, true).apply();
        new AlertDialog.Builder(a)
                .setTitle(R.string.background_location)
                .setMessage(a.getString(R.string.background_location_message,
                        a.getPackageManager().getBackgroundPermissionOptionLabel()))
                .setPositiveButton(R.string.background_location_continue, (d, w) ->
                        a.requestPermissions(new String[] {
                                Manifest.permission.ACCESS_BACKGROUND_LOCATION}, REQUEST))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
