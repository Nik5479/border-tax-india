package com.bordertax.india.ui.screens

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.bordertax.india.data.DemoData
import com.bordertax.india.ui.components.SecondaryButton
import com.bordertax.india.ui.theme.Navy

/**
 * Official Parivahan portal, app ke ANDAR WebView me.
 * Bahar browser / ACTION_VIEW intent kabhi nahi — user app me hi rehta hai.
 *
 * TAX: pehle https://vahan.parivahan.gov.in/checkpost, load fail ho to
 * fallback https://services.parivahan.gov.in/checkpostv4 (dono URLs code me hain).
 * CHALLAN: https://echallan.parivahan.gov.in (koi fallback URL nahi hai).
 *
 * RC number: page load ke baad JS injection se number field bharne ki koshish
 * hoti hai (common input selectors). Site field na de / block kare to status
 * line saaf batati hai aur "Copy RC" se copy-paste fallback milta hai —
 * koi silent fail nahi. Captcha aur chassis ke aakhri 5 digit official site
 * ki security hai — wo user ko khud bharne honge, app unhe kabhi nahi bharti.
 *
 * Portal load notes (2026-12-10, curl se verify):
 * - echallan.parivahan.gov.in aur vahan.parivahan.gov.in/checkpost TLS ke
 *   baad "Empty reply from server" dete hain (datacenter IP se) — emulator
 *   par bhi load fail hota hai; ye server-side block/flakiness hai, app bug
 *   nahi. Error screen + Retry sahi dikhta hai.
 * - services.parivahan.gov.in/checkpostv4 200 OK deta hai (Angular SPA
 *   "CheckPost V4.8.3") — TAX fallback wahi hai.
 * - API 29 emulator ka system WebView purana hai; modern SPA render karane
 *   ke liye modern Chrome UA + mixed-content allow set hai.
 */
enum class Portal(
    val title: String,
    val primaryUrl: String,
    val fallbackUrl: String?
) {
    CHALLAN(
        title = "Challan Check — Official Portal",
        primaryUrl = DemoData.ECHALLAN_URL,
        fallbackUrl = null
    ),
    TAX(
        title = "Pay Tax — Official Portal",
        primaryUrl = DemoData.CHECKPOST_URL,
        fallbackUrl = DemoData.CHECKPOST_V4_URL
    )
}

