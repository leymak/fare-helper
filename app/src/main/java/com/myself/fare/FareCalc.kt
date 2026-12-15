package com.myself.fare

data class Tariff(val name: String, val base: Double, val perKm: Double, val perMin: Double, val min: Double)

object FareCalc {
    val tariffs = listOf(
        Tariff("Эконом", 49.0, 11.0, 7.0, 149.0),
        Tariff("Комфорт", 69.0, 14.0, 9.0, 199.0),
        Tariff("Комфорт+", 99.0, 18.0, 11.0, 249.0)
    )
    fun price(t: Tariff, km: Double, min: Double) =
        maxOf(t.min, t.base + t.perKm * km + t.perMin * min)
}
