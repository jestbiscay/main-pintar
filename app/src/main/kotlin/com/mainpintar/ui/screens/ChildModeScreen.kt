package com.mainpintar.ui.screens.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mainpintar.R
import com.mainpintar.ui.theme.EarnedTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

@Composable
fun ChildModeScreen(
    onBack: () -> Unit,
    childModeManager: com.earnedclone.core.engine.ChildModeManager,
    children: List<com.earnedclone.core.domain.model.Child> = emptyList()
) {
    val activeSession by childModeManager.activeSession.collectAsStateWithLifecycle()
    val timeRemaining by childModeManager.timeRemaining.collectAsStateWithLifecycle()
    val formattedTime = childModeManager.getFormattedTimeRemaining()

    var durationMinutes by remember { mutableStateOf(30) }
    var selectedChildId by remember { mutableStateOf<String?>(null) }
    var tokenBudget by remember { mutableStateOf(0L) }
    var requirePin by remember { mutableStateOf(true) }
    var exitPin by remember { mutableStateOf("") }
    var showPinDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TopAppBar(
            title = { Text(stringResource(R.string.child_mode_title)) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        )

        if (activeSession != null && childModeManager.isChildModeActive()) {
            // Active Child Mode View
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.child_mode_active),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
                    Text(
                        text = formattedTime,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(R.string.time_remaining),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    if (activeSession.tokenBudget > 0) {
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
                        Text(
                            text = stringResource(R.string.tokens_used, activeSession.tokensUsed, activeSession.tokenBudget),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
                    Button(
                        onClick = { showPinDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(stringResource(R.string.end_child_mode), fontSize = 18.sp)
                    }
                }
            }
        } else {
            // Setup Child Mode View
            Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.borrow_device), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))

                    // Child selector
                    Text(stringResource(R.string.select_child), fontSize = 16.sp)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
                    children.forEach { child ->
                        androidx.compose.material3.RadioButton(
                            selected = selectedChildId == child.childId,
                            onClick = { selectedChildId = child.childId },
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        ) {
                            Text(child.displayName, fontSize = 16.sp)
                        }
                    }

                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))

                    // Duration
                    Text(stringResource(R.string.duration_minutes), fontSize = 16.sp)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
                    androidx.compose.material3.Slider(
                        value = durationMinutes.toFloat(),
                        onValueChange = { durationMinutes = it.roundToInt() },
                        valueRange = 5f..180f,
                        steps = (180 - 5) / 5
                    )
                    Text("$durationMinutes ${stringResource(R.string.duration_minutes).lowercase()}", fontSize = 14.sp)

                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))

                    // Token budget
                    Text(stringResource(R.string.token_budget), fontSize = 16.sp)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
                    TextField(
                        value = tokenBudget.toString(),
                        onValueChange = { tokenBudget = it.toLongOrNull() ?: 0 },
                        label = { Text("0 = unlimited") },
                        singleLine = true,
                        keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )

                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))

                    // Require PIN
                    androidx.compose.material3.Switch(
                        checked = requirePin,
                        onCheckedChange = { requirePin = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.require_pin_to_exit), fontSize = 16.sp)
                    }

                    if (requirePin) {
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
                        TextField(
                            value = exitPin,
                            onValueChange = { exitPin = it },
                            label = { Text(stringResource(R.string.set_exit_pin)) },
                            singleLine = true,
                            visualTransformation = androidx.compose.material3.PasswordVisualTransformation(),
                            keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                        )
                    }

                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))

                    Button(
                        onClick = {
                            selectedChildId?.let { childId ->
                                val config = com.earnedclone.core.domain.model.ChildModeConfig(
                                    childId = childId,
                                    durationMinutes = durationMinutes,
                                    tokenBudget = tokenBudget,
                                    requirePinToExit = requirePin,
                                    pinHash = if (requirePin && exitPin.isNotBlank()) exitPin else null
                                )
                                // Start child mode via ViewModel
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = selectedChildId != null && (!requirePin || exitPin.length >= 4)
                    ) {
                        Text(stringResource(R.string.start_child_mode), fontSize = 18.sp)
                    }
                }
            }
        }

        // Session History
        Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.session_history), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
                Text(stringResource(R.string.no_sessions_yet), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

