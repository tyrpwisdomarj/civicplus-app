package com.example.data

enum class AccountRole(val label: String) {
    CITIZEN("Citizen"),
    OFFICER("LSG / Police Officer")
}

enum class AuthProviderMode(val label: String) {
    GOOGLE_CLOUD("Google Cloud Synced"),
    LOCAL_PROFILE("Local Isolated Vault"),
    DEMO_CITIZEN("Demo Citizen Mode")
}

data class UserAccountProfile(
    val userId: String,
    val fullName: String,
    val email: String,
    val homeDistrict: String = "Pathanamthitta, Kerala",
    val role: AccountRole = AccountRole.CITIZEN,
    val academicTrack: String = "B.Tech Computer Science / Kerala PSC",
    val abhaId: String = "",
    val monthlyBudgetInr: Int = 15000,
    val authMode: AuthProviderMode = AuthProviderMode.LOCAL_PROFILE
)

// --- K-SMART & Public Services ---
data class KSmartCertificateRequest(
    val id: String,
    val serviceType: String,
    val applicantName: String,
    val wardOrDistrict: String,
    val details: String,
    val status: String,
    val createdAt: String
)

data class MassPetition(
    val id: String,
    val title: String,
    val ward: String,
    val category: String,
    val description: String,
    val coSignCount: Int,
    val targetQuorum: Int,
    val signedByCurrentUser: Boolean = false
)

data class DigiLockerChecklistItem(
    val id: String,
    val title: String,
    val issuer: String,
    val ready: Boolean
)

// --- Pan-India (28 States + 8 UTs) & Global Travel ---
enum class TravelScope(val label: String) {
    KERALA("Kerala 3D"),
    PAN_INDIA("28 States & 8 UTs"),
    GLOBAL("Global Flights")
}

data class TravelDestinationSpot(
    val code: String,
    val name: String,
    val regionLabel: String,
    val scope: TravelScope,
    val wikiQuery: String,
    val highlights: List<String>,
    val avgFlightFareInr: Int,
    val avgTrainOrBusFareInr: Int,
    val nearestHub: String
)

data class SpotPhotoItem(
    val title: String,
    val imageUrl: String,
    val description: String,
    val mapQuery: String
)

// --- Healthcare & Wellness Hub ---
data class HospitalFacility(
    val id: String,
    val name: String,
    val district: String,
    val type: String, // "Govt" or "Private"
    val opFeeInr: Int,
    val specialties: List<String>,
    val opHours: String,
    val phone: String,
    val wikiQuery: String,
    val mapQuery: String,
    val kaspEmpaneled: Boolean = true
)

data class DoctorProfile(
    val id: String,
    val name: String,
    val qualification: String,
    val specialty: String,
    val hospitalId: String,
    val hospitalName: String,
    val isGovt: Boolean,
    val feeInr: Int,
    val nextAvailableSlots: List<String>,
    val rating: String
)

data class HospitalAppointment(
    val slipId: String,
    val hospitalName: String,
    val doctorName: String,
    val specialty: String,
    val isGovt: Boolean,
    val dateLabel: String,
    val timeSlot: String,
    val patientName: String,
    val patientAge: Int,
    val abhaId: String,
    val feePaidInr: Int,
    val utrRef: String,
    val status: String,
    val createdAt: String
)

data class SymptomPreTriageResult(
    val urgencyBand: String,
    val recommendedSpecialty: String,
    val summary: String,
    val immediateSteps: List<String>,
    val eSanjeevaniAdvice: String
)

data class BloodBankStock(
    val bankName: String,
    val district: String,
    val phone: String,
    val unitsByGroup: Map<String, Int>,
    val pharmacy24x7: String
)

// --- Education & Jobs ---
data class StudyPlanTask(
    val id: String,
    val dayLabel: String,
    val timeBlock: String,
    val topic: String,
    val completed: Boolean = false
)

data class StudyPlanRecord(
    val id: String,
    val examTitle: String,
    val dailyHours: Int,
    val summary: String,
    val tasks: List<StudyPlanTask>,
    val createdAt: String
)

data class UniversityProgram(
    val id: String,
    val institution: String,
    val programName: String,
    val location: String,
    val deadline: String,
    val feeInr: Int
)

data class AdmissionApplication(
    val id: String,
    val institution: String,
    val programName: String,
    val applicantName: String,
    val sopText: String,
    val status: String,
    val createdAt: String
)

