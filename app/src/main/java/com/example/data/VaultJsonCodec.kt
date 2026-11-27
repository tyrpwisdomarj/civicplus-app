package com.example.data

import org.json.JSONArray
import org.json.JSONObject

object VaultJsonCodec {

    fun encodeKSmart(list: List<KSmartCertificateRequest>): String = JSONArray().apply {
        list.forEach {
            put(JSONObject().apply {
                put("id", it.id)
                put("serviceType", it.serviceType)
                put("applicantName", it.applicantName)
                put("wardOrDistrict", it.wardOrDistrict)
                put("details", it.details)
                put("status", it.status)
                put("createdAt", it.createdAt)
            })
        }
    }.toString()

    fun decodeKSmart(raw: String?): List<KSmartCertificateRequest> = safeArray(raw) { o ->
        KSmartCertificateRequest(
            id = o.optString("id"),
            serviceType = o.optString("serviceType"),
            applicantName = o.optString("applicantName"),
            wardOrDistrict = o.optString("wardOrDistrict"),
            details = o.optString("details"),
            status = o.optString("status", "Submitted"),
            createdAt = o.optString("createdAt")
        )
    }

    fun encodePetitions(list: List<MassPetition>): String = JSONArray().apply {
        list.forEach {
            put(JSONObject().apply {
                put("id", it.id)
                put("title", it.title)
                put("ward", it.ward)
                put("category", it.category)
                put("description", it.description)
                put("coSignCount", it.coSignCount)
                put("targetQuorum", it.targetQuorum)
                put("signedByCurrentUser", it.signedByCurrentUser)
            })
        }
    }.toString()

    fun decodePetitions(raw: String?): List<MassPetition> = safeArray(raw) { o ->
        MassPetition(
            id = o.optString("id"),
            title = o.optString("title"),
            ward = o.optString("ward"),
            category = o.optString("category"),
            description = o.optString("description"),
            coSignCount = o.optInt("coSignCount", 1),
            targetQuorum = o.optInt("targetQuorum", 50),
            signedByCurrentUser = o.optBoolean("signedByCurrentUser", false)
        )
    }

    fun encodeAppointments(list: List<HospitalAppointment>): String = JSONArray().apply {
        list.forEach {
            put(JSONObject().apply {
                put("slipId", it.slipId)
                put("hospitalName", it.hospitalName)
                put("doctorName", it.doctorName)
                put("specialty", it.specialty)
                put("isGovt", it.isGovt)
                put("dateLabel", it.dateLabel)
                put("timeSlot", it.timeSlot)
                put("patientName", it.patientName)
                put("patientAge", it.patientAge)
                put("abhaId", it.abhaId)
                put("feePaidInr", it.feePaidInr)
                put("utrRef", it.utrRef)
                put("status", it.status)
                put("createdAt", it.createdAt)
            })
        }
    }.toString()

    fun decodeAppointments(raw: String?): List<HospitalAppointment> = safeArray(raw) { o ->
        HospitalAppointment(
            slipId = o.optString("slipId"),
            hospitalName = o.optString("hospitalName"),
            doctorName = o.optString("doctorName"),
            specialty = o.optString("specialty"),
            isGovt = o.optBoolean("isGovt", true),
            dateLabel = o.optString("dateLabel"),
            timeSlot = o.optString("timeSlot"),
            patientName = o.optString("patientName"),
            patientAge = o.optInt("patientAge", 26),
            abhaId = o.optString("abhaId"),
            feePaidInr = o.optInt("feePaidInr", 0),
            utrRef = o.optString("utrRef"),
            status = o.optString("status", "Confirmed"),
            createdAt = o.optString("createdAt")
        )
    }

