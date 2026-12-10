package com.bordertax.india

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bordertax.india.data.ReceiptStore
import com.bordertax.india.data.TaxQuote
import com.bordertax.india.data.VehicleInfo
import com.bordertax.india.ui.screens.AboutScreen
import com.bordertax.india.ui.screens.ChallanScreen
import com.bordertax.india.ui.screens.HelpScreen
import com.bordertax.india.ui.screens.HomeScreen
import com.bordertax.india.ui.screens.RcSearchScreen
import com.bordertax.india.ui.screens.ReceiptsScreen
import com.bordertax.india.ui.screens.StateRulesScreen
import com.bordertax.india.ui.screens.TaxCalculatorScreen
import com.bordertax.india.ui.screens.TaxResultScreen
import com.bordertax.india.ui.theme.BorderTaxTheme
import com.bordertax.india.ui.theme.Navy
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ReceiptStore.load(this)
        setContent { BorderTaxApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BorderTaxApp() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var selectedVehicle by remember { mutableStateOf<VehicleInfo?>(null) }
    var currentQuote by remember { mutableStateOf<TaxQuote?>(null) }

    val drawerItems = listOf(
        "home" to "Home",
        "rc" to "RC Search",
        "calculator" to "Tax Calculator",
        "challan" to "Challan Check",
        "rules" to "State Rules",
        "receipts" to "My Receipts",
        "help" to "Help & Support",
        "about" to "About Us"
    )

    BorderTaxTheme {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Text("BorderTax India", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Navy, modifier = Modifier.padding(16.dp))
                    Text("Smart Vehicle Tax Calculator  •  DEMO", fontSize = 12.sp, modifier = Modifier.padding(start = 16.dp, bottom = 12.dp))
                    drawerItems.forEach { (route, label) ->
                        NavigationDrawerItem(
                            label = { Text(label) },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                navController.navigate(route) { launchSingleTop = true }
                            }
                        )
                    }
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text("BorderTax India", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                                Text("Smart Vehicle Tax Calculator", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = Color.White)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy)
                    )
                },
                containerColor = Color(0xFFF2F5FA)
            ) { innerPadding ->
                Box(Modifier.padding(innerPadding).background(Color(0xFFF2F5FA))) {
                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") { HomeScreen { navController.navigate(it) } }
                        composable("rc") {
                            RcSearchScreen { v ->
                                selectedVehicle = v
                                navController.navigate("calculator")
                            }
                        }
                        composable("calculator") {
                            TaxCalculatorScreen(preselectedVehicle = selectedVehicle) { q ->
                                currentQuote = q
                                navController.navigate("result")
                            }
                        }
                        composable("result") {
                            currentQuote?.let { q ->
                                TaxResultScreen(
                                    quote = q,
                                    onReceiptCreated = { r -> ReceiptStore.addAndSave(context, r) },
                                    onBackHome = { navController.navigate("home") { popUpTo("home") { inclusive = false } } },
                                    onViewRules = { navController.navigate("rules") }
                                )
                            } ?: HomeScreen { navController.navigate(it) }
                        }
                        composable("challan") {
                            ChallanScreen { r -> ReceiptStore.addAndSave(context, r) }
                        }
                        composable("rules") { StateRulesScreen() }
                        composable("receipts") { ReceiptsScreen() }
                        composable("help") { HelpScreen() }
                        composable("about") { AboutScreen() }
                    }
                }
            }
        }
    }
}
