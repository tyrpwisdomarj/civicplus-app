package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "civictriage_lsg_tickets_v1")
data class CivicTicketEntity(
    @PrimaryKey val id: String,
    val createdAt: String,
    val photoKeyOrUri: String,
    val photoLabel: String,
    val citizenDescription: String,
    val locationHint: String,
    val isValidCivicIssue: Boolean,
    val rejectionReason: String,
    val departmentName: String,
    val issueCategory: String,
    val severityScore: Int,
    val severityBand: String,
    val slaTarget: String,
    val detectedLanguage: String,
    val visualSeverityReasoning: String,
    val exaggerationOrMismatch: Boolean,
    val crossCheckNote: String,
    val formalTitle: String,
    val formalSummary: String,
    val recommendedAction: String,
    val landmarksJson: String,
    val requiresPoliceEscalation: Boolean,
    val workflowStatus: String,
    val corroborationCount: Int,
    val wasCorroborationBoosted: Boolean,
    val emailAlertStatus: String,
    val repairVerificationJson: String,
    val updatedTimestamp: Long
)

@Entity(tableName = "civictriage_police_cases_v1")
data class PoliceCaseEntity(
    @PrimaryKey val caseRefId: String,
    val createdAt: String,
    val districtCode: String,
    val districtName: String,
    val stationName: String,
    val specializedUnit: String,
    val incidentDateTime: String,
    val citizenStatement: String,
    val caseCategory: String,
    val priority: String,
    val isEmergencyLifeThreat: Boolean,
    val isLockedHouse: Boolean,
    val status: String,
    val formalSummary: String,
    val requiredDocumentsJson: String,
    val legalGuidance: String,
    val evidenceUriOrName: String,
    val disposalRemarks: String,
    val shoEmailAlertStatus: String,
    val linkedCivicTicketId: String,
    val updatedTimestamp: Long
)

@Entity(tableName = "civictriage_booked_tickets_v1")
data class BookedTravelTicketEntity(
    @PrimaryKey val pnr: String,
    val channel: String,
    val originHub: String,
    val destinationHub: String,
    val originDistrict: String,
    val destinationDistrict: String,
    val serviceName: String,
    val travelClass: String,
    val seatNumber: String,
    val passengerName: String,
    val passengerAge: Int,
    val travelDate: String,
    val actualFare: Int,
    val paidFare: Int,
    val isDemoFare: Boolean,
    val utrNumber: String,
    val createdAt: String,
    val updatedTimestamp: Long
)

@Dao
interface CivicTicketDao {
    @Query("SELECT * FROM civictriage_lsg_tickets_v1 ORDER BY updatedTimestamp DESC")
    fun observeAll(): Flow<List<CivicTicketEntity>>

    @Query("SELECT COUNT(*) FROM civictriage_lsg_tickets_v1")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CivicTicketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CivicTicketEntity>)

    @Query("DELETE FROM civictriage_lsg_tickets_v1 WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface PoliceCaseDao {
    @Query("SELECT * FROM civictriage_police_cases_v1 ORDER BY updatedTimestamp DESC")
    fun observeAll(): Flow<List<PoliceCaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PoliceCaseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<PoliceCaseEntity>)
}

@Dao
interface BookedTravelDao {
    @Query("SELECT * FROM civictriage_booked_tickets_v1 ORDER BY updatedTimestamp DESC")
    fun observeAll(): Flow<List<BookedTravelTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BookedTravelTicketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<BookedTravelTicketEntity>)
}

