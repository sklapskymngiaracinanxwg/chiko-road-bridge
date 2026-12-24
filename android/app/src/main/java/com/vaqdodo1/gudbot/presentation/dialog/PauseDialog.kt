package com.vaqdodo1.gudbot.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vaqdodo1.gudbot.R
import com.vaqdodo1.gudbot.core.theme.AccentGold
import com.vaqdodo1.gudbot.core.theme.TextPrimary
import com.vaqdodo1.gudbot.core.theme.TextSecondary
import com.vaqdodo1.gudbot.core.ui.PlankSurface
import com.vaqdodo1.gudbot.core.ui.PrimaryButton
import com.vaqdodo1.gudbot.core.ui.SecondaryButton

@Composable
fun PauseDialog(
    switchesLeft: Int,
    wrecks: Int,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMenu: () -> Unit
) {
    Dialog(
        onDismissRequest = onResume,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        PlankSurface(
            modifier = Modifier.width(300.dp),
            radius = 22.dp,
            borderColor = AccentGold.copy(alpha = 0.30f),
            contentPadding = 20.dp
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.pause_title),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.W800,
                    letterSpacing = 1.4.sp,
                    color = TextPrimary
                )
                Text(
                    text = stringResource(R.string.pause_line, switchesLeft, wrecks),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.W600,
                    letterSpacing = 1.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                PrimaryButton(
                    text = stringResource(R.string.resume),
                    onClick = onResume,
                    height = 56.dp,
                    fontSize = 18,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.restart),
                        onClick = onRestart,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = stringResource(R.string.menu),
                        onClick = onMenu,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
