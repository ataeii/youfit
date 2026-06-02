package com.hadi.youfit

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.hadi.youfit.R

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetricsScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var metrics by remember { mutableStateOf<List<BodyMetric>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }
    var metricToDelete by remember { mutableStateOf<BodyMetric?>(null) }
    var isDeleting by remember { mutableStateOf(false) }

    // Load metrics from SessionManager
    LaunchedEffect(Unit) {
        isLoading = true
        metrics = sessionManager.getBodyMetrics()
        isLoading = false
        Log.d("MetricsScreen", "Loaded ${metrics.size} metrics locally")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("شاخص‌های بدن", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "افزودن")
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            // Background Image
            Image(
                painter = painterResource(id = R.drawable.bg_profile),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Dark Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFE8F5E9).copy(alpha = 0.94f))
            )

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (metrics.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "هنوز هیچ رکوردی ثبت نشده است",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "برای شروع دکمه + را بزنید",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(metrics, key = { it.id }) { metric ->
                        MetricItem(
                            metric = metric,
                            onDeleteClick = { metricToDelete = it }
                        )
                    }
                }
            }
        }
    }

    // Delete confirmation dialog
    metricToDelete?.let { metric ->
        AlertDialog(
            onDismissRequest = {
                if (!isDeleting) {
                    metricToDelete = null
                }
            },
            title = { Text("حذف رکورد", textAlign = TextAlign.Right) },
            text = {
                val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
                if (isDeleting) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("در حال حذف...", textAlign = TextAlign.Right)
                    }
                } else {
                    Text(
                        "آیا می‌خواهید رکورد ${dateFormat.format(Date(metric.date))} را حذف کنید؟",
                        textAlign = TextAlign.Right
                    )
                }
            },
            confirmButton = {
                if (!isDeleting) {
                    Button(
                        onClick = {
                            isDeleting = true
                            scope.launch {
                                try {
                                    sessionManager.deleteBodyMetric(metric.id)
                                    metrics = sessionManager.getBodyMetrics()
                                    snackbarHostState.showSnackbar("رکورد با موفقیت حذف شد")
                                } finally {
                                    isDeleting = false
                                    metricToDelete = null
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("حذف")
                    }
                }
            },
            dismissButton = {
                if (!isDeleting) {
                    TextButton(onClick = { metricToDelete = null }) {
                        Text("لغو")
                    }
                }
            }
        )
    }
    
    if (showAddDialog) {
        AddMetricDialog(
            onDismiss = { showAddDialog = false },
            onSave = { newMetric ->
                scope.launch {
                    sessionManager.saveBodyMetric(newMetric)
                    metrics = sessionManager.getBodyMetrics()
                    showAddDialog = false
                    snackbarHostState.showSnackbar("رکورد با موفقیت ذخیره شد")
                }
            }
        )
    }
}

@Composable
fun MetricItem(
    metric: BodyMetric,
    onDeleteClick: (BodyMetric) -> Unit
) {
    val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onDeleteClick(metric) },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "حذف",
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = dateFormat.format(Date(metric.date)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Right
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (metric.weight != null) {
                    MetricValue("وزن", "${metric.weight} kg")
                }
                if (metric.bodyFatPercentage != null) {
                    MetricValue("چربی", "${metric.bodyFatPercentage}%")
                }
                if (metric.muscleMass != null) {
                    MetricValue("عضله", "${metric.muscleMass} kg")
                }
                if (metric.waterPercentage != null) {
                    MetricValue("آب", "${metric.waterPercentage}%")
                }
            }
        }
    }
}

@Composable
fun MetricValue(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMetricDialog(
    onDismiss: () -> Unit,
    onSave: (BodyMetric) -> Unit
) {
    var weight by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf("") }
    var water by remember { mutableStateOf("") }
    var visceral by remember { mutableStateOf("") }
    var bone by remember { mutableStateOf("") }
    
    // Date Picker state
    var showDatePicker by remember { mutableStateOf(false) }
    val calendar = Calendar.getInstance()
    var selectedDate by remember { mutableStateOf(calendar.timeInMillis) }
    val dateState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
    
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { selectedDate = it }
                    showDatePicker = false
                }) { Text("تایید") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("لغو") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت شاخص جدید", textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth()) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Date Selection
                OutlinedCard(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null)
                        Text(
                            text = "تاریخ: ${dateFormat.format(Date(selectedDate))}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("وزن (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = fat,
                    onValueChange = { fat = it },
                    label = { Text("درصد چربی (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = muscle,
                    onValueChange = { muscle = it },
                    label = { Text("توده عضلانی (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = water,
                    onValueChange = { water = it },
                    label = { Text("درصد آب (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = visceral,
                    onValueChange = { visceral = it },
                    label = { Text("چربی احشایی") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = bone,
                    onValueChange = { bone = it },
                    label = { Text("توده استخوانی (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        BodyMetric(
                            date = selectedDate,
                            weight = weight.toDoubleOrNull(),
                            bodyFatPercentage = fat.toDoubleOrNull(),
                            muscleMass = muscle.toDoubleOrNull(),
                            waterPercentage = water.toDoubleOrNull(),
                            visceralFat = visceral.toDoubleOrNull(),
                            boneMass = bone.toDoubleOrNull()
                        )
                    )
                },
                enabled = true
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("لغو")
            }
        }
    )
}
