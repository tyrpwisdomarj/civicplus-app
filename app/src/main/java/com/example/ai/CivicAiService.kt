package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.*
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CivicAiService"

data class TriageAiResult(
    val isValidCivicIssue: Boolean,
    val rejectionReason: String,
    val department: MunicipalDepartment,
    val issueCategory: String,
    val severityScore: Int,
    val detectedLanguage: String,
    val visualSeverityReasoning: String,
    val exaggerationOrMismatch: Boolean,
    val crossCheckNote: String,
    val formalTitle: String,
    val formalSummary: String,
    val recommendedAction: String,
    val landmarks: List<String>,
    val requiresPoliceEscalation: Boolean
)

data class RepairAuditAiResult(
    val isResolved: Boolean,
    val confidenceScore: Int,
    val verificationNote: String
)

data class PoliceTriageAiResult(
    val caseCategory: String,
    val priority: PolicePriority,
    val isEmergencyLifeThreat: Boolean,
    val stationName: String,
    val specializedUnit: String,
    val formalSummary: String,
    val requiredDocuments: List<String>,
    val legalGuidance: String
)

class CivicAiService {

    private val triageSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "is_valid_civic_issue" to Schema.boolean("True only if photo shows a real public civic/municipal/road/power/water/sanitation/safety issue. False for indoor mugs, selfies, pets, spam."),
                "rejection_reason" to Schema.string("If is_valid_civic_issue is false, concise reason explaining why the spam guardrail rejected it; otherwise empty string."),
                "department" to Schema.enumeration(
                    values = listOf(
                        "KSEB Electrical",
                        "PWD Roads & Bridges",
                        "KWA Water & Drainage",
                        "Waste & Sanitation",
                        "Public Safety & Encroachment",
                        "LSG Engineering & Admin",
                        "Invalid / Other"
                    ),
                    description = "Assigned Kerala municipal department."
                ),
                "issue_category" to Schema.string("Concise 3-5 word issue category."),
                "severity_score" to Schema.integer("Integer 0 to 10 based strictly on visual evidence. 0 if invalid, 1-3 Low, 4-6 Medium, 7-8 High, 9-10 Critical."),
                "detected_language" to Schema.enumeration(listOf("English", "Malayalam", "Manglish"), "Language of citizen description."),
                "visual_severity_reasoning" to Schema.string("Single crisp sentence explaining severity strictly from what is visible in the photo."),
                "exaggeration_or_mismatch" to Schema.boolean("True if text exaggerates minor visual issue or mismatches the image."),
                "cross_check_note" to Schema.string("Concise multimodal visual vs text cross-check note."),
                "formal_title" to Schema.string("Formal English K-SMART ticket title."),
                "formal_summary" to Schema.string("Formal third-person English K-SMART municipal summary (2 sentences)."),
                "recommended_action" to Schema.string("Actionable field dispatch instruction for Kerala LSG / KSEB / PWD / KWA crew."),
                "landmarks" to Schema.array(Schema.string(), "Extracted Kerala local body, ward, highway, or landmark names."),
                "requires_police_escalation" to Schema.boolean("True for life-safety, live wire, major highway obstruction, accident, or public safety threat.")
            )
        )
    }

    private val repairSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "is_resolved" to Schema.boolean("True only if the after-repair photo visually proves the reported civic hazard has been cleanly fixed."),
                "confidence_score" to Schema.integer("Confidence percentage 0-100."),
                "verification_note" to Schema.string("Concise 1-2 sentence audit conclusion comparing the reported hazard and after-repair photo.")
            )
        )
    }

    private val policeSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "case_category" to Schema.string("Kerala Police THUNA case category, e.g. 'Lost Property / Document GD', 'Cyber Financial Fraud (1930)', '112 Emergency Traffic Obstruction', 'Locked House Intimation'."),
                "priority" to Schema.enumeration(listOf("Critical / Immediate", "High", "Medium", "Standard"), "Dispatch priority."),
                "is_emergency_life_threat" to Schema.boolean("True if immediate danger to life, active highway accident, assault, or live disaster needing 112 ERSS."),
                "recommended_station" to Schema.string("Jurisdictional Kerala Police station name within the selected district."),
                "specialized_unit" to Schema.string("Specialized Kerala Police wing, e.g. '112 ERSS & Highway Patrol', 'Cyber Crime Police Station (1930)', 'THUNA General Diary Desk', 'Janamaithri Beat Patrol'."),
                "formal_petition_summary" to Schema.string("Formal third-person English e-Petition / GD summary ready for SHO review."),
                "required_documents" to Schema.array(Schema.string(), "3 to 5 specific supporting documents the citizen should carry or upload."),
                "legal_guidance" to Schema.string("Actionable, lawful procedural guidance citing Kerala Police THUNA/Pol-App, 112 ERSS, or 1930 Cyber Helpline as appropriate.")
            )
        )
    }

    private val triageModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = triageSchema
                temperature = 0.2f
            }
        )
    }

    private val repairModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = repairSchema
                temperature = 0.15f
            }
        )
    }

    private val policeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = policeSchema
                temperature = 0.2f
            }
        )
    }

    private val travelGuideSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "corridor_headline" to Schema.string("Crisp 1-line title for this Kerala/South India corridor guide."),
                "safety_verdict" to Schema.string("Short status verdict e.g. 'Caution: Active Ghat Hazards' or 'Normal Daylight Travel'."),
                "road_and_ghat_advisory" to Schema.string("2-sentence road, weather, elevation/ghat, and active hazard safety briefing."),
                "recommended_stops" to Schema.array(Schema.string(), "3 to 4 scenic, heritage, or rest stops along this exact route with brief highlights."),
                "multimodal_transfer_tip" to Schema.string("Practical railhead (IRCTC), KSRTC Swift, or Water Metro transfer advice for this route."),
                "best_travel_window" to Schema.string("Recommended departure window and estimated travel duration note.")
            )
        )
    }

    private val travelGuideModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = travelGuideSchema
                temperature = 0.35f
            }
        )
    }

    private val assistantModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash"
        )
    }

    suspend fun runMultimodalTriage(
        bitmap: Bitmap,
        description: String,
        locationHint: String
    ): TriageAiResult {
        val prompt = """
            You are the CivicTriage LSG Multimodal Triage Engine for Kerala Local Self-Governments (K-SMART standard).
            Analyze the attached photograph FIRST, then cross-check it against the citizen's text (which may be in English, Malayalam, or Manglish).
            Rules:
            1. SPAM GUARDRAIL: If the photo is an indoor object (coffee mug, desk, selfie, pet, screenshot) or NOT a real public civic issue, set is_valid_civic_issue=false, severity_score=0, department="Invalid / Other", and explain in rejection_reason.
            2. VISUAL CROSS-CHECK: Base severity_score (1-10) strictly on the photo! If the text exaggerates (e.g., claims "MASSIVE FLOOD" for a tiny shallow curb puddle), set exaggeration_or_mismatch=true and downgrade severity_score to 1-3.
            3. ROUTING: Assign exactly one Kerala department (KSEB Electrical for power wires/poles, PWD Roads & Bridges for potholes/landslides/highways, KWA Water & Drainage for water pipes/drains/ponding, Waste & Sanitation for garbage bins/dumping, Public Safety & Encroachment for hazards/encroachments, LSG Engineering & Admin for other valid civic issues).
            4. K-SMART DRAFTING: Write formal_title and formal_summary in crisp official third-person English regardless of input language.
            
            Citizen Description: $description
            Location / Ward Hint: ${locationHint.ifBlank { "Not specified" }}
        """.trimIndent()

        val response = withTimeout(60_000L) {
            triageModel.generateContent(
                content {
                    image(bitmap)
                    text(prompt)
                }
            )
        }
        val rawJson = response.text ?: throw IllegalStateException("Gemini returned an empty triage response.")
        val json = JSONObject(rawJson)
        val isValid = json.optBoolean("is_valid_civic_issue", true)
        val dept = if (!isValid) MunicipalDepartment.INVALID_OTHER else MunicipalDepartment.fromRaw(json.optString("department"))
        val score = if (!isValid) 0 else json.optInt("severity_score", 5).coerceIn(1, 10)
        val landmarksArr = json.optJSONArray("landmarks")
        val landmarks = if (landmarksArr != null) {
            (0 until landmarksArr.length()).mapNotNull { landmarksArr.optString(it).takeIf { s -> s.isNotBlank() } }
        } else emptyList()

        return TriageAiResult(
            isValidCivicIssue = isValid,
            rejectionReason = json.optString("rejection_reason", ""),
            department = dept,
            issueCategory = json.optString("issue_category", "Civic Issue"),
            severityScore = score,
            detectedLanguage = json.optString("detected_language", "English"),
            visualSeverityReasoning = json.optString("visual_severity_reasoning", ""),
            exaggerationOrMismatch = json.optBoolean("exaggeration_or_mismatch", false),
            crossCheckNote = json.optString("cross_check_note", ""),
            formalTitle = json.optString("formal_title", "Municipal Civic Ticket"),
            formalSummary = json.optString("formal_summary", ""),
            recommendedAction = json.optString("recommended_action", ""),
            landmarks = landmarks,
            requiresPoliceEscalation = isValid && json.optBoolean("requires_police_escalation", score >= 8)
        )
    }

    suspend fun runRepairVerification(
        beforeBitmap: Bitmap?,
        afterBitmap: Bitmap,
        ticket: CivicTicket
    ): RepairAuditAiResult {
        val prompt = """
            You are the CivicTriage LSG Before/After Repair Verification Auditor for Kerala Local Self-Governments.
            Compare the original reported civic hazard with the newly uploaded After-Repair photo.
            Original Ticket ID: ${ticket.id}
            Department: ${ticket.department.fullName}
            Issue: ${ticket.formalTitle}
            Summary: ${ticket.formalSummary}
            
            If the After-Repair photo shows a clean, repaired, unobstructed roadway, cleared waste/drain, or restored utility infrastructure, set is_resolved=true.
            If the After-Repair photo still shows the unfixed hazard, an irrelevant indoor item, or insufficient repair proof, set is_resolved=false and clearly explain why.
        """.trimIndent()

        val response = withTimeout(60_000L) {
            repairModel.generateContent(
                content {
                    if (beforeBitmap != null) {
                        text("Image 1 (BEFORE - Reported Hazard):")
                        image(beforeBitmap)
                    }
                    text("Image 2 (AFTER - Submitted Repair Proof):")
                    image(afterBitmap)
                    text(prompt)
                }
            )
        }
        val rawJson = response.text ?: throw IllegalStateException("Gemini returned an empty verification response.")
        val json = JSONObject(rawJson)
        return RepairAuditAiResult(
            isResolved = json.optBoolean("is_resolved", false),
            confidenceScore = json.optInt("confidence_score", 85).coerceIn(0, 100),
            verificationNote = json.optString("verification_note", "Visual repair audit completed.")
        )
    }

    suspend fun runPoliceTriage(
        district: KeralaHub,
        incidentDateTime: String,
        statement: String,
        isLockedHouse: Boolean,
        evidenceBitmap: Bitmap?
    ): PoliceTriageAiResult {
        val prompt = """
            You are the Kerala Police THUNA & Pol-App Citizen Safety e-Petition Triage Engine.
            Analyze the citizen's incident statement (English, Malayalam, or Manglish) and draft an official Kerala Police e-Complaint / General Diary (GD) acknowledgement.
            Selected District: ${district.name} (${district.code})
            Default Jurisdictional Station: ${district.defaultPoliceStation}
            Highway Patrol Desk: ${district.highwayPatrolDesk}
            Locked House Intimation Mode: $isLockedHouse
            Incident Date & Time: $incidentDateTime
            Citizen Statement: $statement
            
            Rules:
            - If the incident involves active life danger, road accident obstruction, live crime, assault, or landslide/disaster trap, set is_emergency_life_threat=true and priority="Critical / Immediate".
            - If UPI/financial cyber scam, assign Cyber Crime Police Station (1930) and priority="High" with 1930 golden-hour freeze guidance.
            - If lost wallet/passport/DL/document, assign "Lost Property / Document GD" and priority="Standard".
            - If Locked House Intimation Mode is true, assign "Locked House Intimation (Pol-App Beat Patrol)" and Janamaithri Beat Patrol.
            - Provide 3 to 5 clear required_documents items and crisp formal third-person English formal_petition_summary.
        """.trimIndent()

        val response = withTimeout(60_000L) {
            policeModel.generateContent(
                content {
                    if (evidenceBitmap != null) {
                        image(evidenceBitmap)
                    }
                    text(prompt)
                }
            )
        }
        val rawJson = response.text ?: throw IllegalStateException("Gemini returned an empty police triage response.")
        val json = JSONObject(rawJson)
        val docsArr = json.optJSONArray("required_documents")
        val docs = if (docsArr != null) {
            (0 until docsArr.length()).mapNotNull { docsArr.optString(it).takeIf { s -> s.isNotBlank() } }
        } else listOf("Government-issued Photo ID (Aadhaar / Voter ID)", "Incident details & contact number", "Supporting receipt or photograph")

        return PoliceTriageAiResult(
            caseCategory = json.optString("case_category", if (isLockedHouse) "Locked House Intimation" else "General Police Petition"),
            priority = PolicePriority.fromRaw(json.optString("priority", "Standard")),
            isEmergencyLifeThreat = json.optBoolean("is_emergency_life_threat", false),
            stationName = json.optString("recommended_station", district.defaultPoliceStation),
            specializedUnit = json.optString("specialized_unit", "THUNA Digital Petition Desk"),
            formalSummary = json.optString("formal_petition_summary", statement),
            requiredDocuments = docs,
            legalGuidance = json.optString("legal_guidance", "Retain your QR-verified acknowledgement slip for Kerala Police THUNA / Pol-App follow-up.")
        )
    }

    suspend fun generateTravelGuide(
        origin: KeralaHub,
        destination: KeralaHub,
        hazards: List<CorridorHazardAlert>
    ): TravelGuideBrief {
        val hazardText = if (hazards.isEmpty()) {
            "No active severe civic or police hazards currently reported along this corridor."
        } else {
            hazards.joinToString("\n") {
                "- [${it.sourceType}] ${it.title} (${it.severityLabel}) at ${it.locationLabel}"
            }
        }
        val distKm = SeedDataFactory.haversineKm(origin.lat, origin.lng, destination.lat, destination.lng).toInt()
        val prompt = """
            You are the CivicTriage LSG 3D Kerala & South India Smart Mobility Guide.
            Generate a practical, safety-first corridor travel guide for a traveler going from ${origin.name} (${origin.code}, ${origin.elevationMeters}m ASL) to ${destination.name} (${destination.code}, ${destination.elevationMeters}m ASL), straight-line distance ~$distKm km.
            Origin Railhead: ${origin.railheadLabel} | Origin KSRTC: ${origin.ksrtcHubLabel}
            Destination Railhead: ${destination.railheadLabel} | Destination KSRTC: ${destination.ksrtcHubLabel}
            
            LIVE ACTIVE CORRIDOR HAZARDS FROM K-SMART & KERALA POLICE 112:
            $hazardText
            
            Incorporate every active hazard explicitly into safety_verdict and road_and_ghat_advisory, suggest realistic Kerala/South India stops along this route, and give crisp IRCTC / KSRTC / feeder transfer advice.
        """.trimIndent()

        val response = withTimeout(60_000L) {
            travelGuideModel.generateContent(prompt)
        }
        val rawJson = response.text ?: throw IllegalStateException("Gemini returned an empty travel guide response.")
        val json = JSONObject(rawJson)
        val stopsArr = json.optJSONArray("recommended_stops")
        val stops = if (stopsArr != null) {
            (0 until stopsArr.length()).mapNotNull { stopsArr.optString(it).takeIf { s -> s.isNotBlank() } }
        } else emptyList()

        return TravelGuideBrief(
            corridorHeadline = json.optString("corridor_headline", "${origin.name} to ${destination.name} Smart Corridor Guide"),
            safetyVerdict = json.optString("safety_verdict", if (hazards.isNotEmpty()) "Caution: Active Corridor Hazards" else "Clear Corridor"),
            roadAndGhatAdvisory = json.optString("road_and_ghat_advisory", ""),
            recommendedStops = stops,
            multimodalTransferTip = json.optString("multimodal_transfer_tip", ""),
            bestTravelWindow = json.optString("best_travel_window", "Early morning 06:00 - 10:00 IST")
        )
    }

    fun streamAssistantReply(
        userMessage: String,
        liveContextSummary: String,
        recentHistory: List<ChatMessage>
    ): Flow<String> = flow {
        val systemBrief = """
            You are the CivicTriage LSG AI Assistant for Kerala Local Self-Governments (K-SMART), Kerala Police (THUNA & Pol-App), and Kerala/South India Smart Mobility.
            Respond concisely, clearly, and practically in the user's language (English, Malayalam, or Manglish).
            Use the LIVE SESSION CONTEXT below to answer questions accurately about current open civic tickets, critical alerts, police petitions, travel corridor hazards, and booked IRCTC/KSRTC e-tickets.
            Always highlight relevant Kerala helplines when urgent (112 Police/ERSS, 1930 Cyber Fraud, 1912 KSEB, 1916 KWA, 1077 Disaster Room).
            
            === LIVE SESSION CONTEXT ===
            $liveContextSummary
            ============================
        """.trimIndent()

        val historyText = recentHistory.takeLast(6).joinToString("\n") {
            val role = if (it.isUser) "User" else "Assistant"
            "$role: ${it.text}"
        }

        val fullPrompt = buildString {
            appendLine(systemBrief)
            if (historyText.isNotBlank()) {
                appendLine("\nRecent Conversation:")
                appendLine(historyText)
            }
            appendLine("\nUser: $userMessage")
            append("Assistant:")
        }

        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                assistantModel.generateContentStream(fullPrompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Assistant returned an empty response.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Assistant streaming error", e)
            throw e
        }
    }
}
