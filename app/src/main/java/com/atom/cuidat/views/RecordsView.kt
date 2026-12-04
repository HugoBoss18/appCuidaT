package com.atom.cuidat.views


import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.HistoryToggleOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.atom.cuidat.components.RecordCard
import com.atom.cuidat.model.HealthRecord
import com.atom.cuidat.ui.theme.CuidaTTheme
import com.atom.cuidat.viewModel.RecordsViewModel
import kotlinx.coroutines.launch

@Composable
fun RecordsView(
    onBack: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    viewModel: RecordsViewModel = hiltViewModel()
) {
    val records by viewModel.records.collectAsState()

    RecordsContent(
        records = records,
        onBack = onBack,
        onNavigateToDetail = onNavigateToDetail,
        onDeleteRecord = { viewModel.deleteRecord(it) },
        onUndoDelete = { viewModel.undoDelete() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsContent(
    records: List<HealthRecord>,
    onBack: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onDeleteRecord: (HealthRecord) -> Unit,
    onUndoDelete: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Todos los registros",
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
        if (records.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.HistoryToggleOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Aún no hay registros",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = records,
                    key = { it.id }
                ) { record ->
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { dismissValue ->
                            // Solo se borra cuando se desliza hacia la izquierda
                            if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                                onDeleteRecord(record)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Registro eliminado",
                                        actionLabel = "Deshacer",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        onUndoDelete()
                                    }
                                }
                            }
                            // IMPORTANTE: siempre true (EndToStart y Settled).
                            // Si Settled devuelve false, el estado se queda en EndToStart
                            // y el swipe ya no vuelve a borrar nada.
                            true
                        }
                    )

                    // Si el registro regresa con "Deshacer", el estado guardado lo trae
                    // como "eliminado". Se oculta mientras se reinicia para que no se
                    // vea la barra roja.
                    var listo by remember {
                        mutableStateOf(dismissState.currentValue == SwipeToDismissBoxValue.Settled)
                    }

                    LaunchedEffect(record.id) {
                        if (!listo) {
                            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
                            listo = true
                        }
                    }

                    SwipeToDismissBox(
                        state = dismissState,
                        // Animacion al aparecer, desaparecer y moverse los registros
                        modifier = Modifier
                            .animateItem(
                                fadeInSpec = tween(durationMillis = 350),
                                placementSpec = tween(durationMillis = 350),
                                fadeOutSpec = tween(durationMillis = 350)
                            )
                            .alpha(if (listo) 1f else 0f),
                        enableDismissFromStartToEnd = false,
                        enableDismissFromEndToStart = true,
                        backgroundContent = {
                            // true cuando ya se paso el umbral para borrar
                            val pasoElUmbral =
                                dismissState.targetValue == SwipeToDismissBoxValue.EndToStart

                            val backgroundColor by animateColorAsState(
                                targetValue = if (pasoElUmbral) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                                animationSpec = tween(durationMillis = 300),
                                label = "color_fondo_eliminar"
                            )

                            // El icono de basura crece al pasar el umbral
                            val escalaIcono by animateFloatAsState(
                                targetValue = if (pasoElUmbral) 1.3f else 0.9f,
                                animationSpec = tween(durationMillis = 300),
                                label = "escala_icono"
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        color = backgroundColor,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Eliminar",
                                    tint = Color.White,
                                    modifier = Modifier.scale(escalaIcono)
                                )
                            }
                        }
                    ) {
                        RecordCard(
                            record = record,
                            onClick = { onNavigateToDetail(record.id) }
                        )
                    }
                }
            }
        }
    }
}