@Database(
    entities = [
        CivicTicketEntity::class,
        PoliceCaseEntity::class,
        BookedTravelTicketEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CivicDatabase : RoomDatabase() {
    abstract fun civicTicketDao(): CivicTicketDao
    abstract fun policeCaseDao(): PoliceCaseDao
    abstract fun bookedTravelDao(): BookedTravelDao

    companion object {
        @Volatile
        private var INSTANCE: CivicDatabase? = null

        fun getInstance(context: Context): CivicDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CivicDatabase::class.java,
                    "civictriage_lsg_local.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

private fun List<String>.toJsonArrayString(): String = JSONArray(this).toString()

private fun String.toStringList(): List<String> = try {
    val arr = JSONArray(this)
    (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
} catch (_: Exception) {
    emptyList()
}

fun CivicTicket.toEntity(): CivicTicketEntity = CivicTicketEntity(
    id = id,
    createdAt = createdAt,
    photoKeyOrUri = photoKeyOrUri,
    photoLabel = photoLabel,
    citizenDescription = citizenDescription,
    locationHint = locationHint,
    isValidCivicIssue = isValidCivicIssue,
    rejectionReason = rejectionReason,
    departmentName = department.name,
    issueCategory = issueCategory,
    severityScore = severityScore,
    severityBand = severityBand,
    slaTarget = slaTarget,
    detectedLanguage = detectedLanguage,
    visualSeverityReasoning = visualSeverityReasoning,
    exaggerationOrMismatch = exaggerationOrMismatch,
    crossCheckNote = crossCheckNote,
    formalTitle = formalTitle,
    formalSummary = formalSummary,
    recommendedAction = recommendedAction,
    landmarksJson = landmarks.toJsonArrayString(),
    requiresPoliceEscalation = requiresPoliceEscalation,
    workflowStatus = workflowStatus.name,
    corroborationCount = corroborationCount,
    wasCorroborationBoosted = wasCorroborationBoosted,
    emailAlertStatus = emailAlertStatus.name,
    repairVerificationJson = repairVerification?.toJson()?.toString().orEmpty(),
    updatedTimestamp = updatedTimestamp
)

fun CivicTicketEntity.toDomain(): CivicTicket = CivicTicket(
    id = id,
    createdAt = createdAt,
    photoKeyOrUri = photoKeyOrUri,
    photoLabel = photoLabel,
    citizenDescription = citizenDescription,
    locationHint = locationHint,
    isValidCivicIssue = isValidCivicIssue,
    rejectionReason = rejectionReason,
    department = MunicipalDepartment.entries.firstOrNull { it.name == departmentName }
        ?: MunicipalDepartment.fromRaw(departmentName),
    issueCategory = issueCategory,
    severityScore = severityScore,
    severityBand = severityBand,
    slaTarget = slaTarget,
    detectedLanguage = detectedLanguage,
    visualSeverityReasoning = visualSeverityReasoning,
    exaggerationOrMismatch = exaggerationOrMismatch,
    crossCheckNote = crossCheckNote,
    formalTitle = formalTitle,
    formalSummary = formalSummary,
    recommendedAction = recommendedAction,
    landmarks = landmarksJson.toStringList(),
    requiresPoliceEscalation = requiresPoliceEscalation,
    workflowStatus = WorkflowStatus.fromLabel(workflowStatus),
    corroborationCount = corroborationCount,
    wasCorroborationBoosted = wasCorroborationBoosted,
    emailAlertStatus = EmailAlertStatus.fromName(emailAlertStatus),
    repairVerification = if (repairVerificationJson.isNotBlank()) {
        try { RepairVerification.fromJson(JSONObject(repairVerificationJson)) } catch (_: Exception) { null }
    } else null,
    updatedTimestamp = updatedTimestamp
)

fun PoliceCase.toEntity(): PoliceCaseEntity = PoliceCaseEntity(
    caseRefId = caseRefId,
    createdAt = createdAt,
    districtCode = districtCode,
    districtName = districtName,
    stationName = stationName,
    specializedUnit = specializedUnit,
    incidentDateTime = incidentDateTime,
    citizenStatement = citizenStatement,
    caseCategory = caseCategory,
    priority = priority.name,
    isEmergencyLifeThreat = isEmergencyLifeThreat,
    isLockedHouse = isLockedHouse,
    status = status.name,
    formalSummary = formalSummary,
    requiredDocumentsJson = requiredDocuments.toJsonArrayString(),
    legalGuidance = legalGuidance,
    evidenceUriOrName = evidenceUriOrName,
    disposalRemarks = disposalRemarks,
    shoEmailAlertStatus = shoEmailAlertStatus.name,
    linkedCivicTicketId = linkedCivicTicketId,
    updatedTimestamp = updatedTimestamp
)

fun PoliceCaseEntity.toDomain(): PoliceCase = PoliceCase(
    caseRefId = caseRefId,
    createdAt = createdAt,
    districtCode = districtCode,
    districtName = districtName,
    stationName = stationName,
    specializedUnit = specializedUnit,
    incidentDateTime = incidentDateTime,
    citizenStatement = citizenStatement,
    caseCategory = caseCategory,
    priority = PolicePriority.fromRaw(priority),
    isEmergencyLifeThreat = isEmergencyLifeThreat,
    isLockedHouse = isLockedHouse,
    status = PoliceCaseStatus.fromLabel(status),
    formalSummary = formalSummary,
    requiredDocuments = requiredDocumentsJson.toStringList(),
    legalGuidance = legalGuidance,
    evidenceUriOrName = evidenceUriOrName,
    disposalRemarks = disposalRemarks,
    shoEmailAlertStatus = EmailAlertStatus.fromName(shoEmailAlertStatus),
    linkedCivicTicketId = linkedCivicTicketId,
    updatedTimestamp = updatedTimestamp
)

fun BookedTravelTicket.toEntity(): BookedTravelTicketEntity = BookedTravelTicketEntity(
    pnr = pnr,
    channel = channel,
    originHub = originHub,
    destinationHub = destinationHub,
    originDistrict = originDistrict,
    destinationDistrict = destinationDistrict,
    serviceName = serviceName,
    travelClass = travelClass,
    seatNumber = seatNumber,
    passengerName = passengerName,
    passengerAge = passengerAge,
    travelDate = travelDate,
    actualFare = actualFare,
    paidFare = paidFare,
    isDemoFare = isDemoFare,
    utrNumber = utrNumber,
    createdAt = createdAt,
    updatedTimestamp = updatedTimestamp
)

fun BookedTravelTicketEntity.toDomain(): BookedTravelTicket = BookedTravelTicket(
    pnr = pnr,
    channel = channel,
    originHub = originHub,
    destinationHub = destinationHub,
    originDistrict = originDistrict,
    destinationDistrict = destinationDistrict,
    serviceName = serviceName,
    travelClass = travelClass,
    seatNumber = seatNumber,
    passengerName = passengerName,
    passengerAge = passengerAge,
    travelDate = travelDate,
    actualFare = actualFare,
    paidFare = paidFare,
    isDemoFare = isDemoFare,
    utrNumber = utrNumber,
    createdAt = createdAt,
    updatedTimestamp = updatedTimestamp
)

class CivicRepository(private val db: CivicDatabase) {
    val ticketsFlow: Flow<List<CivicTicket>> =
        db.civicTicketDao().observeAll().map { list -> list.map { it.toDomain() } }

    val policeCasesFlow: Flow<List<PoliceCase>> =
        db.policeCaseDao().observeAll().map { list -> list.map { it.toDomain() } }

    val bookedTicketsFlow: Flow<List<BookedTravelTicket>> =
        db.bookedTravelDao().observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun ensureInitialSeedIfEmpty() {
        if (db.civicTicketDao().count() == 0) {
            db.civicTicketDao().upsertAll(SeedDataFactory.initialSeedTickets().map { it.toEntity() })
        }
    }

    suspend fun upsertTicket(ticket: CivicTicket) = db.civicTicketDao().upsert(ticket.toEntity())
    suspend fun upsertTickets(tickets: List<CivicTicket>) = db.civicTicketDao().upsertAll(tickets.map { it.toEntity() })
    suspend fun deleteTicket(id: String) = db.civicTicketDao().deleteById(id)

    suspend fun upsertPoliceCase(policeCase: PoliceCase) = db.policeCaseDao().upsert(policeCase.toEntity())
    suspend fun upsertPoliceCases(cases: List<PoliceCase>) = db.policeCaseDao().upsertAll(cases.map { it.toEntity() })

    suspend fun upsertBookedTicket(ticket: BookedTravelTicket) = db.bookedTravelDao().upsert(ticket.toEntity())
    suspend fun upsertBookedTickets(tickets: List<BookedTravelTicket>) = db.bookedTravelDao().upsertAll(tickets.map { it.toEntity() })
}
