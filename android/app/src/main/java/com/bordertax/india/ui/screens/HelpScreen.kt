package com.bordertax.india.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bordertax.india.data.DemoData
import com.bordertax.india.ui.components.DemoBanner
import com.bordertax.india.ui.components.PrimaryButton
import com.bordertax.india.ui.components.SectionSubtitle
import com.bordertax.india.ui.components.SectionTitle
import com.bordertax.india.ui.components.openUrl
import com.bordertax.india.ui.theme.Navy
import com.bordertax.india.ui.theme.Orange

@Composable
fun HelpScreen() {
    val context = LocalContext.current
    var expandedRow by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        DemoBanner()
        Spacer(Modifier.height(12.dp))
        SectionTitle("Help & Support")
        SectionSubtitle("Get help whenever you need.")
        // Mockup wale 4 rows — tap karne par detail khulta hai (Demo).
        val rows: List<Triple<ImageVector, String, String>> = listOf(
            Triple(Icons.Filled.Help, "FAQs", "Find answers to common questions. Isi screen par neeche FAQ list di gayi hai."),
            Triple(Icons.Filled.Mail, "Contact Us", "Reach us for support. Demo version me support ke liye neeche official Parivahan portal ka button use karo."),
            Triple(Icons.Filled.Description, "Terms & Conditions", "Know our terms. Demo app hai — koi real payment aur koi real govt receipt is app se nahi milti."),
            Triple(Icons.Filled.Lock, "Privacy Policy", "Your data is safe with us. Aapka data sirf is phone par save hota hai, koi server par nahi jata.")
        )
        rows.forEach { (icon, title, detail) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    .clickable { expandedRow = if (expandedRow == title) null else title }
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, contentDescription = title, tint = Orange, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("$title  >", fontWeight = FontWeight.Bold, color = Navy)
                    }
                    if (expandedRow == title) {
                        Spacer(Modifier.height(6.dp))
                        Text(detail, fontSize = 14.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        val faqs = listOf(
            "Is this tax amount real?" to "No. All amounts in this app are DEMO / estimated. Confirm the real amount on the official Parivahan Checkpost portal before paying.",
            "Can I pay real border tax in this app?" to "No. Real payment is only on the official Parivahan portal — parivahan.gov.in → Online Services → Checkpost Tax. Use the button in Tax Result; the app opens parivahan.gov.in inside the app (direct Checkpost link official site block karta hai).",
            "Can I check a real challan in this app?" to "Real challan check is on the official Parivahan portal — parivahan.gov.in → Online Services → e-Challan. It needs captcha + last 5 digits of chassis / engine number.",
            "Who needs border tax?" to "Mostly commercial / tourist vehicles entering another state. Private cars usually do not pay it. All India Tourist Permit vehicles generally do not pay it separately.",
            "My receipt says PAID · DEMO — is it valid?" to "No. It is a demo receipt only, for testing the flow. It is not a govt receipt."
        )
        faqs.forEach { (q, a) ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.padding(bottom = 10.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text(q, fontWeight = FontWeight.Bold, color = Navy)
                    Text(a, fontSize = 14.sp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        // Mockup wala "Need Help?" card — number mockup ka placeholder hai (Demo).
        Card(colors = CardDefaults.cardColors(containerColor = Navy), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Need Help?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Call Us: +91 98765 43210", fontSize = 15.sp, color = Color.White)
                Text("Mockup ka placeholder number hai (Demo) — real support ke liye official portal use karo.", fontSize = 12.sp, color = Color(0xFFB0BEC5))
                Spacer(Modifier.height(12.dp))
                PrimaryButton("Chat Support") { openUrl(context, DemoData.CHECKPOST_URL) }
            }
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton("Open Official Parivahan Portal") { openUrl(context, DemoData.PARIVAHAN_HOME_URL) }
        Spacer(Modifier.height(8.dp))
        PrimaryButton("Open Official e-Challan Portal") { openUrl(context, DemoData.ECHALLAN_URL) }
    }
}
