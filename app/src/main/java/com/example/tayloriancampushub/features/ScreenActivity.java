package com.example.tayloriancampushub.features;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.appbar.MaterialToolbar;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.SessionManager;
import com.example.tayloriancampushub.database.DatabaseHelper;

public abstract class ScreenActivity extends AppCompatActivity {
    protected DatabaseHelper db;

    @Override public void setContentView(int layoutResID) {
        View screen = getLayoutInflater().inflate(layoutResID, null, false);
        if (this instanceof AdminDashboardActivity || this instanceof OrganizerDashboardActivity ||
                this instanceof BoothOwnerDashboardActivity || this instanceof StudentActivity) {
            super.setContentView(screen);
            applyStatusBarInset(screen);
            return;
        }
        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackgroundColor(getColor(R.color.campus_canvas));

        MaterialToolbar backBar = new MaterialToolbar(this);
        backBar.setTitle("Back");
        backBar.setTitleTextColor(getColor(R.color.campus_ink));
        backBar.setBackgroundColor(getColor(R.color.campus_canvas));
        backBar.setNavigationContentDescription("Back to previous screen");
        Drawable backIcon = getDrawable(R.drawable.ic_arrow_back);
        if (backIcon != null) {
            backIcon = backIcon.mutate();
            backIcon.setTint(getColor(R.color.campus_blue));
            backBar.setNavigationIcon(backIcon);
        }
        backBar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        shell.addView(backBar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56)));
        shell.addView(screen, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        super.setContentView(shell);
        applyStatusBarInset(shell);
    }

    private void applyStatusBarInset(View root) {
        final int baseTop = root.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            int topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            view.setPadding(view.getPaddingLeft(), baseTop + topInset, view.getPaddingRight(), view.getPaddingBottom());
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override protected void onStart() { super.onStart(); if (db == null) db = new DatabaseHelper(this); }
    protected boolean allow(String... roles) { return SessionManager.requireRole(this, roles); }
    protected void toast(String message) { Toast toast = Toast.makeText(this, message, Toast.LENGTH_SHORT); toast.setGravity(android.view.Gravity.CENTER, 0, 0); toast.show(); }
    protected void open(Class<?> target) { startActivity(new Intent(this, target)); }
    protected void open(Class<?> target, String key, int value) { Intent i = new Intent(this, target); i.putExtra(key, value); startActivity(i); }
    protected void logout() { SessionManager.clear(this); Intent i = new Intent(this, AuthActivity.class); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); startActivity(i); finish(); }
}


