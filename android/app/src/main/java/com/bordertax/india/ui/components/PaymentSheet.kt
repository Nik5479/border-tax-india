package com.bordertax.india.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bordertax.india.ui.theme.Navy

/**
 * DEMO payment sheet — UPI / Card / NetBanking are all simulated.
 * No money moves. On "Pay" it waits ~1.5s (simulated) then calls onSuccess.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoPaymentSheet(
    amount: Int,
    title: String,
    onDismiss: () -> Unit,
    onSuccess: (method: String, txnId: String) -> Unit
) {
    var method by remember { mutableStateOf("UPI (Demo)") }
    var processing by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismiss, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text("Demo Payment — DEMO ONLY", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text(title, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            Text("Amount to pay: ₹ $amount", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Navy)
            Spacer(Modifier.height(12.dp))
            listOf("UPI (Demo)", "Card (Demo)", "NetBanking (Demo)").forEach { m ->
                val selected = m == method
                SecondaryButton(
                    text = (if (selected) "✓ " else "") + m,
                    onClick = { method = m }
                )
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(8.dp))
            if (processing) {
                Text("Processing demo payment… no real money is charged.", fontSize = 13.sp)
            } else {
                PrimaryButton("Pay ₹ $amount  (Demo)") {
                    processing = true
                    // Simulated delay, posted back on the main thread.
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        val txn = "DEMO" + (1000000000L + (Math.random() * 8999999999L).toLong())
                        onSuccess(method, txn)
                    }, 1500)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Real payment is only on the official Parivahan portal. This demo never charges money.", fontSize = 12.sp)
            Spacer(Modifier.height(16.dp))
        }
    }
}
