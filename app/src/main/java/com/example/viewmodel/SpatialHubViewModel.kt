package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.SpatialAiExtensions
import com.example.data.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private const val TAG = "SpatialHubVM"

data class SpatialHubUiState(
    val activeUser: UserAccountProfile? = null,
    val savedProfiles: List<UserAccountProfile> = emptyList(),
    val cloudSyncStatus: String = "Local Vault",
    val hubToast: String? = null,

    // K-SMART & Public Services
    val ksmartRequests: List<KSmartCertificateRequest> = emptyList(),
    val petitions: List<MassPetition> = SpatialCatalog.initialPetitions,
    val digiLockerItems: List<DigiLockerChecklistItem> = SpatialCatalog.initialDigiLockerItems,

    // Healthcare & Wellness
    val appointments: List<HospitalAppointment> = emptyList(),
    val symptomResult: SymptomPreTriageResult? = null,
    val isAnalyzingSymptoms: Boolean = false,
    val symptomError: String? = null,

    // Education & Jobs
    val studyPlans: List<StudyPlanRecord> = emptyList(),
    val isGeneratingStudyPlan: Boolean = false,
    val studyPlanError: String? = null,
    val admissions: List<AdmissionApplication> = emptyList(),
    val isGeneratingSop: Boolean = false,
    val jobApplications: List<JobApplicationRecord> = emptyList(),

    // Lifestyle, Weekend AI, Event Food & Expenses
    val weekendPlans: List<WeekendPlanRecord> = emptyList(),
    val isGeneratingWeekend: Boolean = false,
    val weekendError: String? = null,
    val eventPlanText: String = "",
    val isGeneratingEventPlan: Boolean = false,
    val eventPlanError: String? = null,
    val foodOrders: List<EventFoodOrder> = emptyList(),
    val expenses: List<ExpenseEntry> = emptyList(),
    val monthlyBudgetInr: Int = 15000,

    // Agentic AI Co-Pilot (per-user persisted chat history)
    val copilotMessages: List<ChatMessage> = emptyList(),
    val isCopilotStreaming: Boolean = false,
    val copilotError: String? = null,
    val copilotTtsEnabled: Boolean = false
) {
    val totalSpentInr: Int
        get() = expenses.sumOf { it.amountInr }
}

class SpatialHubViewModel(application: Application) : AndroidViewModel(application) {

    private val localStore = LocalMultiUserVaultStore(application)
    private val cloudRepo: FirestoreVaultRepository? = try {
        FirestoreVaultRepository(application)
    } catch (e: Exception) {
        Log.w(TAG, "Firestore repository init skipped: ${e.message}")
        null
    }
    private val ai = SpatialAiExtensions()
    private var cloudObserverJob: Job? = null

    private val _state = MutableStateFlow(SpatialHubUiState())
    val state: StateFlow<SpatialHubUiState> = _state.asStateFlow()

    init {
        val profiles = localStore.listSavedProfiles()
        val firebaseUser = try { Firebase.auth.currentUser } catch (_: Exception) { null }
        val activeUid = localStore.getActiveUserId()

        _state.update { it.copy(savedProfiles = profiles) }

        if (firebaseUser != null) {
            activateGoogleUser(firebaseUser)
        } else if (!activeUid.isNullOrBlank()) {
            val saved = profiles.firstOrNull { it.userId == activeUid }
            if (saved != null) {
                activateLocalProfile(saved)
            }
        }
    }

    fun clearHubToast() = _state.update { it.copy(hubToast = null) }

    fun setCopilotTtsEnabled(enabled: Boolean) = _state.update { it.copy(copilotTtsEnabled = enabled) }

    // --- Multi-User Auth & Account Switching ---
    fun activateGoogleUser(fbUser: FirebaseUser) {
        val existing = localStore.listSavedProfiles().firstOrNull { it.userId == fbUser.uid }
        val profile = existing ?: UserAccountProfile(
            userId = fbUser.uid,
            fullName = fbUser.displayName?.takeIf { it.isNotBlank() } ?: "Kerala Citizen",
            email = fbUser.email.orEmpty(),
            homeDistrict = "Pathanamthitta, Kerala",
            role = AccountRole.CITIZEN,
            academicTrack = "B.Tech CS / Kerala PSC",
            abhaId = "",
            monthlyBudgetInr = 15000,
            authMode = AuthProviderMode.GOOGLE_CLOUD
        )
        localStore.saveProfile(profile)
        localStore.setActiveUserId(profile.userId)
        loadUserVault(profile)

        // Sync cloud profile & attach scoped Firestore listener ONLY when authenticated via Google
        viewModelScope.launch {
            cloudRepo?.let { repo ->
                val remote = repo.loadUserProfile().getOrNull()
                if (remote != null) {
                    val merged = profile.copy(
                        fullName = remote.fullName.ifBlank { profile.fullName },
                        homeDistrict = remote.homeDistrict.ifBlank { profile.homeDistrict },
                        role = if (remote.accountRole == "OFFICER") AccountRole.OFFICER else AccountRole.CITIZEN,
                        academicTrack = remote.academicTrack.ifBlank { profile.academicTrack },
                        abhaId = remote.abhaId.ifBlank { profile.abhaId },
                        monthlyBudgetInr = remote.monthlyBudgetInr.toInt().takeIf { it > 0 } ?: profile.monthlyBudgetInr
                    )
                    localStore.saveProfile(merged)
                    _state.update { it.copy(activeUser = merged, monthlyBudgetInr = merged.monthlyBudgetInr, cloudSyncStatus = "Firestore Cloud Synced") }
                } else {
                    val savedRes = repo.saveUserProfile(profile)
                    _state.update {
                        it.copy(cloudSyncStatus = if (savedRes.isSuccess) "Firestore Cloud Synced" else "Local Vault (Offline)")
                    }
                }
                startCloudVaultObserver()
            }
        }
    }

