package com.example.data.security

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Hardware-backed Android Keystore AES-256-GCM encryption & salted PBKDF2-HMAC-SHA256 PIN hashing.
 */
class CryptoVault(
  private val keyAlias: String = KEY_ALIAS
) {
  private val secureRandom = SecureRandom()

  private fun isRobolectricEnvironment(): Boolean {
    return Build.FINGERPRINT?.contains("robolectric", ignoreCase = true) == true
  }

  private fun getOrCreateSecretKey(): SecretKey {
    if (isRobolectricEnvironment()) {
      return ROBOLECTRIC_TEST_KEY
    }
    val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    val existing = keyStore.getEntry(keyAlias, null) as? KeyStore.SecretKeyEntry
    if (existing != null) {
      return existing.secretKey
    }

    val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
    val spec = KeyGenParameterSpec.Builder(
      keyAlias,
      KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
    )
      .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
      .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
      .setKeySize(256)
      .build()
    keyGenerator.init(spec)
    return keyGenerator.generateKey()
  }

  fun encrypt(plaintext: String): String {
    val key = getOrCreateSecretKey()
    val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, key)
    val iv = cipher.iv
    val ciphertext = cipher.doFinal(plaintext.toByteArray(StandardCharsets.UTF_8))
    val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
    val cipherB64 = Base64.encodeToString(ciphertext, Base64.NO_WRAP)
    return "$ENCRYPTED_PREFIX$ivB64:$cipherB64"
  }

  fun decrypt(storedValue: String?): String? {
    if (storedValue == null) return null
    if (!storedValue.startsWith(ENCRYPTED_PREFIX)) {
      // Legacy unencrypted value — return as-is so repository can transparently migrate it
      return storedValue
    }
    return runCatching {
      val body = storedValue.removePrefix(ENCRYPTED_PREFIX)
      val parts = body.split(":", limit = 2)
      if (parts.size != 2) return null
      val iv = Base64.decode(parts[0], Base64.NO_WRAP)
      val ciphertext = Base64.decode(parts[1], Base64.NO_WRAP)
      val key = getOrCreateSecretKey()
      val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
      cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
      val plainBytes = cipher.doFinal(ciphertext)
      String(plainBytes, StandardCharsets.UTF_8)
    }.getOrNull()
  }

  fun hashPin(pin: String): Pair<String, String> {
    val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
    val hash = derivePinHash(pin, salt)
    return Base64.encodeToString(hash, Base64.NO_WRAP) to Base64.encodeToString(salt, Base64.NO_WRAP)
  }

  fun verifyPin(pin: String, storedHashB64: String, storedSaltB64: String): Boolean {
    if (storedHashB64.isBlank() || storedSaltB64.isBlank()) return false
    return runCatching {
      val expectedHash = Base64.decode(storedHashB64, Base64.NO_WRAP)
      val salt = Base64.decode(storedSaltB64, Base64.NO_WRAP)
      val actualHash = derivePinHash(pin, salt)
      MessageDigest.isEqual(expectedHash, actualHash)
    }.getOrDefault(false)
  }

  private fun derivePinHash(pin: String, salt: ByteArray): ByteArray {
    val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS)
    return try {
      SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).encoded
    } finally {
      spec.clearPassword()
    }
  }

  companion object {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "ghostlock_vault_key_v1"
    private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128
    private const val ENCRYPTED_PREFIX = "v1:"
    private const val SALT_BYTES = 16
    private const val PBKDF2_ITERATIONS = 65_536
    private const val PBKDF2_KEY_BITS = 256
    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"

    private val ROBOLECTRIC_TEST_KEY: SecretKey = SecretKeySpec(
      ByteArray(32) { idx -> (idx * 7 + 13).toByte() },
      "AES"
    )

    fun calculateLockoutDurationMs(consecutivePinFailures: Int): Long {
      return when {
        consecutivePinFailures < 3 -> 0L
        consecutivePinFailures == 3 -> 5_000L
        consecutivePinFailures == 4 -> 15_000L
        consecutivePinFailures == 5 -> 30_000L
        else -> 60_000L
      }
    }
  }
}
