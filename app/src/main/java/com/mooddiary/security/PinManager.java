package com.mooddiary.security;

import android.content.*;
import android.util.Base64;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PinManager {
    private final SharedPreferences prefs;

    public PinManager(Context c) { prefs = c.getSharedPreferences("security", Context.MODE_PRIVATE); }

    public boolean hasPin() { return prefs.contains("hash"); }

    public void save(String pin) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String s = Base64.encodeToString(salt, Base64.NO_WRAP);
        prefs.edit().putString("salt", s).putString("hash", hash(pin, s)).apply();
    }

    /** Après 5 erreurs, attente de 30 secondes. */
    public boolean isBlocked() { return System.currentTimeMillis() < prefs.getLong("until", 0); }

    public boolean check(String pin) {
        if (isBlocked()) return false;
        if (hash(pin, prefs.getString("salt", "")).equals(prefs.getString("hash", null))) {
            prefs.edit().remove("fails").apply();
            return true;
        }
        int fails = prefs.getInt("fails", 0) + 1;
        SharedPreferences.Editor e = prefs.edit().putInt("fails", fails % 5);
        if (fails >= 5) e.putLong("until", System.currentTimeMillis() + 30000);
        e.apply();
        return false;
    }

    private static String hash(String pin, String salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), Base64.decode(salt, Base64.NO_WRAP), 60000, 256);
            return Base64.encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(spec).getEncoded(), Base64.NO_WRAP);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
