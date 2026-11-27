package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*
import org.json.JSONArray
import org.json.JSONObject

enum class AppScreen(val routeId: String, val title: String, val shortTitle: String, val group: String) {
    INTAKE("intake", "Citizen Triage", "Report", "Civic & Governance"),
    QUEUE("queue", "Officer & SHO Desk", "Queue", "Civic & Governance"),
    POLICE("police", "Police & Safety Desk", "Police", "Civic & Governance"),
    KSMART("ksmart", "K-SMART Public Services", "K-SMART", "Civic & Governance"),
    POLICY("policy", "Routing Policy", "Policy", "Civic & Governance"),
    TRAVEL("travel", "Pan-India & Global Travel", "Travel", "Mobility & Local Life"),
    HEALTHCARE("healthcare", "Healthcare & Hospitals", "Health", "Mobility & Local Life"),
    EDUCATION("education", "Education & Jobs", "Edu/Jobs", "Mobility & Local Life"),
    LIFESTYLE("lifestyle", "Lifestyle, Weekend & Food AI", "Lifestyle", "Mobility & Local Life")
}

enum class MunicipalDepartment(
    val fullName: String,
    val shortName: String,
    val slaTarget: String,
    val helpline: String,
    val accentColor: Color,
    val isMunicipalQueueDept: Boolean = true
) {
    KSEB(
        fullName = "KSEB Electrical",
        shortName = "KSEB Power",
        slaTarget = "2 Hours (Immediate)",
        helpline = "1912",
        accentColor = CriticalRose
    ),
    PWD(
        fullName = "PWD Roads & Bridges",
        shortName = "PWD Roads",
        slaTarget = "12 Hours (High)",
        helpline = "1800-425-7771",
        accentColor = HighOrange
    ),
    KWA(
        fullName = "KWA Water & Drainage",
        shortName = "KWA Water",
        slaTarget = "24 Hours (Medium)",
        helpline = "1916",
        accentColor = SkyBluePrimary
    ),
    SANITATION(
        fullName = "Waste & Sanitation",
        shortName = "Sanitation",
        slaTarget = "24 Hours (Standard)",
        helpline = "155304",
        accentColor = EmeraldPrimary
    ),
    PUBLIC_SAFETY(
        fullName = "Public Safety & Encroachment",
        shortName = "Public Safety",
        slaTarget = "4 Hours (Joint SHO)",
        helpline = "112",
        accentColor = PoliceIndigo
    ),
    LSG_ADMIN(
        fullName = "LSG Engineering & Admin",
        shortName = "LSG Admin",
        slaTarget = "48 Hours (Routine)",
        helpline = "1077",
        accentColor = CivicTeal
    ),
    INVALID_OTHER(
        fullName = "Invalid / Other",
        shortName = "Invalid",
        slaTarget = "N/A (Guardrail)",
        helpline = "—",
        accentColor = BookedSlate,
        isMunicipalQueueDept = false
    );

    val softBg: Color
        get() = when (this) {
            KSEB -> CriticalSoftBg
            PWD -> HighSoftBg
            KWA -> SkySoftBg
            SANITATION -> EmeraldSoftBg
            PUBLIC_SAFETY -> PoliceSoftBg
            LSG_ADMIN -> EmeraldSoftBg
            INVALID_OTHER -> BookedSoftBg
        }

    companion object {
        val sixMunicipalDepartments: List<MunicipalDepartment> = entries.filter { it.isMunicipalQueueDept }

        fun fromRaw(raw: String): MunicipalDepartment {
            val upper = raw.uppercase()
            return when {
                upper.contains("KSEB") || upper.contains("ELECTR") || upper.contains("POWER") -> KSEB
                upper.contains("PWD") || upper.contains("ROAD") || upper.contains("BRIDGE") || upper.contains("HIGHWAY") -> PWD
                upper.contains("KWA") || upper.contains("WATER") || upper.contains("DRAIN") -> KWA
                upper.contains("WASTE") || upper.contains("SANITAT") || upper.contains("GARBAGE") -> SANITATION
                upper.contains("SAFETY") || upper.contains("POLICE") || upper.contains("ENCROACH") -> PUBLIC_SAFETY
                upper.contains("INVALID") || upper.contains("SPAM") || upper.contains("OTHER") -> INVALID_OTHER
                else -> LSG_ADMIN
            }
        }
    }
}

