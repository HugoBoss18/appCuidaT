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
            contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
            disabledContentColor = Color.White.copy(alpha = 0.8f)
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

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
        border = BorderStroke(
            width = 1.5.dp,
            color = if (enabled) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            }
        ),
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

private fun buildMedicalCrossPath(size: Size): Path {
    val armThickness = size.minDimension * 0.38f
    val cornerRadius = CornerRadius(size.minDimension * 0.12f, size.minDimension * 0.12f)

    val horizontalBar = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(
                    left = 0f,
                    top = (size.height - armThickness) / 2f,
                    right = size.width,
                    bottom = (size.height + armThickness) / 2f
                ),
                cornerRadius = cornerRadius
            )
        )
    }

    val verticalBar = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(
                    left = (size.width - armThickness) / 2f,
                    top = 0f,
                    right = (size.width + armThickness) / 2f,
                    bottom = size.height
                ),
                cornerRadius = cornerRadius
            )
        )
    }

    return Path().apply {
        op(horizontalBar, verticalBar, PathOperation.Union)
    }
}

private val MedicalCrossShape = GenericShape { size, _ ->
    addPath(buildMedicalCrossPath(size))
}

@Composable
fun MedicalCrossFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val crossColor = if (isPressed) RedDark else RedPrimary

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = 56.dp)
            .size(60.dp)
            .shadow(elevation = 6.dp, shape = MedicalCrossShape, clip = false)
            .clip(MedicalCrossShape)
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
            // Forma de cruz médica en rojo
            val crossPath = buildMedicalCrossPath(size)
            drawPath(path = crossPath, color = crossColor)

            // Símbolo "+" blanco en el centro
            val plusArmHalf = size.minDimension * 0.17f
            val plusStroke = size.minDimension * 0.085f
            val center = Offset(size.width / 2f, size.height / 2f)

            drawLine(
                color = Color.White,
                start = Offset(center.x - plusArmHalf, center.y),
                end = Offset(center.x + plusArmHalf, center.y),
                strokeWidth = plusStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(center.x, center.y - plusArmHalf),
                end = Offset(center.x, center.y + plusArmHalf),
                strokeWidth = plusStroke,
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
