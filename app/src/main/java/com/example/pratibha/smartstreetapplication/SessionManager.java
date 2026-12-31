package com.example.pratibha.smartstreetapplication;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

final class SessionManager {
    private static final String PREFS = "smartstreet_session";
    private static final String KEY_USER = "user";
    private static final String KEY_LOGGED_IN = "logged_in";
    private static final String KEY_FAILED = "failed_attempts";
    private static final String KEY_LOCKOUT = "lockout_until";
    static final int MAX_FAILED_ATTEMPTS = 5;
    static final long LOCKOUT_MS = 30000L;

    private SessionManager() {
    }

    static void start(Context context, String username) {
        prefs(context).edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_USER, username)
                .putInt(KEY_FAILED, 0)
                .putLong(KEY_LOCKOUT, 0L)
                .apply();
    }

    static void end(Context context) {
        prefs(context).edit().clear().apply();
    }

    static boolean isLoggedIn(Context context) {
        return prefs(context).getBoolean(KEY_LOGGED_IN, false);
    }

    static boolean requireLogin(Activity activity) {
        if (isLoggedIn(activity)) {
            return true;
        }
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
        return false;
    }

    static boolean isPasswordValid(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        return hasLetter && hasDigit;
    }

    static boolean isLockedOut(Context context) {
        return prefs(context).getLong(KEY_LOCKOUT, 0L) > System.currentTimeMillis();
    }

    static void recordFailedLogin(Context context) {
        int attempts = prefs(context).getInt(KEY_FAILED, 0) + 1;
        SharedPreferences.Editor editor = prefs(context).edit().putInt(KEY_FAILED, attempts);
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            editor.putLong(KEY_LOCKOUT, System.currentTimeMillis() + LOCKOUT_MS);
            editor.putInt(KEY_FAILED, 0);
        }
        editor.apply();
    }

    static void recordSuccessfulLogin(Context context) {
        prefs(context).edit().putInt(KEY_FAILED, 0).putLong(KEY_LOCKOUT, 0L).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
