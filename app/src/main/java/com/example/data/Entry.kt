package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Calendar

@Entity(tableName = "entries")
data class Entry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val amount: Double,
    val rate: Double,
    val rateType: String, // "monthly" or "yearly"
    val type: String, // "diya" (lent) or "liya" (borrowed)
    val startDate: Long,
    val note: String,
    val isSettled: Boolean = false,
    val partialPaymentsJson: String = "[]" // JSON representation of List<PartialPayment>
) {
    // Utility functions to format values
    fun getFormattedAmount(): String {
        return formatIndianCurrency(amount)
    }

    fun getFormattedStartDate(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(startDate))
    }

    // Dynamic interest calculation from start date to a given date (default today)
    fun calculateInterest(toDate: Long = System.currentTimeMillis()): Double {
        if (isSettled) return 0.0
        
        // Calculate months between startDate and toDate
        val months = calculateMonthsBetween(startDate, toDate)
        
        // If rate is yearly, convert it to equivalent monthly rate or use time in years
        val ratePerMonth = if (rateType.lowercase() == "yearly") {
            rate / 12.0
        } else {
            rate
        }
        
        // Formula: Interest = Principal * Rate * Time / 100
        // Time is in months
        val remainingPrincipal = amount - getRemainingPartialPaymentsSum()
        val baseAmount = if (remainingPrincipal < 0) 0.0 else remainingPrincipal
        return (baseAmount * ratePerMonth * months) / 100.0
    }

    fun getTotalAmount(toDate: Long = System.currentTimeMillis()): Double {
        val remainingPrincipal = amount - getRemainingPartialPaymentsSum()
        val baseAmount = if (remainingPrincipal < 0) 0.0 else remainingPrincipal
        return baseAmount + calculateInterest(toDate)
    }

    fun getRemainingPartialPaymentsSum(): Double {
        // Simple regex-based parsing to avoid dependency on complex moshi/json errors during Room queries
        // Format of JSON: [{"amount":100.0,"date":1234567}]
        var sum = 0.0
        val regex = "\"amount\"\\s*:\\s*([0-9.]+)"
        val pattern = java.util.regex.Pattern.compile(regex)
        val matcher = pattern.matcher(partialPaymentsJson)
        while (matcher.find()) {
            try {
                sum += matcher.group(1)?.toDouble() ?: 0.0
            } catch (e: Exception) {
                // Ignore parsing issues
            }
        }
        return sum
    }

    companion object {
        fun formatIndianCurrency(number: Double): String {
            return try {
                val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
                format.maximumFractionDigits = 0
                val result = format.format(number)
                // Normalize currency symbol to ₹ for consistent display
                if (result.startsWith("INR") || result.startsWith("Rs.")) {
                    "₹" + result.substring(3).trim()
                } else if (!result.startsWith("₹")) {
                    "₹" + result.replace(Regex("[^0-9,.]"), "").trim()
                } else {
                    result
                }
            } catch (e: Exception) {
                "₹${String.format("%,.0f", number)}"
            }
        }

        fun calculateMonthsBetween(startDate: Long, endDate: Long): Double {
            if (startDate >= endDate) return 0.0
            
            val startCal = Calendar.getInstance().apply { timeInMillis = startDate }
            val endCal = Calendar.getInstance().apply { timeInMillis = endDate }
            
            val diffYear = endCal.get(Calendar.YEAR) - startCal.get(Calendar.YEAR)
            val diffMonth = endCal.get(Calendar.MONTH) - startCal.get(Calendar.MONTH)
            val diffDay = endCal.get(Calendar.DAY_OF_MONTH) - startCal.get(Calendar.DAY_OF_MONTH)
            
            // Total months including partial months
            var totalMonths = (diffYear * 12 + diffMonth).toDouble()
            
            // Add fractional part of the month based on days
            val daysInStartMonth = startCal.getActualMaximum(Calendar.DAY_OF_MONTH).toDouble()
            totalMonths += (diffDay.toDouble() / daysInStartMonth)
            
            return if (totalMonths < 0.0) 0.0 else totalMonths
        }
    }
}

data class PartialPayment(
    val amount: Double,
    val date: Long,
    val note: String = ""
)
