package pk.campusbite;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** A local operator lock for a supervised canteen terminal. */
final class StaffPin {
    private static final String DEFAULT_KDF = "PBKDF2WithHmacSHA256";
    private static final String NOUGAT_KDF = "PBKDF2WithHmacSHA1";
    private final SharedPreferences data;
    StaffPin(Context context) {
        data = context.getSharedPreferences("operator", Context.MODE_PRIVATE);
    }

    boolean configured() { return data.contains("verifier"); }

    void save(String pin) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        // Android 7 lacks the platform PBKDF2-HMAC-SHA256 implementation.
        String kdf = android.os.Build.VERSION.SDK_INT >= 26 ? DEFAULT_KDF : NOUGAT_KDF;
        data.edit().putString("kdf", kdf).putString("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
                .putString("verifier", Base64.encodeToString(derive(pin, salt, kdf), Base64.NO_WRAP)).apply();
    }

    boolean accepts(String pin) {
        if (!configured()) return false;
        byte[] salt = Base64.decode(data.getString("salt", ""), Base64.NO_WRAP);
        byte[] saved = Base64.decode(data.getString("verifier", ""), Base64.NO_WRAP);
        // Original CampusBite installations used SHA-256 and saved no algorithm key.
        String kdf = data.getString("kdf", DEFAULT_KDF);
        if (!DEFAULT_KDF.equals(kdf) && !NOUGAT_KDF.equals(kdf)) return false;
        boolean match = MessageDigest.isEqual(saved, derive(pin, salt, kdf));
        if (match && NOUGAT_KDF.equals(kdf) && android.os.Build.VERSION.SDK_INT >= 26) {
            save(pin);
        }
        return match;
    }

    private byte[] derive(String pin, byte[] salt, String kdf) {
        PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, 100000, 256);
        try {
            return SecretKeyFactory.getInstance(kdf).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Cannot verify staff access", ex);
        } finally { spec.clearPassword(); }
    }
}
