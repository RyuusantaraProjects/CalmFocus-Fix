package com.example.data.repository

import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object Pin {
    private fun derive(pin: String, salt: String): String {
        val key = PBEKeySpec(pin.toCharArray(), salt.toByteArray(), 120_000, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
            .generateSecret(key).encoded.joinToString("") { "%02x".format(it) }
    }

    fun hash(pin: String): String {
        val salt = java.util.UUID.randomUUID().toString()
        return salt + ":" + derive(pin, salt)
    }

    fun matches(pin: String, stored: String): Boolean {
        if (!pin.matches(Regex("[0-9]{6}"))) return false
        // Support PINs saved by versions before hashing.
        if (':' !in stored) return stored == pin
        return MessageDigest.isEqual(derive(pin, stored.substringBefore(':')).toByteArray(),
            stored.substringAfter(':').toByteArray())
    }
}
