package com.example.tugaswaktusholat.utils

object CountryTranslator {
    private val countryMap = mapOf(
        "China" to "Tiongkok",
        "Japan" to "Jepang",
        "Malaysia" to "Malaysia",
        "Indonesia" to "Indonesia",
        "Singapore" to "Singapura",
        "United States" to "Amerika Serikat",
        "United Kingdom" to "Britania Raya",
        "Saudi Arabia" to "Arab Saudi",
        "South Korea" to "Korea Selatan",
        "Australia" to "Australia",
        "India" to "India"
    )

    fun translate(englishCountry: String): String {
        return countryMap[englishCountry.trim()] ?: englishCountry.trim()
    }
}
