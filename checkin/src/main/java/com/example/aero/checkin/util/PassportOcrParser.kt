package com.example.aero.checkin.util

import android.content.Context
import com.example.aero.checkin.R
import com.example.aero.checkin.entity.PassportInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class PassportOcrParser @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun parse(ocrText: String): PassportInfo {
        val lines = extractMrzLines(ocrText)
        val nameLine = lines[0]
        val passportLine = lines[1]
        val nameBlock = nameLine.drop(5).split("<<", limit = 2)
        val lastName = nameBlock.getOrNull(0).orEmpty().replace("<", " ").trim()
        val firstName = nameBlock.getOrNull(1).orEmpty().replace("<", " ").trim()
        val passportNumber = passportLine.take(9).replace("<", "").trim()
        val nationality = passportLine.drop(10).take(3).replace("<", "").trim()

        require(firstName.isNotBlank() && lastName.isNotBlank() && passportNumber.isNotBlank()) {
            context.getString(R.string.error_passport_mrz_not_read)
        }

        return PassportInfo(
            firstName = firstName.toNameCase(),
            lastName = lastName.toNameCase(),
            passportNumber = passportNumber,
            nationality = nationality,
            dateOfBirth = passportLine.drop(13).take(6).toIsoDate(),
            expiryDate = passportLine.drop(21).take(6).toIsoDate()
        )
    }

    private fun String.toNameCase(): String =
        lowercase().split(" ").filter { it.isNotBlank() }.joinToString(" ") {
            it.replaceFirstChar { char -> char.uppercase() }
        }

    private fun extractMrzLines(text: String): List<String> {
        val lines = text.lines()
            .map { line -> line.uppercase().filter { it.isLetterOrDigit() || it == '<' } }
            .filter { it.length >= 30 }
        val firstIndex = lines.indexOfFirst { it.startsWith("P<") }
        if (firstIndex == -1 || firstIndex + 1 >= lines.size) {
            throw IllegalArgumentException(context.getString(R.string.error_passport_mrz_not_found))
        }
        return listOf(lines[firstIndex], lines[firstIndex + 1])
    }

    private fun String.toIsoDate(): String {
        require(length == 6 && all { it.isDigit() }) { context.getString(R.string.error_invalid_mrz_date) }
        val year = take(2).toInt()
        val fullYear = if (year >= 40) 1900 + year else 2000 + year
        val date = LocalDate.of(fullYear, drop(2).take(2).toInt(), drop(4).take(2).toInt())
        return date.format(DateTimeFormatter.ISO_LOCAL_DATE)
    }
}