data class JobListing(
    val id: String,
    val title: String,
    val organization: String,
    val category: String, // "Kerala PSC", "DWMS / KKEM", "Technopark / Infopark", "Student Gigs"
    val location: String,
    val compensation: String,
    val skills: List<String>
)

data class JobApplicationRecord(
    val id: String,
    val jobId: String,
    val jobTitle: String,
    val organization: String,
    val applicantName: String,
    val status: String,
    val createdAt: String
)

// --- Lifestyle, Weekend AI, Event Food-to-Spot & Expenses ---
data class FoodSpot(
    val id: String,
    val name: String,
    val city: String,
    val cuisine: String,
    val signatureDish: String,
    val priceForTwo: String,
    val rating: String,
    val wikiQuery: String,
    val mapQuery: String
)

data class WeekendSlot(
    val day: String,
    val time: String,
    val activity: String,
    val locationQuery: String,
    val estimatedCostInr: Int
)

data class WeekendPlanRecord(
    val id: String,
    val destination: String,
    val mood: String,
    val totalBudgetInr: Int,
    val headline: String,
    val slots: List<WeekendSlot>,
    val createdAt: String
)

data class EventFoodPlatter(
    val id: String,
    val name: String,
    val servesLabel: String,
    val priceInr: Int,
    val itemsSummary: String
)

enum class FoodOrderStatus(val label: String, val step: Int) {
    PREPARING("Preparing", 0),
    EN_ROUTE("En Route", 1),
    DELIVERED("Delivered", 2)
}

data class EventFoodOrder(
    val orderId: String,
    val eventTitle: String,
    val platterName: String,
    val quantity: Int,
    val spotLocation: String,
    val amountPaidInr: Int,
    val utrRef: String,
    val status: FoodOrderStatus,
    val createdAt: String
)

data class ExpenseEntry(
    val id: String,
    val title: String,
    val category: String, // "Travel", "Healthcare", "Food & Events", "Civic & Utilities", "Personal"
    val amountInr: Int,
    val paymentRef: String,
    val createdAt: String
)

object SpatialCatalog {

    val keralaDistrictNames = listOf(
        "Pathanamthitta, Kerala",
        "Thiruvananthapuram, Kerala",
        "Kollam, Kerala",
        "Alappuzha, Kerala",
        "Kottayam, Kerala",
        "Idukki, Kerala",
        "Ernakulam, Kerala",
        "Thrissur, Kerala",
        "Palakkad, Kerala",
        "Malappuram, Kerala",
        "Kozhikode, Kerala",
        "Wayanad, Kerala",
        "Kannur, Kerala",
        "Kasaragod, Kerala"
    )

