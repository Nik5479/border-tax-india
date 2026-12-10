package com.bordertax.india.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bordertax.india.data.ChallanStatus
import com.bordertax.india.data.DemoData
import com.bordertax.india.data.Receipt
import com.bordertax.india.data.ReceiptType
import com.bordertax.india.data.TaxCalculator
import com.bordertax.india.ui.components.DemoBanner
import com.bordertax.india.ui.components.DemoPaymentSheet
import com.bordertax.india.ui.components.InfoRow
import com.bordertax.india.ui.components.PrimaryButton
import com.bordertax.india.ui.components.SecondaryButton
import com.bordertax.india.ui.components.SectionSubtitle
import com.bordertax.india.ui.components.SectionTitle
import com.bordertax.india.ui.components.openUrl
import com.bordertax.india.ui.theme.Green
import com.bordertax.india.ui.theme.Navy
import com.bordertax.india.ui.theme.Red

@Composable
fun ChallanScreen(
    initialRc: String = "",
    autoSearch: Boolean = false,
    onReceiptCreated: (Receipt) -> Unit
) {
    val context = LocalContext.current
    var rc by remember { mutableStateOf(initialRc) }
    var searched by remember { mutableStateOf(autoSearch) }
    var paidIds by remember { mutableStateOf(setOf<String>()) }
    var paying by remember { mutableStateOf<com.bordertax.india.data.Challan?>(null) }

    val challans = if (searched && rc.trim().length >= 6) DemoData.demoChallans(rc) else emptyList()
    val pending = challans.filter { it.status == ChallanStatus.PENDING && it.id !in paidIds }
    val paid = challans.filter { it.status == ChallanStatus.PAID || it.id in paidIds }
    val totalPending = pending.sumOf { it.amount }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        DemoBanner()
        Spacer(Modifier.height(12.dp))
        SectionTitle("Challan Check (Demo)")
        SectionSubtitle("Enter RC number to see demo pending / paid challans. Real check is on the official e-Challan portal.")
        OutlinedTextField(
            value = rc, onValueChange = { rc = it.uppercase() },
            label = { Text("e.g. GJ01AB1234") }, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters), singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        PrimaryButton("Check Challans") { searched = true }
        Spacer(Modifier.height(8.dp))
        Text("Try: GJ01AB1234, GJ05CT4521, GJ01TX8890", fontSize = 12.sp, color = Color.Gray)

        if (searched && rc.trim().length >= 6) {
            Spacer(Modifier.height(16.dp))
            if (challans.isEmpty()) {
                Text("No demo challans found for ${rc.uppercase()}. Real status may differ — check the official portal.", fontSize = 14.sp)
            } else {
                Text("Total Pending (Demo): ₹ $totalPending", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (totalPending > 0) Red else Green)
                Spacer(Modifier.height(12.dp))
                Text("Pending", fontWeight = FontWeight.Bold, color = Navy)
                pending.forEach { c ->
                    Spacer(Modifier.height(8.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            InfoRow("Challan No.", c.id)
                            InfoRow("Date / Place", "${c.date} • ${c.place}")
                            InfoRow("Offence", c.offence)
                            InfoRow("Amount", "₹ ${c.amount}")
                            Text("Status: PENDING (Demo)", color = Red, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(Modifier.height(8.dp))
                            PrimaryButton("Pay ₹ ${c.amount}  (Demo)") { paying = c }
                        }
                    }
                }
                if (pending.isEmpty()) Text("No pending challans (Demo).", color = Green)
                Spacer(Modifier.height(12.dp))
                Text("Paid / Disposed", fontWeight = FontWeight.Bold, color = Navy)
                paid.forEach { c ->
                    Spacer(Modifier.height(8.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            InfoRow("Challan No.", c.id)
                            InfoRow("Offence", c.offence)
                            InfoRow("Amount", "₹ ${c.amount}")
                            Text("Status: PAID (Demo)", color = Green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            SecondaryButton("Real Challan Check — Official e-Challan Portal") { openUrl(context, DemoData.ECHALLAN_URL) }
            Spacer(Modifier.height(8.dp))
            Text("Real check needs captcha + last 5 digits of chassis / engine number on echallan.parivahan.gov.in. Never pay a challan from an SMS link.", fontSize = 12.sp, color = Color.Gray)
        }
    }
    paying?.let { c ->
        DemoPaymentSheet(
            amount = c.amount,
            title = "Challan ${c.id} • ${c.offence}",
            onDismiss = { paying = null },
            onSuccess = { _, txn ->
                paying = null
                paidIds = paidIds + c.id
                onReceiptCreated(
                    Receipt(
                        id = TaxCalculator.receiptNumber(), type = ReceiptType.CHALLAN,
                        title = "Challan Payment — ${c.offence}", rcNumber = c.rcNumber,
                        amount = c.amount, date = TaxCalculator.todayLabel(), transactionId = txn
                    )
                )
            }
        )
    }
}
