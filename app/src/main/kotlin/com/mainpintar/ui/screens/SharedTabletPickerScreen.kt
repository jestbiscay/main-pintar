package com.mainpintar.ui.screens.shared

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

@Composable
fun SharedTabletPickerScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
        Text(stringResource(R.string.shared_tablet_title), fontSize = 28.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Text(stringResource(R.string.pick_child), fontSize = 16.sp)

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            onClick = { /* pick child 1 */ }
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Child 1", fontSize = 18.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            onClick = { /* pick child 2 */ }
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Child 2", fontSize = 18.sp)
            }
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text(stringResource(R.string.back), fontSize = 18.sp)
        }
    }
}