    fun encodeStudyPlans(list: List<StudyPlanRecord>): String = JSONArray().apply {
        list.forEach { plan ->
            put(JSONObject().apply {
                put("id", plan.id)
                put("examTitle", plan.examTitle)
                put("dailyHours", plan.dailyHours)
                put("summary", plan.summary)
                put("createdAt", plan.createdAt)
                put("tasks", JSONArray().apply {
                    plan.tasks.forEach { t ->
                        put(JSONObject().apply {
                            put("id", t.id)
                            put("dayLabel", t.dayLabel)
                            put("timeBlock", t.timeBlock)
                            put("topic", t.topic)
                            put("completed", t.completed)
                        })
                    }
                })
            })
        }
    }.toString()

    fun decodeStudyPlans(raw: String?): List<StudyPlanRecord> = safeArray(raw) { o ->
        val tArr = o.optJSONArray("tasks")
        val tasks = if (tArr != null) {
            (0 until tArr.length()).mapNotNull { idx ->
                val t = tArr.optJSONObject(idx) ?: return@mapNotNull null
                StudyPlanTask(
                    id = t.optString("id"),
                    dayLabel = t.optString("dayLabel"),
                    timeBlock = t.optString("timeBlock"),
                    topic = t.optString("topic"),
                    completed = t.optBoolean("completed", false)
                )
            }
        } else emptyList()
        StudyPlanRecord(
            id = o.optString("id"),
            examTitle = o.optString("examTitle"),
            dailyHours = o.optInt("dailyHours", 4),
            summary = o.optString("summary"),
            tasks = tasks,
            createdAt = o.optString("createdAt")
        )
    }

    fun encodeAdmissions(list: List<AdmissionApplication>): String = JSONArray().apply {
        list.forEach {
            put(JSONObject().apply {
                put("id", it.id)
                put("institution", it.institution)
                put("programName", it.programName)
                put("applicantName", it.applicantName)
                put("sopText", it.sopText)
                put("status", it.status)
                put("createdAt", it.createdAt)
            })
        }
    }.toString()

    fun decodeAdmissions(raw: String?): List<AdmissionApplication> = safeArray(raw) { o ->
        AdmissionApplication(
            id = o.optString("id"),
            institution = o.optString("institution"),
            programName = o.optString("programName"),
            applicantName = o.optString("applicantName"),
            sopText = o.optString("sopText"),
            status = o.optString("status", "Submitted"),
            createdAt = o.optString("createdAt")
        )
    }

    fun encodeJobApps(list: List<JobApplicationRecord>): String = JSONArray().apply {
        list.forEach {
            put(JSONObject().apply {
                put("id", it.id)
                put("jobId", it.jobId)
                put("jobTitle", it.jobTitle)
                put("organization", it.organization)
                put("applicantName", it.applicantName)
                put("status", it.status)
                put("createdAt", it.createdAt)
            })
        }
    }.toString()

    fun decodeJobApps(raw: String?): List<JobApplicationRecord> = safeArray(raw) { o ->
        JobApplicationRecord(
            id = o.optString("id"),
            jobId = o.optString("jobId"),
            jobTitle = o.optString("jobTitle"),
            organization = o.optString("organization"),
            applicantName = o.optString("applicantName"),
            status = o.optString("status", "Applied"),
            createdAt = o.optString("createdAt")
        )
    }

    fun encodeWeekendPlans(list: List<WeekendPlanRecord>): String = JSONArray().apply {
        list.forEach { plan ->
            put(JSONObject().apply {
                put("id", plan.id)
                put("destination", plan.destination)
                put("mood", plan.mood)
                put("totalBudgetInr", plan.totalBudgetInr)
                put("headline", plan.headline)
                put("createdAt", plan.createdAt)
                put("slots", JSONArray().apply {
                    plan.slots.forEach { s ->
                        put(JSONObject().apply {
                            put("day", s.day)
                            put("time", s.time)
                            put("activity", s.activity)
                            put("locationQuery", s.locationQuery)
                            put("estimatedCostInr", s.estimatedCostInr)
                        })
                    }
                })
            })
        }
    }.toString()

