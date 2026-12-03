package com.atom.cuidat.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atom.cuidat.components.CircularChart
import com.atom.cuidat.components.MedicalCrossFab
import com.atom.cuidat.components.PrimaryRedButton
import com.atom.cuidat.ui.theme.CuidaTTheme
import com.atom.cuidat.viewModel.DashboardState
import com.atom.cuidat.viewModel.HomeViewModel

private const val MAX_GLUCOSE_SCALE = 200f
private const val MAX_SYSTOLIC_SCALE = 200f
private const val MAX_SPO2_SCALE = 100f

@Composable
fun HomeView(
    onNavigateToRecords: () -> Unit,
    onNavigateToAdd: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        state = state,
        onNavigateToRecords = onNavigateToRecords,
        onNavigateToAdd = onNavigateToAdd
    )
}

@Composable
fun HomeContent(
    state: DashboardState,
    onNavigateToRecords: () -> Unit,
    onNavigateToAdd: () -> Unit
) {
    val glucosaTexto = state.glucosaPromedio?.toString() ?: "--"
    val glucosaProgreso = (state.glucosaPromedio?.toFloat() ?: 0f) / MAX_GLUCOSE_SCALE

    val presionTexto = if (state.sistolicaPromedio != null && state.diastolicaPromedio != null) {
        "${state.sistolicaPromedio}/${state.diastolicaPromedio}"
    } else {
        "--"
    }
    val presionProgreso = (state.sistolicaPromedio?.toFloat() ?: 0f) / MAX_SYSTOLIC_SCALE

    val spo2Texto = state.spo2Promedio?.let { "$it%" } ?: "--"
    val spo2Progreso = (state.spo2Promedio?.toFloat() ?: 0f) / MAX_SPO2_SCALE

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            MedicalCrossFab(onClick = onNavigateToAdd)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Espacio reservado para el logotipo principal de cuida+
            Surface(
                modifier = Modifier
                    .width(200.dp)
                    .height(76.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // TODO: INSERTAR AQUÍ la imagen del logotipo "cuida+" (Image(painterResource(R.drawable.logo_cuida))). Debe ir una IMAGEN, no texto.
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                tonalElevation = 1.dp,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Resumen de salud",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Top
                    ) {
                        CircularChart(
                            valor = glucosaTexto,
                            progreso = glucosaProgreso,
                            unidad = "mg/dL",
                            etiqueta = "Glucosa",
                            icono = Icons.Rounded.WaterDrop,
                            modifier = Modifier.weight(1f)
                        )

                        CircularChart(
                            valor = presionTexto,
                            progreso = presionProgreso,
                            unidad = "mmHg",
                            etiqueta = "Presión",
                            icono = Icons.Rounded.Favorite,
                            modifier = Modifier.weight(1f)
                        )

                        // TODO: reemplazar por un icono personalizado de gota con O2 si se agrega un recurso vectorial específico.
                        CircularChart(
                            valor = spo2Texto,
                            progreso = spo2Progreso,
                            unidad = "%",
                            etiqueta = "Oxígeno",
                            icono = Icons.Rounded.Air,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (!state.tieneRegistros) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Aún no hay registros, ¡agrega el primero!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryRedButton(
                text = "Ver registros",
                onClick = onNavigateToRecords
            )
        }
    }
}

@Preview(showBackground = true, name = "Dashboard con datos")
@Composable
private fun HomeWithDataPreview() {
    CuidaTTheme {
        HomeContent(
            state = DashboardState(
                glucosaPromedio = 105,
                sistolicaPromedio = 118,
                diastolicaPromedio = 78,
                spo2Promedio = 97
            ),
            onNavigateToRecords = {},
            onNavigateToAdd = {}
        )
    }
}

@Preview(showBackground = true, name = "Dashboard sin datos")
@Composable
private fun HomeEmptyPreview() {
    CuidaTTheme {
        HomeContent(
            state = DashboardState(
                glucosaPromedio = null,
                sistolicaPromedio = null,
                diastolicaPromedio = null,
                spo2Promedio = null
            ),
            onNavigateToRecords = {},
            onNavigateToAdd = {}
        )
    }
}
