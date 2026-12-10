package com.bordertax.india.data

/**
 * DEMO data only. Rates are illustrative / estimated.
 * Real rates: confirm on the official Parivahan portal
 * https://parivahan.gov.in/ -> Online Services -> Checkpost Tax.
 * NOTE (2026-12-10, Nik phone test): direct deep link
 * https://vahan.parivahan.gov.in/checkpost / services.parivahan.gov.in/checkpostv4
 * is BLOCKED by the official site ("Direct access to Checkpost portal not
 * allowed. Please visit via parivahan.gov.in >> Online Service >> Checkpost Tax").
 * Isliye Tax aur Challan WebView dono parivahan.gov.in home page se khulte hain.
 */
object DemoData {
    const val PARIVAHAN_HOME_URL = "https://parivahan.gov.in/"
    // Purane direct links — official site block karta hai, WebView me use NAHI hote.
    // Sirf Help screen ke external buttons / reference ke liye rakhe hain.
    const val CHECKPOST_URL = "https://vahan.parivahan.gov.in/checkpost"
    const val CHECKPOST_V4_URL = "https://services.parivahan.gov.in/checkpostv4"
    const val ECHALLAN_URL = "https://echallan.parivahan.gov.in"
    const val CHECKPOST_FEE = 150

    val indianStates = listOf(
        "Gujarat", "Maharashtra", "Rajasthan", "Madhya Pradesh",
        "Uttar Pradesh", "Delhi", "Punjab", "Haryana",
        "Karnataka", "Tamil Nadu"
    )

    val durations = listOf(1, 7, 30, 365)

    fun durationLabel(days: Int): String = when (days) {
        1 -> "1 Day"
        7 -> "7 Days"
        30 -> "30 Days"
        365 -> "1 Year (365 Days)"
        else -> "$days Days"
    }

    val demoVehicles: Map<String, VehicleInfo> = mapOf(
        "GJ05CT4521" to VehicleInfo("GJ05CT4521", VehicleCategory.TRUCK, "Truck (Goods Carrier)", "Diesel", "3 Seater", 16000),
        "GJ01TX8890" to VehicleInfo("GJ01TX8890", VehicleCategory.TAXI, "Taxi (Sedan)", "CNG", "5 Seater", 1500),
        "GJ01BU1234" to VehicleInfo("GJ01BU1234", VehicleCategory.BUS, "Bus (Passenger)", "Diesel", "45 Seater", 12000),
        "GJ01AB1234" to VehicleInfo("GJ01AB1234", VehicleCategory.CAR, "Car (Sedan)", "Petrol", "5 Seater", 1500)
    )

    /** Any other RC gets a deterministic demo vehicle (demo only). */
    fun lookupVehicle(rawRc: String): VehicleInfo {
        val rc = rawRc.trim().uppercase().replace(" ", "")
        demoVehicles[rc]?.let { return it }
        val hash = rc.hashCode().let { if (it < 0) -it else it }
        val category = when (hash % 4) {
            0 -> VehicleCategory.TRUCK
            1 -> VehicleCategory.TAXI
            2 -> VehicleCategory.BUS
            else -> VehicleCategory.CAR
        }
        val (label, fuel, seating, gvw) = when (category) {
            VehicleCategory.TRUCK -> listOf("Truck (Goods Carrier)", "Diesel", "3 Seater", "16000")
            VehicleCategory.TAXI -> listOf("Taxi (Sedan)", "CNG", "5 Seater", "1500")
            VehicleCategory.BUS -> listOf("Bus (Passenger)", "Diesel", "45 Seater", "12000")
            VehicleCategory.CAR -> listOf("Car (Sedan)", "Petrol", "5 Seater", "1500")
        }
        return VehicleInfo(rc, category, label as String, fuel as String, seating as String, gvw.toInt())
    }

    val stateTaxes: List<StateTax> = listOf(
        StateTax("Gujarat", "GJ", mapOf(VehicleCategory.TRUCK to 600, VehicleCategory.TAXI to 180, VehicleCategory.BUS to 450, VehicleCategory.CAR to 180), "Demo rate — confirm on official portal."),
        StateTax("Maharashtra", "MH", mapOf(VehicleCategory.TRUCK to 850, VehicleCategory.TAXI to 250, VehicleCategory.BUS to 600, VehicleCategory.CAR to 250), "Demo rate — confirm on official portal."),
        StateTax("Rajasthan", "RJ", mapOf(VehicleCategory.TRUCK to 700, VehicleCategory.TAXI to 200, VehicleCategory.BUS to 500, VehicleCategory.CAR to 200), "Demo rate — confirm on official portal."),
        StateTax("Madhya Pradesh", "MP", mapOf(VehicleCategory.TRUCK to 650, VehicleCategory.TAXI to 180, VehicleCategory.BUS to 450, VehicleCategory.CAR to 180), "Demo rate — confirm on official portal."),
        StateTax("Uttar Pradesh", "UP", mapOf(VehicleCategory.TRUCK to 600, VehicleCategory.TAXI to 180, VehicleCategory.BUS to 450, VehicleCategory.CAR to 175), "Demo rate — confirm on official portal."),
        StateTax("Delhi", "DL", mapOf(VehicleCategory.TRUCK to 750, VehicleCategory.TAXI to 220, VehicleCategory.BUS to 550, VehicleCategory.CAR to 250), "Demo rate — confirm on official portal."),
        StateTax("Punjab", "PB", mapOf(VehicleCategory.TRUCK to 550, VehicleCategory.TAXI to 160, VehicleCategory.BUS to 400, VehicleCategory.CAR to 150), "Demo rate — confirm on official portal."),
        StateTax("Haryana", "HR", mapOf(VehicleCategory.TRUCK to 550, VehicleCategory.TAXI to 160, VehicleCategory.BUS to 400, VehicleCategory.CAR to 150), "Demo rate — confirm on official portal."),
        StateTax("Karnataka", "KA", mapOf(VehicleCategory.TRUCK to 700, VehicleCategory.TAXI to 200, VehicleCategory.BUS to 500, VehicleCategory.CAR to 200), "Demo rate — confirm on official portal."),
        StateTax("Tamil Nadu", "TN", mapOf(VehicleCategory.TRUCK to 750, VehicleCategory.TAXI to 220, VehicleCategory.BUS to 550, VehicleCategory.CAR to 250), "Demo rate — confirm on official portal.")
    )

    fun taxForState(stateName: String): StateTax =
        stateTaxes.firstOrNull { it.name == stateName } ?: stateTaxes[1]
}
