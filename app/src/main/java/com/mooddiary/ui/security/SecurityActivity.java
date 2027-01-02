package com.mooddiary.ui.security;

import android.app.Activity;
import android.hardware.biometrics.BiometricPrompt;
import android.os.*;
import android.view.View;
import android.widget.*;
import com.mooddiary.R;
import com.mooddiary.security.*;

public class SecurityActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.md_security);
        PinManager pins = new PinManager(this);
        EditText field = findViewById(R.id.md_pin);
        View bio = findViewById(R.id.md_bio);
        if (!pins.hasPin()) ((TextView) findViewById(R.id.md_prompt)).setText(R.string.md_create_pin);
        bio.setVisibility(pins.hasPin() && Build.VERSION.SDK_INT >= 28 ? View.VISIBLE : View.GONE);
        findViewById(R.id.md_unlock).setOnClickListener(v -> {
            String pin = field.getText().toString();
            if (!pins.hasPin() && pin.length() >= 4) { pins.save(pin); open(); }
            else if (pins.hasPin() && pins.check(pin)) open();
            else field.setError(pins.isBlocked() ? "Patientez 30 secondes" : "Code invalide");
        });
        bio.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT < 28) return;
            new BiometricPrompt.Builder(this).setTitle("Déverrouiller le journal")
                    .setNegativeButton("Utiliser le PIN", getMainExecutor(), (d, w) -> { })
                    .build().authenticate(new CancellationSignal(), getMainExecutor(),
                            new BiometricPrompt.AuthenticationCallback() {
                                @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r) { open(); }
                                @Override public void onAuthenticationError(int code, CharSequence msg) {
                                    Toast.makeText(SecurityActivity.this, msg, Toast.LENGTH_SHORT).show();
                                }
                            });
        });
    }

    private void open() {
        BaseActivity.unlocked = true;
        finish();
    }

    @Override public void onBackPressed() { moveTaskToBack(true); }
}
