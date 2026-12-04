package com.atom.cuidat.components

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.atom.cuidat.model.HealthRecord
import com.atom.cuidat.viewModel.RecordFormViewModel
import java.util.Calendar

// ModalBottomSheet de Material 3 para editar un registro de salud existente
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRecordModal(
    record: HealthRecord,
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onSaved: () -> Unit,
    viewModel: RecordFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(record) {
        viewModel.loadRecord(record)
    }

    // DatePickerDialog para cambiar la fecha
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
            viewModel.onDateChange(newCal.timeInMillis)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Editar registro",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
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

            Spacer(modifier = Modifier.height(12.dp))

            // Fila de Presión Arterial (Sistólica y Diastólica)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MeasurementField(
                    label = "Sistólica",
                    value = state.systolic,
                    onValueChange = { viewModel.onSystolicChange(it) },
                    icon = Icons.Rounded.Favorite,
                    unit = "mmHg",
                    error = state.systolicError,
                    modifier = Modifier.weight(1f)
                )

                MeasurementField(
                    label = "Diastólica",
                    value = state.diastolic,
                    onValueChange = { viewModel.onDiastolicChange(it) },
                    icon = Icons.Rounded.Favorite,
                    unit = "mmHg",
                    error = state.diastolicError,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Campo de Glucosa
            MeasurementField(
                label = "Glucosa",
                value = state.glucose,
                onValueChange = { viewModel.onGlucoseChange(it) },
                icon = Icons.Rounded.WaterDrop,
                unit = "mg/dL",
                error = state.glucoseError,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Campo de Oxígeno
            MeasurementField(
                label = "Oxígeno",
                value = state.oxygen,
                onValueChange = { viewModel.onOxygenChange(it) },
                icon = Icons.Rounded.Air,
                unit = "%",
                error = state.oxygenError,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryRedOutlinedButton(
                    text = "Cancelar",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )

                PrimaryRedButton(
                    text = "Guardar",
                    onClick = {
                        viewModel.saveRecord(existingId = record.id) {
                            onSaved()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
