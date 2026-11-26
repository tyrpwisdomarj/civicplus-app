package com.example.data

import kotlin.math.abs

object DuplicateClusteringEngine {

    data class ClusterMatchResult(
        val matchedTicket: CivicTicket?,
        val matchScore: Int
    )

    private val stopWords = setOf(
        "the", "and", "near", "road", "kerala", "ward", "issue", "problem",
        "municipality", "corporation", "panchayat", "with", "from", "this", "that"
    )

    fun findDuplicateOpenTicket(
        existingTickets: List<CivicTicket>,
        department: MunicipalDepartment,
        locationHint: String,
        landmarks: List<String>,
        formalTitle: String,
        description: String
    ): ClusterMatchResult {
        val candidateTokens = tokenize("$locationHint ${landmarks.joinToString(" ")} $formalTitle $description")
        val candidateWards = extractWardTokens("$locationHint $description")

        var bestMatch: CivicTicket? = null
        var bestScore = 0

        for (ticket in existingTickets) {
            if (!ticket.isValidCivicIssue) continue
            if (ticket.workflowStatus == WorkflowStatus.RESOLVED || ticket.workflowStatus == WorkflowStatus.REJECTED) continue
            if (ticket.department != department) continue

            val existingTokens = tokenize(
                "${ticket.locationHint} ${ticket.landmarks.joinToString(" ")} ${ticket.formalTitle} ${ticket.citizenDescription}"
            )
            val existingWards = extractWardTokens("${ticket.locationHint} ${ticket.citizenDescription}")

            var score = 0
            // Exact ward overlap contributes +2
            if (candidateWards.isNotEmpty() && candidateWards.any { it in existingWards }) {
                score += 2
            }
            // Shared significant tokens
            val overlap = candidateTokens.intersect(existingTokens)
            score += overlap.size.coerceAtMost(4)

            if (score > bestScore) {
                bestScore = score
                bestMatch = ticket
            }
        }

        return if (bestScore >= 2) ClusterMatchResult(bestMatch, bestScore) else ClusterMatchResult(null, 0)
    }

    fun applyCorroborationBoost(existing: CivicTicket, newDescription: String): CivicTicket {
        val newCount = existing.corroborationCount + 1
        val boostedSeverity = (existing.severityScore + 1).coerceAtMost(10)
        val newBand = CivicTicket.severityBandFor(boostedSeverity)
        val newSla = CivicTicket.slaForScore(boostedSeverity, existing.department)
        return existing.copy(
            corroborationCount = newCount,
            severityScore = boostedSeverity,
            severityBand = newBand,
            slaTarget = newSla,
            wasCorroborationBoosted = true,
            crossCheckNote = "Corroboration Boost (+1 Severity): Confirmed by $newCount independent citizens in the same ward corridor.",
            emailAlertStatus = EmailAlertStatus.SENT,
            updatedTimestamp = System.currentTimeMillis()
        )
    }

    private fun tokenize(text: String): Set<String> =
        text.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 4 && it !in stopWords }
            .toSet()

    private fun extractWardTokens(text: String): Set<String> =
        Regex("ward\\s*[-#]?\\s*(\\d+)", RegexOption.IGNORE_CASE)
            .findAll(text)
            .map { "ward_${it.groupValues[1]}" }
            .toSet()
}

object KeralaDistrictDetector {
    fun detectDistrictCode(text: String): String {
        val lower = text.lowercase()
        return when {
            lower.contains("wayanad") || lower.contains("vythiri") || lower.contains("kalpetta") || lower.contains("thamarassery") || lower.contains("nh-766") -> "WND"
            lower.contains("pathanamthitta") || lower.contains("ranni") || lower.contains("adoor") || lower.contains("chengannur") -> "PTA"
            lower.contains("kochi") || lower.contains("ernakulam") || lower.contains("aluva") || lower.contains("kakkanad") || lower.contains("mg road") -> "EKM"
            lower.contains("thrissur") || lower.contains("mannuthy") || lower.contains("guruvayur") -> "TSR"
            lower.contains("kozhikode") || lower.contains("calicut") || lower.contains("beypore") -> "KKD"
            lower.contains("kottayam") || lower.contains("pala") || lower.contains("ettumanoor") -> "KTM"
            lower.contains("thiruvananthapuram") || lower.contains("trivandrum") || lower.contains("kazhakootam") -> "TVM"
            lower.contains("kollam") || lower.contains("karunagappally") -> "KLM"
            lower.contains("alappuzha") || lower.contains("alleppey") || lower.contains("cherthala") -> "ALP"
            lower.contains("idukki") || lower.contains("munnar") || lower.contains("thodupuzha") -> "IDK"
            lower.contains("palakkad") || lower.contains("walayar") -> "PKD"
            lower.contains("malappuram") || lower.contains("tirur") || lower.contains("kottakkal") -> "MLP"
            lower.contains("kannur") || lower.contains("thalassery") -> "KNR"
            lower.contains("kasaragod") || lower.contains("kanhangad") -> "KSD"
            else -> "EKM"
        }
    }
}

