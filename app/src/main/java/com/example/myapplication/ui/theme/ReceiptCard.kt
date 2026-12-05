package com.example.myapplication

import androidx.compose.runtime.Composable
import com.example.myapplication.data.ReceiptEntity
import com.example.myapplication.data.ReceiptItemEntity
import com.example.myapplication.data.RetailerTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.Surface
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.ReceiptParser
import com.example.myapplication.data.displayDetails
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.foundation.combinedClickable



@Composable
fun ReceiptCard(
    receipt: ReceiptEntity,
    receiptProducts: List<ReceiptItemEntity>,
    theme: RetailerTheme,
    expanded: Boolean,
    onExpandToggle: () -> Unit,
    onLongPress: () -> Unit = {},
    onShare: () -> Unit,
    onDelete: () -> Unit,
    selectionMode: Boolean,
    selected: Boolean,
    onSelectionChange: (Boolean) -> Unit,
    isNew: Boolean = false
) {

    // ============================================================
    // RECEIPT CARD - LOCAL UI STATE
    // ============================================================

    val showDeleteDialog = remember {
        mutableStateOf(false)
    }

    // ============================================================
    // RECEIPT CARD - STRUCTURED PRODUCT DATA
    // ============================================================

    // Physical units are whole numbers. Measured/weighted purchases count as one
    // item while their actual decimal quantity remains stored for price history.
    val receiptItemCount = if (receiptProducts.isNotEmpty()) {
        receiptProducts.sumOf { item ->
            val measured = item.unit?.trim()?.lowercase() in
                setOf("kg", "g", "gram", "grams", "l", "ml")
            val qty = item.quantity ?: 1.0
            if (measured || !qty.isFinite() || qty <= 0.0 || qty % 1.0 != 0.0) 1
            else qty.toInt().coerceAtLeast(1)
        }.toString()
    } else (receipt.itemCount ?: 0).toString()

    // ============================================================
    // RECEIPT CARD - MAIN CARD
    // ============================================================

    Card(
        colors = CardDefaults.cardColors(
            containerColor = theme.accentColor
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .combinedClickable(
                onClick = {
                    if (selectionMode) {
                        onSelectionChange(!selected)
                    } else {
                        onExpandToggle()
                    }
                },
                onLongClick = {
                    onLongPress()
                }
            )
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            // ====================================================
            // RECEIPT CARD - SELECTION MODE
            // ====================================================

            if (selectionMode) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Checkbox(
                        checked = selected,
                        onCheckedChange = { checked ->
                            onSelectionChange(checked)
                        }
                    )

                    Text(
                        text =
                            if (selected)
                                "Selected"
                            else
                                "Select"
                    )
                }

                Spacer(
                    modifier = Modifier.height(8.dp)
                )
            }

            // ====================================================
            // RECEIPT CARD - RETAILER
            // ====================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                text =
                    receipt.storeName
                        ?.takeIf { it.isNotBlank() }
                        ?: theme.retailerName,
                style = MaterialTheme.typography.headlineSmall,
                color = theme.headerColor
            )
                if (isNew) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text(
                            text = "NEW",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            // ====================================================
            // RECEIPT CARD - DATE
            // ====================================================

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "📅",
                    color = theme.headerColor
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text =
                        receipt.receiptDate
                            ?: "Unknown"
                )
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

// ====================================================
// RECEIPT CARD - RECEIPT SOURCE
// ====================================================

            val receiptSourceLabel =
                when (receipt.receiptSource) {

                    "IN_STORE" ->
                        "In-store"

                    "CLICK_AND_COLLECT" ->
                        "Click & Collect"

                    "DELIVERY" ->
                        "Delivery"

                    else ->
                        null
                }

            if (receiptSourceLabel != null) {

                Text(
                    text = receiptSourceLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.headerColor
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )
            }

// ====================================================
// RECEIPT CARD - ITEM COUNT AND TOTAL
// ====================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "🛒"
                    )

                    Spacer(
                        modifier = Modifier.width(6.dp)
                    )

                    Text(
                        text = "Items: $receiptItemCount"
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "💰",
                        color = theme.headerColor
                    )

                    Spacer(
                        modifier = Modifier.width(6.dp)
                    )

                    Text(
                        text =
                            receipt.totalAmount
                                ?.let {
                                    "$%.2f".format(it)
                                }
                                ?: "-"
                    )
                }
            }

            // ====================================================
            // RECEIPT CARD - EXPAND / COLLAPSE CONTROL
            // ====================================================

            Text(
                text =
                    if (expanded)
                        "▲ Hide ${receiptProducts.size} products"
                    else
                        "▼ ${receiptProducts.size} products recognised",
                color = theme.headerColor,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .clickable {
                        onExpandToggle()
                    }
                    .padding(top = 8.dp)
                    .align(Alignment.End)
            )

            // ====================================================
            // RECEIPT CARD - EXPANDED PRODUCT LIST
            // ====================================================

            if (expanded) {

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                if (receiptProducts.isNotEmpty()) {

                    receiptProducts.forEach { item ->

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {

                            Text(
                                text = item.productName,
                                style = MaterialTheme.typography.bodyLarge
                            )

                            Spacer(
                                modifier = Modifier.height(2.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween
                            ) {

                                val details =
                                    buildList {

                                        item.quantity?.let {
                                            add("Qty: $it")
                                        }

                                        item.unit?.let {
                                            if (it.isNotBlank()) {
                                                add(it)
                                            }
                                        }
                                    }
                                        .joinToString("  •  ")

                                Text(
                                    text = details,
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Text(
                                    text =
                                        item.totalPrice
                                            ?.let {
                                                "$%.2f".format(it)
                                            }
                                            ?: item.unitPrice
                                                ?.let {
                                                    "$%.2f".format(it)
                                                }
                                            ?: "",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

// =================================================
// RECEIPT CARD - SHARE / DELETE RECEIPT
// =================================================

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "Share receipt",
                        color = theme.headerColor,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.clickable {
                            onShare()
                        }
                    )

                    Text(
                        text = "Delete receipt",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.clickable {
                            showDeleteDialog.value = true
                        }
                    )
                }

                // =================================================
                // RECEIPT CARD - DELETE CONFIRMATION
                // =================================================

                if (showDeleteDialog.value) {

                    AlertDialog(
                        onDismissRequest = {
                            showDeleteDialog.value = false
                        },
                        title = {
                            Text(
                                text = "Delete Receipt"
                            )
                        },
                        text = {
                            Text(
                                text =
                                    "Delete this receipt and its associated purchase history?"
                            )
                        },
                        confirmButton = {

                            Button(
                                onClick = {
                                    showDeleteDialog.value = false
                                    onDelete()
                                }
                            ) {
                                Text(
                                    text = "Delete"
                                )
                            }
                        },
                        dismissButton = {

                            Button(
                                onClick = {
                                    showDeleteDialog.value = false
                                }
                            ) {
                                Text(
                                    text = "Cancel"
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

