package com.bordertax.india.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bordertax.india.data.DemoData
import com.bordertax.india.data.TaxCalculator
import com.bordertax.india.data.TaxQuote
import com.bordertax.india.data.VehicleInfo
import com.bordertax.india.ui.components.DemoBanner
import com.bordertax.india.ui.components.PrimaryButton
import com.bordertax.india.ui.components.SectionSubtitle
import com.bordertax.india.ui.components.SectionTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaxCalculatorScreen(
    preselectedVehicle: VehicleInfo?,
    onCalculated: (TaxQuote) -> Unit
) {
    var vehicle by remember { mutableStateOf(preselectedVehicle ?: DemoData.demoVehicles["GJ01AB1234"]!!) }
    var fromState by remember { mutableStateOf("Gujarat") }
    var toState by remember { mutableStateOf("Maharashtra") }
    var days by remember { mutableStateOf(7) }
    var expandedVehicle by remember { mutableStateOf(false) }
    var expandedFrom by remember { mutableStateOf(false) }
    var expandedTo by remember { mutableStateOf(false) }
    var expandedDays by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        DemoBanner()
        Spacer(Modifier.height(12.dp))
        SectionTitle("🧮 Border Tax Calculator")
        SectionSubtitle("Select your travel details to calculate estimated tax (Demo rates).")

        ExposedDropdownMenuBox(expanded = expandedVehicle, onExpandedChange = { expandedVehicle = it }) {
            OutlinedTextField(
                value = "${vehicle.rcNumber} — ${vehicle.typeLabel}", onValueChange = {},
                readOnly = true, label = { Text("Vehicle") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedVehicle) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expandedVehicle, onDismissRequest = { expandedVehicle = false }) {
                DemoData.demoVehicles.values.forEach { v ->
                    DropdownMenuItem(text = { Text("${v.rcNumber} — ${v.typeLabel}") }, onClick = { vehicle = v; expandedVehicle = false })
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                ExposedDropdownMenuBox(expanded = expandedFrom, onExpandedChange = { expandedFrom = it }) {
                    OutlinedTextField(value = fromState, onValueChange = {}, readOnly = true, label = { Text("From State") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedFrom) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(expanded = expandedFrom, onDismissRequest = { expandedFrom = false }) {
                        DemoData.indianStates.forEach { s -> DropdownMenuItem(text = { Text(s) }, onClick = { fromState = s; expandedFrom = false }) }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        ExposedDropdownMenuBox(expanded = expandedTo, onExpandedChange = { expandedTo = it }) {
            OutlinedTextField(value = toState, onValueChange = {}, readOnly = true, label = { Text("To State") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedTo) }, modifier = Modifier.menuAnchor().fillMaxWidth())
            ExposedDropdownMenu(expanded = expandedTo, onDismissRequest = { expandedTo = false }) {
                DemoData.indianStates.forEach { s -> DropdownMenuItem(text = { Text(s) }, onClick = { toState = s; expandedTo = false }) }
            }
        }
        Spacer(Modifier.height(12.dp))
        ExposedDropdownMenuBox(expanded = expandedDays, onExpandedChange = { expandedDays = it }) {
            OutlinedTextField(value = DemoData.durationLabel(days), onValueChange = {}, readOnly = true, label = { Text("Travel Duration") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedDays) }, modifier = Modifier.menuAnchor().fillMaxWidth())
            ExposedDropdownMenu(expanded = expandedDays, onDismissRequest = { expandedDays = false }) {
                DemoData.durations.forEach { d -> DropdownMenuItem(text = { Text(DemoData.durationLabel(d)) }, onClick = { days = d; expandedDays = false }) }
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton("🧮 Calculate Tax") {
            onCalculated(TaxCalculator.calculate(vehicle, fromState, toState, days))
        }
        Spacer(Modifier.height(8.dp))
        Text("Note: This is an estimated demo amount. Confirm the real amount on the official Parivahan Checkpost portal before travelling.", fontSize = 12.sp)
    }
}
