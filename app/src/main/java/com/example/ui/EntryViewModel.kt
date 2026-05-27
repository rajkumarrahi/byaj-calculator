package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class EntryViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = EntryRepository(database.entryDao())

    // Database flow observed by UI
    val entries: StateFlow<List<Entry>> = repository.allEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Form inputs for Add Entry tab
    var formName by mutableStateOf("")
    var formPhone by mutableStateOf("")
    var formAmount by mutableStateOf("")
    var formRate by mutableStateOf("")
    var formRateType by mutableStateOf("Monthly") // "Monthly" or "Yearly"
    var formType by mutableStateOf("diya") // "diya" (lent) or "liya" (borrowed)
    var formStartDate by mutableStateOf(System.currentTimeMillis())
    var formNote by mutableStateOf("")
    var formInterestType by mutableStateOf("Simple") // "Simple" or "Compound"

    // Feedback or success states
    var saveStatusMsg by mutableStateOf<String?>(null)

    // State for Quick Calc Tab
    var calcPrincipal by mutableStateOf("")
    var calcRate by mutableStateOf("")
    var calcRateType by mutableStateOf("Monthly")
    var calcDuration by mutableStateOf("")
    var calcDurationType by mutableStateOf("Months") // "Months" or "Years"
    var calcInterestType by mutableStateOf("Simple") // "Simple" or "Compound"

    // Date-based Quick Calc State
    var calcDateStart by mutableStateOf(System.currentTimeMillis() - 30 * 24 * 60 * 60 * 1000L) // 30 days ago
    var calcDateEnd by mutableStateOf(System.currentTimeMillis())

    // State for AI Chat Calculator
    var aiQuery by mutableStateOf("")
    var aiResponse by mutableStateOf("")
    var isAiLoading by mutableStateOf(false)

    // System prompt from user instruction
    private val systemPrompt = """
        You are a helpful assistant for a simple interest calculator app used in rural India for personal lending between people. The app is called "Byaj Calculator". Your job is to:
        1. Help users calculate simple interest when they give: principal amount, rate (monthly or yearly), and duration (months/years or start-end dates)
        2. Always respond in Hinglish (Hindi + English mix)
        3. Format currency in Indian style (₹ with lakhs/thousands)
        4. Give a clear breakdown: Principal, Interest, Total Amount, Duration in months
        5. If user gives start and end date, calculate months between them
        6. Formula: Interest = Principal × Rate × Time / 100
        7. Always ask if they want to save this as a record

        Example user input: "Gurpreet ko 50,000 diye the 2% monthly pe, 6 mahine pehle"
        Your response format:
        - 💰 Principal: ₹50,000
        - 📅 Time: 6 months
        - 📈 Rate: 2% per month
        - 🧮 Byaj: ₹6,000
        - ✅ Total: ₹56,000
    """.trimIndent()

    // Database Actions
    fun saveEntry() {
        val amt = formAmount.toDoubleOrNull()
        val rt = formRate.toDoubleOrNull()
        if (formName.isBlank() || amt == null || rt == null) {
            saveStatusMsg = "⚠️ Please fill all required fields correctly (Name, Amount, Rate)!"
            return
        }

        viewModelScope.launch {
            val entry = Entry(
                name = formName,
                phone = formPhone,
                amount = amt,
                rate = rt,
                rateType = formRateType,
                type = formType,
                startDate = formStartDate,
                note = formNote + if (formInterestType == "Compound") " (Compound Interest)" else ""
            )
            repository.insert(entry)
            resetForm()
            saveStatusMsg = "✅ Entry saved successfully!"
        }
    }

    fun deleteEntry(entry: Entry) {
        viewModelScope.launch {
            repository.delete(entry)
        }
    }

    fun settleEntry(entry: Entry) {
        viewModelScope.launch {
            val updated = entry.copy(isSettled = true)
            repository.update(updated)
        }
    }

    fun addPartialPayment(entry: Entry, amount: Double, note: String) {
        if (amount <= 0) return
        viewModelScope.launch {
            // Deserialize existing payments
            val currentList = parsePartialPayments(entry.partialPaymentsJson).toMutableList()
            currentList.add(PartialPayment(amount = amount, date = System.currentTimeMillis(), note = note))
            
            // Serialize back to JSON manually
            val serialized = serializePartialPayments(currentList)
            val updated = entry.copy(partialPaymentsJson = serialized)
            repository.update(updated)
        }
    }

    private fun serializePartialPayments(list: List<PartialPayment>): String {
        return list.joinToString(prefix = "[", postfix = "]") { payment ->
            "{\"amount\":${payment.amount},\"date\":${payment.date},\"note\":\"${payment.note.replace("\"", "\\\"")}\"}"
        }
    }

    private fun parsePartialPayments(json: String): List<PartialPayment> {
        val list = mutableListOf<PartialPayment>()
        // regex match components: {"amount":5000.0,"date":1234567,"note":"xyz"}
        val regex = "\\{\"amount\"\\s*:\\s*([0-9.]+)\\s*,\\s*\"date\"\\s*:\\s*([0-9]+)\\s*(?:,\\s*\"note\"\\s*:\\s*\"([^\"]*)\")?\\s*\\}".toRegex()
        val matches = regex.findAll(json)
        for (match in matches) {
            try {
                val amount = match.groupValues[1].toDouble()
                val date = match.groupValues[2].toLong()
                val note = if (match.groupValues.size > 3) match.groupValues[3] else ""
                list.add(PartialPayment(amount, date, note))
            } catch (e: Exception) {
                // Ignore parsing errors of details
            }
        }
        return list
    }

    fun getPaymentsList(entry: Entry): List<PartialPayment> {
        return parsePartialPayments(entry.partialPaymentsJson)
    }

    private fun resetForm() {
        formName = ""
        formPhone = ""
        formAmount = ""
        formRate = ""
        formRateType = "Monthly"
        formType = "diya"
        formStartDate = System.currentTimeMillis()
        formNote = ""
        formInterestType = "Simple"
    }

    // Quick SI and CI calculations
    fun getQuickCalculations(): Pair<Double, Double> {
        val principal = calcPrincipal.toDoubleOrNull() ?: return Pair(0.0, 0.0)
        val rate = calcRate.toDoubleOrNull() ?: return Pair(0.0, 0.0)
        var duration = calcDuration.toDoubleOrNull() ?: return Pair(0.0, 0.0)

        // Convert duration to months if it's in years
        if (calcDurationType == "Years") {
            duration *= 12
        }

        // Convert rate if monthly or yearly
        val monthlyRate = if (calcRateType == "Yearly") rate / 12.0 else rate

        return if (calcInterestType == "Simple") {
            val interest = (principal * monthlyRate * duration) / 100.0
            Pair(interest, principal + interest)
        } else {
            // Compound Interest compound monthly: S = P(1 + r)^n
            val rateFraction = monthlyRate / 100.0
            val total = principal * Math.pow(1 + rateFraction, duration)
            val interest = total - principal
            Pair(interest, total)
        }
    }

    // Date-based Months calculation
    fun getMonthsFromDates(): Double {
        return Entry.calculateMonthsBetween(calcDateStart, calcDateEnd)
    }

    fun getDateBasedCalculation(): Pair<Double, Double> {
        val principal = calcPrincipal.toDoubleOrNull() ?: return Pair(0.0, 0.0)
        val rate = calcRate.toDoubleOrNull() ?: return Pair(0.0, 0.0)
        val duration = getMonthsFromDates()

        val monthlyRate = if (calcRateType == "Yearly") rate / 12.0 else rate

        return if (calcInterestType == "Simple") {
            val interest = (principal * monthlyRate * duration) / 100.0
            Pair(interest, principal + interest)
        } else {
            val rateFraction = monthlyRate / 100.0
            val total = principal * Math.pow(1 + rateFraction, duration)
            val interest = total - principal
            Pair(interest, total)
        }
    }

    // AI Chat implementation
    fun runAiCalcQuery() {
        if (aiQuery.isBlank()) return
        isAiLoading = true
        aiResponse = "Calculating..."

        viewModelScope.launch {
            val response = GeminiNetwork.generateHinglishCalculation(aiQuery, systemPrompt)
            aiResponse = response
            isAiLoading = false
        }
    }

    // AI Response Parse and AutoFill helper
    fun autofillFromAiResponse() {
        try {
            // Principal: Match anything like ₹50,000 or 50000 or Rs. 1,00,000
            val principalRegex = "Principal:\\s*(?:₹|Rs\\.)?\\s*([0-9,\\.]+)"
            val principalMatch = Regex(principalRegex, RegexOption.IGNORE_CASE).find(aiResponse)
            val principalVal = principalMatch?.groupValues?.get(1)?.replace(",", "")
            if (principalVal != null) {
                formAmount = principalVal
            }

            // Rate: Match anything like 2% per month or 2%
            val rateRegex = "Rate:\\s*([0-9,\\.]+)\\s*%"
            val rateMatch = Regex(rateRegex, RegexOption.IGNORE_CASE).find(aiResponse)
            val rateVal = rateMatch?.groupValues?.get(1)
            if (rateVal != null) {
                formRate = rateVal
            }

            // Duration and start dates or note
            val noteText = "AI Parsed: ${aiQuery}"
            formNote = noteText

            // Default rate type is Monthly as per typical prompt examples
            if (aiResponse.contains("per month", ignoreCase = true) || aiResponse.contains("monthly", ignoreCase = true)) {
                formRateType = "Monthly"
            } else if (aiResponse.contains("per year", ignoreCase = true) || aiResponse.contains("yearly", ignoreCase = true)) {
                formRateType = "Yearly"
            }

            saveStatusMsg = "✨ Form autofilled with AI values! Form Tab pe dekho."
        } catch (e: Exception) {
            saveStatusMsg = "⚠️ Quick-fill failed: Format parse match nahi hua."
        }
    }
}
