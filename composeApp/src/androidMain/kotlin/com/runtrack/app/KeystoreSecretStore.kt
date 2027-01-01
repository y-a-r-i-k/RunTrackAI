package com.runtrack.app

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.runtrack.network.SecretStore
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.ProviderException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val KEYSTORE = "AndroidKeyStore"
private const val KEY_ALIAS = "runtrack_session"
private const val ENTRY = "session"
private const val TAG_BITS = 128

/**
 * Хранит секрет в файле приложения в зашифрованном виде. Ключ создаёт и бережёт Android Keystore:
 * он не выдаёт ключ даже нам, только шифрует и расшифровывает. Поэтому скопированный файл бесполезен.
 */
internal class KeystoreSecretStore(context: Context) : SecretStore {
    private val preferences = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    override suspend fun load(): String? = withContext(Dispatchers.IO) {
        preferences.getString(ENTRY, null)?.let { saved -> orNull { decrypt(saved) } }
    }

    override suspend fun save(value: String) {
        withContext(Dispatchers.IO) {
            // Если зашифровать не вышло, открытым текстом не пишем: лучше войти ещё раз.
            // Старую запись при этом стираем, иначе после выхода на устройстве остался бы прежний вход
            val encrypted = orNull { encrypt(value) }
            // commit, а не apply: ждём записи на диск, чтобы выход не потерялся, если приложение сразу закроют
            preferences.edit().putString(ENTRY, encrypted).commit()
        }
    }

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        // iv это случайная добавка, новая при каждом шифровании. Она не секрет, но без неё не расшифровать
        return listOf(cipher.iv, cipher.doFinal(value.encodeToByteArray()))
            .joinToString(":") { Base64.encodeToString(it, Base64.NO_WRAP) }
    }

    private fun decrypt(saved: String): String? {
        val parts = saved.split(":").map { Base64.decode(it, Base64.NO_WRAP) }
        if (parts.size != 2) return null
        val (iv, encrypted) = parts
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(TAG_BITS, iv))
        return cipher.doFinal(encrypted).decodeToString()
    }

    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        return keyStore.getKey(KEY_ALIAS, null) as? SecretKey ?: createKey()
    }

    private fun createKey(): SecretKey {
        val purposes = KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        val spec = KeyGenParameterSpec.Builder(KEY_ALIAS, purposes)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply { init(spec) }.generateKey()
    }

    // На части телефонов Keystore сбоит, и своим ключом может распоряжаться только Android.
    // Приложение от этого падать не должно: оно просто не вспомнит вход
    private fun orNull(action: () -> String?): String? = try {
        action()
    } catch (_: GeneralSecurityException) {
        null
    } catch (_: ProviderException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }
}
