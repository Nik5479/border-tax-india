package com.bordertax.india.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object TaxCalculator {
    private val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

    /**
     * Demo calculation (mirrors the mockup):
     * - Private Car (Sedan): flat per-day rate, no discount, no fee.
     *   Mockup example: Car → Maharashtra, 7 days: 250*7 = Rs 1,750.
     * - Commercial (Truck / Taxi / Bus): subtotal = perDay * days,
     *   discount: 7 days = 10%, 30 days = 15%, 365 days = 20%, 1 day = 0%,
     *   total = subtotal - discount + Rs 150 checkpost fee.
     *   Example: Truck -> Maharashtra, 7 days: 850*7=5950 -595 +150 = Rs 5,505
     */
    fun calculate(
        vehicle: VehicleInfo,
        fromState: String,
        toState: String,
        days: Int
    ): TaxQuote {
        val perDay = DemoData.taxForState(toState).perDay[vehicle.category] ?: 200
        val subtotal = perDay * days
        val isCommercial = vehicle.category != VehicleCategory.CAR
        val pct = if (isCommercial) when (days) {
            7 -> 10
            30 -> 15
            365 -> 20
            else -> 0
        } else 0
        val discount = subtotal * pct / 100
        val fee = if (isCommercial) DemoData.CHECKPOST_FEE else 0
        val total = subtotal - discount + fee
        val from = Calendar.getInstance()
        val to = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, days) }
        // Validity: 7-day quote is valid for 7 days from today, etc.
        return TaxQuote(
            vehicle = vehicle,
            fromState = fromState,
            toState = toState,
            days = days,
            perDay = perDay,
            subtotal = subtotal,
            discount = discount,
            fee = DemoData.CHECKPOST_FEE,
            total = total,
            validFrom = dateFmt.format(from.time),
            validTo = dateFmt.format(to.time)
        )
    }

    fun todayLabel(): String = dateFmt.format(Calendar.getInstance().time)

    fun receiptNumber(): String {
        val n = (100000 + (Math.random() * 899999).toInt())
        return "BTD/2026/$n"
    }

    fun transactionId(): String {
        val n = (1000000000L + (Math.random() * 8999999999L).toLong())
        return "DEMO$n"
    }
}