    // Complete 28 Indian States + 8 Union Territories
    val allIndiaStatesAndUts: List<TravelDestinationSpot> = listOf(
        TravelDestinationSpot("KL", "Kerala", "State · South India", TravelScope.PAN_INDIA, "Munnar", listOf("Munnar Tea Hills", "Alappuzha Backwaters", "Gavi Eco-Tourism"), 3200, 540, "COK / TRV"),
        TravelDestinationSpot("AP", "Andhra Pradesh", "State · South India", TravelScope.PAN_INDIA, "Visakhapatnam", listOf("Araku Valley", "Tirupati Balaji", "RK Beach Vizag"), 5400, 980, "VTZ / TIR"),
        TravelDestinationSpot("AR", "Arunachal Pradesh", "State · Northeast", TravelScope.PAN_INDIA, "Tawang Monastery", listOf("Tawang Monastery", "Ziro Valley", "Sela Pass"), 8900, 1850, "IXB / GAU"),
        TravelDestinationSpot("AS", "Assam", "State · Northeast", TravelScope.PAN_INDIA, "Kaziranga National Park", listOf("Kaziranga Park", "Majuli Island", "Kamakhya Temple"), 7800, 1620, "GAU"),
        TravelDestinationSpot("BR", "Bihar", "State · East India", TravelScope.PAN_INDIA, "Mahabodhi Temple", listOf("Bodh Gaya", "Nalanda Ruins", "Rajgir Hills"), 6900, 1450, "PAT"),
        TravelDestinationSpot("CG", "Chhattisgarh", "State · Central India", TravelScope.PAN_INDIA, "Chitrakote Falls", listOf("Chitrakote Falls", "Barnawapara", "Sirpur Heritage"), 6100, 1290, "RPR"),
        TravelDestinationSpot("GA", "Goa", "State · West Coast", TravelScope.PAN_INDIA, "Goa", listOf("Baga & Palolem Beaches", "Fort Aguada", "Old Goa Churches"), 4200, 760, "GOI / GOX"),
        TravelDestinationSpot("GJ", "Gujarat", "State · West India", TravelScope.PAN_INDIA, "Rann of Kutch", listOf("White Rann of Kutch", "Gir National Park", "Statue of Unity"), 5900, 1340, "AMD"),
        TravelDestinationSpot("HR", "Haryana", "State · North India", TravelScope.PAN_INDIA, "Kurukshetra", listOf("Kurukshetra", "Sultanpur Bird Sanctuary", "Pinjore Gardens"), 6400, 1490, "DEL"),
        TravelDestinationSpot("HP", "Himachal Pradesh", "State · Himalayas", TravelScope.PAN_INDIA, "Manali, Himachal Pradesh", listOf("Manali & Solang", "Shimla Ridge", "Spiti Valley"), 7900, 1780, "IXC / KUU"),
        TravelDestinationSpot("JH", "Jharkhand", "State · East India", TravelScope.PAN_INDIA, "Hundru Falls", listOf("Hundru Falls", "Netarhat", "Deoghar"), 6600, 1380, "IXR"),
        TravelDestinationSpot("KA", "Karnataka", "State · South India", TravelScope.PAN_INDIA, "Hampi", listOf("Coorg Coffee Estates", "Hampi Heritage", "Mysuru Palace"), 3400, 650, "BLR / MYQ"),
        TravelDestinationSpot("MP", "Madhya Pradesh", "State · Central India", TravelScope.PAN_INDIA, "Khajuraho Group of Monuments", listOf("Khajuraho Temples", "Kanha Tiger Reserve", "Sanchi Stupa"), 6200, 1280, "BHO / IDR"),
        TravelDestinationSpot("MH", "Maharashtra", "State · West India", TravelScope.PAN_INDIA, "Gateway of India", listOf("Mumbai Marine Drive", "Ajanta & Ellora", "Lonavala"), 4600, 990, "BOM / PNQ"),
        TravelDestinationSpot("MN", "Manipur", "State · Northeast", TravelScope.PAN_INDIA, "Loktak Lake", listOf("Loktak Floating Lake", "Kangla Fort", "Dzukou"), 8400, 1790, "IMF"),
        TravelDestinationSpot("ML", "Meghalaya", "State · Northeast", TravelScope.PAN_INDIA, "Cherrapunji", listOf("Living Root Bridges", "Shillong Peak", "Dawki River"), 8100, 1720, "SHL / GAU"),
        TravelDestinationSpot("MZ", "Mizoram", "State · Northeast", TravelScope.PAN_INDIA, "Aizawl", listOf("Aizawl Hills", "Reiek Tlang", "Vantawng Falls"), 8600, 1840, "AJL"),
        TravelDestinationSpot("NL", "Nagaland", "State · Northeast", TravelScope.PAN_INDIA, "Kohima", listOf("Dzukou Valley", "Kisama Heritage Village", "Kohima"), 8500, 1810, "DMU"),
        TravelDestinationSpot("OD", "Odisha", "State · East Coast", TravelScope.PAN_INDIA, "Konark Sun Temple", listOf("Konark Sun Temple", "Puri Beach", "Chilika Lake"), 5800, 1190, "BBI"),
        TravelDestinationSpot("PB", "Punjab", "State · North India", TravelScope.PAN_INDIA, "Golden Temple", listOf("Golden Temple Amritsar", "Wagah Border", "Anandpur Sahib"), 6900, 1580, "ATQ"),
        TravelDestinationSpot("RJ", "Rajasthan", "State · North-West", TravelScope.PAN_INDIA, "Hawa Mahal", listOf("Jaipur Pink City", "Udaipur Lakes", "Jaisalmer Thar"), 6100, 1420, "JAI / UDR"),
        TravelDestinationSpot("SK", "Sikkim", "State · Himalayas", TravelScope.PAN_INDIA, "Gangtok", listOf("Tsomgo Lake", "Nathula Pass", "Pelling Kanchenjunga"), 8200, 1740, "IXB"),
        TravelDestinationSpot("TN", "Tamil Nadu", "State · South India", TravelScope.PAN_INDIA, "Meenakshi Temple", listOf("Ooty & Kodaikanal", "Madurai Meenakshi", "Mahabalipuram"), 3100, 490, "MAA / CJB"),
        TravelDestinationSpot("TS", "Telangana", "State · South India", TravelScope.PAN_INDIA, "Charminar", listOf("Charminar & Golconda", "Ramoji Film City", "Hussain Sagar"), 4400, 890, "HYD"),
        TravelDestinationSpot("TR", "Tripura", "State · Northeast", TravelScope.PAN_INDIA, "Ujjayanta Palace", listOf("Ujjayanta Palace", "Neermahal", "Unakoti"), 8300, 1760, "IXA"),
        TravelDestinationSpot("UP", "Uttar Pradesh", "State · North India", TravelScope.PAN_INDIA, "Taj Mahal", listOf("Taj Mahal Agra", "Varanasi Ghats", "Ayodhya"), 6500, 1460, "LKO / VNS"),
        TravelDestinationSpot("UK", "Uttarakhand", "State · Himalayas", TravelScope.PAN_INDIA, "Rishikesh", listOf("Rishikesh & Haridwar", "Nainital Lake", "Valley of Flowers"), 7200, 1610, "DED"),
        TravelDestinationSpot("WB", "West Bengal", "State · East India", TravelScope.PAN_INDIA, "Darjeeling", listOf("Darjeeling Toy Train", "Victoria Memorial", "Sundarbans"), 6300, 1390, "CCU"),
        // 8 Union Territories
        TravelDestinationSpot("AN", "Andaman & Nicobar Islands", "UT · Bay of Bengal", TravelScope.PAN_INDIA, "Radhanagar Beach", listOf("Radhanagar Beach", "Cellular Jail", "Havelock Scuba"), 7400, 2900, "IXZ"),
        TravelDestinationSpot("CH", "Chandigarh", "UT · North India", TravelScope.PAN_INDIA, "Rock Garden of Chandigarh", listOf("Rock Garden", "Sukhna Lake", "Rose Garden"), 6600, 1520, "IXC"),
        TravelDestinationSpot("DN", "Dadra & Nagar Haveli and Daman & Diu", "UT · West Coast", TravelScope.PAN_INDIA, "Diu Fort", listOf("Diu Fort", "Nagoa Beach", "Silvassa Vanganga"), 5800, 1290, "DIU / BOM"),
        TravelDestinationSpot("DL", "Delhi (NCT)", "UT · National Capital", TravelScope.PAN_INDIA, "India Gate", listOf("India Gate", "Qutub Minar", "Red Fort & Chandni Chowk"), 6100, 1490, "DEL"),
        TravelDestinationSpot("JK", "Jammu & Kashmir", "UT · Himalayas", TravelScope.PAN_INDIA, "Dal Lake", listOf("Dal Lake Srinagar", "Gulmarg Gondola", "Pahalgam"), 8400, 1890, "SXR"),
        TravelDestinationSpot("LA", "Ladakh", "UT · Trans-Himalayas", TravelScope.PAN_INDIA, "Pangong Tso", listOf("Pangong Tso Lake", "Nubra Valley", "Leh Palace"), 9600, 2200, "IXL"),
        TravelDestinationSpot("LD", "Lakshadweep", "UT · Arabian Sea", TravelScope.PAN_INDIA, "Lakshadweep", listOf("Agatti Lagoon", "Bangaram Coral Reef", "Kavaratti"), 6800, 2400, "AGX / COK"),
        TravelDestinationSpot("PY", "Puducherry", "UT · Coromandel Coast", TravelScope.PAN_INDIA, "Pondicherry", listOf("White Town Promenade", "Auroville Matrimandir", "Paradise Beach"), 3900, 680, "PNY / MAA")
    )

