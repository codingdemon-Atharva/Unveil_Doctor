package com.example.unveildoctor.data.security

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class SecurityManager {
    private val keyStore: KeyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    private val keyAlias = "UnveilDoctorSecureKey"
    private val identityKeyAlias = "UnveilDoctorIdentityKey"
    private val secureRandom = SecureRandom()

    init {
        ensureKeysExist()
    }

    private fun ensureKeysExist() {
        try {
            if (!keyStore.containsAlias(keyAlias)) {
                val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
                val builder = KeyGenParameterSpec.Builder(
                    keyAlias,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    try {
                        builder.setIsStrongBoxBacked(true)
                    } catch (_: Exception) {}
                }
                keyGenerator.init(builder.build())
                keyGenerator.generateKey()
            }
            if (!keyStore.containsAlias(identityKeyAlias)) {
                val keyPairGenerator = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, "AndroidKeyStore")
                val parameterSpec = KeyGenParameterSpec.Builder(
                    identityKeyAlias,
                    KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
                )
                    .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
                    .setDigests(KeyProperties.DIGEST_SHA256)
                    .build()
                keyPairGenerator.initialize(parameterSpec)
                keyPairGenerator.generateKeyPair()
            }
        } catch (_: Exception) {
            // Fallback gracefully in test/emulator hosts lacking hardware keystore
        }
    }

    private fun getSecretKey(): SecretKey? {
        return try {
            val entry = keyStore.getEntry(keyAlias, null) as? KeyStore.SecretKeyEntry
            entry?.secretKey
        } catch (_: Exception) {
            null
        }
    }

    fun hashPassword(password: String): String {
        val salt = ByteArray(16).also { secureRandom.nextBytes(it) }
        val digest = pbkdf2(password, salt)
        return "pbkdf2\$${Base64.encodeToString(salt, Base64.NO_WRAP)}\$${Base64.encodeToString(digest, Base64.NO_WRAP)}"
    }

    fun verifyPassword(password: String, storedValue: String): Boolean {
        if (!storedValue.startsWith("pbkdf2\$")) {
            // Backward verification for legacy SHA-256 entries
            return MessageDigest.isEqual(
                hashData(password).toByteArray(Charsets.UTF_8),
                storedValue.toByteArray(Charsets.UTF_8)
            )
        }
        val parts = storedValue.split("$")
        if (parts.size != 3) return false
        val salt = Base64.decode(parts[1], Base64.NO_WRAP)
        val expected = Base64.decode(parts[2], Base64.NO_WRAP)
        val candidate = pbkdf2(password, salt)
        return MessageDigest.isEqual(candidate, expected)
    }

    private fun pbkdf2(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, 120_000, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun hashData(data: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(data.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun encrypt(plainText: String): Pair<String, String>? {
        return try {
            val secretKey = getSecretKey() ?: return null
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val iv = cipher.iv
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            Pair(
                Base64.encodeToString(encryptedBytes, Base64.NO_WRAP),
                Base64.encodeToString(iv, Base64.NO_WRAP)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun decrypt(encryptedBase64: String, ivBase64: String): String? {
        return try {
            val secretKey = getSecretKey() ?: return null
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val iv = Base64.decode(ivBase64, Base64.NO_WRAP)
            val spec = GCMParameterSpec(128, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
            val decryptedBytes = cipher.doFinal(Base64.decode(encryptedBase64, Base64.NO_WRAP))
            String(decryptedBytes, Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    fun generateHmac(data: String, secret: String): String {
        val sha256Hmac = Mac.getInstance("HmacSHA256")
        val secretKey = SecretKeySpec(secret.toByteArray(Charsets.UTF_8), "HmacSHA256")
        sha256Hmac.init(secretKey)
        val hash = sha256Hmac.doFinal(data.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }

    fun verifyHmac(data: String, secret: String, expectedHmac: String): Boolean {
        val calculated = generateHmac(data, secret)
        return MessageDigest.isEqual(
            calculated.toByteArray(Charsets.UTF_8),
            expectedHmac.toByteArray(Charsets.UTF_8)
        )
    }

    fun generateNonce(): String {
        val bytes = ByteArray(32)
        secureRandom.nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun generateEphemeralEcKeyPair(): KeyPair {
        val keyPairGenerator = KeyPairGenerator.getInstance("EC")
        keyPairGenerator.initialize(ECGenParameterSpec("secp256r1"), secureRandom)
        return keyPairGenerator.generateKeyPair()
    }

    fun deriveSessionKey(privateKey: PrivateKey, patientPublicKeyBytes: ByteArray): SecretKey {
        val keyFactory = KeyFactory.getInstance("EC")
        val keySpec = X509EncodedKeySpec(patientPublicKeyBytes)
        val publicKey = keyFactory.generatePublic(keySpec)

        val keyAgreement = KeyAgreement.getInstance("ECDH")
        keyAgreement.init(privateKey)
        keyAgreement.doPhase(publicKey, true)
        val sharedSecret = keyAgreement.generateSecret()

        val salt = "UnveilSecureSessionSalt".toByteArray(Charsets.UTF_8)
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(salt, "HmacSHA256"))
        val prk = mac.doFinal(sharedSecret)

        mac.init(SecretKeySpec(prk, "HmacSHA256"))
        mac.update("UnveilSessionKeyInfo".toByteArray(Charsets.UTF_8))
        val okm = mac.doFinal()

        return try {
            val aesKeyBytes = okm.copyOfRange(0, 32)
            SecretKeySpec(aesKeyBytes, "AES")
        } finally {
            sharedSecret.fill(0)
            prk.fill(0)
        }
    }

    fun signData(data: String): String? {
        return try {
            val entry = keyStore.getEntry(identityKeyAlias, null) as? KeyStore.PrivateKeyEntry
            val privateKey = entry?.privateKey ?: return null
            val signature = Signature.getInstance("SHA256withECDSA")
            signature.initSign(privateKey)
            signature.update(data.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(signature.sign(), Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    fun verifySignature(publicKeyBytes: ByteArray, data: String, signatureBase64: String): Boolean {
        return try {
            val keyFactory = KeyFactory.getInstance("EC")
            val publicKey = keyFactory.generatePublic(X509EncodedKeySpec(publicKeyBytes))
            val signature = Signature.getInstance("SHA256withECDSA")
            signature.initVerify(publicKey)
            signature.update(data.toByteArray(Charsets.UTF_8))
            signature.verify(Base64.decode(signatureBase64, Base64.NO_WRAP))
        } catch (_: Exception) {
            false
        }
    }

    fun encryptPatientRecord(recordId: String): String {
        val encrypted = encrypt(recordId)
        return encrypted?.first ?: hashData("SECURE_$recordId")
    }
}