    fun decodeWeekendPlans(raw: String?): List<WeekendPlanRecord> = safeArray(raw) { o ->
        val sArr = o.optJSONArray("slots")
        val slots = if (sArr != null) {
            (0 until sArr.length()).mapNotNull { idx ->
                val s = sArr.optJSONObject(idx) ?: return@mapNotNull null
                WeekendSlot(
                    day = s.optString("day"),
                    time = s.optString("time"),
                    activity = s.optString("activity"),
                    locationQuery = s.optString("locationQuery"),
                    estimatedCostInr = s.optInt("estimatedCostInr", 0)
                )
            }
        } else emptyList()
        WeekendPlanRecord(
            id = o.optString("id"),
            destination = o.optString("destination"),
            mood = o.optString("mood"),
            totalBudgetInr = o.optInt("totalBudgetInr", 0),
            headline = o.optString("headline"),
            slots = slots,
            createdAt = o.optString("createdAt")
        )
    }

    fun encodeFoodOrders(list: List<EventFoodOrder>): String = JSONArray().apply {
        list.forEach {
            put(JSONObject().apply {
                put("orderId", it.orderId)
                put("eventTitle", it.eventTitle)
                put("platterName", it.platterName)
                put("quantity", it.quantity)
                put("spotLocation", it.spotLocation)
                put("amountPaidInr", it.amountPaidInr)
                put("utrRef", it.utrRef)
                put("status", it.status.name)
                put("createdAt", it.createdAt)
            })
        }
    }.toString()

    fun decodeFoodOrders(raw: String?): List<EventFoodOrder> = safeArray(raw) { o ->
        EventFoodOrder(
            orderId = o.optString("orderId"),
            eventTitle = o.optString("eventTitle"),
            platterName = o.optString("platterName"),
            quantity = o.optInt("quantity", 1),
            spotLocation = o.optString("spotLocation"),
            amountPaidInr = o.optInt("amountPaidInr", 0),
            utrRef = o.optString("utrRef"),
            status = FoodOrderStatus.entries.firstOrNull { it.name == o.optString("status") } ?: FoodOrderStatus.PREPARING,
            createdAt = o.optString("createdAt")
        )
    }

    fun encodeExpenses(list: List<ExpenseEntry>): String = JSONArray().apply {
        list.forEach {
            put(JSONObject().apply {
                put("id", it.id)
                put("title", it.title)
                put("category", it.category)
                put("amountInr", it.amountInr)
                put("paymentRef", it.paymentRef)
                put("createdAt", it.createdAt)
            })
        }
    }.toString()

    fun decodeExpenses(raw: String?): List<ExpenseEntry> = safeArray(raw) { o ->
        ExpenseEntry(
            id = o.optString("id"),
            title = o.optString("title"),
            category = o.optString("category", "Personal"),
            amountInr = o.optInt("amountInr", 0),
            paymentRef = o.optString("paymentRef"),
            createdAt = o.optString("createdAt")
        )
    }

    fun encodeChat(list: List<ChatMessage>): String = JSONArray().apply {
        list.takeLast(40).forEach {
            put(JSONObject().apply {
                put("id", it.id)
                put("isUser", it.isUser)
                put("text", it.text)
                put("timestamp", it.timestamp)
                put("actionRoute", it.actionScreen?.routeId.orEmpty())
                put("actionLabel", it.actionLabel)
                put("attachedPhotoLabel", it.attachedPhotoLabel)
            })
        }
    }.toString()

    fun decodeChat(raw: String?): List<ChatMessage> = safeArray(raw) { o ->
        val route = o.optString("actionRoute")
        ChatMessage(
            id = o.optString("id"),
            isUser = o.optBoolean("isUser", false),
            text = o.optString("text"),
            timestamp = o.optString("timestamp"),
            isStreaming = false,
            actionScreen = AppScreen.entries.firstOrNull { it.routeId == route },
            actionLabel = o.optString("actionLabel"),
            attachedPhotoLabel = o.optString("attachedPhotoLabel")
        )
    }

    private inline fun <T> safeArray(raw: String?, mapper: (JSONObject) -> T): List<T> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                arr.optJSONObject(idx)?.let(mapper)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