    val globalDestinations: List<TravelDestinationSpot> = listOf(
        TravelDestinationSpot("DXB", "Dubai, UAE", "Middle East · Direct from COK/TRV", TravelScope.GLOBAL, "Burj Khalifa", listOf("Burj Khalifa", "Museum of the Future", "Desert Safari"), 18400, 18400, "DXB"),
        TravelDestinationSpot("DOH", "Doha, Qatar", "Middle East · Qatar Airways Hub", TravelScope.GLOBAL, "Museum of Islamic Art, Doha", listOf("Souq Waqif", "Museum of Islamic Art", "The Pearl"), 19800, 19800, "DOH"),
        TravelDestinationSpot("SIN", "Singapore", "Southeast Asia · Direct from COK", TravelScope.GLOBAL, "Marina Bay Sands", listOf("Jewel Changi", "Marina Bay Sands", "Gardens by the Bay"), 21500, 21500, "SIN"),
        TravelDestinationSpot("LON", "London, UK", "Europe · Air India / Emirates", TravelScope.GLOBAL, "Tower Bridge", listOf("Tower Bridge", "British Museum", "Westminster"), 54200, 54200, "LHR"),
        TravelDestinationSpot("TYO", "Tokyo, Japan", "East Asia · Global Hub", TravelScope.GLOBAL, "Shibuya Crossing", listOf("Shibuya Crossing", "Senso-ji Asakusa", "Mount Fuji Day Trip"), 48900, 48900, "HND / NRT"),
        TravelDestinationSpot("DPS", "Bali, Indonesia", "Southeast Asia · Leisure", TravelScope.GLOBAL, "Tanah Lot", listOf("Ubud Rice Terraces", "Tanah Lot", "Uluwatu Cliff"), 26400, 26400, "DPS"),
        TravelDestinationSpot("PAR", "Paris, France", "Europe · Global Hub", TravelScope.GLOBAL, "Eiffel Tower", listOf("Eiffel Tower", "Louvre Museum", "Seine River Cruise"), 56800, 56800, "CDG"),
        TravelDestinationSpot("NYC", "New York, USA", "North America · Global Hub", TravelScope.GLOBAL, "Statue of Liberty", listOf("Central Park", "Statue of Liberty", "Times Square"), 74500, 74500, "JFK")
    )

