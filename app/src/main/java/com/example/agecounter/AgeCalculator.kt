package com.example.agecounter

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object AgeCalculator {
    /**
     * Calculate age with 9 decimal precision
     * Input format: "dd/MM/yyyy" or "MM/dd/yyyy" (supports both)
     * Returns age in years as a Double with decimal places representing fractional years
     */
    fun calculateAge(dobString: String): Double {
        // Parse the DOB string - try both formats
        val sdf1 = SimpleDateFormat("dd/MM/yyyy", Locale.US)
        val sdf2 = SimpleDateFormat("MM/dd/yyyy", Locale.US)

        val dobCalendar = Calendar.getInstance()
        try {
            dobCalendar.time = sdf1.parse(dobString) ?: return 0.0
        } catch (e: Exception) {
            try {
                dobCalendar.time = sdf2.parse(dobString) ?: return 0.0
            } catch (e2: Exception) {
                return 0.0
            }
        }

        val now = Calendar.getInstance()

        // Calculate full years
        var years = now.get(Calendar.YEAR) - dobCalendar.get(Calendar.YEAR)

        // Check if birthday has occurred this year
        if (now.get(Calendar.MONTH) < dobCalendar.get(Calendar.MONTH) ||
            (now.get(Calendar.MONTH) == dobCalendar.get(Calendar.MONTH) &&
                    now.get(Calendar.DAY_OF_MONTH) < dobCalendar.get(Calendar.DAY_OF_MONTH))
        ) {
            years--
        }

        // Calculate fractional part (days into current year / days in year)
        dobCalendar.set(Calendar.YEAR, now.get(Calendar.YEAR))
        val daysSinceBirthday = now.timeInMillis - dobCalendar.timeInMillis
        val daysInYear = 365.25 // Account for leap years

        // If birthday hasn't occurred yet this year, calculate from last year's birthday
        if (daysSinceBirthday < 0) {
            dobCalendar.set(Calendar.YEAR, now.get(Calendar.YEAR) - 1)
            years--
        }

        // Calculate milliseconds since birthday in current age year
        val millisSinceBirthday = now.timeInMillis - dobCalendar.timeInMillis
        val daysSinceBirthdayDecimal = millisSinceBirthday / (1000.0 * 60 * 60 * 24)
        val fractionalYear = daysSinceBirthdayDecimal / daysInYear

        return years + fractionalYear
    }
}
