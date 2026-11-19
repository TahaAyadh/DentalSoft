package ma.dentalsoft.admin.security;
import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Base64;

public class PBKDF2_Integration implements PasswordHasher{
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String FORMAT = "pbkdf2-sha256-hmac-sha256";

    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;

    private final SecureRandom random = new SecureRandom();
    private final byte[] pepper;

    public PBKDF2_Integration(byte[] pepper) {
        if (pepper == null || pepper.length < 32) {
            throw new IllegalArgumentException(
                    "Le pepper doit contenir au moins 32 octets."
            );
        }
        this.pepper = pepper.clone();
    }

    public static PBKDF2_Integration fromEnvironment() {
        String value = System.getenv("DENTALSOFT_PEPPER");

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Variable DENTALSOFT_PEPPER manquante."
            );
        }

        return new PBKDF2_Integration(
                Base64.getDecoder().decode(value)
        );
    }

    @Override
    public String hash(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Mot de passe vide.");
        }

        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);

        byte[] result = derive(password, salt, ITERATIONS);

        return FORMAT + "$"
                + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(result);
    }

    @Override
    public boolean verify(String password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }

        try {
            String[] parts = storedHash.split("\\$", -1);

            if (parts.length != 4 || !FORMAT.equals(parts[0])) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            // Refuser les paramètres anormaux.
            if (iterations < 100_000 || iterations > 2_000_000) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);

            if (salt.length != SALT_BYTES || expected.length != 32) {
                return false;
            }

            byte[] actual = derive(password, salt, iterations);

            return MessageDigest.isEqual(actual, expected);

        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private byte[] derive(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                KEY_BITS
        );

        byte[] derivedKey = null;

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            derivedKey = factory.generateSecret(spec).getEncoded();

            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(pepper, HMAC_ALGORITHM));

            return mac.doFinal(derivedKey);

        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(
                    "Erreur de dérivation du mot de passe.",
                    exception
            );
        } finally {
            spec.clearPassword();

            if (derivedKey != null) {
                Arrays.fill(derivedKey, (byte) 0);
            }
        }
    }
}
