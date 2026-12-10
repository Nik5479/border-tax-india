package com.bordertax.india.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bordertax.india.data.DemoData
import com.bordertax.india.data.TaxQuote
import com.bordertax.india.ui.components.InfoRow
import com.bordertax.india.ui.components.PrimaryButton
import com.bordertax.india.ui.components.SecondaryButton
import com.bordertax.india.ui.theme.Green
import com.bordertax.india.ui.theme.Navy

/**
 * Tax Result — estimate yahi rehta hai (Car GJ → Maharashtra 7 days = ₹1,750),
 * lekin payment sirf official Parivahan Checkpost portal par, app ke ANDAR
 * WebView me hota hai. Koi demo payment sheet, demo receipt ya demo
 * transaction ID nahi — "Pay" dabate hi WebView khulta hai.
 */
@Composable
fun TaxResultScreen(
    quote: TaxQuote,
    showWebViewInitially: Boolean = false,
    onBackHome: () -> Unit,
    onViewRules: () -> Unit
) {
    var showWebView by remember { mutableStateOf(showWebViewInitially) }

    if (showWebView) {
        WebViewScreen(
            portal = Portal.TAX,
            rcNumber = quote.vehicle.rcNumber,
            onBack = { showWebView = false }
        )
        return
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Tax Calculation Complete!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Green)
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                InfoRow("Vehicle Category", quote.vehicle.typeLabel)
                InfoRow("Vehicle No.", quote.vehicle.rcNumber)
                InfoRow("From State", quote.fromState)
                InfoRow("To State", quote.toState)
                InfoRow("Duration", DemoData.durationLabel(quote.days))
                InfoRow("Validity", "${quote.validFrom} → ${quote.validTo}")
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3D6)), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Estimated Border Tax", fontSize = 14.sp, color = Navy)
                Text("₹ ${quote.total}", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Navy, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                InfoRow("Rate", "₹ ${quote.perDay} / day × ${quote.days} days")
                InfoRow("Subtotal", "₹ ${quote.subtotal}")
                InfoRow("Discount (${quote.discountPercent}%)", "- ₹ ${quote.discount}")
                InfoRow("Checkpost fee", "+ ₹ ${quote.fee}")
                Text("Note: Ye estimate hai — final amount official Parivahan Checkpost portal par hi tay hoga.", fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Steps: parivahan.gov.in → Online Services → Checkpost Tax. Direct Checkpost link official site block karta hai, isliye home page se jana hoga.",
            fontSize = 13.sp, color = Navy, fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        PrimaryButton("Pay Real Tax — Official Portal (in-app)") { showWebView = true }
        Spacer(Modifier.height(8.dp))
        Text(
            "Payment official portal par hoga, app ke andar hi — bahar browser nahi khulega. Captcha aur chassis ke aakhri 5 digit aapko khud bharne honge.",
            fontSize = 12.sp, color = Color.Gray
        )
        Spacer(Modifier.height(8.dp))
        SecondaryButton("View State Rules") { onViewRules() }
        Spacer(Modifier.height(8.dp))
        SecondaryButton("Back to Home") { onBackHome() }
    }
}
