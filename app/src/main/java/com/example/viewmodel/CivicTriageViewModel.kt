package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.CivicAiService
import com.example.data.*
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private const val TAG = "CivicTriageVM"

enum class OfficerDeskTab { MUNICIPAL, SHO }

data class CivicUiState(
    val currentScreen: AppScreen = AppScreen.INTAKE,
    val screenBackStack: List<AppScreen> = emptyList(),
    val themeMode: AppThemeMode = AppThemeMode.DEFAULT,
    val demoLoadedActive: Boolean = false,
    val toastMessage: String? = null,

    // Persisted Live Collections
    val tickets: List<CivicTicket> = emptyList(),
    val policeCases: List<PoliceCase> = emptyList(),
    val bookedTickets: List<BookedTravelTicket> = emptyList(),

    // Screen 1: Citizen Report Intake
    val intakePhotoKeyOrUri: String = "",
    val intakePhotoLabel: String = "",
    val intakeDescription: String = "",
    val intakeLocationHint: String = "",
    val isTriaging: Boolean = false,
    val triageError: String? = null,
    val activeResultTicketId: String? = null,

    // Screen 2: Officer Dashboard
    val officerDeskTab: OfficerDeskTab = OfficerDeskTab.MUNICIPAL,
    val queueSearchQuery: String = "",
    val queueDepartmentFilter: MunicipalDepartment? = null,
    val queueStatusFilter: WorkflowStatus? = null,
    val selectedQueueTicketId: String? = null,
    val shoSearchQuery: String = "",
    val shoStatusFilter: PoliceCaseStatus? = null,
    val selectedShoCaseId: String? = null,

    // Repair Verification Modal
    val repairModalTicketId: String? = null,
    val repairAfterPhotoKeyOrUri: String = "",
    val repairAfterPhotoLabel: String = "",
    val isAuditingRepair: Boolean = false,
    val repairAuditError: String? = null,
    val repairAuditRejectedNote: String? = null,

    // Screen 3: Police & Safety Desk
    val policeDistrictCode: String = "EKM",
    val policeIncidentDateTime: String = "",
    val policeStatement: String = "",
    val policeEvidenceKeyOrUri: String = "",
    val policeEvidenceLabel: String = "",
    val policeIsLockedHouse: Boolean = false,
    val policeLinkedCivicTicketId: String = "",
    val isSubmittingPolice: Boolean = false,
    val policeError: String? = null,
    val activePoliceCaseId: String? = null,

    // Screen 4: Travel & 3D Explorer, AI Guide & Payment Checkout
    val travelOriginCode: String = "EKM",
    val travelDestinationCode: String = "WND",
    val isGlobeView: Boolean = false,
    val is3DTerrainEnabled: Boolean = true,
    val isMobileTravelMapActive: Boolean = true,
    val travelDrawerTab: TravelDrawerTab = TravelDrawerTab.GUIDE,
    val travelChannelFilter: String = "ALL",
    val selectedTransitOptionId: String = "irctc_main",
    val selectedSeatCode: String = "B1-18 Lower",
    val isDemoFareEnabled: Boolean = true,
    val passengerName: String = "Arjit Anil",
    val passengerAgeText: String = "26",
    val passengerContact: String = "+91 98470 12345",
    val travelDate: String = SeedDataFactory.tomorrowDateIso(),
    val lastBookedPnr: String? = null,
    val travelGuide: TravelGuideBrief? = null,
    val isLoadingTravelGuide: Boolean = false,
    val travelGuideError: String? = null,
    val isPaymentModalOpen: Boolean = false,
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.UPI_QR,
    val paymentUpiVpa: String = "7012692128@fam",
    val paymentSelectedBank: String = "Federal Bank (Kerala)",
    val paymentStage: PaymentStage = PaymentStage.SELECTING,
    val justBookedTicket: BookedTravelTicket? = null,

    // Global Floating AI Assistant
    val isAssistantOpen: Boolean = false,
    val assistantMessages: List<ChatMessage> = emptyList(),
    val isAssistantStreaming: Boolean = false,
    val assistantError: String? = null
) {
    val activeResultTicket: CivicTicket?
        get() = tickets.firstOrNull { it.id == activeResultTicketId }

    val selectedQueueTicket: CivicTicket?
        get() = tickets.firstOrNull { it.id == selectedQueueTicketId } ?: tickets.firstOrNull()

    val selectedShoCase: PoliceCase?
        get() = policeCases.firstOrNull { it.caseRefId == selectedShoCaseId } ?: policeCases.firstOrNull()

    val activePoliceCase: PoliceCase?
        get() = policeCases.firstOrNull { it.caseRefId == activePoliceCaseId } ?: policeCases.firstOrNull()

    val repairModalTicket: CivicTicket?
        get() = tickets.firstOrNull { it.id == repairModalTicketId }

    val openPoliceCaseCount: Int
        get() = policeCases.count { it.status != PoliceCaseStatus.DISPOSED }

    val originHub: KeralaHub
        get() = SeedDataFactory.hubByCode(travelOriginCode)

    val destinationHub: KeralaHub
        get() = SeedDataFactory.hubByCode(travelDestinationCode)

    val corridorHazards: List<CorridorHazardAlert>
        get() = CorridorHazardAnalyzer.findAlertsAlongCorridor(
            origin = originHub,
            destination = destinationHub,
            tickets = tickets,
            policeCases = policeCases
        )

    val transitOptions: List<TransitServiceOption>
        get() = SeedDataFactory.transitOptionsForRoute(originHub, destinationHub)

    val selectedTransitOption: TransitServiceOption
        get() = transitOptions.firstOrNull { it.id == selectedTransitOptionId } ?: transitOptions.first()
}

class CivicTriageViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CivicRepository(CivicDatabase.getInstance(application))
    private val aiService = CivicAiService()
    private val themePrefs = application.getSharedPreferences("civictriage_theme_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        CivicUiState(
            themeMode = run {
                val saved = themePrefs.getString("app_theme_mode", AppThemeMode.DEFAULT.name)
                AppThemeMode.entries.firstOrNull { it.name == saved } ?: AppThemeMode.DEFAULT
            },
            policeIncidentDateTime = currentLocalDateTime(),
            assistantMessages = listOf(
                ChatMessage(
                    id = "welcome",
                    isUser = false,
                    text = "Namaskaram! I am the CivicTriage LSG Assistant. I have live visibility into your K-SMART civic tickets, Kerala Police THUNA cases, and active Kerala travel corridor hazards. Ask me anything in English, Malayalam, or Manglish.",
                    timestamp = currentShortTime()
                )
            )
        )
    )
    val uiState: StateFlow<CivicUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialSeedIfEmpty()
        }
        viewModelScope.launch {
            repository.ticketsFlow.collect { list ->
                _uiState.update { state ->
                    val resolvedActive = state.activeResultTicketId?.takeIf { id -> list.any { it.id == id } }
                    val resolvedSelected = state.selectedQueueTicketId?.takeIf { id -> list.any { it.id == id } }
                        ?: list.firstOrNull()?.id
                    state.copy(
                        tickets = list,
                        activeResultTicketId = resolvedActive,
                        selectedQueueTicketId = resolvedSelected
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.policeCasesFlow.collect { list ->
                _uiState.update { state ->
                    val activeId = state.activePoliceCaseId?.takeIf { id -> list.any { it.caseRefId == id } }
                        ?: list.firstOrNull()?.caseRefId
                    val shoId = state.selectedShoCaseId?.takeIf { id -> list.any { it.caseRefId == id } }
                        ?: list.firstOrNull()?.caseRefId
                    state.copy(
                        policeCases = list,
                        activePoliceCaseId = activeId,
                        selectedShoCaseId = shoId
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.bookedTicketsFlow.collect { list ->
                _uiState.update { it.copy(bookedTickets = list) }
            }
        }
    }

    fun clearToast() = _uiState.update { it.copy(toastMessage = null) }

    fun showToast(msg: String) = _uiState.update { it.copy(toastMessage = msg) }

    // --- Theme Mode (Default Daylight / Dark) ---
    fun setThemeMode(mode: AppThemeMode) {
        themePrefs.edit().putString("app_theme_mode", mode.name).apply()
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun toggleThemeMode() {
        val next = if (_uiState.value.themeMode == AppThemeMode.DARK) AppThemeMode.DEFAULT else AppThemeMode.DARK
        setThemeMode(next)
    }

    // --- Navigation ---
    fun navigateTo(screen: AppScreen) {
        _uiState.update { state ->
            if (state.currentScreen == screen) state
            else state.copy(
                currentScreen = screen,
                screenBackStack = (state.screenBackStack + state.currentScreen).takeLast(10)
            )
        }
    }

    fun navigateBack(): Boolean {
        val state = _uiState.value
        return if (state.screenBackStack.isNotEmpty()) {
            val prev = state.screenBackStack.last()
            _uiState.update {
                it.copy(
                    currentScreen = prev,
                    screenBackStack = it.screenBackStack.dropLast(1)
                )
            }
            true
        } else if (state.currentScreen != AppScreen.INTAKE) {
            _uiState.update { it.copy(currentScreen = AppScreen.INTAKE) }
            true
        } else false
    }

    fun filterQueueByDepartmentFromSidebar(dept: MunicipalDepartment) {
        _uiState.update { state ->
            state.copy(
                currentScreen = AppScreen.QUEUE,
                screenBackStack = if (state.currentScreen != AppScreen.QUEUE) (state.screenBackStack + state.currentScreen).takeLast(10) else state.screenBackStack,
                officerDeskTab = OfficerDeskTab.MUNICIPAL,
                queueDepartmentFilter = dept,
                queueStatusFilter = null
            )
        }
    }

    fun openQueueWithTicket(ticketId: String) {
        _uiState.update { state ->
            state.copy(
                currentScreen = AppScreen.QUEUE,
                screenBackStack = (state.screenBackStack + state.currentScreen).takeLast(10),
                officerDeskTab = OfficerDeskTab.MUNICIPAL,
                queueDepartmentFilter = null,
                queueStatusFilter = null,
                selectedQueueTicketId = ticketId
            )
        }
    }

    // --- Top Bar: 1-Click Load Demo Data ---
    fun loadDemoData() {
        viewModelScope.launch {
            val demoTickets = SeedDataFactory.demoSeedTickets()
            val demoPolice = SeedDataFactory.demoPoliceCases()
            val demoBooked = SeedDataFactory.demoBookedTicket()

            repository.upsertTickets(demoTickets)
            repository.upsertPoliceCases(demoPolice)
            repository.upsertBookedTicket(demoBooked)

            _uiState.update {
                it.copy(
                    demoLoadedActive = true,
                    activeResultTicketId = demoTickets.first().id,
                    selectedQueueTicketId = demoTickets.first().id,
                    activePoliceCaseId = demoPolice.first().caseRefId,
                    selectedShoCaseId = demoPolice.first().caseRefId,
                    travelOriginCode = "PTA",
                    travelDestinationCode = "WND",
                    isGlobeView = false,
                    lastBookedPnr = demoBooked.pnr,
                    toastMessage = "Demo Data Loaded: 4 Kerala LSG tickets, 2 Police cases, PNR 4829104756 & Pathanamthitta -> Wayanad corridor alerts active."
                )
            }
            delay(3_000L)
            _uiState.update { it.copy(demoLoadedActive = false) }
        }
    }

    // --- Screen 1: Citizen Report Intake ---
    fun resetIntakeAndGoToReport() {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.INTAKE,
                intakePhotoKeyOrUri = "",
                intakePhotoLabel = "",
                intakeDescription = "",
                intakeLocationHint = "",
                triageError = null,
                activeResultTicketId = null
            )
        }
    }

    fun updateIntakeDescription(value: String) =
        _uiState.update { it.copy(intakeDescription = value.take(2000)) }

    fun appendIntakeVoiceText(spoken: String) {
        if (spoken.isBlank()) return
        _uiState.update {
            val sep = if (it.intakeDescription.isBlank() || it.intakeDescription.endsWith(" ")) "" else " "
            it.copy(intakeDescription = (it.intakeDescription + sep + spoken.trim()).take(2000))
        }
    }

    fun updateIntakeLocationHint(value: String) =
        _uiState.update { it.copy(intakeLocationHint = value.take(200)) }

    fun setIntakePhoto(keyOrUri: String, label: String) =
        _uiState.update { it.copy(intakePhotoKeyOrUri = keyOrUri, intakePhotoLabel = label, triageError = null) }

    fun clearIntakePhoto() =
        _uiState.update { it.copy(intakePhotoKeyOrUri = "", intakePhotoLabel = "") }

    fun applyCitizenScenario(scenario: CitizenScenario) {
        _uiState.update {
            it.copy(
                intakePhotoKeyOrUri = scenario.photoKey,
                intakePhotoLabel = scenario.photoLabel,
                intakeLocationHint = scenario.locationHint,
                intakeDescription = scenario.description,
                triageError = null
            )
        }
    }

    fun selectRecentTicketOnIntake(ticketId: String) {
        _uiState.update { it.copy(activeResultTicketId = ticketId, triageError = null) }
    }

    fun runCitizenAiTriage() {
        val state = _uiState.value
        if (state.intakePhotoKeyOrUri.isBlank() || state.intakeDescription.isBlank() || state.isTriaging) return

        viewModelScope.launch {
            _uiState.update { it.copy(isTriaging = true, triageError = null) }
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    ScenarioImageGenerator.resolveBitmap(getApplication(), state.intakePhotoKeyOrUri)
                } ?: throw IllegalStateException("Could not decode selected photo. Please pick another image.")

                val aiResult = aiService.runMultimodalTriage(
                    bitmap = bitmap,
                    description = state.intakeDescription,
                    locationHint = state.intakeLocationHint
                )

                val savedTicket: CivicTicket
                if (!aiResult.isValidCivicIssue) {
                    // Spam Guardrail: Rejected, NEVER sends officer alert email
                    savedTicket = CivicTicket(
                        id = generateKsmTicketId(),
                        createdAt = currentIstStamp(),
                        photoKeyOrUri = state.intakePhotoKeyOrUri,
                        photoLabel = state.intakePhotoLabel.ifBlank { "uploaded_photo.jpg" },
                        citizenDescription = state.intakeDescription,
                        locationHint = state.intakeLocationHint,
                        isValidCivicIssue = false,
                        rejectionReason = aiResult.rejectionReason.ifBlank {
                            "Spam Guardrail: Submitted image does not depict a valid municipal or public civic hazard."
                        },
                        department = MunicipalDepartment.INVALID_OTHER,
                        issueCategory = aiResult.issueCategory,
                        severityScore = 0,
                        severityBand = "Invalid",
                        slaTarget = "N/A",
                        detectedLanguage = aiResult.detectedLanguage,
                        visualSeverityReasoning = aiResult.visualSeverityReasoning,
                        exaggerationOrMismatch = true,
                        crossCheckNote = aiResult.crossCheckNote.ifBlank { "Blocked by Spam Guardrail." },
                        formalTitle = aiResult.formalTitle.ifBlank { "Rejected Submission — Non-Civic Image" },
                        formalSummary = aiResult.formalSummary,
                        recommendedAction = "No field action. Officer alert email suppressed.",
                        landmarks = aiResult.landmarks,
                        requiresPoliceEscalation = false,
                        workflowStatus = WorkflowStatus.REJECTED,
                        corroborationCount = 1,
                        wasCorroborationBoosted = false,
                        emailAlertStatus = EmailAlertStatus.NOT_APPLICABLE,
                        updatedTimestamp = System.currentTimeMillis()
                    )
                    repository.upsertTicket(savedTicket)
                } else {
                    // Valid Civic Issue -> Check Duplicate Report Clustering
                    val cluster = DuplicateClusteringEngine.findDuplicateOpenTicket(
                        existingTickets = _uiState.value.tickets,
                        department = aiResult.department,
                        locationHint = state.intakeLocationHint,
                        landmarks = aiResult.landmarks,
                        formalTitle = aiResult.formalTitle,
                        description = state.intakeDescription
                    )

                    if (cluster.matchedTicket != null) {
                        val boosted = DuplicateClusteringEngine.applyCorroborationBoost(
                            existing = cluster.matchedTicket,
                            newDescription = state.intakeDescription
                        ).copy(emailAlertStatus = EmailAlertStatus.SENDING)
                        savedTicket = boosted
                        repository.upsertTicket(savedTicket)
                        triggerNonBlockingOfficerEmailStatus(savedTicket.id)
                    } else {
                        val band = CivicTicket.severityBandFor(aiResult.severityScore)
                        val sla = CivicTicket.slaForScore(aiResult.severityScore, aiResult.department)
                        savedTicket = CivicTicket(
                            id = generateKsmTicketId(),
                            createdAt = currentIstStamp(),
                            photoKeyOrUri = state.intakePhotoKeyOrUri,
                            photoLabel = state.intakePhotoLabel.ifBlank { "uploaded_photo.jpg" },
                            citizenDescription = state.intakeDescription,
                            locationHint = state.intakeLocationHint,
                            isValidCivicIssue = true,
                            rejectionReason = "",
                            department = aiResult.department,
                            issueCategory = aiResult.issueCategory,
                            severityScore = aiResult.severityScore,
                            severityBand = band,
                            slaTarget = sla,
                            detectedLanguage = aiResult.detectedLanguage,
                            visualSeverityReasoning = aiResult.visualSeverityReasoning,
                            exaggerationOrMismatch = aiResult.exaggerationOrMismatch,
                            crossCheckNote = aiResult.crossCheckNote,
                            formalTitle = aiResult.formalTitle,
                            formalSummary = aiResult.formalSummary,
                            recommendedAction = aiResult.recommendedAction,
                            landmarks = aiResult.landmarks,
                            requiresPoliceEscalation = aiResult.requiresPoliceEscalation,
                            workflowStatus = WorkflowStatus.TRIAGED,
                            corroborationCount = 1,
                            wasCorroborationBoosted = false,
                            emailAlertStatus = EmailAlertStatus.SENDING,
                            updatedTimestamp = System.currentTimeMillis()
                        )
                        repository.upsertTicket(savedTicket)
                        triggerNonBlockingOfficerEmailStatus(savedTicket.id)
                    }
                }

                _uiState.update {
                    it.copy(
                        isTriaging = false,
                        activeResultTicketId = savedTicket.id,
                        selectedQueueTicketId = savedTicket.id
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI triage timed out", e)
                _uiState.update {
                    it.copy(
                        isTriaging = false,
                        triageError = "Gemini multimodal triage timed out after 60 seconds. Please tap Retry."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI triage failed", e)
                _uiState.update {
                    it.copy(
                        isTriaging = false,
                        triageError = e.localizedMessage ?: "Multimodal AI triage failed. Please verify connectivity and retry."
                    )
                }
            }
        }
    }

    private fun triggerNonBlockingOfficerEmailStatus(ticketId: String) {
        viewModelScope.launch {
            delay(950L)
            val current = _uiState.value.tickets.firstOrNull { it.id == ticketId } ?: return@launch
            if (!current.isValidCivicIssue) return@launch
            repository.upsertTicket(current.copy(emailAlertStatus = EmailAlertStatus.SENT))
        }
    }

    fun updateTicketWorkflowStatus(ticketId: String, status: WorkflowStatus) {
        viewModelScope.launch {
            val ticket = _uiState.value.tickets.firstOrNull { it.id == ticketId } ?: return@launch
            repository.upsertTicket(ticket.copy(workflowStatus = status, updatedTimestamp = System.currentTimeMillis()))
            showToast("Ticket $ticketId updated to ${status.label}")
        }
    }

    fun deleteTicket(ticketId: String) {
        viewModelScope.launch {
            repository.deleteTicket(ticketId)
            showToast("Ticket $ticketId removed from local queue")
        }
    }

    fun escalateTicketToPolice(ticket: CivicTicket) {
        val detectedCode = KeralaDistrictDetector.detectDistrictCode(
            "${ticket.locationHint} ${ticket.formalTitle} ${ticket.landmarks.joinToString(" ")} ${ticket.citizenDescription}"
        )
        val draftStatement = buildString {
            append("[Escalated from CivicTriage LSG Ticket ${ticket.id}] ")
            append(ticket.formalSummary)
            if (ticket.landmarks.isNotEmpty()) {
                append(" Landmarks: ${ticket.landmarks.joinToString(", ")}.")
            }
            append(" Recommended urgent police / 112 coordination: ${ticket.recommendedAction}")
        }
        _uiState.update { state ->
            state.copy(
                currentScreen = AppScreen.POLICE,
                screenBackStack = (state.screenBackStack + state.currentScreen).takeLast(10),
                policeDistrictCode = detectedCode,
                policeIncidentDateTime = currentLocalDateTime(),
                policeStatement = draftStatement,
                policeEvidenceKeyOrUri = ticket.photoKeyOrUri,
                policeEvidenceLabel = ticket.photoLabel,
                policeIsLockedHouse = false,
                policeLinkedCivicTicketId = ticket.id,
                policeError = null,
                toastMessage = "Escalated ${ticket.id} to Kerala Police Desk (${SeedDataFactory.hubByCode(detectedCode).name})"
            )
        }
    }

    // --- Screen 2: Officer Dashboard & Repair Verification Modal ---
    fun setOfficerDeskTab(tab: OfficerDeskTab) = _uiState.update { it.copy(officerDeskTab = tab) }
    fun setQueueSearchQuery(q: String) = _uiState.update { it.copy(queueSearchQuery = q) }
    fun setQueueDepartmentFilter(dept: MunicipalDepartment?) = _uiState.update { it.copy(queueDepartmentFilter = dept) }
    fun setQueueStatusFilter(status: WorkflowStatus?) = _uiState.update { it.copy(queueStatusFilter = status) }
    fun selectQueueTicket(ticketId: String) = _uiState.update { it.copy(selectedQueueTicketId = ticketId) }
    fun setShoSearchQuery(q: String) = _uiState.update { it.copy(shoSearchQuery = q) }
    fun setShoStatusFilter(status: PoliceCaseStatus?) = _uiState.update { it.copy(shoStatusFilter = status) }
    fun selectShoCase(caseRefId: String) = _uiState.update { it.copy(selectedShoCaseId = caseRefId) }

    fun openRepairModal(ticketId: String) {
        _uiState.update {
            it.copy(
                repairModalTicketId = ticketId,
                repairAfterPhotoKeyOrUri = "",
                repairAfterPhotoLabel = "",
                isAuditingRepair = false,
                repairAuditError = null,
                repairAuditRejectedNote = null
            )
        }
    }

    fun closeRepairModal() = _uiState.update { it.copy(repairModalTicketId = null) }

    fun loadSampleRepairedPhoto() {
        _uiState.update {
            it.copy(
                repairAfterPhotoKeyOrUri = "repaired_asphalt_road",
                repairAfterPhotoLabel = "repaired_sunlit_asphalt_proof.jpg (Sample Generated)",
                repairAuditError = null,
                repairAuditRejectedNote = null
            )
        }
    }

    fun setRepairAfterPhoto(uri: String, label: String) {
        _uiState.update {
            it.copy(
                repairAfterPhotoKeyOrUri = uri,
                repairAfterPhotoLabel = label,
                repairAuditError = null,
                repairAuditRejectedNote = null
            )
        }
    }

    fun runGeminiRepairAudit() {
        val state = _uiState.value
        val ticket = state.repairModalTicket ?: return
        if (state.repairAfterPhotoKeyOrUri.isBlank() || state.isAuditingRepair) return

        viewModelScope.launch {
            _uiState.update { it.copy(isAuditingRepair = true, repairAuditError = null, repairAuditRejectedNote = null) }
            try {
                val (beforeBmp, afterBmp) = withContext(Dispatchers.IO) {
                    val b = ScenarioImageGenerator.resolveBitmap(getApplication(), ticket.photoKeyOrUri)
                    val a = ScenarioImageGenerator.resolveBitmap(getApplication(), state.repairAfterPhotoKeyOrUri)
                    b to a
                }
                if (afterBmp == null) throw IllegalStateException("Could not load After-Repair image.")

                val audit = aiService.runRepairVerification(beforeBmp, afterBmp, ticket)
                if (audit.isResolved) {
                    val verification = RepairVerification(
                        isResolved = true,
                        confidenceScore = audit.confidenceScore,
                        verificationNote = audit.verificationNote,
                        verifiedAt = currentIstStamp(),
                        afterPhotoKeyOrUri = state.repairAfterPhotoKeyOrUri,
                        resolutionEmailStatus = EmailAlertStatus.SENT
                    )
                    repository.upsertTicket(
                        ticket.copy(
                            workflowStatus = WorkflowStatus.RESOLVED,
                            repairVerification = verification,
                            updatedTimestamp = System.currentTimeMillis()
                        )
                    )
                    _uiState.update {
                        it.copy(
                            isAuditingRepair = false,
                            repairModalTicketId = null,
                            toastMessage = "[RESOLVED • AI VERIFIED] ${ticket.id} closed & resolution alert dispatched."
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isAuditingRepair = false,
                            repairAuditRejectedNote = audit.verificationNote.ifBlank {
                                "Repair audit rejected: visual hazard still appears unresolved. Please upload clear repair proof."
                            }
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Repair audit timed out", e)
                _uiState.update {
                    it.copy(isAuditingRepair = false, repairAuditError = "Gemini repair audit timed out after 60s. Please retry.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Repair audit failed", e)
                _uiState.update {
                    it.copy(isAuditingRepair = false, repairAuditError = e.localizedMessage ?: "Repair verification failed.")
                }
            }
        }
    }

    // --- Screen 3: Police & Safety Desk + SHO Desk Sync ---
    fun setPoliceDistrict(code: String) = _uiState.update { it.copy(policeDistrictCode = code) }
    fun setPoliceDateTime(dt: String) = _uiState.update { it.copy(policeIncidentDateTime = dt) }
    fun setPoliceStatement(text: String) = _uiState.update { it.copy(policeStatement = text.take(2500)) }
    fun setPoliceLockedHouse(enabled: Boolean) = _uiState.update {
        val defaultText = if (enabled && it.policeStatement.isBlank()) {
            "Requesting Kerala Police Pol-App Locked House Beat Patrol monitoring for my residence while the family is traveling out of station from ${SeedDataFactory.tomorrowDateIso()} for 5 days. Emergency neighbor contact provided at station."
        } else it.policeStatement
        it.copy(policeIsLockedHouse = enabled, policeStatement = defaultText)
    }

    fun appendPoliceVoiceText(spoken: String) {
        if (spoken.isBlank()) return
        _uiState.update {
            val sep = if (it.policeStatement.isBlank() || it.policeStatement.endsWith(" ")) "" else " "
            it.copy(policeStatement = (it.policeStatement + sep + spoken.trim()).take(2500))
        }
    }

    fun setPoliceEvidence(uriOrKey: String, label: String) =
        _uiState.update { it.copy(policeEvidenceKeyOrUri = uriOrKey, policeEvidenceLabel = label) }

    fun clearPoliceEvidence() =
        _uiState.update { it.copy(policeEvidenceKeyOrUri = "", policeEvidenceLabel = "") }

    fun applyPoliceScenario(scenario: PoliceScenario) {
        _uiState.update {
            it.copy(
                policeDistrictCode = scenario.districtCode,
                policeIncidentDateTime = currentLocalDateTime(),
                policeStatement = scenario.statement,
                policeIsLockedHouse = scenario.isLockedHouse,
                policeLinkedCivicTicketId = "",
                policeError = null
            )
        }
    }

    fun selectActivePoliceCase(caseRefId: String) = _uiState.update { it.copy(activePoliceCaseId = caseRefId) }

    fun submitPoliceComplaint() {
        val state = _uiState.value
        if (state.policeStatement.trim().length < 8 || state.isSubmittingPolice) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingPolice = true, policeError = null) }
            try {
                val district = SeedDataFactory.hubByCode(state.policeDistrictCode)
                val evidenceBmp = withContext(Dispatchers.IO) {
                    if (state.policeEvidenceKeyOrUri.isNotBlank() && !state.policeEvidenceLabel.endsWith(".pdf", ignoreCase = true)) {
                        ScenarioImageGenerator.resolveBitmap(getApplication(), state.policeEvidenceKeyOrUri)
                    } else null
                }

                val aiResult = aiService.runPoliceTriage(
                    district = district,
                    incidentDateTime = state.policeIncidentDateTime.ifBlank { currentLocalDateTime() },
                    statement = state.policeStatement,
                    isLockedHouse = state.policeIsLockedHouse,
                    evidenceBitmap = evidenceBmp
                )

                val year = SimpleDateFormat("yyyy", Locale.US).format(Date())
                val refId = "KL-${district.code}-$year-${Random.nextInt(1000, 9999)}"
                val needsShoEmail = aiResult.isEmergencyLifeThreat ||
                    aiResult.priority == PolicePriority.CRITICAL ||
                    aiResult.priority == PolicePriority.HIGH

                val newCase = PoliceCase(
                    caseRefId = refId,
                    createdAt = currentIstStamp(),
                    districtCode = district.code,
                    districtName = district.name,
                    stationName = aiResult.stationName.ifBlank { district.defaultPoliceStation },
                    specializedUnit = aiResult.specializedUnit,
                    incidentDateTime = state.policeIncidentDateTime.ifBlank { currentLocalDateTime() },
                    citizenStatement = state.policeStatement,
                    caseCategory = aiResult.caseCategory,
                    priority = aiResult.priority,
                    isEmergencyLifeThreat = aiResult.isEmergencyLifeThreat,
                    isLockedHouse = state.policeIsLockedHouse,
                    status = PoliceCaseStatus.SUBMITTED,
                    formalSummary = aiResult.formalSummary,
                    requiredDocuments = aiResult.requiredDocuments,
                    legalGuidance = aiResult.legalGuidance,
                    evidenceUriOrName = state.policeEvidenceKeyOrUri.ifBlank { state.policeEvidenceLabel },
                    disposalRemarks = "",
                    shoEmailAlertStatus = if (needsShoEmail) EmailAlertStatus.SENDING else EmailAlertStatus.NOT_APPLICABLE,
                    linkedCivicTicketId = state.policeLinkedCivicTicketId,
                    updatedTimestamp = System.currentTimeMillis()
                )
                repository.upsertPoliceCase(newCase)

                if (needsShoEmail) {
                    launch {
                        delay(900L)
                        val existing = _uiState.value.policeCases.firstOrNull { it.caseRefId == refId } ?: return@launch
                        repository.upsertPoliceCase(existing.copy(shoEmailAlertStatus = EmailAlertStatus.SENT))
                    }
                }

                _uiState.update {
                    it.copy(
                        isSubmittingPolice = false,
                        activePoliceCaseId = refId,
                        selectedShoCaseId = refId,
                        policeLinkedCivicTicketId = "",
                        toastMessage = "Petition $refId issued with QR verification slip"
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Police triage timed out", e)
                _uiState.update {
                    it.copy(isSubmittingPolice = false, policeError = "Police petition AI triage timed out after 60s. Please retry.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Police triage failed", e)
                _uiState.update {
                    it.copy(isSubmittingPolice = false, policeError = e.localizedMessage ?: "Police e-Complaint submission failed.")
                }
            }
        }
    }

    fun updatePoliceCaseStatus(caseRefId: String, status: PoliceCaseStatus) {
        viewModelScope.launch {
            val existing = _uiState.value.policeCases.firstOrNull { it.caseRefId == caseRefId } ?: return@launch
            repository.upsertPoliceCase(existing.copy(status = status, updatedTimestamp = System.currentTimeMillis()))
            showToast("Case $caseRefId status -> ${status.label}")
        }
    }

    fun savePoliceDisposalRemarks(caseRefId: String, remarks: String) {
        viewModelScope.launch {
            val existing = _uiState.value.policeCases.firstOrNull { it.caseRefId == caseRefId } ?: return@launch
            repository.upsertPoliceCase(existing.copy(disposalRemarks = remarks.trim(), updatedTimestamp = System.currentTimeMillis()))
            showToast("SHO disposal remarks saved for $caseRefId")
        }
    }

    // --- Screen 4: Travel & 3D Explorer, AI Guide & Payment Checkout ---
    fun setTravelOrigin(code: String) = _uiState.update {
        val nextDest = if (it.travelDestinationCode == code) {
            if (code == "WND") "EKM" else "WND"
        } else it.travelDestinationCode
        it.copy(travelOriginCode = code, travelDestinationCode = nextDest, travelGuide = null, travelGuideError = null)
    }

    fun setTravelDestination(code: String) = _uiState.update {
        val nextOrigin = if (it.travelOriginCode == code) {
            if (code == "PTA") "EKM" else "PTA"
        } else it.travelOriginCode
        it.copy(travelOriginCode = nextOrigin, travelDestinationCode = code, travelGuide = null, travelGuideError = null)
    }

    fun swapTravelRoute() = _uiState.update {
        it.copy(
            travelOriginCode = it.travelDestinationCode,
            travelDestinationCode = it.travelOriginCode,
            travelGuide = null,
            travelGuideError = null
        )
    }

    fun setTravelDrawerTab(tab: TravelDrawerTab) =
        _uiState.update { it.copy(travelDrawerTab = tab, isMobileTravelMapActive = false) }
    fun showMobileTravelMap() =
        _uiState.update { it.copy(isMobileTravelMapActive = true) }
    fun setTravelChannelFilter(filter: String) = _uiState.update { it.copy(travelChannelFilter = filter) }
    fun setGlobeView(globe: Boolean) = _uiState.update { it.copy(isGlobeView = globe) }
    fun toggle3DTerrain() = _uiState.update { it.copy(is3DTerrainEnabled = !it.is3DTerrainEnabled) }

    fun selectTransitOption(optionId: String) {
        val option = _uiState.value.transitOptions.firstOrNull { it.id == optionId } ?: return
        val firstAvailableSeat = "${option.coachCode}-18 Lower"
        _uiState.update { it.copy(selectedTransitOptionId = optionId, selectedSeatCode = firstAvailableSeat) }
    }

    fun selectSeat(seat: String) = _uiState.update { it.copy(selectedSeatCode = seat) }
    fun toggleDemoFare(enabled: Boolean) = _uiState.update { it.copy(isDemoFareEnabled = enabled) }
    fun setPassengerName(name: String) = _uiState.update { it.copy(passengerName = name.take(80)) }
    fun setPassengerAge(age: String) = _uiState.update { it.copy(passengerAgeText = age.filter { c -> c.isDigit() }.take(3)) }
    fun setPassengerContact(contact: String) = _uiState.update { it.copy(passengerContact = contact.take(30)) }
    fun setTravelDate(date: String) = _uiState.update { it.copy(travelDate = date.take(20)) }

    fun focusTicketRouteOnMap(ticket: BookedTravelTicket) {
        _uiState.update {
            it.copy(
                travelOriginCode = ticket.originDistrict,
                travelDestinationCode = ticket.destinationDistrict,
                isGlobeView = false,
                isMobileTravelMapActive = true,
                travelDrawerTab = TravelDrawerTab.GUIDE,
                toastMessage = "Focused 3D corridor: ${ticket.originDistrict} -> ${ticket.destinationDistrict}"
            )
        }
    }

    fun generateAiTravelGuide() {
        val state = _uiState.value
        if (state.isLoadingTravelGuide) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingTravelGuide = true, travelGuideError = null) }
            try {
                val guide = aiService.generateTravelGuide(
                    origin = state.originHub,
                    destination = state.destinationHub,
                    hazards = state.corridorHazards
                )
                _uiState.update { it.copy(isLoadingTravelGuide = false, travelGuide = guide) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Travel guide timed out", e)
                _uiState.update {
                    it.copy(isLoadingTravelGuide = false, travelGuideError = "AI Travel Guide timed out after 60s. Tap Retry.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Travel guide failed", e)
                _uiState.update {
                    it.copy(isLoadingTravelGuide = false, travelGuideError = e.localizedMessage ?: "Failed to generate corridor guide.")
                }
            }
        }
    }

    fun openPaymentCheckout() {
        _uiState.update {
            it.copy(
                isPaymentModalOpen = true,
                paymentStage = PaymentStage.SELECTING,
                justBookedTicket = null
            )
        }
    }

    fun closePaymentCheckout() {
        _uiState.update {
            it.copy(
                isPaymentModalOpen = false,
                paymentStage = PaymentStage.SELECTING
            )
        }
    }

    fun setPaymentMethod(method: PaymentMethod) = _uiState.update { it.copy(selectedPaymentMethod = method) }
    fun setPaymentUpiVpa(vpa: String) = _uiState.update { it.copy(paymentUpiVpa = vpa.take(64)) }
    fun setPaymentSelectedBank(bank: String) = _uiState.update { it.copy(paymentSelectedBank = bank) }

    fun processTravelPaymentAndIssueTicket() {
        val state = _uiState.value
        if (state.paymentStage == PaymentStage.PROCESSING) return

        viewModelScope.launch {
            _uiState.update { it.copy(paymentStage = PaymentStage.PROCESSING) }
            delay(1_150L)

            val latest = _uiState.value
            val paxName = latest.passengerName.trim().ifBlank { "Kerala Traveler" }
            val paxAge = latest.passengerAgeText.toIntOrNull()?.coerceIn(1, 110) ?: 26
            val option = latest.selectedTransitOption
            val origin = latest.originHub
            val dest = latest.destinationHub

            val pnr = (1..10).map { Random.nextInt(0, 10) }.joinToString("").let {
                if (it.startsWith("0")) "4${it.drop(1)}" else it
            }
            val utr = "6329${Random.nextInt(10000000, 99999999)}"
            val paid = if (latest.isDemoFareEnabled) 1 else option.actualFare

            val booked = BookedTravelTicket(
                pnr = pnr,
                channel = option.channel,
                originHub = if (option.channel == "IRCTC") origin.railheadLabel else origin.ksrtcHubLabel,
                destinationHub = if (option.channel == "IRCTC") dest.railheadLabel else dest.ksrtcHubLabel,
                originDistrict = origin.code,
                destinationDistrict = dest.code,
                serviceName = option.serviceName,
                travelClass = option.travelClass,
                seatNumber = latest.selectedSeatCode,
                passengerName = paxName,
                passengerAge = paxAge,
                travelDate = latest.travelDate.ifBlank { SeedDataFactory.tomorrowDateIso() },
                actualFare = option.actualFare,
                paidFare = paid,
                isDemoFare = latest.isDemoFareEnabled,
                utrNumber = utr,
                createdAt = currentIstStamp(),
                updatedTimestamp = System.currentTimeMillis()
            )
            repository.upsertBookedTicket(booked)
            _uiState.update {
                it.copy(
                    paymentStage = PaymentStage.SUCCESS,
                    justBookedTicket = booked,
                    lastBookedPnr = pnr,
                    toastMessage = "Payment Settled! PNR $pnr issued · UTR $utr (Paid ₹$paid)"
                )
            }
        }
    }

    fun confirmTravelBooking() = openPaymentCheckout()

    fun syncUserProfile(profile: UserAccountProfile) {
        val districtPrefix = profile.homeDistrict.substringBefore(",").trim().lowercase()
        val matchedHub = SeedDataFactory.keralaAndSouthIndiaHubs.firstOrNull {
            it.name.lowercase().contains(districtPrefix)
        }
        _uiState.update { state ->
            state.copy(
                passengerName = profile.fullName,
                travelOriginCode = matchedHub?.code ?: state.travelOriginCode,
                policeDistrictCode = matchedHub?.code ?: state.policeDistrictCode
            )
        }
    }

    fun bookPanIndiaOrGlobalTicket(
        channel: String,
        serviceName: String,
        originHub: String,
        destinationHub: String,
        destCode: String,
        seatNumber: String,
        travelClass: String,
        passengerName: String,
        actualFare: Int,
        paidFare: Int,
        utr: String
    ) {
        viewModelScope.launch {
            val pnr = (1..10).map { Random.nextInt(0, 10) }.joinToString("").let {
                if (it.startsWith("0")) "7${it.drop(1)}" else it
            }
            val booked = BookedTravelTicket(
                pnr = pnr,
                channel = channel,
                originHub = originHub,
                destinationHub = destinationHub,
                originDistrict = _uiState.value.travelOriginCode,
                destinationDistrict = destCode,
                serviceName = serviceName,
                travelClass = travelClass,
                seatNumber = seatNumber,
                passengerName = passengerName.ifBlank { "Kerala Traveler" },
                passengerAge = _uiState.value.passengerAgeText.toIntOrNull() ?: 26,
                travelDate = _uiState.value.travelDate.ifBlank { SeedDataFactory.tomorrowDateIso() },
                actualFare = actualFare,
                paidFare = paidFare,
                isDemoFare = paidFare == 1,
                utrNumber = utr,
                createdAt = currentIstStamp(),
                updatedTimestamp = System.currentTimeMillis()
            )
            repository.upsertBookedTicket(booked)
            _uiState.update {
                it.copy(
                    lastBookedPnr = pnr,
                    toastMessage = "QR e-Ticket Issued! PNR $pnr · $serviceName Seat $seatNumber (UTR $utr)"
                )
            }
        }
    }

    // --- Global Floating Context-Aware AI Assistant ---
    fun toggleAssistant(open: Boolean) = _uiState.update { it.copy(isAssistantOpen = open, assistantError = null) }

    fun sendAssistantMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isBlank() || _uiState.value.isAssistantStreaming) return

        val userMsg = ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed,
            timestamp = currentShortTime()
        )
        val botId = "a_${System.currentTimeMillis() + 1}"
        val botPlaceholder = ChatMessage(
            id = botId,
            isUser = false,
            text = "",
            timestamp = currentShortTime(),
            isStreaming = true
        )

        val historySnapshot = _uiState.value.assistantMessages
        val liveContext = buildLiveSessionContext()

        _uiState.update {
            it.copy(
                assistantMessages = it.assistantMessages + userMsg + botPlaceholder,
                isAssistantStreaming = true,
                assistantError = null
            )
        }

        viewModelScope.launch {
            try {
                aiService.streamAssistantReply(trimmed, liveContext, historySnapshot).collect { partial ->
                    _uiState.update { state ->
                        state.copy(
                            assistantMessages = state.assistantMessages.map { msg ->
                                if (msg.id == botId) msg.copy(text = partial, isStreaming = true) else msg
                            }
                        )
                    }
                }
                _uiState.update { state ->
                    state.copy(
                        isAssistantStreaming = false,
                        assistantMessages = state.assistantMessages.map { msg ->
                            if (msg.id == botId) msg.copy(isStreaming = false) else msg
                        }
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Assistant stream timed out", e)
                failAssistantMessage(botId, "AI Assistant timed out after 60s. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Assistant stream failed", e)
                failAssistantMessage(botId, e.localizedMessage ?: "Assistant failed to respond.")
            }
        }
    }

    private fun failAssistantMessage(botId: String, err: String) {
        _uiState.update { state ->
            state.copy(
                isAssistantStreaming = false,
                assistantError = err,
                assistantMessages = state.assistantMessages.filterNot { it.id == botId && it.text.isBlank() }
                    .map { if (it.id == botId) it.copy(isStreaming = false) else it }
            )
        }
    }

    private fun buildLiveSessionContext(): String {
        val s = _uiState.value
        val openCivic = s.tickets.filter { it.isValidCivicIssue && it.workflowStatus != WorkflowStatus.RESOLVED }
        val openPolice = s.policeCases.filter { it.status != PoliceCaseStatus.DISPOSED }
        return buildString {
            appendLine("Active Screen: ${s.currentScreen.title}")
            appendLine("Total Civic Tickets: ${s.tickets.size} (Open Valid: ${openCivic.size}, Critical/High >=7: ${openCivic.count { it.severityScore >= 7 }})")
            openCivic.take(6).forEach {
                appendLine("- [${it.id}] ${it.formalTitle} | Dept: ${it.department.shortName} | Severity: ${it.severityScore}/10 (${it.severityBand}) | Status: ${it.workflowStatus.label} | Corroborations: ${it.corroborationCount}")
            }
            appendLine("Open Police Cases: ${openPolice.size} (Total: ${s.policeCases.size})")
            openPolice.take(5).forEach {
                appendLine("- [${it.caseRefId}] ${it.caseCategory} (${it.districtName}) | Priority: ${it.priority.label} | Status: ${it.status.label} | 112 Emergency: ${it.isEmergencyLifeThreat}")
            }
            appendLine("Active Travel Corridor: ${s.originHub.name} (${s.originHub.code}) -> ${s.destinationHub.name} (${s.destinationHub.code})")
            appendLine("Corridor Hazards Detected: ${s.corridorHazards.size}")
            s.corridorHazards.take(5).forEach {
                appendLine("- [${it.id}] ${it.title} (${it.severityLabel}) at ${it.locationLabel}")
            }
            appendLine("Booked E-Tickets: ${s.bookedTickets.size}")
            s.bookedTickets.take(3).forEach {
                appendLine("- PNR ${it.pnr} | ${it.serviceName} | ${it.originHub} -> ${it.destinationHub} | Seat ${it.seatNumber} | Date ${it.travelDate} | Paid ₹${it.paidFare}")
            }
        }
    }

    private fun generateKsmTicketId(): String {
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        return "KSM-$datePart-${Random.nextInt(1000, 9999)}"
    }

    private fun currentIstStamp(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm 'IST'", Locale.US).format(Date())

    private fun currentLocalDateTime(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())

    private fun currentShortTime(): String =
        SimpleDateFormat("HH:mm", Locale.US).format(Date())
}
