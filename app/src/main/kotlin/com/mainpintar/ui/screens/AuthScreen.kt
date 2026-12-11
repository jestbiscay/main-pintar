package com.mainpintar.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mainpintar.R
import com.mainpintar.ui.theme.EarnedTheme

@Composable
fun AuthScreen(onSignedIn: (com.earnedclone.UserRole) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.welcome_title),
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
        Text(
            text = stringResource(R.string.welcome_subtitle),
            fontSize = 16.sp
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(32.dp))

        Button(
            onClick = { onSignedIn(com.earnedclone.UserRole.PARENT) },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text(stringResource(R.string.setup_as_parent), fontSize = 18.sp)
        }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))

        Button(
            onClick = { onSignedIn(com.earnedclone.UserRole.CHILD) },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text(stringResource(R.string.setup_as_child), fontSize = 18.sp)
        }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))

        Button(
            onClick = { onSignedIn(com.earnedclone.UserRole.PARENT) }, // Guest defaults to parent for setup
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text(stringResource(R.string.continue_as_guest), fontSize = 18.sp)
        }
    }
}

