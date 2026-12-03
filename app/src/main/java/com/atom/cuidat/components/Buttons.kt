package com.atom.cuidat.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.atom.cuidat.ui.theme.CuidaTTheme
import com.atom.cuidat.ui.theme.RedDark
import com.atom.cuidat.ui.theme.RedPrimary

// Botón principal rojo con texto blanco
@Composable
fun PrimaryRedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

// Botón secundario blanco con borde rojo
@Composable
fun SecondaryRedOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

// Dibuja la figura de la cruz médica
private fun crearRutaCruzMedica(size: Size): Path {
    val grosor = size.minDimension * 0.38f
    val esquina = CornerRadius(size.minDimension * 0.12f, size.minDimension * 0.12f)

    val barraHorizontal = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(
                    left = 0f,
                    top = (size.height - grosor) / 2f,
                    right = size.width,
                    bottom = (size.height + grosor) / 2f
                ),
                cornerRadius = esquina
            )
        )
    }

    val barraVertical = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(
                    left = (size.width - grosor) / 2f,
                    top = 0f,
                    right = (size.width + grosor) / 2f,
                    bottom = size.height
                ),
                cornerRadius = esquina
            )
        )
    }

    return Path().apply {
        op(barraHorizontal, barraVertical, PathOperation.Union)
    }
}

private val FormaCruzMedica = GenericShape { size, _ ->
    addPath(crearRutaCruzMedica(size))
}

// FAB con forma de cruz roja médica y "+" blanco en el centro
@Composable
fun MedicalCrossFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val presionado by interactionSource.collectIsPressedAsState()
    val colorCruz = if (presionado) RedDark else RedPrimary

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = 56.dp)
            .size(62.dp)
            .shadow(elevation = 6.dp, shape = FormaCruzMedica, clip = false)
            .clip(FormaCruzMedica)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                role = Role.Button,
                onClick = onClick
            )
            .semantics {
                contentDescription = "Añadir registro"
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Cruz roja de fondo
            drawPath(path = crearRutaCruzMedica(size), color = colorCruz)

            // Signo "+" blanco al centro
            val mitadBrazo = size.minDimension * 0.17f
            val grosorLinea = size.minDimension * 0.085f
            val centro = Offset(size.width / 2f, size.height / 2f)

            drawLine(
                color = Color.White,
                start = Offset(centro.x - mitadBrazo, centro.y),
                end = Offset(centro.x + mitadBrazo, centro.y),
                strokeWidth = grosorLinea,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(centro.x, centro.y - mitadBrazo),
                end = Offset(centro.x, centro.y + mitadBrazo),
                strokeWidth = grosorLinea,
                cap = StrokeCap.Round
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ButtonsPreview() {
    CuidaTTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PrimaryRedButton(
                    text = "Ver registros",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                )
                SecondaryRedOutlinedButton(
                    text = "Cancelar",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                )
                MedicalCrossFab(onClick = {})
            }
        }
    }
}
