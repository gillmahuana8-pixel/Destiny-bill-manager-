package com.destiny.billmanager

import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class Bill(
    val id: Long,
    val vehicle: String,
    val sender: String,
    val mobile: String,
    val eravana: String,
    val amount: String,
    val recipient: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DestinyApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestinyApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("destiny_bills", 0) }
    var bills by remember { mutableStateOf(loadBills(prefs.getString("bills", "[]") ?: "[]")) }
    var editing by remember { mutableStateOf<Bill?>(null) }
    var adding by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }

    fun persist(list: List<Bill>) {
        bills = list
        prefs.edit().putString("bills", JSONArray().apply {
            list.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id); put("vehicle", b.vehicle); put("sender", b.sender)
                    put("mobile", b.mobile); put("eravana", b.eravana)
                    put("amount", b.amount); put("recipient", b.recipient)
                })
            }
        }.toString()).apply()
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF2A75BB),
        secondary = androidx.compose.ui.graphics.Color(0xFF00B894))) {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Destiny Bill Manager") }) },
            floatingActionButton = { FloatingActionButton(onClick = { editing = null; adding = true }) { Text("+") } }
        ) { padding ->
            Column(Modifier.padding(padding).padding(16.dp)) {
                OutlinedTextField(value = search, onValueChange = { search = it },
                    label = { Text("Search vehicle / recipient") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                Text("Saved Bills: ${bills.size}", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(bills.filter {
                        it.vehicle.contains(search, true) || it.recipient.contains(search, true) ||
                        it.sender.contains(search, true)
                    }, key = { it.id }) { bill ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text("Vehicle: ${bill.vehicle}", style = MaterialTheme.typography.titleMedium)
                                Text("Amount: ₹${bill.amount}")
                                Text("Sender: ${bill.sender}  •  Recipient: ${bill.recipient}")
                                Text("Mobile: ${bill.mobile}  •  E-Ravana: ${bill.eravana}")
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { editing = bill; adding = true }) { Text("Edit") }
                                    TextButton(onClick = { persist(bills.filterNot { it.id == bill.id }) }) { Text("Delete") }
                                    TextButton(onClick = { shareBillPdf(context, bill) }) { Text("PDF / Share") }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (adding) {
            BillDialog(
                initial = editing,
                onDismiss = { adding = false },
                onSave = { updated ->
                    val next = if (editing == null) bills + updated
                    else bills.map { if (it.id == updated.id) updated else it }
                    persist(next); adding = false
                }
            )
        }
    }
}

@Composable
fun BillDialog(initial: Bill?, onDismiss: () -> Unit, onSave: (Bill) -> Unit) {
    var vehicle by remember { mutableStateOf(initial?.vehicle ?: "") }
    var sender by remember { mutableStateOf(initial?.sender ?: "") }
    var mobile by remember { mutableStateOf(initial?.mobile ?: "") }
    var eravana by remember { mutableStateOf(initial?.eravana ?: "") }
    var amount by remember { mutableStateOf(initial?.amount ?: "") }
    var recipient by remember { mutableStateOf(initial?.recipient ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Bill" else "Edit Bill") },
        text = {
            Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Field("Vehicle number", vehicle) { vehicle = it }
                Field("Sender name", sender) { sender = it }
                Field("Mobile number", mobile) { mobile = it }
                Field("E-Ravana number", eravana) { eravana = it }
                Field("Amount (₹)", amount) { amount = it }
                Field("Recipient", recipient) { recipient = it }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (vehicle.isNotBlank() && amount.isNotBlank()) {
                    onSave(Bill(initial?.id ?: System.currentTimeMillis(), vehicle, sender, mobile,
                        eravana, amount, recipient))
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun Field(label: String, value: String, change: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = change, label = { Text(label) },
        modifier = Modifier.fillMaxWidth(), singleLine = true)
}

fun loadBills(raw: String): List<Bill> = try {
    val arr = JSONArray(raw)
    (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        Bill(o.optLong("id"), o.optString("vehicle"), o.optString("sender"),
            o.optString("mobile"), o.optString("eravana"), o.optString("amount"),
            o.optString("recipient"))
    }
} catch (_: Exception) { emptyList() }

fun shareBillPdf(context: android.content.Context, bill: Bill) {
    try {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val paint = Paint().apply { textSize = 18f }
        val lines = listOf("DESTINY BILL", "Vehicle: ${bill.vehicle}", "Sender: ${bill.sender}",
            "Mobile: ${bill.mobile}", "E-Ravana: ${bill.eravana}", "Amount: Rs. ${bill.amount}",
            "Recipient: ${bill.recipient}")
        lines.forEachIndexed { index, line -> page.canvas.drawText(line, 48f, 80f + index * 42f, paint) }
        doc.finishPage(page)
        val file = File(context.cacheDir, "Destiny-Bill-${bill.id}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context, context.packageName + ".provider", file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"; putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share bill PDF"))
    } catch (e: Exception) {
        android.widget.Toast.makeText(context, "PDF error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
    }
}
