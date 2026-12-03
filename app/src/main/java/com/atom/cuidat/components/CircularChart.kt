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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atom.cuidat.ui.theme.ChartTrackDark
import com.atom.cuidat.ui.theme.ChartTrackLight
import com.atom.cuidat.ui.theme.CuidaTTheme

@Composable
fun CircularChart(
    valor: String,
    progreso: Float,
    unidad: String,
    etiqueta: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    chartSize: Dp = 96.dp,
    strokeWidth: Dp = 9.dp
) {
    val isInspection = LocalInspectionMode.current
    var animacionIniciada by remember { mutableStateOf(isInspection) }

    LaunchedEffect(progreso) {
        animacionIniciada = true
    }

    val progresoAnimado by animateFloatAsState(
        targetValue = if (animacionIniciada) progreso.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "circular_chart_progress"
    )

    val activeColor = MaterialTheme.colorScheme.primary
    val trackColor = if (MaterialTheme.colorScheme.background.red < 0.5f) {
        ChartTrackDark
    } else {
        ChartTrackLight
    }

    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(chartSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = strokeWidth.toPx()
                val strokeStyle = Stroke(width = strokePx, cap = StrokeCap.Round)

                // Pista circular de fondo
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = strokeStyle
                )

                // Arco de progreso rojo animado
                if (progresoAnimado > 0f) {
                    drawArc(
                        color = activeColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progresoAnimado,
                        useCenter = false,
                        style = strokeStyle
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 10.dp)
            ) {
                Text(
                    text = valor,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = if (valor.length > 4) 17.sp else 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = unidad,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CircularChartWithDataPreview() {
    CuidaTTheme {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularChart(
                    valor = "105",
                    progreso = 105f / 200f,
                    unidad = "mg/dL",
                    etiqueta = "Glucosa",
                    icono = Icons.Rounded.WaterDrop
                )
                CircularChart(
                    valor = "118/78",
                    progreso = 118f / 200f,
                    unidad = "mmHg",
                    etiqueta = "Presión",
                    icono = Icons.Rounded.Favorite
                )
                CircularChart(
                    valor = "97%",
                    progreso = 97f / 100f,
                    unidad = "%",
                    etiqueta = "Oxígeno",
                    icono = Icons.Rounded.Air
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CircularChartEmptyPreview() {
    CuidaTTheme {
        Surface(modifier = Modifier.padding(16.dp)) {
            CircularChart(
                valor = "--",
                progreso = 0f,
                unidad = "mg/dL",
                etiqueta = "Glucosa",
                icono = Icons.Rounded.WaterDrop
            )
        }
    }
}
