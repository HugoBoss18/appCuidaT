package com.atom.cuidat.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.atom.cuidat.components.CircularChart
import com.atom.cuidat.components.MedicalCrossFab
import com.atom.cuidat.components.PrimaryRedButton
import com.atom.cuidat.ui.theme.CuidaTTheme
import com.atom.cuidat.viewModel.DashboardState
import com.atom.cuidat.viewModel.HomeViewModel
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.atom.cuidat.R

// Escalas de referencia solo para dibujar el avance visual del anillo
private const val ESCALA_GLUCOSA = 200f
private const val ESCALA_SISTOLICA = 200f
private const val ESCALA_SPO2 = 100f

@Composable
fun HomeView(
    onNavigateToRecords: () -> Unit,
    onNavigateToAdd: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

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
    val glucosaProgreso = (state.glucosaPromedio?.toFloat() ?: 0f) / ESCALA_GLUCOSA

    val presionTexto = if (state.sistolicaPromedio != null && state.diastolicaPromedio != null) {
        "${state.sistolicaPromedio}/${state.diastolicaPromedio}"
    } else {
        "--"
    }
    val presionProgreso = (state.sistolicaPromedio?.toFloat() ?: 0f) / ESCALA_SISTOLICA

    val spo2Texto = state.spo2Promedio?.let { "$it%" } ?: "--"
    val spo2Progreso = (state.spo2Promedio?.toFloat() ?: 0f) / ESCALA_SPO2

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
                .padding(horizontal = 12.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Espacio transparente para el logo directo sobre el fondo
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                // Logotipo principal de cuida+
                Image(
                    painter = painterResource(id = R.drawable.logo_cuida),
                    contentDescription = "Logotipo de cuida+",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth(0.9f) // Usa 1f si quieres que ocupe todo el ancho disponible
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Fila con las tres gráficas circulares
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                    etiqueta = "Presión arterial",
                    icono = Icons.Rounded.Favorite,
                    modifier = Modifier.weight(1f)
                )

                // TODO: reemplazar por un icono de gota con O2 si se agrega un recurso propio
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
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Aún no hay registros, ¡agrega el primero!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryRedButton(
                text = "Ver registros",
                onClick = onNavigateToRecords
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, name = "Dashboard con datos")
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

@Preview(showBackground = true, widthDp = 360, name = "Dashboard sin datos")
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
