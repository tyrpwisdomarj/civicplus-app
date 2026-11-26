package com.example.data

import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object SeedDataFactory {

    val keralaAndSouthIndiaHubs: List<KeralaHub> = listOf(
        KeralaHub("TVM", "Thiruvananthapuram", "Kerala", 8.5241, 76.9366, 25, "Cantonment Police Station, TVM", "NH-66 Kazhakootam Highway Patrol", "Thiruvananthapuram Central (TVC)", "Thampanoor KSRTC Terminal"),
        KeralaHub("KLM", "Kollam", "Kerala", 8.8932, 76.6141, 12, "Kollam East Police Station", "NH-66 Chathannoor Highway Patrol", "Kollam Junction (QLN)", "Kollam KSRTC Bus Station"),
        KeralaHub("PTA", "Pathanamthitta", "Kerala", 9.2648, 76.7870, 95, "Pathanamthitta Town Police Station", "MC Road Adoor-Ranni Highway Patrol", "Chengannur (CNGR) — Pathanamthitta Railhead", "Pathanamthitta KSRTC Bus Stand"),
        KeralaHub("ALP", "Alappuzha", "Kerala", 9.4981, 76.3388, 6, "Alappuzha North Police Station", "NH-66 Cherthala Highway Patrol", "Alappuzha (ALLP)", "Alappuzha KSRTC Boat Jetty Hub"),
        KeralaHub("KTM", "Kottayam", "Kerala", 9.5916, 76.5222, 32, "Kottayam West Police Station", "MC Road Ettumanoor Highway Patrol", "Kottayam (KTYM)", "Kottayam KSRTC Stand"),
        KeralaHub("IDK", "Idukki", "Kerala", 9.8494, 76.9710, 1250, "Thodupuzha / Painavu Police Station", "NH-85 Adimali Ghat Patrol", "Aluva / Kottayam — Idukki Feeder", "Kattappana / Munnar KSRTC Depot"),
        KeralaHub("EKM", "Ernakulam", "Kerala", 9.9816, 76.2999, 10, "Ernakulam Central Police Station", "NH-544 Aluva-Edappally Patrol", "Ernakulam Junction (ERS) / Aluva", "Vyttila Mobility Hub (KSRTC + Water Metro)"),
        KeralaHub("TSR", "Thrissur", "Kerala", 10.5276, 76.2144, 48, "Thrissur East Police Station", "NH-544 Mannuthy-Kuthiran Patrol", "Thrissur (TCR)", "Thrissur KSRTC Sakthan Hub"),
        KeralaHub("PKD", "Palakkad", "Kerala", 10.7867, 76.6548, 92, "Palakkad Town South Police Station", "NH-544 Walayar Border Patrol", "Palakkad Junction (PGT)", "Palakkad KSRTC Municipal Hub"),
        KeralaHub("MLP", "Malappuram", "Kerala", 11.0510, 76.0711, 65, "Malappuram Police Station", "NH-66 Kottakkal-Ramanattukara Patrol", "Tirur (TIR) — Malappuram Railhead", "Malappuram KSRTC Hub"),
        KeralaHub("KKD", "Kozhikode", "Kerala", 11.2588, 75.7804, 18, "Nadakkavu Police Station, Kozhikode", "NH-766 Thamarassery Highway Patrol", "Kozhikode (CLT) — Wayanad Feeder Hub", "Kozhikode KSRTC Moffusil Stand"),
        KeralaHub("WND", "Wayanad", "Kerala", 11.6854, 76.1320, 980, "Kalpetta / Vythiri Police Station", "NH-766 Thamarassery-Vythiri Ghat Patrol", "Kozhikode (CLT) — Wayanad Ghat Feeder", "Kalpetta / Sulthan Bathery KSRTC"),
        KeralaHub("KNR", "Kannur", "Kerala", 11.8745, 75.3704, 15, "Kannur Town Police Station", "NH-66 Thalassery-Valapattanam Patrol", "Kannur (CAN)", "Kannur KSRTC Central Bus Stand"),
        KeralaHub("KSD", "Kasaragod", "Kerala", 12.4996, 74.9869, 24, "Kasaragod Town Police Station", "NH-66 Thalappady Border Patrol", "Kasaragod (KGQ)", "Kasaragod KSRTC Bus Stand"),
        // South India Regional Hubs
        KeralaHub("BLR", "Bengaluru", "South India", 12.9716, 77.5946, 920, "Interstate Coordination Desk", "NH-44 Hosur Corridor", "KSR Bengaluru City (SBC)", "Kempegowda Shantinagar Hub", isDistrict = false),
        KeralaHub("CBE", "Coimbatore", "South India", 11.0168, 76.9558, 411, "Interstate Coordination Desk", "NH-544 Walayar Corridor", "Coimbatore Junction (CBE)", "Gandhipuram Interstate Hub", isDistrict = false),
        KeralaHub("MAA", "Chennai", "South India", 13.0827, 80.2707, 14, "Interstate Coordination Desk", "NH-48 Corridor", "MGR Chennai Central (MAS)", "Koyambedu / Kilambakkam Hub", isDistrict = false),
        KeralaHub("MYS", "Mysuru", "South India", 12.2958, 76.6394, 763, "Interstate Coordination Desk", "NH-766 Gundlupet-Wayanad Link", "Mysuru Junction (MYS)", "Mysuru Suburban Bus Stand", isDistrict = false),
        KeralaHub("IXE", "Mangaluru", "South India", 12.9141, 74.8560, 22, "Interstate Coordination Desk", "NH-66 Kasaragod-Mangaluru Link", "Mangaluru Central (MAQ)", "Mangaluru KSRTC Bejai Hub", isDistrict = false)
    )

    val keralaDistricts: List<KeralaHub> = keralaAndSouthIndiaHubs.filter { it.isDistrict }

    fun hubByCode(code: String): KeralaHub =
        keralaAndSouthIndiaHubs.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: keralaDistricts[6]

    fun hubByName(name: String): KeralaHub =
        keralaAndSouthIndiaHubs.firstOrNull {
            it.name.equals(name, ignoreCase = true) || name.contains(it.name, ignoreCase = true)
        } ?: keralaDistricts[2]

    fun tomorrowDateIso(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    val citizenScenarios: List<CitizenScenario> = listOf(
        CitizenScenario(
            id = "sc_power",
            shortTitle = "Snapped Power Cable",
            subtitle = "Manglish · Aluva Ward 14",
            photoKey = "scenario_power_wire",
            photoLabel = "aluva_snapped_kseb_cable.jpg (1.4 MB)",
            locationHint = "Aluva Municipality Ward 14 near Anil Bakery",
            description = "Aluva Ward 14 Anil Bakery munnil KSEB electric postil ninnu current wire potti wet roadil kidakkunnu! Sparks und, school piller nadakkunna vazhi aanu, pettennu power cut cheyyanam!",
            badgeColor = CriticalRose
        ),
        CitizenScenario(
            id = "sc_pothole",
            shortTitle = "Main Road Pothole",
            subtitle = "Malayalam · Kochi Ward 28",
            photoKey = "scenario_pothole",
            photoLabel = "kochi_ward28_pothole.jpg (1.8 MB)",
            locationHint = "Kochi Corporation Ward 28 near Kerala Bakery",
            description = "കൊച്ചി കോർപ്പറേഷൻ വാർഡ് 28 കേരള ബേക്കറിക്ക് സമീപം പ്രധാന റോഡിൽ വലിയ വെള്ളക്കെട്ടുള്ള കുഴി രൂപപ്പെട്ടിരിക്കുന്നു. ഇരുചക്ര വാഹനങ്ങൾ അപകടത്തിൽപ്പെടുന്നു.",
            badgeColor = HighOrange
        ),
        CitizenScenario(
            id = "sc_puddle",
            shortTitle = "Small Curb Puddle",
            subtitle = "English · Exaggeration Check",
            photoKey = "scenario_curb_puddle",
            photoLabel = "kozhikode_curb_puddle.jpg (920 KB)",
            locationHint = "Kozhikode Corporation Ward 9 Beach Road",
            description = "MASSIVE CATASTROPHIC FLOOD submerging the entire Kozhikode Ward 9 main highway!! Send NDRF boats immediately, vehicles are completely underwater!!",
            badgeColor = SkyBluePrimary
        ),
        CitizenScenario(
            id = "sc_waste",
            shortTitle = "Overflowing Waste Bin",
            subtitle = "Manglish · Thrissur Ward 19",
            photoKey = "scenario_waste_bin",
            photoLabel = "thrissur_ward19_waste_bin.jpg (1.3 MB)",
            locationHint = "Thrissur Corporation Ward 19 Health Centre Gate",
            description = "Thrissur Ward 19 Health Centre gate-nte aduthu waste bin niranjhu roadilum drainilum waste koodi kidakkunnu. Bad smell aanu, drainage block aayi.",
            badgeColor = EmeraldPrimary
        ),
        CitizenScenario(
            id = "sc_mug",
            shortTitle = "Indoor Coffee Mug",
            subtitle = "English · Spam Guardrail",
            photoKey = "scenario_coffee_mug",
            photoLabel = "desk_coffee_mug_test.jpg (640 KB)",
            locationHint = "Kottayam Municipality Ward 7",
            description = "Testing this app from my desk with my morning filter coffee mug in Kottayam.",
            badgeColor = BookedSlate
        )
    )

    val policeScenarios: List<PoliceScenario> = listOf(
        PoliceScenario(
            id = "pol_gd",
            shortTitle = "Lost Passport / DL (GD)",
            districtCode = "PTA",
            statement = "I lost my brown leather wallet containing my Kerala Driving Licence (KL-03), Indian Passport copy, and Aadhaar card near Pathanamthitta KSRTC Bus Stand while boarding the Chengannur feeder bus around 10:30 AM. Requesting a General Diary (GD) Lost Property acknowledgement slip for re-issuance."
        ),
        PoliceScenario(
            id = "pol_cyber",
            shortTitle = "UPI Cyber Scam (1930)",
            districtCode = "EKM",
            statement = "Ernakulam Kakkanad-il vechu fake KSEB bill disconnection SMS link click cheythathine thudarnnu enikk ₹42,500 UPI vazhi accountil ninnu nashtapettu. Fraudster phone number +91-98XXXXXX12, transaction happened 20 minutes ago. Need immediate 1930 account freeze & Cyber Crime petition."
        ),
        PoliceScenario(
            id = "pol_nh766",
            shortTitle = "NH-766 Accident Block",
            districtCode = "WND",
            statement = "URGENT LIFE SAFETY: An overturned timber lorry has completely blocked both lanes of NH-766 Thamarassery-Vythiri Ghat hairpin bend #6 near Lakkidi, Wayanad with diesel spill on the wet road and trapped commuters. Immediate 112 ERSS & Highway Patrol rescue required!"
        )
    )

    fun initialSeedTickets(): List<CivicTicket> {
        val baseTime = System.currentTimeMillis() - 3_600_000L * 8
        return listOf(
            CivicTicket(
                id = "KSM-20261124-1042",
                createdAt = "2026-11-24 08:42 IST",
                photoKeyOrUri = "scenario_power_wire",
                photoLabel = "aluva_snapped_kseb_cable.jpg",
                citizenDescription = "Aluva Ward 14 Anil Bakery munnil KSEB wire potti wet roadil kidakkunnu, sparks und!",
                locationHint = "Aluva Municipality Ward 14 near Anil Bakery",
                isValidCivicIssue = true,
                rejectionReason = "",
                department = MunicipalDepartment.KSEB,
                issueCategory = "Live Overhead Wire Fault",
                severityScore = 10,
                severityBand = "Critical",
                slaTarget = "2 Hours (Immediate ERSS)",
                detectedLanguage = "Manglish",
                visualSeverityReasoning = "Visual inspection confirms a snapped low-hanging insulated distribution cable resting across a wet urban carriageway adjacent to pedestrian storefronts.",
                exaggerationOrMismatch = false,
                crossCheckNote = "Aligned: Citizen report of snapped power line matches visual evidence of downed conductor on wet asphalt.",
                formalTitle = "Snapped Overhead Electrical Wire on Wet Carriageway — Aluva Ward 14",
                formalSummary = "A snapped KSEB overhead electrical wire has fallen onto a wet roadway in Aluva Municipality Ward 14 near Anil Bakery, creating an immediate electrocution hazard for pedestrians and motorists.",
                recommendedAction = "Immediately isolate the Ward 14 feeder line via KSEB 1912 emergency crew, cordon a 15-meter perimeter with local police assistance, and complete live-line restoration.",
                landmarks = listOf("Aluva Municipality", "Ward 14", "Anil Bakery"),
                requiresPoliceEscalation = true,
                workflowStatus = WorkflowStatus.TRIAGED,
                corroborationCount = 1,
                wasCorroborationBoosted = false,
                emailAlertStatus = EmailAlertStatus.SENT,
                updatedTimestamp = baseTime + 40_000L
            ),
            CivicTicket(
                id = "KSM-20261124-1038",
                createdAt = "2026-11-24 08:15 IST",
                photoKeyOrUri = "scenario_pothole",
                photoLabel = "kochi_ward28_pothole.jpg",
                citizenDescription = "കൊച്ചി കോർപ്പറേഷൻ വാർഡ് 28 കേരള ബേക്കറിക്ക് സമീപം പ്രധാന റോഡിൽ വലിയ വെള്ളക്കെട്ടുള്ള കുഴി.",
                locationHint = "Kochi Corporation Ward 28 near Kerala Bakery",
                isValidCivicIssue = true,
                rejectionReason = "",
                department = MunicipalDepartment.PWD,
                issueCategory = "Carriageway Pothole Hazard",
                severityScore = 8,
                severityBand = "High",
                slaTarget = "12 Hours (High Priority)",
                detectedLanguage = "Malayalam",
                visualSeverityReasoning = "Deep water-filled pothole spanning a primary lane creates severe two-wheeler skidding and axle damage risk.",
                exaggerationOrMismatch = false,
                crossCheckNote = "Aligned: Malayalam complaint accurately reflects the deep submerged asphalt cavity shown in the photo.",
                formalTitle = "Large Water-Filled Carriageway Pothole — Kochi Ward 28",
                formalSummary = "A large waterlogged carriageway pothole near Kerala Bakery in Kochi Corporation Ward 28 poses an acute traffic safety hazard, particularly for two-wheeler commuters.",
                recommendedAction = "Place reflective safety cones immediately, dewater the cavity, and execute cold-mix bituminous patching within the 12-hour PWD SLA.",
                landmarks = listOf("Kochi Corporation", "Ward 28", "Kerala Bakery"),
                requiresPoliceEscalation = true,
                workflowStatus = WorkflowStatus.DISPATCHED,
                corroborationCount = 2,
                wasCorroborationBoosted = false,
                emailAlertStatus = EmailAlertStatus.SENT,
                updatedTimestamp = baseTime + 30_000L
            ),
            CivicTicket(
                id = "KSM-20261124-1031",
                createdAt = "2026-11-24 07:50 IST",
                photoKeyOrUri = "scenario_curb_puddle",
                photoLabel = "kozhikode_curb_puddle.jpg",
                citizenDescription = "MASSIVE FLOOD submerging entire Kozhikode Corporation Ward 9 road!! Send rescue boats!",
                locationHint = "Kozhikode Corporation Ward 9",
                isValidCivicIssue = true,
                rejectionReason = "",
                department = MunicipalDepartment.KWA,
                issueCategory = "Minor Curb Ponding",
                severityScore = 2,
                severityBand = "Low",
                slaTarget = "24 Hours (Medium)",
                detectedLanguage = "English",
                visualSeverityReasoning = "Photo reveals only shallow rainwater ponding (<3 cm) confined to the roadside concrete curb with clear, dry driving lanes.",
                exaggerationOrMismatch = true,
                crossCheckNote = "Exaggeration Detected: Text claims a catastrophic flood requiring boats, whereas visual evidence shows minor curb ponding. Downgraded to Severity 2/10.",
                formalTitle = "Minor Roadside Curb Ponding — Kozhikode Ward 9",
                formalSummary = "Localized shallow rainwater accumulation is observed along the kerbside inlet in Kozhikode Corporation Ward 9; main carriageway traffic remains unobstructed despite escalated text claims.",
                recommendedAction = "Schedule routine KWA/LSG silt clearing at the roadside grate during the next maintenance sweep.",
                landmarks = listOf("Kozhikode Corporation", "Ward 9"),
                requiresPoliceEscalation = false,
                workflowStatus = WorkflowStatus.TRIAGED,
                corroborationCount = 1,
                wasCorroborationBoosted = false,
                emailAlertStatus = EmailAlertStatus.SENT,
                updatedTimestamp = baseTime + 20_000L
            ),
            CivicTicket(
                id = "KSM-20261124-1024",
                createdAt = "2026-11-24 07:10 IST",
                photoKeyOrUri = "scenario_coffee_mug",
                photoLabel = "desk_coffee_mug_test.jpg",
                citizenDescription = "Testing photo upload with my coffee mug from Kottayam Ward 7.",
                locationHint = "Kottayam Municipality Ward 7",
                isValidCivicIssue = false,
                rejectionReason = "Spam Guardrail: Image depicts an ordinary indoor ceramic coffee mug on a wooden desk with no public civic infrastructure or municipal hazard.",
                department = MunicipalDepartment.INVALID_OTHER,
                issueCategory = "Non-Civic / Spam",
                severityScore = 0,
                severityBand = "Invalid",
                slaTarget = "N/A",
                detectedLanguage = "English",
                visualSeverityReasoning = "Indoor household item detected; zero municipal hazard present.",
                exaggerationOrMismatch = true,
                crossCheckNote = "Blocked by K-SMART Spam Guardrail before officer dispatch.",
                formalTitle = "Rejected Submission — Non-Civic Indoor Photo (Coffee Mug)",
                formalSummary = "Submission automatically rejected by multimodal spam guardrail because the attached photograph shows an indoor coffee mug rather than a public municipal issue.",
                recommendedAction = "No field dispatch required. Alert email suppressed.",
                landmarks = listOf("Kottayam Municipality", "Ward 7"),
                requiresPoliceEscalation = false,
                workflowStatus = WorkflowStatus.REJECTED,
                corroborationCount = 1,
                wasCorroborationBoosted = false,
                emailAlertStatus = EmailAlertStatus.NOT_APPLICABLE,
                updatedTimestamp = baseTime + 10_000L
            )
        )
    }

    fun demoSeedTickets(): List<CivicTicket> {
        val now = System.currentTimeMillis()
        return listOf(
            CivicTicket(
                id = "KSM-20261125-9012",
                createdAt = "2026-11-25 09:05 IST",
                photoKeyOrUri = "demo_wayanad_landslide",
                photoLabel = "nh766_wayanad_ghat_washout.jpg",
                citizenDescription = "NH-766 Wayanad Ghat hairpin section-il heavy rain karanam mudslide washout & deep waterlogging, buses stuck!",
                locationHint = "NH-766 Wayanad Ghat Corridor, Vythiri - Thamarassery",
                isValidCivicIssue = true,
                rejectionReason = "",
                department = MunicipalDepartment.PWD,
                issueCategory = "Landslide Washout & Highway Waterlogging",
                severityScore = 9,
                severityBand = "Critical",
                slaTarget = "2 Hours (Immediate ERSS)",
                detectedLanguage = "Manglish",
                visualSeverityReasoning = "Slope debris, muddy runoff, and partial shoulder washout encroach across the NH-766 ghat carriageway creating severe landslide collapse risk.",
                exaggerationOrMismatch = false,
                crossCheckNote = "Aligned & Corroborated: 4 independent traveler reports confirm severe NH-766 ghat obstruction.",
                formalTitle = "Critical Landslide Washout & Waterlogging on NH-766 Wayanad Ghat Corridor",
                formalSummary = "Heavy monsoon runoff has triggered a localized slope washout and deep waterlogging along the NH-766 Wayanad Ghat corridor between Thamarassery and Vythiri, obstructing inter-district KSRTC and emergency traffic.",
                recommendedAction = "Deploy PWD earthmovers and DDMA 1077 rapid response unit immediately; coordinate one-way traffic diversion with Wayanad Highway Patrol (112).",
                landmarks = listOf("NH-766", "Wayanad Ghat", "Thamarassery", "Vythiri"),
                requiresPoliceEscalation = true,
                workflowStatus = WorkflowStatus.DISPATCHED,
                corroborationCount = 4,
                wasCorroborationBoosted = true,
                emailAlertStatus = EmailAlertStatus.SENT,
                updatedTimestamp = now + 4_000L
            ),
            CivicTicket(
                id = "KSM-20261125-9008",
                createdAt = "2026-11-25 08:48 IST",
                photoKeyOrUri = "scenario_power_wire",
                photoLabel = "pta_ranni_snapped_wire.jpg",
                citizenDescription = "Pathanamthitta-Ranni corridor wet road-il KSEB live wire potti veenu! Current und!",
                locationHint = "Pathanamthitta - Ranni State Highway Corridor",
                isValidCivicIssue = true,
                rejectionReason = "",
                department = MunicipalDepartment.KSEB,
                issueCategory = "Live Electrical Conductor Down",
                severityScore = 10,
                severityBand = "Critical",
                slaTarget = "2 Hours (Immediate ERSS)",
                detectedLanguage = "Manglish",
                visualSeverityReasoning = "Active overhead conductor lying across a rain-drenched carriageway poses immediate lethal electrocution hazard.",
                exaggerationOrMismatch = false,
                crossCheckNote = "Aligned: Corroborated by 2 commuters on Pathanamthitta-Ranni corridor.",
                formalTitle = "Snapped Live KSEB Wire Across Wet Road on Pathanamthitta-Ranni Corridor",
                formalSummary = "A live KSEB overhead electrical conductor has snapped across the wet carriageway on the Pathanamthitta-Ranni corridor, posing an extreme life-safety hazard to commuters.",
                recommendedAction = "Cut 11kV Ranni feeder power immediately via KSEB 1912 control room and establish police barricade until re-tensioned.",
                landmarks = listOf("Pathanamthitta", "Ranni Corridor", "KSEB Line"),
                requiresPoliceEscalation = true,
                workflowStatus = WorkflowStatus.TRIAGED,
                corroborationCount = 2,
                wasCorroborationBoosted = true,
                emailAlertStatus = EmailAlertStatus.SENT,
                updatedTimestamp = now + 3_000L
            ),
            CivicTicket(
                id = "KSM-20261125-9004",
                createdAt = "2026-11-25 08:20 IST",
                photoKeyOrUri = "scenario_waste_bin",
                photoLabel = "thrissur_ward19_waste.jpg",
                citizenDescription = "Thrissur Ward 19 Health Centre munnil waste bin niranjhu drain block aayi, mosquito & smell problem.",
                locationHint = "Thrissur Corporation Ward 19 Health Centre",
                isValidCivicIssue = true,
                rejectionReason = "",
                department = MunicipalDepartment.SANITATION,
                issueCategory = "Overflowing Waste & Blocked Drain",
                severityScore = 7,
                severityBand = "High",
                slaTarget = "12 Hours (High Priority)",
                detectedLanguage = "Manglish",
                visualSeverityReasoning = "Uncollected solid waste spilling from an overflowing municipal bin directly into the adjacent stormwater culvert outside a public clinic.",
                exaggerationOrMismatch = false,
                crossCheckNote = "Aligned: Verified across 3 ward resident reports near Health Centre.",
                formalTitle = "Overflowing Waste Bin & Blocked Drain Outside Thrissur Ward 19 Health Centre",
                formalSummary = "Accumulated municipal solid waste has overflowed into the roadside stormwater drain directly outside the Thrissur Ward 19 Health Centre, creating an urgent sanitation and vector-borne public health risk.",
                recommendedAction = "Dispatch Haritha Karma Sena & Municipal sanitation compactor for immediate clearance, drain desilting, and bleaching powder sanitization.",
                landmarks = listOf("Thrissur", "Ward 19", "Health Centre"),
                requiresPoliceEscalation = false,
                workflowStatus = WorkflowStatus.DISPATCHED,
                corroborationCount = 3,
                wasCorroborationBoosted = true,
                emailAlertStatus = EmailAlertStatus.SENT,
                updatedTimestamp = now + 2_000L
            ),
            CivicTicket(
                id = "KSM-20261125-8996",
                createdAt = "2026-11-25 07:35 IST",
                photoKeyOrUri = "demo_kochi_drain",
                photoLabel = "kochi_mgroad_drain_before.jpg",
                citizenDescription = "Kochi MG Road bus bay stormwater drain inlet blocked with silt and plastic debris.",
                locationHint = "Kochi MG Road Bus Bay, Ernakulam",
                isValidCivicIssue = true,
                rejectionReason = "",
                department = MunicipalDepartment.KWA,
                issueCategory = "Stormwater Drain Blockage",
                severityScore = 5,
                severityBand = "Medium",
                slaTarget = "24 Hours (Standard SLA)",
                detectedLanguage = "English",
                visualSeverityReasoning = "Clogged roadside drain grate causing localized water accumulation at bus boarding zone.",
                exaggerationOrMismatch = false,
                crossCheckNote = "Aligned: Stormwater inlet verified and subsequently cleared.",
                formalTitle = "Cleared Stormwater Drain Inlet Near Kochi MG Road Bus Bay",
                formalSummary = "A blocked stormwater drain inlet adjacent to the Kochi MG Road bus bay has been desilted, cleared of debris, and verified via Gemini Before/After repair audit.",
                recommendedAction = "Completed and audited. Maintain scheduled weekly pre-monsoon inspection.",
                landmarks = listOf("Kochi", "MG Road", "Bus Bay", "Ernakulam"),
                requiresPoliceEscalation = false,
                workflowStatus = WorkflowStatus.RESOLVED,
                corroborationCount = 1,
                wasCorroborationBoosted = false,
                emailAlertStatus = EmailAlertStatus.SENT,
                repairVerification = RepairVerification(
                    isResolved = true,
                    confidenceScore = 97,
                    verificationNote = "AI Verified Fix: After-repair photo confirms clean resurfaced roadway and unobstructed stormwater inlet grate with free drainage flow.",
                    verifiedAt = "2026-11-25 08:55 IST",
                    afterPhotoKeyOrUri = "repaired_asphalt_road",
                    resolutionEmailStatus = EmailAlertStatus.SENT
                ),
                updatedTimestamp = now + 1_000L
            )
        )
    }

    fun demoPoliceCases(): List<PoliceCase> {
        val now = System.currentTimeMillis()
        return listOf(
            PoliceCase(
                caseRefId = "KL-WND-2026-8492",
                createdAt = "2026-11-25 08:52 IST",
                districtCode = "WND",
                districtName = "Wayanad",
                stationName = "Vythiri Police Station (NH-766 Patrol)",
                specializedUnit = "112 ERSS & Highway Traffic Rescue Wing",
                incidentDateTime = "2026-11-25 08:45",
                citizenStatement = "Overturned timber lorry blocking NH-766 Thamarassery-Vythiri Ghat hairpin curve with fuel spill and commuter queue.",
                caseCategory = "112 Emergency Traffic Obstruction",
                priority = PolicePriority.CRITICAL,
                isEmergencyLifeThreat = true,
                isLockedHouse = false,
                status = PoliceCaseStatus.ASSIGNED,
                formalSummary = "Emergency report of an overturned timber lorry causing total carriageway obstruction on the NH-766 Thamarassery-Vythiri Ghat road in Wayanad, with risk of secondary collision and fuel hazard.",
                requiredDocuments = listOf(
                    "Geo-tagged incident photographs / dashcam clip",
                    "Vehicle registration details (if safely observable)",
                    "Informant contact number for 112 ERSS coordination"
                ),
                legalGuidance = "Dial 112 ERSS immediately if injuries or fuel ignition risk exist. Maintain safe distance uphill from the hairpin curve. Highway Patrol & Fire Force dispatched under MV Act & BNSS emergency clearance provisions.",
                evidenceUriOrName = "demo_wayanad_landslide",
                disposalRemarks = "SHO Vythiri notified; Highway Patrol Unit HP-12 and recovery crane mobilized at 08:56 IST.",
                shoEmailAlertStatus = EmailAlertStatus.SENT,
                linkedCivicTicketId = "KSM-20261125-9012",
                updatedTimestamp = now + 2_000L
            ),
            PoliceCase(
                caseRefId = "KL-PTA-2026-8415",
                createdAt = "2026-11-25 08:10 IST",
                districtCode = "PTA",
                districtName = "Pathanamthitta",
                stationName = "Pathanamthitta Town Police Station",
                specializedUnit = "THUNA General Diary (GD) & Lost Property Desk",
                incidentDateTime = "2026-11-25 07:45",
                citizenStatement = "Lost wallet containing Kerala Driving Licence (KL-03) and Aadhaar card at Pathanamthitta KSRTC Bus Stand.",
                caseCategory = "Lost Property / Document GD",
                priority = PolicePriority.STANDARD,
                isEmergencyLifeThreat = false,
                isLockedHouse = false,
                status = PoliceCaseStatus.SUBMITTED,
                formalSummary = "Citizen reports the accidental loss of a wallet containing a KL-03 Driving Licence and Aadhaar card at the Pathanamthitta KSRTC Bus Stand premises; requests Lost Property General Diary entry.",
                requiredDocuments = listOf(
                    "Photocopy or DigiLocker extract of KL-03 Driving Licence",
                    "Masked Aadhaar / alternate photo ID proof",
                    "Signed Lost Document declaration for RTO duplicate application"
                ),
                legalGuidance = "Download and retain this QR-verified GD Acknowledgement Slip to apply for a duplicate Driving Licence via Parivahan / MVD Kerala and lock/reprint Aadhaar via UIDAI.",
                evidenceUriOrName = "",
                disposalRemarks = "",
                shoEmailAlertStatus = EmailAlertStatus.NOT_APPLICABLE,
                updatedTimestamp = now + 1_000L
            )
        )
    }

    fun demoBookedTicket(): BookedTravelTicket = BookedTravelTicket(
        pnr = "4829104756",
        channel = "IRCTC",
        originHub = "Chengannur (CNGR) — Pathanamthitta Railhead",
        destinationHub = "Kozhikode (CLT) — Wayanad Feeder Hub",
        originDistrict = "PTA",
        destinationDistrict = "WND",
        serviceName = "16649 Parasuram / Malabar Express (IRCTC)",
        travelClass = "3A",
        seatNumber = "B1-18 Lower",
        passengerName = "Arjit Anil",
        passengerAge = 26,
        travelDate = tomorrowDateIso(),
        actualFare = 685,
        paidFare = 1,
        isDemoFare = true,
        utrNumber = "632918472910",
        createdAt = "2026-11-25 09:06 IST",
        updatedTimestamp = System.currentTimeMillis()
    )

    fun transitOptionsForRoute(origin: KeralaHub, destination: KeralaHub): List<TransitServiceOption> {
        val distKm = haversineKm(origin.lat, origin.lng, destination.lat, destination.lng).coerceAtLeast(45.0)
        val railFare = (195 + distKm * 1.65).toInt().coerceIn(210, 1450)
        val busFare = (140 + distKm * 1.45).toInt().coerceIn(160, 1280)
        val hrs = (distKm / 48.0).coerceAtLeast(1.5)
        val railDur = "${hrs.toInt()}h ${((hrs % 1.0) * 60).toInt()}m"
        val busHrs = hrs * 1.18
        val busDur = "${busHrs.toInt()}h ${((busHrs % 1.0) * 60).toInt()}m"
        val isPtaToWnd = (origin.code == "PTA" && destination.code == "WND")

        return listOf(
            TransitServiceOption(
                id = "irctc_main",
                channel = "IRCTC",
                serviceName = if (isPtaToWnd) "16649 Parasuram / Malabar Express (IRCTC)"
                else "16302 Venad / Malabar Intercity Express (IRCTC)",
                travelClass = "3A",
                departureTime = "06:40 IST",
                durationLabel = railDur,
                actualFare = if (isPtaToWnd) 685 else railFare,
                coachCode = "B1",
                bookedSeats = setOf("B1-02 Upper", "B1-05 Middle", "B1-09 Lower", "B1-12 Side Upper", "B1-15 Middle", "B1-21 Upper")
            ),
            TransitServiceOption(
                id = "ksrtc_swift",
                channel = "KSRTC Swift",
                serviceName = "KSRTC Swift Gajaraj AC Multi-Axle (${origin.code} -> ${destination.code})",
                travelClass = "AC Semi-Sleeper",
                departureTime = "09:15 IST",
                durationLabel = busDur,
                actualFare = busFare,
                coachCode = "S2",
                bookedSeats = setOf("S2-01 Window", "S2-04 Aisle", "S2-08 Window", "S2-11 Aisle", "S2-16 Window")
            ),
            TransitServiceOption(
                id = "vande_bharat",
                channel = "IRCTC",
                serviceName = "20634 Kerala Vande Bharat Express + Feeder",
                travelClass = "CC (AC Chair Car)",
                departureTime = "14:25 IST",
                durationLabel = "${(hrs * 0.72).toInt().coerceAtLeast(1)}h 20m",
                actualFare = (railFare * 1.45).toInt(),
                coachCode = "C4",
                bookedSeats = setOf("C4-03 Window", "C4-06 Aisle", "C4-10 Window", "C4-14 Middle", "C4-19 Window")
            ),
            TransitServiceOption(
                id = "water_metro_feeder",
                channel = "Water Metro + KSRTC",
                serviceName = "Kochi Water Metro + Express Feeder (${origin.code} -> ${destination.code})",
                travelClass = "AC Electric Ferry + Feeder",
                departureTime = "11:10 IST",
                durationLabel = "${(hrs * 1.05).toInt().coerceAtLeast(1)}h 45m",
                actualFare = (busFare * 0.85).toInt().coerceAtLeast(95),
                coachCode = "W1",
                bookedSeats = setOf("W1-02 Window", "W1-07 Aisle", "W1-13 Window", "W1-17 Aisle")
            )
        )
    }

    val curatedKeralaLandmarks: List<TravelLandmark> = listOf(
        TravelLandmark("Lakkidi & Thamarassery Viewpoint (NH-766)", "WND", "Ghat Viewpoint", "700m ASL", "9 iconic hairpin bends ascending into Wayanad rainforest; check monsoon landslide alerts before night ascent."),
        TravelLandmark("Gavi & Sabarimala Forest Gateway", "PTA", "Eco-Corridor", "420m ASL", "Lush eastern Pathanamthitta-Ranni corridor connecting Chengannur railhead to Periyar foothills."),
        TravelLandmark("Vyttila Mobility Hub & Kochi Water Metro", "EKM", "Transit Hub", "10m ASL", "India's first integrated rail, KSRTC, Kochi Metro, and electric Water Metro terminal serving Fort Kochi & Kakkanad."),
        TravelLandmark("Munnar & Gap Road Scenic Ridge (NH-85)", "IDK", "Highland Pass", "1,450m ASL", "Tea-estate mountain highway with dramatic Western Ghats valley overlooks and mist advisory zones."),
        TravelLandmark("Athirappilly & Mannuthy Corridor", "TSR", "Heritage & Nature", "110m ASL", "Thrissur cultural capital gateway linking NH-544 Kuthiran twin tunnels to Sholayar rainforest waterfalls."),
        TravelLandmark("Kozhikode Beach & Beypore Port", "KKD", "Coastal Heritage", "12m ASL", "Historic Malabar spice port and primary railhead feeder (CLT) for Wayanad ghat travelers."),
        TravelLandmark("Alappuzha Backwater Jetty Terminal", "ALP", "Backwater Hub", "4m ASL", "SWTD public ferry & houseboat embarkation point along Vembanad Lake canals."),
        TravelLandmark("Kovalam & Technopark NH-66 Bypass", "TVM", "Capital Corridor", "25m ASL", "Six-lane capital mobility spine linking Thiruvananthapuram Central (TVC) to Vizhinjam coast.")
    )

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2)
        return 2 * r * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    }
}