    // Real 12 Kerala Hospitals specified in brief
    val keralaHospitals: List<HospitalFacility> = listOf(
        HospitalFacility("gh_pta", "General Hospital Pathanamthitta", "Pathanamthitta", "Govt", 0, listOf("General Medicine", "Emergency", "Pediatrics", "Orthopedics", "OB-GYN"), "08:00 AM – 01:00 PM (24x7 Casualty)", "0468-2222364", "Pathanamthitta", "General Hospital Pathanamthitta Kerala"),
        HospitalFacility("dh_koz", "District Hospital Kozhencherry", "Pathanamthitta", "Govt", 0, listOf("General Medicine", "Cardiology", "Pediatrics", "Emergency", "Dermatology"), "08:00 AM – 01:00 PM (24x7 Casualty)", "0468-2214311", "Kozhencherry", "District Hospital Kozhencherry Kerala"),
        HospitalFacility("gmc_konni", "Govt Medical College Konni", "Pathanamthitta", "Govt", 0, listOf("General Medicine", "Orthopedics", "Emergency", "Neurology", "OB-GYN"), "08:30 AM – 01:30 PM (24x7 Trauma)", "0468-2244977", "Konni, Kerala", "Government Medical College Konni Kerala"),
        HospitalFacility("mgm_muthoot", "MGM Muthoot Hospitals", "Pathanamthitta", "Private", 450, listOf("Cardiology", "Neurology", "Orthopedics", "Emergency", "General Medicine"), "09:00 AM – 05:00 PM (24x7 ICU)", "0468-2314000", "Kozhencherry", "MGM Muthoot Hospitals Kozhencherry Pathanamthitta"),
        HospitalFacility("pushpagiri", "Pushpagiri Medical College", "Pathanamthitta", "Private", 500, listOf("Cardiology", "Neurology", "Oncology", "Pediatrics", "Orthopedics"), "08:30 AM – 04:30 PM (24x7 Emergency)", "0469-2700755", "Pushpagiri Institute of Medical Sciences and Research Centre", "Pushpagiri Medical College Hospital Thiruvalla"),
        HospitalFacility("believers", "Believers Church Medical College", "Pathanamthitta", "Private", 500, listOf("Cardiology", "Neurology", "OB-GYN", "General Medicine", "Emergency"), "08:30 AM – 05:00 PM (24x7 Trauma)", "0469-2742800", "Thiruvalla", "Believers Church Medical College Hospital Thiruvalla"),
        HospitalFacility("parumala", "St. Gregorios Hospital Parumala", "Pathanamthitta", "Private", 450, listOf("Oncology", "Cardiology", "Orthopedics", "Pediatrics", "Emergency"), "09:00 AM – 05:00 PM (24x7 Cancer & Cardiac)", "0479-2312266", "Parumala", "St. Gregorios Hospital Parumala Kerala"),
        HospitalFacility("gmc_tvm", "Govt Medical College TVM", "Thiruvananthapuram", "Govt", 0, listOf("General Medicine", "Cardiology", "Neurology", "Orthopedics", "Emergency"), "08:00 AM – 01:00 PM (24x7 Apex Trauma)", "0471-2528300", "Government Medical College, Thiruvananthapuram", "Government Medical College Thiruvananthapuram"),
        HospitalFacility("sctimst", "SCTIMST Trivandrum", "Thiruvananthapuram", "Govt", 0, listOf("Cardiology", "Neurology", "Emergency"), "08:00 AM – 02:00 PM (Referral Apex)", "0471-2443152", "Sree Chitra Tirunal Institute for Medical Sciences and Technology", "SCTIMST Thiruvananthapuram"),
        HospitalFacility("rcc_tvm", "Regional Cancer Centre (RCC)", "Thiruvananthapuram", "Govt", 0, listOf("Oncology", "General Medicine", "Pediatrics"), "08:00 AM – 01:30 PM (Mon-Sat)", "0471-2442541", "Regional Cancer Centre, Thiruvananthapuram", "Regional Cancer Centre Thiruvananthapuram"),
        HospitalFacility("kims_tvm", "KIMSHealth Trivandrum", "Thiruvananthapuram", "Private", 700, listOf("Cardiology", "Neurology", "Oncology", "Orthopedics", "OB-GYN"), "08:30 AM – 06:00 PM (24x7 ER)", "0471-2941400", "KIMS Health", "KIMSHealth Hospital Thiruvananthapuram"),
        HospitalFacility("aster_kochi", "Aster Medcity Kochi", "Ernakulam", "Private", 800, listOf("Cardiology", "Neurology", "Oncology", "Orthopedics", "Pediatrics", "Emergency"), "08:00 AM – 06:00 PM (24x7 Quaternary)", "0484-6699999", "Aster Medcity", "Aster Medcity Kochi Kerala")
    )