    private fun startCloudVaultObserver() {
        cloudObserverJob?.cancel()
        val repo = cloudRepo ?: return
        cloudObserverJob = viewModelScope.launch {
            repo.observeVaultRecords()
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    _state.update { it.copy(cloudSyncStatus = "Local Vault (Cloud Paused)") }
                }
                .collect { remoteRecords ->
                    if (remoteRecords.isNotEmpty()) {
                        _state.update { it.copy(cloudSyncStatus = "Firestore Synced (${remoteRecords.size})") }
                    }
                }
        }
    }

    fun createLocalAccount(
        fullName: String,
        email: String,
        passcode: String,
        homeDistrict: String,
        role: AccountRole,
        academicTrack: String,
        abhaId: String
    ): String? {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) return "Please enter your full name."
        if (!cleanEmail.contains("@")) return "Please enter a valid email address."
        if (passcode.length < 4) return "Passcode must be at least 4 characters."

        val uid = "local_${cleanEmail.replace(Regex("[^a-z0-9]"), "_").take(36)}"
        val profile = UserAccountProfile(
            userId = uid,
            fullName = cleanName,
            email = cleanEmail,
            homeDistrict = homeDistrict.ifBlank { "Pathanamthitta, Kerala" },
            role = role,
            academicTrack = academicTrack.ifBlank { "B.Tech CS / Kerala PSC" },
            abhaId = abhaId.trim(),
            monthlyBudgetInr = 15000,
            authMode = AuthProviderMode.LOCAL_PROFILE
        )
        localStore.saveProfile(profile, passcodePlain = passcode)
        localStore.setActiveUserId(uid)
        activateLocalProfile(profile)
        return null
    }

    fun signInLocalAccount(email: String, passcode: String): String? {
        val matched = localStore.verifyLocalProfile(email, passcode)
            ?: return "Account not found or passcode incorrect. Create a new account or tap Continue as Demo Citizen."
        localStore.setActiveUserId(matched.userId)
        activateLocalProfile(matched)
        return null
    }

    fun continueAsDemoCitizen() {
        val demoProfile = UserAccountProfile(
            userId = "demo_citizen_pta",
            fullName = "Arjit Anil (Demo Citizen)",
            email = "demo.citizen@kerala.lsg.in",
            homeDistrict = "Pathanamthitta, Kerala",
            role = AccountRole.CITIZEN,
            academicTrack = "B.Tech CSE · Kerala PSC & Technopark",
            abhaId = "91-4523-8812-3401",
            monthlyBudgetInr = 18000,
            authMode = AuthProviderMode.DEMO_CITIZEN
        )
        localStore.saveProfile(demoProfile)
        localStore.setActiveUserId(demoProfile.userId)
        activateLocalProfile(demoProfile)
    }

    fun switchToSavedProfile(profile: UserAccountProfile) {
        if (profile.authMode == AuthProviderMode.GOOGLE_CLOUD && Firebase.auth.currentUser?.uid == profile.userId) {
            activateGoogleUser(Firebase.auth.currentUser!!)
        } else {
            localStore.setActiveUserId(profile.userId)
            activateLocalProfile(profile)
        }
    }

    fun signOutCurrentSession() {
        cloudObserverJob?.cancel()
        cloudObserverJob = null
        localStore.setActiveUserId(null)
        _state.update {
            it.copy(
                activeUser = null,
                cloudSyncStatus = "Signed Out",
                savedProfiles = localStore.listSavedProfiles()
            )
        }
    }

    private fun activateLocalProfile(profile: UserAccountProfile) {
        cloudObserverJob?.cancel()
        cloudObserverJob = null
        loadUserVault(profile)
    }

    private fun loadUserVault(profile: UserAccountProfile) {
        val uid = profile.userId
        val ksmart = VaultJsonCodec.decodeKSmart(localStore.loadUserJson(uid, "ksmart"))
        val petitions = VaultJsonCodec.decodePetitions(localStore.loadUserJson(uid, "petitions"))
            .ifEmpty { SpatialCatalog.initialPetitions }
        val appts = VaultJsonCodec.decodeAppointments(localStore.loadUserJson(uid, "appointments"))
        val studies = VaultJsonCodec.decodeStudyPlans(localStore.loadUserJson(uid, "study_plans"))
        val admissions = VaultJsonCodec.decodeAdmissions(localStore.loadUserJson(uid, "admissions"))
        val jobs = VaultJsonCodec.decodeJobApps(localStore.loadUserJson(uid, "job_apps"))
        val weekends = VaultJsonCodec.decodeWeekendPlans(localStore.loadUserJson(uid, "weekend_plans"))
        val orders = VaultJsonCodec.decodeFoodOrders(localStore.loadUserJson(uid, "food_orders"))
        val expenses = VaultJsonCodec.decodeExpenses(localStore.loadUserJson(uid, "expenses"))
        val chat = VaultJsonCodec.decodeChat(localStore.loadUserJson(uid, "chat_history")).ifEmpty {
            listOf(
                ChatMessage(
                    id = "copilot_welcome_$uid",
                    isUser = false,
                    text = "Namaskaram ${profile.fullName.substringBefore(" ")}! I'm your Agentic Spatial Co-Pilot. Try slash commands like /health, /fly, /study, /event, /expense or mention @Tickets, @Budget, @Bookings.",
                    timestamp = shortTime()
                )
            )
        }

        _state.update {
            it.copy(
                activeUser = profile,
                savedProfiles = localStore.listSavedProfiles(),
                cloudSyncStatus = profile.authMode.label,
                ksmartRequests = ksmart,
                petitions = petitions,
                appointments = appts,
                studyPlans = studies,
                admissions = admissions,
                jobApplications = jobs,
                weekendPlans = weekends,
                foodOrders = orders,
                expenses = expenses,
                monthlyBudgetInr = profile.monthlyBudgetInr,
                copilotMessages = chat,
                symptomResult = null,
                eventPlanText = ""
            )
        }
    }

    private fun syncCloudRecordIfSignedIn(
        recordId: String,
        recordType: String,
        title: String,
        subtitle: String = "",
        status: String = "ACTIVE",
        category: String = "",
        amountInr: Int = 0,
        metadata: Map<String, String> = emptyMap()
    ) {
        val user = _state.value.activeUser ?: return
        if (user.authMode != AuthProviderMode.GOOGLE_CLOUD || Firebase.auth.currentUser == null) return
        viewModelScope.launch {
            cloudRepo?.upsertVaultRecord(
                recordId = recordId,
                recordType = recordType,
                title = title,
                subtitle = subtitle,
                status = status,
                category = category,
                district = user.homeDistrict,
                amountInr = amountInr,
                metadata = metadata
            )
        }
    }

    // --- K-SMART & Public Services ---
    fun submitKSmartCertificate(serviceType: String, wardOrDistrict: String, details: String) {
        val user = _state.value.activeUser ?: return
        val req = KSmartCertificateRequest(
            id = "KSM-SVC-${Random.nextInt(10000, 99999)}",
            serviceType = serviceType,
            applicantName = user.fullName,
            wardOrDistrict = wardOrDistrict.ifBlank { user.homeDistrict },
            details = details.ifBlank { "Standard K-SMART digital citizen application." },
            status = "In Ward Verification",
            createdAt = shortStamp()
        )
        val updated = listOf(req) + _state.value.ksmartRequests
        localStore.saveUserJson(user.userId, "ksmart", VaultJsonCodec.encodeKSmart(updated))
        _state.update { it.copy(ksmartRequests = updated, hubToast = "K-SMART Application ${req.id} filed!") }
        syncCloudRecordIfSignedIn(req.id, "ksmart_service", req.serviceType, req.details, req.status, "K-SMART")
    }

    fun toggleCoSignPetition(petitionId: String) {
        val user = _state.value.activeUser ?: return
        val updated = _state.value.petitions.map { p ->
            if (p.id == petitionId) {
                val nowSigned = !p.signedByCurrentUser
                p.copy(
                    signedByCurrentUser = nowSigned,
                    coSignCount = (p.coSignCount + if (nowSigned) 1 else -1).coerceAtLeast(0)
                )
            } else p
        }
        localStore.saveUserJson(user.userId, "petitions", VaultJsonCodec.encodePetitions(updated))
        _state.update { it.copy(petitions = updated) }
    }

    fun createPetition(title: String, ward: String, category: String, description: String) {
        val user = _state.value.activeUser ?: return
        if (title.isBlank()) return
        val pet = MassPetition(
            id = "pet_${System.currentTimeMillis()}",
            title = title.trim(),
            ward = ward.ifBlank { user.homeDistrict },
            category = category,
            description = description.trim().ifBlank { "Community ward petition initiated via CivicTriage K-SMART." },
            coSignCount = 1,
            targetQuorum = 50,
            signedByCurrentUser = true
        )
        val updated = listOf(pet) + _state.value.petitions
        localStore.saveUserJson(user.userId, "petitions", VaultJsonCodec.encodePetitions(updated))
        _state.update { it.copy(petitions = updated, hubToast = "Neighborhood mass petition published!") }
        syncCloudRecordIfSignedIn(pet.id, "petition", pet.title, pet.description, "OPEN", pet.category)
    }

    fun toggleDigiLockerItem(id: String) {
        _state.update { state ->
            state.copy(
                digiLockerItems = state.digiLockerItems.map { item ->
                    if (item.id == id) item.copy(ready = !item.ready) else item
                }
            )
        }
    }

    fun recordUtilityBillPayment(biller: String, consumerNo: String, amountPaid: Int, utr: String) {
        logExpense(
            title = "$biller Bill ($consumerNo)",
            category = "Civic & Utilities",
            amountInr = amountPaid,
            paymentRef = utr
        )
        _state.update { it.copy(hubToast = "$biller paid (₹$amountPaid · UTR $utr) & logged to Expenses!") }
    }

    // --- Healthcare & Wellness ---
    fun bookHospitalAppointment(
        hospitalName: String,
        doctorName: String,
        specialty: String,
        isGovt: Boolean,
        dateLabel: String,
        timeSlot: String,
        patientName: String,
        patientAge: Int,
        abhaId: String,
        feePaidInr: Int,
        utrRef: String
    ) {
        val user = _state.value.activeUser ?: return
        val slip = HospitalAppointment(
            slipId = (if (isGovt) "KL-OP-" else "PVT-OP-") + Random.nextInt(100000, 999999),
            hospitalName = hospitalName,
            doctorName = doctorName,
            specialty = specialty,
            isGovt = isGovt,
            dateLabel = dateLabel,
            timeSlot = timeSlot,
            patientName = patientName.ifBlank { user.fullName },
            patientAge = patientAge.coerceIn(1, 115),
            abhaId = abhaId.trim(),
            feePaidInr = feePaidInr,
            utrRef = utrRef,
            status = if (isGovt) "Free Govt QR e-OP Issued" else "Paid & Confirmed",
            createdAt = shortStamp()
        )
        val updated = listOf(slip) + _state.value.appointments
        localStore.saveUserJson(user.userId, "appointments", VaultJsonCodec.encodeAppointments(updated))
        _state.update { it.copy(appointments = updated, hubToast = "OP Slip ${slip.slipId} issued for $hospitalName") }
        syncCloudRecordIfSignedIn(
            slip.slipId,
            "hospital_appointment",
            "$hospitalName — $specialty",
            "${slip.doctorName} · $dateLabel $timeSlot",
            slip.status,
            "Healthcare",
            feePaidInr
        )
        if (feePaidInr > 0) {
            logExpense(
                title = "OP Consultation: $hospitalName ($specialty)",
                category = "Healthcare",
                amountInr = feePaidInr,
                paymentRef = utrRef
            )
        }
    }

    fun runSymptomPreTriage(symptoms: String, age: Int) {
        if (symptoms.trim().length < 4 || _state.value.isAnalyzingSymptoms) return
        val district = _state.value.activeUser?.homeDistrict ?: "Pathanamthitta, Kerala"
        viewModelScope.launch {
            _state.update { it.copy(isAnalyzingSymptoms = true, symptomError = null) }
            try {
                val res = ai.runSymptomPreTriage(symptoms, age, district)
                _state.update { it.copy(isAnalyzingSymptoms = false, symptomResult = res) }
            } catch (e: TimeoutCancellationException) {
                _state.update { it.copy(isAnalyzingSymptoms = false, symptomError = "Symptom pre-triage timed out. Please retry.") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isAnalyzingSymptoms = false, symptomError = e.localizedMessage ?: "Symptom pre-triage failed.") }
            }
        }
    }

    // --- Education & Jobs ---
    fun generateStudyPlan(examTitle: String, dailyHours: Int, focusTopics: String) {
        val user = _state.value.activeUser ?: return
        if (examTitle.isBlank() || _state.value.isGeneratingStudyPlan) return
        viewModelScope.launch {
            _state.update { it.copy(isGeneratingStudyPlan = true, studyPlanError = null) }
            try {
                val plan = ai.generateStudyPlan(examTitle.trim(), dailyHours.coerceIn(1, 14), focusTopics)
                val updated = listOf(plan) + _state.value.studyPlans
                localStore.saveUserJson(user.userId, "study_plans", VaultJsonCodec.encodeStudyPlans(updated))
                _state.update { it.copy(isGeneratingStudyPlan = false, studyPlans = updated, hubToast = "AI Study Plan generated for ${plan.examTitle}!") }
                syncCloudRecordIfSignedIn(plan.id, "study_plan", plan.examTitle, plan.summary, "ACTIVE", "Education")
            } catch (e: TimeoutCancellationException) {
                _state.update { it.copy(isGeneratingStudyPlan = false, studyPlanError = "Study plan generation timed out.") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isGeneratingStudyPlan = false, studyPlanError = e.localizedMessage ?: "Failed to generate study plan.") }
            }
        }
    }

    fun toggleStudyTask(planId: String, taskId: String) {
        val user = _state.value.activeUser ?: return
        val updated = _state.value.studyPlans.map { plan ->
            if (plan.id == planId) {
                plan.copy(tasks = plan.tasks.map { t -> if (t.id == taskId) t.copy(completed = !t.completed) else t })
            } else plan
        }
        localStore.saveUserJson(user.userId, "study_plans", VaultJsonCodec.encodeStudyPlans(updated))
        _state.update { it.copy(studyPlans = updated) }
    }

    fun generateAndSubmitAdmission(program: UniversityProgram) {
        val user = _state.value.activeUser ?: return
        if (_state.value.isGeneratingSop) return
        viewModelScope.launch {
            _state.update { it.copy(isGeneratingSop = true) }
            try {
                val sop = ai.generateAdmissionSop(user, program)
                val app = AdmissionApplication(
                    id = "ADM-${Random.nextInt(10000, 99999)}",
                    institution = program.institution,
                    programName = program.programName,
                    applicantName = user.fullName,
                    sopText = sop,
                    status = "Autofilled & Submitted",
                    createdAt = shortStamp()
                )
                val updated = listOf(app) + _state.value.admissions
                localStore.saveUserJson(user.userId, "admissions", VaultJsonCodec.encodeAdmissions(updated))
                _state.update { it.copy(isGeneratingSop = false, admissions = updated, hubToast = "1-Click SOP & Admission filed for ${program.institution}!") }
                syncCloudRecordIfSignedIn(app.id, "admission", "${program.institution} · ${program.programName}", sop.take(200), app.status, "Education")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isGeneratingSop = false, hubToast = e.localizedMessage ?: "SOP generation failed.") }
            }
        }
    }

    fun applyToJobWithProfile(job: JobListing) {
        val user = _state.value.activeUser ?: return
        if (_state.value.jobApplications.any { it.jobId == job.id }) {
            _state.update { it.copy(hubToast = "Already applied to ${job.title}") }
            return
        }
        val app = JobApplicationRecord(
            id = "JOB-${Random.nextInt(10000, 99999)}",
            jobId = job.id,
            jobTitle = job.title,
            organization = job.organization,
            applicantName = user.fullName,
            status = "Smart Profile Submitted",
            createdAt = shortStamp()
        )
        val updated = listOf(app) + _state.value.jobApplications
        localStore.saveUserJson(user.userId, "job_apps", VaultJsonCodec.encodeJobApps(updated))
        _state.update { it.copy(jobApplications = updated, hubToast = "1-Click applied to ${job.title} (${job.organization})!") }
        syncCloudRecordIfSignedIn(app.id, "job_app", job.title, job.organization, app.status, job.category)
    }

    // --- Lifestyle, Weekend AI, Event Management Food-to-Spot & Expenses ---
    fun generateWeekendPlan(destination: String, mood: String, budgetInr: Int) {
        val user = _state.value.activeUser ?: return
        if (_state.value.isGeneratingWeekend) return
        viewModelScope.launch {
            _state.update { it.copy(isGeneratingWeekend = true, weekendError = null) }
            try {
                val plan = ai.generateWeekendPlan(destination.ifBlank { "Pathanamthitta & Gavi" }, mood, budgetInr.coerceAtLeast(500))
                val updated = listOf(plan) + _state.value.weekendPlans
                localStore.saveUserJson(user.userId, "weekend_plans", VaultJsonCodec.encodeWeekendPlans(updated))
                _state.update { it.copy(isGeneratingWeekend = false, weekendPlans = updated, hubToast = "Weekend Sat-Sun AI itinerary ready!") }
                syncCloudRecordIfSignedIn(plan.id, "weekend_plan", plan.headline, plan.destination, "PLANNED", "Lifestyle", plan.totalBudgetInr)
            } catch (e: TimeoutCancellationException) {
                _state.update { it.copy(isGeneratingWeekend = false, weekendError = "Weekend AI planner timed out.") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isGeneratingWeekend = false, weekendError = e.localizedMessage ?: "Failed to build itinerary.") }
            }
        }
    }

    fun generateEventPlan(eventType: String, headcount: Int, spotName: String, budgetInr: Int) {
        if (_state.value.isGeneratingEventPlan) return
        viewModelScope.launch {
            _state.update { it.copy(isGeneratingEventPlan = true, eventPlanError = null) }
            try {
                val plan = ai.generateEventPlan(eventType, headcount.coerceIn(2, 500), spotName.ifBlank { "Pathanamthitta Turf / Meetup Spot" }, budgetInr.coerceAtLeast(500))
                _state.update { it.copy(isGeneratingEventPlan = false, eventPlanText = plan) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isGeneratingEventPlan = false, eventPlanError = e.localizedMessage ?: "Event planner failed.") }
            }
        }
    }

    fun placeEventFoodOrder(
        eventTitle: String,
        platter: EventFoodPlatter,
        quantity: Int,
        spotLocation: String,
        paidAmount: Int,
        utr: String
    ) {
        val user = _state.value.activeUser ?: return
        val order = EventFoodOrder(
            orderId = "FD-${Random.nextInt(10000, 99999)}",
            eventTitle = eventTitle.ifBlank { "On-Spot Meetup" },
            platterName = platter.name,
            quantity = quantity.coerceAtLeast(1),
            spotLocation = spotLocation.ifBlank { user.homeDistrict },
            amountPaidInr = paidAmount,
            utrRef = utr,
            status = FoodOrderStatus.PREPARING,
            createdAt = shortStamp()
        )
        val updated = listOf(order) + _state.value.foodOrders
        localStore.saveUserJson(user.userId, "food_orders", VaultJsonCodec.encodeFoodOrders(updated))
        _state.update { it.copy(foodOrders = updated, hubToast = "Food Order ${order.orderId} confirmed! Live tracking started.") }
        syncCloudRecordIfSignedIn(order.orderId, "food_order", "${order.platterName} x${order.quantity}", order.spotLocation, order.status.label, "Food & Events", paidAmount)
        logExpense(
            title = "Event Food: ${order.platterName} (${order.spotLocation})",
            category = "Food & Events",
            amountInr = paidAmount,
            paymentRef = utr
        )
    }

    fun advanceFoodOrderStatus(orderId: String) {
        val user = _state.value.activeUser ?: return
        val updated = _state.value.foodOrders.map { o ->
            if (o.orderId == orderId) {
                val next = when (o.status) {
                    FoodOrderStatus.PREPARING -> FoodOrderStatus.EN_ROUTE
                    FoodOrderStatus.EN_ROUTE -> FoodOrderStatus.DELIVERED
                    FoodOrderStatus.DELIVERED -> FoodOrderStatus.DELIVERED
                }
                o.copy(status = next)
            } else o
        }
        localStore.saveUserJson(user.userId, "food_orders", VaultJsonCodec.encodeFoodOrders(updated))
        _state.update { it.copy(foodOrders = updated) }
    }

    fun logExpense(title: String, category: String, amountInr: Int, paymentRef: String = "Manual") {
        val user = _state.value.activeUser ?: return
        if (amountInr <= 0 || title.isBlank()) return
        val entry = ExpenseEntry(
            id = "EXP-${System.currentTimeMillis()}-${Random.nextInt(10, 99)}",
            title = title.trim(),
            category = category,
            amountInr = amountInr,
            paymentRef = paymentRef,
            createdAt = shortStamp()
        )
        val updated = listOf(entry) + _state.value.expenses
        localStore.saveUserJson(user.userId, "expenses", VaultJsonCodec.encodeExpenses(updated))
        _state.update { it.copy(expenses = updated) }
        syncCloudRecordIfSignedIn(entry.id, "expense", entry.title, entry.paymentRef, "LOGGED", entry.category, entry.amountInr)
    }

    fun updateMonthlyBudget(newBudget: Int) {
        val user = _state.value.activeUser ?: return
        val clamped = newBudget.coerceIn(1000, 1_000_000)
        val updatedProfile = user.copy(monthlyBudgetInr = clamped)
        localStore.saveProfile(updatedProfile)
        _state.update { it.copy(activeUser = updatedProfile, monthlyBudgetInr = clamped, hubToast = "Monthly budget updated to ₹$clamped") }
        if (user.authMode == AuthProviderMode.GOOGLE_CLOUD && Firebase.auth.currentUser != null) {
            viewModelScope.launch { cloudRepo?.saveUserProfile(updatedProfile) }
        }
    }

    // --- Demo Data Seeder for All New Spatial Hubs ---
    fun loadSpatialHubDemoData() {
        val user = _state.value.activeUser ?: return
        val demoAppt = HospitalAppointment(
            slipId = "KL-OP-849201",
            hospitalName = "General Hospital Pathanamthitta",
            doctorName = "Dr. Thomas Kurian",
            specialty = "General Medicine",
            isGovt = true,
            dateLabel = SeedDataFactory.tomorrowDateIso(),
            timeSlot = "10:00 AM",
            patientName = user.fullName,
            patientAge = 26,
            abhaId = user.abhaId.ifBlank { "91-4523-8812-3401" },
            feePaidInr = 0,
            utrRef = "GOVT-FREE-OP",
            status = "Free Govt QR e-OP Issued",
            createdAt = shortStamp()
        )
        val demoStudy = StudyPlanRecord(
            id = "plan_demo_psc",
            examTitle = "Kerala PSC LSG AE & General Awareness",
            dailyHours = 4,
            summary = "Focused 3-day sprint balancing Kerala renaissance, K-SMART governance, and timed mock drills.",
            tasks = listOf(
                StudyPlanTask("dt_1", "Day 1", "06:30 - 08:30 AM", "Kerala Renaissance & Local Self-Government Acts", true),
                StudyPlanTask("dt_2", "Day 1", "07:00 - 09:00 PM", "Previous Year 100-Q Mock Drill + Error Log", false),
                StudyPlanTask("dt_3", "Day 2", "06:30 - 08:30 AM", "Quantitative Aptitude & Reasoning Speed Set", false),
                StudyPlanTask("dt_4", "Day 2", "07:00 - 09:00 PM", "Current Affairs Kerala 2026 & Digital Governance", false)
            ),
            createdAt = shortStamp()
        )
        val demoFoodOrder = EventFoodOrder(
            orderId = "FD-49201",
            eventTitle = "Pathanamthitta Turf 7s Match",
            platterName = "Turf Match Energy Combo",
            quantity = 1,
            spotLocation = "St. Peter's Turf Arena, Pathanamthitta",
            amountPaidInr = 999,
            utrRef = "UPI63928410",
            status = FoodOrderStatus.EN_ROUTE,
            createdAt = shortStamp()
        )
        val demoExpenses = listOf(
            ExpenseEntry("exp_demo_1", "Turf Match Energy Combo (7012692128@fam)", "Food & Events", 999, "UPI63928410", shortStamp()),
            ExpenseEntry("exp_demo_2", "MGM Muthoot Cardiology Consultation", "Healthcare", 450, "UPI63918821", shortStamp()),
            ExpenseEntry("exp_demo_3", "KSEB Pathanamthitta Electricity Bill", "Civic & Utilities", 1240, "UPI63902214", shortStamp())
        )
        val appts = (listOf(demoAppt) + _state.value.appointments).distinctBy { it.slipId }
        val plans = (listOf(demoStudy) + _state.value.studyPlans).distinctBy { it.id }
        val orders = (listOf(demoFoodOrder) + _state.value.foodOrders).distinctBy { it.orderId }
        val expenses = (demoExpenses + _state.value.expenses).distinctBy { it.id }

        localStore.saveUserJson(user.userId, "appointments", VaultJsonCodec.encodeAppointments(appts))
        localStore.saveUserJson(user.userId, "study_plans", VaultJsonCodec.encodeStudyPlans(plans))
        localStore.saveUserJson(user.userId, "food_orders", VaultJsonCodec.encodeFoodOrders(orders))
        localStore.saveUserJson(user.userId, "expenses", VaultJsonCodec.encodeExpenses(expenses))

        _state.update {
            it.copy(
                appointments = appts,
                studyPlans = plans,
                foodOrders = orders,
                expenses = expenses
            )
        }
    }

    // --- Agentic AI Co-Pilot (Slash Commands, @ Mentions, Voice/TTS, Multimodal Photo, Direct Navigation) ---
    fun sendAgenticCoPilotMessage(
        rawMessage: String,
        civicState: CivicUiState,
        attachedPhotoUri: String = "",
        attachedPhotoLabel: String = "",
        onAutoNavigate: ((AppScreen) -> Unit)? = null
    ) {
        val text = rawMessage.trim()
        if (text.isBlank() || _state.value.isCopilotStreaming) return
        val user = _state.value.activeUser

        val slashAction = resolveSlashCommandAction(text)
        val userMsg = ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = text,
            timestamp = shortTime(),
            attachedPhotoLabel = attachedPhotoLabel
        )
        val botId = "a_${System.currentTimeMillis() + 1}"
        val placeholder = ChatMessage(
            id = botId,
            isUser = false,
            text = "",
            timestamp = shortTime(),
            isStreaming = true,
            actionScreen = slashAction?.first,
            actionLabel = slashAction?.second.orEmpty()
        )
        val historyBefore = _state.value.copilotMessages
        _state.update {
            it.copy(
                copilotMessages = it.copilotMessages + userMsg + placeholder,
                isCopilotStreaming = true,
                copilotError = null
            )
        }

        viewModelScope.launch {
            try {
                val bitmap: Bitmap? = if (attachedPhotoUri.isNotBlank()) {
                    withContext(Dispatchers.IO) {
                        ScenarioImageGenerator.resolveBitmap(getApplication(), attachedPhotoUri)
                    }
                } else null

                val liveContext = buildLiveVaultContext(civicState)
                ai.streamAgenticCoPilot(
                    userMessage = text,
                    liveContextSummary = liveContext,
                    recentHistory = historyBefore,
                    attachedBitmap = bitmap
                ).collect { partial ->
                    _state.update { st ->
                        st.copy(
                            copilotMessages = st.copilotMessages.map { m ->
                                if (m.id == botId) m.copy(text = partial, isStreaming = true) else m
                            }
                        )
                    }
                }
                _state.update { st ->
                    val finalized = st.copilotMessages.map { m ->
                        if (m.id == botId) m.copy(isStreaming = false) else m
                    }
                    if (user != null) {
                        localStore.saveUserJson(user.userId, "chat_history", VaultJsonCodec.encodeChat(finalized))
                    }
                    st.copy(copilotMessages = finalized, isCopilotStreaming = false)
                }
                if (slashAction != null && text.startsWith("/")) {
                    // Offer quick action chip (and don't abruptly close sheet unless user taps action chip)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Co-Pilot failed", e)
                _state.update { st ->
                    st.copy(
                        isCopilotStreaming = false,
                        copilotError = e.localizedMessage ?: "AI Co-Pilot error. Please retry.",
                        copilotMessages = st.copilotMessages.filterNot { it.id == botId && it.text.isBlank() }
                    )
                }
            }
        }
    }

    private fun resolveSlashCommandAction(msg: String): Pair<AppScreen, String>? {
        val lower = msg.lowercase()
        return when {
            lower.startsWith("/triage") -> AppScreen.INTAKE to "Open Civic Triage"
            lower.startsWith("/public-service") || lower.startsWith("/ksmart") -> AppScreen.KSMART to "Open K-SMART Services"
            lower.startsWith("/fly") || lower.startsWith("/travel") -> AppScreen.TRAVEL to "Open Travel Explorer"
            lower.startsWith("/health") || lower.startsWith("/doctor") -> AppScreen.HEALTHCARE to "Open Healthcare Hub"
            lower.startsWith("/jobs") || lower.startsWith("/study") -> AppScreen.EDUCATION to "Open Education & Jobs"
            lower.startsWith("/event") || lower.startsWith("/expense") || lower.startsWith("/weekend") -> AppScreen.LIFESTYLE to "Open Lifestyle & Budget"
            else -> null
        }
    }

    private fun buildLiveVaultContext(civic: CivicUiState): String {
        val st = _state.value
        val u = st.activeUser
        return buildString {
            appendLine("Active User: ${u?.fullName ?: "Guest"} (${u?.role?.label ?: "Citizen"}), Home District: ${u?.homeDistrict ?: "Pathanamthitta, Kerala"}")
            appendLine("@Tickets (${civic.tickets.size} total): " + civic.tickets.take(4).joinToString(" | ") { "${it.id} [${it.department.shortName} ${it.severityScore}/10 ${it.workflowStatus.label}] ${it.formalTitle}" })
            appendLine("Police Cases (${civic.policeCases.size} total): " + civic.policeCases.take(3).joinToString(" | ") { "${it.caseRefId} ${it.caseCategory} (${it.status.label})" })
            appendLine("@Bookings (${civic.bookedTickets.size} travel e-Tickets): " + civic.bookedTickets.take(3).joinToString(" | ") { "PNR ${it.pnr} ${it.serviceName} (${it.originDistrict}->${it.destinationDistrict}) Seat ${it.seatNumber}" })
            appendLine("@Appointments (${st.appointments.size} Hospital OP slips): " + st.appointments.take(3).joinToString(" | ") { "${it.slipId} ${it.hospitalName} (${it.specialty}) ${it.dateLabel} ${it.timeSlot}" })
            appendLine("@Budget: Monthly Target ₹${st.monthlyBudgetInr}, Total Spent ₹${st.totalSpentInr}, Remaining ₹${(st.monthlyBudgetInr - st.totalSpentInr).coerceAtLeast(0)}. Recent expenses: " + st.expenses.take(4).joinToString(" | ") { "${it.title}: ₹${it.amountInr}" })
            appendLine("@Jobs (${st.jobApplications.size} applied) & Study Plans (${st.studyPlans.size}): " + st.studyPlans.take(2).joinToString(" | ") { "${it.examTitle} (${it.tasks.count { t -> t.completed }}/${it.tasks.size} done)" })
            appendLine("Food Orders (${st.foodOrders.size}): " + st.foodOrders.take(2).joinToString(" | ") { "${it.orderId} ${it.platterName} [${it.status.label}]" })
        }
    }

    private fun shortStamp(): String = SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date())
    private fun shortTime(): String = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
}
