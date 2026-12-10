# BorderTax India — Android App (DEMO)

**Sirf Android. iOS is project me nahi hai — Nik ke update ke hisab se iOS / Swift bilkul drop kar diya gaya hai.**

Navy blue header, tricolor logo, orange buttons — wahi BorderTax India mockup design. Home screen: **"Travel Across India Without Worry!"**

## Kya hai ye app? (Demo vs Real)

| Cheez | Is app me |
|---|---|
| Border tax calculation | **DEMO rates** — har jagah "Demo / Estimated" likha hai |
| Payment (UPI / Card / NetBanking) | **DEMO only** — koi real paisa nahi kat-ta, koi real gateway nahi hai |
| Receipt | **PAID · DEMO** receipt — sarkari receipt nahi hai |
| Challan check | **DEMO challan list** — real check official portal par |
| Real tax payment | App ke andar **nahi** — button se official Parivahan portal khulta hai: https://parivahan.gov.in/ → Online Services → Checkpost Tax (direct Checkpost link official site block karta hai, 2026-12-10 phone test) |
| Real challan check | App ke andar **nahi** — button se official Parivahan portal khulta hai: https://parivahan.gov.in/ → Online Services → e-Challan (direct e-Challan link datacenter/emulator IP se load nahi hota) |

**Koi real govt API, koi API key, koi payment gateway is app me nahi hai.**

## Screens (9)

1. **Home** — hero card + mockup wale 6 tiles (RC Search, Tax Calculator, State Rules, My Receipts, Help, About) + hamburger menu (drawer me Challan Check bhi hai) — mockup jaisa hi
2. **RC Search** — RC number dalo, demo vehicle details auto-fill
3. **Tax Calculator** — vehicle, From State, To State, Duration (1 / 7 / 30 / 365 din)
4. **Tax Result** — pura hisaab (rate × din, discount, ₹150 fee), validity dates, Demo Pay + Real Pay button
5. **Challan Check** — demo pending/paid challan, total pending, demo challan payment, official e-Challan link
6. **State Rules** — 10 states ke demo per-day rates, search ke saath
7. **My Receipts** — demo receipts ki list, phone par SharedPreferences me save hoti hai
8. **Help & Support** — FAQs + official portal links
9. **About** — "Drive Freely. Travel Easily."

## Demo data

- **Demo vehicles:** Truck `GJ05CT4521`, Taxi `GJ01TX8890`, Bus `GJ01BU1234`, Car (Sedan) `GJ01AB1234`. Koi aur RC dalo to bhi deterministic demo details ban jati hain.
- **Demo states (10):** Gujarat, Maharashtra, Rajasthan, Madhya Pradesh, Uttar Pradesh, Delhi, Punjab, Haryana, Karnataka, Tamil Nadu.
- **Tax formula (demo):** Commercial (Truck / Taxi / Bus): `total = (perDay × days) − discount + ₹150 fee`
  Discount: 7 din = 10%, 30 din = 15%, 365 din = 20%, 1 din = 0%.
  Example: Truck → Maharashtra, 7 din: ₹850 × 7 = ₹5,950 − ₹595 + ₹150 = **₹5,505**.
- **Private Car (Sedan) — flat rate (mockup jaisa):** `total = perDay × days` (koi discount / fee nahi).
  Mockup example: Car → Maharashtra, 7 din: ₹250 × 7 = **₹1,750**.
- **My Receipts — mockup wali 3 demo receipts pehle se seeded:** ₹1,750 (06 Dec 2026), ₹1,250 (28 Nov 2026), ₹2,100 (15 Nov 2026).
- **Demo challans:** `GJ01AB1234` par ₹1,000 pending (over-speeding) + ₹500 paid; `GJ05CT4521` par ₹2,000 pending (overloading); `GJ01TX8890` par ₹500 pending.

## Tech

- **Language:** Kotlin, **UI:** Jetpack Compose (Material 3), **Nav:** Navigation Compose
- **Package:** `com.bordertax.india`, **minSdk 24, targetSdk 34, compileSdk 34**
- **Storage:** Receipts phone par SharedPreferences me (in-memory list + save). Koi server / account nahi.
- **Signing:** Debug signing hi use hoti hai. Release keystore abhi **nahi** banaya gaya.

## APK kaise banaye — 2 tareeke

### Tareeka 1 — GitHub Actions (sabse aasan, PC / Android Studio nahi chahiye)

1. Is `android/` folder ko GitHub repo me push karo (branch `main`).
2. GitHub par repo kholo → **Actions** tab → workflow **"Build Debug APK"** chalega.
3. Workflow khatam hone par **Artifacts** me `BorderTax-India-debug-apk` milega — usme `app-debug.apk` download karo.
4. APK ko phone me install karo (pehle purana version ho to uninstall karo, debug key alag ho sakti hai).

Workflow file: `.github/workflows/build-apk.yml` (repo root par — GitHub Actions sirf root `.github/workflows` se workflow chalata hai)
— Java 17 (Temurin), Gradle wrapper, `./gradlew assembleDebug`, APK artifact upload (30 din retention).

### Tareeka 2 — Android Studio (apne computer par)

1. Android Studio kholo → **Open** → `android/` folder chuno.
2. Gradle sync hone do (pehli baar internet chahiye — dependencies download hongi).
3. Menu: **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
4. APK yahan milega: `android/app/build/outputs/apk/debug/app-debug.apk`

> Is Linux VM par Java / Android SDK nahi hai, isliye yahan APK build nahi ho sakta — APK GitHub Actions se ya Android Studio se banega.

## Project structure

```
android/
├── .github/workflows/build-apk.yml   # CI: push par debug APK banata hai
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat             # Gradle wrapper (8.7)
├── gradle/wrapper/
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/bordertax/india/
        │   ├── MainActivity.kt                  # NavHost + drawer + top bar
        │   ├── data/
        │   │   ├── Models.kt                    # Vehicle, TaxQuote, Challan, Receipt
        │   │   ├── DemoData.kt                  # Demo vehicles, states, rates, challans
        │   │   ├── TaxCalculator.kt             # Demo tax formula + receipt/txn IDs
        │   │   └── ReceiptStore.kt              # Receipts (SharedPreferences)
        │   └── ui/
        │       ├── theme/Theme.kt               # Navy / Orange colours
        │       ├── components/Common.kt         # Buttons, tiles, DemoBanner, ReceiptCard
        │       ├── components/PaymentSheet.kt   # Demo UPI/Card/NetBanking sheet
        │       └── screens/
        │           ├── HomeScreen.kt
        │           ├── RcSearchScreen.kt
        │           ├── TaxCalculatorScreen.kt
        │           ├── TaxResultScreen.kt
        │           ├── ChallanScreen.kt
        │           ├── StateRulesScreen.kt
        │           ├── ReceiptsScreen.kt
        │           ├── HelpScreen.kt
        │           └── AboutScreen.kt
        └── res/values/strings.xml, themes.xml
```

## Agla step (Nik ke liye)

1. `android/` ko GitHub repo me push karo.
2. Actions tab se APK download karo aur phone par test karo.
3. Agar rates real karne hain to official portal ka rate table batana — demo rates ko real rates se replace kar denge (phir bhi payment official portal par hi hoga).

## Disclaimer

Ye DEMO app hai. Ye Bharat Sarkar, MoRTH, NIC ya Parivahan se affiliated nahi hai. Koi bhi amount pay karne se pehle official portal par confirm karo.
