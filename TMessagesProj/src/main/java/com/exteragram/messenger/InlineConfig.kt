package com.exteragram.messenger

import android.content.Context
import android.content.SharedPreferences
import org.telegram.messenger.ApplicationLoader

enum class AngleUnit {
    DEGREES,
    RADIANS
}

enum class MeasureSystem {
    AUTO,
    METRIC,
    IMPERIAL
}

private val inlinePrefs: SharedPreferences by lazy {
    ApplicationLoader.applicationContext.getSharedPreferences("exteraconfig", Context.MODE_PRIVATE)
}

var inlineResults: Boolean
    get() = inlinePrefs.getBoolean("inlineResults", true)
    set(value) = inlinePrefs.edit().putBoolean("inlineResults", value).apply()

var inlineMathResult: Boolean
    get() = inlinePrefs.getBoolean("inlineMathResult", true)
    set(value) = inlinePrefs.edit().putBoolean("inlineMathResult", value).apply()

var inlineCurrencyRates: Boolean
    get() = inlinePrefs.getBoolean("inlineCurrencyRates", true)
    set(value) = inlinePrefs.edit().putBoolean("inlineCurrencyRates", value).apply()

var inlineUnitConversion: Boolean
    get() = inlinePrefs.getBoolean("inlineUnitConversion", true)
    set(value) = inlinePrefs.edit().putBoolean("inlineUnitConversion", value).apply()

var inlineTimeZones: Boolean
    get() = inlinePrefs.getBoolean("inlineTimeZones", false)
    set(value) = inlinePrefs.edit().putBoolean("inlineTimeZones", value).apply()

var inlineTargetCurrency: String
    get() = inlinePrefs.getString("inlineTargetCurrency", "") ?: ""
    set(value) = inlinePrefs.edit().putString("inlineTargetCurrency", value).apply()

var inlineAngleUnit: AngleUnit
    get() {
        val ord = inlinePrefs.getInt("inlineAngleUnit", AngleUnit.DEGREES.ordinal)
        return AngleUnit.values().getOrElse(ord) { AngleUnit.DEGREES }
    }
    set(value) = inlinePrefs.edit().putInt("inlineAngleUnit", value.ordinal).apply()

var inlineMeasureSystem: MeasureSystem
    get() {
        val ord = inlinePrefs.getInt("inlineMeasureSystem", MeasureSystem.AUTO.ordinal)
        return MeasureSystem.values().getOrElse(ord) { MeasureSystem.AUTO }
    }
    set(value) = inlinePrefs.edit().putInt("inlineMeasureSystem", value.ordinal).apply()

var inlineDigitGrouping: Boolean
    get() = inlinePrefs.getBoolean("inlineDigitGrouping", true)
    set(value) = inlinePrefs.edit().putBoolean("inlineDigitGrouping", value).apply()