enum class WorkflowStatus(val label: String) {
    TRIAGED("Triaged"),
    DISPATCHED("Dispatched"),
    RESOLVED("Resolved"),
    REJECTED("Rejected");

    companion object {
        fun fromLabel(value: String): WorkflowStatus =
            entries.firstOrNull { it.label.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true) }
                ?: TRIAGED
    }
}

enum class EmailAlertStatus(val label: String) {
    IDLE("Pending"),
    SENDING("Sending alert email..."),
    SENT("Alert email flashed to officer"),
    SKIPPED("Email skipped (offline/config)"),
    NOT_APPLICABLE("Not applicable");

    companion object {
        fun fromName(value: String): EmailAlertStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: IDLE
    }
}

data class RepairVerification(
    val isResolved: Boolean,
    val confidenceScore: Int,
    val verificationNote: String,
    val verifiedAt: String,
    val afterPhotoKeyOrUri: String,
    val resolutionEmailStatus: EmailAlertStatus = EmailAlertStatus.SENT
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("is_resolved", isResolved)
        put("confidence_score", confidenceScore)
        put("verification_note", verificationNote)
        put("verified_at", verifiedAt)
        put("after_photo_ref", afterPhotoKeyOrUri)
        put("resolution_email_status", resolutionEmailStatus.name)
    }

    companion object {
        fun fromJson(json: JSONObject?): RepairVerification? {
            if (json == null) return null
            return RepairVerification(
                isResolved = json.optBoolean("is_resolved", false),
                confidenceScore = json.optInt("confidence_score", 92),
                verificationNote = json.optString("verification_note", ""),
                verifiedAt = json.optString("verified_at", ""),
                afterPhotoKeyOrUri = json.optString("after_photo_ref", ""),
                resolutionEmailStatus = EmailAlertStatus.fromName(json.optString("resolution_email_status", "SENT"))
            )
        }
    }
}

data class CivicTicket(
    val id: String,
    val createdAt: String,
    val photoKeyOrUri: String,
    val photoLabel: String,
    val citizenDescription: String,
    val locationHint: String,
    val isValidCivicIssue: Boolean,
    val rejectionReason: String,
    val department: MunicipalDepartment,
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
    val landmarks: List<String>,
    val requiresPoliceEscalation: Boolean,
    val workflowStatus: WorkflowStatus,
    val corroborationCount: Int = 1,
    val wasCorroborationBoosted: Boolean = false,
    val emailAlertStatus: EmailAlertStatus = EmailAlertStatus.SENT,
    val repairVerification: RepairVerification? = null,
    val updatedTimestamp: Long = System.currentTimeMillis()
) {
    val shouldShowPoliceEscalation: Boolean
        get() = isValidCivicIssue && (requiresPoliceEscalation || department == MunicipalDepartment.PUBLIC_SAFETY || severityScore >= 8)

    fun toPrettyJson(): String {
        val obj = JSONObject().apply {
            put("ticket_id", id)
            put("created_at", createdAt)
            put("is_valid_civic_issue", isValidCivicIssue)
            if (!isValidCivicIssue) put("rejection_reason", rejectionReason)
            put("department", department.fullName)
            put("issue_category", issueCategory)
            put("severity_score", severityScore)
            put("severity_band", severityBand)
            put("sla_target", slaTarget)
            put("detected_language", detectedLanguage)
            put("location_hint", locationHint)
            put("formal_title", formalTitle)
            put("formal_ksmart_summary", formalSummary)
            put("visual_severity_reasoning", visualSeverityReasoning)
            put("exaggeration_or_mismatch", exaggerationOrMismatch)
            put("cross_check_note", crossCheckNote)
            put("recommended_field_action", recommendedAction)
            put("extracted_landmarks", JSONArray(landmarks))
            put("requires_police_escalation", requiresPoliceEscalation)
            put("workflow_status", workflowStatus.label)
            put("corroboration_count", corroborationCount)
            put("was_corroboration_boosted", wasCorroborationBoosted)
            put("email_alert_status", emailAlertStatus.label)
            repairVerification?.let { put("repair_verification", it.toJson()) }
        }
        return obj.toString(2)
    }

    companion object {
        fun severityBandFor(score: Int): String = when {
            score <= 0 -> "Invalid"
            score >= 9 -> "Critical"
            score >= 7 -> "High"
            score >= 4 -> "Medium"
            else -> "Low"
        }

        fun slaForScore(score: Int, dept: MunicipalDepartment): String = when {
            score <= 0 -> "N/A"
            score >= 9 -> "2 Hours (Immediate ERSS)"
            score >= 7 -> "12 Hours (High Priority)"
            score >= 4 -> "24 Hours (Standard SLA)"
            else -> dept.slaTarget
        }
    }
}

