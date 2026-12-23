package com.passwordmanager.infrastructure.security;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;


/**
 * Provides authenticated encryption and decryption using AES-256-GCM.
 *
 * <p>AES (Advanced Encryption Standard) is a symmetric encryption
 * algorithm that uses the same secret key for encryption and decryption.
 * This implementation requires a 256-bit (32-byte) AES secret key.</p>
 *
 * <p>GCM (Galois/Counter Mode) provides confidentiality, integrity
 * and authenticity through authenticated encryption. It verifies
 * the authentication tag during decryption to detect unauthorized
 * modifications to encrypted data.</p>
 *
 * <p>Each encryption operation generates a new random 96-bit
 * Initialization Vector (IV) using {@link SecureRandom}.
 * The IV is stored alongside the ciphertext because it is required
 * for decryption and does not need to be kept secret.</p>
 *
 * <p>A 128-bit authentication tag is used to verify the integrity
 * and authenticity of encrypted data.</p>
 *
 * <p>This class is responsible exclusively for cryptographic operations.
 * Key derivation and data persistence are handled by separate components.</p>
 *
 * @see Cipher
 * @see SecretKey
 * @see GCMParameterSpec
 * @see SecureRandom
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
     * Required AES-256 secret key length in bytes.
     *
     * <p>AES-256 requires a 256-bit key, which is equivalent
     * to 32 bytes.</p>
     */
    private static final int AES_KEY_LENGTH_BYTES = 32;


    /**
     * Cryptographically secure random number generator.
     *
     * <p>Used to generate a unique Initialization Vector (IV)
     * for each encryption operation.</p>
     */
    private final SecureRandom secureRandom = new SecureRandom();


    /**
     * Encrypts plaintext data using AES-256-GCM.
     *
     * <p>This method requires a valid AES secret key containing exactly
     * 256 bits (32 bytes). The key is validated before encryption begins.</p>
     *
     * <p>A new 96-bit Initialization Vector (IV) is generated for every
     * encryption operation using {@link SecureRandom}. A fresh IV must
     * be used for every encryption operation with the same key because
     * reusing an IV with AES-GCM can compromise security.</p>
     *
     * <p>The IV is prepended to the encrypted data so that it can be
     * retrieved during decryption. The resulting byte array follows
     * this format:</p>
     *
     * <pre>
     * [12-byte IV][Ciphertext + 128-bit Authentication Tag]
     * </pre>
     *
     * <p>GCM provides confidentiality, integrity and authenticity.
     * Any unauthorized modification to the encrypted data will cause
     * the authentication process to fail during decryption.</p>
     *
     * @param plaintext the original data to encrypt
     * @param key the 256-bit AES secret key used for encryption
     * @return a byte array containing the IV followed by the ciphertext
     *         and authentication tag
     * @throws IllegalArgumentException if plaintext is null, or if the key
     *                                  is null, does not use AES, cannot be
     *                                  encoded, or is not exactly 256 bits
     * @throws GeneralSecurityException if the encryption operation fails
     */
    public byte[] encrypt(byte[] plaintext, SecretKey key)
            throws GeneralSecurityException {

        if (plaintext == null) {
            throw new IllegalArgumentException("Plaintext cannot be null.");
        }

        // Validate that the supplied secret key meets the AES-256 requirements.
        // This checks that the key is not null, uses AES and contains exactly 32 bytes.
        validateAes256Key(key);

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



    /**
     * Decrypts ciphertext using AES-256-GCM and verifies its authenticity.
     *
     * <p>This method requires a valid AES secret key containing exactly
     * 256 bits (32 bytes). The key is validated before decryption begins.</p>
     *
     * <p>The encrypted input must follow the format generated by the
     * {@link #encrypt(byte[], SecretKey)} method:</p>
     *
     * <pre>
     * [12-byte IV][Ciphertext + 128-bit Authentication Tag]
     * </pre>
     *
     * <p>The Initialization Vector (IV) is extracted from the beginning
     * of the encrypted input and used to reconstruct the AES-GCM parameters.</p>
     *
     * <p>GCM verifies the authentication tag during decryption. If the
     * encrypted data, IV or authentication tag has been modified, or an
     * incorrect key is supplied, authentication fails and the original
     * plaintext is not returned.</p>
     *
     * @param encryptedData the IV followed by the ciphertext and authentication tag
     * @param key the 256-bit AES secret key used for decryption
     * @return the original plaintext as a byte array
     * @throws IllegalArgumentException if encryptedData is null or too short,
     *                                  or if the key is null, does not use AES,
     *                                  cannot be encoded, or is not exactly 256 bits
     * @throws GeneralSecurityException if decryption or authentication fails
     */
    public byte[] decrypt(byte[] encryptedData, SecretKey key)
            throws GeneralSecurityException {

        // Validate the encrypted data before attempting any cryptographic operation.
        // A null value cannot be processed because there are no bytes to decrypt.
        // We reject it explicitly to provide a clear error instead of allowing
        // a NullPointerException to occur later in the method.
        if (encryptedData == null) {
            throw new IllegalArgumentException("Encrypted data cannot be null.");
        }

        // Validate the secret key before attempting decryption.
        // This method checks that the key is not null, uses the AES algorithm,
        // provides an encoded representation and contains exactly 32 bytes (256 bits).
        // Centralizing this validation ensures that encryption and decryption
        // enforce the same AES-256 key requirements.
        validateAes256Key(key);

        // Check that the encrypted input contains at least the minimum required data.
        //
        // The input format consists of:
        // - 12 bytes for the Initialization Vector (IV).
        // - 16 bytes for the GCM authentication tag (128 bits).
        //
        // Even when the original plaintext is empty, GCM still produces an
        // authentication tag. Therefore, a valid encrypted result cannot be
        // shorter than the IV plus the authentication tag.
        //
        // This check prevents us from trying to extract data from an incomplete input.
        if (encryptedData.length < IV_LENGTH + AUTHENTICATION_TAG_LENGTH / 8) {
            throw new IllegalArgumentException("Encrypted data is too short.");
        }

        // Extract the Initialization Vector (IV) from the beginning of the input.
        //
        // During encryption, encrypt() generated a new random IV and placed it
        // before the ciphertext. The IV is not secret, so it can safely be stored
        // alongside the encrypted data.
        //
        // However, it is essential for decryption: AES-GCM must receive exactly
        // the same IV that was used during the original encryption operation.
        byte[] iv = new byte[IV_LENGTH];

        // Wrap the existing byte array in a ByteBuffer.
        // ByteBuffer allows us to read different sections of the array sequentially
        // without manually calculating each position.
        //
        // Initially, the buffer position is zero, so the next read starts at
        // the first byte of encryptedData.
        ByteBuffer byteBuffer = ByteBuffer.wrap(encryptedData);

        // Read the first 12 bytes from the buffer and store them in the IV array.
        // After this operation, the buffer position moves forward by IV_LENGTH bytes.
        // The next read will therefore start immediately after the IV.
        byteBuffer.get(iv);

        // Extract the remaining bytes, which contain the ciphertext and authentication tag.
        //
        // ByteBuffer.remaining() returns the number of bytes between the current
        // buffer position and its limit. Since we have already read the IV,
        // these remaining bytes represent the encrypted payload.
        //
        // The authentication tag is included in this data by the GCM implementation;
        // we do not need to extract or calculate it separately.
        byte[] ciphertext = new byte[byteBuffer.remaining()];

        // Copy all remaining bytes from the buffer into the ciphertext array.
        // The resulting array contains both the encrypted plaintext and its
        // authentication tag, ready to be processed by the Cipher.
        byteBuffer.get(ciphertext);

        // Reconstruct the AES-GCM parameters required for decryption.
        //
        // GCMParameterSpec receives two values:
        // - AUTHENTICATION_TAG_LENGTH: the expected authentication tag size in bits.
        // - iv: the exact Initialization Vector extracted from the encrypted input.
        //
        // These parameters must match those used during encryption.
        // If the IV or authentication configuration is incorrect, decryption
        // and authentication will fail.
        GCMParameterSpec parameterSpec =
                new GCMParameterSpec(AUTHENTICATION_TAG_LENGTH, iv);

        // Create a Cipher instance configured for AES-GCM.
        //
        // Cipher is part of Java's Cryptography Architecture (JCA).
        // It provides the operations needed to encrypt and decrypt data.
        //
        // The ALGORITHM constant contains "AES/GCM/NoPadding":
        // - AES identifies the symmetric encryption algorithm.
        // - GCM provides authenticated encryption.
        // - NoPadding means that no additional padding scheme is applied.
        Cipher cipher = Cipher.getInstance(ALGORITHM);

        // Initialize the Cipher in decryption mode.
        //
        // The first argument selects the operation to perform:
        // DECRYPT_MODE tells the Cipher that we want to recover the original data.
        //
        // The second argument supplies the AES secret key.
        // The third argument supplies the IV and authentication tag configuration.
        //
        // The key and IV must correspond to those used during encryption.
        cipher.init(Cipher.DECRYPT_MODE, key, parameterSpec);

        // Decrypt the ciphertext and verify its authentication tag.
        //
        // doFinal() processes the encrypted bytes and attempts to recover
        // the original plaintext.
        //
        // GCM also verifies the authentication tag automatically. This is important
        // because it allows us to detect whether the encrypted data was modified
        // or whether the wrong key or IV was supplied.
        //
        // If authentication succeeds, the original plaintext is returned.
        // If authentication fails, a GeneralSecurityException is thrown
        // (typically an AEADBadTagException), and no plaintext is returned.
        return cipher.doFinal(ciphertext);
    }

    /**
     * Validates that the supplied secret key meets the AES-256 requirements.
     *
     * <p>The key must satisfy all of the following conditions:</p>
     *
     * <ul>
     *     <li>It must not be null.</li>
     *     <li>It must use the AES algorithm.</li>
     *     <li>It must provide an encoded representation through
     *     {@link SecretKey#getEncoded()}.</li>
     *     <li>Its encoded representation must contain exactly 32 bytes
     *     (256 bits).</li>
     * </ul>
     *
     * <p>This implementation requires access to the encoded key material
     * to verify its length. Consequently, non-exportable secret keys
     * are not supported.</p>
     *
     * <p>The encoded key is inspected exclusively to validate its length.
     * Its contents must never be logged or exposed.</p>
     *
     * @param key the secret key to validate
     * @throws IllegalArgumentException if the key is null, does not use AES,
     *                                  does not provide an encoded representation,
     *                                  or is not exactly 256 bits long
     */
    private void validateAes256Key(SecretKey key) {

        // Check whether the supplied key is null.
        // A null key cannot be used for encryption or decryption.
        // We reject it explicitly to provide a clear error message
        // instead of allowing a NullPointerException to occur later.
        if (key == null){
            throw new IllegalArgumentException("Secret key cannot be null.");
        }

        // Verify that the supplied key identifies itself as an AES key.
        // The encryption transformation used by this class is AES/GCM/NoPadding,
        // so keys belonging to other algorithms, such as DES, are not accepted.
        // equalsIgnoreCase() makes the comparison independent of letter casing.
        if (!"AES".equalsIgnoreCase(key.getAlgorithm())) {
            throw new IllegalArgumentException("Secret key must use AES.");
        }

        // Retrieve the encoded representation of the secret key.
        // getEncoded() returns the key material as a byte array when the key
        // allows its raw representation to be accessed.
        // We only need this representation to verify the key length.
        // The key bytes must never be printed, logged or exposed.
        byte[] encodedKey = key.getEncoded();

        // Check whether the key has an available encoded representation.
        // Some key implementations do not allow their raw key material
        // to be exported and therefore return null.
        // Checking this before accessing encodedKey.length prevents
        // an unexpected NullPointerException.
        if (encodedKey == null) {
            throw new IllegalArgumentException(
                    "Secret key must provide an encoded representation."
            );
        }

        // Verify that the encoded key contains exactly 32 bytes.
        // AES-256 requires a 256-bit key, and each byte contains 8 bits:
        // 32 bytes * 8 bits = 256 bits.
        // This check prevents AES-128 and AES-192 keys from being accepted.
        if (encodedKey.length != AES_KEY_LENGTH_BYTES) {
            throw new IllegalArgumentException(
                    "Secret key must be 256 bits."
            );
        }
    }

}