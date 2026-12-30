package com.runtrack.server.auth

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Превращает пароль в хеш алгоритмом PBKDF2. Он намеренно медленный: одному входу это незаметно,
 * а перебор миллионов паролей по украденной базе становится очень долгим.
 * Число повторов взято из рекомендаций OWASP. Алгоритм есть в самой Java, поэтому библиотека не нужна.
 */
class PasswordHasher(private val iterations: Int = 600_000) {
    private val random = SecureRandom()

    // Соль это случайная добавка: у двух людей с одинаковым паролем хеши получатся разными
    suspend fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        return listOf(ALGORITHM, iterations, encode(salt), encode(derive(password, salt, iterations)))
            .joinToString(SEPARATOR)
    }

    // Число повторов берём из самого хеша: если потом его увеличим, старые пароли продолжат подходить
    suspend fun verify(password: String, storedHash: String): Boolean {
        val (_, storedIterations, salt, expected) = storedHash.split(SEPARATOR)
        val actual = derive(password, decode(salt), storedIterations.toInt())
        // isEqual сравнивает за одинаковое время, поэтому по задержке нельзя угадывать хеш по частям
        return MessageDigest.isEqual(actual, decode(expected))
    }

    // Расчёт занимает процессор, поэтому уводим его с потоков, на которых Ktor принимает запросы
    private suspend fun derive(password: String, salt: ByteArray, iterations: Int): ByteArray =
        withContext(Dispatchers.Default) {
            val spec = PBEKeySpec(password.toCharArray(), salt, iterations, HASH_BITS)
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        }

    private fun encode(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)
    private fun decode(text: String): ByteArray = Base64.getDecoder().decode(text)

    private companion object {
        const val ALGORITHM = "PBKDF2WithHmacSHA256"
        const val SEPARATOR = ":"
        const val SALT_BYTES = 16
        const val HASH_BITS = 256
    }
}
