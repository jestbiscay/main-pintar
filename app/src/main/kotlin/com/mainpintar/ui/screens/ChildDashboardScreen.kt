package com.mainpintar.ui.screens.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mainpintar.R
import com.mainpintar.ui.theme.EarnedTheme

@Composable
fun ChildDashboardScreen(onSignOut: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
        Text(
            text = stringResource(R.string.child_dashboard_title),
            fontSize = 28.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(16.dp)
            ) {
                Column {
                    Text(stringResource(R.string.screen_time_tokens), fontSize = 14.sp)
                    Text("1,250", fontSize = 48.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(16.dp)
            ) {
                Column {
                    Text(stringResource(R.string.reward_tokens), fontSize = 14.sp)
                    Text("300", fontSize = 48.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            onClick = { /* navigate to shop */ }
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(stringResource(R.string.go_to_shop), fontSize = 18.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            onClick = { /* navigate to goals */ }
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(stringResource(R.string.my_goals), fontSize = 18.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            onClick = { /* navigate to milestones */ }
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(stringResource(R.string.my_milestones), fontSize = 18.sp)
            }
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
        Button(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text(stringResource(R.string.sign_out), fontSize = 18.sp)
        }
    }
}

