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
    public static void showForApplication(Activity activity) {
        new AlertDialog.Builder(activity)
                .setTitle("Sign in to apply")
                .setMessage("Create an account or log in to submit an application.")
                .setPositiveButton("Register", (dialog, which) -> open(activity, true))
                .setNegativeButton("Log in", (dialog, which) -> open(activity, false))
                .setNeutralButton("Cancel", null)
                .show();
    }

    private static void open(Activity activity, boolean register) {
        Intent intent = new Intent(activity, AuthActivity.class);
        intent.putExtra(AuthActivity.EXTRA_REGISTER, register);
        activity.startActivity(intent);
    }
}