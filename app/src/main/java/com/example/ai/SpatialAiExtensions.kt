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

private const val TAG = "SpatialAiExtensions"

/**
 * Firebase AI Logic (gemini-3.8-flash) engines for Healthcare Symptom Pre-Triage,
 * AI Study Plan Generator, Admission SOP Autofill, Weekend Itinerary Planner,
 * Event Management AI, and Multimodal Agentic AI Co-Pilot.
 */
class SpatialAiExtensions {

    private val symptomSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "urgency_band" to Schema.enumeration(listOf("Emergency (Dial 108 Now)", "Urgent OPD Today", "Routine OP / Tele-OPD"), "Clinical triage urgency band."),
                "recommended_specialty" to Schema.string("Best matching hospital specialty e.g. Cardiology, General Medicine, Pediatrics, Orthopedics, Neurology."),
                "summary" to Schema.string("Clear 2-sentence non-diagnostic pre-triage assessment with disclaimer."),
                "immediate_steps" to Schema.array(Schema.string(), "3 to 4 practical safe immediate care steps."),
                "esanjeevani_advice" to Schema.string("Guidance referencing eSanjeevani Kerala Tele-OPD hours (08:00 AM - 08:00 PM IST) and nearby Kerala hospital OP options.")
            )
        )
    }

    private val studyPlanSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "summary" to Schema.string("Motivational 1-2 sentence strategy overview."),
                "tasks" to Schema.array(
                    Schema.obj(
                        properties = mapOf(
                            "day_label" to Schema.string("e.g. Day 1, Day 2, Day 3"),
                            "time_block" to Schema.string("e.g. 06:30 - 08:30 AM"),
                            "topic" to Schema.string("Specific high-yield study block or mock drill.")
                        )
                    ),
                    "6 to 8 structured checkable study blocks across upcoming days."
                )
            )
        )
    }

    private val weekendSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "headline" to Schema.string("Vibrant headline for this Sat-Sun itinerary."),
                "slots" to Schema.array(
                    Schema.obj(
                        properties = mapOf(
                            "day" to Schema.enumeration(listOf("Saturday", "Sunday"), "Day of weekend."),
                            "time" to Schema.string("e.g. 08:30 AM, 01:00 PM, 05:30 PM"),
                            "activity" to Schema.string("Crisp experience/food/landmark plan."),
                            "location_query" to Schema.string("Google Maps searchable place name in Kerala/India."),
                            "estimated_cost_inr" to Schema.integer("Estimated INR spend for this slot.")
                        )
                    ),
                    "6 to 8 chronological Saturday & Sunday slots."
                )
            )
        )
    }

    private val symptomModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = symptomSchema
                temperature = 0.25f
            }
        )
    }

    private val studyPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = studyPlanSchema
                temperature = 0.35f
            }
        )
    }

    private val weekendModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = weekendSchema
                temperature = 0.45f
            }
        )
    }

    private val generalModel by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
    }

    suspend fun runSymptomPreTriage(
        symptoms: String,
        age: Int,
        district: String
    ): SymptomPreTriageResult {
        val prompt = """
            You are a safe Healthcare Pre-Triage Assistant for Kerala citizens ($district).
            Patient Age: $age. Reported symptoms: $symptoms.
            Provide non-diagnostic pre-triage urgency, recommend the best specialty from Kerala hospitals, list 3-4 immediate safe actions, and reference eSanjeevani Kerala Tele-OPD hours (08:00 AM - 08:00 PM IST) and 108 Ambulance for chest pain/stroke/severe breathing difficulty.
        """.trimIndent()
        val response = withTimeout(60_000L) { symptomModel.generateContent(prompt) }
        val json = JSONObject(response.text ?: throw IllegalStateException("Empty symptom pre-triage response."))
        val stepsArr = json.optJSONArray("immediate_steps")
        val steps = if (stepsArr != null) {
            (0 until stepsArr.length()).mapNotNull { stepsArr.optString(it).takeIf { s -> s.isNotBlank() } }
        } else listOf("Stay hydrated and rest.", "Carry your ABHA ID or medical records to the OP counter.")

        return SymptomPreTriageResult(
            urgencyBand = json.optString("urgency_band", "Routine OP / Tele-OPD"),
            recommendedSpecialty = json.optString("recommended_specialty", "General Medicine"),
            summary = json.optString("summary", "Please consult a qualified physician for a full clinical evaluation."),
            immediateSteps = steps,
            eSanjeevaniAdvice = json.optString("esanjeevani_advice", "eSanjeevani Kerala Free Tele-OPD operates 08:00 AM – 08:00 PM IST daily.")
        )
    }

    suspend fun generateStudyPlan(
        examTitle: String,
        dailyHours: Int,
        focusTopics: String
    ): StudyPlanRecord {
        val prompt = """
            Build a practical, high-yield checkable study plan for: $examTitle.
            Available study time: $dailyHours hours/day. Focus areas: ${focusTopics.ifBlank { "Core syllabus, previous year questions, and timed mock drills" }}.
            Generate 6 to 8 specific time-blocked tasks across Day 1 to Day 4.
        """.trimIndent()
        val response = withTimeout(60_000L) { studyPlanModel.generateContent(prompt) }
        val json = JSONObject(response.text ?: throw IllegalStateException("Empty study plan response."))
        val arr = json.optJSONArray("tasks")
        val tasks = if (arr != null) {
            (0 until arr.length()).mapNotNull { idx ->
                val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                StudyPlanTask(
                    id = "st_${System.currentTimeMillis()}_$idx",
                    dayLabel = o.optString("day_label", "Day ${idx / 2 + 1}"),
                    timeBlock = o.optString("time_block", "07:00 - 09:00 AM"),
                    topic = o.optString("topic", "Focused Revision Block"),
                    completed = false
                )
            }
        } else emptyList()

        return StudyPlanRecord(
            id = "plan_${System.currentTimeMillis()}",
            examTitle = examTitle,
            dailyHours = dailyHours,
            summary = json.optString("summary", "Structured daily revision roadmap tailored for $examTitle."),
            tasks = tasks,
            createdAt = currentShortStamp()
        )
    }

    suspend fun generateAdmissionSop(
        profile: UserAccountProfile,
        program: UniversityProgram
    ): String {
        val prompt = """
            Draft a crisp, compelling 140-word Statement of Purpose (SOP) for an admission application.
            Applicant: ${profile.fullName} from ${profile.homeDistrict}.
            Academic Background: ${profile.academicTrack}.
            Target Institution: ${program.institution} — ${program.programName} (${program.location}).
            Highlight practical civic-tech curiosity, analytical rigor, and Kerala community impact. Return plain text only.
        """.trimIndent()
        val response = withTimeout(60_000L) { generalModel.generateContent(prompt) }
        return response.text?.trim()?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Gemini returned an empty SOP.")
    }

    suspend fun generateWeekendPlan(
        destination: String,
        mood: String,
        budgetInr: Int
    ): WeekendPlanRecord {
        val prompt = """
            Create an hour-by-hour Saturday & Sunday weekend itinerary in/around $destination (Kerala / India).
            Vibe/Mood: $mood. Target Total Budget: ₹$budgetInr.
            Include real local food spots, scenic viewpoints, cafés, and realistic per-slot INR costs summing near ₹$budgetInr.
        """.trimIndent()
        val response = withTimeout(60_000L) { weekendModel.generateContent(prompt) }
        val json = JSONObject(response.text ?: throw IllegalStateException("Empty weekend itinerary response."))
        val arr = json.optJSONArray("slots")
        val slots = if (arr != null) {
            (0 until arr.length()).mapNotNull { idx ->
                val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                WeekendSlot(
                    day = o.optString("day", if (idx < 3) "Saturday" else "Sunday"),
                    time = o.optString("time", "10:00 AM"),
                    activity = o.optString("activity", "Explore local attraction"),
                    locationQuery = o.optString("location_query", destination),
                    estimatedCostInr = o.optInt("estimated_cost_inr", 350).coerceAtLeast(0)
                )
            }
        } else emptyList()

        return WeekendPlanRecord(
            id = "wknd_${System.currentTimeMillis()}",
            destination = destination,
            mood = mood,
            totalBudgetInr = slots.sumOf { it.estimatedCostInr }.takeIf { it > 0 } ?: budgetInr,
            headline = json.optString("headline", "$destination $mood Weekend Escape"),
            slots = slots,
            createdAt = currentShortStamp()
        )
    }

    suspend fun generateEventPlan(
        eventType: String,
        headcount: Int,
        spotName: String,
        budgetInr: Int
    ): String {
        val prompt = """
            Plan a practical $eventType for $headcount people at $spotName (Kerala) within a budget of ₹$budgetInr.
            Provide:
            1) 3-hour run-of-show timeline
            2) Food & hydration quantities per person
            3) Quick logistics checklist (parking, waste disposal, backup rain plan).
            Keep it concise and scannable in bullet points.
        """.trimIndent()
        val response = withTimeout(60_000L) { generalModel.generateContent(prompt) }
        return response.text?.trim()?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Gemini returned an empty event plan.")
    }

    fun streamAgenticCoPilot(
        userMessage: String,
        liveContextSummary: String,
        recentHistory: List<ChatMessage>,
        attachedBitmap: Bitmap?
    ): Flow<String> = flow {
        val systemBrief = """
            You are the CivicTriage LSG Agentic Spatial Co-Pilot for Kerala & Pan-India citizens.
            You understand slash commands (/triage, /public-service, /fly, /health, /jobs, /event, /expense, /study)
            and live @ record mentions (@Tickets, @Budget, @Bookings, @Appointments, @Jobs).
            Respond concisely, accurately, and practically in the user's language (English, Malayalam, or Manglish).
            Reference exact live numbers and records from the user's isolated vault below.
            Include emergency helplines when relevant: 112 Police, 108 Ambulance, 1930 Cyber Fraud, 1912 KSEB, 1916 KWA.
            
            === ACTIVE USER ISOLATED VAULT CONTEXT ===
            $liveContextSummary
            ==========================================
        """.trimIndent()

        val historyText = recentHistory.takeLast(6).joinToString("\n") {
            val role = if (it.isUser) "User" else "Co-Pilot"
            "$role: ${it.text}"
        }

        val fullPrompt = buildString {
            appendLine(systemBrief)
            if (historyText.isNotBlank()) {
                appendLine("\nRecent Conversation:")
                appendLine(historyText)
            }
            appendLine("\nUser: $userMessage")
            append("Co-Pilot:")
        }

        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                val flowStream = if (attachedBitmap != null) {
                    generalModel.generateContentStream(
                        content {
                            image(attachedBitmap)
                            text(fullPrompt)
                        }
                    )
                } else {
                    generalModel.generateContentStream(fullPrompt)
                }
                flowStream.collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Co-Pilot returned an empty response.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Agentic Co-Pilot streaming error", e)
            throw e
        }
    }

    private fun currentShortStamp(): String =
        java.text.SimpleDateFormat("dd MMM, hh:mm a", java.util.Locale.US).format(java.util.Date())
}
