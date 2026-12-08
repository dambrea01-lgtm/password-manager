package com.passwordmanager.infrastructure.security;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;


/**
 * Provides authenticated encryption and decryption using AES-GCM.
 *
 * <p>AES (Advanced Encryption Standard) is a symmetric encryption
 * algorithm that uses the same secret key for encryption and decryption.</p>
 *
 * <p>GCM (Galois/Counter Mode) provides confidentiality, integrity
 * and authenticity through authenticated encryption.</p>
 *
 * <p>This class is responsible exclusively for cryptographic operations.
 * Key derivation and data persistence are handled by separate components.</p>
 */
public class CredentialEncryptor {

    /**
     * Length of the Initialization Vector (IV) in bytes.
     *
     * <p>AES-GCM uses a 96-bit (12-byte) IV as the recommended
     * standard size.</p>
     */
    private static final int IV_LENGTH = 12;

    /**
     * Length of the authentication tag in bits.
     *
     * <p>A 128-bit authentication tag provides integrity and
     * authenticity verification, allowing the application to
     * detect modifications to encrypted data.</p>
     */
    private static final int AUTHENTICATION_TAG_LENGTH = 128;

    /**
     * Transformation used by the Java Cryptography Architecture.
     *
     * <p>AES specifies the encryption algorithm, GCM specifies
     * the authenticated encryption mode, and NoPadding indicates
     * that no additional padding scheme is applied.</p>
     */
    private static final String ALGORITHM = "AES/GCM/NoPadding";

    /**
     * Cryptographically secure random number generator.
     *
     * <p>Used to generate a unique Initialization Vector (IV)
     * for each encryption operation.</p>
     */
    private final SecureRandom secureRandom = new SecureRandom();


    /**
     * Encrypts plaintext data using AES-GCM.
     *
     * <p>A new 96-bit initialization vector (IV) is generated for
     * every encryption operation using {@link SecureRandom}.</p>
     *
     * <p>The IV is prepended to the encrypted data so that it can
     * be retrieved during decryption. The resulting byte array
     * follows this format:</p>
     *
     * <pre>
     * [12-byte IV][Ciphertext + 128-bit Authentication Tag]
     * </pre>
     *
     * <p>GCM provides confidentiality, integrity and authenticity.
     * Any modification to the encrypted data will cause the
     * authentication process to fail during decryption.</p>
     *
     * @param plaintext the original data to encrypt
     * @param key the AES secret key used for encryption
     * @return a byte array containing the IV followed by the encrypted data
     * @throws IllegalArgumentException if plaintext or key is null,
     *                                  or if the key algorithm is not AES
     * @throws GeneralSecurityException if the encryption operation fails
     */
    public byte[] encrypt(byte[] plaintext, SecretKey key)
            throws GeneralSecurityException {

        if (plaintext == null) {
            throw new IllegalArgumentException("Plaintext cannot be null.");
        }

        if (key == null) {
            throw new IllegalArgumentException("Secret key cannot be null.");
        }

        if (!"AES".equalsIgnoreCase(key.getAlgorithm())) {
            throw new IllegalArgumentException("Secret key must use AES.");
        }

        // Generate a new Initialization Vector (IV) for this encryption operation.
        // The IV is a 12-byte random value that ensures encrypting the same plaintext
        // with the same secret key produces different encrypted data.
        // A new IV must be generated for every encryption operation and must never
        // be reused with the same AES-GCM key.
        byte[] iv = new byte[IV_LENGTH];
        secureRandom.nextBytes(iv);

        // Configure the parameters required by AES-GCM.
        // AUTHENTICATION_TAG_LENGTH specifies the authentication tag size in bits.
        // The IV is supplied so the cipher can use it during the encryption process.
        // The authentication tag will later allow the application to detect
        // unauthorized modifications to the encrypted data.
        GCMParameterSpec parameterSpec =
                new GCMParameterSpec(AUTHENTICATION_TAG_LENGTH, iv);

        // Create a Cipher instance using the AES/GCM/NoPadding transformation.
        // AES defines the encryption algorithm, GCM provides authenticated encryption,
        // and NoPadding indicates that no additional padding scheme is required.
        Cipher cipher = Cipher.getInstance(ALGORITHM);

        // Initialize the cipher in encryption mode.
        // The secret key provides the encryption key, while parameterSpec supplies
        // the IV and authentication tag configuration.
        cipher.init(Cipher.ENCRYPT_MODE, key, parameterSpec);

        // Encrypt the original plaintext.
        // doFinal() processes the input data and returns the encrypted bytes.
        // In GCM mode, the resulting data also includes the authentication tag,
        // which will be verified later during decryption.
        byte[] ciphertext = cipher.doFinal(plaintext);

        // Prepare a buffer to store both the IV and the encrypted data.
        // The IV does not need to be secret, so it can be stored alongside the
        // ciphertext. It is required during decryption to reconstruct the cipher.
        // The authentication tag is already included in ciphertext.
        ByteBuffer byteBuffer = ByteBuffer.allocate(
                iv.length + ciphertext.length
        );

        // Write the IV first, followed by the encrypted data and authentication tag.
        // This establishes the data format that the decrypt() method will expect:
        // [12-byte IV][Ciphertext + 128-bit Authentication Tag].
        byteBuffer.put(iv);
        byteBuffer.put(ciphertext);

        // Return the complete encrypted result as a byte array.
        return byteBuffer.array();
    }



}