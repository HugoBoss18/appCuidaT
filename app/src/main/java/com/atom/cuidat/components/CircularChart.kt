package com.atom.cuidat.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atom.cuidat.ui.theme.ChartTrackDark
import com.atom.cuidat.ui.theme.ChartTrackLight
import com.atom.cuidat.ui.theme.CuidaTTheme

// Gráfica circular reutilizable para mostrar un promedio de salud
@Composable
fun CircularChart(
    valor: String,
    progreso: Float,
    unidad: String,
    etiqueta: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 12.dp
) {
    val esPreview = LocalInspectionMode.current
    var iniciado by remember { mutableStateOf(esPreview) }

    LaunchedEffect(progreso) {
        iniciado = true
    }

    // Anima el progreso al aparecer en pantalla
    val progresoAnimado by animateFloatAsState(
        targetValue = if (iniciado) progreso.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "progreso_grafica"
    )

    val colorActivo = MaterialTheme.colorScheme.primary
    val colorFondo = if (MaterialTheme.colorScheme.background.red < 0.5f) {
        ChartTrackDark
    } else {
        ChartTrackLight
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val grosorPx = strokeWidth.toPx()
                val mitadGrosor = grosorPx / 2f
                val estilo = Stroke(width = grosorPx, cap = StrokeCap.Round)
                val diametroInterno = Size(size.width - grosorPx, size.height - grosorPx)
                val inicio = Offset(mitadGrosor, mitadGrosor)

                // Anillo gris de fondo
                drawArc(
                    color = colorFondo,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = inicio,
                    size = diametroInterno,
                    style = estilo
                )

                // Anillo rojo del progreso
                if (progresoAnimado > 0f) {
                    drawArc(
                        color = colorActivo,
                        startAngle = -90f,
                        sweepAngle = 360f * progresoAnimado,
                        useCenter = false,
                        topLeft = inicio,
                        size = diametroInterno,
                        style = estilo
                    )
                }
            }

            // Contenido dentro del círculo: icono arriba, valor al centro y unidad abajo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )

                Text(
                    text = valor,
                    fontSize = if (valor.length > 5) 20.sp else 22.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = unidad,
                    fontSize = 12.sp,
                    lineHeight = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Nombre de la estadística debajo del círculo
        Text(
            text = etiqueta,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun CircularChartConDatosPreview() {
    CuidaTTheme {
        Surface {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CircularChart(
                    valor = "105",
                    progreso = 105f / 200f,
                    unidad = "mg/dL",
                    etiqueta = "Glucosa",
                    icono = Icons.Rounded.WaterDrop,
                    modifier = Modifier.weight(1f)
                )
                CircularChart(
                    valor = "118/78",
                    progreso = 118f / 200f,
                    unidad = "mmHg",
                    etiqueta = "Presión arterial",
                    icono = Icons.Rounded.Favorite,
                    modifier = Modifier.weight(1f)
                )
                CircularChart(
                    valor = "97%",
                    progreso = 97f / 100f,
                    unidad = "%",
                    etiqueta = "Oxígeno",
                    icono = Icons.Rounded.Air,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CircularChartVaciaPreview() {
    CuidaTTheme {
        Surface(modifier = Modifier.padding(16.dp)) {
            CircularChart(
                valor = "--",
                progreso = 0f,
                unidad = "mg/dL",
                etiqueta = "Glucosa",
                icono = Icons.Rounded.WaterDrop,
                modifier = Modifier.size(110.dp)
            )
        }
    }
}