    val keralaDoctors: List<DoctorProfile> = listOf(
        DoctorProfile("doc_1", "Dr. Meera Nair", "MD, DM Cardiology", "Cardiology", "mgm_muthoot", "MGM Muthoot Hospitals", false, 500, listOf("09:30 AM", "11:00 AM", "03:30 PM"), "4.9"),
        DoctorProfile("doc_2", "Dr. Thomas Kurian", "MD Internal Medicine", "General Medicine", "gh_pta", "General Hospital Pathanamthitta", true, 0, listOf("08:30 AM", "10:00 AM", "11:30 AM"), "4.8"),
        DoctorProfile("doc_3", "Dr. Sreekumar V.", "MS Orthopedics", "Orthopedics", "gmc_konni", "Govt Medical College Konni", true, 0, listOf("09:00 AM", "10:30 AM", "12:00 PM"), "4.8"),
        DoctorProfile("doc_4", "Dr. Elizabeth Mathew", "MD Pediatrics", "Pediatrics", "pushpagiri", "Pushpagiri Medical College", false, 450, listOf("10:00 AM", "11:30 AM", "04:00 PM"), "4.9"),
        DoctorProfile("doc_5", "Dr. Rajesh Panicker", "DM Neurology", "Neurology", "sctimst", "SCTIMST Trivandrum", true, 0, listOf("09:00 AM", "11:00 AM"), "5.0"),
        DoctorProfile("doc_6", "Dr. Anitha Krishnan", "DM Medical Oncology", "Oncology", "rcc_tvm", "Regional Cancer Centre (RCC)", true, 0, listOf("08:30 AM", "10:30 AM"), "4.9"),
        DoctorProfile("doc_7", "Dr. George Varghese", "MD, DM Cardiology", "Cardiology", "believers", "Believers Church Medical College", false, 550, listOf("09:30 AM", "02:30 PM", "04:30 PM"), "4.9"),
        DoctorProfile("doc_8", "Dr. Deepa Menon", "MS OB-GYN", "OB-GYN", "parumala", "St. Gregorios Hospital Parumala", false, 450, listOf("10:00 AM", "12:00 PM", "03:00 PM"), "4.8"),
        DoctorProfile("doc_9", "Dr. Harishankar K.", "MCh Neurosurgery", "Neurology", "aster_kochi", "Aster Medcity Kochi", false, 800, listOf("11:00 AM", "03:00 PM", "05:00 PM"), "4.9"),
        DoctorProfile("doc_10", "Dr. Lakshmi Prasad", "MD Emergency Medicine", "Emergency", "kims_tvm", "KIMSHealth Trivandrum", false, 700, listOf("09:00 AM", "01:00 PM", "05:00 PM"), "4.9")
    )

