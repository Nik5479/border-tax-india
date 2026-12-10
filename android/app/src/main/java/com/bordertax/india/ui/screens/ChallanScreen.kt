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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bordertax.india.ui.components.PrimaryButton
import com.bordertax.india.ui.components.SectionSubtitle
import com.bordertax.india.ui.components.SectionTitle

/**
 * Challan Check — koi demo list nahi, koi demo payment nahi.
 * RC dalein → official e-Challan portal app ke ANDAR WebView me khulta hai.
 * Asli challan list, amount aur payment — sab official portal par hi hota hai.
 * Captcha + chassis ke aakhri 5 digit user ko khud bharne honge.
 */
@Composable
fun ChallanScreen(
    initialRc: String = "",
    autoSearch: Boolean = false
) {
    var rc by remember { mutableStateOf(initialRc) }
    var showWebView by remember { mutableStateOf(autoSearch && initialRc.trim().length >= 6) }
    var error by remember { mutableStateOf("") }

    if (showWebView) {
        WebViewScreen(
            portal = Portal.CHALLAN,
            rcNumber = rc,
            onBack = { showWebView = false }
        )
        return
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        SectionTitle("Challan Check")
        SectionSubtitle("RC number dalein — aapke vehicle ke challan official e-Challan portal par check honge, app ke andar hi.")
        OutlinedTextField(
            value = rc, onValueChange = { rc = it.uppercase(); error = "" },
            label = { Text("e.g. GJ01AB1234") }, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters), singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        PrimaryButton("Check Challans — Official Portal (in-app)") {
            if (rc.trim().length < 6) {
                error = "Sahi RC number dalein (jaise GJ01AB1234)."
            } else {
                error = ""
                showWebView = true
            }
        }
        if (error.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(error, fontSize = 13.sp, color = Color.Red)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "parivahan.gov.in app ke andar khulega, phir Online Services → e-Challan chunein — bahar browser nahi khulega. (Direct e-Challan link seedha load nahi hota, isliye home page se jana hoga.)",
            fontSize = 13.sp, color = Color.Gray
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Captcha aur chassis ke aakhri 5 digit aapko khud bharne honge — ye official site ki security hai.",
            fontSize = 13.sp, color = Color.Gray
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Challan ki list, amount aur payment — sab kuch official portal par hi dikhega aur hoga. Kabhi bhi SMS me aaye link se challan pay mat karein.",
            fontSize = 13.sp, color = Color.Gray
        )
    }
}
