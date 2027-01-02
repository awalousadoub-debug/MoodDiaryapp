package com.mooddiary.security;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import com.mooddiary.ui.security.SecurityActivity;

/** Gestion des accès : reverrouille quand l'application passe en arrière-plan. */
public class BaseActivity extends Activity {
    public static boolean unlocked;
    private static int visible;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
    }

    @Override protected void onStart() {
        super.onStart();
        visible++;
        if (!unlocked) startActivity(new Intent(this, SecurityActivity.class));
    }

    @Override protected void onStop() {
        super.onStop();
        if (--visible == 0 && !isChangingConfigurations()) unlocked = false;
    }
}