    val bloodBanks: List<BloodBankStock> = listOf(
        BloodBankStock("General Hospital Blood Bank", "Pathanamthitta", "0468-2222364", mapOf("O+" to 14, "A+" to 9, "B+" to 11, "AB+" to 4, "O-" to 3, "A-" to 2), "Karunya Community Pharmacy 24x7 (St. Peter's Jn)"),
        BloodBankStock("Pushpagiri Blood Centre", "Thiruvalla", "0469-2700755", mapOf("O+" to 18, "A+" to 12, "B+" to 15, "AB+" to 6, "O-" to 5, "B-" to 3), "Pushpagiri 24x7 Medical Store"),
        BloodBankStock("IMA Blood Bank Kochi", "Ernakulam", "0484-2394595", mapOf("O+" to 26, "A+" to 19, "B+" to 21, "AB+" to 8, "O-" to 7, "AB-" to 2), "Aster & Ernakulam MedPlus 24x7")
    )

    val universityPrograms: List<UniversityProgram> = listOf(
        UniversityProgram("uni_cusat", "CUSAT Kochi", "B.Tech / M.Tech AI & Data Science", "Kochi, Kerala", "May 2026", 1200),
        UniversityProgram("uni_cet", "College of Engineering Trivandrum (CET)", "B.Tech Computer Science (KEAM)", "Thiruvananthapuram", "June 2026", 800),
        UniversityProgram("uni_nitc", "NIT Calicut", "M.Tech / PhD Cyber-Physical Systems", "Kozhikode, Kerala", "April 2026", 1500),
        UniversityProgram("uni_mgu", "Mahatma Gandhi University", "M.Sc. Applied Data Analytics", "Kottayam, Kerala", "May 2026", 750),
        UniversityProgram("uni_iimk", "IIM Kozhikode", "PGP Management & Digital Governance", "Kozhikode, Kerala", "July 2026", 2000)
    )

    val jobListings: List<JobListing> = listOf(
        JobListing("job_psc_1", "LSG Assistant Engineer (Civil / Electrical)", "Kerala PSC", "Kerala PSC", "Pathanamthitta / Statewide", "₹55,200 – ₹1,15,300/mo", listOf("B.Tech", "K-SMART", "Malayalam")),
        JobListing("job_psc_2", "Lower Division Clerk (LDC) Special Drive", "Kerala PSC", "Kerala PSC", "Pathanamthitta District", "₹26,500 – ₹60,700/mo", listOf("Plus Two", "Computer Basics")),
        JobListing("job_dwms_1", "Digital Transformation Associate", "Kerala Knowledge Economy Mission (DWMS)", "DWMS / KKEM", "Kottayam / Hybrid", "₹38,000/mo", listOf("Analytics", "Public Policy", "Excel")),
        JobListing("job_tech_1", "Android Kotlin & Compose Engineer", "Technopark Phase III IT Hub", "Technopark / Infopark", "Thiruvananthapuram", "₹9.5 – ₹15 LPA", listOf("Kotlin", "Jetpack Compose", "Firebase")),
        JobListing("job_tech_2", "Cloud & Generative AI Developer", "Infopark Kakkanad", "Technopark / Infopark", "Kochi", "₹11 – ₹18 LPA", listOf("Gemini API", "Python", "GCP")),
        JobListing("job_gig_1", "Weekend Campus Tech Mentor & UI Tester", "Kerala Startup Mission (KSUM)", "Student Gigs", "Remote / Thiruvalla", "₹1,200 / weekend", listOf("UI QA", "Android", "Communication"))
    )

