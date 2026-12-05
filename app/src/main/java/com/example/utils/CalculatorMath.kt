package com.example.utils

import kotlin.math.pow

object CalculatorMath {

    data class OhmsResult(
        val voltageV: Double,
        val currentA: Double,
        val resistanceOhm: Double,
        val powerW: Double
    )

    fun solveOhmsLaw(
        voltage: Double?,
        current: Double?,
        resistance: Double?,
        power: Double?
    ): Result<OhmsResult> {
        val provided = listOfNotNull(voltage, current, resistance, power).size
        if (provided != 2) {
            return Result.failure(IllegalArgumentException("Enter exactly 2 known values."))
        }
        if ((voltage != null && voltage <= 0) ||
            (current != null && current <= 0) ||
            (resistance != null && resistance <= 0) ||
            (power != null && power <= 0)
        ) {
            return Result.failure(IllegalArgumentException("Values must be greater than zero."))
        }
        return try {
            val v: Double
            val i: Double
            val r: Double
            val p: Double
            when {
                voltage != null && current != null -> {
                    v = voltage; i = current; r = v / i; p = v * i
                }
                voltage != null && resistance != null -> {
                    v = voltage; r = resistance; i = v / r; p = (v * v) / r
                }
                voltage != null && power != null -> {
                    v = voltage; p = power; i = p / v; r = (v * v) / p
                }
                current != null && resistance != null -> {
                    i = current; r = resistance; v = i * r; p = i * i * r
                }
                current != null && power != null -> {
                    i = current; p = power; v = p / i; r = p / (i * i)
                }
                resistance != null && power != null -> {
                    r = resistance; p = power; i = kotlin.math.sqrt(p / r); v = kotlin.math.sqrt(p * r)
                }
                else -> return Result.failure(IllegalArgumentException("Invalid input combination."))
            }
            Result.success(OhmsResult(v, i, r, p))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun calculateVoltageDivider(vin: Double, r1Ohm: Double, r2Ohm: Double): Result<Double> {
        if (vin < 0) return Result.failure(IllegalArgumentException("Input voltage must be >= 0."))
        if (r1Ohm <= 0 || r2Ohm <= 0) {
            return Result.failure(IllegalArgumentException("Resistors R1 and R2 must be > 0."))
        }
        return Result.success(vin * (r2Ohm / (r1Ohm + r2Ohm)))
    }

    fun calculateSeriesParallelResistance(valuesOhm: List<Double>, isSeries: Boolean): Result<Double> {
        if (valuesOhm.isEmpty()) return Result.failure(IllegalArgumentException("Add at least 1 resistor."))
        if (valuesOhm.any { it <= 0.0 }) return Result.failure(IllegalArgumentException("All values must be > 0."))
        return if (isSeries) {
            Result.success(valuesOhm.sum())
        } else {
            val reciprocalSum = valuesOhm.sumOf { 1.0 / it }
            Result.success(1.0 / reciprocalSum)
        }
    }

    fun calculateSeriesParallelCapacitance(valuesUf: List<Double>, isSeries: Boolean): Result<Double> {
        if (valuesUf.isEmpty()) return Result.failure(IllegalArgumentException("Add at least 1 capacitor."))
        if (valuesUf.any { it <= 0.0 }) return Result.failure(IllegalArgumentException("All values must be > 0."))
        return if (!isSeries) {
            // Parallel capacitors add directly
            Result.success(valuesUf.sum())
        } else {
            val reciprocalSum = valuesUf.sumOf { 1.0 / it }
            Result.success(1.0 / reciprocalSum)
        }
    }

    data class ResistorBand(val name: String, val digit: Int, val multiplier: Double, val tolerance: String?, val colorHex: Long)

    val resistorBands = listOf(
        ResistorBand("Black", 0, 1.0, null, 0xFF1E293B),
        ResistorBand("Brown", 1, 10.0, "±1%", 0xFF78350F),
        ResistorBand("Red", 2, 100.0, "±2%", 0xFFDC2626),
        ResistorBand("Orange", 3, 1_000.0, null, 0xFFF97316),
        ResistorBand("Yellow", 4, 10_000.0, null, 0xFFEAB308),
        ResistorBand("Green", 5, 100_000.0, "±0.5%", 0xFF16A34A),
        ResistorBand("Blue", 6, 1_000_000.0, "±0.25%", 0xFF2563EB),
        ResistorBand("Violet", 7, 10_000_000.0, "±0.1%", 0xFF7C3AED),
        ResistorBand("Grey", 8, 100_000_000.0, "±0.05%", 0xFF64748B),
        ResistorBand("White", 9, 1_000_000_000.0, null, 0xFFF8FAFC),
        ResistorBand("Gold", -1, 0.1, "±5%", 0xFFD97706),
        ResistorBand("Silver", -1, 0.01, "±10%", 0xFF94A3B8)
    )

    fun calculateResistor4Band(b1: Int, b2: Int, multIndex: Int, tolIndex: Int): Pair<String, String> {
        val significant = (b1 * 10 + b2).toDouble()
        val mult = resistorBands[multIndex].multiplier
        val ohms = significant * mult
        val tol = resistorBands[tolIndex].tolerance ?: "±5%"
        return formatResistance(ohms) to tol
    }

    fun calculateResistor5Band(b1: Int, b2: Int, b3: Int, multIndex: Int, tolIndex: Int): Pair<String, String> {
        val significant = (b1 * 100 + b2 * 10 + b3).toDouble()
        val mult = resistorBands[multIndex].multiplier
        val ohms = significant * mult
        val tol = resistorBands[tolIndex].tolerance ?: "±1%"
        return formatResistance(ohms) to tol
    }

    fun formatResistance(ohms: Double): String {
        return when {
            ohms >= 1_000_000.0 -> "${trimZero(ohms / 1_000_000.0)} MΩ"
            ohms >= 1_000.0 -> "${trimZero(ohms / 1_000.0)} kΩ"
            else -> "${trimZero(ohms)} Ω"
        }
    }

    fun convertUnit(value: Double, category: String, fromUnit: String, toUnit: String): Double {
        return when (category) {
            "Temperature" -> {
                if (fromUnit == toUnit) value
                else if (fromUnit == "°C" && toUnit == "°F") value * 9.0 / 5.0 + 32.0
                else (value - 32.0) * 5.0 / 9.0
            }
            else -> {
                val factorFrom = unitFactor(fromUnit)
                val factorTo = unitFactor(toUnit)
                value * (factorFrom / factorTo)
            }
        }
    }

    private fun unitFactor(unit: String): Double = when (unit) {
        "µV", "µA", "µF" -> 1e-6
        "mV", "mA", "mF" -> 1e-3
        "nF" -> 1e-9
        "pF" -> 1e-12
        "V", "A", "Ω", "F" -> 1.0
        "kΩ" -> 1e3
        "MΩ" -> 1e6
        else -> 10.0.pow(0.0)
    }

    data class RepairEstimate(
        val subtotal: Double,
        val profitAmount: Double,
        val totalQuote: Double
    )

    fun estimateRepairCost(
        partsCost: Double,
        laborCost: Double,
        diagnosticFee: Double,
        marginPercent: Double
    ): Result<RepairEstimate> {
        if (partsCost < 0 || laborCost < 0 || diagnosticFee < 0 || marginPercent < 0) {
            return Result.failure(IllegalArgumentException("Cost inputs cannot be negative."))
        }
        val base = partsCost + laborCost + diagnosticFee
        val profit = partsCost * (marginPercent / 100.0)
        return Result.success(RepairEstimate(base, profit, base + profit))
    }

    private fun trimZero(v: Double): String {
        val rounded = String.format(java.util.Locale.US, "%.3f", v).trimEnd('0').trimEnd('.')
        return rounded.ifEmpty { "0" }
    }
}
