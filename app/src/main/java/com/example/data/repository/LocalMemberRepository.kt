package com.example.data.repository

import com.example.data.local.LocalMemberDao
import com.example.data.local.LocalMemberEntity
import com.example.data.local.LocalMemberProfile
import com.example.data.local.SecurityUtils
import com.example.data.local.toPublicProfile
import com.example.data.model.EducationLevel
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Local individual member authentication repository backed by Room + PBKDF2 hashing.
 * Runs alongside optional Google Sign-In without disturbing cloud Firebase Auth.
 */
class LocalMemberRepository(
    private val memberDao: LocalMemberDao,
    private val localPrefs: LocalPreferencesRepository
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeMemberFlow: Flow<LocalMemberProfile?> = localPrefs.activeLocalMemberIdFlow
        .flatMapLatest { memberId ->
            if (memberId.isNullOrBlank()) {
                flowOf(null)
            } else {
                memberDao.observeById(memberId).map { it?.toPublicProfile() }
            }
        }

    suspend fun register(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        ageRaw: String,
        schoolName: String,
        educationLevel: EducationLevel,
        kvkkAccepted: Boolean
    ): Result<LocalMemberProfile> = withContext(Dispatchers.IO) {
        val validationError = SecurityUtils.validateRegistrationInputs(
            firstName = firstName,
            lastName = lastName,
            email = email,
            password = password,
            ageRaw = ageRaw,
            schoolName = schoolName,
            educationLevelKey = educationLevel.key,
            kvkkAccepted = kvkkAccepted
        )
        if (validationError != null) {
            return@withContext Result.failure(IllegalArgumentException(validationError))
        }

        val cleanFirst = SecurityUtils.sanitizeName(firstName)
        val cleanLast = SecurityUtils.sanitizeName(lastName)
        val cleanEmail = SecurityUtils.sanitizeEmail(email)
        val normalizedEmail = SecurityUtils.normalizeEmail(email)
        val cleanSchool = SecurityUtils.sanitizeSchoolName(schoolName)
        val parsedAge = ageRaw.trim().toInt()

        val existing = memberDao.findByEmail(normalizedEmail)
        if (existing != null) {
            return@withContext Result.failure(
                IllegalStateException("Bu e-posta adresiyle kayıtlı bir hesap zaten var. Giriş yapmayı deneyebilirsin.")
            )
        }

        val (passwordHash, salt) = SecurityUtils.hashPassword(password)
        val now = System.currentTimeMillis()
        val entity = LocalMemberEntity(
            id = UUID.randomUUID().toString(),
            firstName = cleanFirst,
            lastName = cleanLast,
            email = cleanEmail,
            emailNormalized = normalizedEmail,
            passwordHash = passwordHash,
            passwordSalt = salt,
            kvkkAccepted = kvkkAccepted,
            kvkkAcceptedAt = now,
            createdAt = now,
            age = parsedAge,
            schoolName = cleanSchool,
            educationLevel = educationLevel.key,
            avatarUri = null
        )

        try {
            memberDao.insertMember(entity)
            localPrefs.setActiveLocalMemberId(entity.id)
            localPrefs.setKvkkConsent(true)
            Result.success(entity.toPublicProfile())
        } catch (_: Exception) {
            Result.failure(
                IllegalStateException("Kayıt oluşturulurken bir hata oluştu. Lütfen bilgilerini kontrol et.")
            )
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): Result<LocalMemberProfile> = withContext(Dispatchers.IO) {
        val validationError = SecurityUtils.validateLoginInputs(email, password)
        if (validationError != null) {
            return@withContext Result.failure(IllegalArgumentException(validationError))
        }

        val normalizedEmail = SecurityUtils.normalizeEmail(email)
        val entity = memberDao.findByEmail(normalizedEmail)
            ?: return@withContext Result.failure(
                IllegalArgumentException("E-posta adresi veya şifre hatalı. Lütfen tekrar kontrol et.")
            )

        val valid = SecurityUtils.verifyPassword(
            password = password,
            expectedHashB64 = entity.passwordHash,
            saltB64 = entity.passwordSalt
        )
        if (!valid) {
            return@withContext Result.failure(
                IllegalArgumentException("E-posta adresi veya şifre hatalı. Lütfen tekrar kontrol et.")
            )
        }

        localPrefs.setActiveLocalMemberId(entity.id)
        Result.success(entity.toPublicProfile())
    }

    suspend fun updateAvatarUri(memberId: String, avatarPath: String?) = withContext(Dispatchers.IO) {
        memberDao.updateAvatarUri(memberId, avatarPath)
    }

    suspend fun updateEducationProfile(
        memberId: String,
        ageRaw: String,
        schoolName: String,
        educationLevel: EducationLevel
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val parsedAge = ageRaw.trim().toIntOrNull()
        val cleanSchool = SecurityUtils.sanitizeSchoolName(schoolName)
        if (parsedAge == null || parsedAge !in 12..80) {
            return@withContext Result.failure(IllegalArgumentException("Lütfen 12 ile 80 arasında geçerli bir yaş gir."))
        }
        if (cleanSchool.length < 2) {
            return@withContext Result.failure(IllegalArgumentException("Lütfen geçerli bir okul adı gir."))
        }
        memberDao.updateEducationProfile(
            memberId = memberId,
            age = parsedAge,
            schoolName = cleanSchool,
            educationLevel = educationLevel.key
        )
        Result.success(Unit)
    }

    suspend fun logout() {
        localPrefs.setActiveLocalMemberId(null)
    }
}