enum class PoliceCaseStatus(val label: String, val stepIndex: Int) {
    SUBMITTED("Submitted", 0),
    ASSIGNED("Assigned to SHO / Beat Officer", 1),
    UNDER_INQUIRY("Under Inquiry", 2),
    DISPOSED("Disposed / Closed", 3);

    companion object {
        fun fromLabel(raw: String): PoliceCaseStatus =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: SUBMITTED
    }
}

enum class PolicePriority(val label: String, val accentColor: Color) {
    CRITICAL("Critical / Immediate", CriticalRose),
    HIGH("High", HighOrange),
    MEDIUM("Medium", SkyBluePrimary),
    STANDARD("Standard", PoliceIndigo);

    val softBg: Color
        get() = when (this) {
            CRITICAL -> CriticalSoftBg
            HIGH -> HighSoftBg
            MEDIUM -> SkySoftBg
            STANDARD -> PoliceSoftBg
        }

    companion object {
        fun fromRaw(raw: String): PolicePriority {
            val u = raw.uppercase()
            return when {
                u.contains("CRIT") || u.contains("IMMED") || u.contains("EMERG") -> CRITICAL
                u.contains("HIGH") -> HIGH
                u.contains("MED") -> MEDIUM
                else -> STANDARD
            }
        }
    }
}

data class PoliceCase(
    val caseRefId: String,
    val createdAt: String,
    val districtCode: String,
    val districtName: String,
    val stationName: String,
    val specializedUnit: String,
    val incidentDateTime: String,
    val citizenStatement: String,
    val caseCategory: String,
    val priority: PolicePriority,
    val isEmergencyLifeThreat: Boolean,
    val isLockedHouse: Boolean,
    val status: PoliceCaseStatus,
    val formalSummary: String,
    val requiredDocuments: List<String>,
    val legalGuidance: String,
    val evidenceUriOrName: String = "",
    val disposalRemarks: String = "",
    val shoEmailAlertStatus: EmailAlertStatus = EmailAlertStatus.NOT_APPLICABLE,
    val linkedCivicTicketId: String = "",
    val updatedTimestamp: Long = System.currentTimeMillis()
) {
    fun toReceiptText(): String = buildString {
        appendLine("==================================================")
        appendLine("KERALA POLICE - DIGITAL PETITION ACKNOWLEDGEMENT")
        appendLine("THUNA / Pol-App Integrated CivicTriage Slip")
        appendLine("==================================================")
        appendLine("Case Ref ID      : $caseRefId")
        appendLine("Logged At        : $createdAt")
        appendLine("District         : $districtName ($districtCode)")
        appendLine("Police Station   : $stationName")
        appendLine("Specialized Unit : $specializedUnit")
        appendLine("Case Category    : $caseCategory")
        appendLine("Priority         : ${priority.label}")
        appendLine("Live Status      : ${status.label}")
        appendLine("Incident Time    : $incidentDateTime")
        if (isEmergencyLifeThreat) appendLine("EMERGENCY ALERT  : DIAL 112 ERSS IMMEDIATELY")
        if (linkedCivicTicketId.isNotBlank()) appendLine("Linked LSG ID    : $linkedCivicTicketId")
        appendLine("--------------------------------------------------")
        appendLine("FORMAL PETITION SUMMARY:")
        appendLine(formalSummary)
        appendLine("--------------------------------------------------")
        appendLine("REQUIRED DOCUMENTS CHECKLIST:")
        requiredDocuments.forEachIndexed { idx, doc -> appendLine("  ${idx + 1}. $doc") }
        appendLine("--------------------------------------------------")
        appendLine("ACTIONABLE LEGAL & PROCEDURAL GUIDANCE:")
        appendLine(legalGuidance)
        if (disposalRemarks.isNotBlank()) {
            appendLine("--------------------------------------------------")
            appendLine("SHO / BEAT OFFICER REMARKS:")
            appendLine(disposalRemarks)
        }
        appendLine("==================================================")
    }
}