object CorridorHazardAnalyzer {
    fun findAlertsAlongCorridor(
        origin: KeralaHub,
        destination: KeralaHub,
        tickets: List<CivicTicket>,
        policeCases: List<PoliceCase>
    ): List<CorridorHazardAlert> {
        val minLat = minOf(origin.lat, destination.lat) - 0.55
        val maxLat = maxOf(origin.lat, destination.lat) + 0.55
        val minLng = minOf(origin.lng, destination.lng) - 0.55
        val maxLng = maxOf(origin.lng, destination.lng) + 0.55

        val alerts = mutableListOf<CorridorHazardAlert>()

        tickets.filter {
            it.isValidCivicIssue &&
                it.workflowStatus != WorkflowStatus.RESOLVED &&
                it.workflowStatus != WorkflowStatus.REJECTED &&
                it.severityScore >= 6
        }.forEach { ticket ->
            val code = KeralaDistrictDetector.detectDistrictCode(
                "${ticket.locationHint} ${ticket.formalTitle} ${ticket.landmarks.joinToString(" ")}"
            )
            val hub = SeedDataFactory.hubByCode(code)
            val onCorridor = code == origin.code || code == destination.code ||
                (hub.lat in minLat..maxLat && hub.lng in minLng..maxLng)
            if (onCorridor) {
                alerts.add(
                    CorridorHazardAlert(
                        id = ticket.id,
                        sourceType = "LSG Civic · ${ticket.department.shortName}",
                        title = ticket.formalTitle,
                        locationLabel = ticket.locationHint.ifBlank { hub.name },
                        severityLabel = "${ticket.severityScore}/10 · ${ticket.severityBand}",
                        isCritical = ticket.severityScore >= 9,
                        lat = hub.lat + 0.04,
                        lng = hub.lng - 0.03,
                        actionHint = ticket.recommendedAction
                    )
                )
            }
        }

        policeCases.filter {
            it.status != PoliceCaseStatus.DISPOSED &&
                (it.isEmergencyLifeThreat || it.priority == PolicePriority.CRITICAL || it.priority == PolicePriority.HIGH)
        }.forEach { pCase ->
            val hub = SeedDataFactory.hubByCode(pCase.districtCode)
            val onCorridor = pCase.districtCode == origin.code || pCase.districtCode == destination.code ||
                (hub.lat in minLat..maxLat && hub.lng in minLng..maxLng)
            if (onCorridor) {
                alerts.add(
                    CorridorHazardAlert(
                        id = pCase.caseRefId,
                        sourceType = if (pCase.isEmergencyLifeThreat) "Police 112 ERSS" else "Kerala Police",
                        title = "${pCase.caseCategory} — ${pCase.districtName}",
                        locationLabel = pCase.stationName,
                        severityLabel = pCase.priority.label,
                        isCritical = pCase.isEmergencyLifeThreat || pCase.priority == PolicePriority.CRITICAL,
                        lat = hub.lat - 0.04,
                        lng = hub.lng + 0.03,
                        actionHint = pCase.legalGuidance
                    )
                )
            }
        }

        return alerts.sortedByDescending { it.isCritical }
    }
}

object QrMatrixGenerator {
    /**
     * Generates a deterministic 21x21 QR verification matrix seeded from the Case Ref ID,
     * complete with standard 7x7 finder patterns in top-left, top-right, and bottom-left corners.
     */
    fun generate21x21(seedText: String): Array<BooleanArray> {
        val size = 21
        val grid = Array(size) { BooleanArray(size) }

        fun drawFinder(startRow: Int, startCol: Int) {
            for (r in 0..6) {
                for (c in 0..6) {
                    val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                    val isInner = r in 2..4 && c in 2..4
                    grid[startRow + r][startCol + c] = isBorder || isInner
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, size - 7)
        drawFinder(size - 7, 0)

        // Timing patterns
        for (i in 8 until size - 8) {
            grid[6][i] = i % 2 == 0
            grid[i][6] = i % 2 == 0
        }

        // Deterministic payload bits from seed hash
        var hash = 2166136261L
        for (ch in seedText) {
            hash = (hash xor ch.code.toLong()) * 16777619L
        }

        for (r in 0 until size) {
            for (c in 0 until size) {
                val inTopLeft = r < 8 && c < 8
                val inTopRight = r < 8 && c >= size - 8
                val inBottomLeft = r >= size - 8 && c < 8
                val onTiming = r == 6 || c == 6
                if (!inTopLeft && !inTopRight && !inBottomLeft && !onTiming) {
                    hash = hash * 6364136223846793005L + 1442695040888963407L
                    val bit = abs((hash shr 32).toInt()) % 100
                    grid[r][c] = bit < 48
                }
            }
        }
        return grid
    }
}
