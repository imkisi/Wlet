package com.example.wlet.ui.savings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wlet.data.local.entities.SavingTarget
import com.example.wlet.ui.FinanceViewModel
import com.example.wlet.ui.theme.RobotoMono
import com.example.wlet.ui.util.formatCurrency
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingTargetsScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit = {}
) {
    val savingTargets by viewModel.allSavingTargets.collectAsState(initial = emptyList())
    val currencyCode by viewModel.currency.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var targetToEdit by remember { mutableStateOf<SavingTarget?>(null) }
    var targetToContribute by remember { mutableStateOf<SavingTarget?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Saving Targets", fontFamily = RobotoMono) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    targetToEdit = null
                    showAddDialog = true
                },
                containerColor = Color(0xFF2196F3)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Saving Target", tint = Color.White)
            }
        },
        containerColor = Color(0xFFF0ECE9)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (savingTargets.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No saving targets yet. Tap + to add one!",
                        fontFamily = RobotoMono,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 140.dp, top = 16.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(savingTargets, key = { it.id }) { target ->
                        SavingTargetCard(
                            target = target,
                            currencyCode = currencyCode,
                            onContribute = { targetToContribute = target },
                            onEdit = {
                                targetToEdit = target
                                showAddDialog = true
                            },
                            onDelete = { viewModel.deleteSavingTarget(target) }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AddEditSavingTargetDialog(
                target = targetToEdit,
                onDismiss = { showAddDialog = false },
                onSave = { title, targetAmount, deadline ->
                    if (targetToEdit == null) {
                        viewModel.insertSavingTarget(
                            SavingTarget(
                                title = title,
                                targetAmount = targetAmount,
                                currentAmount = 0.0,
                                deadlineDate = deadline
                            )
                        )
                    } else {
                        viewModel.updateSavingTarget(
                            targetToEdit!!.copy(
                                title = title,
                                targetAmount = targetAmount,
                                deadlineDate = deadline
                            )
                        )
                    }
                    showAddDialog = false
                }
            )
        }

        if (targetToContribute != null) {
            ContributeDialog(
                target = targetToContribute!!,
                currencyCode = currencyCode,
                onDismiss = { targetToContribute = null },
                onAddFunds = { amount ->
                    viewModel.addFundsToSavingTarget(targetToContribute!!, amount)
                    targetToContribute = null
                }
            )
        }
    }
}

@Composable
fun SavingTargetCard(
    target: SavingTarget,
    currencyCode: String,
    onContribute: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val progress = if (target.targetAmount > 0) (target.currentAmount / target.targetAmount).coerceIn(0.0, 1.0).toFloat() else 0f
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val deadlineStr = if (target.deadlineDate > 0) dateFormatter.format(Date(target.deadlineDate)) else "No deadline"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Savings, contentDescription = null, tint = Color(0xFF2196F3))
                    Text(
                        text = target.title,
                        fontFamily = RobotoMono,
                        fontWeight = Bold,
                        fontSize = 18.sp
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${formatCurrency(target.currentAmount, currencyCode)} saved",
                    fontFamily = RobotoMono,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                Text(
                    text = "Goal: ${formatCurrency(target.targetAmount, currencyCode)}",
                    fontFamily = RobotoMono,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Blue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFF2196F3),
                trackColor = Color(0xFFE0E0E0)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Deadline: $deadlineStr",
                    fontFamily = RobotoMono,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Button(
                    onClick = onContribute,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("+ Add Funds", fontFamily = RobotoMono, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun AddEditSavingTargetDialog(
    target: SavingTarget?,
    onDismiss: () -> Unit,
    onSave: (String, Double, Long) -> Unit
) {
    var title by remember { mutableStateOf(target?.title ?: "") }
    var targetAmountStr by remember { mutableStateOf(target?.targetAmount?.toLong()?.toString() ?: "") }
    var deadlineStr by remember { mutableStateOf(if (target?.deadlineDate != null && target.deadlineDate > 0) SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(target.deadlineDate)) else "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (target == null) "Add Saving Target" else "Edit Saving Target", fontFamily = RobotoMono) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Target Name", fontFamily = RobotoMono) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = targetAmountStr,
                    onValueChange = { targetAmountStr = it },
                    label = { Text("Target Amount", fontFamily = RobotoMono) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = deadlineStr,
                    onValueChange = { deadlineStr = it },
                    label = { Text("Deadline (YYYY-MM-DD optional)", fontFamily = RobotoMono) },
                    singleLine = true
                )
                if (errorMessage != null) {
                    Text(text = errorMessage!!, color = Color.Red, fontSize = 12.sp, fontFamily = RobotoMono)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = targetAmountStr.toDoubleOrNull()
                if (title.isBlank() || amt == null || amt <= 0) {
                    errorMessage = "Please enter valid title and amount."
                    return@Button
                }
                var deadlineMillis = 0L
                if (deadlineStr.isNotBlank()) {
                    try {
                        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(deadlineStr)
                        if (date != null) deadlineMillis = date.time
                    } catch (e: Exception) {
                        errorMessage = "Invalid date format. Use YYYY-MM-DD."
                        return@Button
                    }
                }
                onSave(title, amt, deadlineMillis)
            }) {
                Text("Save", fontFamily = RobotoMono)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", fontFamily = RobotoMono)
            }
        }
    )
}

@Composable
fun ContributeDialog(
    target: SavingTarget,
    currencyCode: String,
    onDismiss: () -> Unit,
    onAddFunds: (Double) -> Unit
) {
    var amountStr by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Funds to ${target.title}", fontFamily = RobotoMono) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Current saved: ${formatCurrency(target.currentAmount, currencyCode)}", fontFamily = RobotoMono)
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount to Add", fontFamily = RobotoMono) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                if (error) {
                    Text("Enter a valid amount", color = Color.Red, fontSize = 12.sp, fontFamily = RobotoMono)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amountStr.toDoubleOrNull()
                if (amt == null || amt <= 0) {
                    error = true
                } else {
                    onAddFunds(amt)
                }
            }) {
                Text("Add", fontFamily = RobotoMono)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", fontFamily = RobotoMono)
            }
        }
    )
}
