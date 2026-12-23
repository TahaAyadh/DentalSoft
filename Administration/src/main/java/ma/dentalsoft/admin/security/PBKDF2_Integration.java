
package ma.dentalsoft.admin.security;

import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public final class PBKDF2_Integration implements PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String FORMAT = "pbkdf2-sha256-hmac-sha256";

    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final int MIN_PEPPER_BYTES = 32;
    private static final int MAX_ITERATIONS = 2_000_000;

    private final SecureRandom random = new SecureRandom();
    private final byte[] pepper;

    public PBKDF2_Integration(byte[] pepper) {

        if (pepper == null || pepper.length < MIN_PEPPER_BYTES) {
            throw new IllegalArgumentException(
                    "Le pepper doit contenir au moins 32 octets."
            );
        }

        this.pepper = pepper.clone();
    }

    public static PBKDF2_Integration fromEnvironment() {

        String value = System.getenv("DENTALSOFT_PEPPER");

        if (value == null || value.isBlank()) {
            try {
                value = Files.readString(Path.of(".dentalsoft-pepper"));
            } catch (NoSuchFileException e) {
                throw new IllegalStateException(
                        "Configure DENTALSOFT_PEPPER ou ajoute .dentalsoft-pepper " +
                                "dans le répertoire de travail.", e);
            } catch (IOException e) {
                throw new IllegalStateException(
                        "Impossible de lire .dentalsoft-pepper.", e);
            }
        }

        try {
            byte[] decoded = Base64.getDecoder().decode(value.trim());

            try {
                return new PBKDF2_Integration(decoded);
            } finally {
                Arrays.fill(decoded, (byte) 0);
            }

        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Le pepper doit être une valeur Base64 " +
                            "valide représentant au moins 32 octets.",
                    e
            );
        }
    }

    @Override
    public String hash(String password) {

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Mot de passe obligatoire."
            );
        }

        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);

        byte[] result = derive(password, salt, ITERATIONS);

        try {
            return FORMAT + "$"
                    + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(result);
        } finally {
            Arrays.fill(result, (byte) 0);
            Arrays.fill(salt, (byte) 0);
        }
    }

    @Override
    public boolean verify(String password, String storedHash) {

        if (password == null || storedHash == null) {
            return false;
        }

        byte[] salt = null;
        byte[] expected = null;
        byte[] actual = null;

        try {
            String[] parts = storedHash.split("\\$", -1);

            if (parts.length != 4 || !FORMAT.equals(parts[0])) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 100_000 || iterations > MAX_ITERATIONS) {
                return false;
            }

            salt = Base64.getDecoder().decode(parts[2]);
            expected = Base64.getDecoder().decode(parts[3]);

            if (salt.length != SALT_BYTES || expected.length != 32) {
                return false;
            }

            actual = derive(password, salt, iterations);

            return MessageDigest.isEqual(actual, expected);

        } catch (IllegalArgumentException e) {
            return false;

        } finally {
            if (salt != null) {
                Arrays.fill(salt, (byte) 0);
            }

            if (expected != null) {
                Arrays.fill(expected, (byte) 0);
            }

            if (actual != null) {
                Arrays.fill(actual, (byte) 0);
            }
        }
    }

    private byte[] derive(
            String password,
            byte[] salt,
            int iterations
    ) {

        char[] chars = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(
                chars,
                salt,
                iterations,
                KEY_BITS
        );

        Arrays.fill(chars, '\0');

        byte[] derivedKey = null;

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            derivedKey = factory.generateSecret(spec).getEncoded();

            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(pepper, HMAC_ALGORITHM));

            return mac.doFinal(derivedKey);

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Erreur lors du hachage du mot de passe.",
                    e
            );

        } finally {
            spec.clearPassword();

            if (derivedKey != null) {
                Arrays.fill(derivedKey, (byte) 0);
            }
        }
    }
}
