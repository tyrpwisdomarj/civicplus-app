package com.example.data

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val homeDistrict: String = "Pathanamthitta, Kerala",
    val accountRole: String = "CITIZEN",
    val academicTrack: String = "",
    val abhaId: String = "",
    val monthlyBudgetInr: Long = 15000L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreVaultRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val recordType: String = "expense",
    val title: String = "",
    val subtitle: String = "",
    val status: String = "ACTIVE",
    val category: String = "",
    val district: String = "",
    val amountInr: Long = 0L,
    val metadata: Map<String, String> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

/**
 * Cloud Firestore repository strictly scoped to authenticated Google Sign-In users
 * using the named database from R.string.firestore_database_id.
 */
class FirestoreVaultRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing cloud Firestore.")
        }
        return uid
    }

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "rec_${System.currentTimeMillis()}" }

    fun observeVaultRecords(): Flow<List<FirestoreVaultRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/vault"
        emitAll(
            db.collection("users").document(uid).collection("vault")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreVaultRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveUserProfile(profile: UserAccountProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            val roleStr = if (profile.role == AccountRole.OFFICER) "OFFICER" else "CITIZEN"
            if (existing.exists()) {
                val updates = mapOf<String, Any?>(
                    "fullName" to profile.fullName.trim().take(100).ifBlank { "Kerala Citizen" },
                    "email" to profile.email.trim().take(150),
                    "homeDistrict" to profile.homeDistrict.trim().take(100).ifBlank { "Pathanamthitta, Kerala" },
                    "accountRole" to roleStr,
                    "academicTrack" to profile.academicTrack.trim().take(160),
                    "abhaId" to profile.abhaId.trim().take(32),
                    "monthlyBudgetInr" to profile.monthlyBudgetInr.coerceIn(0, 10_000_000),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            } else {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "fullName" to profile.fullName.trim().take(100).ifBlank { "Kerala Citizen" },
                    "email" to profile.email.trim().take(150),
                    "homeDistrict" to profile.homeDistrict.trim().take(100).ifBlank { "Pathanamthitta, Kerala" },
                    "accountRole" to roleStr,
                    "academicTrack" to profile.academicTrack.trim().take(160),
                    "abhaId" to profile.abhaId.trim().take(32),
                    "monthlyBudgetInr" to profile.monthlyBudgetInr.coerceIn(0, 10_000_000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun loadUserProfile(): Result<FirestoreUserProfile?> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            val profile = if (snap.exists()) {
                snap.toObject(FirestoreUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertVaultRecord(
        recordId: String,
        recordType: String,
        title: String,
        subtitle: String = "",
        status: String = "ACTIVE",
        category: String = "",
        district: String = "",
        amountInr: Int = 0,
        metadata: Map<String, String> = emptyMap()
    ): Result<Unit> {
        val safeId = sanitizeId(recordId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/vault/$safeId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("vault").document(safeId)
            docPath = docRef.path
            val existing = docRef.get().await()
            val boundedMeta = metadata.entries.take(25).associate { it.key.take(40) to it.value.take(240) }
            if (existing.exists()) {
                val updates = mapOf<String, Any?>(
                    "title" to title.trim().take(240).ifBlank { "Record" },
                    "subtitle" to subtitle.trim().take(600),
                    "status" to status.trim().take(80).ifBlank { "ACTIVE" },
                    "category" to category.trim().take(120),
                    "district" to district.trim().take(120),
                    "amountInr" to amountInr.coerceIn(0, 10_000_000),
                    "metadata" to boundedMeta,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            } else {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "recordType" to recordType,
                    "title" to title.trim().take(240).ifBlank { "Record" },
                    "subtitle" to subtitle.trim().take(600),
                    "status" to status.trim().take(80).ifBlank { "ACTIVE" },
                    "category" to category.trim().take(120),
                    "district" to district.trim().take(120),
                    "amountInr" to amountInr.coerceIn(0, 10_000_000),
                    "metadata" to boundedMeta,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}

/**
 * Isolated per-user local vault & multi-profile account registry stored locally in SharedPreferences.
 * Supports local Email/Passcode profiles (SHA-256 hashed locally; NEVER calls Firebase email/password)
 * and Demo Citizen mode, plus offline mirror for Google Cloud accounts.
 */
class LocalMultiUserVaultStore(context: Context) {
    private val accountsPrefs = context.applicationContext.getSharedPreferences("civictriage_accounts_v2", Context.MODE_PRIVATE)
    private val vaultPrefs = context.applicationContext.getSharedPreferences("civictriage_user_vaults_v2", Context.MODE_PRIVATE)

    fun getActiveUserId(): String? = accountsPrefs.getString("active_user_id", null)

    fun setActiveUserId(userId: String?) {
        accountsPrefs.edit().putString("active_user_id", userId).apply()
    }

    fun listSavedProfiles(): List<UserAccountProfile> {
        val raw = accountsPrefs.getString("profiles_json", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                UserAccountProfile(
                    userId = o.optString("userId"),
                    fullName = o.optString("fullName"),
                    email = o.optString("email"),
                    homeDistrict = o.optString("homeDistrict", "Pathanamthitta, Kerala"),
                    role = AccountRole.entries.firstOrNull { it.name == o.optString("role") } ?: AccountRole.CITIZEN,
                    academicTrack = o.optString("academicTrack", "B.Tech CS / Kerala PSC"),
                    abhaId = o.optString("abhaId", ""),
                    monthlyBudgetInr = o.optInt("monthlyBudgetInr", 15000),
                    authMode = AuthProviderMode.entries.firstOrNull { it.name == o.optString("authMode") }
                        ?: AuthProviderMode.LOCAL_PROFILE
                ).takeIf { it.userId.isNotBlank() }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveProfile(profile: UserAccountProfile, passcodePlain: String? = null) {
        val existing = listSavedProfiles().filterNot { it.userId == profile.userId } + profile
        val arr = JSONArray()
        existing.forEach { p ->
            arr.put(JSONObject().apply {
                put("userId", p.userId)
                put("fullName", p.fullName)
                put("email", p.email)
                put("homeDistrict", p.homeDistrict)
                put("role", p.role.name)
                put("academicTrack", p.academicTrack)
                put("abhaId", p.abhaId)
                put("monthlyBudgetInr", p.monthlyBudgetInr)
                put("authMode", p.authMode.name)
            })
        }
        val editor = accountsPrefs.edit().putString("profiles_json", arr.toString())
        if (!passcodePlain.isNullOrBlank()) {
            editor.putString("pass_hash_${profile.userId}", sha256("${profile.userId}:$passcodePlain"))
        }
        editor.apply()
    }

    fun verifyLocalProfile(email: String, passcodePlain: String): UserAccountProfile? {
        val normalized = email.trim().lowercase()
        val profile = listSavedProfiles().firstOrNull {
            it.email.trim().lowercase() == normalized && it.authMode == AuthProviderMode.LOCAL_PROFILE
        } ?: return null
        val storedHash = accountsPrefs.getString("pass_hash_${profile.userId}", null) ?: return profile
        val candidate = sha256("${profile.userId}:$passcodePlain")
        return if (storedHash == candidate) profile else null
    }

    fun saveUserJson(userId: String, bucketKey: String, json: String) {
        vaultPrefs.edit().putString("u_${userId}_$bucketKey", json).apply()
    }

    fun loadUserJson(userId: String, bucketKey: String): String? =
        vaultPrefs.getString("u_${userId}_$bucketKey", null)

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
