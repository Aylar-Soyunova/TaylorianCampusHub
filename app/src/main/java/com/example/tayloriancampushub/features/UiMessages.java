package com.example.tayloriancampushub.features;

import android.app.Activity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public final class UiMessages {
    private UiMessages() { }
    public static void showError(Activity activity, String message) {
        new MaterialAlertDialogBuilder(activity)
                .setTitle("Please check your details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}


