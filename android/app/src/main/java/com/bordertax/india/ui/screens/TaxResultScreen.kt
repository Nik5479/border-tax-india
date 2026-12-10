package com.bordertax.india.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bordertax.india.data.DemoData
import com.bordertax.india.data.Receipt
import com.bordertax.india.data.ReceiptType
import com.bordertax.india.data.TaxCalculator
import com.bordertax.india.data.TaxQuote
import com.bordertax.india.ui.components.DemoBanner
import com.bordertax.india.ui.components.DemoPaymentSheet
import com.bordertax.india.ui.components.InfoRow
import com.bordertax.india.ui.components.PrimaryButton
import com.bordertax.india.ui.components.SecondaryButton
import com.bordertax.india.ui.components.openUrl
import com.bordertax.india.ui.theme.Green
import com.bordertax.india.ui.theme.Navy

@Composable
fun TaxResultScreen(
    quote: TaxQuote,
    showPayInitially: Boolean = false,
    onReceiptCreated: (Receipt) -> Unit,
    onBackHome: () -> Unit,
    onViewRules: () -> Unit
) {
    val context = LocalContext.current
    var showPay by remember { mutableStateOf(showPayInitially) }
    var paidReceipt by remember { mutableStateOf<Receipt?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        DemoBanner()
        Spacer(Modifier.height(12.dp))
        if (paidReceipt == null) {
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
                    Text("Estimated Border Tax (Demo)", fontSize = 14.sp, color = Navy)
                    Text("₹ ${quote.total}", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Navy, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    InfoRow("Rate", "₹ ${quote.perDay} / day × ${quote.days} days")
                    InfoRow("Subtotal", "₹ ${quote.subtotal}")
                    InfoRow("Discount (${quote.discountPercent}%)", "- ₹ ${quote.discount}")
                    InfoRow("Checkpost fee", "+ ₹ ${quote.fee}")
                    Text("Note: This is an estimated demo amount as per demo state rules. Confirm on the official portal.", fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Pay ₹ ${quote.total}  (Demo)") { showPay = true }
            Spacer(Modifier.height(8.dp))
            SecondaryButton("Pay Real Tax — Official Parivahan Portal") { openUrl(context, DemoData.CHECKPOST_URL) }
            Spacer(Modifier.height(8.dp))
            SecondaryButton("Download PDF Receipt") { downloadQuotePdf(context, quote) }
            Spacer(Modifier.height(8.dp))
            SecondaryButton("View State Rules") { onViewRules() }
            Spacer(Modifier.height(8.dp))
            SecondaryButton("Back to Home") { onBackHome() }
        } else {
            val r = paidReceipt!!
            Text("Payment Successful (Demo)", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Green)
            Spacer(Modifier.height(12.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("PAID · DEMO", fontWeight = FontWeight.Bold, color = Green)
                    InfoRow("Receipt No.", r.id)
                    InfoRow("Transaction ID", r.transactionId)
                    InfoRow("Vehicle", r.rcNumber)
                    InfoRow("Amount", "₹ ${r.amount}")
                    InfoRow("Validity", "${r.validFrom} → ${r.validTo}")
                    InfoRow("Date", r.date)
                }
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Share Receipt (Text)") {
                val text = "BorderTax India — DEMO Receipt\nReceipt: ${r.id}\nTxn: ${r.transactionId}\nVehicle: ${r.rcNumber}\nAmount: Rs ${r.amount}\nValid: ${r.validFrom} to ${r.validTo}\nStatus: PAID - DEMO (no real money)"
                val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
                context.startActivity(Intent.createChooser(intent, "Share demo receipt"))
            }
            Spacer(Modifier.height(8.dp))
            SecondaryButton("Back to Home") { onBackHome() }
        }
    }
    if (showPay) {
        DemoPaymentSheet(
            amount = quote.total,
            title = "${quote.vehicle.rcNumber} • ${quote.fromState} → ${quote.toState} • ${DemoData.durationLabel(quote.days)}",
            onDismiss = { showPay = false },
            onSuccess = { _, txn ->
                showPay = false
                val receipt = Receipt(
                    id = TaxCalculator.receiptNumber(),
                    type = ReceiptType.TAX,
                    title = "Border Tax — ${quote.toState} (${DemoData.durationLabel(quote.days)})",
                    rcNumber = quote.vehicle.rcNumber,
                    amount = quote.total,
                    date = TaxCalculator.todayLabel(),
                    transactionId = txn,
                    validFrom = quote.validFrom,
                    validTo = quote.validTo
                )
                paidReceipt = receipt
                onReceiptCreated(receipt)
            }
        )
    }
}

/** Mockup wala "Download PDF Receipt" — DEMO quote ka simple PDF, Downloads/BorderTaxIndia me save hota hai. */
private fun downloadQuotePdf(context: Context, quote: TaxQuote) {
    val doc = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = doc.startPage(pageInfo)
    val canvas = page.canvas
    val paint = Paint().apply { textSize = 16f }
    var y = 60f
    fun line(text: String, bold: Boolean = false) {
        paint.isFakeBoldText = bold
        canvas.drawText(text, 40f, y, paint)
        paint.isFakeBoldText = false
        y += 28f
    }
    line("BorderTax India — DEMO Tax Quote", true)
    line("Vehicle: ${quote.vehicle.rcNumber} (${quote.vehicle.typeLabel})")
    line("From State: ${quote.fromState}")
    line("To State: ${quote.toState}")
    line("Duration: ${DemoData.durationLabel(quote.days)}")
    line("Rate: Rs ${quote.perDay} / day x ${quote.days} days")
    line("Subtotal: Rs ${quote.subtotal}")
    line("Discount (${quote.discountPercent}%): - Rs ${quote.discount}")
    line("Checkpost fee: + Rs ${quote.fee}")
    line("Estimated Border Tax (Demo): Rs ${quote.total}", true)
    line("Validity: ${quote.validFrom} to ${quote.validTo}")
    line("Note: DEMO estimate only — not a govt receipt.")
    line("Confirm real amount on vahan.parivahan.gov.in/checkpost")
    doc.finishPage(page)
    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "BorderTax-DEMO-${quote.vehicle.rcNumber}.pdf")
        put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/BorderTaxIndia")
    }
    val uri = context.contentResolver.insert(MediaStore.Files.getContentUri("external"), values)
    if (uri == null) {
        Toast.makeText(context, "PDF save failed (Demo)", Toast.LENGTH_LONG).show()
        doc.close()
        return
    }
    context.contentResolver.openOutputStream(uri)?.use { doc.writeTo(it) }
    doc.close()
    Toast.makeText(context, "DEMO PDF saved to Downloads/BorderTaxIndia", Toast.LENGTH_LONG).show()
}
