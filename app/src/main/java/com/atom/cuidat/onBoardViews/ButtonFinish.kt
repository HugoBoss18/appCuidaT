package com.atom.cuidat.onBoardViews

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.atom.cuidat.components.PrimaryRedButton
import com.atom.cuidat.ui.theme.CuidaTTheme

@Composable
fun ButtonFinish(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PrimaryRedButton(
        text = "Comenzar",
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true)
@Composable
private fun ButtonFinishPreview() {
    CuidaTTheme {
        Surface(modifier = Modifier.padding(16.dp)) {
            ButtonFinish(onClick = {})
        }
    }
}
