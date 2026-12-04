package com.atom.cuidat.views

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.atom.cuidat.components.MeasurementField
import com.atom.cuidat.components.PrimaryRedButton
import com.atom.cuidat.components.formatRecordDate
import com.atom.cuidat.ui.theme.CuidaTTheme
import com.atom.cuidat.viewModel.RecordFormViewModel
import java.util.Calendar

@Composable
fun AddView(
    onBack: () -> Unit,
    viewModel: RecordFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.resetForm()
    }

    AddContent(
        state = state,
        onBack = onBack,
        onDateChange = { viewModel.onDateChange(it) },
        onSystolicChange = { viewModel.onSystolicChange(it) },
        onDiastolicChange = { viewModel.onDiastolicChange(it) },
        onGlucoseChange = { viewModel.onGlucoseChange(it) },
        onOxygenChange = { viewModel.onOxygenChange(it) },
        onSave = {
            viewModel.saveRecord(existingId = 0L) {
                onBack()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddContent(
    state: com.atom.cuidat.state.RecordFormState,
    onBack: () -> Unit,
    onDateChange: (Long) -> Unit,
    onSystolicChange: (String) -> Unit,
    onDiastolicChange: (String) -> Unit,
    onGlucoseChange: (String) -> Unit,
    onOxygenChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val context = LocalContext.current

    // Selector de fecha
    val calendar = Calendar.getInstance().apply {
        timeInMillis = state.timestamp
    }
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val newCal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, dayOfMonth)
            }
            onDateChange(newCal.timeInMillis)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Añadir registro",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Captura tus mediciones",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Selector de fecha
            OutlinedButton(
                onClick = { datePickerDialog.show() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Fecha: ${formatRecordDate(state.timestamp)}",
                    modifier = Modifier.padding(start = 8.dp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fila de Presión Arterial
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MeasurementField(
                    label = "Sistólica",
                    value = state.systolic,
                    onValueChange = onSystolicChange,
                    icon = Icons.Rounded.Favorite,
                    unit = "mmHg",
                    error = state.systolicError,
                    modifier = Modifier.weight(1f)
                )

                MeasurementField(
                    label = "Diastólica",
                    value = state.diastolic,
                    onValueChange = onDiastolicChange,
                    icon = Icons.Rounded.Favorite,
                    unit = "mmHg",
                    error = state.diastolicError,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Glucosa
            MeasurementField(
                label = "Glucosa",
                value = state.glucose,
                onValueChange = onGlucoseChange,
                icon = Icons.Rounded.WaterDrop,
                unit = "mg/dL",
                error = state.glucoseError,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Oxígeno (SpO2)
            MeasurementField(
                label = "Oxígeno",
                value = state.oxygen,
                onValueChange = onOxygenChange,
                icon = Icons.Rounded.Air,
                unit = "%",
                error = state.oxygenError,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryRedButton(
                text = "Guardar",
                onClick = onSave,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddViewPreview() {
    CuidaTTheme {
        AddContent(
            state = com.atom.cuidat.state.RecordFormState(),
            onBack = {},
            onDateChange = {},
            onSystolicChange = {},
            onDiastolicChange = {},
            onGlucoseChange = {},
            onOxygenChange = {},
            onSave = {}
        )
    }
}
