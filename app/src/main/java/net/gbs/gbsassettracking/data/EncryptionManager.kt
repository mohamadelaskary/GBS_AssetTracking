package net.gbs.gbsassettracking.data

import android.util.Base64
import java.nio.charset.Charset
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object EncryptionHelper {

    private const val SECRET_KEY = "12345678901234567890123456789012"
    private const val INIT_VECTOR = "1234567890123456"

    fun encrypt(value: String): String {
        try {
            val iv = IvParameterSpec(INIT_VECTOR.toByteArray(Charsets.UTF_8))
            val skeySpec = SecretKeySpec(SECRET_KEY.toByteArray(Charsets.UTF_8), "AES")

            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            cipher.init(Cipher.ENCRYPT_MODE, skeySpec, iv)

            val encrypted = cipher.doFinal(value.toByteArray(Charset.forName("UTF-8")))
            return Base64.encodeToString(encrypted, Base64.DEFAULT).trim()
        } catch (ex: Exception) {
            throw RuntimeException(ex)
        }
    }

    fun decrypt(encrypted: String): String {
        try {
            val iv = IvParameterSpec(INIT_VECTOR.toByteArray(Charsets.UTF_8))
            val skeySpec = SecretKeySpec(SECRET_KEY.toByteArray(Charsets.UTF_8), "AES")

            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv)

            val original = cipher.doFinal(Base64.decode(encrypted, Base64.DEFAULT))
            return String(original)
        } catch (ex: Exception) {
            throw RuntimeException(ex)
        }
    }
}