private enum class PrefillState { PENDING, FOUND, NOT_FOUND }

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewScreen(
    portal: Portal,
    rcNumber: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val rc = rcNumber.trim().uppercase()
    // Plain holder, not state: factory runs during composition, state assign
    // wahan allowed nahi. Back button click time par current value padhta hai.
    val webViewHolder = remember { object { var webView: WebView? = null } }
    var loading by remember { mutableStateOf(true) }
    var progress by remember { mutableStateOf(0) }
    var loadFailed by remember { mutableStateOf(false) }
    var triedFallback by remember { mutableStateOf(false) }
    var prefill by remember { mutableStateOf(PrefillState.PENDING) }
    var prefillRetried by remember { mutableStateOf(false) }
    var currentUrl by remember { mutableStateOf(portal.primaryUrl) }

    // RC prefill koshish — Parivahan pages SPA hain (Angular), form aksar
    // onPageFinished ke baad render hota hai. Isliye NOT_FOUND par ek baar
    // 4s baad dobara try karo; phir bhi na mile to Copy RC fallback dikhta hai.
    // (Local fun — recursive retry ke liye; val-lambda self-reference
    // Kotlin me unresolved rehta hai.)
    fun attemptPrefill(view: WebView?) {
        if (rc.isBlank()) return
        // Parivahan pages React/Angular hain — native setter +
        // input/change events ke bina value register nahi hoti.
        val js = "(function(){var rc='" + rc + "';" +
            "var sels=[\"input[name*='regn' i]\",\"input[id*='regn' i]\"," +
            "\"input[placeholder*='egistration' i]\",\"input[placeholder*='Vehicle' i]\"," +
            "\"input[name*='vehicle' i]\",\"input[id*='vehicle' i]\"," +
            "\"input[type='text']\"];" +
            "for(var i=0;i<sels.length;i++){" +
            "try{var els=document.querySelectorAll(sels[i]);" +
            "for(var j=0;j<els.length;j++){var el=els[j];" +
            "if(el.offsetParent!==null&&!el.disabled&&!el.readOnly){" +
            "var setter=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value').set;" +
            "setter.call(el,rc);" +
            "el.dispatchEvent(new Event('input',{bubbles:true}));" +
            "el.dispatchEvent(new Event('change',{bubbles:true}));" +
            "return 'FOUND';}}}catch(e){}}" +
            "return 'NOT_FOUND';})()"
        view?.evaluateJavascript(js) { result ->
            val found = result?.contains("FOUND") == true &&
                result.contains("NOT_FOUND").not()
            prefill = if (found) PrefillState.FOUND else PrefillState.NOT_FOUND
            if (!found && !prefillRetried) {
                prefillRetried = true
                view?.postDelayed({ attemptPrefill(view) }, 4000)
            }
        }
    }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        // Top bar: Back (WebView back, nahi to screen back) + title + Copy RC.
        // FIX (webview shots): lamba title 320px par 2 line lekar "Copy RC" ko
        // screen se bahar dhakel deta tha — title 1 line + ellipsis, Copy RC
        // compact rakho taaki dono hamesha dikhein.
        Row(
            modifier = Modifier.fillMaxWidth().background(Navy).padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                val wv = webViewHolder.webView
                if (wv != null && wv.canGoBack()) wv.goBack() else onBack()
            }) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                portal.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            // FIX (webview shots round 2): IconButton apne 48dp touch-target me
            // "Copy RC" text ko clip kar deta tha ("Copy" dikha, "RC" kata) —
            // plain clickable Text lo, jo content jitna chauda hota hai.
            if (rc.isNotBlank()) {
                Text(
                    "Copy RC", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1,
                    modifier = Modifier
                        .clickable {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("RC number", rc))
                            Toast.makeText(context, "RC $rc copied — portal ke field me paste karein", Toast.LENGTH_LONG).show()
                        }
                        .padding(horizontal = 12.dp, vertical = 14.dp)
                )
            }
        }
        Text(
            "Official Parivahan portal — app ke andar khul raha hai",
            fontSize = 12.sp, color = Color.Gray,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
        )
        if (loading) {
            LinearProgressIndicator(
                progress = { if (progress > 0) progress / 100f else 0f },
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (loadFailed) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                    "Official portal load nahi hua (${currentUrl}). Internet check karein ya Retry dabayein.",
                    fontSize = 14.sp, color = Color.Red
                )
                Spacer(Modifier.height(12.dp))
                SecondaryButton("Retry — Official Portal") {
                    loadFailed = false
                    triedFallback = false
                    webViewHolder.webView?.loadUrl(portal.primaryUrl)
                }
            }
        } else {
            // FIX (webview shots): result WebView shot me WebView ka safed area
            // top bar + note ko dhak raha tha — AndroidView ko Box me band karke
            // explicit bounds + clipToBounds do, taaki WebView apni jagah se
            // bahar kabhi na nikle.
            Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            // Purane system WebView (API 29 emulator) par modern
                            // Parivahan SPA render ho sake — modern Chrome UA.
                            settings.userAgentString = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.6099.144 Mobile Safari/537.36"
                            // Govt portals ke HTTP sub-resources block na hon.
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                }
                            }
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    loading = true
                                    loadFailed = false
                                    if (url != null) currentUrl = url
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    loading = false
                                    attemptPrefill(view)
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame != true) return
                                    // TAX fallback: primary fail ho to checkpostv4 try karo.
                                    val fb = portal.fallbackUrl
                                    if (fb != null && !triedFallback) {
                                        triedFallback = true
                                        view?.loadUrl(fb)
                                    } else {
                                        loading = false
                                        loadFailed = true
                                    }
                                }
                            }
                            loadUrl(portal.primaryUrl)
                            webViewHolder.webView = this
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        // Bottom note — hamesha dikhta hai, WebView ke neeche.
        Column(Modifier.fillMaxWidth().background(Color(0xFFFFF3D6)).padding(10.dp)) {
            Text(
                "Captcha aur chassis ke aakhri 5 digit aapko khud bharne honge — ye official site ki security hai.",
                fontSize = 12.sp, color = Navy, fontWeight = FontWeight.SemiBold
            )
            if (rc.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                val prefillText = when (prefill) {
                    PrefillState.PENDING -> "RC number bharne ki koshish ho rahi hai…"
                    PrefillState.FOUND -> "RC number field me bhar diya gaya — check karke aage badhein."
                    PrefillState.NOT_FOUND -> "RC number field auto-fill nahi hua — upar 'Copy RC' se copy karke field me paste karein."
                }
                Text(prefillText, fontSize = 12.sp, color = Navy)
            }
            Text("RC: $rc", fontSize = 12.sp, color = Color.Gray)
        }
    }
}
