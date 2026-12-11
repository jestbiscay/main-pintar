package com.mainpintar.ui.screens.parent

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
fun ParentDashboardScreen(
    onSignOut: () -> Unit,
    onNavigateToChildMode: () -> Unit,
    onNavigateToRules: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToShop: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
        Text(
            text = stringResource(R.string.parent_dashboard_title),
            fontSize = 28.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            onClick = onNavigateToChildMode
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(stringResource(R.string.child_mode_title), fontSize = 18.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            onClick = onNavigateToRules
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(stringResource(R.string.manage_rules), fontSize = 18.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            onClick = onNavigateToReports
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(stringResource(R.string.view_reports), fontSize = 18.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            onClick = onNavigateToShop
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(stringResource(R.string.shop_vouchers), fontSize = 18.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            onClick = onNavigateToSettings
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(stringResource(R.string.settings), fontSize = 18.sp)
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

