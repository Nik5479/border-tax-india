package com.bordertax.india.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf

/**
 * Session receipts, persisted to SharedPreferences as a simple
 * pipe-separated format (no extra dependency, no server, no account).
 * Format per line: id|type|title|rc|amount|date|txn|validFrom|validTo
 * DEMO receipts only — never a real govt receipt.
 */
object ReceiptStore {
    private const val PREFS = "bordertax_receipts"
    private const val KEY = "receipts_v1"

    val receipts = mutableStateListOf<Receipt>()

    fun add(receipt: Receipt) {
        receipts.add(0, receipt)
    }

    fun load(context: Context) {
        if (receipts.isNotEmpty()) return
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, "") ?: ""
        if (raw.isBlank()) {
            // Mockup jaisi 3 demo receipts, pehli baar seed karo (My Receipts screen mockup jaisi dikhe).
            receipts.addAll(
                listOf(
                    Receipt("BTD/2026/175001", ReceiptType.TAX, "Border Tax — Maharashtra (7 Days)", "GJ01AB1234", 1750, "06 Dec 2026", "DEMO175001", "06 Dec 2026", "13 Dec 2026"),
                    Receipt("BTD/2026/125002", ReceiptType.TAX, "Border Tax — Rajasthan (7 Days)", "GJ01AB1234", 1250, "28 Nov 2026", "DEMO125002", "28 Nov 2026", "05 Dec 2026"),
                    Receipt("BTD/2026/210003", ReceiptType.TAX, "Border Tax — Gujarat (7 Days)", "GJ01AB1234", 2100, "15 Nov 2026", "DEMO210003", "15 Nov 2026", "22 Nov 2026")
                )
            )
            save(context)
            return
        }
        raw.lines().forEach { line ->
            val p = line.split("|")
            if (p.size >= 9) {
                runCatching {
                    receipts.add(
                        Receipt(
                            id = p[0],
                            type = ReceiptType.valueOf(p[1]),
                            title = p[2],
                            rcNumber = p[3],
                            amount = p[4].toInt(),
                            date = p[5],
                            transactionId = p[6],
                            validFrom = p[7],
                            validTo = p[8]
                        )
                    )
                }
            }
        }
    }

    fun save(context: Context) {
        val raw = receipts.joinToString("\n") {
            listOf(
                it.id, it.type.name, it.title, it.rcNumber,
                it.amount.toString(), it.date, it.transactionId,
                it.validFrom, it.validTo
            ).joinToString("|")
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, raw).apply()
    }

    fun addAndSave(context: Context, receipt: Receipt) {
        add(receipt)
        save(context)
    }

    fun clear(context: Context) {
        receipts.clear()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(KEY).apply()
    }
}
