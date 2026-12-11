package com.mainpintar.ui.screens.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mainpintar.R

@Composable
fun ChildShopScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
        Text(stringResource(R.string.shop_title), fontSize = 28.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(stringResource(R.string.back), fontSize = 18.sp)
        }
    }
}

@Composable
fun ChildProfileScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
        Text(stringResource(R.string.child_dashboard_title), fontSize = 28.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(stringResource(R.string.back), fontSize = 18.sp)
        }
    }
}

