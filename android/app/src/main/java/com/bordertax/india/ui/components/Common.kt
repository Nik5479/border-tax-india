package com.bordertax.india.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bordertax.india.data.Receipt
import com.bordertax.india.ui.theme.AmberBg
import com.bordertax.india.ui.theme.AmberText
import com.bordertax.india.ui.theme.Green
import com.bordertax.india.ui.theme.Navy
import com.bordertax.india.ui.theme.Orange
import com.bordertax.india.ui.theme.TextGrey
import com.bordertax.india.ui.theme.TileNavy

/** Open a URL in the system browser (official govt portals). */
fun openUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    context.startActivity(intent)
}

@Composable
fun DemoBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(AmberBg, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text(
            "DEMO APP — Rates & payments are demo only. Real payment only on the official Parivahan portal.",
            fontSize = 12.sp, color = AmberText, fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        // FIX (UI test): fixed 52dp height 200% text par 2-line label kaat deta tha —
        // min height rakho, text wrap hokar button bada ho jaye.
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Orange),
        shape = RoundedCornerShape(12.dp)
    ) { Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center, softWrap = true, maxLines = 2, lineHeight = 20.sp) }
}

@Composable
fun SecondaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(12.dp)
    ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Navy, textAlign = TextAlign.Center, softWrap = true, maxLines = 2, lineHeight = 20.sp) }
}

@Composable
fun MenuTile(icon: ImageVector, label: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = TileNavy),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = Orange, modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(6.dp))
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    // FIX (4-fixes audit): lamba value (dates, "Date / Place") chhoti screen par
    // row se bahar nikal jata tha. Value ko poora bacha hua width do (weight
    // fill=true) + softWrap, taaki 2 line me wrap ho; label top-aligned rahe.
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(label, fontSize = 14.sp, color = TextGrey, softWrap = true)
        Spacer(Modifier.width(12.dp))
        Text(
            value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Navy,
            modifier = Modifier.weight(1f), textAlign = TextAlign.End, softWrap = true
        )
    }
}

@Composable
fun ReceiptCard(receipt: Receipt, onClick: (() -> Unit)? = null) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(enabled = onClick != null) { onClick?.invoke() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Green, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(receipt.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Navy)
                    Text("${receipt.rcNumber} • ${receipt.date}", fontSize = 12.sp, color = TextGrey)
                }
                Text("₹ ${receipt.amount}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Navy)
            }
            Text("Receipt: ${receipt.id}  •  Txn: ${receipt.transactionId}", fontSize = 11.sp, color = TextGrey)
            Text(receipt.status, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AmberText)
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Navy, modifier = Modifier.padding(bottom = 4.dp))
}

@Composable
fun SectionSubtitle(text: String) {
    Text(text, fontSize = 13.sp, color = TextGrey, modifier = Modifier.padding(bottom = 12.dp))
}
