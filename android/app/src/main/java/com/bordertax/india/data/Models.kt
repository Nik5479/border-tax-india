package com.bordertax.india.data

// BorderTax India — DEMO ONLY. No real govt data, no real payment.
enum class VehicleCategory(val label: String) {
    TRUCK("Truck"),
    TAXI("Taxi / Cab"),
    BUS("Bus"),
    CAR("Car (Sedan)")
}

data class VehicleInfo(
    val rcNumber: String,
    val category: VehicleCategory,
    val typeLabel: String,
    val fuelType: String,
    val seating: String,
    val gvwKg: Int
)

data class StateTax(
    val name: String,
    val code: String,
    /** per-day rate in Rs, by category */
    val perDay: Map<VehicleCategory, Int>,
    val note: String
)

data class TaxQuote(
    val vehicle: VehicleInfo,
    val fromState: String,
    val toState: String,
    val days: Int,
    val perDay: Int,
    val subtotal: Int,
    val discount: Int,
    val fee: Int,
    val total: Int,
    val validFrom: String,
    val validTo: String
) {
    val discountPercent: Int
        // Mockup example: Car (Sedan) ka rate flat hota hai — koi discount / fee nahi.
        // Isliye Car → Maharashtra, 7 din = ₹250 × 7 = ₹1,750 (mockup jaisa hi).
        get() = if (vehicle.category == VehicleCategory.CAR) 0 else when (days) {
            1 -> 0
            7 -> 10
            30 -> 15
            365 -> 20
            else -> 0
        }
}

enum class ChallanStatus { PENDING, PAID }

data class Challan(
    val id: String,
    val rcNumber: String,
    val date: String,
    val place: String,
    val offence: String,
    val amount: Int,
    val status: ChallanStatus
)

enum class ReceiptType { TAX, CHALLAN }

data class Receipt(
    val id: String,
    val type: ReceiptType,
    val title: String,
    val rcNumber: String,
    val amount: Int,
    val date: String,
    val transactionId: String,
    val validFrom: String = "",
    val validTo: String = "",
    val status: String = "PAID · DEMO"
)
