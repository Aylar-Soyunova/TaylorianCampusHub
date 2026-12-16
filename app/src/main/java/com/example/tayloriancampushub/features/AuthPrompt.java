package com.example.tayloriancampushub.features;

import android.app.Activity;
import android.content.Intent;
import androidx.appcompat.app.AlertDialog;

public final class AuthPrompt {
    private AuthPrompt() { }

    public static void showLoginRequired(Activity activity) {
        new AlertDialog.Builder(activity)
                .setTitle("Log in to continue")
                .setMessage("Log in to view your activity and profile.")
                .setPositiveButton("Log in", (dialog, which) -> open(activity, false))
                .setNegativeButton("Exit", null)
                .show();
    }
    public static void showForApplication(Activity activity, String action, int itemId) {
        new AlertDialog.Builder(activity)
                .setTitle("Sign in to apply")
                .setMessage("Create an account or log in to continue with this application.")
                .setPositiveButton("Register", (dialog, which) -> open(activity, true, action, itemId))
                .setNegativeButton("Log in", (dialog, which) -> open(activity, false, action, itemId))
                .setNeutralButton("Cancel", null)
                .show();
    }

    private static void open(Activity activity, boolean register) {
        open(activity, register, null, -1);
    }

    private static void open(Activity activity, boolean register, String action, int itemId) {
        Intent intent = new Intent(activity, AuthActivity.class);
        intent.putExtra(AuthActivity.EXTRA_REGISTER, register);
        if (action != null) {
            intent.putExtra(AuthActivity.EXTRA_CONTINUE_ACTION, action);
            intent.putExtra(AuthActivity.EXTRA_CONTINUE_ID, itemId);
        }
        activity.startActivity(intent);
    }
}

