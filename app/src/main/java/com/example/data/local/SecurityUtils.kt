package com.example.data.local

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Client-side security utilities:
 * - Input sanitization & strict validation (blocks script/control chars)
 * - Salted PBKDF2-HMAC-SHA256 password hashing with constant-time verification
 * - PII anonymization scrubbing before any AI request
 */
object SecurityUtils {

    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    private val EMAIL_REGEX = Regex(
        pattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )
    private val INLINE_EMAIL_REGEX = Regex(
        pattern = "[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"
    )
    private val CONTROL_CHARS_REGEX = Regex("[\\p{Cntrl}&&[^\n\t]]")
    private val HTML_TAG_REGEX = Regex("<[^>]*>")
    private val SCRIPT_SCHEME_REGEX = Regex("(?i)(javascript:|data:|vbscript:)")

    fun sanitizeName(raw: String): String {
        return raw
            .replace(CONTROL_CHARS_REGEX, "")
            .replace(HTML_TAG_REGEX, "")
            .replace(SCRIPT_SCHEME_REGEX, "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(40)
    }

    fun sanitizeSchoolName(raw: String): String {
        return raw
            .replace(CONTROL_CHARS_REGEX, "")
            .replace(HTML_TAG_REGEX, "")
            .replace(SCRIPT_SCHEME_REGEX, "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(80)
    }

    fun sanitizeEmail(raw: String): String {
        return raw
            .replace(CONTROL_CHARS_REGEX, "")
            .replace(HTML_TAG_REGEX, "")
            .trim()
            .take(120)
    }

    fun normalizeEmail(raw: String): String = sanitizeEmail(raw).lowercase()

    fun sanitizeFreeText(raw: String, maxLength: Int = 1000): String {
        return raw
            .replace(CONTROL_CHARS_REGEX, "")
            .replace(HTML_TAG_REGEX, "")
            .replace(SCRIPT_SCHEME_REGEX, "")
            .trim()
            .take(maxLength)
    }

    fun validateRegistrationInputs(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        ageRaw: String,
        schoolName: String,
        educationLevelKey: String,
        kvkkAccepted: Boolean
    ): String? {
        val cleanFirst = sanitizeName(firstName)
        val cleanLast = sanitizeName(lastName)
        val cleanEmail = sanitizeEmail(email)
        val cleanSchool = sanitizeSchoolName(schoolName)
        val parsedAge = ageRaw.trim().toIntOrNull()

        if (cleanFirst.length < 2) {
            return "Lütfen en az 2 karakterlik geçerli bir ad gir."
        }
        if (cleanLast.length < 2) {
            return "Lütfen en az 2 karakterlik geçerli bir soyad gir."
        }
        if (parsedAge == null || parsedAge !in 12..80) {
            return "Lütfen 12 ile 80 arasında geçerli bir yaş gir."
        }
        if (cleanSchool.length < 2) {
            return "Lütfen okul veya kurum adını gir."
        }
        if (educationLevelKey != "lise" && educationLevelKey != "universite") {
            return "Lütfen eğitim kademeni (Lise veya Üniversite) seç."
        }
        if (!EMAIL_REGEX.matches(cleanEmail)) {
            return "Lütfen geçerli bir e-posta adresi gir."
        }
        if (password.length < 8) {
            return "Şifren güvenlik için en az 8 karakter olmalı."
        }
        if (!password.any { it.isLetter() } || !password.any { it.isDigit() }) {
            return "Şifren en az bir harf ve bir rakam içermeli."
        }
        if (!kvkkAccepted) {
            return "Kayıt işlemini tamamlamak için KVKK Aydınlatma ve Açık Rıza onayını işaretlemelisin."
        }
        return null
    }

    fun validateLoginInputs(email: String, password: String): String? {
        val cleanEmail = sanitizeEmail(email)
        if (!EMAIL_REGEX.matches(cleanEmail)) {
            return "Lütfen geçerli bir e-posta adresi gir."
        }
        if (password.length < 6) {
            return "Lütfen şifreni eksiksiz gir."
        }
        return null
    }

    fun hashPassword(password: String): Pair<String, String> {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val hash = pbkdf2(password.toCharArray(), salt)
        return Base64.encodeToString(hash, Base64.NO_WRAP) to
            Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun verifyPassword(password: String, expectedHashB64: String, saltB64: String): Boolean {
        return try {
            val salt = Base64.decode(saltB64, Base64.NO_WRAP)
            val expectedHash = Base64.decode(expectedHashB64, Base64.NO_WRAP)
            val actualHash = pbkdf2(password.toCharArray(), salt)
            MessageDigest.isEqual(actualHash, expectedHash)
        } catch (_: Exception) {
            false
        }
    }

    private fun pbkdf2(passwordChars: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(passwordChars, salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            passwordChars.fill('\u0000')
        }
    }

    fun maskEmail(email: String): String {
        val parts = email.split("@")
        if (parts.size != 2) return "***"
        val user = parts[0]
        val maskedUser = when {
            user.length <= 2 -> "${user.firstOrNull() ?: '*'}*"
            else -> "${user.take(2)}${"*".repeat((user.length - 2).coerceAtMost(5))}"
        }
        return "$maskedUser@${parts[1]}"
    }

    /**
     * Defense-in-depth PII scrubber: ensures no student first name, last name,
     * school name, or email address ever leaves the device inside any AI prompt.
     */
    fun anonymizeForAi(
        rawText: String,
        activeMember: LocalMemberProfile?
    ): String {
        var cleaned = sanitizeFreeText(rawText, maxLength = 1200)
            .replace(INLINE_EMAIL_REGEX, "[anonim-eposta]")

        if (activeMember != null) {
            val sensitiveTokens = listOfNotNull(
                "${activeMember.firstName} ${activeMember.lastName}".trim().takeIf { it.length >= 3 },
                activeMember.firstName.trim().takeIf { it.length >= 2 },
                activeMember.lastName.trim().takeIf { it.length >= 2 },
                activeMember.schoolName.trim().takeIf { it.length >= 4 },
                activeMember.email.trim().takeIf { it.length >= 4 }
            )
            sensitiveTokens.forEach { token ->
                cleaned = cleaned.replace(token, "[anonim]", ignoreCase = true)
            }
        }
        return cleaned
    }
}
