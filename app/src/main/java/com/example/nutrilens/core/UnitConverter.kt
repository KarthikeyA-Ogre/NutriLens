package com.example.nutrilens.core

import java.util.Locale

enum class WeightUnit(val label: String) {
    KG("kg"),
    LB("lb")
}

object UnitConverter {
    private const val KG_TO_LB = 2.20462262

    fun kgToLb(kg: Double): Double = kg * KG_TO_LB

    fun lbToKg(lb: Double): Double = lb / KG_TO_LB

    fun formatWeight(kg: Double, unit: WeightUnit): String {
        val value = if (unit == WeightUnit.KG) kg else kgToLb(kg)
        return String.format(Locale.US, "%.1f %s", value, unit.label)
    }

    fun displayWeightValue(kg: Double, unit: WeightUnit): Double =
        if (unit == WeightUnit.KG) kg else kgToLb(kg)

    fun toKg(displayValue: Double, unit: WeightUnit): Double =
        if (unit == WeightUnit.KG) displayValue else lbToKg(displayValue)
}