data class BookedTravelTicket(
    val pnr: String,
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
    val updatedTimestamp: Long = System.currentTimeMillis()
)

data class KeralaHub(
    val code: String,
    val name: String,
    val region: String, // "Kerala" or "South India"
    val lat: Double,
    val lng: Double,
    val elevationMeters: Int,
    val defaultPoliceStation: String,
    val highwayPatrolDesk: String,
    val railheadLabel: String,
    val ksrtcHubLabel: String,
    val isDistrict: Boolean = true
)

data class TransitServiceOption(
    val id: String,
    val channel: String, // "IRCTC", "KSRTC Swift", "Kochi Water Metro"
    val serviceName: String,
    val travelClass: String,
    val departureTime: String,
    val durationLabel: String,
    val actualFare: Int,
    val coachCode: String,
    val bookedSeats: Set<String>
)

data class CorridorHazardAlert(
    val id: String,
    val sourceType: String, // "LSG Civic" or "Police 112"
    val title: String,
    val locationLabel: String,
    val severityLabel: String,
    val isCritical: Boolean,
    val lat: Double,
    val lng: Double,
    val actionHint: String
)

data class CitizenScenario(
    val id: String,
    val shortTitle: String,
    val subtitle: String,
    val photoKey: String,
    val photoLabel: String,
    val locationHint: String,
    val description: String,
    val badgeColor: Color
)

data class PoliceScenario(
    val id: String,
    val shortTitle: String,
    val districtCode: String,
    val statement: String,
    val isLockedHouse: Boolean = false
)

data class EscalationDraft(
    val civicTicketId: String,
    val districtCode: String,
    val statement: String,
    val evidencePhotoKeyOrUri: String,
    val evidenceLabel: String
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: String,
    val isStreaming: Boolean = false,
    val actionScreen: AppScreen? = null,
    val actionLabel: String = "",
    val attachedPhotoLabel: String = ""
)

data class TravelLandmark(
    val name: String,
    val districtCode: String,
    val category: String, // "Ghat Viewpoint", "Backwater", "Heritage", "Transit Hub"
    val elevationLabel: String,
    val summary: String
)

data class TravelGuideBrief(
    val corridorHeadline: String,
    val safetyVerdict: String,
    val roadAndGhatAdvisory: String,
    val recommendedStops: List<String>,
    val multimodalTransferTip: String,
    val bestTravelWindow: String
)

enum class TravelDrawerTab(val label: String) {
    GUIDE("Route & 3D Guide"),
    BOOKING("Book & 3D Seats"),
    TICKETS("My E-Tickets")
}

enum class PaymentMethod(val label: String, val subtitle: String) {
    UPI_QR("UPI QR / Apps", "GPay, PhonePe, Paytm, BHIM"),
    UPI_VPA("UPI ID (VPA)", "Enter @okaxis, @ybl, @oksbi"),
    CARD("RuPay / Card", "Debit or Credit Card"),
    NETBANKING("NetBanking", "SBI, Federal, Kerala Gramin")
}

enum class PaymentStage {
    SELECTING,
    PROCESSING,
    SUCCESS
}

