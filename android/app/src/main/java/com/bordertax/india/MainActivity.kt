package com.bordertax.india

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bordertax.india.data.DemoData
import com.bordertax.india.data.ReceiptStore
import com.bordertax.india.data.TaxCalculator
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
        // UI-test hooks (adb): `am start ... --es start_route calculator --es demo_rc GJ01AB1234
        // --ez demo_quote true --ez demo_webview true` — kisi bhi screen par seedha launch.
        // demo_quote: Car GJ01AB1234 -> Maharashtra 7 din ka ₹1,750 estimate Result par.
        // demo_rc + challan route: e-Challan WebView seedha khulta hai.
        // demo_webview + result route: Pay Tax WebView seedha khulta hai.
        // Normal launch (koi extra nahi) par sab kuch pehle jaisa hi rehta hai.
        val startRoute = intent.getStringExtra("start_route") ?: "home"
        val demoQuote = intent.getBooleanExtra("demo_quote", false)
        val demoRc = intent.getStringExtra("demo_rc")
        val demoWebView = intent.getBooleanExtra("demo_webview", false)
        setContent { BorderTaxApp(startRoute, demoQuote, demoRc, demoWebView) }
    }

    // UI-test fix (round 2 se seekha): `am start` jab activity pehle se top par hai
    // to naya instance NAHI banata — intent isi instance ke onNewIntent() me aata hai.
    // Bina iske har shot Home par hi atak jata tha. recreate() se onCreate naye
    // extras ke saath dobara chalta hai (process warm rehta hai, fast hai).
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        recreate()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BorderTaxApp(
    startRoute: String = "home",
    demoQuote: Boolean = false,
    demoRc: String? = null,
    demoWebView: Boolean = false
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedVehicle by remember { mutableStateOf<VehicleInfo?>(demoRc?.let { DemoData.lookupVehicle(it) }) }
    var currentQuote by remember {
        mutableStateOf<TaxQuote?>(
            if (demoQuote) TaxCalculator.calculate(
                DemoData.demoVehicles["GJ01AB1234"]!!, "Gujarat", "Maharashtra", 7
            ) else null
        )
    }
    val startDestination = if (startRoute in setOf(
            "home", "rc", "calculator", "result", "challan", "rules", "receipts", "help", "about"
        )
    ) startRoute else "home"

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
        // FIX (drawer bug, Nik ka video): Challan/Pay Tax WebView me neeche
        // scroll karte hi left drawer khud khul jata tha — ModalNavigationDrawer
        // ki swipe gesture WebView/scroll ke touch se takra rahi thi. Swipe
        // gesture poori band: drawer sirf hamburger (☰) button se khulta hai,
        // aur band hota hai item tap / scrim tap se. Koi screen par scroll se
        // drawer nahi khulna chahiye.
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = false,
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
                    // FIX (UI test, text 200%): TopAppBar ki fixed 64dp height subtitle
                    // "Smart Vehicle Tax Calculator" ko kaat deti thi — ye custom navy
                    // header content ke saath bada hota hai, kuch clip nahi hota.
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Navy)
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = Color.White)
                        }
                        Column {
                            Text("BorderTax India", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                            Text("Smart Vehicle Tax Calculator", color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                        }
                    }
                },
                containerColor = Color(0xFFF2F5FA)
            ) { innerPadding ->
                Box(Modifier.padding(innerPadding).background(Color(0xFFF2F5FA))) {
                    NavHost(navController = navController, startDestination = startDestination) {
                        composable("home") { HomeScreen { navController.navigate(it) } }
                        composable("rc") {
                            RcSearchScreen(initialRc = demoRc ?: "", autoSearch = demoRc != null) { v ->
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
                                    showWebViewInitially = demoWebView,
                                    onBackHome = { navController.navigate("home") { popUpTo("home") { inclusive = false } } },
                                    onViewRules = { navController.navigate("rules") }
                                )
                            } ?: HomeScreen { navController.navigate(it) }
                        }
                        composable("challan") {
                            ChallanScreen(initialRc = demoRc ?: "", autoSearch = demoRc != null)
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