    val foodSpots: List<FoodSpot> = listOf(
        FoodSpot("food_1", "Hotel Hills Park", "Pathanamthitta", "Kerala & Malabar", "Appam with Duck Roast & Kallappam", "₹450 for 2", "4.5", "Appam", "Hotel Hills Park Pathanamthitta Kerala"),
        FoodSpot("food_2", "Tharavadu Family Restaurant", "Thiruvalla", "Central Travancore", "Karimeen Pollichathu & Kappa Fish Curry", "₹600 for 2", "4.6", "Karimeen pollichathu", "Tharavadu Restaurant Thiruvalla Kerala"),
        FoodSpot("food_3", "Indian Coffee House", "Chengannur", "Heritage Cafe", "Beetroot Cutlet, Masala Dosa & Filter Coffee", "₹220 for 2", "4.4", "Indian Coffee House", "Indian Coffee House Chengannur Kerala"),
        FoodSpot("food_4", "Malabar Palace Diner", "Adoor", "Malabar Grill", "Nadan Parotta, Beef Fry & Sulaimani", "₹380 for 2", "4.5", "Parotta", "Adoor Kerala restaurants"),
        FoodSpot("food_5", "Kashi Art Cafe", "Kochi", "Artisan Cafe", "Cold Brew, Chocolate Cake & Pancakes", "₹750 for 2", "4.7", "Fort Kochi", "Kashi Art Cafe Fort Kochi Kerala"),
        FoodSpot("food_6", "Paragon Restaurant", "Kozhikode", "Legendary Malabar", "Kozhikode Chicken Biryani & Elaneer Pudding", "₹700 for 2", "4.8", "Kozhikode biryani", "Paragon Restaurant Kozhikode Kerala")
    )

    val eventFoodPlatters: List<EventFoodPlatter> = listOf(
        EventFoodPlatter("plt_1", "Malabar Dum Biryani Party Box", "Serves 8–10", 1499, "Chicken/Veg Dum Biryani, Raita, Pickle, Dates & Sulaimani Flask"),
        EventFoodPlatter("plt_2", "Turf Match Energy Combo", "Serves 12", 999, "12 Chicken/Paneer Shawarma Rolls, Fresh Lime Pitchers & Bananas"),
        EventFoodPlatter("plt_3", "Central Travancore Chai & Pazhampori Box", "Serves 10", 549, "20 Hot Pazhampori, Unniyappam, Banana Chips & Cardamom Tea Flask"),
        EventFoodPlatter("plt_4", "Family Sadya / Parotta Feast Pack", "Serves 6", 1199, "18 Nadan Parottas, Nadan Chicken/Paneer Roast, Appam & Payasam")
    )

    val initialPetitions: List<MassPetition> = listOf(
        MassPetition("pet_1", "Install Solar High-Mast LED Lights along TK Road Junction", "Pathanamthitta Ward 14", "KSEB / Streetlight", "Requesting 8 solar LED high-mast fixtures to eliminate night accident blind spots near St. Peter's Junction.", 42, 60),
        MassPetition("pet_2", "Desilt Storm Drains Before Monsoon on MC Road Thiruvalla", "Thiruvalla Municipality", "KWA / Drainage", "Joint resident petition for pre-monsoon culvert desilting and slab replacement along MC Road commercial stretch.", 78, 100),
        MassPetition("pet_3", "Dedicated Evening KSRTC Feeder Bus from Konni GMC to PTA", "Konni Block Panchayat", "KSRTC Mobility", "Students and outpatients request a 6:30 PM & 8:00 PM low-floor feeder service connecting Govt Medical College Konni.", 91, 100)
    )

    val initialDigiLockerItems: List<DigiLockerChecklistItem> = listOf(
        DigiLockerChecklistItem("dl_1", "Aadhaar eKYC & Mobile Link", "UIDAI DigiLocker", true),
        DigiLockerChecklistItem("dl_2", "Kerala Land Tax Receipt (Thandapper)", "Revenue Dept e-District", true),
        DigiLockerChecklistItem("dl_3", "Possession / Residency Certificate", "K-SMART LSG Portal", false),
        DigiLockerChecklistItem("dl_4", "Building Ownership & Tax Clearance", "Municipality / Panchayat", false),
        DigiLockerChecklistItem("dl_5", "ABHA 14-Digit Health Card", "National Health Authority", false)
    )
}
